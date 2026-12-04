"""Package configured service credentials and install a validated directory."""

from __future__ import annotations

import argparse
import ctypes
import fcntl
import hashlib
import json
import os
import shlex
import shutil
import sys
import tarfile
import tempfile
from pathlib import Path
from typing import BinaryIO

ENVIRONMENTS = {"development", "production"}
PATH_FIELDS = {
    "FIREBASE_CREDENTIALS_PATH": ".json",
    "INFERENCE_ENDPOINTS_PATH": ".json",
    "APPLE_PRIVATE_KEY_PATH": ".p8",
    "APPLE_ROOT_CERTIFICATES_PATH": ".cer",
}


def _regular(root: Path, relative: Path) -> Path:
    path = root / relative
    if not path.is_file() or path.resolve() != root.resolve() / relative:
        raise ValueError("Missing or linked credential file")
    return path


def _files(source: Path, environment: str) -> dict[str, Path]:
    if environment not in ENVIRONMENTS | {"inference"} or source.is_symlink():
        raise ValueError("Invalid service or environment")
    env_files = [Path(".env")]
    if environment != "inference":
        env_files.append(Path(".env." + environment))
    result = {}
    settings = {}
    for relative in env_files:
        path = _regular(source, relative)
        result["secrets/" + str(relative)] = path
        for line in path.read_text().splitlines():
            key, _, raw = line.partition("=")
            if key.strip() in (*PATH_FIELDS, "ENVIRONMENT"):
                words = shlex.split(raw, comments=True)
                if len(words) != 1:
                    raise ValueError("Invalid credential configuration")
                settings[key.strip()] = words[0]
    if environment != "inference" and settings.get("ENVIRONMENT") != environment:
        raise ValueError("Incorrect environment profile")
    if "FIREBASE_CREDENTIALS_PATH" not in settings:
        raise ValueError("Missing configured Firebase credential")
    for field, suffix in PATH_FIELDS.items():
        if field not in settings or (
            environment == "inference" and field != "FIREBASE_CREDENTIALS_PATH"
        ):
            continue
        path = Path(settings[field].removeprefix("/app/"))
        if (
            not path.parts
            or path.parts[0] != "secrets"
            or len(path.parts) < 2
            or ".." in path.parts
        ):
            raise ValueError("Credential paths must be inside secrets")
        relative = path.relative_to("secrets")
        if field == "APPLE_ROOT_CERTIFICATES_PATH":
            roots = sorted((source / relative).glob("*.cer"))
            if not roots:
                raise ValueError("Missing configured Apple trust roots")
            for root in roots:
                result["secrets/" + str(relative / root.name)] = _regular(
                    source, relative / root.name
                )
        else:
            if relative.suffix != suffix:
                raise ValueError("Unexpected credential file type")
            credential = _regular(source, relative)
            if suffix == ".json":
                config = json.loads(credential.read_text(encoding="utf-8-sig"))
                if not isinstance(config, dict) or not config:
                    raise ValueError("Invalid credential configuration document")
                if field == "FIREBASE_CREDENTIALS_PATH" and not all(
                    isinstance(config.get(key), str) and config[key].strip()
                    for key in ("project_id", "client_email", "private_key")
                ):
                    raise ValueError("Incomplete Firebase service account")
                if field == "INFERENCE_ENDPOINTS_PATH" and not all(
                    key.strip() and isinstance(value, str) and value.strip()
                    for key, value in config.items()
                ):
                    raise ValueError("Invalid inference endpoint map")
            result[str(path)] = credential
    if environment != "inference":
        for name in _backup_names(environment):
            if (source / name).exists():
                result["backup-source/" + name] = _regular(source, Path(name))
    return result


def _backup_names(environment: str) -> tuple[str, ...]:
    return (
        f"pgbackrest.{environment}.conf",
        f"yandex-disk.{environment}.conf",
        f"backup-monitor.{environment}.env",
    )


def package_main_secrets(source: Path, environment: str, output: BinaryIO) -> None:
    with tarfile.open(fileobj=output, mode="w|gz") as archive:
        for destination, path in sorted(_files(source, environment).items()):
            info = archive.gettarinfo(str(path), arcname=destination)
            info.uid = info.gid = 0
            info.uname = info.gname = ""
            info.mode = 0o600
            with path.open("rb") as content:
                archive.addfile(info, content)


def _switch_directory(staged: Path, active: Path) -> None:
    if active.is_symlink() or (active.exists() and not active.is_dir()):
        raise ValueError("Invalid active credential directory")
    if not active.exists():
        staged.rename(active)
        return
    libc = ctypes.CDLL(None, use_errno=True)
    if sys.platform == "darwin":
        result = libc.renamex_np(os.fsencode(staged), os.fsencode(active), 2)
    else:
        result = libc.renameat2(-100, os.fsencode(staged), -100, os.fsencode(active), 2)
    if result:
        raise OSError(ctypes.get_errno(), "Credential directory swap failed")


def install_secrets(
    root: Path, environment: str, source: BinaryIO, digest: str
) -> None:
    descriptor = os.open(
        root / ".infrastructure-operation-lock",
        os.O_CREAT | os.O_RDONLY | os.O_NOFOLLOW,
        0o644,
    )
    with os.fdopen(descriptor, "rb") as lock:
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        if (root / ".infrastructure-update-lock").exists():
            raise ValueError("Deployment recovery lock is active")
        with tempfile.TemporaryDirectory(
            prefix=".secret-delivery-", dir=root
        ) as temporary:
            stage = Path(temporary)
            bundle = stage / "bundle"
            limit = 16 * 1024 * 1024
            data = source.read(limit + 1)
            if len(data) > limit or hashlib.sha256(data).hexdigest() != digest:
                raise ValueError("Oversized or incomplete credential transfer")
            bundle.write_bytes(data)
            total = 0
            names = set()
            with tarfile.open(bundle, "r:gz") as archive:
                for entry in archive:
                    total += entry.size
                    if total > limit or len(names) >= 128:
                        raise ValueError("Credential archive exceeds delivery limits")
                    relative = Path(entry.name)
                    if (
                        not entry.isfile()
                        or relative.is_absolute()
                        or ".." in relative.parts
                        or len(relative.parts) < 2
                        or relative.parts[0] not in {"secrets", "backup-source"}
                        or str(relative) in names
                    ):
                        raise ValueError("Invalid credential archive")
                    target = stage / relative
                    target.parent.mkdir(parents=True, exist_ok=True, mode=0o700)
                    stream = archive.extractfile(entry)
                    if stream is None:
                        raise ValueError("Incomplete credential archive")
                    with target.open("xb") as file:
                        os.fchmod(file.fileno(), 0o600)
                        shutil.copyfileobj(stream, file)
                    names.add(str(relative))
            expected = set(_files(stage / "secrets", environment))
            backup_names = (
                {f"backup-source/{name}" for name in _backup_names(environment)}
                if environment in ENVIRONMENTS
                else set()
            )
            if names - backup_names != expected or not names.issubset(
                expected | backup_names
            ):
                raise ValueError("Unexpected credential inventory")
            backup_dir = root / "backup-source"
            if environment in ENVIRONMENTS:
                from configure_main import _validate

                if backup_dir.is_symlink():
                    raise ValueError("Invalid backup directory")
                for name in (".env", ".main-assets-sha"):
                    shutil.copyfile(_regular(root, Path(name)), stage / name)
                for name in backup_names - names:
                    (stage / name).parent.mkdir(exist_ok=True, mode=0o700)
                    shutil.copyfile(_regular(root, Path(name)), stage / name)
                if _validate(stage)[0] != environment:
                    raise ValueError("Unexpected machine environment")
                backup_dir.mkdir(mode=0o700, exist_ok=True)
                backup_dir.chmod(0o700)
            saved = []
            retired = (
                Path(tempfile.mkdtemp(prefix=".retired-secrets-", dir=root))
                if (root / "secrets").exists()
                else None
            )
            try:
                for name in sorted(backup_names & names):
                    destination = root / name
                    previous = None
                    if destination.exists() or destination.is_symlink():
                        previous = stage / ("previous-" + destination.name)
                        shutil.copy2(_regular(root, Path(name)), previous)
                    (stage / name).replace(destination)
                    saved.append((destination, previous))
                _switch_directory(stage / "secrets", root / "secrets")
                if retired:
                    try:
                        (stage / "secrets").rename(retired / "secrets")
                    except OSError:
                        _switch_directory(stage / "secrets", root / "secrets")
                        raise
            except Exception:
                if retired:
                    retired.rmdir()
                for destination, previous in reversed(saved):
                    if previous is None:
                        destination.unlink()
                    else:
                        previous.replace(destination)
                raise


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("environment", choices=sorted(ENVIRONMENTS | {"inference"}))
    parser.add_argument("--install-digest")
    arguments = parser.parse_args()
    try:
        if arguments.install_digest:
            install_secrets(
                arguments.source,
                arguments.environment,
                sys.stdin.buffer,
                arguments.install_digest,
            )
        else:
            package_main_secrets(
                arguments.source, arguments.environment, sys.stdout.buffer
            )
    except Exception as error:
        print(
            f"Credential delivery failed ({type(error).__name__}); check the selected profile, files and deployment lock",
            file=sys.stderr,
        )
        sys.exit(1)

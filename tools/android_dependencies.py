"""Fingerprint Android Git dependencies without machine-local or generated files."""

from __future__ import annotations

import configparser
import hashlib
from pathlib import Path
import subprocess


def source_inventory(root: Path) -> dict[str, str]:
    manifest = root / ".gitmodules"
    configuration = configparser.ConfigParser(interpolation=None)
    configuration.read_string(manifest.read_text())
    result = {".gitmodules": hashlib.sha256(manifest.read_bytes()).hexdigest()}
    for section in configuration.sections():
        relative = Path(configuration[section]["path"])
        if not relative.is_relative_to("client/android/dependencies"):
            continue
        checkout = root / relative
        if not (checkout / ".git").exists():
            raise ValueError(
                f"Android dependency {relative} is not initialized. "
                "Run git submodule update --init --recursive."
            )
        revision = subprocess.check_output(
            ["git", "-C", str(checkout), "rev-parse", "HEAD"], text=True
        ).strip()
        result[f"gitlink:{relative}"] = hashlib.sha256(revision.encode()).hexdigest()
        names = subprocess.check_output(
            ["git", "-C", str(checkout), "ls-files", "--cached", "--others", "--exclude-standard", "-z"]
        ).decode().split("\0")
        for name in sorted(set(names) - {""}):
            path = checkout / name
            if path.is_file():
                result[str(path.relative_to(root))] = hashlib.sha256(path.read_bytes()).hexdigest()
    return result

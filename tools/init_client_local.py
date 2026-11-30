"""Point both local clients at the Mac without changing their other settings."""

from __future__ import annotations

import ipaddress
import os
from pathlib import Path
import re
import stat
import subprocess
import tempfile


def initialize(root: Path, address: str) -> None:
    address = str(ipaddress.IPv4Address(address))
    updates = []
    for relative, url in (
        ("client/ios/Config/Config.Local.xcconfig", f"http:/$()/{address}:8000"),
        ("client/android/config/local.properties", f"http://{address}:8000"),
    ):
        path = root / relative
        source = path.read_text(encoding="utf-8")
        pattern = r"(?m)^([ \t]*BASE_URL[ \t]*=[ \t]*)[^\r\n]*"
        updated, count = re.subn(pattern, lambda match: match[1] + url, source)
        if count != 1:
            raise ValueError(f"{relative} must contain exactly one BASE_URL assignment")
        updates.append((path, updated))

    temporary_paths = []
    try:
        for path, updated in updates:
            with tempfile.NamedTemporaryFile(
                mode="w", encoding="utf-8", dir=path.parent, delete=False
            ) as temporary:
                temporary_path = Path(temporary.name)
                temporary_paths.append((temporary_path, path))
                temporary.write(updated)
                os.fchmod(temporary.fileno(), stat.S_IMODE(path.stat().st_mode))
        for temporary_path, path in temporary_paths:
            temporary_path.replace(path)
    finally:
        for temporary_path, _ in temporary_paths:
            temporary_path.unlink(missing_ok=True)


def main() -> None:
    try:
        address = subprocess.check_output(
            ["ipconfig", "getifaddr", "en0"], text=True, stderr=subprocess.DEVNULL
        ).strip()
    except (OSError, subprocess.CalledProcessError):
        raise SystemExit("Cannot read the IPv4 address of en0; configuration was not changed.")
    try:
        initialize(Path(__file__).resolve().parents[1], address)
    except (OSError, ValueError) as error:
        raise SystemExit(f"Cannot initialize local clients: {error}") from None
    print(f"Local iOS and Android BASE_URL: http://{address}:8000")


if __name__ == "__main__":
    main()

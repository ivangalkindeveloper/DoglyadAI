"""Format maintained Android Kotlin sources with pinned ktfmt and Kotlin PSI.

Upstream dependency sources and local configuration are deliberately excluded.
"""

from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import subprocess
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
VERSION = "0.58"
JAR = ROOT / f"build/android/ktfmt-{VERSION}.jar"
URL = f"https://repo.maven.apache.org/maven2/com/facebook/ktfmt/{VERSION}/ktfmt-{VERSION}-with-dependencies.jar"
SOURCE = ROOT / "tools/FormatKotlinArguments.java"
BUILD = ROOT / "build/android/formatting"


def sources() -> list[Path]:
    paths = []
    for folder in (ROOT / "client/android", ROOT / "test/android"):
        for path in folder.rglob("*"):
            if path.suffix not in {".kt", ".kts"} or not path.is_file() or path.is_symlink():
                continue
            if any(part in {"build", ".gradle", ".kotlin", "config", "firebase"} for part in path.relative_to(folder).parts):
                continue
            if path.is_relative_to(ROOT / "client/android/dependencies"):
                continue
            paths.append(path)
    return sorted(paths)


def formatter_command() -> list[str]:
    if not JAR.is_file():
        JAR.parent.mkdir(parents=True, exist_ok=True)
        with urllib.request.urlopen(URL, timeout=60) as response:
            content = response.read()
        JAR.write_bytes(content)
    expected = (ROOT / "tools/ktfmt.sha256").read_text().strip()
    if hashlib.sha256(JAR.read_bytes()).hexdigest() != expected:
        raise SystemExit("ktfmt checksum mismatch")
    BUILD.mkdir(parents=True, exist_ok=True)
    signature = hashlib.sha256(SOURCE.read_bytes() + expected.encode()).hexdigest()
    marker = BUILD / "source.sha256"
    if not (BUILD / "FormatKotlinArguments.class").is_file() or not marker.is_file() or marker.read_text() != signature:
        subprocess.run(["javac", "-cp", str(JAR), "-d", str(BUILD), str(SOURCE)], check=True)
        marker.write_text(signature)
    return ["java", "-Xmx1024m", "-cp", str(JAR) + ":" + str(BUILD), "FormatKotlinArguments"]


def format_source(source: str) -> str:
    return subprocess.check_output(formatter_command() + ["--stdin"], input=source, text=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    files = sources()
    command = formatter_command()
    if args.check:
        command += ["--check"]
    completed = subprocess.run(command + list(map(str, files)), cwd=ROOT, capture_output=True, text=True)
    if completed.returncode:
        print(completed.stdout + completed.stderr)
    else:
        print(completed.stdout.strip())
    return completed.returncode


if __name__ == "__main__":
    raise SystemExit(main())

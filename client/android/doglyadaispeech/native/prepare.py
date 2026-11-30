from __future__ import annotations

import argparse
import concurrent.futures
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import zipfile


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--upstream", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--runtime", type=Path, required=True)
    arguments = parser.parse_args()
    native = Path(__file__).resolve().parent
    output = arguments.output.resolve()
    revision = subprocess.check_output(["git", "-C", str(arguments.upstream), "rev-parse", "HEAD"], text=True).strip()
    if revision != "58bef50cef86140be2aaa821c9194a9cf3a57d05":
        raise ValueError("WhisperKit source revision does not match the reviewed v0.3.3 patch")
    if hashlib.sha256(arguments.runtime.read_bytes()).hexdigest() != "a2a0b872800576f920deda590585671c2af53c733d909908a34e3aeab72316d2":
        raise ValueError("WhisperKit runtime archive checksum mismatch")
    output.mkdir(parents=True, exist_ok=True)
    source = output / "source"
    if source.exists():
        shutil.rmtree(source)
    source.mkdir()
    for name in ("cpp", "jni", "android/whisperkit/src/main/java"):
        shutil.copytree(arguments.upstream / name, source / name)
    subprocess.run(["git", "apply", str(native / "whisperkit.patch")], cwd=source, check=True)
    headers = output / "include"
    manifest = json.loads((native / "headers.json").read_text())

    def download(item: tuple[str, dict[str, str]]) -> None:
        name, entry = item
        path = headers / name
        if path.is_file() and hashlib.sha256(path.read_bytes()).hexdigest() == entry["sha256"]:
            return
        path.parent.mkdir(parents=True, exist_ok=True)
        temporary = path.with_suffix(path.suffix + ".download")
        subprocess.run(["curl", "--fail", "--location", "--silent", "--show-error", "--retry", "2", "--max-time", "300", entry["url"], "--output", str(temporary)], check=True)
        if hashlib.sha256(temporary.read_bytes()).hexdigest() != entry["sha256"]:
            temporary.unlink()
            raise ValueError(f"WhisperKit header checksum mismatch: {name}")
        temporary.replace(path)

    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        list(pool.map(download, manifest.items()))
    (headers / "libavutil/avconfig.h").write_text("#ifndef AVUTIL_AVCONFIG_H\n#define AVUTIL_AVCONFIG_H\n#define AV_HAVE_BIGENDIAN 0\n#define AV_HAVE_FAST_UNALIGNED 1\n#endif\n")
    libraries = output / "jni/arm64-v8a"
    libraries.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(arguments.runtime) as archive:
        for name in ("tensorflowlite", "avformat", "avcodec", "avutil", "swresample", "tokenizers_sys"):
            filename = f"lib{name}.so"
            (libraries / filename).write_bytes(archive.read(f"jni/arm64-v8a/{filename}"))


if __name__ == "__main__":
    main()

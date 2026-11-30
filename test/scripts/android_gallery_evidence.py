"""Install the seven synthetic iOS regression inputs in the owned Pixel's system gallery."""

from pathlib import Path
import os
import re
import subprocess
import time

from artifacts import dimensions, sha

GALLERY = Path(__file__).resolve().parents[1] / "android/fixtures/gallery"


def seed_gallery(serial, command):
    if not re.fullmatch(r"emulator-\d+", serial):
        raise ValueError("Gallery seeding requires the disposable test emulator")
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
    adb = [str(sdk / "platform-tools/adb"), "-s", serial]
    shell = adb + ["shell"]

    def read(args):
        return subprocess.check_output(args, text=True, timeout=20).strip()

    if not any(
        read(shell + ["getprop", prop]) == "1"
        for prop in ("ro.boot.qemu", "ro.kernel.qemu")
    ):
        raise ValueError(
            "The gallery fixture is limited to the Android regression emulator"
        )
    directory = "/sdcard/Pictures/DoglyadAI-regression"
    command(shell + ["mkdir", directory])
    evidence = []
    for number in range(1, 8):
        name = f"{number:02d}-camera.png"
        path = GALLERY / name
        destination = directory + "/" + name
        width, height = dimensions(path)
        command(adb + ["push", str(path), destination])
        command(shell + ["touch", "-t", f"202501021200.{number:02d}", destination])
        digest = read(shell + ["sha256sum", destination]).split()[0]
        if sha(path) != digest:
            raise ValueError(
                "The media on the emulator differs from the original regression input"
            )
        command(
            shell
            + [
                "am",
                "broadcast",
                "-a",
                "android.intent.action.MEDIA_SCANNER_SCAN_FILE",
                "-d",
                "file://" + destination,
            ]
        )
        evidence.append(
            {"name": name, "sha256": digest, "width": width, "height": height}
        )
    deadline = time.monotonic() + 25
    while time.monotonic() < deadline:
        rows = read(
            shell
            + [
                "content",
                "query",
                "--uri",
                "content://media/external/images/media",
                "--projection",
                "_display_name:width:height:date_modified",
            ]
        )
        if all(
            any(
                f"_display_name={item['name']}, width={item['width']}, height={item['height']},"
                in row
                for row in rows.splitlines()
            )
            for item in evidence
        ):
            return evidence
        time.sleep(0.25)
    raise ValueError("Android MediaStore did not index the seven synthetic images")


def validate_gallery(items):
    expected = [
        {
            "name": p.name,
            "width": dimensions(p)[0],
            "height": dimensions(p)[1],
            "sha256": sha(p),
        }
        for p in sorted(GALLERY.glob("*.png"))
    ]
    if len(expected) != 7 or items != expected:
        raise ValueError(
            "The indexed gallery does not match the seven registered inputs"
        )

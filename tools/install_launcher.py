"""Replace the default HOME package without requesting HOME during install."""
import argparse
import hashlib
import subprocess
from pathlib import Path

PACKAGE = "com.smartisanos.launcher"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("apk", type=Path, nargs="?", default=Path("build/launcher-signed.apk"))
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--aapt2", default="aapt2")
    args = parser.parse_args()

    def adb(*command):
        return subprocess.check_output(
            [args.adb, "-s", args.serial, *command], encoding="utf-8", errors="replace"
        ).strip()

    def installed_path():
        paths = adb("shell", "pm", "path", PACKAGE).splitlines()
        if len(paths) != 1 or not paths[0].startswith("package:/data/app/"):
            raise SystemExit("Expected an installed, single-APK launcher port.")
        return paths[0][8:]

    badging = subprocess.check_output([args.aapt2, "dump", "badging", str(args.apk)])
    if not badging.startswith(f"package: name='{PACKAGE}'".encode()):
        raise SystemExit("Unexpected APK package.")
    digest = hashlib.sha256(args.apk.read_bytes()).hexdigest()
    installed_path()
    # Keep another activity in front while PackageManager retires the old base.apk.
    adb("shell", "am", "start", "-W", "-a", "android.settings.SETTINGS")
    focus = adb("shell", "dumpsys window | grep mCurrentFocus")
    if "com.android.settings/" not in focus:
        raise SystemExit("Settings did not take focus. Installation skipped.")
    print(adb("install", "--no-incremental", "-r", str(args.apk)))
    path = installed_path()
    if adb("shell", "sha256sum", path).split()[:1] != [digest] or installed_path() != path:
        raise SystemExit("Installed APK verification failed. HOME was not requested.")
    adb("shell", "input", "keyevent", "HOME")
    print("Installed and verified", digest)


if __name__ == "__main__":
    main()

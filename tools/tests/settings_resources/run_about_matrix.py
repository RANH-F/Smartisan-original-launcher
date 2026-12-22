"""Run only the temporary About test APK. The real Launcher is never installed or stopped."""
import argparse
import hashlib
from pathlib import Path
import subprocess
import sys
import tempfile
import time


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for key in ("jdk", "sdk", "apk", "output"):
        parser.add_argument("--" + key, type=Path, required=True)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--host", action="store_true", help="Also exercise ThemeChooserActivity on API 31+")
    parser.add_argument("--host-only", action="store_true", help="Skip layout captures when only the host test changed")
    parser.add_argument("--pages", action="store_true", help="Exercise secondary pages and local switches in the isolated host")
    a = parser.parse_args()
    a.host = a.host or a.host_only or a.pages
    digest = hashlib.sha256(a.apk.read_bytes()).hexdigest()
    package = "test.about.p" + digest[:12]
    out = a.output / package
    out.mkdir(parents=True, exist_ok=False)

    def adb(*args, timeout=30):
        return subprocess.check_output([a.sdk / "platform-tools/adb.exe", "-s", a.serial, *args],
                                       timeout=timeout)

    if a.host and int(adb("shell", "getprop", "ro.build.version.sdk")) < 31:
        raise RuntimeError("Host day/night test requires Android 12+")
    if package in adb("shell", "pm", "list", "packages", package).decode():
        raise RuntimeError("Test package already installed, refusing to replace it")
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run([sys.executable, "-B", Path(__file__).with_name("build_about_matrix.py"),
                        "--jdk", a.jdk, "--sdk", a.sdk, "--apk", a.apk, "--output", tmp], check=True)
        probe = Path(tmp) / (package + ".apk")
        probe_hash = hashlib.sha256(probe.read_bytes()).hexdigest()
        if b"Success" not in adb("install", "--no-incremental", "-t", probe, timeout=120):
            raise RuntimeError("Test install failed")

        def check_identity():
            path = adb("shell", "pm", "path", package).decode().strip().removeprefix("package:")
            if not path.startswith("/data/app/") or not path.endswith("/base.apk"):
                raise RuntimeError("Unexpected test package location")
            if adb("shell", "sha256sum", path).decode().split()[0] != probe_hash:
                raise RuntimeError("Installed test APK changed")

        try:
            check_identity()
            if not a.host_only:
                adb("shell", "am", "start", "-W", "-n", package + "/test.about.Page")
                for _ in range(45):
                    if (b"files" in adb("shell", "run-as", package, "ls")
                            and b"11.png" in adb("shell", "run-as", package, "ls", "files")):
                        report = adb("exec-out", "run-as", package, "cat", "files/results.txt")
                        if len(report.splitlines()) == 12:
                            break
                    time.sleep(0.5)
                else:
                    raise RuntimeError("Incomplete matrix. Check adb logcat -s AboutMatrix:E")
                (out / "results.txt").write_bytes(report)
                (out / "source.sha256").write_text(digest, encoding="ascii")
                for i, line in enumerate(report.decode().splitlines()):
                    if not line.startswith(str(i) + " ") or not line.endswith("overflow=0"):
                        raise RuntimeError(line)
                    image = adb("exec-out", "run-as", package, "cat", f"files/{i}.png")
                    if not image.startswith(b"\x89PNG") or b"IEND" not in image[-12:]:
                        raise RuntimeError("Incomplete capture")
                    (out / f"{i}.png").write_bytes(image)
            if a.host:
                for i in range(3):
                    adb("shell", "am", "start", "-W", "-S", "-n",
                        package + "/com.smartisanos.launcher.theme.ThemeChooserActivity", "--ei", "case", str(i),
                        "--ez", "pages", str(a.pages).lower())
                    name = f"host{i}.txt"
                    for _ in range(100 if a.pages else 40):
                        if (b"files" in adb("shell", "run-as", package, "ls").splitlines()
                                and name.encode() in adb("shell", "run-as", package, "ls", "files").splitlines()):
                            break
                        time.sleep(0.4)
                    else:
                        raise RuntimeError("Missing host report")
                    result = adb("exec-out", "run-as", package, "cat", "files/" + name)
                    (out / name).write_bytes(result)
                    print(result.decode(errors="replace"))
                    if a.pages and i == 0:
                        for page in ("home", "home-large", "ocd-night", "STATUS_BAR_COMPAT", "SEARCH_VERTICAL_GESTURES",
                                     "BACKGROUND_RUNTIME", "DESKTOP_BACKUP", "PAGE_FLIP", "OCD_OPTIONS"):
                            capture = adb("exec-out", "run-as", package, "cat", "files/" + page + ".png")
                            if capture.startswith(b"\x89PNG") and b"IEND" in capture[-12:]:
                                (out / (page + ".png")).write_bytes(capture)
                    if b"PASS About host" not in result:
                        raise RuntimeError("Host test failed")
        finally:
            check_identity()
            if b"Success" not in adb("uninstall", package):
                raise RuntimeError("Unable to remove test package")
    print("PASS About hosts" if a.host_only else "PASS 12 About layouts", out)


if __name__ == "__main__":
    main()

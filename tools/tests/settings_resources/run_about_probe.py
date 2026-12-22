"""Check the signed P1 package and render its cards in an isolated Android process."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import subprocess
import tempfile
from uuid import uuid4
import zipfile

ASSET = "assets/settings_maintained/maintained-settings-res.apk"
CARDS = {"drawable/zz_pro3_about_shadow", "drawable/zz_pro3_about_surface", "drawable/zz_pro3_about_title"}


def run(*args):
    return subprocess.run([str(a) for a in args], capture_output=True, text=True,
                          encoding="utf-8", errors="replace", timeout=90, check=True).stdout


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ("baseline", "apk", "jdk", "sdk"):
        parser.add_argument("--" + name, type=Path, required=True)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--expect", choices=("legacy", "trial"), default="legacy",
                        help="Expected compiled About mode. Rendering alone does not check the flag.")
    args = parser.parse_args()
    bt = args.sdk / "build-tools/37.0.0"
    android = args.sdk / "platforms/android-36/android.jar"
    adb = [args.sdk / "platform-tools/adb.exe", "-s", args.serial]
    os.environ["JAVA_HOME"] = str(args.jdk)
    with tempfile.TemporaryDirectory(prefix="about-probe-") as tmp:
        out = Path(tmp)

        def resources(apk, name):
            path = out / name
            with zipfile.ZipFile(apk) as signed:
                path.write_bytes(signed.read(ASSET))
            dump = run(bt / "aapt2.exe", "dump", "resources", path)
            ids = dict(re.findall(r"resource (0x[0-9a-f]+) (\S+)", dump))
            if not ids:
                raise ValueError("Empty resource table")
            return ids

        old = resources(args.baseline, "baseline.apk")
        new = resources(args.apk, "resources.apk")
        if old.items() - new.items() or set(new.values()) - set(old.values()) != CARDS:
            raise ValueError("Unexpected resource ID changes")
        print("Preserved resource IDs:", len(old))
        expected = hashlib.sha256(args.apk.read_bytes()).hexdigest()
        path = run(*adb, "shell", "pm path com.smartisanos.launcher").splitlines()[0]
        if not path.startswith("package:/data/app/") or not path.endswith("/base.apk"):
            raise ValueError("Select the test device running the port")
        installed = path.removeprefix("package:")
        if run(*adb, "shell", "sha256sum", installed).split()[0] != expected:
            raise ValueError("Installed package differs from the candidate")
        run(args.jdk / "bin/javac.exe", "-encoding", "UTF-8", "-source", "8", "-target", "8",
            "-bootclasspath", android, "-d", out, Path(__file__).with_name("AboutCardProbe.java"))
        run(bt / "d8.bat", "--min-api", "23", "--lib", android, "--output", out / "probe.jar",
            out / "AboutCardProbe.class")
        prefix = "/data/local/tmp/about-" + uuid4().hex
        jar, res = prefix + ".jar", prefix + ".apk"
        try:
            run(*adb, "push", out / "probe.jar", jar)
            run(*adb, "push", out / "resources.apk", res)
            run(*adb, "shell", "chmod", "444", jar, res)
            result = run(*adb, "shell",
                         f"CLASSPATH={jar}:{installed} app_process /system/bin AboutCardProbe {res} {args.expect}")
            if f"PASS AboutCardProbe draws=72 presentation={args.expect}" not in result:
                raise RuntimeError(result)
            print(result.strip())
        finally:
            run(*adb, "shell", "rm", "-f", jar, res)


if __name__ == "__main__":
    main()

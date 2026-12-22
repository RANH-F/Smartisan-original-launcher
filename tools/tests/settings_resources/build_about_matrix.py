"""Build an isolated test Activity from the exact Launcher dex and settings archive."""
import argparse
import hashlib
import os
from pathlib import Path
import secrets
import subprocess
import tempfile
import zipfile

ASSET = "assets/settings_maintained/maintained-settings-res.apk"


def run(*args, **kw):
    subprocess.run(list(map(str, args)), check=True, **kw)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    for name in ("jdk", "sdk", "apk", "output"):
        p.add_argument("--" + name, type=Path, required=True)
    args = p.parse_args()
    os.environ["JAVA_HOME"] = str(args.jdk)
    bt = args.sdk / "build-tools/37.0.0"
    jar = args.sdk / "platforms/android-36/android.jar"
    java = args.jdk / "bin"
    checksum = hashlib.sha256(args.apk.read_bytes()).hexdigest()
    package = "test.about.p" + checksum[:12]
    with tempfile.TemporaryDirectory() as tmp:
        out = Path(tmp)
        manifest = out / "AndroidManifest.xml"
        manifest.write_text(f'''<manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="{package}">
            <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="28"/>
            <application android:name="test.about.HostProbe" android:testOnly="true" android:debuggable="true" android:allowBackup="false"
                         android:label="About Matrix" android:theme="@android:style/Theme.Material.Light.NoActionBar">
                <activity android:name="test.about.Page" android:exported="true"
                          android:permission="android.permission.DUMP" android:excludeFromRecents="true"/>
                <activity android:name="com.smartisanos.launcher.theme.ThemeChooserActivity"
                          android:exported="true" android:permission="android.permission.DUMP" android:configChanges="uiMode"
                          android:screenOrientation="portrait" android:excludeFromRecents="true"/>
            </application>
        </manifest>''', encoding="utf-8")
        unsigned = out / "page.apk"
        run(bt / "aapt2.exe", "link", "-I", jar, "--manifest", manifest, "-o", unsigned)
        run(java / "javac.exe", "-encoding", "UTF-8", "-source", "8", "-target", "8",
            "-classpath", jar, "-d", out, Path(__file__).with_name("Page.java"),
            Path(__file__).with_name("HostProbe.java"))
        run(bt / "d8.bat", "--min-api", "26", "--lib", jar, "--output", out,
            out / "test/about/Page.class", out / "test/about/HostProbe.class")
        with zipfile.ZipFile(args.apk) as src, zipfile.ZipFile(unsigned, "a") as dst:
            dst.write(out / "classes.dex", "classes.dex")
            for name, dest in [("classes.dex", "classes3.dex"), ("classes2.dex", "classes2.dex"), (ASSET, ASSET)]:
                dst.writestr(dest, src.read(name), zipfile.ZIP_DEFLATED)
        env = dict(os.environ, MATRIX_PASS=secrets.token_hex(24))
        ks = out / "temporary.p12"
        run(java / "keytool.exe", "-genkeypair", "-alias", "matrix", "-keystore", ks,
            "-storepass:env", "MATRIX_PASS", "-keyalg", "RSA", "-dname", "CN=AboutMatrix", env=env)
        args.output.mkdir(parents=True, exist_ok=True)
        run(bt / "apksigner.bat", "sign", "--ks", ks, "--ks-pass", "env:MATRIX_PASS",
            "--out", args.output / (package + ".apk"), unsigned, env=env)
        print(package, checksum)


if __name__ == "__main__":
    main()

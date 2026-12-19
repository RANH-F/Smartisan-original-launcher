"""Compare the shipped settings host with frozen Smali descriptors and current callers."""
import argparse
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[3]
HOST = "Lcom/smartisanos/launcher/theme/MaintainedLauncherSettingsHost;"


def exported_members(dump):
    classes = dump.split("Class descriptor")
    hosts = [c for c in classes if c.splitlines()[0].strip() == ": '" + HOST + "'"]
    if len(hosts) != 1 or "(PUBLIC" not in hosts[0].splitlines()[1]:
        raise SystemExit("Missing or non-public settings host in classes2.dex")
    members = re.findall(
        r"name\s+:\s+'([^']+)'\s+type\s+:\s+'([^']+)'\s+access\s+:\s+\w+\s+\(([^)]*)\)",
        hosts[0],
    )
    return {name + ("" if sig.startswith("(") else ":") + sig for name, sig, flags in members
            if {"PUBLIC", "STATIC"} <= set(flags.split())
            and (sig.startswith("(") or ("VOLATILE" in flags and "FINAL" not in flags))}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--dexdump", required=True)
    args = parser.parse_args()
    inventory = (ROOT / "docs/development/SETTINGS_REWRITE_INVENTORY.md").read_text("utf-8")
    frozen = {line.split("`")[1] for line in inventory.splitlines()
              if line.startswith("| `")}
    if len(frozen) < 62:
        raise SystemExit("Incomplete P0 inventory")
    calls = subprocess.run(
        ["rg", "--no-filename", "-F", HOST + "->", "launcher/smali"],
        cwd=ROOT, capture_output=True, encoding="utf-8", check=True,
    ).stdout.splitlines()
    current = {line.split(HOST + "->", 1)[1].split()[0] for line in calls}
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(args.apk) as apk:
        dex = apk.extract("classes2.dex", tmp)
        dump = subprocess.run([args.dexdump, dex], check=True, capture_output=True,
                              encoding="utf-8", errors="replace").stdout
    missing = (frozen | current) - exported_members(dump)
    if missing:
        raise SystemExit("Missing public static members: " + ", ".join(sorted(missing)))
    if current != frozen:
        raise SystemExit("Review changed Smali references: " + ", ".join(sorted(current ^ frozen)))
    print(f"PASS settings ABI: {len(frozen)} signatures, {len(calls)} call sites")


if __name__ == "__main__":
    main()

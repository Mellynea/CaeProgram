"""Run with a Minecraft 26.3 Fabric client classpath, without launching the game."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mod", type=Path, help="26.3 Fabric build with the clock fix")
    parser.add_argument("--baseline", type=Path, help="Load this older mod instead for comparison")
    args = parser.parse_args()
    cp = os.environ["MC26_3_CLASSPATH"]
    src = Path(__file__).resolve().parent
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        (work / "mods").mkdir()
        shutil.copyfile(args.baseline or args.mod, work / "mods/caeduex.jar")
        # Only the bootstrapper goes on the system classpath. Knot must transform
        # the client classes before the clock assertions link against them.
        for name, folder, classpath in (
            ("ClockLoader", "runner", cp),
            ("ClockCheck", "checks", cp + os.pathsep + str(args.mod.resolve())),
        ):
            subprocess.run([
                "javac", "-proc:none", "--release", "25", "-cp", classpath,
                "-d", folder, src / (name + ".java"),
            ], cwd=work, check=True)
        subprocess.run([
            "java", "-Xmx640m", "-Djava.awt.headless=true", "-Dfabric.noGui=true",
            "--enable-native-access=ALL-UNNAMED", "-cp", cp + os.pathsep + str(work / "runner"),
            "ClockLoader", work / "checks",
        ], cwd=work, check=True)


if __name__ == "__main__":
    main()

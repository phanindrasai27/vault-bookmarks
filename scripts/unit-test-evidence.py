#!/usr/bin/env python3
"""Write evidence/android-unit-tests.json from the last Gradle test run.

Run it after a build:

    ./gradlew testDebugUnitTest assembleDebug
    python3 scripts/unit-test-evidence.py

It reads app/build/test-results/testDebugUnitTest/, takes the commit from git
rather than from anyone typing it, and writes the file. Do not edit
evidence/android-unit-tests.json by hand: it records a run, and this script is
what keeps the record true.
"""

import glob
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RESULTS_DIR = os.path.join(ROOT, "app", "build", "test-results", "testDebugUnitTest")
APK_PATH = os.path.join(ROOT, "app", "build", "outputs", "apk", "debug", "app-debug.apk")
BUILD_FILE = os.path.join(ROOT, "app", "build.gradle.kts")
OUTPUT = os.path.join(ROOT, "evidence", "android-unit-tests.json")


def git(*args):
    return subprocess.check_output(["git", "-C", ROOT] + list(args), text=True).strip()


def release_major(path):
    """The major version in a JDK's `release` file, or None."""
    release = os.path.join(path, "release")
    if not os.path.exists(release):
        return None
    with open(release, encoding="utf-8") as handle:
        for line in handle:
            match = re.match(r'JAVA_VERSION="(\d+)', line)
            if match:
                return int(match.group(1))
    return None


def gradle_jvm():
    """The JVM Gradle's daemon ran on, which is the one that compiled and ran these tests.

    `./gradlew --version` prints two JVMs, and the difference is the whole bug this replaces:
    `Launcher JVM` is the `java` on PATH that starts Gradle, `Daemon JVM` is the JDK that does
    the work. Asking Gradle is the only way to know - JAVA_HOME and PATH can each name a
    different JDK - and a run that cannot be asked does not get written down.
    """
    wrapper = os.path.join(ROOT, "gradlew")
    if not os.path.exists(wrapper):
        return None, "there is no ./gradlew in this checkout to ask"
    try:
        output = subprocess.check_output([wrapper, "--version"], cwd=ROOT, text=True,
                                         stderr=subprocess.STDOUT)
    except (OSError, subprocess.CalledProcessError) as exc:
        return None, "./gradlew --version failed: %s" % exc

    daemon = re.search(r"^Daemon JVM:\s+(.+)$", output, re.MULTILINE)
    if daemon:
        spec = daemon.group(1).strip()
        quoted = re.match(r"'([^']+)'", spec)
        if quoted:
            major = release_major(quoted.group(1))
            if major is not None:
                return major, "gradlew --version, daemon JVM %s" % quoted.group(1)
        bare = re.match(r"(\d+)", spec)
        if bare:
            return int(bare.group(1)), "gradlew --version, daemon JVM"

    launcher = re.search(r"^(?:Launcher )?JVM:\s+(\d+)", output, re.MULTILINE)
    if launcher:
        return int(launcher.group(1)), "gradlew --version, launcher JVM"
    return None, "./gradlew --version printed no JVM line"


def compile_sdk():
    """The compileSdk the app module declares."""
    if not os.path.exists(BUILD_FILE):
        return None
    with open(BUILD_FILE, encoding="utf-8") as handle:
        match = re.search(r"compileSdk\s*=\s*(\d+)", handle.read())
    return int(match.group(1)) if match else None


def apk():
    """The debug APK the last build left, as a fact rather than a success claim."""
    if not os.path.exists(APK_PATH):
        return "not built in this run"
    return {
        "path": "app/build/outputs/apk/debug/app-debug.apk",
        "bytes": os.path.getsize(APK_PATH),
        "modified": subprocess.check_output(
            ["date", "-r", APK_PATH, "+%Y-%m-%dT%H:%M:%S%z"], text=True).strip(),
    }


def main():
    results = sorted(glob.glob(os.path.join(RESULTS_DIR, "*.xml")))
    if not results:
        print("no test results in %s, so run ./gradlew testDebugUnitTest first"
              % os.path.relpath(RESULTS_DIR, ROOT), file=sys.stderr)
        return 1

    totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
    for path in results:
        suite = ET.parse(path).getroot()
        for key in totals:
            totals[key] += int(suite.get(key, 0))

    java_version, java_source = gradle_jvm()
    if java_version is None:
        print("refusing to write evidence: cannot learn which JVM built these tests (%s). "
              "JAVA_HOME is %s. A record naming a JDK that did not build the tests is worse "
              "than no record, so run ./gradlew from a working checkout and try again."
              % (java_source, "set to %s" % os.environ["JAVA_HOME"]
                 if os.environ.get("JAVA_HOME") else "unset"), file=sys.stderr)
        return 1

    evidence = {
        "command": "./gradlew testDebugUnitTest assembleDebug",
        "commit": git("rev-parse", "HEAD"),
        "java_version": java_version,
        "compile_sdk": compile_sdk(),
        "test_suites": len(results),
        "tests": totals["tests"],
        "failures": totals["failures"],
        "errors": totals["errors"],
        "skipped": totals["skipped"],
        "assemble_debug": apk(),
        "_note": "Generated by scripts/unit-test-evidence.py from "
                 "app/build/test-results/testDebugUnitTest/. Do not edit by hand.",
    }

    os.makedirs(os.path.dirname(OUTPUT), exist_ok=True)
    with open(OUTPUT, "w", encoding="utf-8") as handle:
        json.dump(evidence, handle, indent=2)
        handle.write("\n")

    print("wrote evidence/android-unit-tests.json: %d tests in %d suites, commit %s, java %s (%s)"
          % (totals["tests"], len(results), evidence["commit"][:7], java_version, java_source))
    return 0


if __name__ == "__main__":
    sys.exit(main())

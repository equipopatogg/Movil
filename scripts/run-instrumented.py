"""Runs only isolated, offline Android tests; never supplies live account flags or credentials."""
import argparse
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/build/outputs/instrumented-offline"
module = importlib.util.spec_from_file_location("ci_checks", ROOT / ".github/scripts/android-ci-checks.py")
checks = importlib.util.module_from_spec(module)
module.loader.exec_module(checks)
EXPECTED = checks.EXPECTED_DEVICE


def parse_status(output):
    cases, fields = {}, {}
    for line in output.splitlines():
        if line.startswith("INSTRUMENTATION_STATUS: "):
            key, separator, value = line[len("INSTRUMENTATION_STATUS: "):].partition("=")
            if separator and key in ("class", "test"):
                fields[key] = value.strip()
        if line.startswith("INSTRUMENTATION_STATUS_CODE:"):
            code = int(line.partition(":")[2].strip())
            key = (fields.get("class"), fields.get("test"))
            if all(key) and code != 1:
                if key in cases:
                    raise ValueError("Duplicate Android result")
                cases[key] = "PASS" if code == 0 else "SKIPPED" if code in (-3, -4) else "FAIL"
            fields = {}
    return cases


def write_junit(cases):
    root = ET.Element("testsuite", name="AndroidOffline", tests=str(len(cases)),
                      failures=str(sum(v == "FAIL" for v in cases.values())),
                      skipped=str(sum(v == "SKIPPED" for v in cases.values())))
    for (klass, name), result in sorted(cases.items()):
        case = ET.SubElement(root, "testcase", classname=klass, name=name)
        if result == "FAIL":
            ET.SubElement(case, "failure", message="Android assertion failed; raw UI/token data not retained")
        elif result == "SKIPPED":
            ET.SubElement(case, "skipped")
    OUT.mkdir(parents=True, exist_ok=True)
    ET.ElementTree(root).write(OUT / "TEST-AndroidOffline.xml", encoding="utf-8", xml_declaration=True)


def isolate_emulator(call, pause=time.sleep, attempts=45):
    if call("shell", "getprop", "ro.kernel.qemu").strip() != "1":
        raise ValueError("Offline automation requires an isolated emulator")
    if call("shell", "getprop", "sys.boot_completed").strip() != "1":
        raise ValueError("Android boot incomplete")
    if call("shell", "pm", "list", "packages", "com.pactogg.app").strip():
        raise ValueError("Use a fresh emulator without an existing app installation")
    call("shell", "cmd", "connectivity", "airplane-mode", "enable")
    for radio in ("wifi", "data"):
        # La imagen google_atd puede no tener telefonía: "svc data" responde error. No es fatal, porque lo que
        # garantiza el aislamiento es la comprobación de abajo (modo avión y sin direcciones de red).
        try:
            call("shell", "svc", radio, "disable")
        except subprocess.CalledProcessError:
            pass
    # Recién arrancado, Android tarda unos segundos en bajar las interfaces tras el modo avión: se espera hasta
    # 45 s en lugar de fallar al primer intento (antes pasaba o fallaba según la velocidad del runner).
    for _ in range(attempts):
        airplane = call("shell", "settings", "get", "global", "airplane_mode_on").strip() == "1"
        online = call("shell", "ip", "-o", "addr", "show", "up", "scope", "global").strip()
        if airplane and not online:
            return
        pause(1)
    if not airplane:
        raise ValueError("Airplane mode not confirmed")
    raise ValueError("Emulator still has an active network address")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--device", required=True, help="Explicit serial; use a fresh isolated emulator")
    args = parser.parse_args()
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    adb = str(Path(sdk) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")) if sdk else "adb"
    cases = {}
    environment = {"state": "ERROR", "expectedTests": len(EXPECTED),
                   "deviceHash": hashlib.sha256(args.device.encode()).hexdigest()}
    def call(*command, timeout=60):
        result = subprocess.run([adb, "-s", args.device, *command], capture_output=True, text=True,
                                encoding="utf-8", errors="replace", timeout=timeout, check=True)
        return result.stdout
    try:
        if call("get-state").strip() != "device":
            raise ValueError("Selected device is not online")
        isolate_emulator(call)
        environment["api"] = call("shell", "getprop", "ro.build.version.sdk").strip()
        environment["abi"] = call("shell", "getprop", "ro.product.cpu.abi").strip()
        for relative in ("app/build/outputs/apk/debug/app-debug.apk",
                         "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"):
            apk = ROOT / relative
            environment[apk.name + "Sha256"] = checks.sha(apk)
            call("install", "-r", str(apk), timeout=120)
        classes = ",".join(sorted({klass for klass, _ in EXPECTED}))
        output = call("shell", "am", "instrument", "-w", "-r", "-e", "class", classes,
                      "com.pactogg.app.test/androidx.test.runner.AndroidJUnitRunner", timeout=300)
        cases = parse_status(output)
        environment["missing"] = ["::".join(key) for key in sorted(EXPECTED - set(cases))]
        failed = any(v != "PASS" for v in cases.values()) or set(cases) != EXPECTED
        final_codes = [line.partition(":")[2].strip() for line in output.splitlines()
                       if line.startswith("INSTRUMENTATION_CODE:")]
        crashed = "INSTRUMENTATION_FAILED" in output or "Process crashed" in output
        completed = final_codes == ["-1"]
        environment["state"] = "PASS" if not failed and not crashed and completed else "FAIL"
    except (OSError, ValueError, subprocess.SubprocessError) as error:
        environment["reason"] = "Device, install or instrumentation environment failed; no fabricated successful cases"
        # Solo el tipo y el mensaje del entorno (sin cuentas ni secretos) para poder diagnosticar en CI.
        detail = error.cmd[3:] if isinstance(error, subprocess.CalledProcessError) else str(error)
        environment["detail"] = f"{type(error).__name__}: {detail}"[:300]
        print(json.dumps({"detail": environment["detail"]}), file=sys.stderr)
    write_junit(cases)
    (OUT / "run.json").write_text(json.dumps(environment, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"state": environment["state"], "tests": len(cases),
                      "failures": sum(v == "FAIL" for v in cases.values()),
                      "skipped": sum(v == "SKIPPED" for v in cases.values())}))
    return 0 if environment["state"] == "PASS" else 1


if __name__ == "__main__":
    sys.exit(main())

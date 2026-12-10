"""Offline prompt, geometry orchestration and local MCP checks; never starts Minecraft or a model service."""
from pathlib import Path
import json
import os
import shutil
import subprocess
import sys
import tempfile
import uuid

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "build/design-prompts-check"
JAVA_HOME = os.environ.get("JAVA_HOME")
JAVA = Path(JAVA_HOME) / "bin" if JAVA_HOME else Path(shutil.which("java") or "java").resolve().parent
GSON = next((Path.home() / ".gradle/caches/modules-2/files-2.1/com.google.code.gson/gson").rglob("gson-*.jar"))
OUT.mkdir(parents=True, exist_ok=True)
stubs = {
    "com/cheatprogram/core/Config.java": """package com.cheatprogram.core;
        public final class Config {
            public static boolean persistenceAllowed(){return true;}
            public static Object persistenceLock(){return Config.class;}
            public static java.nio.file.Path directory(){return java.nio.file.Path.of(System.getProperty("fixture.directory"));}
        }""",
    "com/cheatprogram/core/Lang.java": """package com.cheatprogram.core;
        public final class Lang {
            public static String t(String key,Object... args){return key;}
            public static boolean has(String key){return false;}
            public static String language(){return "en";}
        }""",
}
sources = []
for name, text in stubs.items():
    path = OUT / "stubs" / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, "utf-8")
    sources.append(path)
sources += [ROOT / f"src/main/java/com/cheatprogram/ai/{name}.java" for name in
            ("AiImage", "AiProtocol", "BuildingDesignWorkshop", "AiDesignExchange", "AiDesignPrompts")]
sources += [ROOT / f"verification/java/com/cheatprogram/ai/{name}.java" for name in
            ("BuildingDesignWorkshopCheck", "AiDesignPromptsCheck")]
classes = OUT / "classes"
classes.mkdir(exist_ok=True)
cp = os.pathsep.join(map(str, (classes, GSON, ROOT / "src/main/resources")))
subprocess.run([str(JAVA / "javac.exe"), "-encoding", "UTF-8", "-cp", cp, "-d", str(classes),
                *map(str, sources)], check=True)
for name in ("BuildingDesignWorkshopCheck", "AiDesignPromptsCheck"):
    with tempfile.TemporaryDirectory(prefix="caeduex-design-check-") as directory:
        subprocess.run([str(JAVA / "java.exe"), "-Djava.awt.headless=true", f"-Dfixture.directory={directory}",
                        "-cp", cp, "com.cheatprogram.ai." + name], check=True)

# Exercise the real stdio server with a non-house request and geometry.
server = ROOT / "src/main/resources/assets/cheatprogram/ai/design_mcp.py"
with tempfile.TemporaryDirectory(prefix="caeduex-design-stdio-") as directory:
    root = Path(directory)
    identity = str(uuid.uuid4())
    design = {"name": "Synthetic forest", "size": [5, 3, 1],
              "palette": [{"Name": "minecraft:air"}, {"Name": "minecraft:oak_log"}],
              "fills": [{"from": [0, 0, 0], "to": [0, 2, 0], "block": 1},
                        {"from": [4, 0, 0], "to": [4, 2, 0], "block": 1}]}
    request = {"version": 1, "id": identity, "kind": "building", "requirement": "Two separated trees",
               "instructions": "Use the requested subject and preserve gaps", "previousPlan": "", "imageCount": 0}
    (root / f"request-{identity}.json").write_text(json.dumps(request), "utf-8")
    messages = [
        {"jsonrpc": "2.0", "id": 1, "method": "initialize", "params": {"protocolVersion": "2025-06-18"}},
        {"jsonrpc": "2.0", "method": "notifications/initialized"},
        {"jsonrpc": "2.0", "id": 2, "method": "tools/call", "params": {
            "name": "get_design_request", "arguments": {"request_id": identity}}},
        {"jsonrpc": "2.0", "id": 3, "method": "tools/call", "params": {
            "name": "submit_design", "arguments": {"request_id": identity, "design": design}}},
        {"jsonrpc": "2.0", "id": 4, "method": "tools/call", "params": {
            "name": "get_design_request", "arguments": {"request_id": "../invalid"}}},
    ]
    response = subprocess.run([sys.executable, "-X", "utf8", str(server), "--root", directory],
                              input="\n".join(json.dumps(m) for m in messages) + "\n",
                              capture_output=True, text=True, encoding="utf-8", check=True)
    replies = {r["id"]: r for r in map(json.loads, response.stdout.splitlines())}
    assert replies[1]["result"]["protocolVersion"] == "2025-06-18"
    assert not replies[2]["result"]["isError"] and not replies[3]["result"]["isError"]
    returned = json.loads(replies[2]["result"]["content"][0]["text"])
    assert returned["requirement"] == request["requirement"]
    assert replies[4]["result"]["isError"]
    assert json.loads((root / f"result-{identity}.json").read_text("utf-8"))["design"] == design
    print("DESIGN_MCP_STDIO_PASS non-house request, geometry and air gaps preserved, traversal rejected")
print("ALL_DESIGN_OFFLINE_CHECKS_PASS")

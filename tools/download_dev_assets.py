"""HTTPS replacement for ForgeGradle 2.2's obsolete HTTP getAssets task.
Run setupDecompWorkspace -x getAssets first. Uses GRADLE_USER_HOME or ~/.gradle.
"""
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import os
from pathlib import Path
import urllib.request

root = Path(os.environ.get("GRADLE_USER_HOME", str(Path.home() / ".gradle"))) / "caches/minecraft/assets"
index = root / "indexes/1.11.json"
if not index.exists():
    raise SystemExit("Run ./gradlew setupDecompWorkspace -x getAssets first.")
objects = json.loads(index.read_text())["objects"]

def download(entry):
    name, meta = entry
    digest = meta["hash"]
    target = root / "objects" / digest[:2] / digest
    if target.exists() and hashlib.sha1(target.read_bytes()).hexdigest() == digest:
        return None
    for attempt in range(3):
        try:
            data = urllib.request.urlopen("https://resources.download.minecraft.net/" + digest[:2] + "/" + digest, timeout=40).read()
            if hashlib.sha1(data).hexdigest() != digest:
                raise ValueError("Asset hash mismatch")
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
            return None
        except Exception as error:
            if attempt == 2:
                return name + ": " + str(error)

with ThreadPoolExecutor(max_workers=8) as pool:
    failures = [result for result in pool.map(download, objects.items()) if result]
if failures:
    raise SystemExit("\n".join(failures))
print("Verified", len(objects), "Minecraft assets.")

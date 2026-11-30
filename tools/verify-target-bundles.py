"""Verify exact host versions, bytecode and embedded libraries in shared-source target artifacts."""
import argparse
import hashlib
import json
from pathlib import Path
import zipfile

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("--mc", action="append")
args = parser.parse_args()
targets = json.loads((root / "gradle/minecraft-targets.json").read_text())
version = next(line.split("=", 1)[1].strip() for line in (root / "gradle.properties").read_text().splitlines() if line.startswith("mod_version="))
reports = []
for mc in args.mc or [mc for mc, spec in targets.items() if spec["status"] == "available"]:
    spec = targets[mc]
    jar = root / "build/targets" / mc / "libs" / ("irl-cal-editor-" + version + "-" + mc + ".jar")
    with zipfile.ZipFile(jar) as archive:
        metadata = json.loads(archive.read("fabric.mod.json"))
        assert metadata["id"] == "irlcal_editor", metadata["id"]
        assert metadata["version"] == version + "-" + mc
        assert metadata["depends"]["minecraft"] == "=" + mc
        assert not any(name.startswith("META-INF/jars/bbs-") for name in archive.namelist())
        assert not any(name.startswith("META-INF/jars/irl-core") for name in archive.namelist())
        assert "LICENSE_" + archive.filename.split("/")[-1].rsplit("-", 2)[0] + ".md" in archive.namelist() or any(
            name.startswith("LICENSE_irl-cal-editor") for name in archive.namelist()
        ), "Missing root license in JAR"
        for lic in ["licenses/cal-editor.md", "licenses/icons.md", "licenses/irlite-core.md"]:
            assert lic in archive.namelist(), f"Missing {lic}"
        assert "assets/cal/blue_noise_128.raw" in archive.namelist(), "Missing bundled blue_noise_128.raw"
        for name in archive.namelist():
            if name.endswith(".class"):
                assert int.from_bytes(archive.read(name)[6:8], "big") <= spec["java"] + 44, name
        for config in ["cal.mixins.json", "cal.client.mixins.json", "irlite.client.mixins.json"]:
            mixins = json.loads(archive.read(config))
            assert mixins["compatibilityLevel"] == "JAVA_" + str(spec["java"])
            for name in mixins.get("mixins", []) + mixins.get("client", []):
                assert (mixins["package"] + "." + name).replace(".", "/") + ".class" in archive.namelist(), name
        assert "elgatopro300/irlcal/bbs/domain/replay/ReplayFrameState.class" in archive.namelist()
        assert "elgatopro300/irlcal/CALLightsClient.class" in archive.namelist()
        assert "elgatopro300/irlcal/core/light/FramePipeline.class" in archive.namelist()
        reports.append({"minecraft": mc, "jar": str(jar), "sha256": hashlib.sha256(jar.read_bytes()).hexdigest(), "status": "PASS"})
    print("PASS:", mc, "bundle, bytecode, unified core/bbs, licenses and metadata")
output = root / "build/refactor-bundles.json"
output.write_text(json.dumps(reports, indent=2) + "\n")

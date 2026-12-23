#!/usr/bin/env python3
"""Economy's full product-owned CI/release validation; no game or pack checkout."""
import hashlib
import json
import pathlib
from pathlib import Path
import subprocess
import sys
import tomllib
import zipfile
from test_execution_inventory import verify_execution
from archive_inventory import verify_mixins, verify_scrolls

ROOT = pathlib.Path(__file__).resolve().parents[1]
if not __debug__:
    raise RuntimeError("Archive validation requires Python assertions enabled")


def run(*args):
    subprocess.run([sys.executable, *map(str, args)], cwd=ROOT, check=True)


def bounded_tail(path, limit=6144):
    """Read only the end of a diagnostic file, never the whole file."""
    with path.open("rb") as stream:
        size = stream.seek(0, 2)
        stream.seek(max(0, size - limit))
        raw = stream.read(limit)
    decoded = raw.decode("utf-8", errors="replace")
    safe = "".join(c if c.isprintable() or c in "\n\t" else "?" for c in decoded)
    # Bound encoded output, including prefixes, and prevent workflow commands.
    excerpt = "\n".join("| " + line for line in safe.split("\n"))
    return "| " + excerpt.encode("utf-8")[-6144:].decode("utf-8", errors="ignore")


def run_checks(commands, output_dir, cwd=ROOT):
    output_dir.mkdir(parents=True, exist_ok=True)
    summary = output_dir / "summary.json"
    records = []
    def write_summary():
        summary.write_text(json.dumps(records, indent=2) + "\n", encoding="utf-8")

    # Remove only this runner's known generated files from previous local runs.
    for name, _ in commands:
        (output_dir / (name + ".log")).unlink(missing_ok=True)
    write_summary()
    for name, command in commands:
        log = output_dir / (name + ".log")
        with log.open("wb") as stream:
            result = subprocess.run(command, cwd=cwd, stdout=stream,
                                    stderr=subprocess.STDOUT, check=False)
        record = {"check": name, "exit": result.returncode,
                  "bytes": log.stat().st_size, "log": log.name}
        records.append(record)
        write_summary()
        print(f"{name}: exit={result.returncode}; diagnostic bytes={record['bytes']}; file={log.name}", flush=True)
        if result.returncode:
            print("Bounded failure excerpt (tail; may be truncated):", flush=True)
            print(bounded_tail(log), flush=True)
            result.check_returncode()


def pinned_jar(mods, slug):
    pin = tomllib.loads((ROOT / 'dependencies/economy-source/mods' / (slug + '.pw.toml')).read_text(encoding='utf-8'))
    return mods / pin['filename']


def candidate_evidence(mods):
    manifest = json.loads((ROOT / "dependencies/economy-source/provider-targets-20261204.json").read_text())
    for row in manifest["additional_validation_targets"] + manifest["staged_refresh"]["selected"]:
        jar = pinned_jar(mods, row["slug"])
        assert jar.name == row["filename"]
        for algorithm, expected in row["hashes"].items():
            with jar.open("rb") as stream:
                assert hashlib.file_digest(stream, algorithm).hexdigest() == expected, row["slug"]
        with jar.open("rb") as stream:
            actual = hashlib.file_digest(stream, "sha256").hexdigest()
        print("PASS candidate bytes", row["slug"], jar.name, "sha256", actual, flush=True)


def static(mods):
    candidate_evidence(mods)
    # Preserve all existing commands and their order; only output transport changes.
    commands = [
        ("audit-magic-provider-delta", [sys.executable, *map(str, ("tools/audit_magic_provider_delta.py", str(mods),))]),
        ("verify-converter-contract", [sys.executable, *map(str, ("tools/verify_converter_contract.py",))]),
        ("python-regression-tests", [sys.executable, *map(str, ("-m", "unittest", "discover", "-s", "tools", "-p", "test_*.py", "-v",))]),
        ("audit-goety-remainder-abi", [sys.executable, *map(str, ("tools/audit_goety_remainder_abi.py", str(mods),))]),
        ("audit-portable-anvil-abi", [sys.executable, *map(str, ("tools/audit_portable_anvil_abi.py", str(mods),))]),
        ("audit-portable-storage", [sys.executable, *map(str, ("tools/audit_portable_storage.py",))]),
        ("audit-portable-storage-abi", [sys.executable, *map(str, ("tools/audit_portable_storage_abi.py", str(mods),))]),
        ("audit-native-emc-link-offline", [sys.executable, *map(str, ("tools/audit_native_emc_link_offline.py", str(mods) + "/projectexpansion-1.21.1-1.0.6.jar",))]),
        ("audit-repair-talisman-charm", [sys.executable, *map(str, ("tools/audit_repair_talisman_charm.py", str(mods) + "/ProjectE-1.21.1-PE1.1.0.jar", str(mods) + "/Apotheosis-1.21.1-8.9.0.jar",))]),
        ("audit-potion-charm-recipe", [sys.executable, *map(str, ("tools/audit_potion_charm_recipe.py", str(mods) + "/Apotheosis-1.21.1-8.9.0.jar",))]),
        ("audit-multidose-flask-consumers", [sys.executable, *map(str, ("tools/audit_multidose_flask_consumers.py", pinned_jar(mods, "irons-spells-n-spellbooks"), pinned_jar(mods, "occultism"), pinned_jar(mods, "neovitae"),))]),
        ("audit-valuation-hook-abi", [sys.executable, *map(str, ("tools/audit_valuation_hook_abi.py", str(mods),))]),
        ("audit-emc-denomination", [sys.executable, *map(str, ("tools/audit_emc_denomination.py", str(mods),))]),
        ("audit-curious-scroll-abi", [sys.executable, *map(str, ("tools/audit_curious_scroll_abi.py", pinned_jar(mods, "curios"),))]),
        ("audit-op-converter", [sys.executable, *map(str, ("tools/audit-op-converter.py", pinned_jar(mods, "projecte-energy-converters"),))]),
    ]
    run_checks(commands, mods.parent / "diagnostics" / "static")
    print("PASS Economy source, Python regressions and native provider ABI checks")


def verify_library_dependency(dependencies, version):
    library = [dep for dep in dependencies if dep["modId"] == "tyr_library"]
    if (len(library) != 1 or library[0].get("type") != "required"
            or library[0].get("side") != "BOTH" or library[0].get("ordering") != "AFTER"
            or library[0].get("versionRange") != f"[{version},)"):
        raise ValueError(f"Expected one required Tyr Library dependency [{version},) on both sides")


def evidence(mods, build):
    root = ROOT
    files = sorted((build/"test-results/test").glob("TEST-*.xml"))
    totals = verify_execution(build / "verification/discovered-tests.json", files)
    assert totals["tests"] > 0 and not any(totals[k] for k in ("failures", "errors", "skipped")), totals
    assert any("ValuationProfilesTest" in p.name for p in files)
    jars = list((build/"libs").glob("*.jar"))
    assert len(jars) == 1, jars
    jar = jars[0]
    props = dict(line.split("=",1) for line in (root/"gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
    assert jar.name == props["mod_id"]+"-"+props["mod_version"]+".jar"
    pin = json.loads((root/"dependencies/tyr-library.json").read_text())
    assert pin["version"] == "0.2.1"
    with zipfile.ZipFile(jar) as z:
        meta = tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode("utf-8"))
        assert [(row["modId"],row["version"]) for row in meta["mods"]] == [(props["mod_id"],props["mod_version"])]
        assert meta["license"] == "MIT" and z.testzip() is None
        verify_library_dependency(meta["dependencies"][props["mod_id"]], pin["version"])
        assert not any(n.startswith("io/github/heatwaveqc/tyr/library/") or n.lower().endswith(".jar") for n in z.namelist())
        retired = ["ApothicPersonalFilterMixin","EidolonPersonalFilterMixin","PortableEnchantingOpenMixin","PortableEnchantingLegacyMenuMixin","PortableEnchantingLegacyBooksMixin","PortableAnvilOpenMixin"] 
        config = json.loads(z.read("tmm_economy.mixins.json"))
        assert not set(retired).intersection(config["mixins"] + config["client"])
        verify_mixins(root, z, meta, retired)
        assert "data/tmm_economy/recipe/arcane_discrimination.json" not in z.namelist()
        assert not {"improvableskills", "apothic_enchanting"}.intersection(d["modId"] for d in meta["dependencies"][props["mod_id"]])
        language = json.loads(z.read("assets/tmm_economy/lang/en_us.json"))
        reference = json.loads((root/"design/progression-transfer/en_us.json").read_text())
        assert not set(reference).intersection(language)
        # Original IDs remain stable; only Economy owns their active implementation.
        verify_scrolls(root, z)
        assert "io/github/heatwaveqc/tmm/economy/runtime/curios/CuriousScrollRegistration.class" in z.namelist()
        assert "tmm_economy_curious_layout.mixins.json" in z.namelist()
        assert z.read("assets/tyr_progression/textures/item/curious_scroll/parchment.png") == (root/"src/main/resources/assets/tyr_progression/textures/item/curious_scroll/parchment.png").read_bytes()
        for name in ("LICENSE","THIRD_PARTY_NOTICES.md","ASSET-CREDITS.md","BOTANIA-ASSET-LICENSE.md"):
            assert z.read(name) == (root/name).read_bytes()
            assert z.read("META-INF/"+name) == (root/name).read_bytes()
    run("tools/verify_storage_guard.py", "--module-jar", jar)
    run("tools/verify_client_dependency_closure.py", "--module-jar", jar,
        "--provider-jar", mods / "Jade-1.21.1-NeoForge-15.10.6.jar",
        "--pin", ROOT / "dependencies/economy-source/mods/jade.pw.toml")
    run("tools/verify_client_dependency_closure.py", "--module-jar", jar,
        "--provider-id", "titanium", "--provider-jar", pinned_jar(mods, "titanium"),
        "--pin", ROOT / "dependencies/economy-source/mods/titanium.pw.toml")
    print("PASS exact published Library, Economy JUnit, local JAR, notices and archive identity",
          json.dumps(dict(library=pin, junit=totals, jar=dict(name=jar.name,
              size=jar.stat().st_size, sha256=hashlib.sha256(jar.read_bytes()).hexdigest()))))


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "static":
        static(pathlib.Path(sys.argv[2]).resolve(strict=True))
    elif len(sys.argv) == 4 and sys.argv[1] == "evidence":
        evidence(pathlib.Path(sys.argv[2]).resolve(strict=True),
                 pathlib.Path(sys.argv[3]).resolve(strict=True))
    else:
        raise SystemExit("usage: verify_module_checks.py static <provider-dir> | evidence <provider-dir> <build-dir>")

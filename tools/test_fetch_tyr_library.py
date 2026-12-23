import hashlib
from pathlib import Path
import tempfile
import unittest
import zipfile

from fetch_tyr_library import verify
from verify_module_checks import verify_library_dependency


class LibraryPinTest(unittest.TestCase):
    def test_library_runtime_minimum(self):
        check = verify_library_dependency
        dep = {"modId": "tyr_library", "type": "required", "side": "BOTH",
               "ordering": "AFTER", "versionRange": "[0.2.1,)"}
        check([dep], "0.2.1")
        for deps in ([], [dep, dep], [dict(dep, type="optional")], [dict(dep, side="CLIENT")],
                     [dict(dep, ordering="NONE")], [dict(dep, versionRange="[0.2.1]")],
                     [dict(dep, versionRange="[0.2.0,)")], [dict(dep, versionRange="[0.3.0,)")]):
            with self.subTest(deps=deps), self.assertRaises(ValueError):
                check(deps, "0.2.1")

    def test_digest_and_identity(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "library.jar"
            with zipfile.ZipFile(path, "w") as jar:
                jar.writestr("META-INF/neoforge.mods.toml", '[[mods]]\nmodId="tyr_library"\nversion="0.1.0"\n')
            pin = {"version": "0.1.0", "source": "fixture",
                   "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
                   "size": path.stat().st_size}
            verify(path, pin)
            with self.assertRaises(ValueError):
                verify(path, dict(pin, version="0.2.0"))
            with self.assertRaises(ValueError):
                verify(path, dict(pin, sha256="0" * 64))
            with self.assertRaises(ValueError):
                verify(path, dict(pin, size=1))

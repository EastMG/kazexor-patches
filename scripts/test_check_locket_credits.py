"""Kiểm thử gói thiếu ghi công và kiểm thử phủ định tên nguồn."""
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
import warnings
from zipfile import ZipFile

from check_locket_credits import BUNDLE_NOTICES, check, CREDITS


class LocketCreditsTest(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        (self.root / "docs").mkdir()
        for name in ("NOTICE", "README.md", "THIRD_PARTY_NOTICES.md", "docs/UPSTREAM.md",
                     "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md"):
            (self.root / name).write_text("\n".join(CREDITS), encoding="utf8")
        app = {"slug": "locket", "historicalAttribution": {"repository": CREDITS[0]}}
        (self.root / "docs/provenance-registry.json").write_text(json.dumps({"applications": [app]}))
        self.bundle = self.root / "sample.mpp"
        for name in BUNDLE_NOTICES:
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            if not path.exists():
                path.write_text(name, encoding="utf8")
        self.pack(CREDITS)

    def pack(self, credits, omit=None):
        with ZipFile(self.bundle, "w") as archive:
            for name in BUNDLE_NOTICES:
                if name != omit:
                    archive.write(self.root / name, "META-INF/" + name)
            archive.writestr("extensions/locket.mpe", b"dex\n" + "\n".join(credits).encode())

    def test_bundle_notices(self):
        for name in BUNDLE_NOTICES:
            with self.subTest(name=name):
                self.pack(CREDITS, omit=name)
                with self.assertRaisesRegex(ValueError, "Thiếu hoặc trùng"):
                    check(self.root, self.bundle)
                with ZipFile(self.bundle, "a") as archive:
                    archive.writestr("META-INF/" + name, b"truncated")
                with self.assertRaisesRegex(ValueError, "không khớp"):
                    check(self.root, self.bundle)
                with warnings.catch_warnings(), ZipFile(self.bundle, "a") as archive:
                    warnings.simplefilter("ignore", UserWarning)
                    archive.write(self.root / name, "META-INF/" + name)
                with self.assertRaisesRegex(ValueError, "Thiếu hoặc trùng"):
                    check(self.root, self.bundle)

    def test_missing_credit(self):
        check(self.root, self.bundle)
        for credit in CREDITS:
            self.pack([c for c in CREDITS if c != credit])
            with self.assertRaises(ValueError):
                check(self.root, self.bundle)

    def test_reject_name_bans(self):
        test = self.root / "extensions/locket/src/test/Example.java"
        test.parent.mkdir(parents=True)
        for text in ('assertFalse(src.toLowerCase().contains("toidicakhia"));',
                     'val forbidden = listOf(\n"RyuuseiAkira", "abc")'):
            test.write_text(text)
            with self.assertRaises(ValueError):
                check(self.root, self.bundle)

    def test_missing_notice(self):
        (self.root / "NOTICE").write_text("")
        with self.assertRaises(ValueError):
            check(self.root, self.bundle)


if __name__ == "__main__":
    unittest.main()

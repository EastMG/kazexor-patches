"""Kiểm thử báo cáo độ phủ trung tâm hỗ trợ trên cây nguồn tạm."""
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

if __package__:
    from .support_center_gate import REQUIRED_APPS
else:
    from support_center_gate import REQUIRED_APPS

ROOT = Path(__file__).resolve().parents[1]


class SupportCenterTest(unittest.TestCase):
    def test_reports_actual_wiring_and_contact(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            shared = Path("shared-ui/src/main/java/app/zaxor/aurora")
            files = [shared / (name + ".java") for name in (
                "AuroraSupportConfig", "AuroraHubChrome", "AuroraRedactor",
                "AuroraDiagnosticReport", "AuroraSupportCenterDialog")]
            files.extend(Path(f) for paths in REQUIRED_APPS.values() for f in paths)
            for file in files:
                (root / file).parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(ROOT / file, root / file)

            def check(code):
                proc = subprocess.run([sys.executable, str(ROOT / "scripts/support_center_gate.py"),
                                       "--root", tmp, "--strict", "--json"],
                                      capture_output=True, text=True, timeout=30)
                self.assertEqual(proc.returncode, code, proc.stderr)
                return json.loads(proc.stdout)

            result = check(0)
            self.assertEqual(result["apps_verified"], len(REQUIRED_APPS))
            self.assertTrue(result["telegram_configured"])
            config = root / shared / "AuroraSupportConfig.java"
            config.write_text(config.read_text(encoding="utf-8").replace(
                "https://t.me/NguyenNgocAnhTu", ""), encoding="utf-8")
            self.assertFalse(check(0)["telegram_configured"])

            (root / "extensions/sample/src/main").mkdir(parents=True)
            for name in REQUIRED_APPS["locket"]:
                (root / name).write_text(
                    "// AuroraSupportCenterDialog.show( AuroraLanguagePickerDialog.show( applyLayoutDirection(",
                    encoding="utf-8")
            failed = check(1)
            self.assertEqual(failed["apps_verified"], len(REQUIRED_APPS) - 1)
            self.assertEqual(failed["apps_total"], len(REQUIRED_APPS) + 1)
            self.assertFalse(any(failed["app_coverage"]["locket"].values()))
            self.assertTrue(any("[sample]" in error for error in failed["errors"]))


if __name__ == "__main__":
    unittest.main()

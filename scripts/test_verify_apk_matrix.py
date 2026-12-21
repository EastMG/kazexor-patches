from contextlib import redirect_stderr, redirect_stdout
import io
import unittest
from pathlib import Path
from subprocess import CompletedProcess
from unittest.mock import patch

if __package__:
    from .verify_apk_matrix import run_aapt2_badging, verify, verify_manifest
else:
    from verify_apk_matrix import run_aapt2_badging, verify, verify_manifest


class MatrixTest(unittest.TestCase):
    patches = [{"name": "A", "default": True, "compatiblePackages": [
        {"packageName": "test.app", "targets": [{"version": "1.0"}]}]}]
    log = "INFO: Filtering patches for test.app v1.0...\nINFO: Applied: A\nINFO: Saved to test.apk"

    def test_badging_reads_both_minimum_sdk_labels(self):
        for label in ("minSdkVersion", "sdkVersion"):
            with self.subTest(label=label):
                output = f"targetSdkVersion:'36'\n{label}:'32'\n"
                with patch("subprocess.run", return_value=CompletedProcess([], 0, output)):
                    info = run_aapt2_badging("aapt2", Path("test.apk"))
                self.assertEqual(info["minSdk"], 32)
                self.assertEqual(info["targetSdk"], 36)

    def test_default_output_requires_original_identity_and_compatible_device(self):
        package = "com.locket.Locket"
        info = {"aapt2Ok": True, "packageName": package, "versionName": "2.6.2", "minSdk": 32}
        verify_manifest(info, package, "2.6.2", 32)
        verify_manifest(info, package, "2.6.2")
        with self.assertRaisesRegex(ValueError, "API 32"):
            verify_manifest(info, package, "2.6.2", 31)
        for change in ({"packageName": package + ".morphe"}, {"packageName": package + ".x0r"},
                       {"versionName": "2.6.0"}, {"aapt2Ok": False}, {"minSdk": None}):
            with self.subTest(change=change), self.assertRaises(ValueError):
                verify_manifest({**info, **change}, package, "2.6.2", 35)

    def test_exact(self):
        self.assertEqual(verify(self.log, self.patches), ("test.app", "1.0", 1))

    def test_split_requires_correct_device(self):
        patches = [{"name": "A", "default": True, "compatiblePackages": [
            {"packageName": "com.zing.zalo", "targets": [{"version": "26.12.01"}]}]}]
        log = ("Merging split APK bundle\nERROR: AppTarget '26.12.01' of Zalo declares minSdk = 26, "
               "but the APK declares minSdkVersion 32, ...\n"
               + self.log.replace("test.app v1.0", "com.zing.zalo v26.12.01"))
        for api in (None, 26, 31):
            with self.assertRaises(ValueError):
                verify(log, patches, api)
        message = "Cảnh báo: bộ split Zalo yêu cầu API 32. Chưa kiểm chứng bản phổ thông API 26."
        for encoding in ("cp1252", "utf-8"):
            with self.subTest(encoding=encoding), io.TextIOWrapper(
                io.BytesIO(), encoding=encoding
            ) as warning, redirect_stdout(io.StringIO()) as output, redirect_stderr(warning):
                self.assertEqual(verify(log, patches, 32)[2], 1)
                warning.flush()
                self.assertEqual(warning.encoding, encoding)
                self.assertEqual(warning.buffer.getvalue().decode("utf-8").strip(), message)
                self.assertEqual(output.getvalue(), "")
        with redirect_stderr(io.StringIO()) as warning:
            self.assertEqual(verify(log, patches, 32)[2], 1)
            self.assertEqual(warning.getvalue().strip(), message)
        with self.assertRaises(ValueError):
            verify(log.replace("ERROR:", "SEVERE:"), patches, 35)
        with self.assertRaises(ValueError):
            verify(log + "\nERROR: unrelated", patches, 35)

    def test_saved_apk_without_compatible_patches(self):
        log = self.log.replace("test.app v1.0", "com.locket.Locket v2.6.2").replace(
            "INFO: Applied: A", "INFO: Skipping A: incompatible with com.locket.Locket 2.6.2")
        with self.assertRaisesRegex(ValueError, "com[.]locket[.]Locket 2[.]6[.]2: .*áp dụng 0"):
            verify(log, self.patches)

    def test_windows_line_endings(self):
        self.assertEqual(verify(self.log.replace("\n", "\r\n"), self.patches), ("test.app", "1.0", 1))

    def test_rejects_drift(self):
        for log in (self.log.replace("v1.0", "v2.0"), self.log.replace("Applied: A", "Applied: B"),
                    self.log + "\nINFO: Applied: A", self.log + "\nERROR: failed", self.log + "\nSEVERE: failed",
                    self.log.split("Saved")[0]):
            with self.subTest(log=log), self.assertRaises(ValueError):
                verify(log, self.patches)


if __name__ == "__main__":
    unittest.main()

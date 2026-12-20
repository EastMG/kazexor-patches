from contextlib import redirect_stderr, redirect_stdout
import io
import unittest

from verify_apk_matrix import verify


class MatrixTest(unittest.TestCase):
    patches = [{"name": "A", "default": True, "compatiblePackages": [
        {"packageName": "test.app", "targets": [{"version": "1.0"}]}]}]
    log = "INFO: Filtering patches for test.app v1.0...\nINFO: Applied: A\nINFO: Saved to test.apk"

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
        warning = io.StringIO()
        with io.TextIOWrapper(io.BytesIO(), encoding="cp1252") as output:
            with redirect_stdout(output), redirect_stderr(warning):
                self.assertEqual(verify(log, patches, 32)[2], 1)
            self.assertEqual(output.tell(), 0)
        self.assertIn("Cảnh báo", warning.getvalue())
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

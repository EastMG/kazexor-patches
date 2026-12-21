"""Đối chiếu bản vá mặc định của từng APK cục bộ. Không cài đặt hoặc gửi APK."""
import argparse
import json
from pathlib import Path
import re
import subprocess
import sys
import tempfile

if __package__:
    from .rea_verify_apks import find_sdk_tool, run_aapt2_badging
else:
    from rea_verify_apks import find_sdk_tool, run_aapt2_badging


def _print_warning(message):
    # Giữ nguyên cấu hình stderr của chương trình gọi và hỗ trợ cả StringIO.
    stream = sys.stderr
    if hasattr(stream, "buffer") and stream.encoding != "utf-8":
        stream.flush()
        stream.buffer.write((message + "\n").encode("utf-8"))
        stream.buffer.flush()
    else:
        print(message, file=stream)


def verify(log, patches, device_api=None):
    log = log.replace("\r\n", "\n")
    targets = re.findall(r"Filtering patches for (\S+) v(\S+)\.\.\.", log)
    if len(targets) != 1 or "INFO: Saved to " not in log:
        raise ValueError("Nhật ký không hoàn chỉnh hoặc vá thất bại")
    package, version = targets[0]
    split_warning = False
    for level, error in re.findall(r"^(ERROR|SEVERE): (.*)$", log, re.M):
        # Xem docs/APK_SOURCE_VERIFICATION.md. Chỉ chấp nhận đúng biến thể đã biết.
        if (level == "ERROR" and package == "com.zing.zalo" and version == "26.12.01"
                and "Merging split APK bundle" in log
                and error.startswith("AppTarget '26.12.01' of Zalo declares minSdk = 26, "
                                     "but the APK declares minSdkVersion 32,")):
            if device_api is None or device_api < 32:
                raise ValueError("Bộ split Zalo này yêu cầu API 32. Cần chỉ rõ --device-api phù hợp.")
            split_warning = True
        else:
            raise ValueError(f"{package} {version}: Morphe báo lỗi. Xem nhật ký cục bộ.")
    expected = {
        patch["name"] for patch in patches if patch.get("default")
        for app in patch.get("compatiblePackages") or [] if app["packageName"] == package
        for target in app.get("targets") or []
        if target.get("version") == version and not target.get("isExperimental")
    }
    applied = re.findall(r"^INFO: Applied: (.+)$", log, re.M)
    if not expected:
        raise ValueError(f"{package} {version}: danh mục không có bản vá mặc định ổn định "
                         f"cho phiên bản này. Morphe đã áp dụng {len(applied)} bản vá.")
    if set(applied) != expected or len(applied) != len(expected):
        raise ValueError(f"{package} {version}: cần {len(expected)}, nhận {len(applied)}, "
                         f"thiếu {sorted(expected - set(applied))}, dư {sorted(set(applied) - expected)}")
    if split_warning:
        _print_warning("Cảnh báo: bộ split Zalo yêu cầu API 32. Chưa kiểm chứng bản phổ thông API 26.")
    return package, version, len(expected)


def verify_manifest(info, package, version, device_api=None):
    if not info.get("aapt2Ok") or not info.get("minSdk"):
        raise ValueError("Không đọc được manifest hoặc mức API tối thiểu của APK đầu ra.")
    if info.get("packageName") != package or info.get("versionName") != version:
        raise ValueError(f"APK mặc định phải giữ tên gói {package} và phiên bản {version}.")
    if device_api is not None and device_api < info["minSdk"]:
        raise ValueError(f"{package} {version} yêu cầu API {info['minSdk']}, máy thử dùng API {device_api}.")


def main():
    for stream in (sys.stdout, sys.stderr):
        if hasattr(stream, "reconfigure"):
            stream.reconfigure(encoding="utf-8", errors="backslashreplace")
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--device-api", type=int)
    parser.add_argument("--aapt2", help="Đường dẫn aapt2 của Android SDK Build Tools")
    parser.add_argument("--cli", type=Path, required=True)
    parser.add_argument("--bundle", type=Path, required=True)
    parser.add_argument("--catalog", type=Path, required=True)
    parser.add_argument("apk", type=Path, nargs="+")
    args = parser.parse_args()
    aapt2 = args.aapt2 or find_sdk_tool("aapt2")
    if not aapt2:
        parser.error("Không tìm thấy aapt2. Cần đặt ANDROID_HOME hoặc chỉ rõ --aapt2.")
    patches = json.loads(args.catalog.read_text(encoding="utf-8"))["patches"]
    for apk in args.apk:
        with tempfile.TemporaryDirectory() as folder:
            output = Path(folder) / "validated.apk"
            process = subprocess.run([
                "java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-jar", str(args.cli), "patch", "--validate", "--unsigned",
                "-p", str(args.bundle), "-o", str(output), str(apk),
            ], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
                encoding="utf-8", errors="replace", timeout=600)
            if process.returncode or not output.is_file() or not output.stat().st_size:
                raise SystemExit(f"{apk.name}: Morphe không tạo được APK. Kiểm tra phiên bản và các split.")
            try:
                result = verify(process.stdout, patches, args.device_api)
                verify_manifest(run_aapt2_badging(aapt2, output), result[0], result[1], args.device_api)
            except (ValueError, OSError, subprocess.TimeoutExpired) as error:
                raise SystemExit(f"{apk.name}: {error}") from error
            print(*result, flush=True)


if __name__ == "__main__":
    main()

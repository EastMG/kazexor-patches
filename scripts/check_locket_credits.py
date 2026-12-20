"""Kiểm tra ghi công lịch sử trong tài liệu, kiểm thử và gói Locket."""
import argparse
import hashlib
import json
from pathlib import Path
import re
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
MORPHE_FILES = {
    "licenses/morphe-patches.txt": "640950d68b69f45e1f05b58d796a0b11e818ee1cca69d56b103d6503d2c7047d",
    "licenses/morphe-patcher.txt": "d7622f380f22840b1a812b83acc2e2fcfa6134e59bbda2b19f6ce85cc86d1cf0",
    "licenses/morphe-patches-template.txt": "a22a6e13b1b08b1976a272a5327a7cb1a8d6d45cb45fedc78ab57df593309da4",
    "licenses/morphe-patches-gradle-plugin.txt": "83186a631636d336c4969e4d1c576bcb83088f31edb17a8c89c2ad74c725df72"
}
BUNDLE_NOTICES = ("LICENSE", "NOTICE", "THIRD_PARTY_NOTICES.md", "licenses/Liquid-Glass-Android-MIT.txt", *MORPHE_FILES)
DOCUMENT_CREDITS = (
    "https://github.com/toidicakhia/morphe-app-patches",
    "Copyright (C) 2026 toidicakhia",
    "https://github.com/RyuuseiAkira/locket-patches",
    "Copyright (C) 2026 RyuuseiAkira",
)
CREDITS = DOCUMENT_CREDITS + (
    "The current feature lookup uses code from RyuuseiAkira.",
    "Bảng tra tính năng hiện tại kế thừa mã của RyuuseiAkira.",
    "https://www.gnu.org/licenses/gpl-3.0.html",
)


def check(root, bundle):
    docs = ("NOTICE", "THIRD_PARTY_NOTICES.md", "README.md", "docs/UPSTREAM.md",
            "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md")
    for name in docs:
        text = (root / name).read_text("utf8")
        for credit in DOCUMENT_CREDITS:
            if credit not in text:
                raise ValueError(f"{name} thiếu {credit}")
    registry = json.loads((root / "docs/provenance-registry.json").read_text("utf8"))
    app = next(a for a in registry["applications"] if a["slug"] == "locket")
    if app["historicalAttribution"]["repository"] != CREDITS[0]:
        raise ValueError("Thiếu ghi công lịch sử Locket")
    for base in ("patches/src/test", "extensions/locket/src/test"):
        for path in (root / base).rglob("*"):
            if "locket" not in path.parts or path.suffix not in (".kt", ".java"):
                continue
            text = path.read_text("utf8")
            for expr in re.findall(r"(?i)(?:assertFalse|forbidden\w*\s*=\s*listOf)\s*\((?:[^()]|\([^()]*\))*\)", text):
                if re.search("toidicakhia|RyuuseiAkira", expr, re.I):
                    raise ValueError(f"Kiểm tra phủ định tên nguồn trong {path}")
    with ZipFile(bundle) as z:
        for source in BUNDLE_NOTICES:
            entry = "META-INF/" + source
            if z.namelist().count(entry) != 1:
                raise ValueError(f"Thiếu hoặc trùng {entry}")
            expected = (root / source).read_bytes()
            if not expected.strip() or z.read(entry) != expected:
                raise ValueError(f"Nội dung {entry} không khớp với tệp nguồn")
        notices = []
        combined = (root / "NOTICE").read_text("utf8")
        for path, digest in MORPHE_FILES.items():
            raw = (root / path).read_bytes()
            if hashlib.sha256(raw).hexdigest() != digest:
                raise ValueError(f"Sai mã băm thông báo {path}")
            if raw.decode("utf8").strip() not in combined:
                raise ValueError(f"NOTICE thiếu nội dung {path}")
            notices.append(raw)
        for app_name in ("locket", "zalo"):
            name = f"extensions/{app_name}.mpe"
            if z.namelist().count(name) != 1:
                raise ValueError(f"Thiếu hoặc trùng {name}")
            data = z.read(name)
            if not data.startswith(b"dex\n"):
                raise ValueError(f"Sai định dạng DEX của {name}")
            for path, raw in zip(MORPHE_FILES, notices):
                if raw not in data:
                    raise ValueError(f"{name} thiếu {path}")
            if app_name == "locket":
                # The plugin license also contains the GPL URL. Check the app's credit separately.
                for raw in notices:
                    data = data.replace(raw, b"")
                for credit in CREDITS:
                    if credit.encode() not in data:
                        raise ValueError(f"{name} thiếu {credit}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("bundle", type=Path, nargs="?")
    bundle = parser.parse_args().bundle
    if bundle is None:
        version = json.loads((ROOT / "patches-list.json").read_text("utf8"))["version"]
        bundle = ROOT / f"patches/build/libs/patches-{version}.mpp"
    check(ROOT, bundle)
    print("PASS Morphe and Locket credits")

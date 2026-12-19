"""Kiểm tra ghi công lịch sử trong tài liệu, kiểm thử và gói Locket."""
import argparse
import json
from pathlib import Path
import re
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
BUNDLE_NOTICES = ("LICENSE", "NOTICE", "THIRD_PARTY_NOTICES.md", "licenses/Liquid-Glass-Android-MIT.txt")
CREDITS = (
    "https://github.com/toidicakhia/morphe-app-patches",
    "Copyright (C) 2026 toidicakhia",
    "https://github.com/RyuuseiAkira/locket-patches",
    "https://www.gnu.org/licenses/gpl-3.0.html",
)


def check(root, bundle):
    docs = ("NOTICE", "THIRD_PARTY_NOTICES.md", "README.md", "docs/UPSTREAM.md",
            "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md")
    for name in docs:
        text = (root / name).read_text("utf8")
        for credit in CREDITS[:3]:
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
        name = "extensions/locket.mpe"
        if z.namelist().count(name) != 1:
            raise ValueError("Thiếu hoặc trùng phần mở rộng Locket")
        data = z.read(name)
        if not data.startswith(b"dex\n"):
            raise ValueError("Sai định dạng DEX")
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
    print("PASS Locket credits")

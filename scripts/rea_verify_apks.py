#!/usr/bin/env python3
"""
KazeXor REA — Stock APK Verifier & Manifest Builder.

Verifies all 19 mandatory baseline stock APKs under apks/<slug>/base.apk
(plus stock split APKs in the same directory, excluding any patched APKs).
Extracts packageName, versionName, versionCode, minSdk, targetSdk, ABIs,
DEX count, native libraries, signing certificate SHA-256, and file SHA-256.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import zipfile
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone
from typing import Any, Dict, List, Optional

ROOT = pathlib.Path(__file__).resolve().parents[1]

BASELINE_19: List[Dict[str, Any]] = [
    {"id": 1, "slug": "warp1111", "appName": "1.1.1.1 WARP", "apkRelPath": "apks/warp1111/base.apk", "expectedPackage": "com.cloudflare.onedotonedotonedotone", "expectedVersionName": "6.38.12", "expectedVersionCode": 5722},
    {"id": 2, "slug": "booking", "appName": "Booking", "apkRelPath": "apks/booking/base.apk", "expectedPackage": "com.booking", "expectedVersionName": "71.8", "expectedVersionCode": 32253},
    {"id": 3, "slug": "capcut", "appName": "CapCut", "apkRelPath": "apks/capcut/base.apk", "expectedPackage": "com.lemon.lvoverseas", "expectedVersionName": "20.6.0", "expectedVersionCode": 20601600},
    {"id": 4, "slug": "duolingo", "appName": "Duolingo", "apkRelPath": "apks/duolingo/base.apk", "expectedPackage": "com.duolingo", "expectedVersionName": "6.108.3", "expectedVersionCode": 2514},
    {"id": 5, "slug": "facebook", "appName": "Facebook", "apkRelPath": "apks/facebook/base.apk", "expectedPackage": "com.facebook.katana", "expectedVersionName": "590.1.0.55.111", "expectedVersionCode": 708024990},
    {"id": 6, "slug": "fblite", "appName": "Facebook Lite", "apkRelPath": "apks/fblite/base.apk", "expectedPackage": "com.facebook.lite", "expectedVersionName": "542.0.0.7.103", "expectedVersionCode": 517801948},
    {"id": 7, "slug": "maps", "appName": "Google Maps", "apkRelPath": "apks/maps/base.apk", "expectedPackage": "com.google.android.apps.maps", "expectedVersionName": "26.49.00.1032234246", "expectedVersionCode": 1068916962},
    {"id": 8, "slug": "photos", "appName": "Google Photos", "apkRelPath": "apks/photos/base.apk", "expectedPackage": "com.google.android.apps.photos", "expectedVersionName": "8.4.0.1038368332", "expectedVersionCode": 52841733},
    {"id": 9, "slug": "instagram", "appName": "Instagram", "apkRelPath": "apks/instagram/base.apk", "expectedPackage": "com.instagram.android", "expectedVersionName": "459.0.0.47.68", "expectedVersionCode": 386513489},
    {"id": 10, "slug": "locket", "appName": "Locket Widget", "apkRelPath": "apks/locket/base.apk", "expectedPackage": "com.locket.Locket", "expectedVersionName": "2.5.0", "expectedVersionCode": 678},
    {"id": 11, "slug": "messenger", "appName": "Messenger", "apkRelPath": "apks/messenger/base.apk", "expectedPackage": "com.facebook.orca", "expectedVersionName": "590.0.0.61.199", "expectedVersionCode": 348023597},
    {"id": 12, "slug": "netflix", "appName": "Netflix", "apkRelPath": "apks/netflix/base.apk", "expectedPackage": "com.netflix.mediaclient", "expectedVersionName": "9.95.0 build 3 74836", "expectedVersionCode": 74836},
    {"id": 13, "slug": "reddit", "appName": "Reddit", "apkRelPath": "apks/reddit/base.apk", "expectedPackage": "com.reddit.frontpage", "expectedVersionName": "2026.50.0", "expectedVersionCode": 2650001},
    {"id": 14, "slug": "soundcloud", "appName": "SoundCloud", "apkRelPath": "apks/soundcloud/base.apk", "expectedPackage": "com.soundcloud.android", "expectedVersionName": "2026.12.04-release", "expectedVersionCode": 384070},
    {"id": 15, "slug": "spotify", "appName": "Spotify", "apkRelPath": "apks/spotify/base.apk", "expectedPackage": "com.spotify.music", "expectedVersionName": "9.2.8.2987", "expectedVersionCode": 149442989},
    {"id": 16, "slug": "threads", "appName": "Threads", "apkRelPath": "apks/threads/base.apk", "expectedPackage": "com.instagram.barcelona", "expectedVersionName": "459.0.0.50.69", "expectedVersionCode": 512908289},
    {"id": 17, "slug": "tinder", "appName": "Tinder", "apkRelPath": "apks/tinder/base.apk", "expectedPackage": "com.tinder", "expectedVersionName": "17.47.0", "expectedVersionCode": 17470025},
    {"id": 18, "slug": "waze", "appName": "Waze", "apkRelPath": "apks/waze/base.apk", "expectedPackage": "com.waze", "expectedVersionName": "5.30.0.0", "expectedVersionCode": 1030761},
    {"id": 19, "slug": "zalo", "appName": "Zalo", "apkRelPath": "apks/zalo/base.apk", "expectedPackage": "com.zing.zalo", "expectedVersionName": "26.12.01", "expectedVersionCode": None},
]


def find_sdk_tool(name: str) -> Optional[str]:
    direct = shutil.which(name)
    if direct:
        return direct
    candidates = []
    for env_var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        val = os.environ.get(env_var)
        if val:
            candidates.append(pathlib.Path(val))
    local_app = os.environ.get("LOCALAPPDATA")
    if local_app:
        candidates.append(pathlib.Path(local_app) / "Android" / "Sdk")
    for sdk in candidates:
        bt = sdk / "build-tools"
        if bt.is_dir():
            versions = sorted(bt.iterdir(), reverse=True)
            for v in versions:
                for ext in (".exe", ".bat", ""):
                    p = v / f"{name}{ext}"
                    if p.is_file():
                        return str(p)
    return None


def sha256_file(path: pathlib.Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def run_aapt2_badging(aapt2: str, apk_path: pathlib.Path) -> Dict[str, Any]:
    proc = subprocess.run(
        [aapt2, "dump", "badging", str(apk_path)],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=60,
    )
    out = proc.stdout
    info: Dict[str, Any] = {
        "aapt2Ok": proc.returncode == 0,
        "packageName": None,
        "versionCode": None,
        "versionName": None,
        "minSdk": None,
        "targetSdk": None,
        "compileSdkVersion": None,
        "applicationLabel": None,
        "launchableActivity": None,
        "nativeCodes": [],
        "permissionsCount": 0,
        "permissions": [],
    }
    m = re.search(r"package:\s+name='([^']+)'\s+versionCode='(\d+)'\s+versionName='([^']*)'", out)
    if m:
        info["packageName"] = m.group(1)
        info["versionCode"] = int(m.group(2))
        info["versionName"] = m.group(3)
    m = re.search(r"compileSdkVersion='(\d+)'", out)
    if m:
        info["compileSdkVersion"] = int(m.group(1))
    m = re.search(r"sdkVersion:'(\d+)'", out)
    if m:
        info["minSdk"] = int(m.group(1))
    m = re.search(r"targetSdkVersion:'(\d+)'", out)
    if m:
        info["targetSdk"] = int(m.group(1))
    m = re.search(r"application-label:'([^']*)'", out)
    if m:
        info["applicationLabel"] = m.group(1)
    m = re.search(r"launchable-activity:\s+name='([^']+)'", out)
    if m:
        info["launchableActivity"] = m.group(1)
    m = re.search(r"native-code:\s+(.+)", out)
    if m:
        info["nativeCodes"] = re.findall(r"'([^']+)'", m.group(1))
    perms = re.findall(r"uses-permission:\s+name='([^']+)'", out)
    info["permissions"] = sorted(set(perms))
    info["permissionsCount"] = len(info["permissions"])
    return info


def run_apksigner_certs(apksigner: Optional[str], apk_path: pathlib.Path) -> Dict[str, Any]:
    if not apksigner:
        return {"verified": None, "signers": [], "error": "apksigner not found"}
    cmd = [apksigner, "verify", "--print-certs", "--verbose", str(apk_path)]
    if apksigner.lower().endswith(".bat"):
        cmd = ["cmd", "/c"] + cmd
    try:
        proc = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            encoding="utf-8",
            errors="replace",
            timeout=90,
        )
    except subprocess.TimeoutExpired:
        return {"verified": False, "signers": [], "error": "apksigner timeout"}
    combined = proc.stdout + "\n" + proc.stderr
    schemes = {}
    for v in (1, 2, 3, 4):
        m = re.search(rf"Verified using v{v} scheme.*:\s*(true|false)", combined)
        if m:
            schemes[f"v{v}"] = m.group(1) == "true"
    dns = re.findall(r"(?:^|\n)(Signer[^\n:]*|Source Stamp Signer) certificate DN:\s*(.+)", combined)
    sha256s = re.findall(r"(?:^|\n)(?:Signer[^\n:]*|Source Stamp Signer) certificate SHA-256 digest:\s*([0-9a-fA-F]{64})", combined)
    sha1s = re.findall(r"(?:^|\n)(?:Signer[^\n:]*|Source Stamp Signer) certificate SHA-1 digest:\s*([0-9a-fA-F]{40})", combined)
    signers = []
    for idx in range(max(len(dns), len(sha256s))):
        role = dns[idx][0].strip() if idx < len(dns) else f"Signer #{idx + 1}"
        signers.append({
            "role": role,
            "dn": dns[idx][1].strip() if idx < len(dns) else None,
            "sha256": sha256s[idx].lower() if idx < len(sha256s) else None,
            "sha1": sha1s[idx].lower() if idx < len(sha1s) else None,
        })
    return {
        "verified": proc.returncode == 0,
        "schemes": schemes,
        "signers": signers,
        "error": None if proc.returncode == 0 else proc.stderr.strip()[:300],
    }


def inspect_apk_zip(apk_path: pathlib.Path) -> Dict[str, Any]:
    dex_files: List[str] = []
    native_libs: Dict[str, List[str]] = {}
    assets_count = 0
    res_count = 0
    has_manifest = False
    has_resources_arsc = False
    zip_ok = True
    zip_error = None
    total_entries = 0
    try:
        with zipfile.ZipFile(apk_path, "r") as zf:
            infos = zf.infolist()
            total_entries = len(infos)
            for zi in infos:
                name = zi.filename
                if name == "AndroidManifest.xml":
                    has_manifest = True
                elif name == "resources.arsc":
                    has_resources_arsc = True
                elif re.fullmatch(r"classes\d*\.dex", name):
                    dex_files.append(name)
                elif name.startswith("lib/") and name.endswith(".so"):
                    parts = name.split("/")
                    if len(parts) >= 3:
                        abi = parts[1]
                        native_libs.setdefault(abi, []).append(parts[-1])
                elif name.startswith("assets/"):
                    assets_count += 1
                elif name.startswith("res/"):
                    res_count += 1
    except Exception as exc:
        zip_ok = False
        zip_error = str(exc)
    return {
        "zipOk": zip_ok,
        "zipError": zip_error,
        "totalEntries": total_entries,
        "hasManifest": has_manifest,
        "hasResourcesArsc": has_resources_arsc,
        "dexCount": len(dex_files),
        "dexFiles": sorted(dex_files),
        "abis": sorted(native_libs.keys()),
        "nativeLibCounts": {abi: len(libs) for abi, libs in sorted(native_libs.items())},
        "nativeLibs": {abi: sorted(libs) for abi, libs in sorted(native_libs.items())},
        "assetsCount": assets_count,
        "resEntriesCount": res_count,
    }


def verify_one(spec: Dict[str, Any], aapt2: str, apksigner: Optional[str]) -> Dict[str, Any]:
    apk_path = ROOT / spec["apkRelPath"]
    app_dir = apk_path.parent
    issues: List[str] = []
    warnings: List[str] = []

    if not apk_path.is_file():
        return {
            **spec,
            "status": "FAIL",
            "issues": [f"Missing base APK: {spec['apkRelPath']}"],
            "warnings": [],
        }

    size_bytes = apk_path.stat().st_size
    base_sha256 = sha256_file(apk_path)
    badging = run_aapt2_badging(aapt2, apk_path)
    zip_info = inspect_apk_zip(apk_path)
    sig_info = run_apksigner_certs(apksigner, apk_path)

    # Discover split APKs in same directory (ignore patched APKs)
    splits: List[Dict[str, Any]] = []
    ignored_patched: List[str] = []
    for f in sorted(app_dir.glob("*.apk")):
        if f.name == "base.apk":
            continue
        if "patches-" in f.name.lower() or "patched" in f.name.lower():
            ignored_patched.append(f.name)
            warnings.append(f"Ignored patched APK in stock dir: {f.name}")
            continue
        s_zip = inspect_apk_zip(f)
        splits.append({
            "fileName": f.name,
            "relPath": f.relative_to(ROOT).as_posix(),
            "sizeBytes": f.stat().st_size,
            "sha256": sha256_file(f),
            "dexCount": s_zip["dexCount"],
            "abis": s_zip["abis"],
            "nativeLibCounts": s_zip["nativeLibCounts"],
            "assetsCount": s_zip["assetsCount"],
            "resEntriesCount": s_zip["resEntriesCount"],
            "zipOk": s_zip["zipOk"],
        })

    # Combine ABIs & native libs across base + splits
    all_abis = set(zip_info["abis"])
    all_native_libs: Dict[str, List[str]] = {k: list(v) for k, v in zip_info["nativeLibs"].items()}
    total_dex_count = zip_info["dexCount"]
    for sp in splits:
        all_abis.update(sp["abis"])
        total_dex_count += sp["dexCount"]
        sp_path = ROOT / sp["relPath"]
        sp_z = inspect_apk_zip(sp_path)
        for abi, libs in sp_z["nativeLibs"].items():
            all_native_libs.setdefault(abi, [])
            for lib in libs:
                if lib not in all_native_libs[abi]:
                    all_native_libs[abi].append(lib)
    for abi in all_native_libs:
        all_native_libs[abi].sort()

    # Validate against baseline expectations
    if not zip_info["zipOk"] or not zip_info["hasManifest"]:
        issues.append("Corrupt APK or missing AndroidManifest.xml")
    if zip_info["dexCount"] == 0:
        issues.append("Base APK contains 0 classes*.dex files")
    if not badging["aapt2Ok"]:
        issues.append("aapt2 dump badging failed")
    if badging["packageName"] != spec["expectedPackage"]:
        issues.append(f"Package mismatch: expected {spec['expectedPackage']}, got {badging['packageName']}")
    if badging["versionName"] != spec["expectedVersionName"]:
        issues.append(f"versionName mismatch: expected {spec['expectedVersionName']}, got {badging['versionName']}")
    if spec["expectedVersionCode"] is not None and badging["versionCode"] != spec["expectedVersionCode"]:
        issues.append(f"versionCode mismatch: expected {spec['expectedVersionCode']}, got {badging['versionCode']}")
    if sig_info["verified"] is False:
        issues.append(f"APK signature verification failed: {sig_info['error']}")

    return {
        "id": spec["id"],
        "slug": spec["slug"],
        "appName": spec["appName"],
        "packageName": badging["packageName"],
        "versionName": badging["versionName"],
        "versionCode": badging["versionCode"],
        "expectedVersionName": spec["expectedVersionName"],
        "expectedVersionCode": spec["expectedVersionCode"],
        "minSdk": badging["minSdk"],
        "targetSdk": badging["targetSdk"],
        "compileSdkVersion": badging["compileSdkVersion"],
        "applicationLabel": badging["applicationLabel"],
        "launchableActivity": badging["launchableActivity"],
        "apkRelPath": spec["apkRelPath"],
        "sizeBytes": size_bytes,
        "sha256": base_sha256,
        "isSplitBundle": len(splits) > 0,
        "splitCount": len(splits),
        "splits": splits,
        "ignoredPatchedApks": ignored_patched,
        "baseDexCount": zip_info["dexCount"],
        "totalDexCount": total_dex_count,
        "dexFiles": zip_info["dexFiles"],
        "hasResourcesArsc": zip_info["hasResourcesArsc"],
        "baseAssetsCount": zip_info["assetsCount"],
        "baseResEntriesCount": zip_info["resEntriesCount"],
        "abis": sorted(all_abis),
        "nativeLibCounts": {abi: len(libs) for abi, libs in sorted(all_native_libs.items())},
        "nativeLibsTotal": sum(len(libs) for libs in all_native_libs.values()),
        "permissionsCount": badging["permissionsCount"],
        "signature": sig_info,
        "status": "PASS" if not issues else "FAIL",
        "issues": issues,
        "warnings": warnings,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify 19 baseline stock APKs and emit APK_INVENTORY.json")
    parser.add_argument("--out", default="rea/APK_INVENTORY.json", help="Output JSON path")
    parser.add_argument("--workers", type=int, default=6, help="Parallel worker threads")
    args = parser.parse_args()

    aapt2 = find_sdk_tool("aapt2")
    apksigner = find_sdk_tool("apksigner")
    if not aapt2:
        print("ERROR: aapt2 not found in PATH or Android SDK", file=sys.stderr)
        return 2

    results: List[Dict[str, Any]] = []
    with ThreadPoolExecutor(max_workers=args.workers) as pool:
        futs = {pool.submit(verify_one, spec, aapt2, apksigner): spec["id"] for spec in BASELINE_19}
        for fut in as_completed(futs):
            results.append(fut.result())

    results.sort(key=lambda r: r["id"])
    passed = sum(1 for r in results if r["status"] == "PASS")
    failed = len(results) - passed

    inventory = {
        "schemaVersion": 1,
        "generatedUtc": datetime.now(timezone.utc).isoformat(),
        "repository": "https://github.com/k4z3x0r/kazexor-patches",
        "tools": {
            "aapt2": aapt2,
            "apksigner": apksigner,
        },
        "summary": {
            "totalApps": len(results),
            "passed": passed,
            "failed": failed,
            "splitBundleApps": sum(1 for r in results if r.get("isSplitBundle")),
            "totalDexFiles": sum(r.get("totalDexCount", 0) for r in results),
            "totalSizeMB": round(sum(r.get("sizeBytes", 0) + sum(s["sizeBytes"] for s in r.get("splits", [])) for r in results) / (1024 * 1024), 2),
        },
        "apps": results,
    }

    out_path = (ROOT / args.out).resolve()
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(inventory, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(f"Verified {len(results)}/19 baseline APKs: {passed} PASS, {failed} FAIL -> {out_path.relative_to(ROOT)}")
    for r in results:
        sig_short = (r.get("signature", {}).get("signers") or [{}])[0].get("sha256", "none")
        sig_short = sig_short[:12] if sig_short else "none"
        print(
            f"  [{r['status']}] {r['id']:2d}. {r['appName']:15s} | {r.get('packageName','-'):38s} | "
            f"v={r.get('versionName','-'):22s} ({r.get('versionCode')}) | "
            f"dex={r.get('totalDexCount',0):2d} | splits={r.get('splitCount',0)} | "
            f"sha256={r.get('sha256','')[:12]} | cert={sig_short}"
        )
        for iss in r.get("issues", []):
            print(f"       ISSUE: {iss}")
        for w in r.get("warnings", []):
            print(f"       WARN:  {w}")

    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())

const rules = [
  { label: 'app:zalo',       re: /\b(zalo|com\.zing\.zalo)\b/ },
  { label: 'app:messenger',  re: /\b(messenger|messeger|com\.facebook\.orca)\b/ },
  { label: 'app:instagram',  re: /\b(instagram|com\.instagram\.android)\b/ },
  { label: 'app:locket',     re: /\b(locket|com\.locket\.locket)\b/ },
  { label: 'app:maps',       re: /\b(google maps|maps aurora|com\.google\.android\.apps\.maps|\bmaps\b)\b/ },
  { label: 'app:photos',     re: /\b(google photos|com\.google\.android\.apps\.photos|\bphotos\b)\b/ },
  { label: 'app:netflix',    re: /\b(netflix|com\.netflix\.mediaclient)\b/ },
  { label: 'app:spotify',    re: /\b(spotify|spotfy|com\.spotify\.music)\b/ },
  { label: 'app:fblite',     re: /\b(facebook lite|fblite|com\.facebook\.lite)\b/ },
  { label: 'app:facebook',   re: /\b(facebook \(com\.facebook\.katana\)|com\.facebook\.katana)\b/ },
  { label: 'app:threads',    re: /\b(threads|com\.instagram\.barcelona)\b/ },
  { label: 'app:warp',       re: /\b(1\.1\.1\.1|warp|com\.cloudflare\.onedotonedotonedotone)\b/ },
  { label: 'app:capcut',     re: /\b(capcut|com\.lemon\.lvoverseas)\b/ },
  { label: 'app:duolingo',   re: /\b(duolingo|com\.duolingo)\b/ },
  { label: 'app:reddit',     re: /\b(reddit|com\.reddit\.frontpage)\b/ },
  { label: 'app:soundcloud', re: /\b(soundcloud|com\.soundcloud\.android)\b/ },
  { label: 'app:booking',    re: /\b(booking|com\.booking)\b/ },
  { label: 'app:tinder',     re: /\b(tinder|com\.tinder)\b/ },
  { label: 'app:waze',       re: /\b(waze|com\.waze)\b/ },
  { label: 'app:aurora',     re: /\b(shared-ui|aurora x0r shared ui|aurora setting)\b/ },
];

function matches(text) {
  const lower = text.toLowerCase();
  return rules.filter(rule => rule.re.test(lower)).map(rule => rule.label);
}

module.exports = function appLabels({title = '', body = ''}) {
  const text = (body || '').replaceAll('\r', '');
  const sections = text.split(/^### +/m);
  function answer(heading) {
    const section = sections.find(part => heading.test(part.split('\n', 1)[0].trim()));
    return section ? section.slice(section.indexOf('\n') + 1).trim() : '';
  }

  const target = answer(/\/ (?:Target )?Application$/i).split('\n', 1)[0];
  const app = text.match(/^- \*\*App:\*\* ([^\n]+)/m);
  const selected = matches(target || app?.[1] || '');
  if (selected.length === 1) {
    // Chỉ sửa lựa chọn cũ khi hai trường độc lập cùng chỉ ra một ứng dụng khác.
    if (target && !['app:zalo', 'app:locket', 'app:aurora'].includes(selected[0])) {
      const version = matches(answer(/\/ Exact Stock APK Version & Source$/i));
      const steps = matches(answer(/\/ Bug Description & Steps to Reproduce$/i));
      if (version.length === 1 && steps.length === 1 && version[0] === steps[0]) return version;
    }
    return selected;
  }
  if (target.includes('All Apps (Aurora X0R')) return ['app:aurora'];
  if (/^\| \*\*Zalo Version\*\* \|/m.test(text)) return ['app:zalo'];
  // Báo cáo tự do vẫn có thể mô tả nhiều ứng dụng.
  return matches([title, text].join('\n'));
};

const { test } = require('node:test');
const assert = require('node:assert/strict');
const appLabels = require('./app-labels.cjs');

const target = '### 📱 Ứng dụng gặp lỗi / Target Application\n\n';
const stock = '\n\n### 🧩 Phiên bản APK gốc & nguồn tải / Exact Stock APK Version & Source\n\n';
const steps = '\n\n### 📝 Mô tả lỗi & Các bước tái hiện / Bug Description & Steps to Reproduce\n\n';

test('Ưu tiên ứng dụng đã chọn, bỏ qua tên dịch vụ trong nhật ký (#269)', () => {
  const body = target + 'Locket Widget (com.locket.Locket)' + stock + 'v2.5.1' +
    steps + 'YouTube Music' + '\n### Logs\n~~~\nInstagram Spotify photos\n~~~';
  assert.deepEqual(appLabels({title: 'Now playing', body: body.replaceAll('\n', '\r\n')}), ['app:locket']);
});

test('Phiên bản và mô tả cùng xác định ứng dụng dù chọn nhầm biểu mẫu cũ (#282)', () => {
  const body = target + '1.1.1.1 WARP (com.cloudflare.onedotonedotonedotone)' +
    stock + 'Locket 2.5.2' + steps + 'Không đăng ảnh từ thư viện lên Locket được';
  assert.deepEqual(appLabels({title: 'bug(1.1.1.1 WARP): Crash', body}), ['app:locket']);
});

test('Một tham chiếu chéo không đổi ứng dụng đích', () => {
  const body = target + 'Zalo (com.zing.zalo)' + stock + '26.12.02' + steps + 'Chia sẻ từ Locket';
  assert.deepEqual(appLabels({body}), ['app:zalo']);
});

test('Đọc tên gói trong báo cáo gửi từ ứng dụng', () => {
  const body = '- **App:** Zalo Aurora (`com.zing.zalo`)\n- **Summary:** photos';
  assert.deepEqual(appLabels({title: '[Bug] photos', body}), ['app:zalo']);
});

test('Nhận diện biểu mẫu APK và giao diện chung', () => {
  assert.deepEqual(appLabels({body: '### 📱 Ứng dụng / Application\n\nZalo (com.zing.zalo)\n### Notes\nLocket'}), ['app:zalo']);
  assert.deepEqual(appLabels({body: target + 'Aurora X0R Shared UI / Localization (shared-ui)' + steps + 'Zalo'}), ['app:aurora']);
});

test('Giữ báo cáo tự do nhiều ứng dụng và bỏ qua trường trống', () => {
  assert.deepEqual(appLabels({title: 'Zalo và Locket'}), ['app:zalo', 'app:locket']);
  assert.deepEqual(appLabels({}), []);
});
test('Báo cáo từ cổng Zalo và đề xuất chung không lấy nhãn từ phần mô tả', () => {
  assert.deepEqual(appLabels({body: '| **Zalo Version** | 26.12.02 |\n### User Description\nphotos'}), ['app:zalo']);
  assert.deepEqual(appLabels({body: target + 'Toàn hệ sinh thái / All Apps (Aurora X0R v5.1 / Localization / Support Center)' + steps + 'Locket'}), ['app:aurora']);
});

test('Không đổi đích khi hai trường bằng chứng không đồng nhất', () => {
  const body = target + 'Locket Widget (com.locket.Locket)' + stock + 'Zalo 26.12.02' +
    steps + 'Dùng cùng Spotify và Zalo';
  assert.deepEqual(appLabels({body}), ['app:locket']);
});
test('Giữ lựa chọn hiện hành dù cả hai trường nhắc đến dịch vụ khác', () => {
  const body = target + 'Locket Widget (com.locket.Locket)' + stock + '2.6.0 từ Telegram, Spotify 9' +
    steps + 'Không nhận bài Spotify';
  assert.deepEqual(appLabels({body}), ['app:locket']);
});

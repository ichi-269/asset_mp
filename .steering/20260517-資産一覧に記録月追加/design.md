# 設計: 資産一覧の資産名列を記録月に置き換える

## 変更ファイル

| ファイル | 変更内容 |
|---------|---------|
| `templates/assets/list.html` | `<th>資産名</th>` → `<th>記録月</th>`, `${asset.name}` → `#temporals.format(asset.recordedDate, 'yyyy/MM')` |

## 記録月フォーマット

`yyyy/MM` 形式（例: 2026/05）
Thymeleaf の `#temporals.format(asset.recordedDate, 'yyyy/MM')` を使用。

# タスクリスト: 入力項目を金額・カテゴリ・年月のみに絞る

## タスク

- [x] schema.sql: assets テーブルから name 列を削除
- [x] Asset.java: name フィールドを削除
- [x] AssetForm.java: name 削除、recordedDate→recordedMonth(String) に変更
- [x] AssetMapper.xml: INSERT/UPDATE から name を除去
- [x] AssetController.java: toAsset/toForm の name・日付変換を更新
- [x] new.html: 資産名フィールド削除、日付→年月ピッカーに変更
- [x] edit.html: 資産名フィールド削除、日付→年月ピッカーに変更
- [x] list.html: 記録日列を削除、colspan 5→4
- [x] messages.properties: name 関連削除、recordedMonth 用メッセージ追加
- [x] AssetControllerTest.java: テストパラメータを name 削除・月形式に更新
- [x] AssetServiceTest.java: testAsset() から name を削除
- [x] AssetForm.java: @Pattern を `^\\d{4}-(0[1-9]|1[0-2])$` に厳密化（バリデーター指摘対応）
- [x] AssetControllerTest.java: GET編集・POST更新・不正年月のテスト追加（バリデーター指摘対応）

## 申し送り事項

**実装完了日**: 2026-05-17

**計画と実績の差分**:
- 計画になかった `@Pattern` 厳密化を追加。初期実装では `^\d{4}-\d{2}$` としていたため "2026-13" 等の不正月が通り、`YearMonth.parse()` が DateTimeParseException → 500 になる欠陥があった。`implementation-validator` が CRITICAL として指摘し、翌セッションで修正。
- テストも 3 件追加（編集画面正常系、更新正常系、不正年月バリデーション）。

**学んだこと**:
- `<input type="month">` は "yyyy-MM" を送信するが、ブラウザ側のバリデーションに依存しない。サーバー側の `@Pattern` で月範囲（01〜12）を明示的に制限する必要がある。
- `String` 型で年月を受け取り `YearMonth.parse()` で変換する設計は Spring MVC の型バインドを回避できてシンプル。ただし正規表現の厳密さがそのまま安全性に直結する。

**次回への改善提案**:
- 新規 `AssetForm` フィールドに `@Pattern` を追加する際は、月・日付形式なら必ず範囲チェックを含めること（`\d{2}` だけでは不十分）。

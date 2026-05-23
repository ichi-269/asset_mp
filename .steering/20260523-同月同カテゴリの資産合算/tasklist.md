# タスクリスト: 同月同カテゴリの資産合算

## タスク

- [x] MySQL: 既存の重複レコードを合算して統合
- [x] MySQL: UNIQUE INDEX `uk_assets_user_date_category` を追加
- [x] schema.sql: UNIQUE制約を assets テーブル定義に追加
- [x] AssetMapper.xml: INSERT を UPSERT (ON DUPLICATE KEY UPDATE amount += 入力値) に変更
- [x] AssetController.java: update() で DataIntegrityViolationException をキャッチしてエラー表示
- [x] edit.html: 重複エラーメッセージ表示エリアを追加
- [x] AssetControllerTest.java: 重複INSERT（合算）テストと update重複エラーテストを追加
- [x] AssetMapper.xml: useGeneratedKeys を UPSERT から除去（バリデーター指摘対応）
- [x] AssetController.java: DataIntegrityViolationException キャッチにコメント追加（バリデーター指摘対応）

## 申し送り事項

**実装完了日**: 2026-05-23

**計画と実績の差分**:
- バリデーター指摘で `useGeneratedKeys="true"` を UPSERT INSERT から除去（MySQL の ON DUPLICATE KEY UPDATE 時に LAST_INSERT_ID が壊れた値になる可能性があるため）。現在のコントローラーはIDを使わないが潜在リスクを除去した。
- `DataIntegrityViolationException` キャッチにコメントを追加し、対象制約名を明示した。

**学んだこと**:
- MySQL の `ON DUPLICATE KEY UPDATE` は `useGeneratedKeys` と相性が悪い。INSERT UPSERT では `useGeneratedKeys` を除去するか、UPDATEパス時にIDを参照しないことを明示すべき。
- H2 MySQL モード (`MODE=MySQL`) は `ON DUPLICATE KEY UPDATE` をサポートしており、`data.sql` でも実績がある。ただし `ON UPDATE CURRENT_TIMESTAMP` は H2 2.x ではサポートされていない（テストは通るが自動更新は機能しない可能性）。
- `DataIntegrityViolationException` は複数の制約違反（UNIQUE/FK/NOT NULL）で発生するため、キャッチ時はコメントで想定制約を明記すること。

**次回への改善提案**:
- 新規登録時（create）に UPSERT で合算が発生した場合、ユーザーへ「既存の同月・同カテゴリに金額を加算しました」とフラッシュメッセージを表示すると UX が改善される（`RedirectAttributes.addFlashAttribute` を使用）。
- H2 テスト用の `schema.sql` を `src/test/resources/` に分離し、`ON UPDATE CURRENT_TIMESTAMP` を除去する運用も検討に値する。

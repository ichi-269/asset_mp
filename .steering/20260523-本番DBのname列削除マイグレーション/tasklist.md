# タスクリスト: 本番DBのname列削除マイグレーション

## タスク

- [x] MySQL: assets テーブルから name 列を ALTER TABLE で削除
- [x] 動作確認: スキーマが schema.sql と一致することを DESCRIBE で確認

## 申し送り事項

**実装完了日**: 2026-05-23

**計画と実績の差分**: 差分なし。DDL 1 行のみで完了。

**根本原因**:
`入力項目を金額・カテゴリ・年月のみに絞る` の実装時、H2 用 `schema.sql` は更新したが本番 MySQL への DDL 適用が漏れた。Flyway/Liquibase 未使用のため、アプリ起動時に乖離が検知されなかった。

**学んだこと**:
- H2 と MySQL のスキーマが分離しているため、`schema.sql` を更新してもテストは通るが本番は壊れる。
- Flyway/Liquibase がないと「コードと DB の乖離」は実際にアプリを動かすまで発覚しない。

**次回への改善提案**:
- `db/migrations/` ディレクトリを作成し、本番 DDL 変更を連番 SQL ファイルで記録する（`V001__initial_schema.sql`, `V002__drop_assets_name_column.sql` など）。Flyway 不使用でも PR に必ず含める運用にすることで乖離を防げる。

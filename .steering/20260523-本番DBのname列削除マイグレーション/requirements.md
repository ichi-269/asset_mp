# 要求: 本番DBのname列削除マイグレーション

## 背景

`入力項目を金額・カテゴリ・年月のみに絞る` の実装で `schema.sql`（H2テスト用）から `name` 列を削除したが、本番 MySQL の `assets` テーブルには `name VARCHAR(100) NOT NULL` が残存している。

その結果、アプリが発行する `INSERT INTO assets (user_id, amount, category, recorded_date, created_at, updated_at)` が `Field 'name' doesn't have a default value` で失敗している。

## 解決すること

本番 MySQL の `assets` テーブルから `name` 列を削除し、INSERT/UPDATE が正常に動作するようにする。

## 解決しないこと

- Flyway/Liquibase の導入（スコープ外）
- データの移行（`name` 列に入っていたデータは不要）

# 設計: 本番DBのname列削除マイグレーション

## アプローチ

Flyway/Liquibase は未導入のため、手動 DDL を直接実行する。

### 実行する DDL

```sql
ALTER TABLE assets DROP COLUMN name;
```

### 実行方法

MySQL クライアントで接続し、上記 DDL を実行する。

### リスク

- `name` 列のデータは失われる（要求仕様上、不要）
- 既存データが多い場合も ALTER TABLE は即時完了（列削除は軽量操作）

### 副作用なし確認

- `AssetMapper.xml` の INSERT/UPDATE には既に `name` が含まれていない
- `Asset.java` エンティティに `name` フィールドなし
- H2 テスト用 `schema.sql` にも `name` 列なし

DDL 実行後、追加のアプリ側変更は不要。

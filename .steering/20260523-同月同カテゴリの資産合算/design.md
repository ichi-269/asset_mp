# 設計: 同月同カテゴリの資産合算

## 方針

DBレベルで一意性を保証し、INSERT時にアプリを変更せず自動合算する。

## DB設計

### UNIQUE制約

```sql
UNIQUE KEY uk_assets_user_date_category (user_id, recorded_date, category)
```

`recorded_date` は月初日（YYYY-MM-01）を格納済みのため、この制約が年月+カテゴリの一意性を保証する。

### INSERT → UPSERT

```sql
INSERT INTO assets (user_id, amount, category, recorded_date, created_at, updated_at)
VALUES (?, ?, ?, ?, NOW(), NOW())
ON DUPLICATE KEY UPDATE
    amount     = amount + VALUES(amount),
    updated_at = NOW()
```

- 新規: INSERT
- 既存: `amount += 入力値`（合算）

## 各層の変更

| 層 | 変更内容 |
|---|---|
| MySQL | 既存重複データの統合 → UNIQUE INDEX追加 |
| schema.sql | UNIQUE制約を定義に追加（H2テスト用） |
| AssetMapper.xml | INSERT → UPSERT |
| AssetController | update() で DataIntegrityViolationException をキャッチしエラー表示 |
| edit.html | 重複エラーメッセージ表示エリアを追加 |

## 編集時の重複ハンドリング

編集で (recorded_date, category) を別の既存レコードと同じ値に変更すると MySQL が UNIQUE 制約違反を返す。
`DataIntegrityViolationException` をコントローラでキャッチして `duplicateError` をモデルに追加し、編集フォームを再表示する。
合算ではなくエラー表示とする（合算するには削除が必要という方針）。

## H2互換性

`application-test.yml` の `MODE=MySQL` により H2 は `ON DUPLICATE KEY UPDATE` をサポートする。
`data.sql` も同構文を使っており実績あり。

# 設計: 最新月資産合計・カテゴリ別内訳の集計ロジック修正

## 変更方針

AssetMapper.xml の `sumAmountLatestMonth` と `selectCategoryLatestMonth` のSQLを
「グローバル最新日」から「カテゴリごとの最新日」に変更する。

## 変更後SQL

### sumAmountLatestMonth（資産合計）

```sql
SELECT COALESCE(SUM(a.amount), 0)
FROM assets a
INNER JOIN (
    SELECT category, MAX(recorded_date) AS max_date
    FROM assets
    WHERE user_id = #{userId}
    GROUP BY category
) latest ON a.category = latest.category
         AND a.recorded_date = latest.max_date
         AND a.user_id = #{userId}
```

### selectCategoryLatestMonth（カテゴリ別内訳）

```sql
SELECT a.category, a.amount AS totalAmount
FROM assets a
INNER JOIN (
    SELECT category, MAX(recorded_date) AS max_date
    FROM assets
    WHERE user_id = #{userId}
    GROUP BY category
) latest ON a.category = latest.category
         AND a.recorded_date = latest.max_date
         AND a.user_id = #{userId}
ORDER BY a.amount DESC
```

## 影響範囲

- AssetMapper.xml のみ変更（インターフェース・サービス・コントローラー変更不要）
- `selectLatestRecordedDate` はグローバル MAX のまま（ラベル用として問題なし）
- モックベーステストはSQL変更の影響を受けない

## MySQL / H2 互換性

INNER JOIN + サブクエリは標準SQL。H2 MySQL MODE でも動作する。

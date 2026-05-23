# 設計: ダッシュボード資産合計・カテゴリ別内訳を最新年月基準に変更

## 変更箇所

`AssetMapper.xml` の `sumAmountLatestMonth` と `selectCategoryLatestMonth` のみ。

## 年月一致の実装方針

`DATE_FORMAT` は既存コードで未使用（H2 互換のため `YEAR()` / `MONTH()` を使用する規約）。
`YEAR(recorded_date) * 100 + MONTH(recorded_date)` で YYYYMM 数値に変換して比較する。

## 変更後SQL

### sumAmountLatestMonth

```sql
SELECT COALESCE(SUM(amount), 0)
FROM assets
WHERE user_id = #{userId}
  AND YEAR(recorded_date) * 100 + MONTH(recorded_date) = (
      SELECT YEAR(MAX(recorded_date)) * 100 + MONTH(MAX(recorded_date))
      FROM assets
      WHERE user_id = #{userId}
  )
```

### selectCategoryLatestMonth

```sql
SELECT category, SUM(amount) AS totalAmount
FROM assets
WHERE user_id = #{userId}
  AND YEAR(recorded_date) * 100 + MONTH(recorded_date) = (
      SELECT YEAR(MAX(recorded_date)) * 100 + MONTH(MAX(recorded_date))
      FROM assets
      WHERE user_id = #{userId}
  )
GROUP BY category
ORDER BY totalAmount DESC
```

## latestMonth ラベル

`selectLatestRecordedDate`（グローバル MAX(recorded_date)）は変更不要。
テンプレートで `yyyy年M月` にフォーマットすれば対象月として正しく表示される。

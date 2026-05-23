# 設計: ダッシュボードの資産合計・カテゴリ別内訳を最新月のみ表示

## SQL設計

### 最新月の判定

```sql
SELECT MAX(recorded_date) FROM assets WHERE user_id = #{userId}
```

`recorded_date` は月初日（YYYY-MM-01）固定のため、`MAX` でそのまま最新月を特定できる。

### 最新月の資産合計

```sql
SELECT COALESCE(SUM(amount), 0)
FROM assets
WHERE user_id = #{userId}
  AND recorded_date = (SELECT MAX(recorded_date) FROM assets WHERE user_id = #{userId})
```

### 最新月のカテゴリ別内訳

```sql
SELECT category, SUM(amount) AS totalAmount
FROM assets
WHERE user_id = #{userId}
  AND recorded_date = (SELECT MAX(recorded_date) FROM assets WHERE user_id = #{userId})
GROUP BY category
ORDER BY totalAmount DESC
```

## 各層の変更

| 層 | 変更内容 |
|---|---|
| AssetMapper.java | `sumAmountLatestMonth`, `selectCategoryLatestMonth`, `selectLatestRecordedDate` を追加 |
| AssetMapper.xml | 上記3つのSQLを追加 |
| AssetService.java | `sumLatestMonthByUserId`, `sumCategoryLatestMonthByUserId`, `findLatestRecordedDate` を追加 |
| DashboardController.java | `totalAmount` → `sumLatestMonthByUserId`, `categorySummaries` → `sumCategoryLatestMonthByUserId`, `latestMonth` (LocalDate) を追加 |
| dashboard.html | 資産合計セクションに「○年○月時点」のラベルを追加、データなし時の表示を追加 |
| DashboardControllerTest.java | 新サービスメソッドのモック設定を追加・更新 |
| AssetServiceTest.java | 新サービスメソッドのテストを追加 |

## 廃止・維持

- `sumByUserIdAndPeriod` / `sumByCategoryAndPeriod` はダッシュボードから参照されなくなる（サービス・マッパーのコードは残す）
- `sumByMonthAndPeriod`, `sumMonthlyPeriodByPeriod` は引き続き使用

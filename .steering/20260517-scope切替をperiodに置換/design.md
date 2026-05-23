# 設計: scope スイッチャーを period に置き換える

## 変更ファイル

| ファイル | 変更内容 |
|---------|---------|
| AssetMapper.java | selectMonthlyPeriodSummaryByPeriod を追加、selectPeriodSummary を削除 |
| AssetMapper.xml | 新 SQL 追加、旧 selectPeriodSummary 削除 |
| AssetService.java | sumMonthlyPeriodByPeriod 追加、sumByPeriod/VALID_SCOPES 削除 |
| DashboardController.java | scope 削除、period で periodSummaries も取得 |
| dashboard.html | scope-switcher 削除、period-switcher から scope= 参照を除去 |
| DashboardControllerTest.java | scope 関連テスト更新 |
| AssetServiceTest.java | scope 関連テスト削除 |

## 新 SQL (selectMonthlyPeriodSummaryByPeriod)

常に月単位グループ化 + period フィルタ:
```sql
SELECT CONCAT(YEAR(recorded_date), '-', LPAD(MONTH(recorded_date), 2, '0')) AS label,
       category, SUM(amount) AS totalAmount
FROM assets
WHERE user_id = #{userId}
<if test="period.equals('last_year')">
  AND recorded_date >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR)
</if>
GROUP BY label, category ORDER BY label, category
```

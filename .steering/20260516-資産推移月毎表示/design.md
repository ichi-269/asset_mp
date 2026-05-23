# 設計: 資産推移の月毎表示

## 追加コンポーネント

### MonthlyTotal DTO
```java
@Data
public class MonthlyTotal {
    private String label;          // YYYY-MM 形式
    private BigDecimal totalAmount;
}
```

### SQL (AssetMapper.xml)
```sql
SELECT DATE_FORMAT(recorded_date, '%Y-%m') AS label,
       SUM(amount) AS totalAmount
FROM assets
WHERE user_id = #{userId}
GROUP BY label
ORDER BY label
```
年フィルタなし → 全期間の月次合計。
`DATE_FORMAT` は H2 MySQL MODE でサポート済み（既存 `selectPeriodSummary` で使用実績あり）。

## 変更ファイル

| ファイル | 変更内容 |
|---------|---------|
| `dto/MonthlyTotal.java` | 新規作成 |
| `mapper/AssetMapper.java` | `selectMonthlyTotals(userId)` 追加 |
| `mapper/AssetMapper.xml` | `selectMonthlyTotals` SQL 追加 |
| `service/AssetService.java` | `sumByMonth(userId)` 追加 |
| `controller/DashboardController.java` | `monthlyTotals` をモデルに追加 |
| `templates/dashboard.html` | JS変数 `monthlyTotals` 追加、グラフタイトル変更 |
| `static/js/dashboard.js` | 折れ線グラフを `monthlyTotals` で描画するよう変更 |
| `test/.../DashboardControllerTest.java` | `sumByMonth` のモックを追加 |

## データフロー

```
DB → selectMonthlyTotals → MonthlyTotal[] 
  → AssetService.sumByMonth 
  → DashboardController.monthlyTotals 
  → Thymeleaf inline JS → Chart.js 折れ線グラフ
```

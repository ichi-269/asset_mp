# 設計: 資産表示を過去一年間・全期間の二つにする

## 変更ファイル一覧

| ファイル | 変更内容 |
|---------|---------|
| `AssetMapper.java` | period 対応メソッド3件を追加 |
| `AssetMapper.xml` | period フィルタ付き SELECT を3件追加 |
| `AssetService.java` | period パラメータ付きメソッドを追加、VALID_PERIODS 定義 |
| `DashboardController.java` | `period` リクエストパラメータを追加 |
| `dashboard.html` | period スイッチャー UI を追加 |
| `AssetServiceTest.java` | period 対応テストを追加 |
| `DashboardControllerTest.java` | period パラメータのテストを追加 |

## SQL設計

```xml
<if test="period != null and period.equals('last_year')">
    AND recorded_date >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR)
</if>
```

## period スイッチャー UI

scope パラメータを維持しながら period だけ切り替える:

```html
<a th:href="@{/dashboard(period='all', scope=${scope})}">全期間</a>
<a th:href="@{/dashboard(period='last_year', scope=${scope})}">過去一年間</a>
```

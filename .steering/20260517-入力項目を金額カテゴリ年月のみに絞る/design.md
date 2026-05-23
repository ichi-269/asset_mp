# 設計: 入力項目を金額・カテゴリ・年月のみに絞る

## 変更ファイル一覧

| ファイル | 変更内容 |
|---------|---------|
| schema.sql | name 列を削除 |
| Asset.java | name フィールドを削除 |
| AssetForm.java | name 削除、recordedDate→recordedMonth(String) |
| AssetMapper.xml | INSERT/UPDATE から name を除去 |
| AssetController.java | toAsset/toForm の name・日付変換を更新 |
| new.html | 資産名削除、日付→年月入力 |
| edit.html | 資産名削除、日付→年月入力 |
| list.html | 記録日列削除、colspan 5→4 |
| messages.properties | name 関連削除、recordedMonth 用メッセージ追加 |
| AssetControllerTest.java | テストパラメータ更新 |
| AssetServiceTest.java | testAsset() から name を削除 |

## 年月→LocalDate 変換

```java
// toAsset
YearMonth ym = YearMonth.parse(form.getRecordedMonth());
asset.setRecordedDate(ym.atDay(1));

// toForm
form.setRecordedMonth(asset.getRecordedDate().format(DateTimeFormatter.ofPattern("yyyy-MM")));
```

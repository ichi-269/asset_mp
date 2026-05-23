# タスクリスト: scope スイッチャーを period に置き換える

## タスク

- [x] AssetMapper.java: selectMonthlyPeriodSummaryByPeriod 追加、selectPeriodSummary 削除
- [x] AssetMapper.xml: 新 SQL 追加、旧 selectPeriodSummary 削除
- [x] AssetService.java: sumMonthlyPeriodByPeriod 追加、sumByPeriod/VALID_SCOPES 削除
- [x] DashboardController.java: scope 削除、新サービスメソッドで periodSummaries 取得
- [x] dashboard.html: scope-switcher 削除、period-switcher を整理
- [x] AssetServiceTest.java: scope 関連テスト削除
- [x] DashboardControllerTest.java: scope 関連テスト更新

## 申し送り事項

- **実装完了日**: 2026-05-17
- **計画との差分**: validator 指摘により style.css の `.scope-switcher` → `.period-switcher` 置換と、不正 period への 400 応答テストを追加
- **学んだこと**: CSS クラス名の削除は HTML だけでなく CSS ファイル内のデッドコードも同時に除去する必要がある
- **テスト結果**: 全46件パス (DashboardControllerTest: 4件、AssetServiceTest: 21件)
- **次回への提案**: 棒グラフのラベル表示を現在の YYYY-MM 形式から「YYYY年M月」のような日本語形式に変換することを検討できる

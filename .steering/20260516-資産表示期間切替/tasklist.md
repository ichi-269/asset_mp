# タスクリスト: 資産表示を過去一年間・全期間の二つにする

## タスク

- [x] AssetMapper.java に period 対応メソッド3件を追加
- [x] AssetMapper.xml に period フィルタ付き SELECT クエリを3件追加
- [x] AssetService.java に period パラメータ付きメソッドを追加し VALID_PERIODS 定義
- [x] DashboardController.java に `period` リクエストパラメータを追加
- [x] dashboard.html に period スイッチャー UI を追加
- [x] AssetServiceTest.java を period 対応に更新
- [x] DashboardControllerTest.java を period 対応に更新

## validator 指摘による追加対応

- [x] GlobalExceptionHandler に IllegalArgumentException 用の 400 ハンドラを追加
- [x] error/400.html テンプレートを作成
- [x] scope-switcher リンクに period=${period} を追加（period が保持されるよう修正）
- [x] 旧 Mapper メソッド（sumAmountByUserId, selectCategorySummary, selectMonthlyTotals）を削除（デッドコード除去）
- [x] AssetServiceTest から旧メソッドのテストを削除し、sumByCategoryAndPeriod / sumByMonthAndPeriod の正常系テストを追加

## 申し送り事項

- **実装完了日**: 2026-05-16
- **計画との差分**: validator 指摘により scope-switcher の period パラメータ保持漏れ、GlobalExceptionHandler への 400 追加、デッドコード除去を追加実施
- **学んだこと**: scope と period という2つの独立した軸を持つ UI では、リンク生成時に相手方のパラメータを必ず保持する必要がある
- **テスト結果**: 全46件パス（AssetServiceTest: 20件、DashboardControllerTest: 5件含む）
- **次回への提案**: functional-design.md を今回の新メソッドシグネチャに合わせて更新することを推奨

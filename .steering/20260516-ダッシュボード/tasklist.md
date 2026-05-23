# タスクリスト: ダッシュボード

## タスク一覧

- [x] T01: DashboardController.java を本実装に更新する
- [x] T02: dashboard.html を Chart.js 対応テンプレートに更新する
- [x] T03: static/js/dashboard.js を作成する
- [x] T04: static/css/style.css を作成する
- [x] T05: DashboardControllerTest.java を作成する
- [x] T06: mvn test を実行し全件 GREEN を確認する

## 完了条件

- mvn test が全件 GREEN ✅（28/28）
- DashboardController がスタブから本実装に更新されている ✅
- Chart.js 3 グラフ（円・折れ線・棒）が dashboard.html に実装されている ✅
- スコープ切替ボタン（年間/月間/週間）が機能している ✅

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画 6 タスク + バグ修正 1 件
  1. `SecurityConfigIntegrationTest` が `@WithMockUser` を使っていたため、
     `DashboardController` に `@AuthenticationPrincipal LoginUser` が追加されると
     plain User がインジェクトされず NPE → 500 になった。
     `@WithMockUser` → `@WithUserDetails("user1")` に変更して修正
     （data.sql の user1 が H2 にロードされているため動作する）

**学んだこと**:
- `@WithMockUser` は Spring Security の plain `User` を返す。`LoginUser` などのカスタム UserDetails サブクラスを使う Controller テストでは `@WithUserDetails` か `.with(user(loginUser))` を使う必要がある。
- セキュリティテストが「スタブのコントローラ」前提で書かれていた場合、コントローラを本実装に更新すると壊れることがある。

**次のステップ**:
- Chart.js グラフの UI テスト（E2E、Playwright 等）
- 資産登録後にダッシュボードへリダイレクトする UX 改善
- 認証ユーザー名の表示をヘッダーに統一する

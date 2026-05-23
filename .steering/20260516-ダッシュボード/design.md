# 設計: ダッシュボード機能

## 実装アプローチ

### DashboardController

- `@AuthenticationPrincipal LoginUser` で userId 取得
- `@RequestParam(defaultValue = "monthly") String scope` で期間取得
- `AssetService.sumByUserId` / `sumByCategory` / `sumByPeriod` を呼び出してモデルへ詰める

### dashboard.html

- Chart.js 4.x を CDN から読み込む
- Thymeleaf で `categorySummaries` / `periodSummaries` を JavaScript 変数へ渡す
- スコープ切替ボタン（href 付き `<a>` タグ）

### dashboard.js

- 3 つのグラフ初期化
  1. 円グラフ: categoryChart（カテゴリ別内訳）
  2. 折れ線グラフ: periodChart（期間別合計）
  3. 棒グラフ(grouped): barChart（期間×カテゴリ別）

### style.css

- グローバルリセット、ヘッダー、ナビゲーション、フォーム、エラー表示など共通スタイル

### DashboardControllerTest

- `@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")`
- `@MockBean AssetService`
- テストケース:
  1. 未認証アクセス → ログイン画面リダイレクト
  2. 認証済み GET /dashboard → 200、dashboard ビュー
  3. ?scope=yearly → 200、scope 属性が "yearly"
  4. ?scope=invalid → 400 または Service 側で例外

## ファイル一覧

| ファイル | 種別 |
|---------|------|
| `controller/DashboardController.java` | 更新 |
| `templates/dashboard.html` | 更新 |
| `static/js/dashboard.js` | 新規作成 |
| `static/css/style.css` | 新規作成 |
| `test/.../DashboardControllerTest.java` | 新規作成 |

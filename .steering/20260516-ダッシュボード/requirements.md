# 要求内容: ダッシュボード機能

## 概要

資産合計・カテゴリ別内訳・期間別推移を Chart.js グラフで可視化するダッシュボード画面を実装する。
現在 `DashboardController` はスタブ（ビュー名返却のみ）であり、`dashboard.html` も最小限の HTML。

## エンドポイント

- `GET /dashboard?scope={yearly|monthly|weekly}` (デフォルト: monthly)

## 表示内容

- 資産合計金額（BigDecimal）
- カテゴリ別内訳（円グラフ）
- 期間別推移（折れ線グラフ）
- 期間×カテゴリ別（棒グラフ grouped）

## スコープ切替 UI

- 年間 / 月間 / 週間 ボタン（現在選択中をハイライト）

## カテゴリカラー

| カテゴリ | カラー |
|---------|-------|
| 株式 | #4e79a7 |
| 債券 | #f28e2b |
| 現金 | #76b7b2 |
| 不動産 | #e15759 |
| その他 | #59a14f |

## モデル属性

- `totalAmount` (BigDecimal)
- `categorySummaries` (List<CategorySummary>)
- `periodSummaries` (List<PeriodSummary>)
- `scope` (String)

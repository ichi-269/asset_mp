# 要求: 最新月資産合計・カテゴリ別内訳の集計ロジック修正

## 根本原因

`sumAmountLatestMonth` / `selectCategoryLatestMonth` のSQL が
`recorded_date = (SELECT MAX(recorded_date) FROM assets WHERE user_id = #{userId})`
としているため、グローバルに最も新しい日付に一致するカテゴリのみが対象になる。

実際のデータ例:
- 株式, 現金: 2026-05-16（旧UIで日付直接入力されたレコード）
- 不動産, 債券: 2026-05-01（年月ピッカー実装後に登録したレコード）

→ MAX(recorded_date) = 2026-05-16 のため、不動産・債券が除外される。

## 要求仕様

各カテゴリについてそれぞれの最新 recorded_date を取得し、その金額を集計する。
「カテゴリごとに最新の値を使った現在の資産合計」を表示する。

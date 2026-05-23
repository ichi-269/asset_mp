# タスクリスト: 最新月資産合計・カテゴリ別内訳の集計ロジック修正

## タスク

- [x] AssetMapper.xml: sumAmountLatestMonth を カテゴリごとの最新日を使う INNER JOIN に変更
- [x] AssetMapper.xml: selectCategoryLatestMonth を カテゴリごとの最新日を使う INNER JOIN に変更
- [x] 動作確認: MySQL で修正後クエリを直接実行して全カテゴリが集計されることを確認

## 申し送り事項

**実装完了日**: 2026-05-23

**根本原因**:
旧UIで `recorded_date` に任意の日付（2026-05-16 等）を入力できていたため、カテゴリによって同月でも異なる `recorded_date` が存在した。`WHERE recorded_date = MAX(recorded_date)` はグローバル最新日との完全一致のため、それ以外の日付のカテゴリが除外されていた。

**修正内容**:
`AssetMapper.xml` の `sumAmountLatestMonth` と `selectCategoryLatestMonth` を、カテゴリごとに `MAX(recorded_date)` を取る INNER JOIN に変更。

**学んだこと**:
- `implementation-validator` が前フィーチャーで「最新日 vs 最新月」問題を WARN として指摘していたが、当時は「`atDay(1)` で月初日に統一されているので問題ない」と判断してスキップした。実際には旧データが残存しており、この判断が誤りだった。
- バリデーター指摘の「WARN」レベルも、既存データの移行状況を確認してから判断すること。

**次回への改善提案**:
- 新機能実装前に、本番DBの実際のデータ分布を確認する習慣をつける（特に日付フォーマット変更を伴う場合）。

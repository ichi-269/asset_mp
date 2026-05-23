# タスクリスト: 資産推移の月毎表示

## タスク一覧

- [x] T01: MonthlyTotal.java DTO を作成する
- [x] T02: AssetMapper.java に selectMonthlyTotals を追加する
- [x] T03: AssetMapper.xml に selectMonthlyTotals SQL を追加する
- [x] T04: AssetService.java に sumByMonth を追加する
- [x] T05: DashboardController.java に monthlyTotals をモデルへ追加する
- [x] T06: dashboard.html の JS変数とグラフタイトルを更新する
- [x] T07: dashboard.js の折れ線グラフを monthlyTotals で描画するよう変更する
- [x] T08: DashboardControllerTest.java に sumByMonth のモックを追加する
- [x] T09: mvn test を実行し全件 GREEN を確認する

## 完了条件

- mvn test が全件 GREEN ✅（36/36）
- 折れ線グラフが全期間の月次合計（YYYY-MM）を表示する ✅
- スコープ切替は棒グラフに影響し、折れ線グラフは常に月次表示 ✅
- グラフタイトルが「月次資産推移」に変更されている ✅

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画 9 タスク + バグ修正 1 件
  1. `DATE_FORMAT` が H2 MySQL MODE でサポートされていなかった
     → `CONCAT(YEAR(...), '-', LPAD(MONTH(...), 2, '0'))` に変更
     → `selectPeriodSummary` scope='yearly' の同じ箇所も合わせて修正

**学んだこと**:
- H2 の `MODE=MySQL` は MySQL 関数をすべてエミュレートするわけではない。`DATE_FORMAT` は非サポート。
- `DATE_FORMAT` が scope='yearly' でのみ使われていた間はテストが通っていた（security テストがデフォルト scope='monthly' を使うため）。新 SQL が常に実行されることで初めて H2 の非互換が露見した。
- `CONCAT(YEAR(d), '-', LPAD(MONTH(d), 2, '0'))` は H2/MySQL 両対応の代替手法。

**次のステップ**:
- CSV エクスポート機能
- 資産目標設定・達成率表示

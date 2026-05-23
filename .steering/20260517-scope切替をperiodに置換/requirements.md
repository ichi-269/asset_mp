# 要求: scope スイッチャー (年間/月間/週間) を period スイッチャー (全期間/過去一年間) に置き換える

## 概要

「年間/月間/週間」スイッチャーを撤廃し「全期間/過去一年間」スイッチャーに一本化する。
前回実装の period-switcher + scope-switcher の2段構成を、period-switcher のみの1段構成にする。

## 変更内容

棒グラフも period で制御する。常に月単位(YYYY-MM)でグループ化し、period でフィルタのみ切り替える。

## 削除対象

- scope リクエストパラメータ・VALID_SCOPES
- sumByPeriod(scope) メソッド・selectPeriodSummary(scope) SQL
- scope-switcher UI と period-switcher 内の scope= 参照

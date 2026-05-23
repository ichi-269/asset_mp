# タスクリスト: ログイン画面のレイアウト

## タスク一覧

- [x] T01: style.css に .auth-card 系スタイルを追加する
- [x] T02: login.html をカードレイアウトに書き直す
- [x] T03: register.html をカードレイアウトに統一する
- [x] T04: mvn test を実行し全件 GREEN を確認する

## 完了条件

- mvn test が全件 GREEN ✅（36/36）
- login.html が style.css を読み込む ✅
- login / register が同一のカードレイアウトで統一されている ✅
- フラッシュメッセージ（エラー/成功/情報）が色分けされて表示される ✅
- レスポンシブ対応（viewport メタタグ + max-width: 400px）✅

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画どおり 4 タスクで完了（追加修正なし）
- implementation-validator 指摘でロゴリンクを `/login` → `<span>` に変更（未認証ページが自身を指すのは意味的に冗長）

**学んだこと**:
- `body.auth-body { display:flex; align-items:center; justify-content:center; min-height:100vh }` のパターンで中央寄せカードを実現できる
- `body` にクラスを付与することで、ページ種別ごとに body 全体のレイアウトを切り替えられる
- `.auth-card input { max-width: none }` で既存の `input { max-width: 400px }` を上書きしないと入力幅がカード幅に揃わない

**次のステップ**:
- CSV エクスポート機能
- 資産一覧・編集画面のレイアウト確認（style.css は適用済みだが実際の表示確認）

# 要求内容: SecurityConfig

## 目的

Spring Security によるフォーム認証基盤を実装する。
ログイン・ログアウト・未認証リダイレクト・CSRF保護・BCrypt認証を有効にする。

## スコープ

- `User.java` エンティティ（users テーブル対応）
- `UserMapper.java` インターフェース（selectByUsername）
- `resources/mapper/UserMapper.xml` SQL
- `UserDetailsServiceImpl.java` カスタム UserDetailsService（DB からユーザー取得）
- `SecurityConfig.java` Spring Security 設定

## 受け入れ条件（PRD より）

- `/login` 画面でユーザーID・パスワードを入力してログインできる
- ログアウトボタンでセッションを終了できる
- 未ログイン状態で保護リソースにアクセスするとログイン画面にリダイレクトされる
- パスワードは BCrypt（コスト係数10）でハッシュ化して DB に保存される
- 誤ったID・パスワードではログインできず、エラーメッセージが表示される

# 設計: 新規登録機能

## 新規ファイル

| ファイル | 内容 |
|---------|------|
| `dto/UserRegistrationForm.java` | 入力フォーム DTO（username/password/passwordConfirm + バリデーション） |
| `service/UserService.java` | ユーザー登録ロジック（重複チェック・BCrypt ハッシュ・INSERT） |
| `exception/DuplicateUsernameException.java` | ユーザー名重複時の例外 |
| `templates/register.html` | 新規登録フォーム画面 |
| `test/.../AuthControllerTest.java` | 登録フローの統合テスト |

## 変更ファイル

| ファイル | 変更内容 |
|---------|---------|
| `mapper/UserMapper.java` | `insert` / `existsByUsername` メソッド追加 |
| `mapper/UserMapper.xml` | INSERT / SELECT EXISTS SQL 追加 |
| `controller/AuthController.java` | GET/POST /register エンドポイント追加 |
| `config/SecurityConfig.java` | `/register` を permitAll に追加 |
| `templates/login.html` | 「新規登録はこちら」リンク追加 |
| `resources/messages.properties` | 登録バリデーションメッセージ追加 |

## パスワード確認チェック

Bean Validation のカスタムアノテーションは使わず、Controller で `form.getPassword().equals(form.getPasswordConfirm())` を確認して `BindingResult.rejectValue()` でエラーを積む（既存パターンと整合）。

## DuplicateUsernameException

`RuntimeException` を継承。`GlobalExceptionHandler` には追加せず、Controller で catch して `BindingResult.rejectValue()` へ変換する（ユーザー向け画面エラーのため）。

## 登録成功後のリダイレクト

`redirect:/login?registered` → `login.html` で `${param.registered}` を参照してメッセージ表示。

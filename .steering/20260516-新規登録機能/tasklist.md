# タスクリスト: 新規登録機能

## タスク一覧

- [x] T01: UserRegistrationForm.java を作成する
- [x] T02: DuplicateUsernameException.java を作成する
- [x] T03: UserMapper.java に insert / existsByUsername を追加する
- [x] T04: UserMapper.xml に INSERT / SELECT EXISTS SQL を追加する
- [x] T05: UserService.java を作成する（register メソッド）
- [x] T06: AuthController.java に GET/POST /register を追加する
- [x] T07: SecurityConfig.java に /register を permitAll 追加する
- [x] T08: templates/register.html を作成する
- [x] T09: login.html にリンクとメッセージを追加する
- [x] T10: messages.properties に登録バリデーションメッセージを追加する
- [x] T11: AuthControllerTest.java を作成する
- [x] T12: mvn test を実行し全件 GREEN を確認する

## 完了条件

- mvn test が全件 GREEN ✅（36/36）
- 新規登録フォームが /register で表示される ✅
- バリデーション（ユーザー名・パスワード長・文字種）が日本語で表示される ✅
- パスワード不一致・ユーザー名重複がフォームエラーで表示される ✅
- 登録成功後 /login?registered にリダイレクトし「登録完了」メッセージが表示される ✅
- CSRF 保護が機能している（トークンなし POST → 403）✅

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画 12 タスク + implementation-validator 指摘による追加修正 5 件
  1. `UserServiceTest.java` を追加（Service 層テストが未実装だった）
  2. `UserRegistrationForm.passwordConfirm` に `@Size(max = 100)` 追加（password との非対称性解消）
  3. `login.html` に `autocomplete` 属性追加（パスワードマネージャー対応）
  4. `AuthControllerTest` に CSRF 403 テスト追加
  5. `functional-design.md` の AuthController・UserMapper セクションを最新実装に合わせて更新

**学んだこと**:
- `@SpringBootTest` + `@MockBean UserService` でコントローラーのみをテストする場合、Service 層のロジック（重複チェック・BCrypt ハッシュ化の確認）は別途ユニットテストが必要。MockBean で隠蔽されて見えなくなる。
- `existsByUsername` と `insert` の間には TOCTOU 競合が原理的にあるが、`@Transactional` + DB の UNIQUE 制約（schema.sql に `username VARCHAR(50) NOT NULL UNIQUE`）で二重防御されている。

**次のステップ**:
- CSV エクスポート機能（資産一覧をダウンロード）
- 資産目標設定・達成率表示

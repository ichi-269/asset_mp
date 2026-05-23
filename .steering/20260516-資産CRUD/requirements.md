# 要求内容: 資産CRUD

## 目的

資産の一覧・新規作成・編集・削除の CRUD 操作を実装する。
認可チェック（自分の資産のみ操作可能）とバリデーションを含む。

## スコープ

- `Asset.java` エンティティ
- `LoginUser.java` カスタム UserDetails（userId を保持）
- `AssetForm.java`, `CategorySummary.java`, `PeriodSummary.java` DTO
- `ResourceNotFoundException.java`, `GlobalExceptionHandler.java` 例外
- `AssetMapper.java` + `AssetMapper.xml` (CRUD + 集計クエリ)
- `AssetService.java` (CRUD + 認可チェック + 集計スタブ)
- `AssetController.java` (CRUD エンドポイント)
- `messages.properties` (バリデーションエラーの日本語メッセージ)
- `assets/list.html`, `assets/new.html`, `assets/edit.html` テンプレート
- `error/404.html`, `error/500.html` エラーテンプレート
- `AssetServiceTest.java`, `AssetControllerTest.java` テスト

## 受け入れ条件（PRD より）

- `/assets` に資産名・金額・カテゴリ・記録日が一覧表示される
- `/assets/new` から資産名・金額・カテゴリ・記録日を入力して保存できる
- カテゴリはプルダウンで「株式・債券・現金・不動産・その他」から選択できる
- 必須項目未入力・数値以外の金額でバリデーションエラーが日本語で表示される
- 正常保存後は資産一覧にリダイレクト
- `/assets/{id}/edit` で既存データが初期値として表示される
- 削除ボタンで対象資産を削除し一覧に戻る
- 他ユーザーの資産へのアクセスは 404 を返す

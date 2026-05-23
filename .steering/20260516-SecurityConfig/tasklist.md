# タスクリスト: SecurityConfig

## タスク一覧

- [x] T01: User.java エンティティを作成する
- [x] T02: UserMapper.java インターフェースを作成する
- [x] T03: UserMapper.xml SQL を作成する
- [x] T04: UserDetailsServiceImpl.java を作成する
- [x] T05: SecurityConfig.java を作成する

## 完了条件

- Spring Security のフォーム認証が正しく設定されている
- UserDetailsService が DB からユーザーを取得して認証できる
- BCryptPasswordEncoder(10) が Bean 登録されている
- 未認証リクエストが /login にリダイレクトされる

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画通り5クラスを実装
- validator 指摘を受けて追加修正:
  1. `UsernameNotFoundException` メッセージからユーザー名を除去（ユーザー列挙攻撃対策）
  2. `UserMapper.selectByUsername` に `@Param("username")` を追加
  3. `loadUserByUsername` に Javadoc を追記
  4. `UserDetailsServiceImplTest`（ユニットテスト）を追加
  5. `SecurityConfigIntegrationTest`（統合テスト）を追加

**環境制約**:
- ローカル環境は Java 17（devcontainer は Java 21 を想定）
- `mvn compile` / `mvn test` はローカルでは実行不可
- devcontainer 内で `mvn test` を実行して検証すること

**学んだこと**:
- Spring Security 6.x では `UsernameNotFoundException` のメッセージを詳細にするとユーザー列挙攻撃のリスクがある
- `@Param` は引数が1つでも明示するとXMLマッパーとの結合が安定する

**次のステップ**:
- `Asset.java` エンティティ・`AssetMapper.java` / `AssetMapper.xml` の実装
- `exception/ResourceNotFoundException.java` / `GlobalExceptionHandler.java` の実装
- devcontainer で `mvn test` を実行して統合テストを確認

# タスクリスト: 資産CRUD

## タスク一覧

- [x] T01: Asset.java エンティティを作成する
- [x] T02: LoginUser.java を作成し UserDetailsServiceImpl を更新する
- [x] T03: AssetForm.java, CategorySummary.java, PeriodSummary.java を作成する
- [x] T04: ResourceNotFoundException.java, GlobalExceptionHandler.java を作成する
- [x] T05: AssetMapper.java インターフェースを作成する
- [x] T06: AssetMapper.xml SQL を作成する（CRUD + 集計）
- [x] T07: AssetService.java を作成する
- [x] T08: AssetController.java を作成する
- [x] T09: messages.properties を作成する（日本語バリデーションエラー）
- [x] T10: assets/list.html テンプレートを作成する
- [x] T11: assets/new.html テンプレートを作成する
- [x] T12: assets/edit.html テンプレートを作成する
- [x] T13: error/404.html, error/500.html テンプレートを作成する
- [x] T14: AssetServiceTest.java ユニットテストを作成する
- [x] T15: AssetControllerTest.java 統合テストを作成する

## 完了条件

- mvn test が全件 GREEN ✅（24/24）
- 認可チェックが Service 層で実装されている ✅
- バリデーションエラーが日本語で表示される ✅
- 他ユーザーの資産へのアクセスが 404 を返す ✅

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画 15 タスク + validator 指摘で追加修正5件
  1. `GlobalExceptionHandler` にログ出力（`@Slf4j`）追加
  2. `AssetMapper.xml` OGNL を `==` → `equals()` に修正
  3. `AssetServiceTest` に `create` / `update` / `sumByUserId` テスト追加（11ケース）
  4. `AssetControllerTest` に POST 系テスト追加（6ケース計）
  5. `edit.html` の冗長 `th:selected` 削除
- **バグ修正**: `application.yml` の `type-aliases-package` が `entity` のみだったため `CategorySummary` / `PeriodSummary` が解決できずコンテキスト起動失敗 → `dto` パッケージを追加

**学んだこと**:
- MyBatis の `type-aliases-package` は DTO も含む全パッケージをカンマ区切りで指定する必要がある
- OGNL 式の文字列比較は `==` でなく `equals()` が安全
- `LoginUser extends User` で userId を保持するパターンは Controller での principal 参照をシンプルにする

**次のステップ**:
- ダッシュボード機能（Chart.js グラフ表示）の実装
- `DashboardController` のスタブを本実装に置き換え（AssetService の集計メソッドを使用）

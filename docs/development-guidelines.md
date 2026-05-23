# 開発ガイドライン (Development Guidelines)

## コーディング規約

### 命名規則（Java）

#### クラス・インターフェース

```java
// ✅ 良い例: 役割が接尾辞で明確
public class AssetController { }
public class AssetService { }
public interface AssetMapper { }
public class CategorySummary { }

// ❌ 悪い例: 役割が不明
public class AssetMgr { }
public class Data { }
```

**原則**:
- クラス: PascalCase + 役割接尾辞（`Controller` / `Service` / `Mapper` / `Config` / `Exception`）
- フィールド: camelCase、名詞または名詞句
- メソッド: camelCase、動詞で始める
- 定数: `UPPER_SNAKE_CASE`
- boolean フィールド: `is` / `has` / `can` で始める

#### メソッド命名

```java
// ✅ 良い例
public List<Asset> findByUserId(Long userId) { }
public BigDecimal sumAmountByUserId(Long userId) { }
public void deleteByIdAndUserId(Long id, Long userId) { }

// ❌ 悪い例
public List<Asset> getAssets() { }   // 何で取得するか不明
public void del(Long id) { }         // 略称
```

**CRUD メソッドの命名規約**:
| 操作 | Mapper | Service |
|------|--------|---------|
| 照会（1件） | `selectByIdAndUserId` | `findByIdAndUserId` |
| 照会（複数） | `selectByUserId` | `findByUserId` |
| 挿入 | `insert` | `create` |
| 更新 | `update` | `update` |
| 削除 | `deleteByIdAndUserId` | `delete` |

---

### コードフォーマット

- **インデント**: 4スペース（IDE の Java 標準フォーマット）
- **行の長さ**: 最大120文字
- **ブレース**: K&R スタイル（開き括弧は行末）

```java
// ✅ 良い例
public Asset findByIdAndUserId(Long id, Long userId) {
    Asset asset = assetMapper.selectByIdAndUserId(id, userId);
    if (asset == null) {
        throw new ResourceNotFoundException("Asset not found: " + id);
    }
    return asset;
}

// ❌ 悪い例（スタイル不統一）
public Asset findByIdAndUserId(Long id,Long userId){
Asset asset=assetMapper.selectByIdAndUserId(id,userId);
if(asset==null){throw new ResourceNotFoundException("Asset not found: "+id);}
return asset;}
```

---

### コメント規約

**Javadoc コメント（公開メソッド）**:
```java
/**
 * 資産を取得する。指定されたIDがログインユーザーの所有でない場合は404を返す。
 *
 * @param id     資産ID
 * @param userId ログインユーザーID
 * @return 資産エンティティ
 * @throws ResourceNotFoundException 資産が存在しない、または他ユーザーの所有の場合
 */
public Asset findByIdAndUserId(Long id, Long userId) { }
```

**インラインコメント**:
```java
// ✅ 良い例: なぜそうするかを説明
// 他ユーザーのデータアクセスを防ぐため userId で絞り込む
Asset asset = assetMapper.selectByIdAndUserId(id, userId);

// ❌ 悪い例: コードを日本語で繰り返すだけ
// 資産を取得する
Asset asset = assetMapper.selectByIdAndUserId(id, userId);
```

---

### エラーハンドリング方針

**認可エラー**:
- Service 層で `userId` の一致確認。不一致は `ResourceNotFoundException`（→ 404）
- 攻撃者にリソースの存在を知らせないため、`403 Forbidden` でなく `404` を返す

**バリデーションエラー**:
- Controller 層の `@Valid` で検出し、`BindingResult` で同画面に返す
- エラーメッセージは `messages.properties` で日本語化

```java
@PostMapping
public String create(@Valid AssetForm form, BindingResult result, ...) {
    if (result.hasErrors()) {
        return "assets/new";  // バリデーションエラー → 同画面に戻る
    }
    // ...
}
```

**システムエラー**:
- `GlobalExceptionHandler` で 500 エラーをキャッチし、ユーザーフレンドリーなエラー画面を表示
- スタックトレースはユーザーに見せない（ログに出力のみ）

---

### MyBatis XML の規約

```xml
<!-- ✅ 良い例: #{} でプリペアドステートメント -->
<select id="selectByIdAndUserId" resultType="Asset">
    SELECT id, user_id, name, amount, category, recorded_date
    FROM assets
    WHERE id = #{id}
      AND user_id = #{userId}
</select>

<!-- ❌ 悪い例: ${} は SQLインジェクションのリスクあり -->
<select id="selectByUserId" resultType="Asset">
    SELECT * FROM assets WHERE user_id = ${userId}
</select>
```

**ルール**:
- パラメータは必ず `#{}` を使う（`${}` は禁止）
- `SELECT *` は禁止。必要なカラムを明示する
- SQL は XML マッパー（`.xml`）に記述し、Java コードに SQL を埋め込まない

---

### Thymeleaf テンプレートの規約

```html
<!-- ✅ 良い例: th:text / th:value で自動エスケープ（XSS 対策） -->
<td th:text="${asset.name}">資産名</td>
<input th:value="${form.amount}" type="number">

<!-- ❌ 悪い例: th:utext はエスケープされない（XSS リスク） -->
<td th:utext="${asset.name}">資産名</td>
```

- ユーザー入力値の表示には必ず `th:text` / `th:value` を使う
- `th:utext` は信頼できる静的テキストのみに限定する
- CSRF トークンは Thymeleaf が自動付与するため手動追加不要

---

## Git運用ルール

### ブランチ戦略（Git Flow）

```
main                         # 本番リリース済みの安定版
└── develop                  # 開発・統合ブランチ
    ├── feature/[機能名]      # 新機能開発（例: feature/asset-crud）
    ├── fix/[修正内容]        # バグ修正（例: fix/auth-redirect）
    └── refactor/[対象]       # リファクタリング
```

**運用ルール**:
- `main` / `develop` への直接コミット禁止。必ず PR を経由する
- `feature/*` / `fix/*` は `develop` から分岐し、完了後に `develop` へマージ
- `main` へのマージは `develop` から。リリース時のみ実施
- ブランチ名は kebab-case（例: `feature/dashboard-graph`）

---

### コミットメッセージ規約（Conventional Commits）

**フォーマット**:
```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type 一覧**:
| Type | 用途 |
|------|------|
| `feat` | 新機能 |
| `fix` | バグ修正 |
| `docs` | ドキュメント |
| `style` | フォーマット（動作に影響なし） |
| `refactor` | リファクタリング |
| `test` | テスト追加・修正 |
| `chore` | ビルド・依存関係更新等 |

**良い例**:
```
feat(asset): 資産新規登録機能を実装

- AssetController に POST /assets を追加
- AssetService.create() でバリデーション後に INSERT
- Thymeleaf フォームと BindingResult によるエラー表示

Closes #12
```

---

### プルリクエストプロセス

**作成前チェックリスト**:
- [ ] `mvn test` が全てパスする
- [ ] Checkstyle エラーがない
- [ ] 認可チェック（userId 一致確認）が実装されている
- [ ] バリデーションエラーの日本語メッセージが設定されている

**PR テンプレート**:
```markdown
## 変更の種類
- [ ] 新機能 (feat)
- [ ] バグ修正 (fix)
- [ ] リファクタリング (refactor)
- [ ] ドキュメント (docs)

## 変更内容
### 何を変更したか
[簡潔な説明]

### なぜ変更したか
[背景・理由]

### どのように変更したか
- [変更点1]
- [変更点2]

## テスト
- [ ] Service 層のユニットテストを追加
- [ ] Controller 層の統合テストを追加
- [ ] 手動でブラウザ動作確認済み

## 関連 Issue
Closes #[番号]

## レビューポイント
[レビュアーに特に見てほしい点]
```

---

## テスト戦略

### テストピラミッド

```
         /\
        /E2E\          少（手動確認）
       /------\
      / 統合   \        中（@SpringBootTest + H2）
     /----------\
    / ユニット   \      多（JUnit + Mockito）
   /--------------\
```

**カバレッジ目標**:
- Service 層ユニットテスト: 80% 以上
- Controller 統合テスト: 主要シナリオ（正常系・認証エラー・認可エラー）

---

### ユニットテスト（Service 層）

**フレームワーク**: JUnit 5 + Mockito

```java
@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetService assetService;

    @Test
    void findByIdAndUserId_存在する自分の資産_正常に取得できる() {
        // Given
        Asset expected = new Asset();
        expected.setId(1L);
        expected.setUserId(10L);
        when(assetMapper.selectByIdAndUserId(1L, 10L)).thenReturn(expected);

        // When
        Asset actual = assetService.findByIdAndUserId(1L, 10L);

        // Then
        assertThat(actual.getId()).isEqualTo(1L);
    }

    @Test
    void findByIdAndUserId_存在しない資産_ResourceNotFoundExceptionをスロー() {
        // Given
        when(assetMapper.selectByIdAndUserId(99L, 10L)).thenReturn(null);

        // When / Then
        assertThrows(
            ResourceNotFoundException.class,
            () -> assetService.findByIdAndUserId(99L, 10L)
        );
    }
}
```

---

### 統合テスト（Controller 層）

**フレームワーク**: `@SpringBootTest` + MockMvc + H2

```java
@SpringBootTest
@AutoConfigureMockMvc
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithAnonymousUser
    void 未ログインでアクセス_ログイン画面にリダイレクト() throws Exception {
        mockMvc.perform(get("/assets"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "testuser")
    void ログイン済みで資産一覧_200を返す() throws Exception {
        mockMvc.perform(get("/assets"))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/list"));
    }
}
```

**テストメソッド命名**: `[対象]_[状況]_[期待結果]()` の日本語表記

---

## コードレビュー基準

### レビューポイント

**必須確認事項**:
- [ ] 他ユーザーの資産への認可チェックが `Service` 層で実施されている
- [ ] SQL インジェクション対策（`#{}` 使用・`${}` 禁止）
- [ ] XSS 対策（`th:text` / `th:value` 使用）
- [ ] パスワード・機密情報がコードやログに出力されていない

**品質確認事項**:
- [ ] 命名規則に従っているか（メソッド名・変数名・テンプレート名）
- [ ] Controller が Service を経由せず Mapper を直接呼び出していないか
- [ ] バリデーションエラーメッセージが日本語で表示されるか
- [ ] テストが追加されているか（特に Service 層）

### レビューコメントの書き方

**優先度の明示**:
```
[必須] 認可チェックが抜けています。他ユーザーの資産IDを直接指定されると操作できてしまいます。
       Service 層で userId の一致確認を追加してください。

[推奨] N+1 クエリになっています。集計は GROUP BY で1クエリにまとめることを検討してください。

[提案] このメソッド名を findByUserId → findAllByUserId にするとより明確かもしれません。

[質問] ここで BigDecimal.ZERO を返す意図を教えていただけますか？
```

---

## 開発環境セットアップ

### 必要なツール

| ツール | バージョン | インストール |
|--------|-----------|------------|
| JDK | 21 (LTS) | [Eclipse Temurin](https://adoptium.net/) または `brew install temurin@21` |
| Maven | 3.9.x | `brew install maven` |
| MySQL | 8.0.x | `brew install mysql` |
| IDE | IntelliJ IDEA / Eclipse / VS Code + Java Extension Pack | 任意 |

### セットアップ手順

```bash
# 1. リポジトリのクローン
git clone <URL>
cd asset-mp

# 2. MySQL にデータベースを作成
mysql -u root -p -e "CREATE DATABASE asset_mp CHARACTER SET utf8mb4;"

# 3. 環境変数（または application-local.yml）を設定
export DB_URL=jdbc:mysql://localhost:3306/asset_mp
export DB_USER=root
export DB_PASS=your_password

# 4. テーブル作成（DDL を実行）
mysql -u root -p asset_mp < src/main/resources/schema.sql

# 5. 初期ユーザーを作成（BCrypt ハッシュ済みパスワードで INSERT）
mysql -u root -p asset_mp < src/main/resources/data.sql

# 6. アプリケーションを起動
mvn spring-boot:run

# 7. ブラウザで確認
open http://localhost:8080/login
```

### ローカル設定ファイル（.gitignore に含める）

```yaml
# src/main/resources/application-local.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/asset_mp
    username: root
    password: your_local_password
```

`application.yml` はデフォルト値を持たない環境変数を参照するため、ローカル開発では以下のいずれかで設定を提供する:

```bash
# 方法A: 環境変数で指定
export DB_URL=jdbc:mysql://localhost:3306/asset_mp
export DB_USER=root
export DB_PASS=your_local_password
mvn spring-boot:run

# 方法B: application-local.yml を Spring Profile で読み込む
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### よく使うコマンド

```bash
# テスト実行（H2 インメモリDB使用、環境変数不要）
mvn test

# アプリ起動（DevTools でホットリロード有効）
mvn spring-boot:run

# ビルド（実行可能 JAR 生成）
mvn package

# 依存関係の更新確認
mvn versions:display-dependency-updates
```

---

## 実装チェックリスト

### 新機能追加時

- [ ] Controller: `@Valid` によるバリデーション・`BindingResult` の確認
- [ ] Service: `userId` による認可チェック（他ユーザーデータへのアクセス防止）
- [ ] Mapper: `#{}` プリペアドステートメントを使用（`${}` 禁止）
- [ ] テンプレート: `th:text` / `th:value` でエスケープ（`th:utext` 禁止）
- [ ] テスト: Service ユニットテスト・Controller 統合テストを追加
- [ ] エラーメッセージ: `messages.properties` に日本語メッセージを追加

### セキュリティチェック

- [ ] パスワードを平文でログ出力していない
- [ ] SQL に `${}` を使っていない
- [ ] 他ユーザーのリソースにアクセス可能な経路がない
- [ ] 機密情報（パスワード・DBのURL等）がコミットに含まれていない

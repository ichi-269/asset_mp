# 機能設計書 (Functional Design Document)

## システム構成図

```mermaid
graph TB
    Browser[ブラウザ]
    Security[Spring Security フィルター]
    Controller[Controller層 Spring MVC]
    Service[Service層]
    Mapper[Mapper層 MyBatis]
    MySQL[(MySQL)]
    ChartJS[Chart.js CDN]

    Browser -->|HTTPリクエスト| Security
    Security -->|認証済みリクエスト| Controller
    Controller -->|HTML レスポンス Thymeleaf| Browser
    Controller --> Service
    Service --> Mapper
    Mapper -->|SQL| MySQL
    Browser -->|グラフ描画| ChartJS
```

---

## 技術スタック

| 分類 | 技術 | 選定理由 |
|------|------|----------|
| 言語 | Java 21 | Spring Boot 3.x との親和性・長期サポート |
| フレームワーク | Spring Boot 3.x | 依存性管理・自動設定・Security統合 |
| テンプレートエンジン | Thymeleaf | Spring MVC との統合・CSRF連携 |
| O/Rマッパー | MyBatis | SQLを明示的に書けるためチューニングしやすい |
| データベース | MySQL 8.x | 実績・将来のクラウド移行対応 |
| 認証 | Spring Security 6.x | フォーム認証・CSRF・BCrypt対応 |
| グラフ描画 | Chart.js (CDN) | 円・折れ線・棒グラフを軽量に実現 |
| バリデーション | Spring Validation (Bean Validation) | アノテーションベースの入力検証 |
| ボイラープレート削減 | Lombok | getter/setter/constructor自動生成 |

---

## データモデル定義

### エンティティ: User

```java
@Data
public class User {
    private Long id;          // AUTO_INCREMENT PK
    private String username;  // ログインID、最大50文字、UNIQUE
    private String password;  // BCryptハッシュ、255文字
    private LocalDateTime createdAt;
}
```

**制約**:
- `username`: NOT NULL, UNIQUE, 最大50文字
- `password`: NOT NULL, BCrypt ハッシュ値

---

### エンティティ: Asset

```java
@Data
public class Asset {
    private Long id;              // AUTO_INCREMENT PK
    private Long userId;          // FK → users.id
    private String name;          // 資産名、最大100文字
    private BigDecimal amount;    // 金額 DECIMAL(15,2)、0以上
    private String category;      // 株式|債券|現金|不動産|その他
    private LocalDate recordedDate; // 記録日
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**制約**:
- `userId`: NOT NULL, FK（ユーザーが削除されると関連資産も削除: CASCADE）
- `name`: NOT NULL, 最大100文字
- `amount`: NOT NULL, DECIMAL(15,2), >= 0
- `category`: NOT NULL, ENUM('株式','債券','現金','不動産','その他')
- `recordedDate`: NOT NULL

---

### ER図

```mermaid
erDiagram
    USERS ||--o{ ASSETS : owns
    USERS {
        bigint id PK
        varchar username
        varchar password
        datetime created_at
    }
    ASSETS {
        bigint id PK
        bigint user_id FK
        varchar name
        decimal amount
        varchar category
        date recorded_date
        datetime created_at
        datetime updated_at
    }
```

---

## コンポーネント設計

### Controller層

#### AuthController

**責務**: ログイン画面・新規登録画面のルーティングと登録処理

```java
@Controller
public class AuthController {
    @GetMapping("/login")
    String loginForm();

    @GetMapping("/register")
    String registerForm(UserRegistrationForm form);

    @PostMapping("/register")
    String register(@Valid UserRegistrationForm form, BindingResult result);
    // バリデーションエラー・パスワード不一致・ユーザー名重複 → register ビューに戻る
    // 成功 → redirect:/login?registered
}
```

#### DashboardController

**責務**: ダッシュボード画面の表示とグラフ用データの集計・提供

```java
@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    @GetMapping
    String dashboard(
        @RequestParam(defaultValue = "all") String period,  // all|last_year
        Model model,
        @AuthenticationPrincipal UserDetails userDetails
    );
}
```

`period` パラメータ（全グラフ・集計の対象期間を制御）:

| 値 | 表示名 | 対象期間 |
|----|-------|---------|
| `all` | 全期間 | 全履歴データ |
| `last_year` | 過去一年間 | `recorded_date >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR)` |

#### AssetController

**責務**: 資産の一覧・新規作成・編集・削除のCRUD操作

```java
@Controller
@RequestMapping("/assets")
public class AssetController {
    @GetMapping               String list(Model model, ...);
    @GetMapping("/new")       String newForm(Model model);
    @PostMapping              String create(@Valid AssetForm form, BindingResult result, ...);
    @GetMapping("/{id}/edit") String editForm(@PathVariable Long id, Model model, ...);
    @PostMapping("/{id}")     String update(@PathVariable Long id, @Valid AssetForm form, ...);
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, ...);
}
```

**依存関係**: `AssetService`

---

### Service層

#### AssetService

**責務**: 資産CRUDのビジネスロジック・認可チェック・グラフ用データ集計

```java
@Service
public class AssetService {
    // CRUD
    List<Asset> findByUserId(Long userId);
    Asset findByIdAndUserId(Long id, Long userId);  // 他ユーザーデータは404
    void create(Asset asset);
    void update(Asset asset);
    void delete(Long id, Long userId);

    // グラフ用集計（period: "all"|"last_year"）
    BigDecimal sumByUserIdAndPeriod(Long userId, String period);               // 合計資産額
    List<CategorySummary> sumByCategoryAndPeriod(Long userId, String period);  // カテゴリ別集計
    List<MonthlyTotal> sumByMonthAndPeriod(Long userId, String period);        // 月次推移（折れ線）
    List<PeriodSummary> sumMonthlyPeriodByPeriod(Long userId, String period);  // 月×カテゴリ別（棒グラフ）
}
```

**認可ルール**: `findByIdAndUserId` / `delete` は `userId` が一致しない場合 `ResourceNotFoundException`（→ 404）を投げる

**バリデーション**:
- `period` が `all|last_year` 以外 → `IllegalArgumentException`（→ 400）

---

### Mapper層（MyBatis）

#### AssetMapper

```java
@Mapper
public interface AssetMapper {
    List<Asset> selectByUserId(Long userId);
    Asset selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
    void insert(Asset asset);
    void update(Asset asset);
    void deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    // 集計クエリ（period: "all"|"last_year"）
    BigDecimal sumAmountByUserIdAndPeriod(@Param("userId") Long userId, @Param("period") String period);
    List<CategorySummary> selectCategorySummaryByPeriod(@Param("userId") Long userId, @Param("period") String period);
    List<MonthlyTotal> selectMonthlyTotalsByPeriod(@Param("userId") Long userId, @Param("period") String period);
    List<PeriodSummary> selectMonthlyPeriodSummaryByPeriod(@Param("userId") Long userId, @Param("period") String period);
}
```

#### UserMapper

```java
@Mapper
public interface UserMapper {
    User selectByUsername(String username);       // UserDetailsService から利用
    boolean existsByUsername(String username);    // 新規登録の重複チェック
    void insert(User user);                       // 新規ユーザー登録（useGeneratedKeys=true）
}
```

---

### フォームオブジェクト

#### AssetForm（入力バリデーション用）

```java
@Data
public class AssetForm {
    @NotBlank
    @Size(max = 100)
    private String name;

    @NotNull
    @DecimalMin("0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotBlank
    private String category;  // 株式|債券|現金|不動産|その他

    @NotNull
    private LocalDate recordedDate;
}
```

---

### 集計DTOクラス

```java
@Data
public class CategorySummary {
    private String category;
    private BigDecimal totalAmount;
}

@Data
public class PeriodSummary {
    private String label;        // 表示用ラベル（例: "2024-01"）
    private String category;
    private BigDecimal totalAmount;
}
```

---

## 画面遷移図

```mermaid
stateDiagram-v2
    [*] --> ログイン画面: 未認証アクセス
    ログイン画面 --> ダッシュボード: ログイン成功
    ログイン画面 --> ログイン画面: 認証失敗（エラー表示）

    ダッシュボード --> 資産一覧: 一覧リンク
    資産一覧 --> 資産新規入力: 「新規登録」ボタン
    資産一覧 --> 資産編集: 「編集」ボタン
    資産新規入力 --> 資産一覧: 保存成功
    資産新規入力 --> 資産新規入力: バリデーションエラー
    資産編集 --> 資産一覧: 保存成功 / 削除成功
    資産編集 --> 資産編集: バリデーションエラー

    ダッシュボード --> ログイン画面: ログアウト
    資産一覧 --> ログイン画面: ログアウト
```

---

## ユースケース図（シーケンス）

### ユースケース1: ログイン

```mermaid
sequenceDiagram
    participant User as ブラウザ
    participant Security as Spring Security
    participant DB as MySQL

    User->>Security: POST /login (username, password)
    Security->>DB: SELECT * FROM users WHERE username=?
    DB-->>Security: User レコード
    Security->>Security: BCrypt.matches(rawPw, hashedPw)
    alt 認証成功
        Security-->>User: 302 Redirect /dashboard
    else 認証失敗
        Security-->>User: 302 /login?error
    end
```

---

### ユースケース2: 資産新規入力

```mermaid
sequenceDiagram
    participant User as ブラウザ
    participant Controller as AssetController
    participant Service as AssetService
    participant Mapper as AssetMapper
    participant DB as MySQL

    User->>Controller: POST /assets (AssetForm)
    Controller->>Controller: @Valid バリデーション
    alt バリデーションエラー
        Controller-->>User: 200 /assets/new（エラー表示）
    else バリデーション成功
        Controller->>Service: create(asset)
        Service->>Mapper: insert(asset)
        Mapper->>DB: INSERT INTO assets ...
        DB-->>Mapper: OK
        Mapper-->>Service: OK
        Service-->>Controller: OK
        Controller-->>User: 302 Redirect /assets
    end
```

---

### ユースケース3: ダッシュボード表示

```mermaid
sequenceDiagram
    participant User as ブラウザ
    participant Controller as DashboardController
    participant Service as AssetService
    participant Mapper as AssetMapper

    User->>Controller: GET /dashboard?scope=monthly
    Controller->>Service: sumByUserId(userId)
    Service->>Mapper: selectAmountSum
    Mapper-->>Service: 合計資産額
    Controller->>Service: sumByCategory(userId)
    Service->>Mapper: selectCategorySummary
    Mapper-->>Service: カテゴリ別集計リスト
    Controller->>Service: sumByPeriod(userId, "monthly")
    Service->>Mapper: selectPeriodSummary
    Mapper-->>Service: 期間別集計リスト
    Controller-->>User: 200 dashboard.html (Model にデータ注入)
    User->>User: Chart.js でグラフ描画
```

---

## グラフ集計ロジック

### スコープ定義

| スコープ | X軸単位 | 集計対象期間 | label フォーマット例 |
|---------|---------|------------|-------------------|
| yearly | 月（1〜12月） | 当年1月〜12月 | `"2024-01"` |
| monthly | 週（第1〜5週） | 当月1日〜末日 | `"第1週"` |
| weekly | 曜日（月〜日） | 当週月〜日 | `"月"` / `"火"` … `"日"` |

### selectPeriodSummary SQL 仕様

MyBatis の `<choose>` タグで `scope` パラメータに応じて GROUP BY 単位を切り替える動的 SQL を使用する。

```xml
<select id="selectPeriodSummary" resultType="PeriodSummary">
    SELECT
        <choose>
            <when test="scope == 'yearly'">
                DATE_FORMAT(recorded_date, '%Y-%m') AS label,
            </when>
            <when test="scope == 'monthly'">
                CONCAT('第', CEIL(DAY(recorded_date) / 7.0), '週') AS label,
            </when>
            <otherwise>
                ELT(DAYOFWEEK(recorded_date), '日','月','火','水','木','金','土') AS label,
            </otherwise>
        </choose>
        category,
        SUM(amount) AS totalAmount
    FROM assets
    WHERE user_id = #{userId}
      AND <choose>
            <when test="scope == 'yearly'">
                YEAR(recorded_date) = YEAR(CURDATE())
            </when>
            <when test="scope == 'monthly'">
                YEAR(recorded_date)  = YEAR(CURDATE())
                AND MONTH(recorded_date) = MONTH(CURDATE())
            </when>
            <otherwise>
                YEARWEEK(recorded_date, 1) = YEARWEEK(CURDATE(), 1)
            </otherwise>
          </choose>
    GROUP BY label, category
    ORDER BY label, category
</select>
```

**補足**:
- `scope` が不正値の場合は Service 層で `IllegalArgumentException` をスローして 400 を返す
- weekly スコープの `ELT(DAYOFWEEK(...), '日','月',...)` は MySQL の DAYOFWEEK が日曜=1 のため `日,月,火,水,木,金,土` の順で定義する

### グラフ種別とデータソース

| グラフ | データソース | 表示内容 |
|-------|------------|---------|
| 円グラフ | `sumByCategory` | カテゴリ別資産合計の比率 |
| 折れ線グラフ | `sumByPeriod`（全カテゴリ合算） | 期間ごとの資産合計推移 |
| 棒グラフ | `sumByPeriod`（カテゴリ別） | 期間×カテゴリのグループ棒グラフ |

---

## UI設計

### 画面一覧

| URL | 画面名 | テンプレートファイル |
|-----|--------|------------------|
| `/login` | ログイン | `templates/login.html` |
| `/dashboard` | ダッシュボード | `templates/dashboard.html` |
| `/assets` | 資産一覧 | `templates/assets/list.html` |
| `/assets/new` | 資産新規入力 | `templates/assets/new.html` |
| `/assets/{id}/edit` | 資産編集 | `templates/assets/edit.html` |

### 資産一覧の表示項目

| 項目 | フォーマット |
|------|------------|
| 資産名 | そのまま表示 |
| 金額 | カンマ区切り、円単位（例: ¥1,000,000） |
| カテゴリ | そのまま表示 |
| 記録日 | YYYY/MM/DD |
| 操作 | 編集リンク・削除ボタン |

### カテゴリカラーコーディング（グラフ）

| カテゴリ | 色コード |
|---------|---------|
| 株式 | #4e79a7 |
| 債券 | #f28e2b |
| 現金 | #76b7b2 |
| 不動産 | #e15759 |
| その他 | #59a14f |

---

## パフォーマンス最適化

- **インデックス**: `assets.user_id` にインデックスを設定（ユーザーIDによる絞り込みが主要クエリ）
- **集計クエリ**: ダッシュボードの集計はアプリ側でなくMyBatisのSQL（GROUP BY）で処理
- **N+1防止**: カテゴリ別集計は1クエリで取得（アプリ側ループで集計しない）

---

## セキュリティ考慮事項

| 項目 | 対策 |
|------|------|
| 認証 | Spring Security フォーム認証、セッション管理 |
| パスワード | BCryptPasswordEncoder（コスト係数10） |
| CSRF | Spring Security CSRF トークン（Thymeleaf自動付与） |
| 認可 | Service層で `userId` の一致確認（他ユーザーデータ → 404） |
| SQLインジェクション | MyBatis プリペアドステートメント（`#{}` 使用） |
| XSS | Thymeleaf の自動エスケープ（`th:text` / `th:value` 使用） |
| セッション固定 | Spring Security デフォルトでログイン後にセッションIDを再生成 |

---

## エラーハンドリング

### エラーの分類

| エラー種別 | 発生箇所 | 処理 | ユーザーへの表示 |
|-----------|---------|------|-----------------|
| バリデーションエラー | Controller（@Valid） | 同画面に戻る（BindingResult） | フィールド近くに日本語エラーメッセージ |
| 認証失敗 | Spring Security | `/login?error` にリダイレクト | 「IDまたはパスワードが違います」 |
| 他ユーザーの資産アクセス | Service | `ResourceNotFoundException` → 404 | 404画面 |
| DB接続エラー | Mapper | 500エラー → `/error` | 「システムエラーが発生しました」 |

### グローバルエラーハンドラ

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String handleNotFound(Model model);

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    String handleGeneral(Model model);
}
```

---

## テスト戦略

### ユニットテスト

- `AssetService`: 認可チェック（自分の資産は取得できる・他ユーザーは404）
- `AssetService`: 集計ロジック（カテゴリ別・期間別の集計結果）
- `AssetForm`: バリデーション（必須・金額・カテゴリの組み合わせ）

### 統合テスト（Spring Boot Test）

- `AssetController`: 未ログインで `/assets` にアクセスすると `/login` にリダイレクト
- `AssetController`: ログイン済みで POST /assets → DB に保存されて `/assets` にリダイレクト
- `AssetController`: 他ユーザーの資産IDに GET /assets/{id}/edit → 404

### E2Eテスト（手動確認シナリオ）

1. ログイン → ダッシュボード表示 → 合計資産額が正しい
2. 資産新規登録 → 一覧に表示される → ダッシュボードのグラフに反映される
3. 資産編集 → 金額変更 → 一覧・ダッシュボードに更新が反映される
4. 資産削除 → 一覧から消える → ダッシュボードの合計が減る
5. スコープ切り替え（年間・月間・週間）でグラフが変わる

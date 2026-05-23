# リポジトリ構造定義書 (Repository Structure Document)

## プロジェクト構造

```
asset-mp/
├── src/
│   ├── main/
│   │   ├── java/com/example/assetmp/
│   │   │   ├── controller/        # プレゼンテーション層（Spring MVC）
│   │   │   ├── service/           # サービス層（ビジネスロジック）
│   │   │   ├── mapper/            # データアクセス層（MyBatis）
│   │   │   ├── entity/            # DBエンティティ
│   │   │   ├── dto/               # フォーム・集計用 DTO
│   │   │   ├── config/            # Spring Security 等の設定クラス
│   │   │   ├── exception/         # 例外クラス・グローバルハンドラ
│   │   │   └── AssetMpApplication.java
│   │   └── resources/
│   │       ├── templates/         # Thymeleaf テンプレート
│   │       ├── mapper/            # MyBatis XML マッパー
│   │       ├── static/            # CSS・JS 等の静的ファイル
│   │       └── application.yml
│   └── test/
│       └── java/com/example/assetmp/
│           ├── service/           # ユニットテスト（Service 層）
│           ├── controller/        # 統合テスト（Controller 層）
│           └── mapper/            # Mapper テスト（H2 使用）
├── docs/                          # プロジェクトドキュメント
│   ├── ideas/                     # 初期アイデア・壁打ち資料
│   ├── product-requirements.md
│   ├── functional-design.md
│   ├── architecture.md
│   ├── repository-structure.md
│   ├── development-guidelines.md
│   └── glossary.md
├── .claude/                       # Claude Code 設定
├── pom.xml                        # Maven 依存管理
└── README.md
```

---

## ディレクトリ詳細

### controller/（プレゼンテーション層）

**役割**: HTTP リクエストの受付・バリデーション・Thymeleaf テンプレートへのデータ提供

**配置ファイル**:
- `AuthController.java`: ログイン画面のルーティング
- `DashboardController.java`: ダッシュボード・グラフデータ提供
- `AssetController.java`: 資産 CRUD 操作

**命名規則**:
- `[ドメイン名]Controller.java`（PascalCase + `Controller` 接尾辞）

**依存関係**:
- 依存可能: `service/`
- 依存禁止: `mapper/`（データ層への直接アクセス禁止）

---

### service/（サービス層）

**役割**: ビジネスロジック・認可チェック・集計処理・トランザクション管理

**配置ファイル**:
- `AssetService.java`: 資産 CRUD + ダッシュボード集計ロジック

**命名規則**:
- `[ドメイン名]Service.java`（PascalCase + `Service` 接尾辞）

**依存関係**:
- 依存可能: `mapper/`, `entity/`, `dto/`, `exception/`
- 依存禁止: `controller/`（上位レイヤーへの依存禁止）

---

### mapper/（データアクセス層）

**役割**: MyBatis インターフェース定義。SQL は `resources/mapper/*.xml` に記述

**配置ファイル**:
- `AssetMapper.java`: 資産テーブルの CRUD + 集計クエリ
- `UserMapper.java`: ユーザーテーブルの照会（Spring Security 用）

**命名規則**:
- `[ドメイン名]Mapper.java`（PascalCase + `Mapper` 接尾辞）

**依存関係**:
- 依存可能: `entity/`, `dto/`
- 依存禁止: `service/`, `controller/`

---

### entity/（エンティティ）

**役割**: DB テーブルに対応する Java クラス（Lombok `@Data` 使用）

**配置ファイル**:
- `Asset.java`: assets テーブルのエンティティ
- `User.java`: users テーブルのエンティティ

**命名規則**:
- `[テーブル名の単数形].java`（PascalCase）

---

### dto/（フォーム・集計 DTO）

**役割**: 画面入力フォームや集計クエリの結果を格納するオブジェクト

**配置ファイル**:
- `AssetForm.java`: 資産入力フォーム（Bean Validation アノテーション付き）
- `CategorySummary.java`: カテゴリ別集計結果 DTO
- `PeriodSummary.java`: 期間別集計結果 DTO

**命名規則**:
- フォーム: `[ドメイン名]Form.java`
- 集計: `[集計単位]Summary.java`

---

### config/（設定クラス）

**役割**: Spring Security・その他インフラ設定

**配置ファイル**:
- `SecurityConfig.java`: フォーム認証・CSRF・BCrypt 設定

**命名規則**:
- `[機能名]Config.java`

---

### exception/（例外クラス）

**役割**: アプリ固有の例外クラスとグローバルエラーハンドラ

**配置ファイル**:
- `ResourceNotFoundException.java`: 他ユーザーのリソースアクセス時に発生（→ 404）
- `GlobalExceptionHandler.java`: `@ControllerAdvice` によるグローバルエラー処理

---

### resources/templates/（Thymeleaf テンプレート）

**役割**: HTML テンプレート。Controller から Model 経由でデータを受け取り描画

```
templates/
├── login.html                  # ログイン画面
├── dashboard.html              # ダッシュボード（グラフ）
├── assets/
│   ├── list.html               # 資産一覧
│   ├── new.html                # 資産新規入力
│   └── edit.html               # 資産編集
├── error/
│   ├── 404.html                # 404 エラー画面
│   └── 500.html                # 500 エラー画面
└── fragments/
    └── layout.html             # 共通レイアウト（ヘッダー・ナビ・フッター）
```

**命名規則**:
- 画面テンプレート: `[機能].html`（kebab-case）
- フラグメント: `fragments/[部品名].html`

---

### resources/mapper/（MyBatis XML マッパー）

**役割**: SQL を記述する XML ファイル。Java インターフェース（`mapper/*.java`）と 1:1 対応

```
mapper/
├── AssetMapper.xml
└── UserMapper.xml
```

**命名規則**:
- `[対応するMapper名].xml`

---

### resources/static/（静的ファイル）

**役割**: CSS・独自 JavaScript を配置。Chart.js は CDN のため不要

```
static/
├── css/
│   └── style.css
└── js/
    └── dashboard.js            # Chart.js 呼び出しコード（dashboard.html 用）
```

---

### テストディレクトリ

```
src/test/java/com/example/assetmp/
├── service/
│   └── AssetServiceTest.java   # ユニットテスト（Mockito でMapper をモック）
├── controller/
│   └── AssetControllerTest.java # 統合テスト（@SpringBootTest + MockMvc）
└── mapper/
    └── AssetMapperTest.java    # Mapper テスト（H2 インメモリ DB）
```

**命名規則**:
- `[テスト対象クラス名]Test.java`

---

## ファイル配置規則

### ソースファイル

| ファイル種別 | 配置先 | 命名規則 | 例 |
|------------|--------|---------|-----|
| Controller クラス | `controller/` | `[Domain]Controller.java` | `AssetController.java` |
| Service クラス | `service/` | `[Domain]Service.java` | `AssetService.java` |
| Mapper インターフェース | `mapper/` | `[Domain]Mapper.java` | `AssetMapper.java` |
| エンティティ | `entity/` | `[TableName].java` | `Asset.java` |
| フォーム DTO | `dto/` | `[Domain]Form.java` | `AssetForm.java` |
| 集計 DTO | `dto/` | `[Unit]Summary.java` | `CategorySummary.java` |
| 設定クラス | `config/` | `[Feature]Config.java` | `SecurityConfig.java` |
| 例外クラス | `exception/` | `[Type]Exception.java` | `ResourceNotFoundException.java` |
| HTML テンプレート | `resources/templates/` | `[feature].html` | `dashboard.html` |
| XML マッパー | `resources/mapper/` | `[Domain]Mapper.xml` | `AssetMapper.xml` |

### テストファイル

| テスト種別 | 配置先 | 命名規則 |
|-----------|--------|---------|
| ユニットテスト | `test/.../service/` | `[Class]Test.java` |
| 統合テスト | `test/.../controller/` | `[Class]Test.java` |
| Mapper テスト | `test/.../mapper/` | `[Class]Test.java` |

---

## 命名規則

### Java クラス名

| 種別 | ルール | 例 |
|------|--------|-----|
| Controller | PascalCase + `Controller` | `AssetController` |
| Service | PascalCase + `Service` | `AssetService` |
| Mapper | PascalCase + `Mapper` | `AssetMapper` |
| Entity | PascalCase（テーブル名単数形） | `Asset`, `User` |
| Form DTO | PascalCase + `Form` | `AssetForm` |
| 集計 DTO | PascalCase + `Summary` | `CategorySummary` |
| 例外 | PascalCase + `Exception` | `ResourceNotFoundException` |
| Config | PascalCase + `Config` | `SecurityConfig` |

### テンプレートファイル名

- 全て小文字 + ハイフン区切り（kebab-case）
- 例: `list.html`, `new.html`, `edit.html`

### MyBatis XML の namespace

- `namespace` には対応する Mapper インターフェースの完全修飾名を使用
- 例: `com.example.assetmp.mapper.AssetMapper`

---

## 依存関係のルール

### レイヤー間の依存（許可方向）

```
Controller
    ↓ (依存可能)
Service
    ↓ (依存可能)
Mapper
    ↓ (SQL)
MySQL
```

**禁止される依存**:
- `Mapper` → `Service` (❌)
- `Mapper` → `Controller` (❌)
- `Service` → `Controller` (❌)
- `Controller` → `Mapper` の直接アクセス (❌)

---

## スケーリング戦略

### 機能の追加

| 規模 | 方針 |
|------|------|
| 小規模（フィールド追加等） | 既存クラスを修正 |
| 中規模（新エンドポイント追加） | 既存の `controller/`, `service/` に新クラスを追加 |
| 大規模（新ドメイン追加） | 必要に応じてパッケージをサブパッケージに分割（例: `service/asset/`, `service/user/`） |

### ファイルサイズ管理

- 1クラス 300行以下を推奨
- 300行を超えたら責務の分割を検討（例: `AssetService` を `AssetCrudService` と `AssetSummaryService` に分割）

---

## 除外設定（.gitignore）

```
target/                # Maven ビルド成果物
*.class
.env                   # 環境変数ファイル（DB パスワード等）
application-local.yml  # ローカル設定ファイル
*.log
.DS_Store
.idea/
*.iml
```

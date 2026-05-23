# 技術仕様書 (Architecture Design Document)

## テクノロジースタック

### 言語・ランタイム

| 技術 | バージョン | 選定理由 |
|------|-----------|----------|
| Java | 21 (LTS) | Spring Boot 3.x の必須バージョン。2030年まで長期サポート保証 |
| Maven | 3.9.x | Spring Initializr 標準のビルドツール。依存管理と lifecycle が整備されている |

### フレームワーク・ライブラリ

| 技術 | バージョン | 用途 | 選定理由 |
|------|-----------|------|----------|
| Spring Boot | 3.3.x | アプリケーション基盤 | 自動設定・依存管理・組み込みTomcatでサーバレス起動が容易 |
| Spring MVC | 6.x (同梱) | HTTPルーティング・MVC | Spring Boot 標準。アノテーションベースで直感的な実装 |
| Spring Security | 6.x (同梱) | 認証・認可・CSRF | フォーム認証・BCrypt・CSRF保護がすぐに使える統合ソリューション |
| Thymeleaf | 3.x (同梱) | サーバーサイドテンプレート | Spring Security との統合（CSRF自動付与・SEC 方言）が充実 |
| MyBatis | 3.5.x | O/Rマッパー | SQLを明示的に書けるため集計クエリのチューニングが容易。JPA より学習コストが低い |
| Lombok | 1.18.x | ボイラープレート削減 | @Data/@Builder でgetter/setter/コンストラクタを自動生成 |
| Spring Validation | 3.x (同梱) | 入力バリデーション | Bean Validation アノテーションで宣言的な検証が可能 |
| Chart.js | 4.x (CDN) | グラフ描画 | 円・折れ線・棒グラフを軽量なJSライブラリで実現。CDN配信で依存管理不要 |

### データベース

| 技術 | バージョン | 用途 | 選定理由 |
|------|-----------|------|----------|
| MySQL | 8.0.x | メインDB | 実績・DATE/DECIMAL型のサポート・将来のクラウド移行（RDS等）に対応 |

### 開発ツール

| 技術 | バージョン | 用途 | 選定理由 |
|------|-----------|------|----------|
| Spring Boot DevTools | 3.3.x | ホットリロード | ファイル変更時に自動再起動、開発効率向上 |
| H2 Database (test) | 2.x | テスト用インメモリDB | 統合テスト時にMySQL不要で高速に実行 |
| JUnit 5 | 5.x (同梱) | テストフレームワーク | Spring Boot Test との統合が標準 |

---

## アーキテクチャパターン

### レイヤードアーキテクチャ（Spring MVC 標準）

```
┌────────────────────────────────────────────────┐
│  プレゼンテーション層                              │
│  Controller (Spring MVC) + Thymeleaf            │
│  Spring Security フィルターチェーン                │
├────────────────────────────────────────────────┤
│  サービス層                                       │
│  Service（ビジネスロジック・認可チェック・集計）     │
├────────────────────────────────────────────────┤
│  データアクセス層                                  │
│  Mapper（MyBatis）+ XML マッパー                  │
├────────────────────────────────────────────────┤
│  インフラ層                                       │
│  MySQL 8.0                                      │
└────────────────────────────────────────────────┘
```

#### プレゼンテーション層
- **責務**: HTTP リクエスト受付・バリデーション・Thymeleaf テンプレートのレンダリング
- **許可**: Service 層の呼び出し
- **禁止**: Mapper（データ層）への直接アクセス・ビジネスロジックの実装

#### サービス層
- **責務**: ビジネスロジック（認可チェック・集計）・トランザクション管理
- **許可**: Mapper 層の呼び出し
- **禁止**: Controller への依存・HttpServletRequest の参照

#### データアクセス層
- **責務**: SQL の実行・エンティティのマッピング
- **許可**: MySQL への SQL 発行
- **禁止**: ビジネスロジックの実装

---

## パッケージ構成

```
com.example.assetmp
├── controller/
│   ├── AuthController.java         # ログイン画面のルーティング
│   ├── DashboardController.java    # ダッシュボード表示
│   └── AssetController.java        # 資産 CRUD
├── service/
│   └── AssetService.java           # 資産ビジネスロジック・集計
├── mapper/
│   ├── AssetMapper.java            # 資産 SQL インターフェース
│   └── UserMapper.java             # ユーザー SQL インターフェース
├── entity/
│   ├── Asset.java                  # 資産エンティティ
│   └── User.java                   # ユーザーエンティティ
├── dto/
│   ├── AssetForm.java              # 入力フォーム（バリデーション付き）
│   ├── CategorySummary.java        # カテゴリ別集計 DTO
│   └── PeriodSummary.java          # 期間別集計 DTO
├── config/
│   └── SecurityConfig.java         # Spring Security 設定
├── exception/
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
└── AssetMpApplication.java

resources/
├── templates/
│   ├── login.html
│   ├── dashboard.html
│   ├── assets/
│   │   ├── list.html
│   │   ├── new.html
│   │   └── edit.html
│   ├── error/
│   │   ├── 404.html
│   │   └── 500.html
│   └── fragments/
│       └── layout.html             # 共通レイアウト（ヘッダー・ナビ）
├── mapper/
│   ├── AssetMapper.xml
│   └── UserMapper.xml
└── application.yml
```

---

## データ永続化戦略

### ストレージ方式

| データ種別 | ストレージ | フォーマット | 理由 |
|-----------|----------|-------------|------|
| ユーザーデータ | MySQL 8.0 | `users` テーブル | 認証情報を安全にRDB管理 |
| 資産データ | MySQL 8.0 | `assets` テーブル | 集計クエリ（GROUP BY）が容易 |
| セッション | サーバーメモリ | Spring デフォルトセッション | 個人・小規模利用のためRDB保存不要 |

### バックアップ戦略

- **方式**: `mysqldump` による定期バックアップ（初期は手動、将来的にcron化）
- **保存先**: ローカルファイルシステム（`/backup/asset-mp-YYYYMMDD.sql`）
- **世代管理**: 最新7世代を保持
- **復元方法**: `mysql -u root -p asset_mp < backup.sql`

---

## データベース設計

### DDL

```sql
CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE assets (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT         NOT NULL,
    name          VARCHAR(100)   NOT NULL,
    amount        DECIMAL(15,2)  NOT NULL,
    category      VARCHAR(50)    NOT NULL,
    recorded_date DATE           NOT NULL,
    created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_assets_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_assets_user_id (user_id),
    INDEX idx_assets_recorded_date (recorded_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### インデックス戦略

| インデックス | 対象カラム | 理由 |
|------------|----------|------|
| `idx_assets_user_id` | `assets.user_id` | ユーザーIDによる絞り込みが全クエリの主条件 |
| `idx_assets_recorded_date` | `assets.recorded_date` | 期間絞り込みクエリ（年間・月間・週間）で使用 |

---

## Spring Security 設定

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(Customizer.withDefaults()); // CSRF 保護有効
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10); // コスト係数10
    }
}
```

---

## パフォーマンス要件

### レスポンスタイム

| 操作 | 目標時間 | 測定環境 |
|------|---------|---------|
| ダッシュボード初期表示 | 2秒以内 | ローカル環境、資産データ100件 |
| 資産一覧表示 | 3秒以内 | ローカル環境、500件 |
| 資産新規保存 | 1秒以内 | ローカル環境 |
| ログイン認証 | 1秒以内（BCrypt考慮） | ローカル環境 |

### リソース使用量

| リソース | 上限 | 理由 |
|---------|------|------|
| JVM ヒープ | 512MB | 個人利用の小規模アプリのため |
| DB コネクション | 10（HikariCP デフォルト） | 同時接続は少数のため |

---

## セキュリティアーキテクチャ

### 多層防御

```
1. Spring Security フィルターチェーン
   └─ 未認証リクエストを /login にリダイレクト
   └─ CSRF トークン検証（POST/PUT/DELETE）

2. Controller 層
   └─ @Valid によるリクエストパラメータのバリデーション

3. Service 層
   └─ userId の一致確認（認可チェック）
   └─ 他ユーザーのリソースアクセスは ResourceNotFoundException（404）

4. Mapper 層
   └─ MyBatis #{} によるプリペアドステートメント（SQLインジェクション対策）

5. View 層
   └─ Thymeleaf th:text / th:value による自動エスケープ（XSS対策）
```

### 機密情報管理

```yaml
# application.yml（本番では環境変数で上書き）
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/asset_mp}
    username: ${DB_USER:root}
    password: ${DB_PASS:password}
```

---

## スケーラビリティ設計

### 現フェーズ（個人・少数ユーザー）

- 単一サーバー + MySQL で十分
- セッションはサーバーメモリに格納（スケールアウト不要）
- 接続プールは HikariCP デフォルト（最大10接続）

### 将来的な拡張パス

| ユーザー規模 | 対応方針 |
|------------|---------|
| 〜10ユーザー | 現構成のまま |
| 〜100ユーザー | MySQL をクラウド（RDS等）に移行、アプリをコンテナ化（Docker）|
| 100ユーザー以上 | セッションを Redis 管理、ロードバランサー追加 |

---

## テスト戦略

### ユニットテスト

- **フレームワーク**: JUnit 5 + Mockito
- **対象**: `AssetService`（認可チェック・集計ロジック）・`AssetForm`（バリデーション）
- **カバレッジ目標**: Service 層 80% 以上

### 統合テスト

- **フレームワーク**: Spring Boot Test + H2 インメモリ DB
- **対象**: Controller → Service → Mapper の結合動作
- **主要シナリオ**:
  - 未ログインで保護リソースにアクセス → 302 /login
  - ログイン済みで資産を登録 → DB に保存される
  - 他ユーザーの資産 ID にアクセス → 404

### E2Eテスト（手動）

- ブラウザでの画面操作によるゴールデンパス確認（機能設計書のシナリオに基づく）

---

## 技術的制約

### 環境要件

- **OS**: macOS / Linux / Windows（JDK 21 が動作する環境）
- **JDK**: 21 以上
- **MySQL**: 8.0 以上
- **メモリ**: 最小 1GB（JVM + MySQL）
- **ディスク**: 最小 500MB（アプリ + DB + ログ）

### セキュリティ制約

- パスワードは平文で保存・ログ出力を禁止
- BCrypt コスト係数は 10 以上を維持（変更しない）
- CSRF 保護は無効化しない

---

## 依存関係管理

| ライブラリ | 用途 | バージョン管理方針 |
|-----------|------|-------------------|
| spring-boot-starter-* | 各種 Spring Boot スターター | Spring Boot BOM で統一管理（個別バージョン指定しない） |
| mybatis-spring-boot-starter | MyBatis 統合 | Spring Boot との互換バージョンを固定指定 |
| mysql-connector-j | JDBC ドライバ | Spring Boot BOM 管理 |
| lombok | ボイラープレート削減 | Spring Boot BOM 管理 |
| Chart.js | グラフ描画（CDN） | `4.x` 固定（破壊的変更リスクを避けるため） |

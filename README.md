# Asset MP

カテゴリ別に資産を記録し、グラフで推移・内訳を確認できる個人資産管理 Web アプリです。

## 機能

- **ダッシュボード**: 最新月の資産合計・カテゴリ別内訳（円グラフ）、月次推移（折れ線グラフ）、期間×カテゴリ別積み上げ棒グラフ
- **資産 CRUD**: 金額・カテゴリ・年月の入力・編集・削除。同月・同カテゴリへの再入力は自動合算
- **ユーザー認証**: ユーザー登録・ログイン（BCrypt パスワード、CSRF 保護）

## 技術スタック

| 技術 | バージョン |
|------|-----------|
| Java | 21 |
| Spring Boot | 3.3.x |
| Spring Security | 6.x |
| MyBatis | 3.5.x |
| Thymeleaf | 3.x |
| MySQL | 8.0.x |
| Chart.js | 4.x (CDN) |

## セットアップ

### 前提条件

- JDK 21 以上
- MySQL 8.0 以上
- Maven 3.9.x 以上

### データベース準備

```sql
CREATE DATABASE asset_mp CHARACTER SET utf8mb4;
```

テーブルは起動時に `src/main/resources/schema.sql` が自動作成されます（`spring.sql.init` 設定が必要な場合は application-local.yml を参照）。

### ローカル設定ファイルの作成

`src/main/resources/application-local.yml` を作成し、DB 接続情報を記載します（このファイルは `.gitignore` 済みでリポジトリに含まれません）。

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/asset_mp?useSSL=false&serverTimezone=Asia/Tokyo&characterEncoding=UTF-8
    username: root
    password: your-password
```

### 起動

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

ブラウザで `http://localhost:8080` を開き、ユーザー登録からはじめてください。

### テスト実行

```bash
./mvnw test
```

テストは H2 インメモリ DB を使用するため MySQL 不要です。

## 環境変数による設定（本番環境等）

`application-local.yml` の代わりに環境変数を使用することもできます。

| 環境変数 | 説明 |
|---------|------|
| `DB_URL` | JDBC 接続 URL |
| `DB_USER` | DB ユーザー名 |
| `DB_PASS` | DB パスワード |

```bash
DB_URL=jdbc:mysql://... DB_USER=root DB_PASS=secret ./mvnw spring-boot:run
```

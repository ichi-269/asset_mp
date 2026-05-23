# 要求内容: プロジェクト初期セットアップ

## 目的

Asset MP の実装に必要な Maven プロジェクト基盤ファイルと設定ファイル一式を作成する。
アプリケーション起動可能な状態まで整備するが、ビジネスロジックは含まない。

## 対象

- `pom.xml`: 全依存関係の定義
- `src/main/java/com/example/assetmp/AssetMpApplication.java`: Spring Boot エントリポイント
- `src/main/resources/application.yml`: アプリケーション設定（DB・MyBatis・Thymeleaf）
- `src/main/resources/schema.sql`: DDL（users / assets テーブル）
- `src/main/resources/data.sql`: 初期データ（テストユーザー BCrypt ハッシュ済み）
- `.gitignore`: 除外設定

## 制約

- Java 21 / Spring Boot 3.3.x
- MyBatis 3.5.x (mybatis-spring-boot-starter 3.0.x)
- MySQL 8.0.x
- 機密情報（DBパスワード等）は環境変数で管理
- BCrypt コスト係数 10

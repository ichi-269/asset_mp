# 設計: プロジェクト初期セットアップ

## 依存関係

### pom.xml

- **Parent**: `spring-boot-starter-parent` 3.3.9
- **Java**: 21
- **主要 dependency**:
  - `spring-boot-starter-web`（Spring MVC + 組み込み Tomcat）
  - `spring-boot-starter-thymeleaf`（テンプレートエンジン）
  - `spring-boot-starter-security`（認証・認可・CSRF）
  - `spring-boot-starter-validation`（Bean Validation）
  - `mybatis-spring-boot-starter` 3.0.3（MyBatis 統合）
  - `mysql-connector-j`（JDBC ドライバ、runtime scope）
  - `spring-boot-devtools`（ホットリロード、optional）
  - `lombok`（ボイラープレート削減、optional）
  - `com.h2database:h2`（テスト用インメモリ DB、test scope）
  - `spring-boot-starter-test`（JUnit 5 + Mockito、test scope）
  - `spring-security-test`（MockMvc テスト、test scope）

## application.yml 設計

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/asset_mp}
    username: ${DB_USER:root}
    password: ${DB_PASS:password}
    driver-class-name: com.mysql.cj.jdbc.Driver
  mybatis:
    mapper-locations: classpath:mapper/*.xml
    type-aliases-package: com.example.assetmp.entity
    configuration:
      map-underscore-to-camel-case: true
  thymeleaf:
    cache: false
  messages:
    basename: messages
    encoding: UTF-8
```

## schema.sql / data.sql

- DDL は architecture.md の定義に準拠
- `data.sql`: username=`user1`, password=`password` をBCrypt(コスト10)でハッシュ化したレコードを1件

## ディレクトリ構造

src/ が存在しないため、全パッケージディレクトリと空のプレースホルダーファイルを作成する。

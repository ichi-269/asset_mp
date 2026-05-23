# タスクリスト: プロジェクト初期セットアップ

## タスク一覧

- [x] T01: pom.xml を作成する
- [x] T02: AssetMpApplication.java を作成する
- [x] T03: application.yml を作成する
- [x] T04: schema.sql を作成する（DDL）
- [x] T05: data.sql を作成する（初期ユーザーデータ）
- [x] T06: .gitignore を作成する
- [x] T07: src/ のパッケージディレクトリ構造を作成する（.gitkeep）

## 完了条件

- `mvn validate` がエラーなく通る
- `src/main/` 以下にすべてのパッケージディレクトリが存在する
- 機密情報が直接 pom.xml / application.yml に含まれていない

## 申し送り事項

**実装完了日**: 2026-05-16

**計画と実績の差分**:
- 計画: T01〜T07の7タスク
- 実績: 上記に加え implementation-validator の指摘を受けて3点を修正
  1. `application.yml` の `mybatis:` ブロックがトップレベルになっていなかった（`spring.mybatis` → `mybatis`）
  2. `data.sql` のコメントから平文パスワード記載を削除
  3. `src/test/resources/application-test.yml` を追加（H2 + MySQL MODE）

**学んだこと**:
- Spring Boot MyBatis Starter の設定キーは `spring.mybatis.*` でなく `mybatis.*`（トップレベル）
- H2 の MySQL 互換モード: `MODE=MySQL;DATABASE_TO_LOWER=TRUE` が schema.sql 再利用に必要

**次回への改善提案**:
- pom.xml のバージョンはプロジェクト開始時に `mvn dependency:tree` で依存確認を推奨
- 次のタスクで `SecurityConfig.java`・エンティティ・Mapper を実装する際、`application-test.yml` の schema.sql との整合を忘れずに確認すること

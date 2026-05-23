# 資産管理アプリ 設計アイデア

## 1. プロジェクト概要

個人の資産をカテゴリ別に記録・管理し，グラフで視覚的に確認できるWebアプリケーション。

| 項目           | 内容                            |
| -------------- | ------------------------------- |
| アプリ種別     | Webブラウザ向け資産管理アプリ   |
| フレームワーク | Spring Boot                     |
| フロントエンド | Thymeleaf                       |
| バックエンド   | Java                            |
| DB アクセス    | MyBatis                         |
| データベース   | MySQL                           |
| 認証方式       | Spring Security（フォーム認証） |

---

## 2. 主要機能

### 2-1. ログイン機能

å

- Spring Security によるフォーム認証
- ユーザーID / パスワードでのログイン・ログアウト
- ログイン済みでないと各画面へアクセス不可（セキュリティフィルター）
- パスワードは BCrypt でハッシュ化してDB保存

### 2-2. 資産新規入力

- 資産名・金額・カテゴリ・日付を入力
- カテゴリ選択（プルダウン）：株式 / 債券 / 現金 / 不動産 / その他
- 入力バリデーション（必須項目・金額の数値チェックなど）

### 2-3. 資産修正

- 登録済み資産の一覧から対象を選択して編集
- 各フィールド（金額・カテゴリ・日付など）の更新
- 削除機能も同画面から実施可能

### 2-4. 資産確認（グラフ表示）

- スコープ切り替え：**年間** / **月間** / **週間**
- グラフ種別（複数対応）：
  - **円グラフ**：カテゴリ別の資産比率
  - **折れ線グラフ**：資産推移（期間内合計の変化）
  - **棒グラフ**：期間別の資産比較。カテゴリごとに色分けされた棒を並べて表示（grouped bar chart）
- グラフライブラリ：Chart.js（Thymeleafから読み込み）
- 合計資産額のサマリー表示

---

## 3. 画面構成

```
/login                  ログイン画面
/dashboard              ダッシュボード（資産確認・グラフ）
/assets/new             資産新規入力
/assets/{id}/edit       資産修正
/assets                 資産一覧（修正・削除の起点）
```

---

## 4. データベース設計（案）

### users テーブル

| カラム名   | 型                       | 説明           |
| ---------- | ------------------------ | -------------- |
| id         | BIGINT AUTO_INCREMENT PK | ユーザーID     |
| username   | VARCHAR(50)              | ログインID     |
| password   | VARCHAR(255)             | BCryptハッシュ |
| created_at | DATETIME                 | 登録日時       |

### assets テーブル

| カラム名      | 型                       | 説明                          |
| ------------- | ------------------------ | ----------------------------- |
| id            | BIGINT AUTO_INCREMENT PK | 資産ID                        |
| user_id       | BIGINT FK                | ユーザーID                    |
| name          | VARCHAR(100)             | 資産名                        |
| amount        | DECIMAL(15,2)            | 金額                          |
| category      | VARCHAR(50)              | カテゴリ（株式/債券/現金 等） |
| recorded_date | DATE                     | 記録日                        |
| created_at    | DATETIME                 | 登録日時                      |
| updated_at    | DATETIME                 | 更新日時                      |

---

## 5. アーキテクチャ構成

```
[ブラウザ]
    │  HTTPリクエスト
    ▼
[Controller層] (Spring MVC)
    │  サービス呼び出し
    ▼
[Service層]
    │  DB操作
    ▼
[Mapper層 (MyBatis)]
    │  SQL発行
    ▼
[MySQL]
```

### パッケージ構成（案）

```
com.example.assetapp
├── controller/
│   ├── AuthController.java
│   ├── DashboardController.java
│   └── AssetController.java
├── service/
│   └── AssetService.java
├── mapper/
│   ├── AssetMapper.java
│   └── UserMapper.java
├── entity/
│   ├── Asset.java
│   └── User.java
├── config/
│   └── SecurityConfig.java
└── AssetAppApplication.java

resources/
├── templates/
│   ├── login.html
│   ├── dashboard.html
│   ├── assets/
│   │   ├── new.html
│   │   ├── edit.html
│   │   └── list.html
│   └── fragments/
│       └── layout.html
└── mapper/
    ├── AssetMapper.xml
    └── UserMapper.xml
```

---

## 6. 主要ライブラリ・依存関係

| ライブラリ                     | 用途                   |
| ------------------------------ | ---------------------- |
| spring-boot-starter-web        | MVC・REST              |
| spring-boot-starter-thymeleaf  | テンプレートエンジン   |
| spring-boot-starter-security   | 認証・認可             |
| mybatis-spring-boot-starter    | MyBatis連携            |
| mysql-connector-j              | JDBCドライバ           |
| Chart.js (CDN)                 | グラフ描画（フロント） |
| Lombok                         | ボイラープレート削減   |
| spring-boot-starter-validation | 入力バリデーション     |

---

## 7. 今後の拡張アイデア

- CSV / Excel エクスポート機能
- 資産目標設定・達成率の表示
- 外貨資産の為替換算（APIとの連携）
- マルチユーザー対応（家族間の共有）
- 通知機能（資産が目標額を下回ったときなど）

---

## 8. 開発ステップ（推奨順序）

1. Spring Boot プロジェクト初期セットアップ（Spring Initializr）
2. DBスキーマ作成・MyBatperMapper実装
3. Spring Security によるログイン機能実装
4. 資産CRUD（新規・修正・削除・一覧）実装
5. ダッシュボード・グラフ表示（Chart.js連携）実装
6. バリデーション・エラーハンドリング整備
7. UI調整・レスポンシブ対応

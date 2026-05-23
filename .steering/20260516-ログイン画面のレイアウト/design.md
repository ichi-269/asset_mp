# 設計: ログイン画面のレイアウト

## 方針

- 新規 CSS は style.css に `.auth-card` クラスとして追加する（新ファイル不要）
- login.html を register.html と同じ構造に揃える
- JS 不要、純 HTML + CSS のみ

## レイアウト構造

```
body（背景: #f5f7fa, flex center）
└── .auth-card（白背景、幅 380px、padding 40px、shadow、border-radius 12px）
    ├── .auth-logo（アプリ名 "Asset MP" 中央揃え）
    ├── h2（"ログイン" / "新規登録"）
    ├── .flash-message（エラー・成功メッセージ）
    ├── form
    │   ├── div × n（ラベル + input + エラー）
    │   └── button[type=submit]（幅 100%）
    └── .auth-footer（リンク中央揃え）
```

## CSS 追加箇所（style.css の末尾）

```css
/* ===== Auth pages (login / register) ===== */
.auth-body { ... }
.auth-card { ... }
.auth-logo { ... }
.auth-card h2 { ... }
.flash-message { ... }
.flash-message.error { ... }
.flash-message.success { ... }
.auth-card input[type="text"],
.auth-card input[type="password"] { ... }
.auth-card button[type="submit"] { ... }
.auth-footer { ... }
```

## 変更ファイル

| ファイル | 変更内容 |
|---------|---------|
| `static/css/style.css` | `.auth-card` 系クラス追加 |
| `templates/login.html` | style.css 読み込み・カードレイアウト適用 |
| `templates/register.html` | カードレイアウトに統一（現在は header がある） |

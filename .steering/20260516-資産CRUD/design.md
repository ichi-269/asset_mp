# 設計: 資産CRUD

## LoginUser（カスタム UserDetails）

既存の `UserDetailsServiceImpl` が返す Spring Security `User` は userId を持たない。
Controller で userId が必要なため、`LoginUser` クラスを導入して userId を保持する。

```java
// dto/LoginUser.java
public class LoginUser extends org.springframework.security.core.userdetails.User {
    private final Long userId;
    public LoginUser(Long userId, String username, String password, authorities) { ... }
    public Long getUserId() { return userId; }
}
```

`UserDetailsServiceImpl` を更新して `LoginUser` を返す。
Controller では `@AuthenticationPrincipal LoginUser loginUser` で userId を取得。

## 認可チェック

- Service の `findByIdAndUserId` は userId 不一致なら `ResourceNotFoundException` → 404
- `update` / `delete` は内部で `findByIdAndUserId` を呼び出して事前検証

## CRUD フロー

| 操作 | エンドポイント | 処理 |
|------|--------------|------|
| 一覧 | GET /assets | findByUserId → list.html |
| 新規フォーム | GET /assets/new | ModelAttribute(AssetForm) → new.html |
| 作成 | POST /assets | @Valid → エラーなら new.html / 成功なら redirect:/assets |
| 編集フォーム | GET /assets/{id}/edit | findByIdAndUserId → AssetForm に変換 → edit.html |
| 更新 | POST /assets/{id} | @Valid → エラーなら edit.html / 成功なら redirect:/assets |
| 削除 | POST /assets/{id}/delete | delete → redirect:/assets |

## AssetMapper メソッド

CRUD メソッドに加えてダッシュボード用集計クエリも同 Mapper に実装する。
集計メソッドは AssetService に含め、DashboardController から使う（後続機能）。

## バリデーション（messages.properties）

`AssetForm` の各フィールドに対応する日本語エラーメッセージを定義。

# 設計: SecurityConfig

## クラス構成

### User.java（entity/）
- Lombok `@Data` + `@Builder`
- フィールド: id, username, password, createdAt（LocalDateTime）
- `map-underscore-to-camel-case: true` が有効なので `created_at` → `createdAt` 自動変換

### UserMapper.java（mapper/）
- `@Mapper` アノテーション
- `User selectByUsername(String username)`

### UserMapper.xml（resources/mapper/）
- `#{username}` プリペアドステートメント必須（`${}` 禁止）
- SELECT は明示カラム列挙（SELECT * 禁止）

### UserDetailsServiceImpl.java（service/）
- `@Service` + `UserDetailsService` 実装
- `loadUserByUsername`: UserMapper.selectByUsername → User → Spring の UserDetails に変換
- ユーザーが見つからない場合は `UsernameNotFoundException` をスロー
- 権限は `ROLE_USER` のみ（シンプルな個人利用アプリ）

### SecurityConfig.java（config/）
- architecture.md の設定コードをベースに実装
- `BCryptPasswordEncoder(10)` を Bean 登録
- `/login`・`/css/**`・`/js/**` は全員アクセス許可
- それ以外は認証必須
- ログイン成功後は `/dashboard` へリダイレクト
- CSRF 有効（デフォルト）

## 依存関係

```
SecurityConfig → UserDetailsServiceImpl（@Autowired）
UserDetailsServiceImpl → UserMapper
UserMapper → User
```

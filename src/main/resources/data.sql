-- 初期テストユーザー (BCrypt cost=10)
-- パスワードは開発ガイドライン参照。本番環境では必ずパスワードを変更すること。
INSERT INTO users (username, password) VALUES
    ('user1', '$2a$10$o/XX2dnf3ss95w7e15JK/e//X1CEwmxJz8T7r84t4NORSpKWSDGMe')
ON DUPLICATE KEY UPDATE username = username;

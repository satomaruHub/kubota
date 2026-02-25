# Hackathon Template

Spring Boot（Java 21）用の開発テンプレートです。ログイン・新規登録・DB 連携が含まれています。

## 技術スタック

| 項目 | 内容 |
|------|------|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 3.2.x |
| Web | Spring MVC、Thymeleaf |
| セキュリティ | Spring Security（フォームログイン、BCrypt） |
| データアクセス | Spring Data JPA（Hibernate） |
| DB | PostgreSQL 16 |
| ビルド | Maven |
| 開発環境 | Dev Container（VS Code / Cursor） |

## 動作確認に必要なコマンド

### 前提

- 本リポジトリを **Dev Container で開いている**こと
- コンテナ内ターミナルで以下を実行する

### 1. ビルド・テスト

```bash
mvn -q verify
```

### 2. データベースの準備（初回または DB を消した後）

```bash
chmod +x scripts/create-db.sh && ./scripts/create-db.sh
```

### 3. アプリ起動

```bash
mvn spring-boot:run
```

### 4. 動作確認

- ブラウザで **http://localhost:8080** を開く
- **新規登録**: 「新規登録」→ ログインID・パスワードを入力して登録
- **ログイン**: 登録した ID/パスワードでログイン → ホーム画面へ遷移することを確認
- **ログアウト**: ホームの「ログアウト」→ ログイン画面に戻ることを確認

### 5. テストのみ実行

```bash
mvn test
```
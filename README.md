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

http://localhost:8080/

```

### 4. 動作確認

####データの中身を確認

PGPASSWORD="${POSTGRES_PASSWORD:-password}" psql -h "${POSTGRES_HOST:-localhost}" -U "${POSTGRES_USER:-user}" -d "${POSTGRES_DB:-hackathon_db}" -c "
SELECT id, login_id FROM users;
SELECT * FROM learning_records;
SELECT id, name, owner_id FROM guilds;
SELECT * FROM guild_members;
"

### 5. テストのみ実行

```bash
mvn test
```
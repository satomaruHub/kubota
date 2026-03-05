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

#### データの中身を確認

PGPASSWORD=password psql -h db -p 5432 -U user -d hackathon_db \
  -c "SELECT * FROM users;" \
  -c "SELECT * FROM learning_records;" \
  -c "SELECT * FROM guilds;" \
  -c "SELECT * FROM guild_members;" \
  -c "SELECT * FROM guild_posts;" \
  > /tmp/all_tables.txt 2>&1
  
cat /tmp/all_tables.txt

### 5. テストのみ実行

```bash
mvn test
```

### 6. 発表資料（.pptx）の生成

ハッカソン発表用の PowerPoint 資料を生成する場合:

```bash
python3 scripts/create-presentation.py
```

出力: `docs/hackathon-presentation.pptx`  
（Python 標準ライブラリのみで動作。よりリッチなレイアウトが必要な場合は `pip install python-pptx` を実行してから同じコマンドを実行すると、python-pptx で再生成される。）
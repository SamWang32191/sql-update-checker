# sql-update-checker

檢查 SQL UPDATE 語句是否有 WHERE 子句，防止意外全表更新。

## 功能

- 🔍 檢測沒有 WHERE 子句的 UPDATE 語句
- 🌐 Web 介面 - 貼上 SQL 或上傳檔案
- 🐳 Docker 容器化 - 可部署到 K8s
- ✅ REST API - 整合到 CI/CD

## 快速開始

### 本地執行

```bash
# 安裝依賴
npm install

# 編譯
npm run build

# 啟動伺服器
npm start
```

伺服器啟動後，開啟瀏覽器訪問 http://localhost:3000

### Docker 部署

```bash
# 建立映像檔
docker build -t sql-update-checker:latest .

# 執行容器
docker run -d -p 3000:3000 --name sql-update-checker sql-update-checker:latest
```

### Kubernetes 部署

```bash
# 建立映像檔（使用你的 registry）
docker build -t your-registry/sql-update-checker:latest .
docker push your-registry/sql-update-checker:latest
```

服務將在 NodePort 30080 上可用。

## API

### 健康檢查

```bash
GET /health

Response: { "status": "ok", "timestamp": "..." }
```

### 檢查 SQL

```bash
POST /api/check
Content-Type: application/json

{
  "sql": "UPDATE users SET name = 'test';",
  "filename": "optional.sql"
}

Response:
{
  "file": "optional.sql",
  "passed": false,
  "violations": [
    {
      "line": 1,
      "column": 1,
      "sql": "UPDATE users SET name = 'test'",
      "message": "UPDATE statement without WHERE clause - this will update all rows!"
    }
  ]
}
```

## 白名單

在 SQL 中使用註解忽略特定的 UPDATE：

```sql
-- UPDATE_CHECKER: ignore
UPDATE config SET value = 'default';
```

## 專案結構

```
sql-update-checker/
├── src/
│   ├── server.ts      # Express 伺服器
│   ├── parser.ts      # SQL 解析器
│   ├── analyzer.ts    # UPDATE 分析器
│   ├── whitelist.ts   # 白名單系統
│   └── types.ts       # 型別定義
├── public/
│   └── index.html     # Web 介面
├── k8s/
│   ├── deployment.yaml
│   └── service.yaml
├── Dockerfile
└── package.json
```

## 授權

MIT

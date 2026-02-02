# sql-update-checker - Docker Compose

本專案提供兩個 Docker Compose 檔案用於不同場景。

## 生產環境測試

使用 `docker-compose.yml`（完整構建，適合本機測試生產環境）：

```bash
# 啟動服務
docker-compose up -d

# 查看日誌
docker-compose logs -f

# 停止服務
docker-compose down
```

訪問 http://localhost:3000

**開發模式特點**：
- 原始碼即時掛載（修改 `src/` 或 `public/` 後需重新編譯）
- 使用 builder stage（包含開發依賴）

## 測試 API

```bash
# Health check
curl http://localhost:3000/health

# 測試檢查（無 WHERE）
curl -X POST http://localhost:3000/api/check \
  -H "Content-Type: application/json" \
  -d '{"sql": "UPDATE users SET name = '\''test'\'';"}'

# 測試檢查（有 WHERE，安全）
curl -X POST http://localhost:3000/api/check \
  -H "Content-Type: application/json" \
  -d '{"sql": "UPDATE users SET name = '\''test'\'' WHERE id = 1;"}'
```

## 重新構建

如果修改了 Dockerfile 或依賴：

```bash
# 生產環境
docker-compose up -d --build

# 開發環境
docker-compose -f docker-compose.dev.yml up -d --build
```

## 清理

```bash
# 停止並移除容器、網路
docker-compose down

# 同時移除映像檔
docker-compose down --rmi all

# 移除所有（包含 volumes）
docker-compose down -v --rmi all
```

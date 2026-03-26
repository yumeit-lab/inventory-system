# 詳細設計書

**システム名:** 在庫管理システム（InventorySystem）
**バージョン:** 1.0
**作成日:** 2026-03-25
**ステータス:** ドラフト

---

## 1. クラス設計

### 1.1 クラス一覧

| パッケージ | クラス名 | 役割 |
|-----------|----------|------|
| main | App | エントリーポイント。HTTPサーバーの起動・ルーティング設定 |
| model | Product | 商品マスタのデータモデル |
| model | StockIn | 入庫記録のデータモデル |
| model | StockOut | 出庫記録のデータモデル |
| model | InventoryItem | 在庫照会用のデータモデル（商品情報 + 在庫数） |
| dao | DatabaseManager | SQLiteの接続管理・テーブル初期化 |
| dao | ProductDao | 商品マスタのCRUD操作 |
| dao | StockInDao | 入庫記録のCRUD操作 |
| dao | StockOutDao | 出庫記録のCRUD操作 |
| service | ProductService | 商品マスタのビジネスロジック（バリデーション含む） |
| service | StockInService | 入庫のビジネスロジック |
| service | StockOutService | 出庫のビジネスロジック（在庫チェック含む） |
| service | InventoryService | 在庫数の集計ロジック |
| handler | ProductHandler | 商品マスタAPIのHTTPリクエスト処理 |
| handler | StockInHandler | 入庫APIのHTTPリクエスト処理 |
| handler | StockOutHandler | 出庫APIのHTTPリクエスト処理 |
| handler | InventoryHandler | 在庫照会APIのHTTPリクエスト処理 |
| handler | StaticFileHandler | 静的ファイル（HTML/CSS/JS）の配信 |
| util | JsonUtil | JSON文字列のパース・生成ユーティリティ |
| util | ValidationUtil | 共通バリデーションユーティリティ |

---

### 1.2 主要クラスの詳細

#### App.java

```
役割: HTTPサーバーを起動し、URLパスとハンドラーを紐付ける

主要メソッド:
  + main(String[] args): void
    → DatabaseManager.initialize() でDB初期化
    → HttpServer.create(new InetSocketAddress(8080), 0) でサーバー生成
    → 各パスにハンドラーを登録
    → server.start() で起動
```

#### Product.java

```
役割: 商品マスタの1レコードを表すデータクラス

フィールド:
  - int id
  - String productCode   // 商品コード（例: "PROD-001"）
  - String productName   // 商品名
  - String unit          // 単位（例: "個"）
  - String description   // 説明（null可）
  - String createdAt     // 登録日時

コンストラクタ:
  + Product()                          // デフォルト
  + Product(String, String, String, String)  // 新規登録用
```

#### ProductDao.java

```
役割: productsテーブルへのSQLアクセスをカプセル化する

主要メソッド:
  + findAll(): List<Product>
    → SELECT * FROM products ORDER BY id
  + findById(int id): Optional<Product>
    → SELECT * FROM products WHERE id = ?
  + findByCode(String code): Optional<Product>
    → SELECT * FROM products WHERE product_code = ?
  + insert(Product product): int  // 生成されたIDを返す
    → INSERT INTO products
  + update(Product product): boolean
    → UPDATE products WHERE id = ?
  + delete(int id): boolean
    → DELETE FROM products WHERE id = ?
  + hasTransactions(int id): boolean
    → stock_in・stock_out に該当商品の記録が存在するか確認
```

#### StockOutService.java

```
役割: 出庫処理のビジネスロジックを担当する

主要メソッド:
  + register(StockOut stockOut): ServiceResult
    → バリデーション実行
    → 現在在庫数を取得
    → 在庫数 >= 出庫数量 であるか確認
    → StockOutDao.insert() を呼び出す
    → ServiceResult（成功/失敗・メッセージ）を返す

  + getAll(): List<StockOut>
    → StockOutDao.findAll() を呼び出す
```

#### InventoryService.java

```
役割: 在庫数の集計を担当する

主要メソッド:
  + getInventoryList(): List<InventoryItem>
    → 全商品を取得
    → 各商品の累計入庫数・累計出庫数をDBから集計
    → 在庫数 = 入庫合計 - 出庫合計 を計算して返す

  + getCurrentStock(int productId): int
    → 指定商品の現在在庫数を返す
```

---

## 2. APIエンドポイント詳細

### 2.1 商品一覧取得

**GET /api/products**

リクエスト: なし

レスポンス（成功 200）:
```json
[
  {
    "id": 1,
    "productCode": "PROD-001",
    "productName": "ボールペン（黒）",
    "unit": "本",
    "description": "0.7mm芯",
    "createdAt": "2026-01-10 09:00:00"
  }
]
```

---

### 2.2 商品登録

**POST /api/products**

リクエストボディ:
```json
{
  "productCode": "PROD-002",
  "productName": "ノートA4",
  "unit": "冊",
  "description": "30枚"
}
```

レスポンス（成功 201）:
```json
{
  "success": true,
  "id": 2,
  "message": "商品を登録しました"
}
```

レスポンス（バリデーションエラー 400）:
```json
{
  "success": false,
  "message": "商品コードは必須です"
}
```

レスポンス（重複エラー 409）:
```json
{
  "success": false,
  "message": "商品コード「PROD-002」は既に登録されています"
}
```

---

### 2.3 商品更新

**PUT /api/products/{id}**

リクエストボディ:
```json
{
  "productName": "ノートA4（修正版）",
  "unit": "冊",
  "description": "40枚"
}
```

※ productCode は変更不可

レスポンス（成功 200）:
```json
{
  "success": true,
  "message": "商品情報を更新しました"
}
```

レスポンス（存在しない場合 404）:
```json
{
  "success": false,
  "message": "指定された商品が見つかりません"
}
```

---

### 2.4 商品削除

**DELETE /api/products/{id}**

リクエスト: なし

レスポンス（成功 200）:
```json
{
  "success": true,
  "message": "商品を削除しました"
}
```

レスポンス（入出庫履歴あり 409）:
```json
{
  "success": false,
  "message": "入出庫履歴が存在する商品は削除できません"
}
```

---

### 2.5 入庫登録

**POST /api/stock-in**

リクエストボディ:
```json
{
  "productId": 1,
  "quantity": 50,
  "stockDate": "2026-03-25",
  "note": "定期仕入れ"
}
```

レスポンス（成功 201）:
```json
{
  "success": true,
  "id": 10,
  "message": "入庫を登録しました"
}
```

---

### 2.6 出庫登録

**POST /api/stock-out**

リクエストボディ:
```json
{
  "productId": 1,
  "quantity": 10,
  "stockDate": "2026-03-25",
  "note": "営業部配布"
}
```

レスポンス（成功 201）:
```json
{
  "success": true,
  "id": 5,
  "message": "出庫を登録しました"
}
```

レスポンス（在庫不足 400）:
```json
{
  "success": false,
  "message": "在庫が不足しています（現在在庫: 3本）"
}
```

---

### 2.7 在庫一覧取得

**GET /api/inventory**

レスポンス（成功 200）:
```json
[
  {
    "productId": 1,
    "productCode": "PROD-001",
    "productName": "ボールペン（黒）",
    "unit": "本",
    "totalStockIn": 100,
    "totalStockOut": 30,
    "currentStock": 70
  }
]
```

---

## 3. バリデーション仕様

### 3.1 共通バリデーション

| チェック内容 | エラーメッセージ |
|-------------|-----------------|
| 必須項目が空または null | 「{項目名}は必須です」 |
| 数値項目に数値以外が入力された | 「{項目名}は数値で入力してください」 |
| 数値が1未満 | 「{項目名}は1以上の値を入力してください」 |
| 日付形式が不正（YYYY-MM-DD以外） | 「{項目名}はYYYY-MM-DD形式で入力してください」 |
| 未来日の入力 | 「{項目名}に未来の日付は設定できません」 |

### 3.2 商品マスタ固有のバリデーション

| チェック内容 | エラーメッセージ |
|-------------|-----------------|
| 商品コードが半角英数字・ハイフン以外を含む | 「商品コードは半角英数字・ハイフンのみ使用できます」 |
| 商品コードが20文字超 | 「商品コードは20文字以内で入力してください」 |
| 商品名が100文字超 | 「商品名は100文字以内で入力してください」 |
| 単位が10文字超 | 「単位は10文字以内で入力してください」 |
| 説明が500文字超 | 「説明は500文字以内で入力してください」 |
| 商品コードが重複 | 「商品コード「{code}」は既に登録されています」 |

### 3.3 出庫固有のバリデーション

| チェック内容 | エラーメッセージ |
|-------------|-----------------|
| 出庫数量が現在在庫数を超える | 「在庫が不足しています（現在在庫: {n}{unit}）」 |

---

## 4. エラーハンドリング方針

### 4.1 HTTPステータスコードの使い分け

| ステータス | 用途 |
|-----------|------|
| 200 OK | 取得・更新・削除の成功 |
| 201 Created | 登録の成功 |
| 400 Bad Request | バリデーションエラー・在庫不足など入力起因のエラー |
| 404 Not Found | 指定IDのリソースが存在しない |
| 405 Method Not Allowed | 対応していないHTTPメソッド |
| 409 Conflict | 重複エラー・依存関係による削除不可 |
| 500 Internal Server Error | 予期しないサーバー内部エラー |

### 4.2 例外処理の方針

- DAO層では SQLException をキャッチしてログ出力し、RuntimeException（DatabaseException）としてスローする
- Service層では DatabaseException をキャッチし、ServiceResult（失敗）に変換してハンドラーに返す
- Handler層では try-catch で予期しない例外をキャッチし、500エラーレスポンスを返す
- スタックトレースはコンソール（System.err）に出力する

### 4.3 エラーレスポンスの統一形式

```json
{
  "success": false,
  "message": "ユーザー向けのエラーメッセージ"
}
```

---

## 5. SQLクエリ仕様

### 5.1 商品一覧取得

```sql
SELECT id, product_code, product_name, unit, description, created_at
FROM products
ORDER BY id ASC;
```

### 5.2 商品の入出庫履歴確認（削除可否チェック）

```sql
SELECT
  (SELECT COUNT(*) FROM stock_in WHERE product_id = ?) +
  (SELECT COUNT(*) FROM stock_out WHERE product_id = ?) AS total_count;
```

`total_count > 0` の場合は削除不可とする。

### 5.3 在庫数の集計

```sql
SELECT
  p.id AS product_id,
  p.product_code,
  p.product_name,
  p.unit,
  COALESCE(SUM(si.quantity), 0) AS total_stock_in,
  COALESCE(SUM(so.quantity), 0) AS total_stock_out,
  COALESCE(SUM(si.quantity), 0) - COALESCE(SUM(so.quantity), 0) AS current_stock
FROM products p
LEFT JOIN stock_in si ON p.id = si.product_id
LEFT JOIN stock_out so ON p.id = so.product_id
GROUP BY p.id, p.product_code, p.product_name, p.unit
ORDER BY p.id ASC;
```

### 5.4 特定商品の現在在庫数取得

```sql
SELECT
  COALESCE((SELECT SUM(quantity) FROM stock_in WHERE product_id = ?), 0) -
  COALESCE((SELECT SUM(quantity) FROM stock_out WHERE product_id = ?), 0)
  AS current_stock;
```

### 5.5 入庫一覧取得（商品名付き）

```sql
SELECT
  si.id,
  si.product_id,
  p.product_name,
  p.unit,
  si.quantity,
  si.stock_date,
  si.note,
  si.created_at
FROM stock_in si
JOIN products p ON si.product_id = p.id
ORDER BY si.stock_date DESC, si.id DESC;
```

### 5.6 出庫一覧取得（商品名付き）

```sql
SELECT
  so.id,
  so.product_id,
  p.product_name,
  p.unit,
  so.quantity,
  so.stock_date,
  so.note,
  so.created_at
FROM stock_out so
JOIN products p ON so.product_id = p.id
ORDER BY so.stock_date DESC, so.id DESC;
```

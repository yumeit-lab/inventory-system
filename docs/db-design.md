# DB設計書

**システム名:** 在庫管理システム（InventorySystem）
**バージョン:** 1.0
**作成日:** 2026-03-25
**使用DB:** SQLite 3.x
**DBファイル名:** inventory.db

---

## 1. テーブル定義

### 1.1 products（商品マスタ）

| カラム名 | データ型 | NOT NULL | デフォルト | 説明 |
|---------|---------|----------|-----------|------|
| id | INTEGER | YES | （自動採番） | 主キー |
| product_code | TEXT | YES | - | 商品コード（半角英数字・ハイフン、最大20文字） |
| product_name | TEXT | YES | - | 商品名（最大100文字） |
| unit | TEXT | YES | - | 単位（例: 個、箱、kg、最大10文字） |
| description | TEXT | NO | NULL | 説明（最大500文字） |
| created_at | TEXT | YES | （現在日時） | 登録日時（YYYY-MM-DD HH:MM:SS形式） |

**制約:**
- `id`: PRIMARY KEY AUTOINCREMENT
- `product_code`: UNIQUE

---

### 1.2 stock_in（入庫記録）

| カラム名 | データ型 | NOT NULL | デフォルト | 説明 |
|---------|---------|----------|-----------|------|
| id | INTEGER | YES | （自動採番） | 主キー |
| product_id | INTEGER | YES | - | 商品ID（products.idへの参照） |
| quantity | INTEGER | YES | - | 入庫数量（1以上の整数） |
| stock_date | TEXT | YES | - | 入庫日（YYYY-MM-DD形式） |
| note | TEXT | NO | NULL | 備考（最大200文字） |
| created_at | TEXT | YES | （現在日時） | 登録日時（YYYY-MM-DD HH:MM:SS形式） |

**制約:**
- `id`: PRIMARY KEY AUTOINCREMENT
- `product_id`: FOREIGN KEY REFERENCES products(id)
- `quantity`: CHECK (quantity >= 1)

---

### 1.3 stock_out（出庫記録）

| カラム名 | データ型 | NOT NULL | デフォルト | 説明 |
|---------|---------|----------|-----------|------|
| id | INTEGER | YES | （自動採番） | 主キー |
| product_id | INTEGER | YES | - | 商品ID（products.idへの参照） |
| quantity | INTEGER | YES | - | 出庫数量（1以上の整数） |
| stock_date | TEXT | YES | - | 出庫日（YYYY-MM-DD形式） |
| note | TEXT | NO | NULL | 備考（最大200文字） |
| created_at | TEXT | YES | （現在日時） | 登録日時（YYYY-MM-DD HH:MM:SS形式） |

**制約:**
- `id`: PRIMARY KEY AUTOINCREMENT
- `product_id`: FOREIGN KEY REFERENCES products(id)
- `quantity`: CHECK (quantity >= 1)

---

## 2. インデックス定義

| インデックス名 | テーブル | カラム | 種別 | 目的 |
|-------------|---------|-------|------|------|
| idx_products_product_code | products | product_code | UNIQUE | 商品コードの一意性保証・検索高速化 |
| idx_stock_in_product_id | stock_in | product_id | 通常 | 商品別入庫集計の高速化 |
| idx_stock_in_stock_date | stock_in | stock_date | 通常 | 日付での絞り込み高速化 |
| idx_stock_out_product_id | stock_out | product_id | 通常 | 商品別出庫集計の高速化 |
| idx_stock_out_stock_date | stock_out | stock_date | 通常 | 日付での絞り込み高速化 |

---

## 3. CREATE TABLE文

```sql
-- 外部キー制約を有効化（SQLiteはデフォルト無効）
PRAGMA foreign_keys = ON;

-- 商品マスタ
CREATE TABLE IF NOT EXISTS products (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    product_code TEXT    NOT NULL UNIQUE,
    product_name TEXT    NOT NULL,
    unit         TEXT    NOT NULL,
    description  TEXT,
    created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- 入庫記録
CREATE TABLE IF NOT EXISTS stock_in (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id  INTEGER NOT NULL,
    quantity    INTEGER NOT NULL CHECK (quantity >= 1),
    stock_date  TEXT    NOT NULL,
    note        TEXT,
    created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 出庫記録
CREATE TABLE IF NOT EXISTS stock_out (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id  INTEGER NOT NULL,
    quantity    INTEGER NOT NULL CHECK (quantity >= 1),
    stock_date  TEXT    NOT NULL,
    note        TEXT,
    created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- インデックス
CREATE INDEX IF NOT EXISTS idx_stock_in_product_id  ON stock_in  (product_id);
CREATE INDEX IF NOT EXISTS idx_stock_in_stock_date  ON stock_in  (stock_date);
CREATE INDEX IF NOT EXISTS idx_stock_out_product_id ON stock_out (product_id);
CREATE INDEX IF NOT EXISTS idx_stock_out_stock_date ON stock_out (stock_date);
```

---

## 4. 初期データ（サンプルデータ）

アプリケーション起動時に、productsテーブルが空の場合にのみ以下のサンプルデータを投入する。

```sql
-- 商品マスタ サンプルデータ
INSERT INTO products (product_code, product_name, unit, description) VALUES
    ('PROD-001', 'ボールペン（黒）',   '本',  '0.7mm芯、ノック式'),
    ('PROD-002', 'ボールペン（赤）',   '本',  '0.7mm芯、ノック式'),
    ('PROD-003', 'ノートA4',          '冊',  '30枚、5mm方眼'),
    ('PROD-004', 'コピー用紙A4',      '箱',  '500枚入り'),
    ('PROD-005', 'クリアファイルA4',  '枚',  '透明、30穴なし');

-- 入庫サンプルデータ
INSERT INTO stock_in (product_id, quantity, stock_date, note) VALUES
    (1, 100, '2026-01-10', '初回仕入れ'),
    (2,  50, '2026-01-10', '初回仕入れ'),
    (3,  30, '2026-01-10', '初回仕入れ'),
    (4,  20, '2026-01-10', '初回仕入れ'),
    (5,  50, '2026-01-10', '初回仕入れ'),
    (1,  50, '2026-02-01', '2月補充'),
    (3,  20, '2026-02-15', '追加仕入れ');

-- 出庫サンプルデータ
INSERT INTO stock_out (product_id, quantity, stock_date, note) VALUES
    (1, 20, '2026-01-15', '営業部配布'),
    (2, 10, '2026-01-15', '営業部配布'),
    (3,  5, '2026-01-20', '総務部配布'),
    (4,  3, '2026-02-01', '印刷室補充'),
    (1, 30, '2026-02-10', '新入社員配布'),
    (5, 10, '2026-02-20', '会議室補充');
```

### サンプルデータによる在庫数（参考）

| 商品コード | 商品名 | 入庫合計 | 出庫合計 | 現在在庫 |
|-----------|--------|---------|---------|---------|
| PROD-001 | ボールペン（黒） | 150 | 50 | 100 |
| PROD-002 | ボールペン（赤） | 50 | 10 | 40 |
| PROD-003 | ノートA4 | 50 | 5 | 45 |
| PROD-004 | コピー用紙A4 | 20 | 3 | 17 |
| PROD-005 | クリアファイルA4 | 50 | 10 | 40 |

---

## 5. SQLiteに関する補足

### 5.1 データ型について

SQLiteは型アフィニティという仕組みを持ち、宣言した型と実際の格納型が異なる場合がある。本システムでは以下の方針とする。

| 用途 | 宣言型 | 備考 |
|------|-------|------|
| 主キー・数量 | INTEGER | Java側では `int` で扱う |
| 文字列全般 | TEXT | Java側では `String` で扱う |
| 日付・日時 | TEXT | `YYYY-MM-DD` または `YYYY-MM-DD HH:MM:SS` 形式で格納 |

### 5.2 接続方法（Java）

```java
// 依存関係: sqlite-jdbc（org.xerial:sqlite-jdbc）
String url = "jdbc:sqlite:inventory.db";
Connection conn = DriverManager.getConnection(url);

// 外部キー制約の有効化（接続後に必ず実行）
try (Statement stmt = conn.createStatement()) {
    stmt.execute("PRAGMA foreign_keys = ON");
}
```

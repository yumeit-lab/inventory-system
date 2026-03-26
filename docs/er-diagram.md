# ER図

**システム名:** 在庫管理システム（InventorySystem）
**バージョン:** 1.0
**作成日:** 2026-03-25

---

## 1. ER図（Mermaid）

```mermaid
erDiagram
    products {
        INTEGER id PK "主キー（自動採番）"
        TEXT product_code UK "商品コード（一意）"
        TEXT product_name "商品名"
        TEXT unit "単位（例: 個・箱・kg）"
        TEXT description "説明（NULL可）"
        TEXT created_at "登録日時"
    }

    stock_in {
        INTEGER id PK "主キー（自動採番）"
        INTEGER product_id FK "商品ID（productsへの外部キー）"
        INTEGER quantity "入庫数量"
        TEXT stock_date "入庫日（YYYY-MM-DD）"
        TEXT note "備考（NULL可）"
        TEXT created_at "登録日時"
    }

    stock_out {
        INTEGER id PK "主キー（自動採番）"
        INTEGER product_id FK "商品ID（productsへの外部キー）"
        INTEGER quantity "出庫数量"
        TEXT stock_date "出庫日（YYYY-MM-DD）"
        TEXT note "備考（NULL可）"
        TEXT created_at "登録日時"
    }

    products ||--o{ stock_in  : "1商品は複数の入庫記録を持つ"
    products ||--o{ stock_out : "1商品は複数の出庫記録を持つ"
```

---

## 2. リレーション説明

| リレーション | カーディナリティ | 説明 |
|------------|----------------|------|
| products - stock_in | 1対多 | 1つの商品に対して、入庫記録は0件以上存在する |
| products - stock_out | 1対多 | 1つの商品に対して、出庫記録は0件以上存在する |

**補足:**

- `stock_in.product_id` および `stock_out.product_id` は `products.id` を参照する外部キーである
- 入出庫記録が存在する商品は削除できない（アプリケーション側でチェック）
- SQLiteでは外部キー制約はデフォルトで無効のため、`PRAGMA foreign_keys = ON;` で有効化する

---

## 3. テーブル間の在庫数算出

在庫数はリアルタイムで計算する。保存された在庫数カラムは持たない。

```
現在在庫数 = SUM(stock_in.quantity) - SUM(stock_out.quantity)
             （同一 product_id の合計）
```

この設計により：
- 入出庫の履歴がすべて残る
- 過去時点の在庫数の再計算が可能
- データの不整合が起きにくい

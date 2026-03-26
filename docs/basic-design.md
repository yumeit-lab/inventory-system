# 基本設計書

**システム名:** 在庫管理システム（InventorySystem）
**バージョン:** 1.0
**作成日:** 2026-03-25
**ステータス:** ドラフト

---

## 1. システム構成図

```
[ブラウザ]
    |
    | HTTP (localhost:8080)
    |
[Java HTTPサーバー (com.sun.net.httpserver)]
    |-- 静的ファイル配信（HTML / CSS / JS）
    |-- APIリクエスト処理（JSON）
    |
[ビジネスロジック層]
    |-- ProductService（商品マスタ処理）
    |-- StockInService（入庫処理）
    |-- StockOutService（出庫処理）
    |-- InventoryService（在庫照会処理）
    |
[データアクセス層]
    |-- ProductDao
    |-- StockInDao
    |-- StockOutDao
    |
[SQLite データベース（inventory.db）]
    |-- products テーブル
    |-- stock_in テーブル
    |-- stock_out テーブル
```

---

## 2. 機能一覧

| 機能ID | 機能名 | 区分 | 対応画面 |
|--------|--------|------|----------|
| F-01 | 商品一覧表示 | 商品マスタ | 商品一覧画面 |
| F-02 | 商品登録 | 商品マスタ | 商品登録画面 |
| F-03 | 商品編集 | 商品マスタ | 商品編集画面 |
| F-04 | 商品削除 | 商品マスタ | 商品一覧画面（削除ボタン） |
| F-05 | 入庫一覧表示 | 入庫管理 | 入庫一覧画面 |
| F-06 | 入庫登録 | 入庫管理 | 入庫登録画面 |
| F-07 | 出庫一覧表示 | 出庫管理 | 出庫一覧画面 |
| F-08 | 出庫登録 | 出庫管理 | 出庫登録画面 |
| F-09 | 在庫一覧表示 | 在庫照会 | 在庫一覧画面 |

---

## 3. 画面一覧

| 画面ID | 画面名 | URL | 概要 |
|--------|--------|-----|------|
| S-01 | トップページ | / | 各機能へのナビゲーション |
| S-02 | 商品一覧画面 | /products | 商品マスタの一覧表示・削除 |
| S-03 | 商品登録画面 | /products/new | 商品の新規登録フォーム |
| S-04 | 商品編集画面 | /products/edit?id={id} | 商品情報の編集フォーム |
| S-05 | 入庫一覧画面 | /stock-in | 入庫記録の一覧表示 |
| S-06 | 入庫登録画面 | /stock-in/new | 入庫の登録フォーム |
| S-07 | 出庫一覧画面 | /stock-out | 出庫記録の一覧表示 |
| S-08 | 出庫登録画面 | /stock-out/new | 出庫の登録フォーム |
| S-09 | 在庫一覧画面 | /inventory | 現在在庫数の一覧表示 |

---

## 4. 画面遷移図

```mermaid
graph TD
    S01[トップページ /]
    S02[商品一覧 /products]
    S03[商品登録 /products/new]
    S04[商品編集 /products/edit]
    S05[入庫一覧 /stock-in]
    S06[入庫登録 /stock-in/new]
    S07[出庫一覧 /stock-out]
    S08[出庫登録 /stock-out/new]
    S09[在庫一覧 /inventory]

    S01 --> S02
    S01 --> S05
    S01 --> S07
    S01 --> S09

    S02 --> S03
    S02 --> S04
    S03 -->|登録成功| S02
    S04 -->|更新成功| S02

    S05 --> S06
    S06 -->|登録成功| S05

    S07 --> S08
    S08 -->|登録成功| S07
```

---

## 5. APIエンドポイント一覧

### 商品マスタ API

| メソッド | パス | 概要 |
|----------|------|------|
| GET | /api/products | 商品一覧取得 |
| GET | /api/products/{id} | 商品1件取得 |
| POST | /api/products | 商品新規登録 |
| PUT | /api/products/{id} | 商品情報更新 |
| DELETE | /api/products/{id} | 商品削除 |

### 入庫管理 API

| メソッド | パス | 概要 |
|----------|------|------|
| GET | /api/stock-in | 入庫一覧取得 |
| POST | /api/stock-in | 入庫登録 |

### 出庫管理 API

| メソッド | パス | 概要 |
|----------|------|------|
| GET | /api/stock-out | 出庫一覧取得 |
| POST | /api/stock-out | 出庫登録 |

### 在庫照会 API

| メソッド | パス | 概要 |
|----------|------|------|
| GET | /api/inventory | 在庫一覧取得（全商品の現在在庫数） |

---

## 6. データフロー概要

### 入庫登録の流れ

```
1. ユーザーが入庫登録フォームに入力（商品・数量・日付）
2. JavaScript が POST /api/stock-in にJSONを送信
3. StockInHandler がリクエストを受け取りバリデーション
4. StockInService が在庫数チェック（入庫は上限なし）
5. StockInDao が stock_in テーブルに INSERT
6. レスポンス（成功 or エラー）を JSON で返す
7. JavaScript が結果を受け取り、画面にメッセージ表示
```

### 出庫登録の流れ

```
1. ユーザーが出庫登録フォームに入力（商品・数量・日付）
2. JavaScript が POST /api/stock-out にJSONを送信
3. StockOutHandler がリクエストを受け取りバリデーション
4. StockOutService が在庫数チェック（数量 <= 現在在庫数）
5. 在庫不足の場合はエラーレスポンスを返す
6. 在庫十分な場合は StockOutDao が stock_out テーブルに INSERT
7. レスポンスを JSON で返す
```

### 在庫数算出の流れ

```
1. GET /api/inventory にリクエスト
2. InventoryService が全商品に対して在庫数を計算
3. 在庫数 = SUM(stock_in.quantity) - SUM(stock_out.quantity) をSQL集計
4. 商品情報と在庫数をセットにして返す
```

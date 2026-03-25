# 在庫管理システム

事務用品などの在庫を管理するWebアプリケーションです。
商品マスタの管理、入庫・出庫の記録、現在庫数の確認ができます。

---

## 動作要件

- JDK 17 以上
- インターネット接続（初回ビルド時にsqlite-jdbcをダウンロード）

---

## 環境構築手順

### 1. ビルドスクリプトを実行する

```bash
cd src
bash build.sh
```

実行すると以下の処理が行われます。

1. `lib/sqlite-jdbc-3.45.1.0.jar` をダウンロード（初回のみ）
2. Javaソースファイルをコンパイル
3. 静的ファイル（HTML/CSS/JS）をコピー
4. `inventory.jar` を生成

---

## 起動方法

```bash
java -jar inventory.jar
```

起動すると `inventory.db`（SQLiteデータベースファイル）が同じディレクトリに自動生成されます。
初回起動時はサンプルデータが自動投入されます。

---

## アクセス方法

ブラウザで以下のURLを開きます。

```
http://localhost:8080
```

---

## 機能一覧

| 機能 | 説明 |
|------|------|
| 商品マスタ管理 | 商品の登録・編集・削除。入出庫履歴がある商品は削除不可 |
| 入庫登録 | 商品の仕入れ記録を登録する |
| 出庫登録 | 商品の払い出し記録を登録する。在庫不足の場合はエラー |
| 在庫照会 | 商品ごとの累計入庫・累計出庫・現在庫数を一覧表示 |

---

## 画面一覧

| 画面 | URL |
|------|-----|
| トップ | http://localhost:8080/ |
| 商品マスタ一覧 | http://localhost:8080/products |
| 商品登録 | http://localhost:8080/products/new |
| 商品編集 | http://localhost:8080/products/edit?id={ID} |
| 入庫一覧 | http://localhost:8080/stock-in |
| 入庫登録 | http://localhost:8080/stock-in/new |
| 出庫一覧 | http://localhost:8080/stock-out |
| 出庫登録 | http://localhost:8080/stock-out/new |
| 在庫照会 | http://localhost:8080/inventory |

---

## ディレクトリ構成

```
src/
├── main/
│   ├── java/
│   │   ├── App.java                    # エントリーポイント・ルーティング設定
│   │   ├── model/
│   │   │   ├── Product.java            # 商品マスタモデル
│   │   │   ├── StockIn.java            # 入庫記録モデル
│   │   │   ├── StockOut.java           # 出庫記録モデル
│   │   │   └── InventoryItem.java      # 在庫照会モデル
│   │   ├── dao/
│   │   │   ├── DatabaseManager.java    # DB接続・初期化
│   │   │   ├── ProductDao.java         # 商品マスタCRUD
│   │   │   ├── StockInDao.java         # 入庫記録の読み書き
│   │   │   └── StockOutDao.java        # 出庫記録の読み書き・在庫数取得
│   │   ├── service/
│   │   │   ├── ServiceResult.java      # サービス処理結果クラス
│   │   │   ├── ProductService.java     # 商品マスタのビジネスロジック
│   │   │   ├── StockInService.java     # 入庫のビジネスロジック
│   │   │   ├── StockOutService.java    # 出庫のビジネスロジック（在庫チェック）
│   │   │   └── InventoryService.java   # 在庫照会のビジネスロジック
│   │   ├── handler/
│   │   │   ├── ProductHandler.java     # 商品マスタAPIハンドラ
│   │   │   ├── StockInHandler.java     # 入庫APIハンドラ
│   │   │   ├── StockOutHandler.java    # 出庫APIハンドラ
│   │   │   ├── InventoryHandler.java   # 在庫照会APIハンドラ
│   │   │   └── StaticFileHandler.java  # 静的ファイル配信ハンドラ
│   │   └── util/
│   │       ├── JsonUtil.java           # JSON生成・パース
│   │       └── ValidationUtil.java     # 入力値バリデーション
│   └── resources/
│       └── static/                     # フロントエンドファイル
│           ├── index.html
│           ├── products.html / products-new.html / products-edit.html
│           ├── stock-in.html / stock-in-new.html
│           ├── stock-out.html / stock-out-new.html
│           ├── inventory.html
│           ├── css/style.css
│           └── js/*.js
├── build.sh                            # ビルドスクリプト
└── README.md                           # このファイル
```

---

## 技術仕様

- **言語**: Java 17
- **DB**: SQLite（sqlite-jdbc 3.45.1.0）
- **HTTPサーバー**: com.sun.net.httpserver（JDK内蔵）
- **フロントエンド**: HTML / CSS / JavaScript（フレームワークなし）
- **外部ライブラリ**: sqlite-jdbc のみ（JSONパース等は手動実装）

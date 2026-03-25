package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * データベース接続を管理するクラス
 * SQLiteへの接続・初期テーブル作成・初期データ投入を担当する
 */
public class DatabaseManager {

    // SQLiteデータベースファイル名（起動ディレクトリに作成される）
    private static final String DB_URL = "jdbc:sqlite:inventory.db";

    // クラスロード時に SQLite JDBCドライバーを明示的にロードする
    // fat-jar環境ではサービスローダーが機能しない場合があるため必須
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBCドライバーが見つかりません", e);
        }
    }

    /**
     * データベース接続を取得する
     * 接続のたびに外部キー制約を有効化する
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        // SQLiteはデフォルトで外部キー制約が無効なため、接続ごとに有効化する
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /**
     * アプリ起動時に呼び出す初期化メソッド
     * テーブルが存在しない場合のみ作成し、初期データを投入する
     */
    public static void initialize() {
        System.out.println("データベースを初期化しています...");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // テーブル作成
            createTables(stmt);

            // インデックス作成
            createIndexes(stmt);

            // 初期データ投入（productsテーブルが空の場合のみ）
            insertInitialDataIfEmpty(conn, stmt);

            System.out.println("データベースの初期化が完了しました。");

        } catch (SQLException e) {
            System.err.println("データベースの初期化に失敗しました: " + e.getMessage());
            throw new RuntimeException("データベース初期化エラー", e);
        }
    }

    /**
     * テーブルを作成する（既存の場合はスキップ）
     */
    private static void createTables(Statement stmt) throws SQLException {
        // 商品マスタテーブル
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS products (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                product_code TEXT    NOT NULL UNIQUE,
                product_name TEXT    NOT NULL,
                unit         TEXT    NOT NULL,
                description  TEXT,
                created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
            )
        """);

        // 入庫テーブル
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS stock_in (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id  INTEGER NOT NULL,
                quantity    INTEGER NOT NULL CHECK (quantity >= 1),
                stock_date  TEXT    NOT NULL,
                note        TEXT,
                created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (product_id) REFERENCES products(id)
            )
        """);

        // 出庫テーブル
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS stock_out (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id  INTEGER NOT NULL,
                quantity    INTEGER NOT NULL CHECK (quantity >= 1),
                stock_date  TEXT    NOT NULL,
                note        TEXT,
                created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (product_id) REFERENCES products(id)
            )
        """);
    }

    /**
     * パフォーマンス向上のためのインデックスを作成する
     */
    private static void createIndexes(Statement stmt) throws SQLException {
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_in_product_id  ON stock_in  (product_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_in_stock_date  ON stock_in  (stock_date)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_out_product_id ON stock_out (product_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_out_stock_date ON stock_out (stock_date)");
    }

    /**
     * productsテーブルが空の場合のみ初期データを投入する
     */
    private static void insertInitialDataIfEmpty(Connection conn, Statement stmt) throws SQLException {
        // レコード件数を確認
        var rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
        int count = rs.getInt(1);
        rs.close();

        if (count > 0) {
            System.out.println("初期データは既に存在します。スキップします。");
            return;
        }

        System.out.println("初期データを投入しています...");

        // 初期商品データ
        stmt.execute("""
            INSERT INTO products (product_code, product_name, unit, description) VALUES
                ('PROD-001', 'ボールペン（黒）',  '本', '0.7mm芯、ノック式'),
                ('PROD-002', 'ボールペン（赤）',  '本', '0.7mm芯、ノック式'),
                ('PROD-003', 'ノートA4',         '冊', '30枚、5mm方眼'),
                ('PROD-004', 'コピー用紙A4',     '箱', '500枚入り'),
                ('PROD-005', 'クリアファイルA4', '枚', '透明、30穴なし')
        """);

        // 初期入庫データ
        stmt.execute("""
            INSERT INTO stock_in (product_id, quantity, stock_date, note) VALUES
                (1, 100, '2026-01-10', '初回仕入れ'),
                (2,  50, '2026-01-10', '初回仕入れ'),
                (3,  30, '2026-01-10', '初回仕入れ'),
                (4,  20, '2026-01-10', '初回仕入れ'),
                (5,  50, '2026-01-10', '初回仕入れ'),
                (1,  50, '2026-02-01', '2月補充'),
                (3,  20, '2026-02-15', '追加仕入れ')
        """);

        // 初期出庫データ
        stmt.execute("""
            INSERT INTO stock_out (product_id, quantity, stock_date, note) VALUES
                (1, 20, '2026-01-15', '営業部配布'),
                (2, 10, '2026-01-15', '営業部配布'),
                (3,  5, '2026-01-20', '総務部配布'),
                (4,  3, '2026-02-01', '印刷室補充'),
                (1, 30, '2026-02-10', '新入社員配布'),
                (5, 10, '2026-02-20', '会議室補充')
        """);

        System.out.println("初期データの投入が完了しました。");
    }
}

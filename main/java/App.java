import com.sun.net.httpserver.HttpServer;
import dao.DatabaseManager;
import handler.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * 在庫管理システムのエントリーポイント
 * HTTPサーバーを起動してルーティングを設定する
 */
public class App {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        System.out.println("===================================");
        System.out.println("  在庫管理システム 起動中...");
        System.out.println("===================================");

        // データベースの初期化（テーブル作成・初期データ投入）
        DatabaseManager.initialize();

        // HTTPサーバーを作成してポート8080でリッスンする
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // --- 静的ファイル配信ルート（HTML/CSS/JS） ---
        StaticFileHandler staticHandler = new StaticFileHandler();
        server.createContext("/",              staticHandler);
        server.createContext("/products",      staticHandler);
        server.createContext("/products/new",  staticHandler);
        server.createContext("/products/edit", staticHandler);
        server.createContext("/stock-in",      staticHandler);
        server.createContext("/stock-in/new",  staticHandler);
        server.createContext("/stock-out",     staticHandler);
        server.createContext("/stock-out/new", staticHandler);
        server.createContext("/inventory",     staticHandler);
        server.createContext("/css/",          staticHandler);
        server.createContext("/js/",           staticHandler);

        // --- API ルート ---
        server.createContext("/api/products",  new ProductHandler());
        server.createContext("/api/stock-in",  new StockInHandler());
        server.createContext("/api/stock-out", new StockOutHandler());
        server.createContext("/api/inventory", new InventoryHandler());

        // スレッドプールを使って並行リクエストを処理する
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("サーバーが起動しました。");
        System.out.println("アクセスURL: http://localhost:" + PORT);
        System.out.println("停止するには Ctrl+C を押してください。");
    }
}

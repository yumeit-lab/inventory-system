package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 静的ファイル（HTML/CSS/JS）を配信するハンドラ
 * クラスパス上の static/ ディレクトリからファイルを読み込む
 */
public class StaticFileHandler implements HttpHandler {

    // リクエストパスをHTMLファイルにマッピングする定義
    private static final Map<String, String> PATH_TO_FILE = Map.of(
        "/",                  "index.html",
        "/products",          "products.html",
        "/products/new",      "products-new.html",
        "/products/edit",     "products-edit.html",
        "/stock-in",          "stock-in.html",
        "/stock-in/new",      "stock-in-new.html",
        "/stock-out",         "stock-out.html",
        "/stock-out/new",     "stock-out-new.html",
        "/inventory",         "inventory.html"
    );

    // ファイル拡張子とContent-Typeのマッピング
    private static final Map<String, String> CONTENT_TYPES = Map.of(
        "html", "text/html; charset=UTF-8",
        "css",  "text/css; charset=UTF-8",
        "js",   "application/javascript; charset=UTF-8",
        "ico",  "image/x-icon",
        "png",  "image/png"
    );

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // クラスパスから読み込むファイルパスを決定する
        String resourcePath = resolveResourcePath(path);
        if (resourcePath == null) {
            send404(exchange);
            return;
        }

        // クラスパス上の static/ ディレクトリからファイルを読み込む
        InputStream is = getClass().getClassLoader().getResourceAsStream("static/" + resourcePath);
        if (is == null) {
            System.err.println("[StaticFileHandler] ファイルが見つかりません: static/" + resourcePath);
            send404(exchange);
            return;
        }

        try {
            byte[] content = is.readAllBytes();
            String contentType = getContentType(resourcePath);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        } finally {
            is.close();
        }
    }

    /**
     * リクエストパスからクラスパス上のリソースパスを決定する
     * HTMLページのパスはマッピング定義を使用し、
     * CSS/JSのパスはそのまま使用する
     */
    private String resolveResourcePath(String path) {
        // HTMLページのマッピングを確認
        if (PATH_TO_FILE.containsKey(path)) {
            return PATH_TO_FILE.get(path);
        }
        // /css/ または /js/ で始まるリソースファイルはパスをそのまま使用
        if (path.startsWith("/css/") || path.startsWith("/js/")) {
            return path.substring(1); // 先頭の / を除去
        }
        return null;
    }

    /**
     * ファイル名からContent-Typeを取得する
     */
    private String getContentType(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            String ext = filename.substring(dot + 1).toLowerCase();
            return CONTENT_TYPES.getOrDefault(ext, "application/octet-stream");
        }
        return "application/octet-stream";
    }

    /**
     * 404レスポンスを送信する
     */
    private void send404(HttpExchange exchange) throws IOException {
        String body = "<html><body><h1>404 Not Found</h1></body></html>";
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(404, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}

package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.InventoryItem;
import service.InventoryService;
import util.JsonUtil;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 在庫照会 APIのHTTPリクエストを処理するハンドラ
 * GET（在庫一覧取得）のみ対応
 */
public class InventoryHandler implements HttpHandler {

    private final InventoryService inventoryService = new InventoryService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        System.out.println("[InventoryHandler] " + method + " " + exchange.getRequestURI().getPath());

        try {
            if ("GET".equals(method)) {
                List<InventoryItem> items = inventoryService.findAll();
                sendResponse(exchange, 200, JsonUtil.toJson(items));
            } else {
                sendResponse(exchange, 405, JsonUtil.errorJson("許可されていないメソッドです"));
            }
        } catch (Exception e) {
            System.err.println("[InventoryHandler] 予期しないエラー: " + e.getMessage());
            e.printStackTrace(System.err);
            sendResponse(exchange, 500, JsonUtil.errorJson("サーバー内部エラーが発生しました"));
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String responseBody) throws IOException {
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}

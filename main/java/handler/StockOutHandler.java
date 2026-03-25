package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.StockOut;
import service.ServiceResult;
import service.StockOutService;
import util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 出庫管理 APIのHTTPリクエストを処理するハンドラ
 * GET（一覧取得）と POST（出庫登録）のみ対応
 */
public class StockOutHandler implements HttpHandler {

    private final StockOutService stockOutService = new StockOutService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        System.out.println("[StockOutHandler] " + method + " " + exchange.getRequestURI().getPath());

        try {
            switch (method) {
                case "GET"  -> handleGet(exchange);
                case "POST" -> handlePost(exchange);
                default     -> sendResponse(exchange, 405, JsonUtil.errorJson("許可されていないメソッドです"));
            }
        } catch (Exception e) {
            System.err.println("[StockOutHandler] 予期しないエラー: " + e.getMessage());
            e.printStackTrace(System.err);
            sendResponse(exchange, 500, JsonUtil.errorJson("サーバー内部エラーが発生しました"));
        }
    }

    /**
     * GET: 出庫一覧取得
     */
    private void handleGet(HttpExchange exchange) throws IOException {
        List<StockOut> list = stockOutService.findAll();
        sendResponse(exchange, 200, JsonUtil.toJson(list));
    }

    /**
     * POST: 出庫登録（在庫不足チェックあり）
     */
    private void handlePost(HttpExchange exchange) throws IOException {
        Map<String, String> body = readRequestBody(exchange);

        Integer productId = parseIntOrNull(body.get("productId"));
        Integer quantity  = parseIntOrNull(body.get("quantity"));
        String stockDate  = body.get("stockDate");
        String note       = body.get("note");

        ServiceResult result = stockOutService.create(productId, quantity, stockDate, note);

        if (result.isSuccess()) {
            sendResponse(exchange, 201, JsonUtil.successJson(result.getMessage(), result.getGeneratedId()));
        } else {
            sendResponse(exchange, 400, JsonUtil.errorJson(result.getMessage()));
        }
    }

    private Integer parseIntOrNull(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private Map<String, String> readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtil.parseObject(body);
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

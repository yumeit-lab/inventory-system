package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.StockIn;
import service.ServiceResult;
import service.StockInService;
import util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 入庫管理 APIのHTTPリクエストを処理するハンドラ
 * GET（一覧取得）と POST（入庫登録）のみ対応
 */
public class StockInHandler implements HttpHandler {

    private final StockInService stockInService = new StockInService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        System.out.println("[StockInHandler] " + method + " " + exchange.getRequestURI().getPath());

        try {
            switch (method) {
                case "GET"  -> handleGet(exchange);
                case "POST" -> handlePost(exchange);
                default     -> sendResponse(exchange, 405, JsonUtil.errorJson("許可されていないメソッドです"));
            }
        } catch (Exception e) {
            System.err.println("[StockInHandler] 予期しないエラー: " + e.getMessage());
            e.printStackTrace(System.err);
            sendResponse(exchange, 500, JsonUtil.errorJson("サーバー内部エラーが発生しました"));
        }
    }

    /**
     * GET: 入庫一覧取得
     */
    private void handleGet(HttpExchange exchange) throws IOException {
        List<StockIn> list = stockInService.findAll();
        sendResponse(exchange, 200, JsonUtil.toJson(list));
    }

    /**
     * POST: 入庫登録
     */
    private void handlePost(HttpExchange exchange) throws IOException {
        Map<String, String> body = readRequestBody(exchange);

        // productIdとquantityは数値として取得する
        Integer productId = parseIntOrNull(body.get("productId"));
        Integer quantity  = parseIntOrNull(body.get("quantity"));
        String stockDate  = body.get("stockDate");
        String note       = body.get("note");

        ServiceResult result = stockInService.create(productId, quantity, stockDate, note);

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

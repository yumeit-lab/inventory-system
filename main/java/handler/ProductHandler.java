package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.Product;
import service.ProductService;
import service.ServiceResult;
import util.JsonUtil;
import util.ValidationUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 商品マスタ APIのHTTPリクエストを処理するハンドラ
 * GET/POST/PUT/DELETEを振り分けて対応するサービスを呼び出す
 */
public class ProductHandler implements HttpHandler {

    private final ProductService productService = new ProductService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();  // 例: /api/products/1

        System.out.println("[ProductHandler] " + method + " " + path);

        try {
            // パスから商品IDを抽出する（/api/products/{id} の形式）
            Integer id = extractId(path);

            switch (method) {
                case "GET"    -> handleGet(exchange, id);
                case "POST"   -> handlePost(exchange);
                case "PUT"    -> handlePut(exchange, id);
                case "DELETE" -> handleDelete(exchange, id);
                default       -> sendResponse(exchange, 405, JsonUtil.errorJson("許可されていないメソッドです"));
            }
        } catch (Exception e) {
            System.err.println("[ProductHandler] 予期しないエラー: " + e.getMessage());
            e.printStackTrace(System.err);
            sendResponse(exchange, 500, JsonUtil.errorJson("サーバー内部エラーが発生しました"));
        }
    }

    /**
     * GET: 商品一覧 or 商品1件取得
     */
    private void handleGet(HttpExchange exchange, Integer id) throws IOException {
        if (id == null) {
            // /api/products → 一覧取得
            List<Product> products = productService.findAll();
            sendResponse(exchange, 200, JsonUtil.toJson(products));
        } else {
            // /api/products/{id} → 1件取得
            Optional<Product> product = productService.findById(id);
            if (product.isPresent()) {
                sendResponse(exchange, 200, JsonUtil.toJson(product.get()));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorJson("指定された商品が見つかりません"));
            }
        }
    }

    /**
     * POST: 商品登録
     */
    private void handlePost(HttpExchange exchange) throws IOException {
        Map<String, String> body = readRequestBody(exchange);
        String productCode = body.get("productCode");
        String productName = body.get("productName");
        String unit = body.get("unit");
        String description = body.get("description");

        ServiceResult result = productService.create(productCode, productName, unit, description);

        if (result.isSuccess()) {
            sendResponse(exchange, 201, JsonUtil.successJson(result.getMessage(), result.getGeneratedId()));
        } else {
            // 重複エラーは409、その他のバリデーションエラーは400
            int status = result.getMessage().contains("既に登録されています") ? 409 : 400;
            sendResponse(exchange, status, JsonUtil.errorJson(result.getMessage()));
        }
    }

    /**
     * PUT: 商品更新
     */
    private void handlePut(HttpExchange exchange, Integer id) throws IOException {
        if (id == null) {
            sendResponse(exchange, 400, JsonUtil.errorJson("商品IDが指定されていません"));
            return;
        }
        Map<String, String> body = readRequestBody(exchange);
        String productName = body.get("productName");
        String unit = body.get("unit");
        String description = body.get("description");

        ServiceResult result = productService.update(id, productName, unit, description);

        if (result.isSuccess()) {
            sendResponse(exchange, 200, JsonUtil.successJson(result.getMessage()));
        } else {
            int status = result.getMessage().contains("見つかりません") ? 404 : 400;
            sendResponse(exchange, status, JsonUtil.errorJson(result.getMessage()));
        }
    }

    /**
     * DELETE: 商品削除
     */
    private void handleDelete(HttpExchange exchange, Integer id) throws IOException {
        if (id == null) {
            sendResponse(exchange, 400, JsonUtil.errorJson("商品IDが指定されていません"));
            return;
        }
        ServiceResult result = productService.delete(id);

        if (result.isSuccess()) {
            sendResponse(exchange, 200, JsonUtil.successJson(result.getMessage()));
        } else if (result.getMessage().contains("見つかりません")) {
            sendResponse(exchange, 404, JsonUtil.errorJson(result.getMessage()));
        } else {
            // 履歴あり削除不可の場合は409
            sendResponse(exchange, 409, JsonUtil.errorJson(result.getMessage()));
        }
    }

    /**
     * URLパスからIDを抽出する
     * /api/products/1 → 1
     * /api/products → null
     */
    private Integer extractId(String path) {
        // パスを "/" で分割してIDを取り出す
        String[] parts = path.split("/");
        // /api/products/1 → ["", "api", "products", "1"]
        if (parts.length >= 4 && !ValidationUtil.isBlank(parts[3])) {
            try {
                return Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * リクエストボディを読み取り、JSONとしてパースしてMapで返す
     */
    private Map<String, String> readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtil.parseObject(body);
        }
    }

    /**
     * HTTPレスポンスを送信する
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String responseBody) throws IOException {
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}

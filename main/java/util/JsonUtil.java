package util;

import model.InventoryItem;
import model.Product;
import model.StockIn;
import model.StockOut;

import java.util.List;
import java.util.Map;

/**
 * JSONのシリアライズ・デシリアライズを行うユーティリティクラス
 * 外部ライブラリを使わず、手動でJSON文字列を生成・パースする
 */
public class JsonUtil {

    // ===== シリアライズ（オブジェクト → JSON文字列）=====

    /**
     * Productオブジェクトを JSON文字列に変換する
     */
    public static String toJson(Product p) {
        return "{" +
            "\"id\":" + p.getId() + "," +
            "\"productCode\":" + escapeString(p.getProductCode()) + "," +
            "\"productName\":" + escapeString(p.getProductName()) + "," +
            "\"unit\":" + escapeString(p.getUnit()) + "," +
            "\"description\":" + escapeStringOrNull(p.getDescription()) + "," +
            "\"createdAt\":" + escapeString(p.getCreatedAt()) +
            "}";
    }

    /**
     * Product一覧を JSON配列文字列に変換する
     */
    public static String toJson(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            Object item = list.get(i);
            if (item instanceof Product p) {
                sb.append(toJson(p));
            } else if (item instanceof StockIn si) {
                sb.append(toJson(si));
            } else if (item instanceof StockOut so) {
                sb.append(toJson(so));
            } else if (item instanceof InventoryItem inv) {
                sb.append(toJson(inv));
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * StockInオブジェクトを JSON文字列に変換する
     */
    public static String toJson(StockIn si) {
        return "{" +
            "\"id\":" + si.getId() + "," +
            "\"productId\":" + si.getProductId() + "," +
            "\"productName\":" + escapeString(si.getProductName()) + "," +
            "\"unit\":" + escapeString(si.getUnit()) + "," +
            "\"quantity\":" + si.getQuantity() + "," +
            "\"stockDate\":" + escapeString(si.getStockDate()) + "," +
            "\"note\":" + escapeStringOrNull(si.getNote()) + "," +
            "\"createdAt\":" + escapeString(si.getCreatedAt()) +
            "}";
    }

    /**
     * StockOutオブジェクトを JSON文字列に変換する
     */
    public static String toJson(StockOut so) {
        return "{" +
            "\"id\":" + so.getId() + "," +
            "\"productId\":" + so.getProductId() + "," +
            "\"productName\":" + escapeString(so.getProductName()) + "," +
            "\"unit\":" + escapeString(so.getUnit()) + "," +
            "\"quantity\":" + so.getQuantity() + "," +
            "\"stockDate\":" + escapeString(so.getStockDate()) + "," +
            "\"note\":" + escapeStringOrNull(so.getNote()) + "," +
            "\"createdAt\":" + escapeString(so.getCreatedAt()) +
            "}";
    }

    /**
     * InventoryItemオブジェクトを JSON文字列に変換する
     */
    public static String toJson(InventoryItem inv) {
        return "{" +
            "\"productId\":" + inv.getProductId() + "," +
            "\"productCode\":" + escapeString(inv.getProductCode()) + "," +
            "\"productName\":" + escapeString(inv.getProductName()) + "," +
            "\"unit\":" + escapeString(inv.getUnit()) + "," +
            "\"totalStockIn\":" + inv.getTotalStockIn() + "," +
            "\"totalStockOut\":" + inv.getTotalStockOut() + "," +
            "\"currentStock\":" + inv.getCurrentStock() +
            "}";
    }

    /**
     * 成功レスポンスのJSON文字列を生成する（登録時、IDあり）
     */
    public static String successJson(String message, int id) {
        return "{\"success\":true,\"id\":" + id + ",\"message\":" + escapeString(message) + "}";
    }

    /**
     * 成功レスポンスのJSON文字列を生成する（更新・削除時）
     */
    public static String successJson(String message) {
        return "{\"success\":true,\"message\":" + escapeString(message) + "}";
    }

    /**
     * エラーレスポンスのJSON文字列を生成する
     */
    public static String errorJson(String message) {
        return "{\"success\":false,\"message\":" + escapeString(message) + "}";
    }

    // ===== デシリアライズ（JSON文字列 → Map）=====

    /**
     * シンプルなJSONオブジェクトをMapに変換する
     * 入れ子構造・配列には対応していない（本システムのリクエストはシンプルなため）
     */
    public static Map<String, String> parseObject(String json) {
        Map<String, String> map = new java.util.LinkedHashMap<>();
        if (json == null || json.isBlank()) return map;

        // 先頭・末尾の { } を除去
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        // "key": value または "key": "value" の形式をパースする
        // シンプルな正規表現ベースのパースを行う
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|(-?\\d+(?:\\.\\d+)?)|null|(true|false))"
        );
        java.util.regex.Matcher matcher = pattern.matcher(trimmed);

        while (matcher.find()) {
            String key = matcher.group(1);
            if (matcher.group(2) != null) {
                // 文字列値（エスケープ解除）
                map.put(key, unescapeString(matcher.group(2)));
            } else if (matcher.group(3) != null) {
                // 数値
                map.put(key, matcher.group(3));
            } else if (matcher.group(4) != null) {
                // boolean
                map.put(key, matcher.group(4));
            } else {
                // null
                map.put(key, null);
            }
        }
        return map;
    }

    // ===== プライベートヘルパーメソッド =====

    /**
     * 文字列をJSON用にエスケープしてダブルクォートで囲む
     */
    private static String escapeString(String s) {
        if (s == null) return "null";
        return "\"" + s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
            + "\"";
    }

    /**
     * nullの場合は "null"、それ以外はエスケープして返す
     */
    private static String escapeStringOrNull(String s) {
        if (s == null) return "null";
        return escapeString(s);
    }

    /**
     * JSONエスケープされた文字列を元に戻す
     */
    private static String unescapeString(String s) {
        if (s == null) return null;
        return s
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t");
    }
}

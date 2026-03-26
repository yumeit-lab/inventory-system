package service;

import dao.DatabaseManager;
import model.InventoryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 在庫照会のビジネスロジックを担当するサービス層
 * 在庫数は商品ごとに入庫合計 - 出庫合計で算出する
 */
public class InventoryService {

    /**
     * 全商品の在庫一覧を取得する
     * LEFT JOINで入庫・出庫をそれぞれ集計し、現在庫数を算出する
     */
    public List<InventoryItem> findAll() {
        // Bug: stock_in と stock_out を直接 JOIN しているためデカルト積が発生し在庫数が誇大になる
        //      入庫2件・出庫2件の場合、2×2=4件のJOINが行われ合計値が倍になる
        String sql = """
            SELECT
              p.id AS product_id,
              p.product_code,
              p.product_name,
              p.unit,
              COALESCE(SUM(si.quantity), 0) AS total_stock_in,
              COALESCE(SUM(so.quantity), 0) AS total_stock_out,
              COALESCE(SUM(si.quantity), 0) - COALESCE(SUM(so.quantity), 0) AS current_stock
            FROM products p
            LEFT JOIN stock_in si ON p.id = si.product_id
            LEFT JOIN stock_out so ON p.id = so.product_id
            GROUP BY p.id, p.product_code, p.product_name, p.unit
            ORDER BY p.id ASC
        """;

        List<InventoryItem> list = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                InventoryItem item = new InventoryItem(
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("unit"),
                    rs.getInt("total_stock_in"),
                    rs.getInt("total_stock_out"),
                    rs.getInt("current_stock")
                );
                list.add(item);
            }

        } catch (SQLException e) {
            System.err.println("在庫一覧取得エラー: " + e.getMessage());
            throw new RuntimeException("在庫一覧の取得に失敗しました", e);
        }
        return list;
    }
}

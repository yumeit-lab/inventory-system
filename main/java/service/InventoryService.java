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
        // サブクエリで入庫・出庫をそれぞれ独立に集計する
        // 注意: 入庫と出庫を直接JOINするとデカルト積になり数値が狂うため、
        //       サブクエリで各合計を求めてから結合する方式を採用する
        String sql = """
            SELECT
              p.id AS product_id,
              p.product_code,
              p.product_name,
              p.unit,
              COALESCE(si_sum.total_in,  0) AS total_stock_in,
              COALESCE(so_sum.total_out, 0) AS total_stock_out,
              COALESCE(si_sum.total_in,  0) - COALESCE(so_sum.total_out, 0) AS current_stock
            FROM products p
            LEFT JOIN (
                SELECT product_id, SUM(quantity) AS total_in
                FROM stock_in
                GROUP BY product_id
            ) si_sum ON p.id = si_sum.product_id
            LEFT JOIN (
                SELECT product_id, SUM(quantity) AS total_out
                FROM stock_out
                GROUP BY product_id
            ) so_sum ON p.id = so_sum.product_id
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

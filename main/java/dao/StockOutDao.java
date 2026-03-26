package dao;

import model.StockOut;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 出庫記録のデータアクセスオブジェクト
 * stock_outテーブルへの操作を担当する
 */
public class StockOutDao {

    /**
     * 全出庫記録を取得する（商品名付き、新しい順）
     */
    public List<StockOut> findAll() {
        // products テーブルとJOINして商品名・単位を取得する
        String sql = """
            SELECT so.id, so.product_id, p.product_name, p.unit,
                   so.quantity, so.stock_date, so.note, so.created_at
            FROM stock_out so
            JOIN products p ON so.product_id = p.id
            ORDER BY so.stock_date DESC, so.id DESC
        """;
        List<StockOut> list = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("出庫一覧取得エラー: " + e.getMessage());
            throw new RuntimeException("出庫一覧の取得に失敗しました", e);
        }
        return list;
    }

    /**
     * 出庫記録を新規登録する
     * @return 生成されたID
     */
    public int insert(StockOut stockOut) {
        String sql = "INSERT INTO stock_out (product_id, quantity, stock_date, note) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, stockOut.getProductId());
            ps.setInt(2, stockOut.getQuantity());
            ps.setString(3, stockOut.getStockDate());
            ps.setString(4, stockOut.getNote());
            ps.executeUpdate();

            // 生成されたIDを取得
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new RuntimeException("IDの取得に失敗しました");

        } catch (SQLException e) {
            System.err.println("出庫登録エラー: " + e.getMessage());
            throw new RuntimeException("出庫の登録に失敗しました", e);
        }
    }

    /**
     * 指定商品の現在在庫数を取得する（入庫合計 - 出庫合計）
     * 出庫登録前の在庫チェックに使用する
     */
    public int getCurrentStock(int productId) {
        // Bug: stock_in と stock_out を直接 JOIN しているためデカルト積が発生する
        //      複数の入庫・出庫がある場合、在庫チェックの基準値が誇大になる
        String sql = """
            SELECT
              COALESCE(SUM(si.quantity), 0) - COALESCE(SUM(so.quantity), 0) AS current_stock
            FROM stock_in si
            LEFT JOIN stock_out so ON so.product_id = si.product_id
            WHERE si.product_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("current_stock");
                }
            }

        } catch (SQLException e) {
            System.err.println("在庫数取得エラー (productId=" + productId + "): " + e.getMessage());
            throw new RuntimeException("在庫数の取得に失敗しました", e);
        }
        return 0;
    }

    /**
     * ResultSetから StockOutオブジェクトへマッピング
     */
    private StockOut mapRow(ResultSet rs) throws SQLException {
        return new StockOut(
            rs.getInt("id"),
            rs.getInt("product_id"),
            rs.getString("product_name"),
            rs.getString("unit"),
            rs.getInt("quantity"),
            rs.getString("stock_date"),
            rs.getString("note"),
            rs.getString("created_at")
        );
    }
}

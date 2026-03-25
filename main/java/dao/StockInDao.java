package dao;

import model.StockIn;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 入庫記録のデータアクセスオブジェクト
 * stock_inテーブルへの操作を担当する
 */
public class StockInDao {

    /**
     * 全入庫記録を取得する（商品名付き、新しい順）
     */
    public List<StockIn> findAll() {
        // products テーブルとJOINして商品名・単位を取得する
        String sql = """
            SELECT si.id, si.product_id, p.product_name, p.unit,
                   si.quantity, si.stock_date, si.note, si.created_at
            FROM stock_in si
            JOIN products p ON si.product_id = p.id
            ORDER BY si.stock_date DESC, si.id DESC
        """;
        List<StockIn> list = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("入庫一覧取得エラー: " + e.getMessage());
            throw new RuntimeException("入庫一覧の取得に失敗しました", e);
        }
        return list;
    }

    /**
     * 入庫記録を新規登録する
     * @return 生成されたID
     */
    public int insert(StockIn stockIn) {
        String sql = "INSERT INTO stock_in (product_id, quantity, stock_date, note) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, stockIn.getProductId());
            ps.setInt(2, stockIn.getQuantity());
            ps.setString(3, stockIn.getStockDate());
            ps.setString(4, stockIn.getNote());
            ps.executeUpdate();

            // 生成されたIDを取得
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new RuntimeException("IDの取得に失敗しました");

        } catch (SQLException e) {
            System.err.println("入庫登録エラー: " + e.getMessage());
            throw new RuntimeException("入庫の登録に失敗しました", e);
        }
    }

    /**
     * ResultSetから StockInオブジェクトへマッピング
     */
    private StockIn mapRow(ResultSet rs) throws SQLException {
        return new StockIn(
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

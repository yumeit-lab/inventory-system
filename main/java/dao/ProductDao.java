package dao;

import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 商品マスタのデータアクセスオブジェクト
 * productsテーブルへのCRUD操作を担当する
 */
public class ProductDao {

    /**
     * 全商品を取得する（ID順）
     */
    public List<Product> findAll() {
        String sql = "SELECT id, product_code, product_name, unit, description, created_at FROM products ORDER BY id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("商品一覧取得エラー: " + e.getMessage());
            throw new RuntimeException("商品一覧の取得に失敗しました", e);
        }
        return products;
    }

    /**
     * IDで商品を1件取得する
     */
    public Optional<Product> findById(int id) {
        String sql = "SELECT id, product_code, product_name, unit, description, created_at FROM products WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("商品取得エラー (id=" + id + "): " + e.getMessage());
            throw new RuntimeException("商品の取得に失敗しました", e);
        }
        return Optional.empty();
    }

    /**
     * 商品コードで商品を検索する（重複チェックに使用）
     */
    public Optional<Product> findByProductCode(String productCode) {
        String sql = "SELECT id, product_code, product_name, unit, description, created_at FROM products WHERE product_code = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, productCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("商品コード検索エラー: " + e.getMessage());
            throw new RuntimeException("商品コードの検索に失敗しました", e);
        }
        return Optional.empty();
    }

    /**
     * 商品を新規登録する
     * @return 生成されたID
     */
    public int insert(Product product) {
        String sql = "INSERT INTO products (product_code, product_name, unit, description) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getProductCode());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getUnit());
            ps.setString(4, product.getDescription());
            ps.executeUpdate();

            // 生成されたIDを取得
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new RuntimeException("IDの取得に失敗しました");

        } catch (SQLException e) {
            System.err.println("商品登録エラー: " + e.getMessage());
            throw new RuntimeException("商品の登録に失敗しました", e);
        }
    }

    /**
     * 商品情報を更新する（商品コードは変更不可）
     * @return 更新された行数
     */
    public int update(Product product) {
        String sql = "UPDATE products SET product_name = ?, unit = ?, description = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setString(2, product.getUnit());
            ps.setString(3, product.getDescription());
            ps.setInt(4, product.getId());
            return ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("商品更新エラー (id=" + product.getId() + "): " + e.getMessage());
            throw new RuntimeException("商品の更新に失敗しました", e);
        }
    }

    /**
     * 商品を削除する
     * @return 削除された行数
     */
    public int delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("商品削除エラー (id=" + id + "): " + e.getMessage());
            throw new RuntimeException("商品の削除に失敗しました", e);
        }
    }

    /**
     * 指定商品に入出庫履歴が存在するか確認する（削除可否チェック）
     */
    public boolean hasStockHistory(int productId) {
        String sql = """
            SELECT (
                SELECT COUNT(*) FROM stock_in  WHERE product_id = ?
            ) + (
                SELECT COUNT(*) FROM stock_out WHERE product_id = ?
            ) AS total
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("履歴確認エラー (productId=" + productId + "): " + e.getMessage());
            throw new RuntimeException("履歴の確認に失敗しました", e);
        }
        return false;
    }

    /**
     * ResultSetから Productオブジェクトへマッピングするヘルパーメソッド
     */
    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
            rs.getInt("id"),
            rs.getString("product_code"),
            rs.getString("product_name"),
            rs.getString("unit"),
            rs.getString("description"),
            rs.getString("created_at")
        );
    }
}

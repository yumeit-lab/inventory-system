package model;

/**
 * 商品マスタのデータモデル
 * productsテーブルの1レコードに対応する
 */
public class Product {
    private int id;
    private String productCode;  // 商品コード（ユニーク）
    private String productName;  // 商品名
    private String unit;         // 単位（例: 本、冊、箱）
    private String description;  // 説明（任意）
    private String createdAt;    // 登録日時

    // デフォルトコンストラクタ
    public Product() {}

    // 全フィールドを指定するコンストラクタ
    public Product(int id, String productCode, String productName,
                   String unit, String description, String createdAt) {
        this.id = id;
        this.productCode = productCode;
        this.productName = productName;
        this.unit = unit;
        this.description = description;
        this.createdAt = createdAt;
    }

    // --- Getters ---
    public int getId() { return id; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getUnit() { return unit; }
    public String getDescription() { return description; }
    public String getCreatedAt() { return createdAt; }

    // --- Setters ---
    public void setId(int id) { this.id = id; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", productCode='" + productCode + "', productName='" + productName + "'}";
    }
}

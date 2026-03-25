package model;

/**
 * 入庫記録のデータモデル
 * stock_inテーブルの1レコードに対応する
 */
public class StockIn {
    private int id;
    private int productId;      // 商品ID（外部キー）
    private String productName; // 商品名（JOINで取得、DBには持たない）
    private String unit;        // 単位（JOINで取得）
    private int quantity;       // 入庫数量（1以上）
    private String stockDate;   // 入庫日（YYYY-MM-DD）
    private String note;        // 備考（任意）
    private String createdAt;   // 登録日時

    // デフォルトコンストラクタ
    public StockIn() {}

    // 全フィールドを指定するコンストラクタ
    public StockIn(int id, int productId, String productName, String unit,
                   int quantity, String stockDate, String note, String createdAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.unit = unit;
        this.quantity = quantity;
        this.stockDate = stockDate;
        this.note = note;
        this.createdAt = createdAt;
    }

    // --- Getters ---
    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getUnit() { return unit; }
    public int getQuantity() { return quantity; }
    public String getStockDate() { return stockDate; }
    public String getNote() { return note; }
    public String getCreatedAt() { return createdAt; }

    // --- Setters ---
    public void setId(int id) { this.id = id; }
    public void setProductId(int productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setStockDate(String stockDate) { this.stockDate = stockDate; }
    public void setNote(String note) { this.note = note; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

package model;

/**
 * 在庫照会のデータモデル
 * 商品ごとの現在庫数を表す（DBのビューに相当するが、SQLで都度計算する）
 */
public class InventoryItem {
    private int productId;       // 商品ID
    private String productCode;  // 商品コード
    private String productName;  // 商品名
    private String unit;         // 単位
    private int totalStockIn;    // 累計入庫数
    private int totalStockOut;   // 累計出庫数
    private int currentStock;    // 現在庫数（入庫合計 - 出庫合計）

    // デフォルトコンストラクタ
    public InventoryItem() {}

    // 全フィールドを指定するコンストラクタ
    public InventoryItem(int productId, String productCode, String productName,
                         String unit, int totalStockIn, int totalStockOut, int currentStock) {
        this.productId = productId;
        this.productCode = productCode;
        this.productName = productName;
        this.unit = unit;
        this.totalStockIn = totalStockIn;
        this.totalStockOut = totalStockOut;
        this.currentStock = currentStock;
    }

    // --- Getters ---
    public int getProductId() { return productId; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getUnit() { return unit; }
    public int getTotalStockIn() { return totalStockIn; }
    public int getTotalStockOut() { return totalStockOut; }
    public int getCurrentStock() { return currentStock; }

    // --- Setters ---
    public void setProductId(int productId) { this.productId = productId; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setTotalStockIn(int totalStockIn) { this.totalStockIn = totalStockIn; }
    public void setTotalStockOut(int totalStockOut) { this.totalStockOut = totalStockOut; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
}

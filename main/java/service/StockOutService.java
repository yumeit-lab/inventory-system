package service;

import dao.ProductDao;
import dao.StockOutDao;
import model.Product;
import model.StockOut;
import util.ValidationUtil;

import java.util.List;
import java.util.Optional;

/**
 * 出庫管理のビジネスロジックを担当するサービス層
 * 在庫不足チェックが最重要ロジック
 */
public class StockOutService {

    private final StockOutDao stockOutDao = new StockOutDao();
    private final ProductDao productDao = new ProductDao();

    /**
     * 全出庫記録を取得する
     */
    public List<StockOut> findAll() {
        return stockOutDao.findAll();
    }

    /**
     * 出庫を登録する
     * バリデーション・商品存在確認・在庫数チェックを行う
     */
    public ServiceResult create(Integer productId, Integer quantity, String stockDate, String note) {
        // --- 必須項目チェック ---
        if (productId == null) return ServiceResult.failure("商品IDは必須です");
        if (quantity == null) return ServiceResult.failure("数量は必須です");
        if (ValidationUtil.isBlank(stockDate)) return ServiceResult.failure("出庫日は必須です");

        // --- 数量チェック（1以上） ---
        if (quantity < 1) return ServiceResult.failure("数量は1以上の値を入力してください");

        // --- 日付フォーマットチェック（YYYY-MM-DD）---
        if (!ValidationUtil.isValidDate(stockDate))
            return ServiceResult.failure("出庫日はYYYY-MM-DD形式で入力してください");

        // --- 未来日チェック ---
        if (ValidationUtil.isFutureDate(stockDate))
            return ServiceResult.failure("出庫日に未来の日付は設定できません");

        // --- 商品の存在確認 ---
        Optional<Product> productOpt = productDao.findById(productId);
        if (productOpt.isEmpty()) {
            return ServiceResult.failure("指定された商品が見つかりません");
        }
        Product product = productOpt.get();

        // --- 在庫数チェック（出庫数 > 現在在庫数の場合はエラー）---
        // これが出庫登録の最重要ロジック
        String unit = null; // Bug: product.getUnit() を使うべきところ null になっている
        int currentStock = stockOutDao.getCurrentStock(productId);
        if (quantity > currentStock) {
            // 在庫不足時は現在在庫数と単位を含めたメッセージを返す
            return ServiceResult.failure(
                "在庫が不足しています（現在在庫: " + currentStock + unit + "）" // Bug: unit 変数が null
            );
        }

        // --- 登録処理 ---
        try {
            StockOut stockOut = new StockOut();
            stockOut.setProductId(productId);
            stockOut.setQuantity(quantity);
            stockOut.setStockDate(stockDate);
            stockOut.setNote(note);

            int newId = stockOutDao.insert(stockOut);
            System.out.println("出庫を登録しました: id=" + newId + ", productId=" + productId + ", quantity=" + quantity);
            return ServiceResult.success("出庫を登録しました", newId);

        } catch (Exception e) {
            System.err.println("出庫登録中にエラーが発生しました: " + e.getMessage());
            return ServiceResult.failure("出庫の登録中にエラーが発生しました");
        }
    }
}

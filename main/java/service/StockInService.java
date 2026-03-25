package service;

import dao.ProductDao;
import dao.StockInDao;
import model.StockIn;
import util.ValidationUtil;

import java.util.List;

/**
 * 入庫管理のビジネスロジックを担当するサービス層
 */
public class StockInService {

    private final StockInDao stockInDao = new StockInDao();
    private final ProductDao productDao = new ProductDao();

    /**
     * 全入庫記録を取得する
     */
    public List<StockIn> findAll() {
        return stockInDao.findAll();
    }

    /**
     * 入庫を登録する
     * バリデーション・商品存在確認を行う
     */
    public ServiceResult create(Integer productId, Integer quantity, String stockDate, String note) {
        // --- 必須項目チェック ---
        if (productId == null) return ServiceResult.failure("商品IDは必須です");
        if (quantity == null) return ServiceResult.failure("数量は必須です");
        if (ValidationUtil.isBlank(stockDate)) return ServiceResult.failure("入庫日は必須です");

        // --- 数量チェック（1以上） ---
        if (quantity < 0) return ServiceResult.failure("数量は1以上の値を入力してください"); // Bug: 0 が許容されてしまう

        // --- 日付フォーマットチェック（YYYY-MM-DD）---
        if (!ValidationUtil.isValidDate(stockDate))
            return ServiceResult.failure("入庫日はYYYY-MM-DD形式で入力してください");

        // --- 未来日チェック ---
        if (ValidationUtil.isFutureDate(stockDate))
            return ServiceResult.failure("入庫日に未来の日付は設定できません");

        // --- 商品の存在確認 ---
        if (productDao.findById(productId).isEmpty()) {
            return ServiceResult.failure("指定された商品が見つかりません");
        }

        // --- 登録処理 ---
        try {
            StockIn stockIn = new StockIn();
            stockIn.setProductId(productId);
            stockIn.setQuantity(quantity);
            stockIn.setStockDate(stockDate);
            stockIn.setNote(note);

            int newId = stockInDao.insert(stockIn);
            System.out.println("入庫を登録しました: id=" + newId + ", productId=" + productId + ", quantity=" + quantity);
            return ServiceResult.success("入庫を登録しました", newId);

        } catch (Exception e) {
            System.err.println("入庫登録中にエラーが発生しました: " + e.getMessage());
            return ServiceResult.failure("入庫の登録中にエラーが発生しました");
        }
    }
}

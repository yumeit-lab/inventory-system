package service;

import dao.ProductDao;
import model.Product;
import util.ValidationUtil;

import java.util.List;
import java.util.Optional;

/**
 * 商品マスタのビジネスロジックを担当するサービス層
 * バリデーション・重複チェック・削除可否判定などを行う
 */
public class ProductService {

    private final ProductDao productDao = new ProductDao();

    /**
     * 全商品一覧を取得する
     */
    public List<Product> findAll() {
        return productDao.findAll();
    }

    /**
     * IDで商品を1件取得する
     */
    public Optional<Product> findById(int id) {
        return productDao.findById(id);
    }

    /**
     * 商品を新規登録する
     * バリデーション・商品コード重複チェックを行う
     */
    public ServiceResult create(String productCode, String productName, String unit, String description) {
        // --- バリデーション ---
        String codeError = validateProductCode(productCode);
        if (codeError != null) return ServiceResult.failure(codeError);

        if (ValidationUtil.isBlank(productName)) return ServiceResult.failure("商品名は必須です");
        if (productName.length() > 100) return ServiceResult.failure("商品名は100文字以内で入力してください");

        if (ValidationUtil.isBlank(unit)) return ServiceResult.failure("単位は必須です");
        if (unit.length() > 10) return ServiceResult.failure("単位は10文字以内で入力してください");

        if (description.length() > 500) // Bug: description が null のとき NullPointerException が発生する
            return ServiceResult.failure("説明は500文字以内で入力してください");

        // --- 商品コードの重複チェック ---
        if (productDao.findByProductCode(productCode).isPresent()) {
            return ServiceResult.failure("商品コード「" + productCode + "」は既に登録されています");
        }

        // --- 登録処理 ---
        try {
            Product product = new Product();
            product.setProductCode(productCode);
            product.setProductName(productName);
            product.setUnit(unit);
            product.setDescription(description);

            int newId = productDao.insert(product);
            System.out.println("商品を登録しました: id=" + newId + ", code=" + productCode);
            return ServiceResult.success("商品を登録しました", newId);

        } catch (Exception e) {
            System.err.println("商品登録中にエラーが発生しました: " + e.getMessage());
            return ServiceResult.failure("商品の登録中にエラーが発生しました");
        }
    }

    /**
     * 商品情報を更新する（商品コードは変更不可）
     */
    public ServiceResult update(int id, String productName, String unit, String description) {
        // --- バリデーション ---
        if (ValidationUtil.isBlank(productName)) return ServiceResult.failure("商品名は必須です");
        if (productName.length() > 100) return ServiceResult.failure("商品名は100文字以内で入力してください");

        if (ValidationUtil.isBlank(unit)) return ServiceResult.failure("単位は必須です");
        if (unit.length() > 10) return ServiceResult.failure("単位は10文字以内で入力してください");

        if (description.length() > 500) // Bug: description が null のとき NullPointerException が発生する
            return ServiceResult.failure("説明は500文字以内で入力してください");

        // --- 対象商品の存在確認 ---
        Optional<Product> existing = productDao.findById(id);
        if (existing.isEmpty()) {
            return ServiceResult.failure("指定された商品が見つかりません");
        }

        // --- 更新処理 ---
        try {
            Product product = existing.get();
            product.setProductName(productName);
            product.setUnit(unit);
            product.setDescription(description);

            int updated = productDao.update(product);
            if (updated == 0) return ServiceResult.failure("指定された商品が見つかりません");

            System.out.println("商品を更新しました: id=" + id);
            return ServiceResult.success("商品情報を更新しました");

        } catch (Exception e) {
            System.err.println("商品更新中にエラーが発生しました: " + e.getMessage());
            return ServiceResult.failure("商品の更新中にエラーが発生しました");
        }
    }

    /**
     * 商品を削除する
     * 入出庫履歴がある場合は削除不可
     */
    public ServiceResult delete(int id) {
        // --- 対象商品の存在確認 ---
        if (productDao.findById(id).isEmpty()) {
            return ServiceResult.failure("指定された商品が見つかりません");
        }

        // --- 入出庫履歴チェック（履歴がある商品は削除不可）---
        if (productDao.hasStockHistory(id)) {
            return ServiceResult.failure("入出庫履歴が存在する商品は削除できません");
        }

        // --- 削除処理 ---
        try {
            productDao.delete(id);
            System.out.println("商品を削除しました: id=" + id);
            return ServiceResult.success("商品を削除しました");

        } catch (Exception e) {
            System.err.println("商品削除中にエラーが発生しました: " + e.getMessage());
            return ServiceResult.failure("商品の削除中にエラーが発生しました");
        }
    }

    /**
     * 商品コードのバリデーション
     * @return エラーメッセージ（問題なければnull）
     */
    private String validateProductCode(String productCode) {
        if (ValidationUtil.isBlank(productCode)) return "商品コードは必須です";
        if (productCode.length() > 20) return "商品コードは20文字以内で入力してください";
        // 半角英数字とハイフンのみ許可
        if (!productCode.matches("^[A-Za-z0-9-]+$"))
            return "商品コードは半角英数字とハイフンのみ使用できます";
        return null;
    }
}

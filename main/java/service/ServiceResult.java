package service;

/**
 * サービス層の処理結果を表すクラス
 * 成功/失敗とメッセージ、および生成されたIDを保持する
 */
public class ServiceResult {
    private final boolean success;  // 処理が成功したか
    private final String message;   // 成功または失敗時のメッセージ
    private final int generatedId;  // 新規登録時に生成されたID（不要な場合は-1）

    // 成功（ID付き）
    public ServiceResult(boolean success, String message, int generatedId) {
        this.success = success;
        this.message = message;
        this.generatedId = generatedId;
    }

    // 成功・失敗（IDなし）
    public ServiceResult(boolean success, String message) {
        this(success, message, -1);
    }

    // --- ファクトリメソッド（読みやすいコードのため） ---

    /** 成功（登録時）*/
    public static ServiceResult success(String message, int id) {
        return new ServiceResult(true, message, id);
    }

    /** 成功（更新・削除時）*/
    public static ServiceResult success(String message) {
        return new ServiceResult(true, message, -1);
    }

    /** 失敗 */
    public static ServiceResult failure(String message) {
        return new ServiceResult(false, message, -1);
    }

    // --- Getters ---
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getGeneratedId() { return generatedId; }
}

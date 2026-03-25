package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * バリデーションのユーティリティクラス
 * 入力値の検証に使用する共通メソッドを提供する
 */
public class ValidationUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 文字列がnullまたは空白のみかどうかを確認する
     */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * 文字列がYYYY-MM-DD形式の日付かどうかを確認する
     */
    public static boolean isValidDate(String dateStr) {
        if (isBlank(dateStr)) return false;
        try {
            LocalDate.parse(dateStr.trim(), DATE_FORMAT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * 文字列が未来の日付かどうかを確認する
     * （isValidDate()で日付形式チェック済みの前提で呼ぶこと）
     */
    public static boolean isFutureDate(String dateStr) {
        try {
            LocalDate date = LocalDate.parse(dateStr.trim(), DATE_FORMAT);
            return date.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * 文字列を整数に変換する
     * 変換できない場合は null を返す
     */
    public static Integer parseIntOrNull(String s) {
        if (isBlank(s)) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

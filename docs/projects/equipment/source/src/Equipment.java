import java.util.Locale;

/** 一件實體設備就是一個 Equipment 物件；同款設備也使用不同編號。 */
public class Equipment {
    private final String id;
    private final String name;
    private final String category;
    private final String location;

    public Equipment(String id, String name, String category, String location) {
        this.id = requireText(id, "設備編號", 20).toUpperCase(Locale.ROOT);
        if (!this.id.matches("[A-Z][A-Z0-9-]{2,19}")) {
            throw new IllegalArgumentException("設備編號須為 3～20 碼，以英文字母開頭，只能包含英文、數字與 -。");
        }
        this.name = requireText(name, "設備名稱", 40);
        this.category = requireText(category, "設備分類", 20);
        this.location = requireText(location, "保管位置", 40);
    }

    // 共用驗證：先去除前後空白，再確認長度與不可輸入的控制字元。
    public static String requireText(String value, String label, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty() || text.length() > maxLength) {
            throw new IllegalArgumentException(label + "必填，且不可超過 " + maxLength + " 個字元。");
        }
        for (int i = 0; i < text.length(); i++) {
            if (Character.isISOControl(text.charAt(i))) {
                throw new IllegalArgumentException(label + "不可包含換行或控制字元。");
            }
        }
        return text;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
}

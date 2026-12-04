import java.time.LocalDateTime;
import java.util.Locale;

/** 保存一次借用事件。歸還後保留紀錄，讓使用歷程可以查詢。 */
public class BorrowRecord {
    private final int recordId;
    private final String equipmentId;
    private final String studentId;
    private final String borrowerName;
    private final LocalDateTime borrowedAt;
    private final LocalDateTime returnedAt;

    public BorrowRecord(int recordId, String equipmentId, String studentId,
                        String borrowerName, LocalDateTime borrowedAt, LocalDateTime returnedAt) {
        if (recordId <= 0) { throw new IllegalArgumentException("紀錄編號必須大於 0。"); }
        this.recordId = recordId;
        this.equipmentId = Equipment.requireText(equipmentId, "設備編號", 20).toUpperCase(Locale.ROOT);
        this.studentId = Equipment.requireText(studentId, "學號", 20).toUpperCase(Locale.ROOT);
        if (!this.studentId.matches("[A-Z0-9-]{3,20}")) {
            throw new IllegalArgumentException("學號須為 3～20 碼，只能包含英文、數字與 -。");
        }
        this.borrowerName = Equipment.requireText(borrowerName, "借用人姓名", 30);
        if (borrowedAt == null || (returnedAt != null && returnedAt.isBefore(borrowedAt))) {
            throw new IllegalArgumentException("借還時間不正確。");
        }
        this.borrowedAt = borrowedAt;
        this.returnedAt = returnedAt;
    }

    // 建立已歸還的新紀錄，避免存檔失敗時修改到原本的資料。
    public BorrowRecord returned(LocalDateTime time) {
        if (!isActive()) { throw new IllegalArgumentException("這筆紀錄已歸還。"); }
        return new BorrowRecord(recordId, equipmentId, studentId, borrowerName, borrowedAt, time);
    }

    public boolean isActive() { return returnedAt == null; }
    public int getRecordId() { return recordId; }
    public String getEquipmentId() { return equipmentId; }
    public String getStudentId() { return studentId; }
    public String getBorrowerName() { return borrowerName; }
    public LocalDateTime getBorrowedAt() { return borrowedAt; }
    public LocalDateTime getReturnedAt() { return returnedAt; }
}

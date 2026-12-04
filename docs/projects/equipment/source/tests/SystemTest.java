import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 不依賴 JUnit 的行為測試；每次在臨時資料夾執行，不影響正式資料。 */
public class SystemTest {
    private static int passed = 0;
    interface CheckedAction { void run() throws Exception; }

    private static void check(boolean condition, String name) {
        if (!condition) { throw new AssertionError(name); }
        passed++;
        System.out.println("PASS " + passed + " - " + name);
    }

    private static void rejected(CheckedAction action, Class<? extends Exception> type, String name) throws Exception {
        try { action.run(); }
        catch (Exception error) {
            if (!type.isInstance(error)) { throw error; }
            check(true, name);
            return;
        }
        throw new AssertionError("Expected rejection: " + name);
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("campus-equipment-test-");
        System.out.println("Test directory: " + root);
        Path file = root.resolve("normal/equipment-data.xml");
        EquipmentManager manager = new EquipmentManager(file);
        check(manager.getEquipment().size() == 8 && manager.getBorrowedCount() == 0, "first launch creates eight available samples");
        rejected(() -> manager.addEquipment("eq001", "duplicate", "test", "room"), IllegalArgumentException.class, "duplicate ID ignores case");
        rejected(() -> manager.addEquipment("中文", "test", "test", "room"), IllegalArgumentException.class, "invalid equipment ID rejected");
        rejected(() -> manager.addEquipment("EQ009", "  ", "test", "room"), IllegalArgumentException.class, "blank name rejected");
        rejected(() -> manager.addEquipment("EQ009", "test\nname", "test", "room"), IllegalArgumentException.class, "control characters rejected");
        manager.addEquipment(" eq009 ", "平板 & 充電器", "電腦", "資訊室 <A>");
        check(manager.findEquipment("eq009") != null && manager.getEquipment().size() == 9, "add equipment normalizes ID");
        rejected(() -> manager.borrowEquipment("MISSING", "S001", "示範同學"), IllegalArgumentException.class, "unknown equipment rejected");
        rejected(() -> manager.borrowEquipment("EQ001", "@@@", "示範同學"), IllegalArgumentException.class, "invalid student ID rejected");
        rejected(() -> manager.borrowEquipment("EQ001", "S001", " "), IllegalArgumentException.class, "blank borrower rejected");
        check(manager.getRecords().isEmpty(), "rejected actions create no records");
        BorrowRecord first = manager.borrowEquipment("eq001", " s001 ", "示範同學甲");
        check(first.getRecordId() == 1 && "S001".equals(first.getStudentId()) && first.isActive(), "valid borrow creates active record");
        check(manager.getBorrowedCount() == 1 && manager.searchEquipment("", "可借用").size() == 8, "availability and statistics change after borrow");
        rejected(() -> manager.borrowEquipment("EQ001", "S002", "示範同學乙"), IllegalArgumentException.class, "double borrow rejected");
        check(manager.searchEquipment("s001", "借出中").size() == 1, "find borrower by student ID");
        check(manager.searchEquipment("平板 &", "全部狀態").size() == 1, "Chinese keyword search works");
        check(manager.searchEquipment("does-not-exist", "全部狀態").isEmpty(), "unmatched search returns empty list");
        manager.borrowEquipment("EQ002", "S001", "示範同學甲");
        check(manager.getBorrowedCount() == 2, "same student may borrow different equipment");
        EquipmentManager reopened = new EquipmentManager(file);
        check(reopened.getEquipment().size() == 9 && reopened.getBorrowedCount() == 2, "saved loans survive restart");
        check("平板 & 充電器".equals(reopened.findEquipment("EQ009").getName())
            && "資訊室 <A>".equals(reopened.findEquipment("EQ009").getLocation()), "XML preserves Chinese and special characters");
        reopened.returnEquipment("EQ001");
        check(reopened.findActiveLoan("EQ001") == null && reopened.getRecords().size() == 2, "return frees equipment and preserves history");
        check(reopened.getRecords().get(0).getReturnedAt() != null, "return records timestamp");
        rejected(() -> reopened.returnEquipment("EQ001"), IllegalArgumentException.class, "double return rejected");
        rejected(() -> reopened.returnEquipment("UNKNOWN"), IllegalArgumentException.class, "return unknown equipment rejected");
        BorrowRecord third = reopened.borrowEquipment("EQ001", "S002", "示範同學乙");
        check(third.getRecordId() == 3 && reopened.getRecords().size() == 3, "reborrow creates new history ID");
        EquipmentManager persisted = new EquipmentManager(file);
        check(persisted.getRecords().size() == 3 && persisted.getBorrowedCount() == 2, "return and reborrow survive restart");
        check(new FileStorage(file.resolveSibling("equipment-data.xml.bak")).load().records.size() == 2, "backup contains prior successful state");
        rejected(() -> persisted.getEquipment().clear(), UnsupportedOperationException.class, "caller cannot modify internal list");

        // 人為阻擋備份路徑，驗證存檔失敗不會讓畫面與磁碟產生不同狀態。
        Path failedFile = root.resolve("write-failure/equipment-data.xml");
        EquipmentManager failure = new EquipmentManager(failedFile);
        Path blocked = failedFile.resolveSibling("equipment-data.xml.bak");
        Files.createDirectory(blocked);
        Files.write(blocked.resolve("keep.txt"), new byte[] {1});
        rejected(() -> failure.borrowEquipment("EQ001", "S001", "示範同學"), IOException.class, "write failure reported");
        check(failure.getRecords().isEmpty() && failure.getBorrowedCount() == 0, "failed borrow leaves memory unchanged");
        rejected(() -> failure.addEquipment("EQ009", "test", "test", "room"), IOException.class, "failed add reported");
        check(failure.getEquipment().size() == 8, "failed add leaves memory unchanged");
        check(new EquipmentManager(failedFile).getBorrowedCount() == 0, "failed save leaves original data readable");

        Path legacyFile = root.resolve("legacy/equipment-data.xml");
        List<Equipment> legacyEquipment = new ArrayList<Equipment>(manager.getEquipment().subList(0, 6));
        new FileStorage(legacyFile).save(legacyEquipment, manager.getRecords());
        EquipmentManager upgraded = new EquipmentManager(legacyFile);
        check(upgraded.getEquipment().size() == 8 && upgraded.getRecords().size() == 2 && upgraded.getBorrowedCount() == 2,
            "legacy six equipment upgrade preserves active loans");
        check(new FileStorage(legacyFile.resolveSibling("equipment-data.xml.bak")).load().equipment.size() == 6,
            "upgrade keeps pre-upgrade backup");
        check(new EquipmentManager(legacyFile).getEquipment().size() == 8, "upgrade does not duplicate equipment on restart");
        legacyEquipment.add(new Equipment("EQ007", "使用者自訂設備", "自訂分類", "自訂位置"));
        new FileStorage(legacyFile).save(legacyEquipment, manager.getRecords());
        EquipmentManager customUpgrade = new EquipmentManager(legacyFile);
        check(customUpgrade.getEquipment().size() == 8 && "使用者自訂設備".equals(customUpgrade.findEquipment("EQ007").getName()),
            "upgrade preserves existing custom equipment");

        Path badFile = root.resolve("bad.xml");
        Files.write(badFile, "not xml".getBytes("UTF-8"));
        rejected(() -> new EquipmentManager(badFile), IOException.class, "corrupted file stops loading");
        check("not xml".equals(new String(Files.readAllBytes(badFile), "UTF-8")), "corrupted original is preserved");
        Path inconsistent = root.resolve("inconsistent.xml");
        List<Equipment> items = new ArrayList<Equipment>();
        items.add(new Equipment("EQ001", "筆電", "電腦", "資訊室"));
        List<BorrowRecord> loans = new ArrayList<BorrowRecord>();
        loans.add(new BorrowRecord(1, "EQ001", "S001", "甲", LocalDateTime.now(), null));
        loans.add(new BorrowRecord(2, "EQ001", "S002", "乙", LocalDateTime.now(), null));
        new FileStorage(inconsistent).save(items, loans);
        rejected(() -> new EquipmentManager(inconsistent), IOException.class, "conflicting active loans rejected on load");
        rejected(() -> new BorrowRecord(1, "EQ001", "S001", "甲", LocalDateTime.now(), LocalDateTime.now().minusDays(1)),
            IllegalArgumentException.class, "return before borrow rejected");
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }
}

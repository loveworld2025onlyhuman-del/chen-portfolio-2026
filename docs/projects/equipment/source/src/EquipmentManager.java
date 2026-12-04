import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** 集中處理借還規則。視窗只負責操作，不直接修改資料清單。 */
public class EquipmentManager {
    private List<Equipment> equipment;
    private List<BorrowRecord> records;
    private final FileStorage storage;

    public EquipmentManager(Path dataFile) throws IOException {
        storage = new FileStorage(dataFile);
        if (Files.exists(dataFile)) {
            FileStorage.Snapshot data = storage.load();
            equipment = data.equipment;
            records = data.records;
            expandOriginalSamples();
        } else {
            equipment = new ArrayList<Equipment>();
            records = new ArrayList<BorrowRecord>();
            equipment.add(new Equipment("EQ001", "教學用筆記型電腦", "電腦", "資訊室 A 櫃"));
            equipment.add(new Equipment("EQ002", "教學用筆記型電腦", "電腦", "資訊室 A 櫃"));
            equipment.add(new Equipment("EQ003", "可攜式投影機", "影音設備", "器材室 B 櫃"));
            equipment.add(new Equipment("EQ004", "數位相機", "攝影設備", "器材室 C 櫃"));
            equipment.add(new Equipment("EQ005", "無線麥克風", "影音設備", "器材室 B 櫃"));
            equipment.add(new Equipment("EQ006", "延長線", "周邊配件", "器材室 D 櫃"));
            equipment.add(new Equipment("EQ007", "無線簡報筆", "周邊配件", "器材室 D 櫃"));
            equipment.add(new Equipment("EQ008", "教學用平板電腦", "電腦", "資訊室 A 櫃"));
            storage.save(equipment, records);
        }
    }

    /** 升級原有 6 件範例到 8 件，不覆蓋既有設備或借用紀錄。 */
    private void expandOriginalSamples() throws IOException {
        if (equipment.size() < 6 || equipment.size() >= 8) { return; }
        for (int i = 1; i <= 6; i++) {
            if (findEquipment(String.format("EQ%03d", i)) == null) { return; }
        }
        List<Equipment> expanded = new ArrayList<Equipment>(equipment);
        if (findEquipment("EQ007") == null) {
            expanded.add(new Equipment("EQ007", "無線簡報筆", "周邊配件", "器材室 D 櫃"));
        }
        if (expanded.size() < 8 && findEquipment("EQ008") == null) {
            expanded.add(new Equipment("EQ008", "教學用平板電腦", "電腦", "資訊室 A 櫃"));
        }
        if (expanded.size() != equipment.size()) {
            storage.save(expanded, records);
            equipment = expanded;
        }
    }

    public Path getDataFile() { return storage.getFile(); }
    public List<Equipment> getEquipment() { return Collections.unmodifiableList(new ArrayList<Equipment>(equipment)); }
    public List<BorrowRecord> getRecords() { return Collections.unmodifiableList(new ArrayList<BorrowRecord>(records)); }

    public Equipment findEquipment(String id) {
        String key = id == null ? "" : id.trim();
        for (Equipment item : equipment) {
            if (item.getId().equalsIgnoreCase(key)) { return item; }
        }
        return null;
    }

    public BorrowRecord findActiveLoan(String equipmentId) {
        for (BorrowRecord record : records) {
            if (record.isActive() && record.getEquipmentId().equalsIgnoreCase(equipmentId)) { return record; }
        }
        return null;
    }

    public int getBorrowedCount() {
        int count = 0;
        for (BorrowRecord record : records) { if (record.isActive()) { count++; } }
        return count;
    }

    public List<Equipment> searchEquipment(String keyword, String status) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Equipment> result = new ArrayList<Equipment>();
        for (Equipment item : equipment) {
            BorrowRecord loan = findActiveLoan(item.getId());
            String searchable = item.getId() + " " + item.getName() + " " + item.getCategory() + " "
                + item.getLocation() + (loan == null ? "" : " " + loan.getStudentId() + " " + loan.getBorrowerName());
            boolean matchesStatus = "全部狀態".equals(status) || status == null
                || ("可借用".equals(status) && loan == null) || ("借出中".equals(status) && loan != null);
            if (matchesStatus && searchable.toLowerCase(Locale.ROOT).contains(key)) { result.add(item); }
        }
        return result;
    }

    public void addEquipment(String id, String name, String category, String location) throws IOException {
        Equipment item = new Equipment(id, name, category, location);
        if (findEquipment(item.getId()) != null) { throw new IllegalArgumentException("設備編號已存在，請使用不同編號。"); }
        if (equipment.size() >= 10000) { throw new IllegalArgumentException("設備數量已達此版本上限。"); }
        List<Equipment> updated = new ArrayList<Equipment>(equipment);
        updated.add(item);
        storage.save(updated, records);
        equipment = updated; // 存檔成功後才更新記憶體。
    }

    public BorrowRecord borrowEquipment(String equipmentId, String studentId, String name) throws IOException {
        Equipment item = requireEquipment(equipmentId);
        if (findActiveLoan(item.getId()) != null) { throw new IllegalArgumentException("這件設備已借出，請先歸還。"); }
        if (records.size() >= 100000) { throw new IllegalArgumentException("借用紀錄已達此版本上限。"); }
        int nextId = 1;
        for (BorrowRecord record : records) { nextId = Math.max(nextId, record.getRecordId() + 1); }
        BorrowRecord loan = new BorrowRecord(nextId, item.getId(), studentId, name, LocalDateTime.now(), null);
        List<BorrowRecord> updated = new ArrayList<BorrowRecord>(records);
        updated.add(loan);
        storage.save(equipment, updated);
        records = updated;
        return loan;
    }

    public void returnEquipment(String equipmentId) throws IOException {
        Equipment item = requireEquipment(equipmentId);
        BorrowRecord active = findActiveLoan(item.getId());
        if (active == null) { throw new IllegalArgumentException("這件設備目前沒有借出，無法歸還。"); }
        List<BorrowRecord> updated = new ArrayList<BorrowRecord>(records);
        updated.set(updated.indexOf(active), active.returned(LocalDateTime.now()));
        storage.save(equipment, updated);
        records = updated;
    }

    private Equipment requireEquipment(String id) {
        Equipment item = findEquipment(id);
        if (item == null) { throw new IllegalArgumentException("找不到這個設備編號。"); }
        return item;
    }
}

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/** 使用 Java 內建 Properties XML 存檔，不需要安裝資料庫或額外套件。 */
public class FileStorage {
    private final Path file;

    public FileStorage(Path file) { this.file = file.toAbsolutePath(); }
    public Path getFile() { return file; }

    /** 把兩份清單放在同一個物件回傳，避免設備與紀錄分別載入。 */
    public static class Snapshot {
        final List<Equipment> equipment = new ArrayList<Equipment>();
        final List<BorrowRecord> records = new ArrayList<BorrowRecord>();
    }

    public Snapshot load() throws IOException {
        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            values.loadFromXML(input);
        }
        try {
            if (!"1".equals(values.getProperty("version"))) {
                throw new IllegalArgumentException("不支援的資料版本。");
            }
            Snapshot data = new Snapshot();
            int equipmentCount = count(values, "equipment.count", 10000);
            int recordCount = count(values, "record.count", 100000);
            Set<String> ids = new HashSet<String>();
            for (int i = 0; i < equipmentCount; i++) {
                String prefix = "equipment." + i + ".";
                Equipment item = new Equipment(required(values, prefix + "id"),
                    required(values, prefix + "name"), required(values, prefix + "category"),
                    required(values, prefix + "location"));
                if (!ids.add(item.getId())) { throw new IllegalArgumentException("設備編號重複。"); }
                data.equipment.add(item);
            }
            Set<Integer> recordIds = new HashSet<Integer>();
            Set<String> activeEquipment = new HashSet<String>();
            for (int i = 0; i < recordCount; i++) {
                String prefix = "record." + i + ".";
                String returned = required(values, prefix + "returnedAt");
                BorrowRecord record = new BorrowRecord(Integer.parseInt(required(values, prefix + "id")),
                    required(values, prefix + "equipmentId"), required(values, prefix + "studentId"),
                    required(values, prefix + "name"), LocalDateTime.parse(required(values, prefix + "borrowedAt")),
                    returned.isEmpty() ? null : LocalDateTime.parse(returned));
                if (!ids.contains(record.getEquipmentId()) || !recordIds.add(record.getRecordId())
                    || (record.isActive() && !activeEquipment.add(record.getEquipmentId()))) {
                    throw new IllegalArgumentException("借用紀錄與設備資料不一致。");
                }
                data.records.add(record);
            }
            return data;
        } catch (RuntimeException error) {
            throw new IOException("資料檔內容不正確，請保留原檔並由備份還原。" + error.getMessage(), error);
        }
    }

    private static String required(Properties values, String key) {
        String value = values.getProperty(key);
        if (value == null) { throw new IllegalArgumentException("缺少欄位：" + key); }
        return value;
    }

    private static int count(Properties values, String key, int maximum) {
        int value = Integer.parseInt(required(values, key));
        if (value < 0 || value > maximum) { throw new IllegalArgumentException("資料筆數超出範圍。"); }
        return value;
    }

    public void save(List<Equipment> equipment, List<BorrowRecord> records) throws IOException {
        Properties values = new Properties();
        values.setProperty("version", "1");
        values.setProperty("equipment.count", String.valueOf(equipment.size()));
        values.setProperty("record.count", String.valueOf(records.size()));
        for (int i = 0; i < equipment.size(); i++) {
            String prefix = "equipment." + i + ".";
            Equipment item = equipment.get(i);
            values.setProperty(prefix + "id", item.getId());
            values.setProperty(prefix + "name", item.getName());
            values.setProperty(prefix + "category", item.getCategory());
            values.setProperty(prefix + "location", item.getLocation());
        }
        for (int i = 0; i < records.size(); i++) {
            String prefix = "record." + i + ".";
            BorrowRecord record = records.get(i);
            values.setProperty(prefix + "id", String.valueOf(record.getRecordId()));
            values.setProperty(prefix + "equipmentId", record.getEquipmentId());
            values.setProperty(prefix + "studentId", record.getStudentId());
            values.setProperty(prefix + "name", record.getBorrowerName());
            values.setProperty(prefix + "borrowedAt", record.getBorrowedAt().toString());
            values.setProperty(prefix + "returnedAt", record.isActive() ? "" : record.getReturnedAt().toString());
        }
        Files.createDirectories(file.getParent());
        // 先完整寫入暫存檔，再替換正式檔，降低寫到一半留下不完整檔案的風險。
        Path temporary = Files.createTempFile(file.getParent(), "equipment-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                values.storeToXML(output, "Campus Equipment Lending System, version 1", "UTF-8");
            }
            if (Files.exists(file)) {
                Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}

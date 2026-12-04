import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** 程式入口。預設資料放在工作目錄的 data 資料夾。 */
public class Main {
    // 保留鎖定物件，避免同一個資料夾被兩個視窗同時寫入。
    private static FileChannel lockChannel;
    private static FileLock dataLock;

    public static void main(String[] args) {
        try {
            MainWindow.configureTheme();
            Path dataDirectory = Paths.get("data").toAbsolutePath();
            if (args.length == 2 && "--data-dir".equals(args[0])) { dataDirectory = Paths.get(args[1]).toAbsolutePath(); }
            else if (args.length != 0) { throw new IllegalArgumentException("參數格式：--data-dir 資料夾路徑"); }
            Files.createDirectories(dataDirectory);
            lockChannel = FileChannel.open(dataDirectory.resolve("application.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            dataLock = lockChannel.tryLock();
            if (dataLock == null) { throw new IllegalStateException("這個資料夾的系統已在執行，請切換到原本的視窗。"); }
            EquipmentManager manager = new EquipmentManager(dataDirectory.resolve("equipment-data.xml"));
            SwingUtilities.invokeLater(() -> new MainWindow(manager).setVisible(true));
        } catch (Exception error) {
            System.err.println("啟動失敗：" + error.getMessage());
            JOptionPane.showMessageDialog(null, "無法啟動系統。\n" + error.getMessage()
                + "\n\n若資料檔損壞，請保留原檔，再參考操作說明還原備份。", "啟動失敗", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}

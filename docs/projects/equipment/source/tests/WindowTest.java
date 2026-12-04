import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Swing 整合測試：呼叫實際按鈕與對話框，使用獨立測試資料。 */
public class WindowTest {
    private static int passed;
    private static Throwable failure;
    private static final List<String> results = new ArrayList<String>();

    private static <T> List<T> find(Container parent, Class<T> type) {
        List<T> found = new ArrayList<T>();
        for (Component component : parent.getComponents()) {
            if (type.isInstance(component)) { found.add(type.cast(component)); }
            if (component instanceof Container) { found.addAll(find((Container) component, type)); }
        }
        return found;
    }

    private static JButton button(Container parent, String text) {
        for (JButton button : find(parent, JButton.class)) {
            if (text.equals(button.getText())) { return button; }
        }
        throw new AssertionError("Missing button: " + text);
    }

    private static void check(boolean condition, String name) {
        if (!condition) { throw new AssertionError(name); }
        passed++;
        String line = "PASS " + passed + " - " + name;
        System.out.println(line);
        results.add(line);
    }

    private static void answerDialog(int answer, String... texts) {
        Timer timer = new Timer(200, null);
        timer.addActionListener(event -> {
            for (Window window : Window.getWindows()) {
                if (!window.isVisible()) { continue; }
                List<JOptionPane> panes = find(window, JOptionPane.class);
                if (panes.isEmpty()) { continue; }
                List<JTextField> fields = find(panes.get(0), JTextField.class);
                for (int i = 0; i < texts.length; i++) { fields.get(i).setText(texts[i]); }
                panes.get(0).setValue(Integer.valueOf(answer));
                timer.stop();
                return;
            }
        });
        timer.start();
    }

    private static void snapshot(MainWindow window, Path path) throws Exception {
        Container content = window.getContentPane();
        BufferedImage image = new BufferedImage(content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D graphics = image.createGraphics();
        content.printAll(graphics);
        graphics.dispose();
        ImageIO.write(image, "png", path.toFile());
    }

    public static void main(String[] args) throws Exception {
        Path output = Paths.get(args[0]).toAbsolutePath();
        Files.createDirectories(output);
        Path data = Files.createTempDirectory("campus-window-test-").resolve("equipment-data.xml");
        SwingUtilities.invokeAndWait(() -> {
            MainWindow window = null;
            try {
                MainWindow.configureTheme();
                EquipmentManager manager = new EquipmentManager(data);
                window = new MainWindow(manager);
                window.setVisible(true);
                javax.swing.JLabel clock = null;
                boolean foundCrest = false;
                boolean foundRemovedText = false;
                for (javax.swing.JLabel label : find(window, javax.swing.JLabel.class)) {
                    if ("liveClock".equals(label.getName())) { clock = label; }
                    if ("universityCrest".equals(label.getName())) { foundCrest = label.getIcon() != null; }
                    String text = String.valueOf(label.getText());
                    foundRemovedText |= text.contains("CAMPUS EQUIPMENT") || text.contains("工作空間  /")
                        || text.contains("追蹤借用歷程") || text.contains("掌握設備狀態") || text.contains("從借出到歸還");
                }
                check(foundCrest, "university crest loads from packaged resource");
                check(!foundRemovedText, "removed branding and header descriptions are absent");
                boolean extraFooter = false;
                for (javax.swing.JLabel label : find(window, javax.swing.JLabel.class)) {
                    extraFooter |= String.valueOf(label.getText()).contains("©") || "輔仁大學".equals(label.getText());
                }
                for (JButton control : find(window, JButton.class)) {
                    extraFooter |= "作品資訊".equals(control.getText());
                }
                check(!extraFooter, "sidebar footer contains only local management mode");
                check(clock != null && clock.getText().matches("\\d{4} 年 \\d{2} 月 \\d{2} 日  (?:[01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d"),
                    "header clock uses 24-hour hours, minutes and seconds");
                String startingClock = clock.getText();
                check(clock.getFontMetrics(clock.getFont()).stringWidth(clock.getText()) <= clock.getWidth(),
                    "complete date and clock fit in the header");
                List<JTable> tables = find(window, JTable.class);
                JTable equipment = tables.get(0);
                JTable history = tables.get(1);
                check(equipment.getRowCount() == 8, "initial table lists eight equipment items");
                check(!button(window, "登記借出").isEnabled() && !button(window, "辦理歸還").isEnabled(), "no selection disables lending actions");
                equipment.setRowSelectionInterval(0, 0);
                check(button(window, "登記借出").isEnabled() && !button(window, "辦理歸還").isEnabled(), "available row enables borrow only");
                answerDialog(JOptionPane.CANCEL_OPTION, "S001", "測試取消");
                button(window, "登記借出").doClick();
                check(manager.getRecords().isEmpty(), "cancel borrow creates no record");
                answerDialog(JOptionPane.OK_OPTION, "S001", "示範同學甲");
                button(window, "登記借出").doClick();
                check(manager.getBorrowedCount() == 1 && "借出中".equals(equipment.getValueAt(0, 4)), "borrow dialog updates model and table");
                check(!button(window, "登記借出").isEnabled() && button(window, "辦理歸還").isEnabled(), "borrowed row enables return only");
                check(history.getRowCount() == 1, "borrow appears in history tab");
                List<JTextField> search = find(window, JTextField.class);
                search.get(0).setText("不存在的設備");
                check(equipment.getRowCount() == 0, "keyword search hides unmatched rows");
                search.get(0).setText("S001");
                check(equipment.getRowCount() == 1, "search by borrower student ID works");
                search.get(0).setText("");
                List<JComboBox> filters = find(window, JComboBox.class);
                filters.get(0).setSelectedItem("可借用");
                check(equipment.getRowCount() == 7, "available filter excludes borrowed item");
                filters.get(0).setSelectedIndex(0);
                equipment.setRowSelectionInterval(0, 0);
                snapshot(window, output.resolve("01-equipment.png"));
                answerDialog(JOptionPane.NO_OPTION);
                button(window, "辦理歸還").doClick();
                check(manager.getBorrowedCount() == 1, "cancel return retains active loan");
                answerDialog(JOptionPane.YES_OPTION);
                button(window, "辦理歸還").doClick();
                check(manager.getBorrowedCount() == 0 && "可借用".equals(equipment.getValueAt(0, 4)), "confirmed return frees equipment");
                check("已歸還".equals(history.getValueAt(0, 7)), "return preserves history with returned status");
                answerDialog(JOptionPane.OK_OPTION, "EQ009", "簡報筆", "周邊配件", "教務處 A 櫃");
                button(window, "新增設備").doClick();
                check(equipment.getRowCount() == 9 && manager.findEquipment("EQ009") != null, "add dialog creates equipment");
                equipment.setRowSelectionInterval(2, 2);
                answerDialog(JOptionPane.OK_OPTION, "S002", "示範同學乙");
                button(window, "登記借出").doClick();
                check(manager.getBorrowedCount() == 1 && history.getRowCount() == 2, "second equipment borrow appears in history");
                check(!startingClock.equals(clock.getText()), "clock updates while using dialogs");
                JButton returnAction = button(window, "辦理歸還");
                JButton borrowAction = button(window, "登記借出");
                check(returnAction.getParent() == borrowAction.getParent() && returnAction.getX() < borrowAction.getX(),
                    "return button is left of borrow button");
                JTabbedPane tabs = find(window, JTabbedPane.class).get(0);
                tabs.setSelectedIndex(1);
                window.validate();
                snapshot(window, output.resolve("02-history.png"));
                filters.get(1).setSelectedItem("借出中");
                check(history.getRowCount() == 1 && "S002".equals(history.getValueAt(0, 3)), "history active filter works");
                filters.get(1).setSelectedItem("已歸還");
                check(history.getRowCount() == 1 && "S001".equals(history.getValueAt(0, 3)), "history returned filter works");
                filters.get(1).setSelectedIndex(0);
                search.get(1).setText("S001");
                check(history.getRowCount() == 1, "history keyword search works");
                EquipmentManager reopened = new EquipmentManager(data);
                check(reopened.getEquipment().size() == 9 && reopened.getBorrowedCount() == 1 && reopened.getRecords().size() == 2,
                    "all dialog actions survive reload");
                button(window, "設備總覽").doClick();
                check(tabs.getSelectedIndex() == 0, "sidebar opens equipment overview");
                button(window, "借用紀錄").doClick();
                check(tabs.getSelectedIndex() == 1, "sidebar opens loan history");
                button(window, "操作說明").doClick();
                check(tabs.getSelectedIndex() == 2, "sidebar opens user guide");
                boolean containsLearningText = false;
                for (javax.swing.JTextArea text : find(window, javax.swing.JTextArea.class)) {
                    containsLearningText |= text.getText().contains("學習重點");
                }
                check(!containsLearningText, "user guide keeps removed learning text absent");
                window.validate();
                snapshot(window, output.resolve("03-guide.png"));
                window.setSize(1100, 740);
                button(window, "設備總覽").doClick();
                window.validate();
                check(search.get(0).getWidth() >= 180 && button(window, "登記借出").getWidth() > 90,
                    "compact layout keeps search and action buttons usable");
                snapshot(window, output.resolve("04-compact.png"));
            } catch (Throwable error) { failure = error; }
            finally {
                for (Window open : Window.getWindows()) { open.dispose(); }
            }
        });
        Files.write(output.resolve("window-test-results.txt"), results, java.nio.charset.StandardCharsets.UTF_8);
        if (failure != null) { failure.printStackTrace(); System.exit(1); }
        System.out.println("ALL " + passed + " WINDOW CHECKS PASSED");
        System.exit(0);
    }
}

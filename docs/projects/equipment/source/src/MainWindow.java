import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.Insets;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.Timer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Swing 視窗：組裝畫面、讀取輸入，再呼叫 EquipmentManager。 */
public class MainWindow extends JFrame {
    private final EquipmentManager manager;
    private static final Color INK = new Color(25, 35, 55);
    private static final Color MUTED = new Color(116, 128, 150);
    private static final Color BLUE = new Color(47, 100, 225);
    private static final Color LINE = new Color(226, 232, 242);
    private static final Color CANVAS = new Color(244, 246, 251);
    private static final Color NAVY = new Color(17, 24, 39);
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final JLabel totalLabel = new JLabel();
    private final JLabel availableLabel = new JLabel();
    private final JLabel borrowedLabel = new JLabel();
    private final JLabel recordCountLabel = new JLabel();
    private final JLabel messageLabel = new JLabel("系統已就緒，歡迎使用校園設備借還系統。");
    private final JLabel pageTitle = new JLabel();
    private final JLabel clockLabel = new JLabel();
    private final Timer clockTimer = new Timer(1000, event -> updateClock());
    private final JLabel equipmentCount = new JLabel();
    private final JLabel historyCount = new JLabel();
    private final JLabel selectedName = new JLabel("尚未選取設備");
    private final JLabel selectedDetail = new JLabel("點選清單中的設備，即可登記借出或辦理歸還。");
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<NavButton> navigation = new ArrayList<NavButton>();
    private final JTextField keywordField = new SearchField("搜尋設備、分類、位置或借用人");
    private final JComboBox<String> statusFilter = new JComboBox<String>(new String[] {"全部狀態", "可借用", "借出中"});
    private final JTextField recordKeywordField = new SearchField("搜尋設備、學號或借用人姓名");
    private final JComboBox<String> recordFilter = new JComboBox<String>(new String[] {"全部紀錄", "借出中", "已歸還"});
    private final DefaultTableModel equipmentModel = readOnlyModel(new String[] {
        "設備編號", "設備名稱", "分類", "保管位置", "狀態", "借用人", "學號"});
    private final DefaultTableModel recordModel = readOnlyModel(new String[] {
        "紀錄編號", "設備編號", "設備名稱", "學號", "借用人", "借出時間", "歸還時間", "狀態"});
    private final JTable equipmentTable = new EmptyTable(equipmentModel, "沒有符合條件的設備");
    private final JTable recordTable = new EmptyTable(recordModel, "目前沒有符合條件的借用紀錄");
    private final JButton borrowButton = new ActionButton("登記借出", "out", true);
    private final JButton returnButton = new ActionButton("辦理歸還", "in", false);

    /** 只使用 JDK 內建的 Nimbus 外觀，作品不需下載任何介面套件。 */
    public static void configureTheme() throws Exception {
        for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
        }
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        List<Object> fontKeys = new ArrayList<Object>();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof Font) { fontKeys.add(key); }
        }
        for (Object key : fontKeys) { UIManager.put(key, new FontUIResource("Microsoft JhengHei", Font.PLAIN, 14)); }
        UIManager.put("control", Color.WHITE);
        UIManager.put("info", Color.WHITE);
        UIManager.put("nimbusBase", BLUE);
        UIManager.put("nimbusSelectionBackground", new Color(230, 237, 253));
        UIManager.put("nimbusFocus", new Color(147, 179, 246));
        UIManager.put("text", INK);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.okButtonText", "確定");
        UIManager.put("OptionPane.cancelButtonText", "取消");
        UIManager.put("OptionPane.yesButtonText", "確認歸還");
        UIManager.put("OptionPane.noButtonText", "取消");
    }

    public MainWindow(EquipmentManager manager) {
        super("輔仁大學設備借還系統");
        this.manager = manager;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        java.awt.Rectangle screen = getGraphicsConfiguration().getBounds();
        Insets screenInsets = java.awt.Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
        int usableWidth = screen.width - screenInsets.left - screenInsets.right - 32;
        int usableHeight = screen.height - screenInsets.top - screenInsets.bottom - 32;
        setMinimumSize(new Dimension(Math.min(1100, usableWidth), Math.min(740, usableHeight)));
        setSize(Math.min(1320, usableWidth), Math.min(860, usableHeight));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS);
        setContentPane(root);
        root.add(sidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout(0, 14));
        workspace.setOpaque(false);
        workspace.setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));
        root.add(workspace, BorderLayout.CENTER);
        JPanel top = transparent(new BorderLayout(0, 14));
        top.add(pageHeader(), BorderLayout.NORTH);
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("設備總數", totalLabel, "所有已建檔設備"));
        stats.add(statCard("目前可借", availableLabel, "可立即登記借用"));
        stats.add(statCard("借出中", borrowedLabel, "正在使用的設備"));
        stats.add(statCard("累計借用紀錄", recordCountLabel, "包含已歸還紀錄"));
        stats.setPreferredSize(new Dimension(0, 104));
        top.add(stats, BorderLayout.CENTER);
        workspace.add(top, BorderLayout.NORTH);

        // 側邊導覽控制同一組分頁，隱藏原本的分頁標籤以保持版面一致。
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected int calculateTabAreaHeight(int placement, int runs, int height) { return 0; }
            @Override protected Insets getContentBorderInsets(int placement) { return new Insets(0, 0, 0, 0); }
            @Override protected void paintContentBorder(Graphics graphics, int placement, int selected) { }
        });
        tabs.setBorder(BorderFactory.createEmptyBorder());
        tabs.setOpaque(false);
        tabs.addTab("設備總覽", equipmentPanel());
        tabs.addTab("借用紀錄", recordsPanel());
        tabs.addTab("操作說明", helpPanel());
        tabs.addChangeListener(event -> updateNavigation());
        workspace.add(tabs, BorderLayout.CENTER);

        JPanel bottom = transparent(new BorderLayout(12, 0));
        messageLabel.setForeground(MUTED);
        messageLabel.setFont(font(12, false));
        bottom.add(messageLabel, BorderLayout.CENTER);
        JLabel dataPath = new JLabel("自動儲存已啟用", new LineIcon("check", BLUE, 16), SwingConstants.LEFT);
        dataPath.setToolTipText(manager.getDataFile().toString());
        dataPath.setFont(font(12, false));
        dataPath.setForeground(BLUE);
        bottom.add(dataPath, BorderLayout.EAST);
        workspace.add(bottom, BorderLayout.SOUTH);
        updateNavigation();
        refreshAll();
        updateClock();
        clockTimer.start();
    }

    private void updateClock() {
        clockLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy 年 MM 月 dd 日  HH:mm:ss")));
    }

    @Override public void dispose() {
        clockTimer.stop();
        super.dispose();
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(202, 0));
        sidebar.setBackground(NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(32, 18, 26, 18));
        JPanel column = transparent(new BorderLayout(0, 36));
        JPanel brand = transparent(new BorderLayout(0, 14));
        ImageIcon original = new ImageIcon(MainWindow.class.getResource("/assets/fju-emblem.png"));
        JLabel logo = new JLabel(new ImageIcon(original.getImage().getScaledInstance(80, 72, java.awt.Image.SCALE_SMOOTH)));
        logo.setName("universityCrest");
        JPanel crest = new RoundedPanel(Color.WHITE, 12, null);
        crest.setPreferredSize(new Dimension(94, 86));
        crest.setLayout(new BorderLayout());
        crest.add(logo, BorderLayout.CENTER);
        JPanel crestRow = transparent(new BorderLayout());
        crestRow.add(crest, BorderLayout.WEST);
        brand.add(crestRow, BorderLayout.NORTH);
        JLabel name = new JLabel("<html>輔仁大學<br>設備借還管理</html>");
        name.setFont(font(21, true));
        name.setForeground(Color.WHITE);
        brand.add(name, BorderLayout.CENTER);
        column.add(brand, BorderLayout.NORTH);
        JPanel menu = transparent(new BorderLayout(0, 14));
        menu.add(label("工作空間", 11, new Color(125, 143, 171), false), BorderLayout.NORTH);
        JPanel links = transparent(new GridLayout(3, 1, 0, 8));
        String[] names = {"設備總覽", "借用紀錄", "操作說明"};
        String[] icons = {"grid", "history", "guide"};
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            NavButton button = new NavButton(names[i], icons[i]);
            button.addActionListener(event -> tabs.setSelectedIndex(index));
            navigation.add(button);
            links.add(button);
        }
        JPanel linkTop = transparent(new BorderLayout());
        linkTop.add(links, BorderLayout.NORTH);
        menu.add(linkTop, BorderLayout.CENTER);
        column.add(menu, BorderLayout.CENTER);
        sidebar.add(column, BorderLayout.CENTER);
        JPanel foot = transparent(new BorderLayout());
        foot.setBorder(BorderFactory.createEmptyBorder(20, 4, 0, 0));
        JLabel mode = label("本機管理模式", 11, new Color(137, 155, 182), false);
        mode.setIcon(new LineIcon("check", new Color(133, 169, 244), 14));
        foot.add(mode, BorderLayout.CENTER);
        sidebar.add(foot, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel pageHeader() {
        JPanel header = transparent(new BorderLayout(20, 0));
        JPanel titles = transparent(new BorderLayout(0, 5));
        pageTitle.setFont(font(25, true));
        pageTitle.setForeground(INK);
        titles.add(pageTitle, BorderLayout.CENTER);
        header.add(titles, BorderLayout.CENTER);
        JPanel right = transparent(new BorderLayout(0, 12));
        clockLabel.setName("liveClock");
        clockLabel.setFont(font(12, false));
        clockLabel.setForeground(MUTED);
        clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        clockLabel.setPreferredSize(new Dimension(260, 20));
        right.add(clockLabel, BorderLayout.NORTH);
        JButton add = new ActionButton("新增設備", "plus", true);
        add.addActionListener(event -> showAddDialog());
        JPanel addRow = transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addRow.add(add);
        right.add(addRow, BorderLayout.SOUTH);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void updateNavigation() {
        int index = Math.max(0, tabs.getSelectedIndex());
        String[] titles = {"設備總覽", "借用紀錄", "操作說明"};
        pageTitle.setText(titles[index]);
        for (int i = 0; i < navigation.size(); i++) { navigation.get(i).active = i == index; navigation.get(i).repaint(); }
    }

    private JPanel statCard(String title, JLabel value, String hint) {
        JPanel panel = new RoundedPanel(Color.WHITE, 18, LINE);
        panel.setLayout(new BorderLayout(8, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 11, 14));
        JPanel text = transparent(new BorderLayout(0, 3));
        text.add(label(title, 13, MUTED, false), BorderLayout.NORTH);
        value.setFont(font(30, true));
        value.setForeground(INK);
        text.add(value, BorderLayout.CENTER);
        panel.add(text, BorderLayout.CENTER);
        panel.add(label(hint, 11, MUTED, false), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel equipmentPanel() {
        JPanel panel = contentPanel();
        JPanel heading = transparent(new BorderLayout(0, 6));
        heading.add(sectionTitle("設備清單", "查看可借設備，或依關鍵字與狀態篩選。", equipmentCount), BorderLayout.NORTH);
        JPanel search = transparent(new BorderLayout(12, 0));
        keywordField.setToolTipText("可搜尋設備編號、名稱、分類、位置、借用人或學號");
        search.add(keywordField, BorderLayout.CENTER);
        styleCombo(statusFilter);
        JPanel filters = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.add(statusFilter);
        JButton clear = new ActionButton("清除篩選", null, false);
        clear.addActionListener(event -> { keywordField.setText(""); statusFilter.setSelectedIndex(0); });
        filters.add(clear);
        search.add(filters, BorderLayout.EAST);
        search.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        heading.add(search, BorderLayout.SOUTH);
        panel.add(heading, BorderLayout.NORTH);
        configureTable(equipmentTable, new int[] {86, 205, 95, 140, 90, 100, 100});
        equipmentTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        equipmentTable.getSelectionModel().addListSelectionListener(event -> updateButtons());
        panel.add(scroll(equipmentTable), BorderLayout.CENTER);
        JPanel actions = transparent(new BorderLayout(16, 0));
        actions.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
            BorderFactory.createEmptyBorder(16, 0, 0, 0)));
        borrowButton.addActionListener(event -> showBorrowDialog());
        returnButton.addActionListener(event -> returnSelected());
        JPanel selection = transparent(new BorderLayout(0, 6));
        selectedName.setFont(font(13, true));
        selectedName.setForeground(INK);
        selectedDetail.setFont(font(11, false));
        selectedDetail.setForeground(MUTED);
        selection.add(selectedName, BorderLayout.NORTH);
        selection.add(selectedDetail, BorderLayout.CENTER);
        actions.add(selection, BorderLayout.CENTER);
        JPanel buttons = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(returnButton);
        buttons.add(borrowButton);
        actions.add(buttons, BorderLayout.EAST);
        panel.add(actions, BorderLayout.SOUTH);
        watch(keywordField, () -> refreshEquipment());
        statusFilter.addActionListener(event -> refreshEquipment());
        return panel;
    }

    private JPanel recordsPanel() {
        JPanel panel = contentPanel();
        JPanel heading = transparent(new BorderLayout(0, 6));
        heading.add(sectionTitle("借還歷程", "借出與歸還的紀錄都會保留，最新借用列在最上方。", historyCount), BorderLayout.NORTH);
        JPanel search = transparent(new BorderLayout(12, 0));
        recordKeywordField.setToolTipText("搜尋設備編號、設備名稱、學號或借用人姓名");
        search.add(recordKeywordField, BorderLayout.CENTER);
        styleCombo(recordFilter);
        JPanel filters = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.add(recordFilter);
        JButton clear = new ActionButton("清除篩選", null, false);
        clear.addActionListener(event -> { recordKeywordField.setText(""); recordFilter.setSelectedIndex(0); });
        filters.add(clear);
        search.add(filters, BorderLayout.EAST);
        search.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        heading.add(search, BorderLayout.SOUTH);
        panel.add(heading, BorderLayout.NORTH);
        configureTable(recordTable, new int[] {68, 80, 175, 90, 95, 156, 156, 85});
        recordTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        recordTable.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());
        panel.add(scroll(recordTable), BorderLayout.CENTER);
        JLabel note = label("每次借用皆有獨立編號，可依學號或設備查詢完整歷程。", 11, MUTED, false);
        note.setIcon(new LineIcon("history", MUTED, 16));
        note.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        panel.add(note, BorderLayout.SOUTH);
        watch(recordKeywordField, () -> refreshRecords());
        recordFilter.addActionListener(event -> refreshRecords());
        return panel;
    }

    private JPanel helpPanel() {
        JPanel panel = transparent(new BorderLayout(0, 16));
        JPanel steps = transparent(new GridLayout(1, 3, 14, 0));
        steps.add(guideCard("01", "找到設備", "搜尋名稱或分類，選取一件可借用的設備。"));
        steps.add(guideCard("02", "登記借出", "填寫學號與姓名，確認後自動建立借用紀錄。"));
        steps.add(guideCard("03", "歸還與查詢", "核對設備並確認歸還，歷史紀錄繼續保留。"));
        steps.setPreferredSize(new Dimension(0, 116));
        panel.add(steps, BorderLayout.NORTH);
        JPanel information = transparent(new GridLayout(1, 2, 16, 0));
        information.add(informationCard("借用規則", "一件設備，一筆進行中的借用", "同一件設備同時只能有一筆未歸還紀錄，歸還後才可再次借出。\n\n"
            + "同一位學生可以借用不同設備；每件實體設備必須有不同編號。\n\n"
            + "本版採單機管理，學號只檢查格式，不連接學校名冊。示範請使用虛構資料。"));
        information.add(informationCard("資料保存", "成功操作後，自動儲存", "新增設備、借出與歸還成功後，資料會自動保存，關閉程式後仍可讀取。\n\n"
            + "備份檔保留上一次操作前的狀態。還原前請先關閉程式，另存現有資料，再將備份複製為正式資料檔。\n\n"
            + "正式檔：equipment-data.xml\n備份檔：equipment-data.xml.bak\n完整位置可在視窗右下角的提示上查看。"));
        panel.add(information, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(700, 460));
        JPanel wrapper = transparent(new BorderLayout());
        wrapper.add(scroll(panel), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel contentPanel() {
        JPanel panel = new RoundedPanel(Color.WHITE, 18, LINE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
        return panel;
    }

    private JPanel sectionTitle(String title, String subtitle, JLabel count) {
        JPanel panel = transparent(new BorderLayout(12, 0));
        JPanel titles = transparent(new BorderLayout(0, 5));
        titles.add(label(title, 17, INK, true), BorderLayout.NORTH);
        titles.add(label(subtitle, 11, MUTED, false), BorderLayout.SOUTH);
        panel.add(titles, BorderLayout.CENTER);
        count.setFont(font(11, false));
        count.setForeground(BLUE);
        panel.add(count, BorderLayout.EAST);
        return panel;
    }

    private JPanel guideCard(String number, String title, String description) {
        JPanel panel = contentPanel();
        panel.add(label(number + "  /  " + title, 17, BLUE, true), BorderLayout.NORTH);
        JTextArea text = helpText(description);
        text.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JPanel informationCard(String title, String subtitle, String body) {
        JPanel panel = contentPanel();
        JPanel titles = transparent(new BorderLayout(0, 9));
        titles.add(label(title, 18, INK, true), BorderLayout.NORTH);
        titles.add(label(subtitle, 12, BLUE, false), BorderLayout.SOUTH);
        panel.add(titles, BorderLayout.NORTH);
        JTextArea text = helpText(body);
        text.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JTextArea helpText(String content) {
        JTextArea text = new JTextArea(content);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(font(13, false));
        text.setForeground(MUTED);
        text.setOpaque(false);
        return text;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setPreferredSize(new Dimension(124, 42));
        combo.setFont(font(12, false));
        combo.setBackground(Color.WHITE);
        combo.setForeground(INK);
    }

    private JScrollPane scroll(Component content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        return scroll;
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void configureTable(JTable table, int[] widths) {
        table.setRowHeight(49);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(234, 240, 255));
        table.setSelectionForeground(INK);
        table.setFont(font(13, false));
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(100, 42));
        for (int i = 0; i < widths.length; i++) { table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]); }
    }

    private void watch(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { action.run(); }
            public void removeUpdate(DocumentEvent event) { action.run(); }
            public void changedUpdate(DocumentEvent event) { action.run(); }
        });
    }

    private void refreshAll() {
        int total = manager.getEquipment().size();
        int borrowed = manager.getBorrowedCount();
        totalLabel.setText(String.valueOf(total));
        availableLabel.setText(String.valueOf(total - borrowed));
        borrowedLabel.setText(String.valueOf(borrowed));
        recordCountLabel.setText(String.valueOf(manager.getRecords().size()));
        refreshEquipment();
        refreshRecords();
    }

    private void refreshEquipment() {
        String previous = selectedEquipmentId();
        equipmentModel.setRowCount(0);
        for (Equipment item : manager.searchEquipment(keywordField.getText(), (String) statusFilter.getSelectedItem())) {
            BorrowRecord loan = manager.findActiveLoan(item.getId());
            equipmentModel.addRow(new Object[] {item.getId(), item.getName(), item.getCategory(), item.getLocation(),
                loan == null ? "可借用" : "借出中", loan == null ? "—" : loan.getBorrowerName(), loan == null ? "—" : loan.getStudentId()});
        }
        for (int row = 0; row < equipmentModel.getRowCount(); row++) {
            if (equipmentModel.getValueAt(row, 0).equals(previous)) { equipmentTable.setRowSelectionInterval(row, row); break; }
        }
        equipmentCount.setText("顯示 " + equipmentModel.getRowCount() + " / " + manager.getEquipment().size() + " 件設備");
        updateButtons();
    }

    private void refreshRecords() {
        recordModel.setRowCount(0);
        List<BorrowRecord> records = new ArrayList<BorrowRecord>(manager.getRecords());
        Collections.reverse(records);
        String keyword = recordKeywordField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        String filter = (String) recordFilter.getSelectedItem();
        for (BorrowRecord record : records) {
            Equipment item = manager.findEquipment(record.getEquipmentId());
            String text = (item.getId() + " " + item.getName() + " " + record.getStudentId() + " "
                + record.getBorrowerName()).toLowerCase(java.util.Locale.ROOT);
            if (!text.contains(keyword) || ("借出中".equals(filter) && !record.isActive())
                || ("已歸還".equals(filter) && record.isActive())) { continue; }
            recordModel.addRow(new Object[] {record.getRecordId(), item.getId(), item.getName(), record.getStudentId(),
                record.getBorrowerName(), record.getBorrowedAt().format(dateFormat),
                record.isActive() ? "—" : record.getReturnedAt().format(dateFormat), record.isActive() ? "借出中" : "已歸還"});
        }
        historyCount.setText("顯示 " + recordModel.getRowCount() + " 筆紀錄");
    }

    private String selectedEquipmentId() {
        int row = equipmentTable.getSelectedRow();
        return row < 0 ? null : (String) equipmentModel.getValueAt(equipmentTable.convertRowIndexToModel(row), 0);
    }

    private void updateButtons() {
        String id = selectedEquipmentId();
        boolean borrowed = id != null && manager.findActiveLoan(id) != null;
        borrowButton.setEnabled(id != null && !borrowed);
        returnButton.setEnabled(id != null && borrowed);
        if (id == null) {
            selectedName.setText("尚未選取設備");
            selectedDetail.setText("點選設備，即可登記借出或辦理歸還。");
        } else {
            Equipment item = manager.findEquipment(id);
            BorrowRecord loan = manager.findActiveLoan(id);
            selectedName.setText(id + "  /  " + item.getName());
            selectedDetail.setText(loan == null ? "可借用  ·  " + item.getLocation()
                : "借用人：" + loan.getBorrowerName() + "（" + loan.getStudentId() + "）");
        }
    }

    private void showAddDialog() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField location = new JTextField();
        JPanel form = form(new String[] {"設備編號（例 EQ009）", "設備名稱", "分類", "保管位置"},
            new JTextField[] {id, name, category, location});
        while (JOptionPane.showConfirmDialog(this, form, "新增設備", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                manager.addEquipment(id.getText(), name.getText(), category.getText(), location.getText());
                refreshAll();
                success("已新增設備 " + id.getText().trim().toUpperCase(java.util.Locale.ROOT) + "，資料已儲存。");
                return;
            } catch (IllegalArgumentException | IOException error) { showError(error); }
        }
    }

    private void showBorrowDialog() {
        String id = selectedEquipmentId();
        if (id == null) { return; }
        JTextField student = new JTextField();
        JTextField name = new JTextField();
        JPanel form = form(new String[] {"學號（3～20 碼英文或數字，可含 -）", "借用人姓名"}, new JTextField[] {student, name});
        while (JOptionPane.showConfirmDialog(this, form, "借出 " + id + " " + manager.findEquipment(id).getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                BorrowRecord loan = manager.borrowEquipment(id, student.getText(), name.getText());
                refreshAll();
                success("借出成功：" + id + " → " + loan.getBorrowerName() + "，紀錄編號 " + loan.getRecordId() + "。");
                return;
            } catch (IllegalArgumentException | IOException error) { showError(error); }
        }
    }

    private void returnSelected() {
        String id = selectedEquipmentId();
        if (id == null) { return; }
        BorrowRecord loan = manager.findActiveLoan(id);
        if (loan == null) { return; }
        String message = "設備：" + id + " " + manager.findEquipment(id).getName() + "\n借用人："
            + loan.getBorrowerName() + "（" + loan.getStudentId() + "）\n\n確認已收到設備並辦理歸還？";
        if (JOptionPane.showConfirmDialog(this, message, "確認歸還", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) { return; }
        try {
            manager.returnEquipment(id);
            refreshAll();
            success("歸還成功：" + id + " 已恢復可借用，原借用紀錄已保留。");
        } catch (IllegalArgumentException | IOException error) { showError(error); }
    }

    private JPanel form(String[] labels, JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length * 2, 1, 0, 6));
        panel.setPreferredSize(new Dimension(410, labels.length * 72));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));
        for (int i = 0; i < labels.length; i++) {
            panel.add(label(labels[i], 12, INK, true));
            fields[i].setFont(font(14, false));
            panel.add(fields[i]);
        }
        return panel;
    }

    private void success(String message) { messageLabel.setText(message); }

    private void showError(Exception error) {
        String message = error instanceof IOException ? "存檔失敗，此次操作未完成。\n" + error.getMessage() : error.getMessage();
        JOptionPane.showMessageDialog(this, message, "請確認輸入或檔案位置", JOptionPane.WARNING_MESSAGE);
    }

    // 以下為共用的外觀元件，借還規則仍集中在 EquipmentManager。
    private static Font font(int size, boolean bold) {
        return new Font("Microsoft JhengHei", bold ? Font.BOLD : Font.PLAIN, size);
    }

    private static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, bold));
        label.setForeground(color);
        return label;
    }

    private static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static Graphics2D smooth(Graphics graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return canvas;
    }

    /** 圓角容器使用 Java2D 繪製，不依賴圖片素材。 */
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color borderColor;
        RoundedPanel(Color fill, int radius, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(fill);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D canvas = smooth(graphics);
            canvas.setColor(getBackground());
            canvas.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                canvas.setColor(borderColor);
                canvas.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            canvas.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class ActionButton extends JButton {
        private final String icon;
        private final boolean primary;
        ActionButton(String text, String icon, boolean primary) {
            super(text);
            this.icon = icon;
            this.primary = primary;
            setFont(font(12, true));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override public Dimension getPreferredSize() {
            return new Dimension(getFontMetrics(getFont()).stringWidth(getText()) + (icon == null ? 34 : 61), 42);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D canvas = smooth(graphics);
            Color fill = primary ? BLUE : Color.WHITE;
            Color text = primary ? Color.WHITE : BLUE;
            if (!isEnabled()) { fill = new Color(241, 244, 249); text = new Color(159, 169, 186); }
            else if (getModel().isPressed()) { fill = primary ? BLUE.darker() : new Color(223, 233, 255); }
            else if (getModel().isRollover()) { fill = primary ? new Color(35, 81, 198) : new Color(240, 245, 255); }
            canvas.setColor(fill);
            canvas.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (!primary && isEnabled()) {
                canvas.setColor(new Color(210, 221, 244));
                canvas.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            if (hasFocus()) {
                canvas.setColor(new Color(147, 179, 246));
                canvas.setStroke(new BasicStroke(2));
                canvas.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 10, 10);
            }
            canvas.setFont(getFont());
            FontMetrics metrics = canvas.getFontMetrics();
            int iconSpace = icon == null ? 0 : 27;
            int width = metrics.stringWidth(getText()) + iconSpace;
            int x = (getWidth() - width) / 2;
            if (icon != null) { new LineIcon(icon, text, 18).paintIcon(this, canvas, x, (getHeight() - 18) / 2); }
            canvas.setColor(text);
            canvas.drawString(getText(), x + iconSpace, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            canvas.dispose();
        }
    }

    private static class NavButton extends JButton {
        private final String icon;
        private boolean active;
        NavButton(String title, String icon) {
            super(title);
            this.icon = icon;
            setPreferredSize(new Dimension(0, 48));
            setFont(font(13, true));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D canvas = smooth(graphics);
            if (active || getModel().isRollover() || hasFocus()) {
                canvas.setColor(active ? new Color(35, 62, 112) : new Color(28, 41, 63));
                canvas.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color color = active ? new Color(182, 204, 255) : new Color(151, 170, 200);
            new LineIcon(icon, color, 19).paintIcon(this, canvas, 14, 14);
            canvas.setColor(active ? Color.WHITE : new Color(174, 189, 215));
            canvas.setFont(getFont());
            canvas.drawString(getText(), 45, 29);
            if (active) {
                canvas.setColor(new Color(143, 179, 255));
                canvas.fillOval(getWidth() - 19, 22, 5, 5);
            }
            canvas.dispose();
        }
    }

    private static class SearchField extends JTextField {
        private final String placeholder;
        SearchField(String placeholder) {
            this.placeholder = placeholder;
            setFont(font(13, false));
            setForeground(INK);
            setBackground(new Color(248, 250, 253));
            setCaretColor(BLUE);
            setPreferredSize(new Dimension(260, 42));
            setBorder(new AbstractBorder() {
                @Override public Insets getBorderInsets(Component component) { return new Insets(9, 38, 9, 12); }
                @Override public Insets getBorderInsets(Component component, Insets insets) {
                    insets.set(9, 38, 9, 12); return insets;
                }
                @Override public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
                    Graphics2D canvas = smooth(graphics);
                    canvas.setColor(component.hasFocus() ? new Color(123, 160, 239) : LINE);
                    canvas.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                    canvas.dispose();
                }
            });
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D canvas = smooth(graphics);
            new LineIcon("search", MUTED, 17).paintIcon(this, canvas, 13, (getHeight() - 17) / 2);
            if (getText().isEmpty() && !hasFocus()) {
                canvas.setFont(getFont());
                canvas.setColor(new Color(143, 155, 177));
                canvas.drawString(placeholder, 38, (getHeight() - canvas.getFontMetrics().getHeight()) / 2 + canvas.getFontMetrics().getAscent());
            }
            canvas.dispose();
        }
    }

    private static class EmptyTable extends JTable {
        private final String message;
        EmptyTable(DefaultTableModel model, String message) { super(model); this.message = message; }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getRowCount() != 0) { return; }
            Graphics2D canvas = smooth(graphics);
            java.awt.Rectangle visible = getVisibleRect();
            int center = visible.y + Math.max(80, visible.height / 2);
            new LineIcon("search", new Color(177, 190, 216), 30).paintIcon(this, canvas, visible.width / 2 - 15, center - 38);
            canvas.setFont(font(13, true));
            canvas.setColor(MUTED);
            canvas.drawString(message, (visible.width - canvas.getFontMetrics().stringWidth(message)) / 2, center + 12);
            String hint = "請調整搜尋條件，或清除篩選後再試一次。";
            canvas.setFont(font(11, false));
            canvas.drawString(hint, (visible.width - canvas.getFontMetrics().stringWidth(hint)) / 2, center + 39);
            canvas.dispose();
        }
    }

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int orientation) { return hiddenButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return hiddenButton(); }
        private JButton hiddenButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
        @Override protected void paintTrack(Graphics graphics, javax.swing.JComponent component, java.awt.Rectangle bounds) { }
        @Override protected void paintThumb(Graphics graphics, javax.swing.JComponent component, java.awt.Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) { return; }
            Graphics2D canvas = smooth(graphics);
            canvas.setColor(isThumbRollover() ? new Color(148, 170, 215) : new Color(207, 216, 233));
            canvas.fillRoundRect(bounds.x + 1, bounds.y + 1, Math.max(3, bounds.width - 2), Math.max(3, bounds.height - 2), 7, 7);
            canvas.dispose();
        }
    }

    private class RowRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBackground(selected ? table.getSelectionBackground() : row % 2 == 0 ? Color.WHITE : new Color(250, 252, 255));
            setForeground(column == 0 ? MUTED : INK);
            setFont(font(13, (table == equipmentTable && column == 1) || (table == recordTable && column == 2)));
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(238, 242, 249)),
                BorderFactory.createEmptyBorder(0, 10, 0, 8)));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setBackground(new Color(243, 246, 252));
            setForeground(new Color(111, 126, 151));
            setFont(font(12, true));
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
            return this;
        }
    }

    private class StatusRenderer extends RowRenderer {
        private String status;
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            status = String.valueOf(value);
            setText("");
            return this;
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D canvas = smooth(graphics);
            Color ink = "借出中".equals(status) ? new Color(92, 103, 178) : BLUE;
            canvas.setColor("借出中".equals(status) ? new Color(239, 239, 253) : new Color(231, 239, 255));
            int width = Math.min(76, getWidth() - 12);
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - 27) / 2;
            canvas.fillRoundRect(x, y, width, 27, 14, 14);
            canvas.setColor(ink);
            canvas.fillOval(x + 10, y + 11, 5, 5);
            canvas.setFont(font(11, true));
            canvas.drawString(status, x + 21, y + 18);
            canvas.dispose();
        }
    }

    /** 簡單線條圖示，共用同一種筆畫，放大仍然清楚。 */
    private static class LineIcon implements Icon {
        private final String type;
        private final Color color;
        private final int size;
        LineIcon(String type, Color color, int size) { this.type = type; this.color = color; this.size = size; }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D canvas = smooth(graphics);
            canvas.translate(x, y);
            canvas.scale(size / 24.0, size / 24.0);
            canvas.setColor(color);
            canvas.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if ("grid".equals(type)) {
                canvas.drawRoundRect(3, 3, 7, 7, 2, 2); canvas.drawRoundRect(14, 3, 7, 7, 2, 2);
                canvas.drawRoundRect(3, 14, 7, 7, 2, 2); canvas.drawRoundRect(14, 14, 7, 7, 2, 2);
            } else if ("box".equals(type)) {
                java.awt.geom.Path2D box = new java.awt.geom.Path2D.Double();
                box.moveTo(3, 7); box.lineTo(12, 3); box.lineTo(21, 7); box.lineTo(21, 17);
                box.lineTo(12, 21); box.lineTo(3, 17); box.closePath(); canvas.draw(box);
                canvas.drawLine(3, 7, 12, 11); canvas.drawLine(21, 7, 12, 11); canvas.drawLine(12, 11, 12, 21);
                canvas.drawLine(8, 5, 17, 9);
            } else if ("check".equals(type)) {
                canvas.drawOval(3, 3, 18, 18); canvas.drawLine(7, 12, 10, 15); canvas.drawLine(10, 15, 17, 8);
            } else if ("history".equals(type)) {
                // 回轉時鐘：保留呼叫端的顏色，線條與其他導覽圖示接近。
                canvas.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                canvas.drawArc(3, 3, 18, 18, 225, 270);
                java.awt.geom.Path2D arrow = new java.awt.geom.Path2D.Double();
                arrow.moveTo(2.6, 8.8); arrow.lineTo(3.6, 4.2); arrow.lineTo(7.8, 8.1); arrow.closePath();
                canvas.fill(arrow);
                canvas.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                canvas.drawLine(12, 4, 12, 5); canvas.drawLine(20, 12, 19, 12); canvas.drawLine(12, 20, 12, 19);
                canvas.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                canvas.drawLine(12, 8, 12, 12); canvas.drawLine(12, 12, 15, 14);
            } else if ("guide".equals(type)) {
                canvas.drawRoundRect(5, 3, 14, 18, 2, 2); canvas.drawLine(9, 8, 15, 8);
                canvas.drawLine(9, 12, 15, 12); canvas.drawLine(9, 16, 13, 16);
            } else if ("search".equals(type)) {
                canvas.drawOval(3, 3, 12, 12); canvas.drawLine(14, 14, 21, 21);
            } else if ("plus".equals(type)) {
                canvas.drawLine(12, 5, 12, 19); canvas.drawLine(5, 12, 19, 12);
            } else if ("reset".equals(type)) {
                canvas.drawArc(5, 5, 15, 15, 25, 290); canvas.drawLine(4, 4, 4, 10); canvas.drawLine(4, 10, 10, 10);
            } else {
                canvas.drawLine(5, 4, 15, 4); canvas.drawLine(5, 4, 5, 20); canvas.drawLine(5, 20, 15, 20);
                if ("in".equals(type)) {
                    canvas.drawLine(21, 12, 10, 12); canvas.drawLine(14, 8, 10, 12); canvas.drawLine(14, 16, 10, 12);
                } else {
                    canvas.drawLine(10, 12, 21, 12); canvas.drawLine(17, 8, 21, 12); canvas.drawLine(17, 16, 21, 12);
                }
            }
            canvas.dispose();
        }
    }
}

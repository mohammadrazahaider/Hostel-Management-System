package hostel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Smart Hostel Management System - Modern Dark Dashboard UI
 * - Displays students sorted strictly in ascending order by ID (1, 2, 3, 4...)
 * - Search filter targets strictly the Student ID column (Column 0)
 * - Restored branding: SMART HOSTEL / Management System
 */
public class HostelDashboard extends JFrame {

    // ------------------------------------------------------------------
    // DARK MODERN THEME PALETTE
    // ------------------------------------------------------------------
    static final Color BG            = new Color(11, 15, 25);
    static final Color CARD_BG       = new Color(17, 24, 39);
    static final Color SIDEBAR       = new Color(9, 13, 22);
    static final Color SIDE_HOVER    = new Color(24, 33, 53);
    static final Color SIDE_TEXT     = new Color(148, 163, 184);

    static final Color ACCENT        = new Color(99, 102, 241);
    static final Color ACCENT_HOVER  = new Color(129, 140, 248);
    static final Color ACCENT_GLOW   = new Color(99, 102, 241, 40);

    static final Color TEXT_PRI      = new Color(241, 245, 249);
    static final Color TEXT_SEC      = new Color(148, 163, 184);
    static final Color BORDER_C      = new Color(30, 41, 59);
    static final Color ROW_ALT       = new Color(21, 30, 48);
    static final Color TABLE_SEL     = new Color(49, 46, 129);

    static final Color SUCCESS       = new Color(34, 197, 94);
    static final Color WARN          = new Color(245, 158, 11);
    static final Color DANGER        = new Color(239, 68, 68);
    static final Color INFO          = new Color(14, 165, 233);

    static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    private static final String[] KEYS = {"dashboard", "students", "add", "rooms", "allocation"};
    private static final String[] NAV_NAMES = {"Dashboard", "Students", "Add Student", "Rooms", "Allocation"};
    private static final String[] TITLES = {"Dashboard", "Students Directory", "Student Registration", "Room Status", "Room Allocation"};
    private static final String[] SUBTITLES = {
            "Real-time overview of hostel occupancy, analytics and recent check-ins",
            "Search, filter and manage all registered student profiles by ID",
            "Enroll and assign a new student to the hostel registry",
            "Visual live occupancy and bed telemetry of all units",
            "Instant bed allocation and student check-out workflows"
    };

    // ------------------------------------------------------------------
    // STATE
    // ------------------------------------------------------------------
    private final HostelManager manager;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final NavButton[] navButtons = new NavButton[KEYS.length];

    private JLabel pageTitle, pageSubtitle;
    private Toast toast;

    private final JLabel lblStudents = new JLabel("0");
    private final JLabel lblRooms = new JLabel("0");
    private final JLabel lblOccupied = new JLabel("0");
    private final JLabel lblAvailable = new JLabel("0");

    private DefaultTableModel recentModel, fullModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTable fullTable;

    private JPanel occupancyList;
    private JPanel roomsGrid;

    private JTextField addId, addName, addCourse, addPhone;
    private JTextField allocIdField, vacateIdField;
    private JComboBox<RoomItem> roomCombo;

    private static final String[] COLUMNS = {"Student ID", "Name", "Course", "Phone", "Room Status"};

    // ------------------------------------------------------------------
    // CONSTRUCTOR
    // ------------------------------------------------------------------
    public HostelDashboard() {
        manager = new HostelManager();

        for (Student s : FileManager.loadStudents()) {
            if (manager.addStudent(s) && s.getRoomNumber() != 0) {
                Room room = manager.getRoom(s.getRoomNumber());
                if (room != null) {
                    room.allocateBed();
                }
            }
        }

        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_PRI);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));

        setTitle("Smart Hostel Management System - Control Panel");
        setSize(1320, 820);
        setMinimumSize(new Dimension(1080, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);

        refreshAll();
        navigate(0);
        setVisible(true);
    }

    // ------------------------------------------------------------------
    // SIDEBAR
    // ------------------------------------------------------------------
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(SIDEBAR);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(250, 0));
        side.setBorder(new EmptyBorder(30, 18, 24, 18));

        JLabel brand = new JLabel("SMART HOSTEL");
        brand.setFont(font(Font.BOLD, 22));
        brand.setForeground(TEXT_PRI);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 10, 0, 0));

        JLabel sub = new JLabel("Management System");
        sub.setFont(font(Font.PLAIN, 12));
        sub.setForeground(TEXT_SEC);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 10, 0, 0));

        JLabel menu = new JLabel("NAVIGATION");
        menu.setFont(font(Font.BOLD, 11));
        menu.setForeground(new Color(71, 85, 105));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.setBorder(new EmptyBorder(0, 12, 0, 0));

        side.add(brand);
        side.add(sub);
        side.add(Box.createVerticalStrut(36));
        side.add(menu);
        side.add(Box.createVerticalStrut(10));

        for (int i = 0; i < KEYS.length; i++) {
            final int index = i;
            navButtons[i] = new NavButton(NAV_NAMES[i]);
            navButtons[i].addActionListener(e -> navigate(index));
            side.add(navButtons[i]);
            side.add(Box.createVerticalStrut(8));
        }

        side.add(Box.createVerticalGlue());

        NavButton exit = new NavButton("Sign Out / Exit");
        exit.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to close the application?", "Exit Confirmation",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r == JOptionPane.YES_OPTION) System.exit(0);
        });
        side.add(exit);

        JLabel version = new JLabel("v2.4 Dark Edition");
        version.setFont(font(Font.PLAIN, 11));
        version.setForeground(new Color(71, 85, 105));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        version.setBorder(new EmptyBorder(16, 12, 0, 0));
        side.add(version);

        return side;
    }

    private void navigate(int index) {
        cardLayout.show(pages, KEYS[index]);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setActive(i == index);
        }
        pageTitle.setText(TITLES[index]);
        pageSubtitle.setText(SUBTITLES[index]);
    }

    // ------------------------------------------------------------------
    // MAIN AREA
    // ------------------------------------------------------------------
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 24));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(26, 32, 26, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(font(Font.BOLD, 28));
        pageTitle.setForeground(TEXT_PRI);
        pageSubtitle = new JLabel(" ");
        pageSubtitle.setFont(font(Font.PLAIN, 14));
        pageSubtitle.setForeground(TEXT_SEC);
        titles.add(pageTitle);
        titles.add(pageSubtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        right.setOpaque(false);
        toast = new Toast();
        JLabel date = new JLabel(new SimpleDateFormat("EEEE, dd MMM yyyy").format(new Date()));
        date.setFont(font(Font.BOLD, 13));
        date.setForeground(ACCENT_HOVER);
        right.add(toast);
        right.add(date);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        pages.setOpaque(false);
        pages.add(buildDashboardPage(), KEYS[0]);
        pages.add(buildStudentsPage(), KEYS[1]);
        pages.add(buildAddPage(), KEYS[2]);
        pages.add(buildRoomsPage(), KEYS[3]);
        pages.add(buildAllocationPage(), KEYS[4]);

        main.add(header, BorderLayout.NORTH);
        main.add(pages, BorderLayout.CENTER);
        return main;
    }

    // ------------------------------------------------------------------
    // DASHBOARD PAGE
    // ------------------------------------------------------------------
    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 18, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total Students", lblStudents, ACCENT, "ST"));
        stats.add(statCard("Total Rooms", lblRooms, INFO, "RM"));
        stats.add(statCard("Occupied Beds", lblOccupied, WARN, "OC"));
        stats.add(statCard("Available Beds", lblAvailable, SUCCESS, "AV"));

        recentModel = readOnlyModel();
        JTable recentTable = styledTable(recentModel);
        DarkPanel tableCard = new DarkPanel(new BorderLayout(0, 14), CARD_BG, 16);
        tableCard.setBorder(new EmptyBorder(22, 22, 22, 22));
        tableCard.add(sectionTitle("Active Registry (Ascending ID)"), BorderLayout.NORTH);
        tableCard.add(tableScroll(recentTable), BorderLayout.CENTER);

        occupancyList = new JPanel();
        occupancyList.setLayout(new BoxLayout(occupancyList, BoxLayout.Y_AXIS));
        occupancyList.setOpaque(false);

        DarkPanel occCard = new DarkPanel(new BorderLayout(0, 14), CARD_BG, 16);
        occCard.setBorder(new EmptyBorder(22, 22, 22, 22));
        occCard.setPreferredSize(new Dimension(360, 0));
        occCard.add(sectionTitle("Room Occupancy Telemetry"), BorderLayout.NORTH);
        occCard.add(tableScrollWithoutBorder(occupancyList), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(20, 0));
        center.setOpaque(false);
        center.add(tableCard, BorderLayout.CENTER);
        center.add(occCard, BorderLayout.EAST);

        page.add(stats, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private DarkPanel statCard(String title, JLabel value, Color accent, String glyph) {
        DarkPanel card = new DarkPanel(new BorderLayout(16, 0), CARD_BG, 16);
        card.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(font(Font.PLAIN, 13));
        t.setForeground(TEXT_SEC);
        value.setFont(font(Font.BOLD, 30));
        value.setForeground(TEXT_PRI);
        text.add(t);
        text.add(value);

        card.add(new IconBadge(glyph, accent), BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------------
    // STUDENTS PAGE
    // ------------------------------------------------------------------
    private JPanel buildStudentsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);

        DarkPanel card = new DarkPanel(new BorderLayout(0, 18), CARD_BG, 16);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel toolbar = new JPanel(new BorderLayout(14, 0));
        toolbar.setOpaque(false);

        SearchField search = new SearchField("Search by Student ID only...");
        search.setPreferredSize(new Dimension(420, 42));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        ModernButton add = new ModernButton("+ Add Student", ACCENT, TEXT_PRI);
        ModernButton del = new ModernButton("Delete Record", DANGER, TEXT_PRI);
        add.addActionListener(e -> navigate(2));
        del.addActionListener(e -> deleteSelectedStudent());
        actions.add(add);
        actions.add(del);

        toolbar.add(search, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        fullModel = readOnlyModel();
        fullTable = styledTable(fullModel);
        sorter = new TableRowSorter<>(fullModel);
        fullTable.setRowSorter(sorter);

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterById(search.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterById(search.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterById(search.getText()); }
        });

        card.add(toolbar, BorderLayout.NORTH);
        card.add(tableScroll(fullTable), BorderLayout.CENTER);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private void filterById(String text) {
        text = text.trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 0));
        }
    }

    private void deleteSelectedStudent() {
        int viewRow = fullTable.getSelectedRow();
        if (viewRow < 0) {
            toast.display("Select a student from the table first", WARN);
            return;
        }
        int modelRow = fullTable.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(String.valueOf(fullModel.getValueAt(modelRow, 0)));
        String name = String.valueOf(fullModel.getValueAt(modelRow, 1));

        int r = JOptionPane.showConfirmDialog(this,
                "Delete student " + name + " (ID: " + id + ")?\nThis will also vacate any assigned room.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        if (manager.deleteStudent(id)) {
            FileManager.saveStudents(manager.getStudents());
            refreshAll();
            toast.display("Record deleted successfully", SUCCESS);
        } else {
            toast.display("Student ID not found", DANGER);
        }
    }

    // ------------------------------------------------------------------
    // ADD STUDENT PAGE
    // ------------------------------------------------------------------
    private JPanel buildAddPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);

        addId = field();
        addName = field();
        addCourse = field();
        addPhone = field();

        DarkPanel card = new DarkPanel(new BorderLayout(0, 24), CARD_BG, 16);
        card.setBorder(new EmptyBorder(28, 30, 30, 30));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(sectionTitle("Register New Student"));
        JLabel hint = new JLabel("Students are automatically indexed in ascending order by their numeric ID.");
        hint.setFont(font(Font.PLAIN, 13));
        hint.setForeground(TEXT_SEC);
        heading.add(hint);

        JPanel form = new JPanel(new GridLayout(2, 2, 28, 22));
        form.setOpaque(false);
        form.add(labeled("Student ID (Unique Number)", addId));
        form.add(labeled("Full Name", addName));
        form.add(labeled("Course / Branch", addCourse));
        form.add(labeled("Phone Number (10 Digits)", addPhone));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        ModernButton register = new ModernButton("Save Student", ACCENT, TEXT_PRI);
        ModernButton clear = new ModernButton("Reset Fields", SIDE_HOVER, TEXT_SEC);
        register.addActionListener(e -> registerStudent());
        clear.addActionListener(e -> clearAddForm());
        buttons.add(register);
        buttons.add(clear);

        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        page.add(card, BorderLayout.NORTH);
        return page;
    }

    private void registerStudent() {
        String idText = addId.getText().trim();
        String name = addName.getText().trim();
        String course = addCourse.getText().trim();
        String phone = addPhone.getText().trim();

        if (idText.isEmpty() || name.isEmpty() || course.isEmpty() || phone.isEmpty()) {
            toast.display("All input fields are required", DANGER);
            return;
        }

        int studentId;
        try {
            studentId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            toast.display("Student ID must be a numeric value", DANGER);
            return;
        }

        if (!phone.matches("\\d{10}")) {
            toast.display("Phone number must be exactly 10 digits", DANGER);
            return;
        }

        Student s = new Student(studentId, name, course, phone, 0);

        if (manager.addStudent(s)) {
            FileManager.saveStudents(manager.getStudents());
            refreshAll();
            clearAddForm();
            toast.display("Student #" + studentId + " registered successfully", SUCCESS);
        } else {
            toast.display("Student with ID " + studentId + " already exists", DANGER);
        }
    }

    private void clearAddForm() {
        addId.setText("");
        addName.setText("");
        addCourse.setText("");
        addPhone.setText("");
        addId.requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // ROOMS PAGE
    // ------------------------------------------------------------------
    private JPanel buildRoomsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);

        roomsGrid = new JPanel(new GridLayout(0, 3, 20, 20));
        roomsGrid.setOpaque(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(roomsGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private void rebuildRoomCards() {
        roomsGrid.removeAll();

        for (Room r : manager.getRooms()) {
            int cap = r.getCapacity();
            int occ = r.getOccupied();
            int free = r.getAvailableBeds();
            boolean full = free <= 0;

            DarkPanel card = new DarkPanel(new BorderLayout(0, 16), CARD_BG, 16);
            card.setBorder(new EmptyBorder(22, 24, 24, 24));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel name = new JLabel("Room " + r.getRoomNumber());
            name.setFont(font(Font.BOLD, 18));
            name.setForeground(TEXT_PRI);
            top.add(name, BorderLayout.WEST);
            top.add(new Chip(full ? "OCCUPIED" : "AVAILABLE", full ? DANGER : SUCCESS), BorderLayout.EAST);

            JPanel middle = new JPanel(new GridLayout(2, 1, 0, 0));
            middle.setOpaque(false);
            JLabel big = new JLabel(occ + " / " + cap);
            big.setFont(font(Font.BOLD, 32));
            big.setForeground(ACCENT_HOVER);
            JLabel cap2 = new JLabel("Beds currently taken");
            cap2.setFont(font(Font.PLAIN, 13));
            cap2.setForeground(TEXT_SEC);
            middle.add(big);
            middle.add(cap2);

            JPanel bottom = new JPanel(new BorderLayout(0, 10));
            bottom.setOpaque(false);
            bottom.add(new OccupancyBar(cap == 0 ? 0 : (double) occ / cap), BorderLayout.NORTH);
            JLabel avail = new JLabel(free + (free == 1 ? " bed available" : " beds available"));
            avail.setFont(font(Font.PLAIN, 13));
            avail.setForeground(TEXT_SEC);
            bottom.add(avail, BorderLayout.CENTER);

            card.add(top, BorderLayout.NORTH);
            card.add(middle, BorderLayout.CENTER);
            card.add(bottom, BorderLayout.SOUTH);
            roomsGrid.add(card);
        }

        roomsGrid.revalidate();
        roomsGrid.repaint();
    }

    // ------------------------------------------------------------------
    // ALLOCATION PAGE
    // ------------------------------------------------------------------
    private JPanel buildAllocationPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);

        allocIdField = field();
        vacateIdField = field();

        roomCombo = new JComboBox<>();
        roomCombo.setFont(font(Font.PLAIN, 14));
        roomCombo.setBackground(new Color(24, 33, 53));
        roomCombo.setForeground(TEXT_PRI);
        roomCombo.setBorder(fieldBorder(false));
        roomCombo.setPreferredSize(new Dimension(220, 42));
        roomCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        DarkPanel allocCard = new DarkPanel(new BorderLayout(0, 20), CARD_BG, 16);
        allocCard.setBorder(new EmptyBorder(26, 28, 28, 28));
        allocCard.add(cardHeading("Assign Bed Space", "Allocate an available hostel bed to an active student ID."),
                BorderLayout.NORTH);

        JPanel allocForm = new JPanel();
        allocForm.setLayout(new BoxLayout(allocForm, BoxLayout.Y_AXIS));
        allocForm.setOpaque(false);
        allocForm.add(labeled("Student ID", allocIdField));
        allocForm.add(Box.createVerticalStrut(16));
        allocForm.add(labeled("Choose Available Unit", roomCombo));
        allocForm.add(Box.createVerticalStrut(24));
        ModernButton allocBtn = new ModernButton("Confirm Allocation", ACCENT, TEXT_PRI);
        allocBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        allocBtn.addActionListener(e -> doAllocate());
        allocForm.add(allocBtn);
        allocCard.add(allocForm, BorderLayout.CENTER);

        DarkPanel vacCard = new DarkPanel(new BorderLayout(0, 20), CARD_BG, 16);
        vacCard.setBorder(new EmptyBorder(26, 28, 28, 28));
        vacCard.add(cardHeading("Vacate & De-allocate", "Discharge a student and release their allocated bed."),
                BorderLayout.NORTH);

        JPanel vacForm = new JPanel();
        vacForm.setLayout(new BoxLayout(vacForm, BoxLayout.Y_AXIS));
        vacForm.setOpaque(false);
        vacForm.add(labeled("Student ID to Check Out", vacateIdField));
        vacForm.add(Box.createVerticalStrut(24));
        ModernButton vacBtn = new ModernButton("Vacate Room", DANGER, TEXT_PRI);
        vacBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        vacBtn.addActionListener(e -> doVacate());
        vacForm.add(vacBtn);
        vacCard.add(vacForm, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(1, 2, 24, 0));
        grid.setOpaque(false);
        grid.add(allocCard);
        grid.add(vacCard);

        page.add(grid, BorderLayout.NORTH);
        return page;
    }

    private JPanel cardHeading(String title, String desc) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setOpaque(false);
        p.add(sectionTitle(title));
        JLabel d = new JLabel(desc);
        d.setFont(font(Font.PLAIN, 13));
        d.setForeground(TEXT_SEC);
        p.add(d);
        return p;
    }

    private void doAllocate() {
        String idText = allocIdField.getText().trim();
        RoomItem item = (RoomItem) roomCombo.getSelectedItem();

        if (idText.isEmpty() || item == null) {
            toast.display("Enter Student ID and select a room", DANGER);
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (manager.allocateRoom(id, item.number)) {
                FileManager.saveStudents(manager.getStudents());
                refreshAll();
                allocIdField.setText("");
                toast.display("Room " + item.number + " allocated to Student #" + id, SUCCESS);
            } else {
                toast.display("Allocation failed: Verify ID & room vacancy", DANGER);
            }
        } catch (NumberFormatException ex) {
            toast.display("Student ID must be a number", DANGER);
        }
    }

    private void doVacate() {
        String idText = vacateIdField.getText().trim();
        if (idText.isEmpty()) {
            toast.display("Enter Student ID to vacate", DANGER);
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (manager.vacateRoom(id)) {
                FileManager.saveStudents(manager.getStudents());
                refreshAll();
                vacateIdField.setText("");
                toast.display("Room vacated successfully for Student #" + id, SUCCESS);
            } else {
                toast.display("Unable to vacate: Student not allocated or ID missing", DANGER);
            }
        } catch (NumberFormatException ex) {
            toast.display("Student ID must be a number", DANGER);
        }
    }

    private void refreshRoomCombo() {
        RoomItem prev = (RoomItem) roomCombo.getSelectedItem();
        RoomItem keep = null;
        roomCombo.removeAllItems();

        for (Room r : manager.getRooms()) {
            RoomItem item = new RoomItem(r.getRoomNumber(),
                    "Room " + r.getRoomNumber() + "  —  " + r.getAvailableBeds() + " bed(s) free");
            roomCombo.addItem(item);
            if (prev != null && prev.number == item.number) keep = item;
        }
        if (keep != null) roomCombo.setSelectedItem(keep);
    }

    // ------------------------------------------------------------------
    // REFRESH EVERYTHING (WITH ASCENDING ID SORTING)
    // ------------------------------------------------------------------
    private void refreshAll() {
        int students = manager.getStudents().size();
        int rooms = manager.getRooms().size();
        int capacity = 0;
        int available = 0;

        for (Room r : manager.getRooms()) {
            capacity += r.getCapacity();
            available += r.getAvailableBeds();
        }

        lblStudents.setText(String.valueOf(students));
        lblRooms.setText(String.valueOf(rooms));
        lblOccupied.setText(String.valueOf(capacity - available));
        lblAvailable.setText(String.valueOf(available));

        fullModel.setRowCount(0);
        recentModel.setRowCount(0);

        ArrayList<Student> sortedList = new ArrayList<>(manager.getStudents());
        sortedList.sort(Comparator.comparingInt(Student::getId));

        for (Student s : sortedList) {
            fullModel.addRow(rowOf(s));
        }

        int limit = Math.min(8, sortedList.size());
        for (int i = 0; i < limit; i++) {
            recentModel.addRow(rowOf(sortedList.get(i)));
        }

        occupancyList.removeAll();
        for (Room r : manager.getRooms()) {
            int cap = r.getCapacity();
            int occ = r.getOccupied();

            JPanel row = new JPanel(new BorderLayout(0, 8));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            JLabel l = new JLabel("Room " + r.getRoomNumber());
            l.setFont(font(Font.BOLD, 13));
            l.setForeground(TEXT_PRI);
            JLabel c = new JLabel(occ + " / " + cap + " beds");
            c.setFont(font(Font.PLAIN, 12));
            c.setForeground(TEXT_SEC);
            head.add(l, BorderLayout.WEST);
            head.add(c, BorderLayout.EAST);

            row.add(head, BorderLayout.CENTER);
            row.add(new OccupancyBar(cap == 0 ? 0 : (double) occ / cap), BorderLayout.SOUTH);

            occupancyList.add(row);
            occupancyList.add(Box.createVerticalStrut(14));
        }
        occupancyList.revalidate();
        occupancyList.repaint();

        rebuildRoomCards();
        refreshRoomCombo();
    }

    private Object[] rowOf(Student s) {
        return new Object[]{
                s.getId(),
                s.getName(),
                s.getCourse(),
                s.getPhone(),
                s.getRoomNumber() == 0 ? "Not Allocated" : "Room " + s.getRoomNumber()
        };
    }

    // ------------------------------------------------------------------
    // UI HELPERS
    // ------------------------------------------------------------------
    private DefaultTableModel readOnlyModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(44);
        t.setFont(font(Font.PLAIN, 14));
        t.setForeground(TEXT_PRI);
        t.setBackground(CARD_BG);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(TABLE_SEL);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 42));
        h.setDefaultRenderer(new HeaderRenderer());

        t.setDefaultRenderer(Object.class, new RowRenderer());
        return t;
    }

    private JScrollPane tableScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(BORDER_C, 1, true));
        sp.getViewport().setBackground(CARD_BG);
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JScrollPane tableScrollWithoutBorder(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 17));
        l.setForeground(TEXT_PRI);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEXT_PRI);
        f.setBackground(new Color(24, 33, 53));
        f.setCaretColor(ACCENT_HOVER);
        f.setBorder(fieldBorder(false));
        f.setPreferredSize(new Dimension(220, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }
            @Override
            public void focusLost(FocusEvent e) { f.setBorder(fieldBorder(false)); }
        });
        return f;
    }

    private static Border fieldBorder(boolean focus) {
        return focus
                ? new CompoundBorder(new LineBorder(ACCENT, 2, true), new EmptyBorder(8, 12, 8, 12))
                : new CompoundBorder(new LineBorder(BORDER_C, 1, true), new EmptyBorder(9, 13, 9, 13));
    }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(font(Font.BOLD, 13));
        l.setForeground(TEXT_SEC);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(l);
        p.add(Box.createVerticalStrut(8));
        p.add(comp);
        return p;
    }

    // ------------------------------------------------------------------
    // CUSTOM VISUAL COMPONENTS
    // ------------------------------------------------------------------
    static void aa(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static class DarkPanel extends JPanel {
        private final int arc;

        DarkPanel(LayoutManager lm, Color bg, int arc) {
            super(lm);
            this.arc = arc;
            setBackground(bg);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight();

            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

            g2.setColor(BORDER_C);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class ModernButton extends JButton {
        private final Color base;
        private boolean over;

        ModernButton(String text, Color base, Color fg) {
            super(text);
            this.base = base;
            setForeground(fg);
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(11, 22, 11, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            Color fill = over ? base.brighter() : base;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class NavButton extends JButton {
        private boolean active, over;

        NavButton(String text) {
            super(text);
            setFont(font(Font.BOLD, 13));
            setForeground(SIDE_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 20, 0, 10));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(210, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        void setActive(boolean a) {
            active = a;
            setForeground(a ? Color.WHITE : SIDE_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            if (active) {
                g2.setColor(ACCENT_GLOW);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(ACCENT_HOVER);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (over) {
                g2.setColor(SIDE_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class SearchField extends JTextField {
        private final String hint;

        SearchField(String hint) {
            this.hint = hint;
            setFont(font(Font.PLAIN, 14));
            setForeground(TEXT_PRI);
            setBackground(new Color(24, 33, 53));
            setCaretColor(ACCENT_HOVER);
            setBorder(fieldBorder(false));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) { setBorder(fieldBorder(true)); }
                @Override
                public void focusLost(FocusEvent e) { setBorder(fieldBorder(false)); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setColor(new Color(100, 116, 139));
                g2.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    static class IconBadge extends JComponent {
        private final String glyph;
        private final Color color;

        IconBadge(String glyph, Color color) {
            this.glyph = glyph;
            this.color = color;
            setPreferredSize(new Dimension(50, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int s = 46;
            int y = (getHeight() - s) / 2;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
            g2.fillRoundRect(0, y, s, s, 12, 12);
            g2.setColor(color);
            g2.setFont(font(Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(glyph, (s - fm.stringWidth(glyph)) / 2, y + (s - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    static class OccupancyBar extends JComponent {
        private final double ratio;

        OccupancyBar(double ratio) {
            this.ratio = Math.max(0, Math.min(1, ratio));
            setPreferredSize(new Dimension(100, 8));
            setMinimumSize(new Dimension(20, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int h = 8;
            g2.setColor(new Color(30, 41, 59));
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            Color c = ratio < 0.6 ? SUCCESS : (ratio < 1.0 ? WARN : DANGER);
            g2.setColor(c);
            int w = (int) Math.round(getWidth() * ratio);
            if (w > 0) g2.fillRoundRect(0, 0, Math.max(w, h), h, h, h);
            g2.dispose();
        }
    }

    static class Chip extends JLabel {
        private final Color color;

        Chip(String text, Color color) {
            super(text);
            this.color = color;
            setFont(font(Font.BOLD, 10));
            setForeground(color);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class Toast extends JLabel {
        private Color bg = SUCCESS;
        private final javax.swing.Timer timer;

        Toast() {
            setFont(font(Font.BOLD, 12));
            setForeground(Color.WHITE);
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setOpaque(false);
            setVisible(false);
            timer = new javax.swing.Timer(3500, e -> {
                setVisible(false);
                if (getParent() != null) getParent().revalidate();
            });
            timer.setRepeats(false);
        }

        void display(String message, Color color) {
            bg = color;
            setText(message);
            setVisible(true);
            if (getParent() != null) getParent().revalidate();
            repaint();
            timer.restart();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoomItem {
        final int number;
        final String label;

        RoomItem(int number, String label) {
            this.number = number;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(51, 65, 85);
            this.trackColor = BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
        @Override
        protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }

        private JButton createZeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // TABLE RENDERERS
    // ------------------------------------------------------------------
    static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean selected, boolean focus, int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(
                    table, value == null ? "" : value.toString().toUpperCase(), false, false, row, column);
            l.setBackground(new Color(24, 33, 53));
            l.setForeground(TEXT_SEC);
            l.setFont(font(Font.BOLD, 11));
            l.setHorizontalAlignment(SwingConstants.LEFT);
            l.setOpaque(true);
            l.setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, BORDER_C),
                    new EmptyBorder(0, 16, 0, 16)));
            return l;
        }
    }

    static class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean selected, boolean focus, int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, false, row, column);
            l.setBorder(new EmptyBorder(0, 16, 0, 16));
            l.setFont(font(Font.PLAIN, 13));
            l.setBackground(selected ? TABLE_SEL : (row % 2 == 0 ? CARD_BG : ROW_ALT));
            l.setForeground(TEXT_PRI);

            if (column == 4) {
                boolean none = "Not Allocated".equals(String.valueOf(value));
                l.setForeground(none ? TEXT_SEC : SUCCESS);
                l.setFont(font(none ? Font.ITALIC : Font.BOLD, 13));
            }
            return l;
        }
    }
}
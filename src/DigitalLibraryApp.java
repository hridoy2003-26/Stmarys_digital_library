import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;

public class DigitalLibraryApp extends JFrame {

    private static final Color NAVY = new Color(22, 53, 92);
    private static final Color BLUE = new Color(32, 92, 160);
    private static final Color GOLD = new Color(246, 190, 0);
    private static final Color BG = new Color(245, 248, 252);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color RED = new Color(190, 45, 55);

    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    private final LibraryRepository repository = new LibraryRepository();

    private final DefaultTableModel booksModel =
            new DefaultTableModel(new String[]{"ID", "Title", "Author", "Category", "Status"}, 0);

    private final DefaultTableModel membersModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Email", "Type"}, 0);

    private final DefaultTableModel borrowModel =
            new DefaultTableModel(new String[]{"Record ID", "Book ID", "Member ID", "Borrow Date", "Due Date", "Status"}, 0);

    private final JTable booksTable = new JTable(booksModel);
    private final JTable membersTable = new JTable(membersModel);
    private final JTable borrowTable = new JTable(borrowModel);

    private final JTextField bookId = new JTextField();
    private final JTextField title = new JTextField();
    private final JTextField author = new JTextField();
    private final JTextField category = new JTextField();
    private final JTextField bookSearch = new JTextField();

    private final JComboBox<String> bookStatus =
            new JComboBox<>(new String[]{"Available", "Borrowed"});

    private final JTextField memberId = new JTextField();
    private final JTextField memberName = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField memberSearch = new JTextField();

    private final JComboBox<String> memberType =
            new JComboBox<>(new String[]{"Student", "Staff", "External"});

    private final JTextField recordId = new JTextField();
    private final JTextField borrowBookId = new JTextField();
    private final JTextField borrowMemberId = new JTextField();
    private final JTextField borrowDate = new JTextField();
    private final JTextField dueDate = new JTextField();
    private final JTextField borrowSearch = new JTextField();
    private final JTextField fromDate = new JTextField();
    private final JTextField toDate = new JTextField();

    private final JComboBox<String> returnStatus =
            new JComboBox<>(new String[]{"Borrowed", "Returned", "Overdue"});

    private JLabel booksCountLabel;
    private JLabel membersCountLabel;
    private JLabel borrowCountLabel;

    public DigitalLibraryApp() {
        super("St Mary's Digital Library System");

        applyLookAndFeel();

        if (!showLoginDialog()) {
            System.exit(0);
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        styleTable(booksTable);
        styleTable(membersTable);
        styleTable(borrowTable);

        setContentPane(createMainPanel());
        refreshAll();
    }

    private boolean showLoginDialog() {
    final boolean[] success = {false};

    JDialog dialog = new JDialog((Frame) null, "Login - St Mary's Digital Library", true);
    dialog.setSize(950, 600);
    dialog.setLocationRelativeTo(null);
    dialog.setResizable(false);

    JPanel root = new JPanel(new GridLayout(1, 2));
    root.setBackground(Color.WHITE);

    // =====================================================
    // LEFT SIDE: LOGO + UNIVERSITY INFORMATION
    // =====================================================
    JPanel leftPanel = new JPanel(new GridBagLayout());
    leftPanel.setBackground(NAVY);
    leftPanel.setBorder(new EmptyBorder(40, 35, 40, 35));

    GridBagConstraints left = new GridBagConstraints();
    left.gridx = 0;
    left.fill = GridBagConstraints.HORIZONTAL;
    left.insets = new Insets(10, 0, 10, 0);

    JLabel logo = createLoginLogo(210);
    left.gridy = 0;
    left.anchor = GridBagConstraints.CENTER;
    leftPanel.add(logo, left);

    JLabel university = new JLabel("St Mary's University");
    university.setForeground(Color.WHITE);
    university.setFont(new Font("Segoe UI", Font.BOLD, 32));
    university.setHorizontalAlignment(SwingConstants.CENTER);

    left.gridy = 1;
    left.insets = new Insets(24, 0, 5, 0);
    leftPanel.add(university, left);

    JLabel location = new JLabel("Twickenham, London");
    location.setForeground(new Color(220, 230, 245));
    location.setFont(new Font("Segoe UI", Font.PLAIN, 18));
    location.setHorizontalAlignment(SwingConstants.CENTER);

    left.gridy = 2;
    left.insets = new Insets(2, 0, 18, 0);
    leftPanel.add(location, left);

    JLabel systemTitle = new JLabel("Digital Library System");
    systemTitle.setForeground(GOLD);
    systemTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
    systemTitle.setHorizontalAlignment(SwingConstants.CENTER);

    left.gridy = 3;
    left.insets = new Insets(22, 0, 8, 0);
    leftPanel.add(systemTitle, left);

    JTextArea description = new JTextArea(
            "A secure desktop application for managing books, members, borrowing records and library data."
    );
    description.setWrapStyleWord(true);
    description.setLineWrap(true);
    description.setEditable(false);
    description.setOpaque(false);
    description.setForeground(new Color(230, 238, 250));
    description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    description.setHighlighter(null);

    left.gridy = 4;
    left.insets = new Insets(8, 20, 8, 20);
    leftPanel.add(description, left);

    // =====================================================
    // RIGHT SIDE: LOGIN FORM
    // =====================================================
    JPanel rightPanel = new JPanel(new GridBagLayout());
    rightPanel.setBackground(Color.WHITE);
    rightPanel.setBorder(new EmptyBorder(55, 60, 55, 60));

    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.weightx = 1;

    JLabel loginTitle = new JLabel("Staff Login");
    loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
    loginTitle.setForeground(NAVY);

    c.gridy = 0;
    c.insets = new Insets(0, 0, 5, 0);
    rightPanel.add(loginTitle, c);

    JLabel loginSubtitle = new JLabel("Sign in to access the library dashboard");
    loginSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    loginSubtitle.setForeground(MUTED);

    c.gridy = 1;
    c.insets = new Insets(0, 0, 30, 0);
    rightPanel.add(loginSubtitle, c);

    JLabel demo = new JLabel("Demo login: admin / admin123");
    demo.setFont(new Font("Segoe UI", Font.BOLD, 14));
    demo.setForeground(BLUE);

    c.gridy = 2;
    c.insets = new Insets(0, 0, 20, 0);
    rightPanel.add(demo, c);

    JTextField username = new JTextField();
    JPasswordField password = new JPasswordField();

    styleLoginField(username);
    styleLoginField(password);
    password.setEchoChar('•');

    JLabel usernameLabel = label("Username");
    c.gridy = 3;
    c.insets = new Insets(6, 0, 6, 0);
    rightPanel.add(usernameLabel, c);

    c.gridy = 4;
    c.insets = new Insets(0, 0, 18, 0);
    rightPanel.add(username, c);

    JLabel passwordLabel = label("Password");
    c.gridy = 5;
    c.insets = new Insets(6, 0, 6, 0);
    rightPanel.add(passwordLabel, c);

    c.gridy = 6;
    c.insets = new Insets(0, 0, 8, 0);
    rightPanel.add(password, c);

    JCheckBox showPassword = new JCheckBox("Show password");
    showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    showPassword.setBackground(Color.WHITE);
    showPassword.setForeground(TEXT);
    showPassword.setFocusPainted(false);

    showPassword.addActionListener(e -> {
        if (showPassword.isSelected()) {
            password.setEchoChar((char) 0);
        } else {
            password.setEchoChar('•');
        }
    });

    c.gridy = 7;
    c.insets = new Insets(0, 0, 28, 0);
    rightPanel.add(showPassword, c);

    JButton loginButton = loginMainButton("Login");
    JButton cancelButton = secondaryButton("Cancel");

    JPanel buttons = new JPanel(new GridLayout(1, 2, 14, 14));
    buttons.setOpaque(false);
    buttons.add(cancelButton);
    buttons.add(loginButton);

    c.gridy = 8;
    c.insets = new Insets(0, 0, 20, 0);
    rightPanel.add(buttons, c);

    JLabel note = new JLabel("Only authorised staff can access this system.");
    note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    note.setForeground(MUTED);
    note.setHorizontalAlignment(SwingConstants.CENTER);

    c.gridy = 9;
    c.insets = new Insets(8, 0, 0, 0);
    rightPanel.add(note, c);

    loginButton.addActionListener(e -> {
        String u = username.getText().trim();
        String p = new String(password.getPassword());

        if (u.equals("admin") && p.equals("admin123")) {
            success[0] = true;
            dialog.dispose();
        } else {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Wrong username or password.\nTry: admin / admin123",
                    "Login failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    });

    cancelButton.addActionListener(e -> dialog.dispose());
    password.addActionListener(e -> loginButton.doClick());

    root.add(leftPanel);
    root.add(rightPanel);

    dialog.setContentPane(root);
    dialog.setVisible(true);

    return success[0];
}

private JPanel createMainPanel() {
    JTabbedPane tabs = new JTabbedPane();
    tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

    tabs.add("Dashboard", dashboardPanel());
    tabs.add("Books", recordsPanel(booksTable, bookForm(), bookButtons(), bookSearch, () -> loadBooks(bookSearch.getText())));
    tabs.add("Members", recordsPanel(membersTable, memberForm(), memberButtons(), memberSearch, () -> loadMembers(memberSearch.getText())));
    tabs.add("Borrowing", borrowingPanel());

    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(BG);

    JPanel header = new JPanel(new BorderLayout(15, 10));
    header.setBackground(NAVY);
    header.setBorder(new EmptyBorder(18, 24, 18, 24));

    JLabel logo = createLogo(64);
    header.add(logo, BorderLayout.WEST);

    JLabel heading = new JLabel("St Mary's Digital Library System");
    heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
    heading.setForeground(Color.WHITE);

    JLabel subtitle = new JLabel("Library Management Dashboard");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitle.setForeground(new Color(220, 230, 245));

    JPanel titleBox = new JPanel(new GridLayout(2, 1));
    titleBox.setOpaque(false);
    titleBox.add(heading);
    titleBox.add(subtitle);

    header.add(titleBox, BorderLayout.CENTER);

    root.add(header, BorderLayout.NORTH);
    root.add(tabs, BorderLayout.CENTER);

    return root;
}

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 18));
        cards.setOpaque(false);

        booksCountLabel = new JLabel("0");
        membersCountLabel = new JLabel("0");
        borrowCountLabel = new JLabel("0");

        cards.add(dashboardCard("Books", booksCountLabel, "Total library books"));
        cards.add(dashboardCard("Members", membersCountLabel, "Registered members"));
        cards.add(dashboardCard("Borrow Records", borrowCountLabel, "Borrowing history"));

        JTextArea info = new JTextArea(
                "Welcome to St Mary's Digital Library System.\n\n" +
                "Use this application to manage books, members, borrowing records, returns, search filters, and overdue records.\n" +
                "The data is stored in SQLite database and displayed through a Java Swing interface."
        );
        info.setEditable(false);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setOpaque(false);
        info.setForeground(TEXT);

        JButton refresh = primaryButton("Refresh Dashboard");
        refresh.addActionListener(e -> loadDashboard());

        panel.add(cards, BorderLayout.NORTH);
        panel.add(info, BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel dashboardCard(String title, JLabel numberLabel, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 238)),
                new EmptyBorder(22, 22, 22, 22)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(MUTED);

        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        numberLabel.setForeground(NAVY);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(MUTED);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(numberLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel recordsPanel(JTable table, JPanel form, JPanel buttons, JTextField search, Runnable searchAction) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel searchLabel = label("Search / Filter:");
        styleField(search);

        JButton btn = primaryButton("Search");
        btn.addActionListener(e -> searchAction.run());

        top.add(searchLabel, BorderLayout.WEST);
        top.add(search, BorderLayout.CENTER);
        top.add(btn, BorderLayout.EAST);

        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setOpaque(false);
        right.add(form, BorderLayout.CENTER);
        right.add(buttons, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 228, 238)));

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    private JPanel bookForm() {
        bookId.setEditable(false);
        styleField(bookId);
        styleField(title);
        styleField(author);
        styleField(category);

        booksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillBookForm();
        });

        return form(
                new String[]{"Book ID", "Title", "Author", "Category", "Status"},
                new JComponent[]{bookId, title, author, category, bookStatus}
        );
    }

    private JPanel memberForm() {
        memberId.setEditable(false);
        styleField(memberId);
        styleField(memberName);
        styleField(email);

        membersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillMemberForm();
        });

        return form(
                new String[]{"Member ID", "Name", "Email", "Membership Type"},
                new JComponent[]{memberId, memberName, email, memberType}
        );
    }

    private JPanel borrowForm() {
        recordId.setEditable(false);
        styleField(recordId);
        styleField(borrowBookId);
        styleField(borrowMemberId);
        styleField(borrowDate);
        styleField(dueDate);

        borrowTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillBorrowForm();
        });

        return form(
                new String[]{"Record ID", "Book ID", "Member ID", "Borrow Date", "Due Date", "Status"},
                new JComponent[]{recordId, borrowBookId, borrowMemberId, borrowDate, dueDate, returnStatus}
        );
    }

   private JPanel form(String[] labels, JComponent[] fields) {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(CARD);
    panel.setPreferredSize(new Dimension(380, 260));
    panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Form"),
            new EmptyBorder(18, 18, 18, 18)
    ));

    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(7, 6, 7, 6);
    c.fill = GridBagConstraints.HORIZONTAL;

    for (int i = 0; i < labels.length; i++) {
        c.gridx = 0;
        c.gridy = i;
        c.weightx = 0;
        c.anchor = GridBagConstraints.WEST;

        JLabel lbl = label(labels[i]);
        lbl.setPreferredSize(new Dimension(130, 28));
        panel.add(lbl, c);

        c.gridx = 1;
        c.weightx = 1;

        fields[i].setPreferredSize(new Dimension(190, 32));
        fields[i].setMinimumSize(new Dimension(170, 30));

        panel.add(fields[i], c);
    }

    return panel;
}

    private JPanel bookButtons() {
        JPanel p = buttonPanel(5);

        addButton(p, "Add Book", () ->
                runDbTask(() -> {
                    repository.addBook(readBook(false));
                    return null;
                }, v -> {
                    loadBooks("");
                    loadDashboard();
                }, "Book added successfully.")
        );

        addButton(p, "Update Book", () ->
                runDbTask(() -> {
                    repository.updateBook(readBook(true));
                    return null;
                }, v -> {
                    loadBooks("");
                    loadDashboard();
                }, "Book updated successfully.")
        );

        addDangerButton(p, "Delete Book", () ->
                deleteSelected("book", () -> repository.deleteBook(Integer.parseInt(bookId.getText())), () -> {
                    loadBooks("");
                    loadDashboard();
                })
        );

        addButton(p, "Clear Form", this::clearBookForm);
        addButton(p, "Refresh", () -> loadBooks(""));

        return p;
    }

    private JPanel memberButtons() {
        JPanel p = buttonPanel(5);

        addButton(p, "Add Member", () ->
                runDbTask(() -> {
                    repository.addMember(readMember(false));
                    return null;
                }, v -> {
                    loadMembers("");
                    loadDashboard();
                }, "Member added successfully.")
        );

        addButton(p, "Update Member", () ->
                runDbTask(() -> {
                    repository.updateMember(readMember(true));
                    return null;
                }, v -> {
                    loadMembers("");
                    loadDashboard();
                }, "Member updated successfully.")
        );

        addDangerButton(p, "Delete Member", () ->
                deleteSelected("member", () -> repository.deleteMember(Integer.parseInt(memberId.getText())), () -> {
                    loadMembers("");
                    loadDashboard();
                })
        );

        addButton(p, "Clear Form", this::clearMemberForm);
        addButton(p, "Refresh", () -> loadMembers(""));

        return p;
    }

    private JPanel borrowButtons() {
        JPanel p = buttonPanel(7);

        addButton(p, "Add Borrow Record", () ->
                runDbTask(() -> {
                    repository.addBorrowRecord(readBorrow(false));
                    return null;
                }, v -> {
                    loadBorrowRecords(false);
                    loadBooks("");
                    loadDashboard();
                }, "Borrow record added successfully.")
        );

        addButton(p, "Update Borrow Record", () ->
                runDbTask(() -> {
                    repository.updateBorrowRecord(readBorrow(true));
                    return null;
                }, v -> {
                    loadBorrowRecords(false);
                    loadDashboard();
                }, "Borrow record updated successfully.")
        );

        addButton(p, "Return Book", this::returnSelectedBook);

        addDangerButton(p, "Delete Borrow Record", () ->
                deleteSelected("borrowing record", () -> repository.deleteBorrowRecord(Integer.parseInt(recordId.getText())), () -> {
                    loadBorrowRecords(false);
                    loadDashboard();
                })
        );

        addButton(p, "Mark Overdue", () ->
                runDbTask(() -> {
                    repository.markAutomaticOverdue();
                    return null;
                }, v -> loadBorrowRecords(false), "Overdue records updated.")
        );

        addButton(p, "Clear Form", this::clearBorrowForm);
        addButton(p, "Refresh", () -> loadBorrowRecords(false));

        return p;
    }

    private JPanel borrowingPanel() {
        styleField(borrowSearch);
        styleField(fromDate);
        styleField(toDate);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new GridLayout(2, 4, 10, 10));
        top.setBackground(CARD);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Search and Date Filtering"),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JButton search = primaryButton("Search");
        search.addActionListener(e -> loadBorrowRecords(false));

        JButton overdue = secondaryButton("Overdue Only");
        overdue.addActionListener(e -> loadBorrowRecords(true));

        top.add(label("Search ID/Status:"));
        top.add(borrowSearch);
        top.add(label("From Borrow Date:"));
        top.add(fromDate);
        top.add(label("To Due Date:"));
        top.add(toDate);
        top.add(search);
        top.add(overdue);

        JPanel right = new JPanel(new BorderLayout(10, 14));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(430, 0));
        right.add(borrowForm(), BorderLayout.NORTH);
        right.add(borrowButtons(), BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(borrowTable), BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    private void returnSelectedBook() {
        if (recordId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a borrowing record first.",
                    "No record selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Return this book and make it available again?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            runDbTask(
                    () -> {
                        repository.returnBook(Integer.parseInt(recordId.getText()));
                        return null;
                    },
                    v -> {
                        loadBorrowRecords(false);
                        loadBooks("");
                        loadDashboard();
                        clearBorrowForm();
                    },
                    "Book returned successfully."
            );
        }
    }

    private JPanel buttonPanel(int rows) {
        JPanel p = new JPanel(new GridLayout(rows, 1, 8, 8));
        p.setOpaque(false);
        return p;
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton b = primaryButton(text);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private void addDangerButton(JPanel panel, String text, Runnable action) {
        JButton b = dangerButton(text);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private JLabel createLogo(int size) {
    JLabel logo = new JLabel();

    logo.setPreferredSize(new Dimension(size, size));
    logo.setMinimumSize(new Dimension(size, size));
    logo.setMaximumSize(new Dimension(size, size));

    logo.setOpaque(true);
    logo.setBackground(Color.WHITE);
    logo.setForeground(NAVY);
    logo.setFont(new Font("Segoe UI", Font.BOLD, Math.max(14, size / 4)));
    logo.setBorder(BorderFactory.createLineBorder(GOLD, 3));

    File logoFile = new File("src/assets/stmarys.png");

    if (logoFile.exists()) {
        ImageIcon originalIcon = new ImageIcon(logoFile.getAbsolutePath());

        Image scaledImage = originalIcon.getImage().getScaledInstance(
                size - 10,
                size - 10,
                Image.SCALE_SMOOTH
        );

        logo.setIcon(new ImageIcon(scaledImage));
        logo.setText("");
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setVerticalAlignment(SwingConstants.CENTER);
    } else {
        System.out.println("Logo not found: " + logoFile.getAbsolutePath());
    }

    return logo;
}
private JLabel createLoginLogo(int size) {
    JLabel logo = new JLabel();

    logo.setPreferredSize(new Dimension(size, size));
    logo.setMinimumSize(new Dimension(size, size));
    logo.setMaximumSize(new Dimension(size, size));

    logo.setOpaque(true);
    logo.setBackground(Color.WHITE);
    logo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD, 4),
            new EmptyBorder(14, 14, 14, 14)
    ));

    File logoFile = new File("src/assets/stmarys.png");

    if (logoFile.exists()) {
        ImageIcon originalIcon = new ImageIcon(logoFile.getAbsolutePath());

        Image scaledImage = originalIcon.getImage().getScaledInstance(
                size - 34,
                size - 34,
                Image.SCALE_SMOOTH
        );

        logo.setIcon(new ImageIcon(scaledImage));
        logo.setText("");
    } else {
        logo.setText("SMU");
        logo.setForeground(NAVY);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 38));
    }

    logo.setHorizontalAlignment(SwingConstants.CENTER);
    logo.setVerticalAlignment(SwingConstants.CENTER);

    return logo;
}

private void styleLoginField(JTextField field) {
    field.setFont(new Font("Segoe UI", Font.PLAIN, 17));
    field.setPreferredSize(new Dimension(340, 50));
    field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(185, 200, 220), 1),
            new EmptyBorder(10, 14, 10, 14)
    ));
}
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(TEXT);
        return l;
    }
    private void styleField(JTextField field) {
    field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    field.setPreferredSize(new Dimension(190, 34));
    field.setMinimumSize(new Dimension(160, 32));
    field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 205, 225)),
            new EmptyBorder(7, 10, 7, 10)
    ));
}

    private JButton primaryButton(String text) {
        return styledButton(text, BLUE, Color.WHITE);
    }
private JButton loginMainButton(String text) {
    JButton b = new JButton(text);
    b.setFont(new Font("Segoe UI", Font.BOLD, 17));
    b.setBackground(new Color(0, 96, 190));
    b.setForeground(Color.WHITE);
    b.setFocusPainted(false);
    b.setOpaque(true);
    b.setContentAreaFilled(true);
    b.setBorderPainted(false);
    b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    b.setBorder(new EmptyBorder(14, 20, 14, 20));

    b.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent e) {
            b.setBackground(new Color(0, 76, 160));
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent e) {
            b.setBackground(new Color(0, 96, 190));
        }
    });

    return b;
}
    private JButton secondaryButton(String text) {
        return styledButton(text, new Color(230, 236, 245), TEXT);
    }

    private JButton dangerButton(String text) {
        return styledButton(text, RED, Color.WHITE);
    }

   private JButton styledButton(String text, Color bg, Color fg) {
    JButton b = new JButton(text);
    b.setFont(BOLD);
    b.setBackground(bg);
    b.setForeground(fg);
    b.setFocusPainted(false);
    b.setOpaque(true);
    b.setContentAreaFilled(true);
    b.setBorderPainted(false);
    b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    b.setBorder(new EmptyBorder(10, 16, 10, 16));
    return b;
}

    private void styleTable(JTable table) {
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setFont(FONT);
        table.setGridColor(new Color(220, 228, 238));
        table.setSelectionBackground(new Color(210, 229, 252));
        table.setSelectionForeground(TEXT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(header.getWidth(), 38));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, renderer);
    }

    private void loadBooks(String keyword) {
        runDbTask(
                () -> repository.getBooks(keyword),
                list -> {
                    booksModel.setRowCount(0);
                    for (Book b : list) {
                        booksModel.addRow(new Object[]{
                                b.getBookId(),
                                b.getTitle(),
                                b.getAuthor(),
                                b.getCategory(),
                                b.getAvailabilityStatus()
                        });
                    }
                },
                null
        );
    }

    private void loadMembers(String keyword) {
        runDbTask(
                () -> repository.getMembers(keyword),
                list -> {
                    membersModel.setRowCount(0);
                    for (Member m : list) {
                        membersModel.addRow(new Object[]{
                                m.getMemberId(),
                                m.getMemberName(),
                                m.getEmail(),
                                m.getMembershipType()
                        });
                    }
                },
                null
        );
    }

    private void loadBorrowRecords(boolean overdueOnly) {
        runDbTask(
                () -> repository.getBorrowRecords(
                        borrowSearch.getText(),
                        fromDate.getText(),
                        toDate.getText(),
                        overdueOnly
                ),
                list -> {
                    borrowModel.setRowCount(0);
                    for (BorrowRecord r : list) {
                        borrowModel.addRow(new Object[]{
                                r.getRecordId(),
                                r.getBookId(),
                                r.getMemberId(),
                                r.getBorrowDate(),
                                r.getDueDate(),
                                r.getReturnStatus()
                        });
                    }
                },
                null
        );
    }

    private void loadDashboard() {
        runDbTask(
                () -> new int[]{
                        repository.count("books"),
                        repository.count("members"),
                        repository.count("borrow_records")
                },
                data -> {
                    if (booksCountLabel != null) booksCountLabel.setText(String.valueOf(data[0]));
                    if (membersCountLabel != null) membersCountLabel.setText(String.valueOf(data[1]));
                    if (borrowCountLabel != null) borrowCountLabel.setText(String.valueOf(data[2]));
                },
                null
        );
    }

    private void refreshAll() {
        loadBooks("");
        loadMembers("");
        loadBorrowRecords(false);
        loadDashboard();
    }

    private Book readBook(boolean existing) {
        return new Book(
                existing ? ValidationUtils.parsePositiveInt(bookId.getText(), "Book ID") : 0,
                title.getText().trim(),
                author.getText().trim(),
                category.getText().trim(),
                (String) bookStatus.getSelectedItem()
        );
    }

    private Member readMember(boolean existing) {
        return new Member(
                existing ? ValidationUtils.parsePositiveInt(memberId.getText(), "Member ID") : 0,
                memberName.getText().trim(),
                email.getText().trim(),
                (String) memberType.getSelectedItem()
        );
    }

    private BorrowRecord readBorrow(boolean existing) {
        return new BorrowRecord(
                existing ? ValidationUtils.parsePositiveInt(recordId.getText(), "Record ID") : 0,
                ValidationUtils.parsePositiveInt(borrowBookId.getText(), "Book ID"),
                ValidationUtils.parsePositiveInt(borrowMemberId.getText(), "Member ID"),
                borrowDate.getText().trim(),
                dueDate.getText().trim(),
                (String) returnStatus.getSelectedItem()
        );
    }

    private void fillBookForm() {
        int r = booksTable.getSelectedRow();
        if (r < 0) return;

        int m = booksTable.convertRowIndexToModel(r);

        bookId.setText(booksModel.getValueAt(m, 0).toString());
        title.setText(booksModel.getValueAt(m, 1).toString());
        author.setText(booksModel.getValueAt(m, 2).toString());
        category.setText(booksModel.getValueAt(m, 3).toString());
        bookStatus.setSelectedItem(booksModel.getValueAt(m, 4).toString());
    }

    private void fillMemberForm() {
        int r = membersTable.getSelectedRow();
        if (r < 0) return;

        int m = membersTable.convertRowIndexToModel(r);

        memberId.setText(membersModel.getValueAt(m, 0).toString());
        memberName.setText(membersModel.getValueAt(m, 1).toString());
        email.setText(membersModel.getValueAt(m, 2).toString());
        memberType.setSelectedItem(membersModel.getValueAt(m, 3).toString());
    }

    private void fillBorrowForm() {
        int r = borrowTable.getSelectedRow();
        if (r < 0) return;

        int m = borrowTable.convertRowIndexToModel(r);

        recordId.setText(borrowModel.getValueAt(m, 0).toString());
        borrowBookId.setText(borrowModel.getValueAt(m, 1).toString());
        borrowMemberId.setText(borrowModel.getValueAt(m, 2).toString());
        borrowDate.setText(borrowModel.getValueAt(m, 3).toString());
        dueDate.setText(borrowModel.getValueAt(m, 4).toString());
        returnStatus.setSelectedItem(borrowModel.getValueAt(m, 5).toString());
    }

    private void clearBookForm() {
        bookId.setText("");
        title.setText("");
        author.setText("");
        category.setText("");
        bookStatus.setSelectedIndex(0);
    }

    private void clearMemberForm() {
        memberId.setText("");
        memberName.setText("");
        email.setText("");
        memberType.setSelectedIndex(0);
    }

    private void clearBorrowForm() {
        recordId.setText("");
        borrowBookId.setText("");
        borrowMemberId.setText("");
        borrowDate.setText("2026-05-01");
        dueDate.setText("2026-05-15");
        returnStatus.setSelectedIndex(0);
    }

    private interface DbSupplier<T> {
        T get() throws Exception;
    }

    private interface DbRunnable {
        void run() throws SQLException;
    }

    private <T> void runDbTask(DbSupplier<T> task, java.util.function.Consumer<T> success, String message) {
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return task.get();
            }

            protected void done() {
                try {
                    T result = get();

                    if (success != null) {
                        success.accept(result);
                    }

                    if (message != null) {
                        JOptionPane.showMessageDialog(DigitalLibraryApp.this, message);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    showError(cause);
                }
            }
        }.execute();
    }

    private void deleteSelected(String label, DbRunnable action, Runnable refresh) {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Delete this " + label + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            runDbTask(
                    () -> {
                        action.run();
                        return null;
                    },
                    v -> refresh.run(),
                    "Deleted successfully."
            );
        }
    }

    private void showError(Throwable ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Application Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
// Author: Rushan A/L Periannan (26005482)
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class FoundItGUI extends JFrame {

    private ItemManager manager;
    private AIHelper ai;
    private User currentUser;

    private CardLayout cardLayout;
    private JPanel rootPanel;

    private JTextField loginMatricField;
    private JPasswordField loginPassField;
    private JLabel userBannerLabel;

    private JTextField searchField;
    private JComboBox<String> filterBox;
    private DefaultTableModel tableModel;
    private JTable itemTable;
    private JTextArea detailArea;
    private JButton deleteBtn;
    private JButton exportBtn;

    private JComboBox<String> typeBox;
    private JTextField nameField;
    private JTextField descField;
    private JComboBox<String> categoryBox;
    private JComboBox<String> locationBox;
    private JTextField dateField;
    private JLabel extraLabel1;
    private JTextField extraField1;
    private JLabel extraLabel2;
    private JTextField extraField2;

    private JTextField aiQueryField;
    private JTextArea aiResultArea;
    private JButton aiMatchBtn;

    public FoundItGUI(ItemManager manager, AIHelper ai) {
        this.manager = manager;
        this.ai = ai;

        setTitle("UM FoundIt - Campus Lost & Found System (Track 2)");
        setSize(980, 640);
        setMinimumSize(new Dimension(880, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        rootPanel.add(buildLoginPanel(), "LOGIN");
        rootPanel.add(buildMainPanel(), "MAIN");

        add(rootPanel);
        cardLayout.show(rootPanel, "LOGIN");
    }

    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(240, 244, 248));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220), 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("UM FoundIt", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 109));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Universiti Malaya Lost & Found with ILMU AI Matching", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.DARK_GRAY);
        gbc.gridy = 1;
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("UM Matric No (8 chars):"), gbc);

        loginMatricField = new JTextField(16);
        gbc.gridx = 1;
        card.add(loginMatricField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(new JLabel("Password:"), gbc);

        loginPassField = new JPasswordField(16);
        gbc.gridx = 1;
        card.add(loginPassField, gbc);

        JButton loginBtn = new JButton("Login to UM FoundIt");
        loginBtn.setBackground(new Color(25, 55, 109));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        card.add(loginBtn, gbc);

        JLabel hint = new JLabel("Sample Logins — Admin: 26005482 / 1234  |  Student: 26005500 / 1234", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        gbc.gridy = 5;
        card.add(hint, gbc);

        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        outer.add(card);
        return outer;
    }

    private void handleLogin() {
        try {
            String matric = loginMatricField.getText().trim();
            String password = new String(loginPassField.getPassword()).trim();

            if (matric.isEmpty() || matric.length() != 8) {
                throw new InvalidInputException("Invalid UM Matric ID! Must be exactly 8 characters.");
            }
            if (password.isEmpty()) {
                throw new InvalidInputException("Password cannot be blank.");
            }

            User found = manager.findUserByMatric(matric);
            if (found == null || !found.getPassword().equals(password)) {
                throw new InvalidInputException("Incorrect matric number or password.");
            }

            currentUser = found;
            boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
            userBannerLabel.setText("Logged in as: " + currentUser.getName() + " (" + currentUser.getMatricNo() + ") [" + currentUser.getRole() + "]");
            deleteBtn.setEnabled(isAdmin);
            exportBtn.setEnabled(isAdmin);

            loginMatricField.setText("");
            loginPassField.setText("");
            refreshTable("ALL", "");
            cardLayout.show(rootPanel, "MAIN");

        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(25, 55, 109));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel appTitle = new JLabel("UM FoundIt — Campus Lost & Found System");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        topBar.add(appTitle, BorderLayout.WEST);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTop.setOpaque(false);
        userBannerLabel = new JLabel("Not logged in");
        userBannerLabel.setForeground(Color.WHITE);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentUser = null;
                cardLayout.show(rootPanel, "LOGIN");
            }
        });
        rightTop.add(userBannerLabel);
        rightTop.add(logoutBtn);
        topBar.add(rightTop, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Browse, Search & Claim", buildBrowseTab());
        tabs.addTab("2. Report Lost / Found Item", buildReportTab());
        tabs.addTab("3. ILMU AI Smart Matcher", buildAITab());

        main.add(tabs, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.add(new JLabel("Keyword:"));
        searchField = new JTextField(16);
        filterBar.add(searchField);

        filterBar.add(new JLabel("Filter:"));
        filterBox = new JComboBox<>(new String[]{"ALL", "LOST", "FOUND", "OPEN", "CLAIMED"});
        filterBar.add(filterBox);

        JButton searchBtn = new JButton("Search / Filter");
        JButton resetBtn = new JButton("Reset");
        JButton sortBtn = new JButton("Sort by Urgency (Bubble Sort)");

        filterBar.add(searchBtn);
        filterBar.add(resetBtn);
        filterBar.add(sortBtn);
        panel.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Urgency", "Status", "Claimed By"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemTable = new JTable(tableModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemTable.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(itemTable);

        detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailArea.setBorder(BorderFactory.createTitledBorder("Selected Item Polymorphic Details"));
        JScrollPane detailScroll = new JScrollPane(detailArea);
        detailScroll.setPreferredSize(new Dimension(320, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, detailScroll);
        split.setResizeWeight(0.68);
        panel.add(split, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton claimBtn = new JButton("Claim Selected Item");
        deleteBtn = new JButton("Delete Item (Admin)");
        exportBtn = new JButton("Export Summary Report (Admin)");

        actionBar.add(claimBtn);
        actionBar.add(deleteBtn);
        actionBar.add(exportBtn);
        panel.add(actionBar, BorderLayout.SOUTH);

        itemTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int row = itemTable.getSelectedRow();
                if (row >= 0) {
                    String id = (String) tableModel.getValueAt(row, 0);
                    CampusItem item = manager.findItemById(id);
                    if (item != null) {
                        detailArea.setText(item.getDisplayInfo());
                    }
                }
            }
        });

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable((String) filterBox.getSelectedItem(), searchField.getText().trim());
            }
        });

        resetBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                filterBox.setSelectedIndex(0);
                refreshTable("ALL", "");
            }
        });

        sortBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                manager.sortByUrgency();
                refreshTable((String) filterBox.getSelectedItem(), searchField.getText().trim());
                JOptionPane.showMessageDialog(FoundItGUI.this, "Items sorted by urgency (HIGH -> MEDIUM -> LOW) using Bubble Sort.");
            }
        });

        claimBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = itemTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Please select an item from the table first.");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                try {
                    manager.claimItem(id);
                    CampusItem claimed = manager.findItemById(id);
                    if (claimed != null && currentUser != null) {
                        claimed.setClaimedBy(currentUser.getMatricNo());
                    }
                    FileHandler.saveItems(manager.getItems(), manager.getItemCount());
                    refreshTable((String) filterBox.getSelectedItem(), searchField.getText().trim());
                    if (claimed != null) {
                        detailArea.setText(claimed.getDisplayInfo());
                    }
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Item " + id + " marked as CLAIMED by " + currentUser.getMatricNo() + "!");
                } catch (ItemClaimException ex) {
                    JOptionPane.showMessageDialog(FoundItGUI.this, ex.getMessage(), "Claim Error", JOptionPane.ERROR_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Saved in memory, but file save failed: " + ex.getMessage());
                }
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = itemTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Select an item to delete first.");
                    return;
                }
                String id = (String) tableModel.getValueAt(row, 0);
                if (manager.deleteItemById(id)) {
                    try {
                        FileHandler.saveItems(manager.getItems(), manager.getItemCount());
                    } catch (IOException ex) {
                        // Ignore minor save warning
                    }
                    detailArea.setText("");
                    refreshTable((String) filterBox.getSelectedItem(), searchField.getText().trim());
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Item " + id + " deleted and shifted in plain array.");
                }
            }
        });

        exportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    FileHandler.exportReport(manager);
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Summary report exported to foundit_summary_report.txt!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(FoundItGUI.this, "Export failed: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private void refreshTable(String filter, String keyword) {
        tableModel.setRowCount(0);
        CampusItem[] items = manager.getItems();
        int count = manager.getItemCount();
        String kw = keyword.toLowerCase();

        for (int i = 0; i < count; i++) {
            CampusItem it = items[i];
            if (it == null) {
                continue;
            }
            boolean matchesFilter = "ALL".equals(filter)
                    || it.getItemType().equalsIgnoreCase(filter)
                    || it.getStatus().equalsIgnoreCase(filter);

            boolean matchesKeyword = kw.isEmpty()
                    || it.getItemId().toLowerCase().contains(kw)
                    || it.getItemName().toLowerCase().contains(kw)
                    || it.getDescription().toLowerCase().contains(kw)
                    || it.getLocation().toLowerCase().contains(kw)
                    || it.getCategory().toLowerCase().contains(kw);

            if (matchesFilter && matchesKeyword) {
                tableModel.addRow(new Object[]{
                    it.getItemId(),
                    it.getItemType(),
                    it.getItemName(),
                    it.getCategory(),
                    it.getLocation(),
                    it.getDate(),
                    it.getUrgencyLabel(),
                    it.getStatus(),
                    it.getClaimedBy()
                });
            }
        }
    }

    private JPanel buildReportTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        JPanel form = new JPanel(new GridLayout(9, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Submit New Lost or Found Item Report"));
        form.setPreferredSize(new Dimension(560, 380));

        form.add(new JLabel("Report Type:"));
        typeBox = new JComboBox<>(new String[]{"LOST", "FOUND"});
        form.add(typeBox);

        form.add(new JLabel("Item Name:"));
        nameField = new JTextField();
        form.add(nameField);

        form.add(new JLabel("Description (colour, brand, details):"));
        descField = new JTextField();
        form.add(descField);

        form.add(new JLabel("Category:"));
        categoryBox = new JComboBox<>(new String[]{"Electronics", "ID Card", "Wallet", "Keys", "Bottle", "Clothing", "Food", "Other"});
        form.add(categoryBox);

        form.add(new JLabel("UM Zone / Location:"));
        locationBox = new JComboBox<>(new String[]{"FCSIT", "Main Library", "Perdanasiswa", "KK1-KK13", "UM Central", "Other"});
        form.add(locationBox);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField("2026-12-03");
        form.add(dateField);

        extraLabel1 = new JLabel("Contact Phone Number:");
        extraField1 = new JTextField();
        form.add(extraLabel1);
        form.add(extraField1);

        extraLabel2 = new JLabel("Reward Offered (RM, 0 if none):");
        extraField2 = new JTextField("0");
        form.add(extraLabel2);
        form.add(extraField2);

        JButton clearBtn = new JButton("Clear Form");
        JButton submitBtn = new JButton("Submit Report");
        submitBtn.setBackground(new Color(25, 55, 109));
        submitBtn.setForeground(Color.WHITE);
        form.add(clearBtn);
        form.add(submitBtn);

        typeBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean isLost = "LOST".equals(typeBox.getSelectedItem());
                if (isLost) {
                    extraLabel1.setText("Contact Phone Number:");
                    extraField1.setText("");
                    extraLabel2.setVisible(true);
                    extraField2.setVisible(true);
                    extraField2.setText("0");
                } else {
                    extraLabel1.setText("Stored At / Drop-off Counter:");
                    extraField1.setText("");
                    extraLabel2.setVisible(false);
                    extraField2.setVisible(false);
                }
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nameField.setText("");
                descField.setText("");
                extraField1.setText("");
                extraField2.setText("0");
            }
        });

        submitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleReportSubmit();
            }
        });

        outer.add(form);
        return outer;
    }

    private void handleReportSubmit() {
        try {
            String type = (String) typeBox.getSelectedItem();
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            String location = (String) locationBox.getSelectedItem();
            String date = dateField.getText().trim();
            String extra1 = extraField1.getText().trim();

            if (name.isEmpty() || desc.isEmpty() || date.isEmpty() || extra1.isEmpty()) {
                throw new InvalidInputException("Please fill in all required item fields.");
            }

            String id = manager.generateNextItemId();
            if ("LOST".equals(type)) {
                double reward = Double.parseDouble(extraField2.getText().trim());
                if (reward < 0) {
                    throw new InvalidInputException("Reward amount cannot be negative.");
                }
                LostItem lost = new LostItem(id, name, desc, category, location, date,
                        currentUser.getMatricNo(), extra1, reward);
                manager.addItem(lost);
            } else {
                FoundItem found = new FoundItem(id, name, desc, category, location, date,
                        currentUser.getMatricNo(), extra1);
                manager.addItem(found);
            }

            FileHandler.saveItems(manager.getItems(), manager.getItemCount());
            refreshTable("ALL", "");
            nameField.setText("");
            descField.setText("");
            extraField1.setText("");
            extraField2.setText("0");
            JOptionPane.showMessageDialog(this, type + " item recorded with ID " + id + " and saved to items.txt!");

        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Reward must be a valid number (e.g., 15.0).", "Number Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Added to memory, but file save failed: " + ex.getMessage());
        }
    }

    private JPanel buildAITab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel info = new JLabel("Describe a lost or found item below. ILMU AI will rank the best matching OPEN items from CampusItem[] (with automatic offline fallback):");
        top.add(info, BorderLayout.NORTH);

        aiQueryField = new JTextField();
        aiMatchBtn = new JButton("Find Smart Matches with ILMU AI");
        aiMatchBtn.setBackground(new Color(25, 55, 109));
        aiMatchBtn.setForeground(Color.WHITE);

        top.add(aiQueryField, BorderLayout.CENTER);
        top.add(aiMatchBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        aiResultArea = new JTextArea();
        aiResultArea.setEditable(false);
        aiResultArea.setLineWrap(true);
        aiResultArea.setWrapStyleWord(true);
        aiResultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        aiResultArea.setBorder(BorderFactory.createTitledBorder("AI Smart Matcher Output (also logged to ai_log.txt)"));
        panel.add(new JScrollPane(aiResultArea), BorderLayout.CENTER);

        aiMatchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runAISmartMatch();
            }
        });

        return panel;
    }

    private void runAISmartMatch() {
        final String query = aiQueryField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please type a description of the item you are looking for.");
            return;
        }

        CampusItem[] items = manager.getItems();
        int count = manager.getItemCount();
        final String[] openSummaries = new String[count];
        int openCount = 0;

        String prompt = "You are the UM FoundIt Campus Assistant. Match this student query: \"" + query + "\". "
                + "Rank the best matching OPEN campus items below and explain why:\n";

        for (int i = 0; i < count; i++) {
            if (items[i] != null && "OPEN".equalsIgnoreCase(items[i].getStatus())) {
                String summary = items[i].getItemId() + " [" + items[i].getItemType() + "] "
                        + items[i].getItemName() + " - " + items[i].getDescription()
                        + " (Zone: " + items[i].getLocation() + ", Date: " + items[i].getDate() + ")";
                openSummaries[openCount] = summary;
                openCount++;
                prompt = prompt + "- " + summary + "\n";
            }
        }

        final String finalPrompt = prompt;
        final int finalOpenCount = openCount;

        aiMatchBtn.setEnabled(false);
        aiResultArea.setText("Contacting ILMU AI server via HttpURLConnection... Please wait.");

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return ai.ask(finalPrompt);
            }

            @Override
            protected void done() {
                aiMatchBtn.setEnabled(true);
                try {
                    String reply = get();
                    aiResultArea.setText("=== ILMU AI SMART MATCH RESULTS ===\n\n" + reply
                            + "\n\n[Saved to ai_log.txt]");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(FoundItGUI.this,
                            "AIServiceException caught: " + msg + "\nSwitching to offline keyword search.",
                            "AI Offline Fallback", JOptionPane.WARNING_MESSAGE);
                    String fallback = ai.offlineFallback(query, openSummaries, finalOpenCount);
                    aiResultArea.setText("=== OFFLINE FALLBACK MODE (AIServiceException) ===\nReason: " + msg + "\n\n" + fallback);
                }
            }
        };
        worker.execute();
    }
}
package app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class EmergencyContactGUI extends JFrame implements ContactManager.ContactChangeListener {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final ContactManager contactManager;
    private JTable contactTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JLabel statusLabel;
    private JLabel contactCountLabel;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextArea addressArea;
    private JComboBox<String> categoryCombo;
    private JTextArea notesArea;
    private JCheckBox emergencyCheckBox;

    private static final String[] COLUMN_NAMES = { "Name", "Phone", "Category", "Email", "Emergency" };
    private static final Color EMERGENCY_COLOR = new Color(255, 200, 200);
    private static final Color NORMAL_COLOR = Color.WHITE;

    public EmergencyContactGUI() {
        this.contactManager = new ContactManager();
        this.contactManager.addChangeListener(this);
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadContacts();
        if (contactManager.getContactCount() == 0) {
            int result = JOptionPane.showConfirmDialog(this,
                    "No contacts found. Add default Indian emergency contacts?\n\n" +
                            "Police: 100, Fire: 101, Medical: 108\n" +
                            "Women Helpline: 1091, Child Helpline: 1098",
                    "Add Default Emergency Contacts", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result == JOptionPane.YES_OPTION) addDefaultIndianContacts();
        }
    }

    private void initializeComponents() {
        setTitle("Emergency Contact Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;
			@Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int i) { return i == 4 ? Boolean.class : String.class; }
        };
        contactTable = new JTable(tableModel);
        contactTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactTable.setRowHeight(25);

        searchField = new JTextField(20);
        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("All Categories");
        for (String cat : ContactManager.CATEGORIES) categoryFilter.addItem(cat);

        statusLabel = new JLabel("Ready");
        contactCountLabel = new JLabel("Contacts: 0");

        nameField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        categoryCombo = new JComboBox<>(ContactManager.CATEGORIES);
        notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        emergencyCheckBox = new JCheckBox("Mark as Emergency Contact", true);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(new EmptyBorder(5,5,5,5));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(new JLabel("Category:"));
        top.add(categoryFilter);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> clearSearch());
        top.add(clear);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new EmptyBorder(5,10,5,10));
        JScrollPane sp = new JScrollPane(contactTable);
        sp.setPreferredSize(new Dimension(760, 420));
        center.add(sp, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.setBorder(new EmptyBorder(10,10,10,10));
        Dimension btnSize = new Dimension(150, 35);
        JButton addBtn = new JButton("Add Contact");
        addBtn.setMaximumSize(btnSize); addBtn.addActionListener(e -> showAddContactDialog());
        JButton editBtn = new JButton("Edit Contact");
        editBtn.setMaximumSize(btnSize); editBtn.addActionListener(e -> editSelectedContact());
        JButton delBtn = new JButton("Delete Contact");
        delBtn.setMaximumSize(btnSize); delBtn.addActionListener(e -> deleteSelectedContact());
        JButton dialBtn = new JButton("Quick Dial");
        dialBtn.setMaximumSize(btnSize); dialBtn.addActionListener(e -> dialSelectedContact());
        JButton viewBtn = new JButton("View Details");
        viewBtn.setMaximumSize(btnSize); viewBtn.addActionListener(e -> viewContactDetails());
        buttons.add(addBtn); buttons.add(Box.createVerticalStrut(8));
        buttons.add(editBtn); buttons.add(Box.createVerticalStrut(8));
        buttons.add(delBtn); buttons.add(Box.createVerticalStrut(12));
        buttons.add(dialBtn); buttons.add(Box.createVerticalStrut(8));
        buttons.add(viewBtn); buttons.add(Box.createVerticalGlue());
        center.add(buttons, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(5,10,5,10));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(statusLabel);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(contactCountLabel);
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exp = new JMenuItem("Export Contacts...");
        exp.addActionListener(e -> exportContacts());
        JMenuItem imp = new JMenuItem("Import Contacts...");
        imp.addActionListener(e -> importContacts());
        JMenuItem backup = new JMenuItem("Create Backup");
        backup.addActionListener(e -> createBackup());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exp); file.add(imp); file.addSeparator(); file.add(backup); file.addSeparator(); file.add(exit);

        JMenu tools = new JMenu("Tools");
        JMenuItem addDefaults = new JMenuItem("Add Default Emergency Contacts");
        addDefaults.addActionListener(e -> addDefaultIndianContacts());
        JMenuItem clearAll = new JMenuItem("Clear All Contacts");
        clearAll.addActionListener(e -> clearAllContacts());
        JMenuItem stats = new JMenuItem("View Statistics");
        stats.addActionListener(e -> showStatistics());
        tools.add(addDefaults); tools.add(clearAll); tools.addSeparator(); tools.add(stats);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> showAboutDialog());
        help.add(about);

        mb.add(file); mb.add(tools); mb.add(help);
        return mb;
    }

    private void setupEventHandlers() {
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
        categoryFilter.addActionListener(e -> applyFilters());
        contactTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewContactDetails();
            }
        });
    }

    private void loadContacts() {
        updateTable(contactManager.getAllContacts());
        updateContactCount();
    }

    private void updateTable(List<Contact> list) {
        tableModel.setRowCount(0);
        for (Contact c : list) {
            tableModel.addRow(new Object[]{ c.getName(), c.getPhoneNumber(), c.getCategory(), c.getEmail(), c.isEmergencyContact() });
        }
        contactTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    boolean emerg = Boolean.TRUE.equals(table.getValueAt(row, 4));
                    comp.setBackground(emerg ? EMERGENCY_COLOR : NORMAL_COLOR);
                }
                return comp;
            }
        });
    }

    private void applyFilters() {
        String text = searchField.getText().trim();
        String cat = (String) categoryFilter.getSelectedItem();
        List<Contact> list = contactManager.getAllContacts();
        if (!text.isEmpty()) list = contactManager.searchContactsByName(text);
        if (!"All Categories".equals(cat)) {
            final String sel = cat;
            list = list.stream().filter(c -> sel.equals(c.getCategory())).toList();
        }
        updateTable(list);
        showStatus("Showing " + list.size() + " contacts");
    }

    private void clearSearch() {
        searchField.setText("");
        categoryFilter.setSelectedIndex(0);
        loadContacts();
        showStatus("Filters cleared");
    }

    private void showAddContactDialog() {
        if (showContactDialog("Add Emergency Contact", null)) {
            Contact c = createContactFromFields();
            if (contactManager.addContact(c)) showStatus("Contact added successfully");
            else JOptionPane.showMessageDialog(this, "Failed to add contact. Contact may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedContact() {
        int r = contactTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to edit.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String name = String.valueOf(contactTable.getValueAt(r, 0));
        String phone = String.valueOf(contactTable.getValueAt(r, 1));
        Contact existing = contactManager.getContact(name, phone);
        if (existing != null && showContactDialog("Edit Contact", existing)) {
            Contact updated = createContactFromFields();
            if (contactManager.updateContact(existing, updated)) showStatus("Contact updated successfully");
            else JOptionPane.showMessageDialog(this, "Failed to update contact.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedContact() {
        int r = contactTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String name = String.valueOf(contactTable.getValueAt(r, 0));
        String phone = String.valueOf(contactTable.getValueAt(r, 1));
        int result = JOptionPane.showConfirmDialog(this, "Delete contact: " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            Contact c = contactManager.getContact(name, phone);
            if (c != null && contactManager.deleteContact(c)) showStatus("Contact deleted successfully");
            else JOptionPane.showMessageDialog(this, "Failed to delete contact.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dialSelectedContact() {
        int r = contactTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to dial.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String name = String.valueOf(contactTable.getValueAt(r, 0));
        String phone = String.valueOf(contactTable.getValueAt(r, 1));
        java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(phone);
        java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
        JOptionPane.showMessageDialog(this, "Contact: " + name + "\nPhone: " + phone + "\n\nNumber copied to clipboard.", "Quick Dial", JOptionPane.INFORMATION_MESSAGE);
        showStatus("Phone copied: " + phone);
    }

    private void viewContactDetails() {
        int r = contactTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to view.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String name = String.valueOf(contactTable.getValueAt(r, 0));
        String phone = String.valueOf(contactTable.getValueAt(r, 1));
        Contact c = contactManager.getContact(name, phone);
        if (c == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(c.getName()).append("\n");
        sb.append("Phone: ").append(c.getPhoneNumber()).append("\n");
        sb.append("Category: ").append(c.getCategory()).append("\n");
        sb.append("Email: ").append(c.getEmail().isEmpty() ? "Not provided" : c.getEmail()).append("\n");
        if (!c.getAddress().isEmpty()) sb.append("Address: ").append(c.getAddress()).append("\n");
        if (!c.getNotes().isEmpty()) sb.append("Notes: ").append(c.getNotes()).append("\n");
        sb.append("Emergency Contact: ").append(c.isEmergencyContact() ? "Yes" : "No").append("\n");
        sb.append("Date Added: ").append(c.getDateAdded().toLocalDate());
        JOptionPane.showMessageDialog(this, sb.toString(), "Contact Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean showContactDialog(String title, Contact contact) {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        notesArea.setText("");
        categoryCombo.setSelectedIndex(0);
        emergencyCheckBox.setSelected(true);
        if (contact != null) {
            nameField.setText(contact.getName());
            phoneField.setText(contact.getPhoneNumber());
            emailField.setText(contact.getEmail());
            addressArea.setText(contact.getAddress());
            notesArea.setText(contact.getNotes());
            categoryCombo.setSelectedItem(contact.getCategory());
            emergencyCheckBox.setSelected(contact.isEmergencyContact());
        }
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx=0; gbc.gridy=0; panel.add(new JLabel("Name:*"), gbc);
        gbc.gridx=1; panel.add(nameField, gbc);
        gbc.gridx=0; gbc.gridy=1; panel.add(new JLabel("Phone:*"), gbc);
        gbc.gridx=1; panel.add(phoneField, gbc);
        gbc.gridx=0; gbc.gridy=2; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx=1; panel.add(emailField, gbc);
        gbc.gridx=0; gbc.gridy=3; panel.add(new JLabel("Category:*"), gbc);
        gbc.gridx=1; panel.add(categoryCombo, gbc);
        gbc.gridx=0; gbc.gridy=4; gbc.anchor=GridBagConstraints.NORTHWEST; panel.add(new JLabel("Address:"), gbc);
        gbc.gridx=1; JScrollPane addr = new JScrollPane(addressArea); addr.setPreferredSize(new Dimension(220,60)); panel.add(addr, gbc);
        gbc.gridx=0; gbc.gridy=5; gbc.anchor=GridBagConstraints.WEST; panel.add(new JLabel("Notes:"), gbc);
        gbc.gridx=1; JScrollPane notes = new JScrollPane(notesArea); notes.setPreferredSize(new Dimension(220,60)); panel.add(notes, gbc);
        gbc.gridx=0; gbc.gridy=6; gbc.gridwidth=2; gbc.anchor=GridBagConstraints.CENTER; panel.add(emergencyCheckBox, gbc);
        int res = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return res == JOptionPane.OK_OPTION;
    }

    private Contact createContactFromFields() {
        Contact c = new Contact(
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                addressArea.getText().trim(),
                (String) categoryCombo.getSelectedItem(),
                notesArea.getText().trim()
        );
        c.setEmergencyContact(emergencyCheckBox.isSelected());
        return c;
    }

    private void exportContacts() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("emergency_contacts_export.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".csv")) path += ".csv";
            if (contactManager.exportContacts(path)) {
                showStatus("Contacts exported to: " + path);
                JOptionPane.showMessageDialog(this, "Contacts exported:\n" + path, "Export", JOptionPane.INFORMATION_MESSAGE);
            } else JOptionPane.showMessageDialog(this, "Export failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void importContacts() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            int opt = JOptionPane.showConfirmDialog(this,
                    "YES = Replace all contacts\nNO = Add to existing\nCANCEL = Abort",
                    "Import Contacts", JOptionPane.YES_NO_CANCEL_OPTION);
            if (opt != JOptionPane.CANCEL_OPTION) {
                boolean replace = opt == JOptionPane.YES_OPTION;
                if (contactManager.importContacts(path, replace)) {
                    showStatus("Contacts imported");
                    JOptionPane.showMessageDialog(this, "Import complete.", "Import", JOptionPane.INFORMATION_MESSAGE);
                } else JOptionPane.showMessageDialog(this, "Import failed. Check CSV.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void createBackup() {
        if (contactManager.createBackup()) {
            showStatus("Backup created");
            JOptionPane.showMessageDialog(this, "Backup created in data/backups", "Backup", JOptionPane.INFORMATION_MESSAGE);
        } else JOptionPane.showMessageDialog(this, "Backup failed.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearAllContacts() {
        int res = JOptionPane.showConfirmDialog(this,
                "This will delete ALL contacts. Continue?", "Clear All", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) { contactManager.clearAllContacts(); showStatus("All contacts cleared"); }
    }

    private void showStatistics() {
        java.util.Map<String,Integer> stats = contactManager.getContactCountByCategory();
        int total = contactManager.getContactCount();
        int emergency = contactManager.getEmergencyContacts().size();
        StringBuilder sb = new StringBuilder();
        sb.append("Total: ").append(total).append("\n");
        sb.append("Emergency: ").append(emergency).append("\n\n");
        sb.append("By Category:\n");
        for (var e : stats.entrySet()) if (e.getValue() > 0) sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        sb.append("\nData File: ").append(contactManager.getDataFilePath());
        sb.append("\nFile Size: ").append(contactManager.getDataFileSize()).append(" bytes");
        JOptionPane.showMessageDialog(this, sb.toString(), "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAboutDialog() {
        String msg = "Emergency Contact Manager\n\n" +
                "Add, edit, search, and back up emergency contacts.\n" +
                "Built with Java Swing (MVC)";
        JOptionPane.showMessageDialog(this, msg, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateContactCount() {
        contactCountLabel.setText("Contacts: " + contactManager.getContactCount()
                + " (Emergency: " + contactManager.getEmergencyContacts().size() + ")");
    }

    private void showStatus(String m) {
        statusLabel.setText(m);
        Timer t = new Timer(4000, e -> statusLabel.setText("Ready"));
        t.setRepeats(false); t.start();
    }

    private void addDefaultIndianContacts() {
        ContactManager cm = this.contactManager;
        cm.addContact(new Contact("Police Emergency", "100", "", "", "Police", "National"));
        cm.addContact(new Contact("Fire Brigade", "101", "", "", "Fire", "National"));
        cm.addContact(new Contact("Medical Emergency", "108", "", "", "Medical", "National"));
        cm.addContact(new Contact("Women Helpline", "1091", "", "", "Others", "National"));
        cm.addContact(new Contact("Child Helpline", "1098", "", "", "Others", "National"));
        showStatus("Default emergency contacts added");
    }

    @Override public void onContactsChanged() { loadContacts(); }
    @Override public void onContactAdded(Contact c) { updateContactCount(); }
    @Override public void onContactUpdated(Contact c) {}
    @Override public void onContactDeleted(Contact c) { updateContactCount(); }
}

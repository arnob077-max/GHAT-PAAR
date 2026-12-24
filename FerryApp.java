import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;

public class FerryApp extends JFrame {
    private static final Color BLUE  = new Color(21, 71, 128);
    private static final Color GREEN = new Color(46, 125, 50);
    private static final Color RED   = new Color(198, 40, 40);
    private static final Color ORANGE = new Color(239, 108, 0);
    private static final Color BG    = new Color(240, 244, 248);

    private Ferry ferry = new Ferry(40000);     
    private Gate gate = new Gate();                
    private Authority authority = new Authority();
    private Admin admin = new Admin();

    private String[] types = {"Motorcycle", "CNG Auto-rickshaw", "Private Car",
                              "Microbus", "Pickup", "Bus", "Truck"};
    private JComboBox<String> typeBox = new JComboBox<>(types);
    private JTextField plateField = new JTextField(12);
    private JTextField driverField = new JTextField(12);
    private JCheckBox licenseBox = new JCheckBox("Driver has a valid license", true);
    private JLabel previewLabel = new JLabel();
    private String[] zones = {"Zone 1 (front-left)", "Zone 2 (front-center)", "Zone 3 (front-right)",
            "Zone 4 (middle-left)", "Zone 5 (middle-center)", "Zone 6 (middle-right)",
            "Zone 7 (back-left)", "Zone 8 (back-center)", "Zone 9 (back-right)"};
    private JComboBox<String> zoneBox = new JComboBox<>(zones);
    private JLabel[] zoneCells = new JLabel[9];
    private JLabel riskLabel = new JLabel("", SwingConstants.CENTER);

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Type", "Plate", "Driver", "Zone", "Weight (kg)", "Toll (Tk)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable table = new JTable(tableModel);

    // gate queue (vehicles waiting for the admin) and rejected vehicles
    private DefaultTableModel queueModel = new DefaultTableModel(
            new String[]{"Type", "Plate", "Driver", "License"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable queueTable = new JTable(queueModel);
    private DefaultTableModel rejectedModel = new DefaultTableModel(
            new String[]{"Type", "Plate", "Driver", "Reason"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable rejectedTable = new JTable(rejectedModel);
    private JTabbedPane tabs = new JTabbedPane();

    // admin part of the screen
    private JLabel adminLabel = new JLabel("Not logged in");
    private JButton loginBtn, addBtn, boardBtn, rejectBtn, removeBtn, endBtn, logBtn;
    private JComponent[] adminControls;      // everything that only the admin may use

    private JLabel messageLabel = new JLabel("Click 'Admin Login' to start.");
    private JLabel vehiclesValue = new JLabel("0");
    private JLabel loadValue = new JLabel("0 kg");
    private JLabel tollValue = new JLabel("0 Tk");
    private JProgressBar loadBar = new JProgressBar(0, 100);

    public FerryApp() {
        setTitle("GHAT PAAR");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 12, 0, 12));
        center.add(buildFormPanel(), BorderLayout.WEST);
        tabs.addTab("Gate queue (0)", buildQueuePanel());
        tabs.addTab("Ferry deck (9 zones)", buildDeckPanel());
        tabs.addTab("Vehicle list", buildTablePanel());
        tabs.addTab("Rejected (0)", buildRejectedPanel());
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        adminControls = new JComponent[]{typeBox, plateField, driverField, licenseBox,
                addBtn, zoneBox, boardBtn, rejectBtn, removeBtn, endBtn, logBtn};
        setAdminMode(false);                      // locked until the admin logs in

        typeBox.addActionListener(e -> updatePreview());
        updatePreview();
        updateStatus();
        refreshQueue();
        refreshRejected();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // ---------- UI building ----------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("GHAT PAAR");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel sub = new JLabel("Weight limit: " + String.format("%,.0f", ferry.getMaxWeight()) + " kg");
        sub.setForeground(new Color(200, 220, 240));

        adminLabel.setForeground(new Color(255, 213, 79));
        adminLabel.setFont(adminLabel.getFont().deriveFont(Font.BOLD));
        loginBtn = makeButton("Admin Login", GREEN);
        loginBtn.addActionListener(e -> loginOrLogout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(sub);
        right.add(adminLabel);
        right.add(loginBtn);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(card("Add vehicle at the gate (admin)"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.weightx = 1;

        int row = 0;
        g.gridy = row++; form.add(new JLabel("Vehicle type"), g);
        g.gridy = row++; form.add(typeBox, g);
        previewLabel.setForeground(Color.GRAY);
        g.gridy = row++; form.add(previewLabel, g);
        g.gridy = row++; form.add(new JLabel("Plate number"), g);
        g.gridy = row++; form.add(plateField, g);
        g.gridy = row++; form.add(new JLabel("Driver name"), g);
        g.gridy = row++; form.add(driverField, g);
        licenseBox.setOpaque(false);
        g.gridy = row++; form.add(licenseBox, g);

        addBtn = makeButton("Add to Gate Queue", BLUE);
        addBtn.addActionListener(e -> addToQueue());
        g.gridy = row++; g.insets = new Insets(12, 5, 5, 5);
        form.add(addBtn, g);

        getRootPane().setDefaultButton(addBtn);   // Enter key = Add to Gate Queue
        return form;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(card("Vehicles on the ferry"));

        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);                 // click a header to sort
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);                 // white background even when empty
        table.getColumnModel().getColumn(0).setPreferredWidth(150);   // wider Type column
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader head = table.getTableHeader();
        head.setBackground(BLUE);
        head.setForeground(Color.WHITE);
        head.setFont(head.getFont().deriveFont(Font.BOLD));

        // striped rows, numbers aligned to the right
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, focus, r, c);
                setHorizontalAlignment(c >= 3 ? RIGHT : LEFT);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(520, 280));
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new GridLayout(5, 1, 6, 6));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(0, 12, 12, 12));

        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.BOLD));

        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("Vehicles", vehiclesValue));
        stats.add(statCard("Total load", loadValue));
        stats.add(statCard("Toll collected", tollValue));

        loadBar.setStringPainted(true);

        removeBtn = makeButton("Remove from Ferry", RED);
        endBtn = makeButton("End Trip & Save", BLUE);
        JButton historyBtn = makeButton("View History", new Color(96, 125, 139));
        logBtn = makeButton("Admin Log", new Color(96, 125, 139));
        removeBtn.addActionListener(e -> removeSelected());
        endBtn.addActionListener(e -> endTrip());
        historyBtn.addActionListener(e -> showHistory());
        logBtn.addActionListener(e -> showAdminLog());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(removeBtn);
        buttons.add(endBtn);
        buttons.add(historyBtn);
        buttons.add(logBtn);

        riskLabel.setOpaque(true);
        riskLabel.setForeground(Color.WHITE);
        riskLabel.setFont(riskLabel.getFont().deriveFont(Font.BOLD, 18f));
        riskLabel.setBorder(new EmptyBorder(8, 8, 8, 8));

        bottom.add(messageLabel);
        bottom.add(riskLabel);
        bottom.add(stats);
        bottom.add(loadBar);
        bottom.add(buttons);
        return bottom;
    }

    // small helpers for styling
    private Border card(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(200, 210, 220)), title),
                new EmptyBorder(6, 6, 6, 6));
    }

    private JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    private JPanel statCard(String name, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220)),
                new EmptyBorder(6, 10, 6, 10)));
        JLabel n = new JLabel(name);
        n.setForeground(Color.GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 18f));
        value.setForeground(BLUE);
        p.add(n);
        p.add(value);
        return p;
    }

    // the queue of vehicles waiting for the admin decision
    private JPanel buildQueuePanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(card("Vehicles waiting at the gate"));

        styleTable(queueTable);
        queueTable.getColumnModel().getColumn(0).setPreferredWidth(110);   // Type
        queueTable.getColumnModel().getColumn(1).setPreferredWidth(120);   // Plate
        queueTable.getColumnModel().getColumn(2).setPreferredWidth(170);   // Driver
        queueTable.getColumnModel().getColumn(3).setPreferredWidth(100);   // License
        // "No license" is shown in red so the admin can see it at once
        queueTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, focus, r, c);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                boolean noLicense = c == 3 && String.valueOf(val).equals("No license");
                if (noLicense) {
                    setForeground(RED);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (!sel) {
                    setForeground(Color.BLACK);      // renderer is shared, so reset the color
                }
                return this;
            }
        });
        panel.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        boardBtn = makeButton("Board Selected", GREEN);
        rejectBtn = makeButton("Reject Selected", RED);
        boardBtn.addActionListener(e -> boardSelected());
        rejectBtn.addActionListener(e -> rejectSelected());

        JPanel placeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        placeRow.setOpaque(false);
        placeRow.add(new JLabel("Place on deck:"));
        placeRow.add(zoneBox);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(boardBtn);
        buttonRow.add(rejectBtn);

        JPanel bar = new JPanel(new GridLayout(2, 1, 0, 6));
        bar.setOpaque(false);
        bar.add(placeRow);
        bar.add(buttonRow);
        panel.add(bar, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(560, 300));
        return panel;
    }

    private JPanel buildRejectedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(card("Vehicles rejected by the admin"));
        styleTable(rejectedTable);
        rejectedTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        rejectedTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        panel.add(new JScrollPane(rejectedTable), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(560, 300));
        return panel;
    }

    // same look for the queue table and the rejected table
    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(187, 222, 251));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader head = t.getTableHeader();
        head.setBackground(BLUE);
        head.setForeground(Color.WHITE);
        head.setFont(head.getFont().deriveFont(Font.BOLD));
    }

    private JPanel buildDeckPanel() {
        JPanel grid = new JPanel(new GridLayout(3, 3, 6, 6));
        grid.setOpaque(false);
        for (int i = 0; i < 9; i++) {
            zoneCells[i] = new JLabel("", SwingConstants.CENTER);
            zoneCells[i].setOpaque(true);
            zoneCells[i].setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220)));
            grid.add(zoneCells[i]);
        }
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(card("Top view of the ferry"));
        panel.add(new JLabel("FRONT (bow)", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JLabel("BACK (stern)", SwingConstants.CENTER), BorderLayout.SOUTH);
        panel.add(new JLabel("<html>L<br>E<br>F<br>T</html>"), BorderLayout.WEST);
        panel.add(new JLabel("<html>R<br>I<br>G<br>H<br>T</html>"), BorderLayout.EAST);
        panel.add(grid, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(560, 300));
        return panel;
    }

    // redraws the 9 zones with the plates and weight placed in each
    private void updateDeck() {
        for (int z = 1; z <= 9; z++) {
            String plates = "";
            for (Vehicle v : ferry.getVehicles()) {
                if (v.getZone() == z) plates += v.getPlate().replace("<", "&lt;") + "<br>";
            }
            double w = ferry.getZoneWeight(z);
            String text = "<html><div style='text-align:center'><b>Zone " + z + "</b><br>"
                    + plates + (w > 0 ? String.format("%,.0f kg", w) : "empty") + "</div></html>";
            zoneCells[z - 1].setText(text);
            zoneCells[z - 1].setBackground(w == 0 ? Color.WHITE : new Color(187, 222, 251));
        }
    }

    // ---------- actions ----------
    private Vehicle makeVehicle(String type, String plate, String driver, boolean ok) {
        switch (type) {
            case "Motorcycle":        return new Motorcycle(plate, driver, ok);
            case "CNG Auto-rickshaw": return new CNG(plate, driver, ok);
            case "Private Car":       return new Car(plate, driver, ok);
            case "Microbus":          return new Microbus(plate, driver, ok);
            case "Pickup":            return new Pickup(plate, driver, ok);
            case "Bus":               return new Bus(plate, driver, ok);
            default:                  return new Truck(plate, driver, ok);
        }
    }

    // ----- admin login -----
    private void loginOrLogout() {
        if (admin.isLoggedIn()) {
            AdminLog.write(admin.getName(), "LOGOUT");
            admin.logout();
            setAdminMode(false);
            showMessage("Admin logged out.", true);
            return;
        }
        JTextField userField = new JTextField(12);
        JPasswordField passField = new JPasswordField(12);
        JPanel p = new JPanel(new GridLayout(4, 1, 4, 4));
        p.add(new JLabel("Username"));
        p.add(userField);
        p.add(new JLabel("Password"));
        p.add(passField);
        int ok = JOptionPane.showConfirmDialog(this, p, "Admin Login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        if (admin.login(userField.getText().trim(), new String(passField.getPassword()))) {
            AdminLog.write(admin.getName(), "LOGIN");
            setAdminMode(true);
            showMessage("Welcome, " + admin.getName() + ". Add vehicles, then board or reject them.", true);
        } else {
            AdminLog.write("unknown", "FAILED LOGIN attempt");
            showMessage("Wrong username or password.", false);
        }
    }

    // locks or unlocks everything that only the admin may use
    private void setAdminMode(boolean on) {
        for (JComponent c : adminControls) c.setEnabled(on);
        loginBtn.setText(on ? "Logout" : "Admin Login");
        loginBtn.setBackground(on ? RED : GREEN);
        adminLabel.setText(on ? "Admin: " + admin.getName() : "Not logged in");
    }

    // ----- step 1: admin adds a vehicle to the gate queue (it is verified at once) -----
    private void addToQueue() {
        if (!admin.isLoggedIn()) return;
        String plate = plateField.getText().trim();
        String driver = driverField.getText().trim();
        if (plate.isEmpty() || driver.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter plate number and driver name.");
            return;
        }
        Vehicle v = makeVehicle((String) typeBox.getSelectedItem(), plate, driver,
                                licenseBox.isSelected());
        gate.add(v);

        String license = v.isLicenseValid() ? "has license" : "NO license";
        AdminLog.write(admin.getName(), "ADDED " + v.getType() + " " + plate + " (" + license + ")");
        showMessage("ADDED: " + v.getType() + " " + plate + " (" + license + "). Now board or reject it.",
                    v.isLicenseValid());

        plateField.setText("");
        driverField.setText("");
        licenseBox.setSelected(true);
        plateField.requestFocusInWindow();
        refreshQueue();
        int last = queueTable.convertRowIndexToView(gate.getWaiting().size() - 1);
        queueTable.setRowSelectionInterval(last, last);      // select the new vehicle
        tabs.setSelectedIndex(0);
    }

    // returns the vehicle selected in the gate queue (or null)
    private Vehicle selectedWaiting() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle in the Gate queue first.");
            return null;
        }
        return gate.getWaiting().get(queueTable.convertRowIndexToModel(row));   // table can be sorted
    }

    // ----- step 2a: admin boards the selected vehicle -----
    private void boardSelected() {
        Vehicle v = selectedWaiting();
        if (v == null) return;
        String result = authority.board(v, gate, ferry, zoneBox.getSelectedIndex() + 1);
        boolean boarded = result.startsWith("BOARDED");
        boolean unsafe = ferry.getRiskLevel().equals("RISK");
        if (boarded && unsafe) result += "  - UNSAFE placement!";
        showMessage(result, boarded && !unsafe);
        AdminLog.write(admin.getName(), result);

        refreshQueue();
        refreshTable();
        updateStatus();
    }

    // ----- step 2b: admin rejects the selected vehicle and gives a reason -----
    private void rejectSelected() {
        Vehicle v = selectedWaiting();
        if (v == null) return;
        String reason = v.isLicenseValid() ? "Rejected by admin" : "Driver has no valid license";
        String input = (String) JOptionPane.showInputDialog(this,
                "Reason for rejecting " + v.getPlate() + ":", "Reject vehicle",
                JOptionPane.PLAIN_MESSAGE, null, null, reason);
        if (input == null) return;                          // admin pressed Cancel
        if (!input.trim().isEmpty()) reason = input.trim();

        authority.reject(v, gate, reason);
        String text = "REJECTED: " + v.getType() + " " + v.getPlate() + " - " + reason;
        showMessage(text, false);
        AdminLog.write(admin.getName(), text);
        refreshQueue();
        refreshRejected();
    }

    private void showAdminLog() {
        JTextArea area = new JTextArea(AdminLog.read(), 18, 60);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Admin Log", JOptionPane.PLAIN_MESSAGE);
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle in the table first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);   // needed because the table can be sorted
        Vehicle v = ferry.getVehicles().get(modelRow);
        ferry.remove(v);
        showMessage("REMOVED: " + v.getType() + " " + v.getPlate(), true);
        AdminLog.write(admin.getName(), "REMOVED " + v.getType() + " " + v.getPlate() + " from the ferry");
        refreshTable();
        updateStatus();
    }

    private void endTrip() {
        if (ferry.getVehicleCount() == 0) {
            JOptionPane.showMessageDialog(this, "No vehicles on the ferry. Nothing to save.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Save this trip and start a new one?", "End trip",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            TripHistory.save(ferry);
            AdminLog.write(admin.getName(), "TRIP ENDED with " + ferry.getVehicleCount() + " vehicles");
            ferry.reset();
            showMessage("Trip saved to trips.txt. New trip started.", true);
            refreshTable();
            updateStatus();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the trip: " + e.getMessage());
        }
    }

    private void showHistory() {
        JTextArea area = new JTextArea(TripHistory.read(), 18, 50);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Trip History", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- helpers ----------
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : ferry.getVehicles()) {
            tableModel.addRow(new Object[]{v.getType(), v.getPlate(), v.getDriver(), v.getZone(),
                                           (int) v.getWeight(), v.getToll()});
        }
    }

    private void refreshQueue() {
        queueModel.setRowCount(0);
        for (Vehicle v : gate.getWaiting()) {
            queueModel.addRow(new Object[]{v.getType(), v.getPlate(), v.getDriver(),
                                           v.isLicenseValid() ? "Valid" : "No license"});
        }
        tabs.setTitleAt(0, "Gate queue (" + gate.getWaiting().size() + ")");
    }

    private void refreshRejected() {
        rejectedModel.setRowCount(0);
        for (Vehicle v : gate.getRejected()) {
            rejectedModel.addRow(new Object[]{v.getType(), v.getPlate(), v.getDriver(), v.getRejectReason()});
        }
        tabs.setTitleAt(3, "Rejected (" + gate.getRejected().size() + ")");
    }

    private void showMessage(String text, boolean good) {
        messageLabel.setText(text);
        messageLabel.setForeground(good ? GREEN : RED);
    }

    // shows the weight and toll of the selected type before boarding
    private void updatePreview() {
        Vehicle sample = makeVehicle((String) typeBox.getSelectedItem(), "", "", true);
        previewLabel.setText("Weight " + (int) sample.getWeight() + " kg  |  Toll "
                + sample.getToll() + " Tk");
    }

    private void updateStatus() {
        int percent = (int) (ferry.getCurrentWeight() * 100 / ferry.getMaxWeight());
        loadBar.setValue(percent);
        loadBar.setString(percent + "% full");
        if (percent >= 90)      loadBar.setForeground(RED);
        else if (percent >= 70) loadBar.setForeground(ORANGE);
        else                    loadBar.setForeground(GREEN);

        riskLabel.setText("Deck balance - " + ferry.getBalanceMessage());
        String level = ferry.getRiskLevel();
        riskLabel.setBackground(level.equals("SAFE") ? GREEN : level.equals("WARNING") ? ORANGE : RED);
        updateDeck();

        vehiclesValue.setText(String.valueOf(ferry.getVehicleCount()));
        loadValue.setText(String.format("%,.0f / %,.0f kg",
                ferry.getCurrentWeight(), ferry.getMaxWeight()));
        tollValue.setText(ferry.getTotalToll() + " Tk");
    }
}
package app;
import DB.DBCon;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Vector;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.util.Date;
/**
 *
 * @author siddharth
 */
public class MainWindow extends javax.swing.JFrame {
    private int userId;
    /**
     * Creates new form Film_Fleet
     */
    public MainWindow() {
        initComponents();
        jTable9.setModel(new javax.swing.table.DefaultTableModel(
        new Object[][]{},
        new String[]{"Category", "Title", "Price", "Quantity", "Subtotal"}
));
    setupListeners();
    }
    
    private javax.swing.JTextField jTextFieldDate;
    String user;
    int invc;
    String role; 
    
    public MainWindow(String user, int userId) {
    initComponents();
    this.user = user;
}
private void setupListeners() {
    // Trigger customer name fetch when mobile/customer number field loses focus
    jButton31.addActionListener(e -> addToCart());
    jButton28.addActionListener(e -> clearForm());

    jTextField36.addFocusListener(new java.awt.event.FocusAdapter() {
        public void focusLost(java.awt.event.FocusEvent evt) {
            fetchCustomerName();
        }
        
    });

    // ✅ Trigger price fetch when title field loses focus
    jTextField35.addFocusListener(new java.awt.event.FocusAdapter() {
        public void focusLost(java.awt.event.FocusEvent evt) {
            fetchPrice();
        }
    });

    // Generate bill and print handlers
    jButton32.addActionListener(e -> generateBill());
    jButton33.addActionListener(evt -> printBill());
}
    
    public MainWindow(String user) {
    initComponents();
        this.user = user;
        setTitle("Welcome : " + user);     
    }
    
public MainWindow(String user, String role) {
    initComponents(); // Initialize the UI

    this.user = user;
    this.role = role;

    setTitle("Welcome : " + user);

    // Set up table model
    jTable9.setModel(new javax.swing.table.DefaultTableModel(
        new Object[][]{},
        new String[]{"Category", "Title", "Price", "Quantity", "Subtotal"}
    ));

    // Auto-fill today's date
    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
    String today = sdf.format(new java.util.Date());
    jTextField34.setText(today);
    jTextField34.setEditable(false);  // prevent editing

    // Apply permissions based on user role
    applyRolePermissions();

    // Set up field listeners (custom logic)
    setupListeners();
}


private void applyRolePermissions() {
    if (!"admin".equalsIgnoreCase(role)) {
        // Restrict these only to admins
        jMenu1.setEnabled(true);  // Inventory
        jMenu2.setEnabled(false);  // Account
        jMenu3.setEnabled(false); // Reports
        jMenu4.setEnabled(true); // Reports
        jMenu5.setEnabled(true); // Reset
        jMenuItem11.setEnabled(true);
        // You can hide the full menu as well if necessary:
        // jMenu3.setVisible(false);  // Inventory Menu
        // jMenu2.setVisible(false);  // Reports Menu
    }
}

private void fetchCustomerName() {
    String input = jTextField36.getText().trim();
    if (input.isEmpty()) {
        jTextField37.setText("");
        return;
    }
    try {
        Connection con = new DBCon().con;
        PreparedStatement ps = con.prepareStatement("SELECT cust_name FROM customer_mstr WHERE cust_id = ? OR mobile = ?");
        ps.setString(1, input);
        ps.setString(2, input);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            jTextField37.setText(rs.getString("cust_name"));
        } else {
            jTextField37.setText("Unknown");
        }

    } catch (Exception e) {
        e.printStackTrace();
        jTextField37.setText("Error");
    }
}

    
private void fetchPrice() {
    String title = jTextField35.getText().trim();
    String category = (String) jComboBox10.getSelectedItem();

    if (title.isEmpty() || category == null || category.equals("Select")) {
        jTextField38.setText(""); // reset price field
        return;
    }

    try {
        Connection con = new DB.DBCon().con;

        PreparedStatement ps = con.prepareStatement(
            "SELECT price FROM album_mstr WHERE LOWER(TRIM(title)) = LOWER(?) AND LOWER(TRIM(type)) = LOWER(?)"
        );
        ps.setString(1, title);
        ps.setString(2, category);

        System.out.println("DEBUG: Running query with title = " + title + ", category = " + category);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            double price = rs.getDouble("price");
            jTextField38.setText(String.valueOf(price));
        } else {
            jTextField38.setText("0.0");
            System.out.println("DEBUG: No match found for title='" + title + "', type='" + category + "'");
        }

    } catch (Exception e) {
        e.printStackTrace();
        jTextField38.setText("Error");
    }
}


private void addToCart() {
    fetchPrice(); // ✅ Force update price before using

    String category = (String) jComboBox10.getSelectedItem();
    String title = jTextField35.getText().trim();
    int qty;
    double price;

    try {
        qty = Integer.parseInt(jTextField39.getText().trim());
        price = Double.parseDouble(jTextField38.getText().trim());

        if (qty <= 0 || price <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity and price must be greater than zero.");
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Invalid quantity or price.");
        return;
    }

    double subtotal = qty * price;

    DefaultTableModel model = (DefaultTableModel) jTable9.getModel();
    model.addRow(new Object[]{category, title, price, qty, subtotal});

    updateTotal(); // ✅ Refresh total label
    JOptionPane.showMessageDialog(this, "Item added to cart!");

}
private void clearForm() {
    jComboBox10.setSelectedIndex(0);
    jTextField35.setText("");
    jTextField38.setText("");
    jTextField39.setText("");
}


private void updateTotal() {
    DefaultTableModel model = (DefaultTableModel) jTable9.getModel();
    double total = 0;

    for (int i = 0; i < model.getRowCount(); i++) {
        try {
            double subtotal = Double.parseDouble(model.getValueAt(i, 4).toString());
            total += subtotal;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    jLabel101.setText("₹ " + String.format("%.2f", total));
}



private void generateBill() {
    try {
        // Validate inputs
        String input = jTextField36.getText().trim();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Customer ID or Mobile.");
            return;
        }

        // Step 1: Get customer ID
        Connection con = new DBCon().con;
        PreparedStatement psCust = con.prepareStatement(
            "SELECT cust_id FROM customer_mstr WHERE cust_id = ? OR mobile = ?"
        );
        psCust.setString(1, input);
        psCust.setString(2, input);
        ResultSet rsCust = psCust.executeQuery();

        int custId = -1;
        if (rsCust.next()) {
            custId = rsCust.getInt("cust_id");
        } else {
            JOptionPane.showMessageDialog(this, "Customer not found.");
            return;
        }

        // Step 2: Get total
        String totalStr = jLabel101.getText().replace("₹", "").trim();
        if (totalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Total is empty.");
            return;
        }
        double total = Double.parseDouble(totalStr);

        /* Step 3: Insert invoice
        if (createdById == -1) {
            JOptionPane.showMessageDialog(this, "User not set. Please log in properly.");
            return;
        }
        */PreparedStatement psInsertInvoice = con.prepareStatement(
            "INSERT INTO invoice_mstr (cust_id, invoice_date, total_amount, created_by) VALUES (?, NOW(), ?, ?)",
            PreparedStatement.RETURN_GENERATED_KEYS
        );
        psInsertInvoice.setInt(1, custId);
        psInsertInvoice.setDouble(2, total);
        psInsertInvoice.setString(3, "emp"); // ✅ Set default created_by as 'emp'

        //psInsertInvoice.setInt(3, currentUserId); // ✅ use the correct user ID

        psInsertInvoice.executeUpdate();
        ResultSet rsInvoice = psInsertInvoice.getGeneratedKeys();
        int invoiceId = -1;
        if (rsInvoice.next()) {
            invoiceId = rsInvoice.getInt(1);
            jTextField33.setText(String.valueOf(invoiceId));
        } else {
            JOptionPane.showMessageDialog(this, "Invoice generation failed.");
            return;
        }

        // Step 4: Insert items into sales_details
        DefaultTableModel model = (DefaultTableModel) jTable9.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            String title = model.getValueAt(i, 1).toString();
            int qty = Integer.parseInt(model.getValueAt(i, 3).toString());
            double price = Double.parseDouble(model.getValueAt(i, 2).toString());
            double subtotal = Double.parseDouble(model.getValueAt(i, 4).toString());

            // Get album_id
            PreparedStatement psAlbum = con.prepareStatement("SELECT album_id FROM album_mstr WHERE title = ?");
            psAlbum.setString(1, title);
            ResultSet rsAlbum = psAlbum.executeQuery();
            int albumId = -1;
            if (rsAlbum.next()) {
                albumId = rsAlbum.getInt("album_id");
            } else {
                continue; // skip if not found
            }
            // Insert sales detail
            PreparedStatement psSale = con.prepareStatement(
                "INSERT INTO sales_details (invoice_id, album_id, quantity, price, total) VALUES (?, ?, ?, ?, ?)"
            );
            psSale.setInt(1, invoiceId);
            psSale.setInt(2, albumId);
            psSale.setInt(3, qty);
            psSale.setDouble(4, price);
            psSale.setDouble(5, subtotal);
            psSale.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, "Bill Generated. Invoice ID: " + invoiceId);
        model.setRowCount(0); // clear table
        jLabel101.setText("₹ 0.00"); // reset total

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error generating bill: " + e.getMessage());
    }
}



private void printBill() {
    jButton33.addActionListener(evt -> printBill());
    try {
        boolean printed = jTable9.print();
        if (!printed) {
            JOptionPane.showMessageDialog(this, "Print cancelled.");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Print failed: " + e.getMessage());
    }
}


    
    private void loadTodaysSales() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"Invoice ID", "Time", "Customer", "Amount"}, 0);
    jTable4.setModel(model);
    double grandTotal = 0;

    try {
        Connection con = new DB.DBCon().con;

        String sql = 
            "SELECT i.invoice_id, " +
            "       DATE_FORMAT(i.invoice_date, '%H:%i') AS time, " +
            "       COALESCE(c.cust_name, 'Walk-in') AS customer, " +
            "       i.total_amount " +
            "FROM invoice_mstr i " +
            "LEFT JOIN customer_mstr c ON i.cust_id = c.cust_id " +
            "WHERE DATE(i.invoice_date) = CURDATE() " +
            "ORDER BY i.invoice_id DESC";


        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int invId = rs.getInt("invoice_id");
            String time = rs.getString("time");
            String name = rs.getString("customer");
            double amount = rs.getDouble("total_amount");

            model.addRow(new Object[]{invId, time, name, amount});
            grandTotal += amount;
        }

        jTextField31.setText(String.format("₹ %.2f", grandTotal));

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        ex.printStackTrace();
    }
}

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainWindow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainWindow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainWindow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainWindow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainWindow().setVisible(true);
            }
        });
    }
    private void loadLastInvoice() {
    try {
        DB.DBCon db = new DB.DBCon();

        // Step 1: Find the latest invoice
        String sql1 = "SELECT * FROM invoice_mstr ORDER BY invoice_id DESC LIMIT 1";
        PreparedStatement ps1 = db.con.prepareStatement(sql1);
        ResultSet rs1 = ps1.executeQuery();

        if (!rs1.next()) {
            jTextArea3.setText("No invoices found.");
            return;
        }

        int invoiceId = rs1.getInt("invoice_id");
        Timestamp date = rs1.getTimestamp("invoice_date");
        int custId = rs1.getInt("cust_id");
        double total = rs1.getDouble("total_amount");

        // Step 2: Get customer info
        String custName = "Walk-in";
        String mobile = "-";
        if (custId > 0) {
            PreparedStatement psCust = db.con.prepareStatement(
                "SELECT cust_name, mobile FROM customer_mstr WHERE cust_id=?");
            psCust.setInt(1, custId);
            ResultSet rc = psCust.executeQuery();
            if (rc.next()) {
                custName = rc.getString("cust_name");
                mobile = rc.getString("mobile");
            }
        }

        // Step 3: Get album items
        PreparedStatement ps2 = db.con.prepareStatement(
            "SELECT a.title, d.quantity, d.price, d.total " +
            "FROM sales_details d JOIN album_mstr a ON d.album_id = a.album_id " +
            "WHERE d.invoice_id = ?");
        ps2.setInt(1, invoiceId);
        ResultSet rs2 = ps2.executeQuery();

        // Step 4: Format into txtInvoice
        StringBuilder sb = new StringBuilder();
        sb.append("********* FILM FLEET *********\n");
        sb.append("Invoice ID  : ").append(invoiceId).append("\n");
        sb.append("Date        : ").append(date).append("\n");
        sb.append("Customer    : ").append(custName).append("\n");
        sb.append("Mobile No   : ").append(mobile).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %5s %7s %8s\n", "Album", "Qty", "Price", "Total"));

        while (rs2.next()) {
            String title = rs2.getString("title");
            int qty = rs2.getInt("quantity");
            double price = rs2.getDouble("price");
            double lineTotal = rs2.getDouble("total");

            sb.append(String.format("%-20s %5d %7.2f %8.2f\n", title, qty, price, lineTotal));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Grand Total : ₹%.2f\n", total));
        sb.append("***************************************\n");

        jTextArea3.setText(sb.toString());

    } catch (Exception ex) {
        jTextArea3.setText("Error loading invoice:\n" + ex.getMessage());
        ex.printStackTrace();
    }
}
private void exportToCSV(JTable table) {
    JFileChooser fc = new JFileChooser();
    fc.setDialogTitle("Save report as CSV");
    int result = fc.showSaveDialog(this);
    if (result != JFileChooser.APPROVE_OPTION) {
        jLabel53.setText("Export cancelled.");
        return;
    }

    File file = fc.getSelectedFile();
    if (!file.getName().toLowerCase().endsWith(".csv")) {
        file = new File(file.getAbsolutePath() + ".csv");
    }

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
        DefaultTableModel model = (DefaultTableModel) jTable5.getModel();
        int colCount = model.getColumnCount();
        int rowCount = model.getRowCount();

        // Write header
        for (int c = 0; c < colCount; c++) {
            bw.write(model.getColumnName(c));
            if (c < colCount - 1) bw.write(",");
        }
        bw.newLine();

        // Write data
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                Object value = model.getValueAt(r, c);
                bw.write(escapeCSV(value));
                if (c < colCount - 1) bw.write(",");
            }
            bw.newLine();
        }

        jLabel53.setText("Report saved to: " + file.getAbsolutePath());

    } catch (Exception ex) {
        jLabel53.setText("Export failed: " + ex.getMessage());
        ex.printStackTrace();
    }
}
private String escapeCSV(Object val) {
    if (val == null) return "";
    String str = val.toString();
    if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
        str = "\"" + str.replace("\"", "\"\"") + "\"";
    }
    return str;
}
private void loadLowStockReport() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"Album ID", "Title", "Genre", "Price", "Stock"}, 0);
    jTable6.setModel(model);

    try {
        Connection con = new DB.DBCon().con;

        String sql = "SELECT album_id, title, genre, price, stock FROM album_mstr WHERE stock < 5 ORDER BY stock ASC";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int aid = rs.getInt("album_id");
            String title = rs.getString("title");
            String genre = rs.getString("genre");
            double price = rs.getDouble("price");
            int stock = rs.getInt("stock");

            model.addRow(new Object[]{aid, title, genre, price, stock});
        }

        jLabel54.setText("Loaded " + model.getRowCount() + " low-stock item(s).");

    } catch (Exception ex) {
        jLabel54.setText("Error loading low stock report: " + ex.getMessage());
        ex.printStackTrace();
    }
}
private void loadMonthlySales() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"Invoice ID", "Date", "Customer", "Amount"}, 0);
    
    jTable7.setModel(model);
    double monthlyTotal = 0;

    try {
        Connection con = new DB.DBCon().con;

        String sql = "SELECT i.invoice_id, DATE(i.invoice_date) AS date, " +
                     "COALESCE(c.cust_name, 'Walk-in') AS customer, " +
                     "i.total_amount " +
                     "FROM invoice_mstr i " +
                     "LEFT JOIN customer_mstr c ON i.cust_id = c.cust_id " +
                     "WHERE MONTH(i.invoice_date) = MONTH(CURDATE()) " +
                     "AND YEAR(i.invoice_date) = YEAR(CURDATE()) " +
                     "ORDER BY i.invoice_date DESC";

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int id = rs.getInt("invoice_id");
            Date date = rs.getDate("date");
            String cust = rs.getString("customer");
            double amt = rs.getDouble("total_amount");

            model.addRow(new Object[]{id, date, cust, amt});
            monthlyTotal += amt;
        }

        jTextField32.setText("₹ " + String.format("%.2f", monthlyTotal));
        jLabel56.setText("Loaded " + model.getRowCount() + " monthly invoice(s).");
    } catch (Exception ex) {
        jLabel56.setText("Error: " + ex.getMessage());
        ex.printStackTrace();
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem16 = new javax.swing.JMenuItem();
        jDesktopPane1 = new javax.swing.JDesktopPane();
        album_add = new javax.swing.JInternalFrame();
        jDesktopPane2 = new javax.swing.JDesktopPane();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jComboBox2 = new javax.swing.JComboBox();
        jComboBox3 = new javax.swing.JComboBox();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jTextField7 = new javax.swing.JTextField();
        jTextField8 = new javax.swing.JTextField();
        jLabel45 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        album_update = new javax.swing.JInternalFrame();
        jDesktopPane3 = new javax.swing.JDesktopPane();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jComboBox4 = new javax.swing.JComboBox();
        jTextField10 = new javax.swing.JTextField();
        jTextField11 = new javax.swing.JTextField();
        jTextField12 = new javax.swing.JTextField();
        jComboBox5 = new javax.swing.JComboBox();
        jComboBox6 = new javax.swing.JComboBox();
        jTextField13 = new javax.swing.JTextField();
        jTextField14 = new javax.swing.JTextField();
        jTextField15 = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea2 = new javax.swing.JTextArea();
        jTextField16 = new javax.swing.JTextField();
        jTextField17 = new javax.swing.JTextField();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel46 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        album_delete = new javax.swing.JInternalFrame();
        jDesktopPane4 = new javax.swing.JDesktopPane();
        jLabel26 = new javax.swing.JLabel();
        jTextField18 = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jCheckBox1 = new javax.swing.JCheckBox();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jLabel47 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        cust_add = new javax.swing.JInternalFrame();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jTextField19 = new javax.swing.JTextField();
        jTextField20 = new javax.swing.JTextField();
        jTextField21 = new javax.swing.JTextField();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jLabel41 = new javax.swing.JLabel();
        jLabel82 = new javax.swing.JLabel();
        cust_update = new javax.swing.JInternalFrame();
        jDesktopPane8 = new javax.swing.JDesktopPane();
        jTextField22 = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        jButton11 = new javax.swing.JButton();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jTextField23 = new javax.swing.JTextField();
        jTextField24 = new javax.swing.JTextField();
        jTextField25 = new javax.swing.JTextField();
        jButton12 = new javax.swing.JButton();
        jLabel42 = new javax.swing.JLabel();
        jButton17 = new javax.swing.JButton();
        jLabel83 = new javax.swing.JLabel();
        cust_list = new javax.swing.JInternalFrame();
        jDesktopPane5 = new javax.swing.JDesktopPane();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel43 = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        cust_del = new javax.swing.JInternalFrame();
        jDesktopPane6 = new javax.swing.JDesktopPane();
        jLabel34 = new javax.swing.JLabel();
        jTextField26 = new javax.swing.JTextField();
        jButton13 = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jTextField27 = new javax.swing.JTextField();
        jTextField28 = new javax.swing.JTextField();
        jTextField29 = new javax.swing.JTextField();
        jCheckBox2 = new javax.swing.JCheckBox();
        jButton14 = new javax.swing.JButton();
        jButton15 = new javax.swing.JButton();
        jLabel44 = new javax.swing.JLabel();
        jLabel85 = new javax.swing.JLabel();
        bill_gen = new javax.swing.JInternalFrame();
        jDesktopPane12 = new javax.swing.JDesktopPane();
        jLabel95 = new javax.swing.JLabel();
        jComboBox10 = new javax.swing.JComboBox();
        jLabel96 = new javax.swing.JLabel();
        jTextField35 = new javax.swing.JTextField();
        jLabel97 = new javax.swing.JLabel();
        jTextField36 = new javax.swing.JTextField();
        jLabel98 = new javax.swing.JLabel();
        jTextField37 = new javax.swing.JTextField();
        jScrollPane12 = new javax.swing.JScrollPane();
        jTable9 = new javax.swing.JTable();
        jLabel99 = new javax.swing.JLabel();
        jTextField38 = new javax.swing.JTextField();
        jLabel100 = new javax.swing.JLabel();
        jLabel101 = new javax.swing.JLabel();
        jLabel102 = new javax.swing.JLabel();
        jTextField39 = new javax.swing.JTextField();
        jButton31 = new javax.swing.JButton();
        jButton32 = new javax.swing.JButton();
        jButton33 = new javax.swing.JButton();
        jLabel57 = new javax.swing.JLabel();
        jTextField33 = new javax.swing.JTextField();
        jButton28 = new javax.swing.JButton();
        jLabel58 = new javax.swing.JLabel();
        jTextField34 = new javax.swing.JTextField();
        jLabel59 = new javax.swing.JLabel();
        jLabel60 = new javax.swing.JLabel();
        view_today_sales = new javax.swing.JInternalFrame();
        jDesktopPane11 = new javax.swing.JDesktopPane();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jTextField31 = new javax.swing.JTextField();
        jButton22 = new javax.swing.JButton();
        jLabel51 = new javax.swing.JLabel();
        jLabel52 = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        print_last_invc = new javax.swing.JInternalFrame();
        jDesktopPane10 = new javax.swing.JDesktopPane();
        jPanel1 = new javax.swing.JPanel();
        jButton20 = new javax.swing.JButton();
        jButton21 = new javax.swing.JButton();
        jScrollPane8 = new javax.swing.JScrollPane();
        jTextArea3 = new javax.swing.JTextArea();
        jLabel87 = new javax.swing.JLabel();
        report_daily = new javax.swing.JInternalFrame();
        jDesktopPane9 = new javax.swing.JDesktopPane();
        jLabel49 = new javax.swing.JLabel();
        jButton19 = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jLabel50 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel89 = new javax.swing.JLabel();
        report_month = new javax.swing.JInternalFrame();
        jDesktopPane15 = new javax.swing.JDesktopPane();
        jScrollPane10 = new javax.swing.JScrollPane();
        jTable7 = new javax.swing.JTable();
        jButton26 = new javax.swing.JButton();
        jButton27 = new javax.swing.JButton();
        jTextField32 = new javax.swing.JTextField();
        jLabel55 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        jLabel90 = new javax.swing.JLabel();
        report_low = new javax.swing.JInternalFrame();
        jDesktopPane14 = new javax.swing.JDesktopPane();
        jScrollPane9 = new javax.swing.JScrollPane();
        jTable6 = new javax.swing.JTable();
        jButton24 = new javax.swing.JButton();
        jButton25 = new javax.swing.JButton();
        jLabel54 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        jLabel91 = new javax.swing.JLabel();
        export_csv = new javax.swing.JInternalFrame();
        jDesktopPane13 = new javax.swing.JDesktopPane();
        jScrollPane7 = new javax.swing.JScrollPane();
        jTable5 = new javax.swing.JTable();
        jButton23 = new javax.swing.JButton();
        jLabel53 = new javax.swing.JLabel();
        jLabel74 = new javax.swing.JLabel();
        jLabel75 = new javax.swing.JLabel();
        jLabel92 = new javax.swing.JLabel();
        user_add = new javax.swing.JInternalFrame();
        jDesktopPane7 = new javax.swing.JDesktopPane();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        jTextField30 = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel40 = new javax.swing.JLabel();
        jComboBox7 = new javax.swing.JComboBox();
        jButton16 = new javax.swing.JButton();
        jLabel48 = new javax.swing.JLabel();
        jButton18 = new javax.swing.JButton();
        jLabel93 = new javax.swing.JLabel();
        pswd_change = new javax.swing.JInternalFrame();
        jDesktopPane16 = new javax.swing.JDesktopPane();
        jLabel64 = new javax.swing.JLabel();
        jLabel65 = new javax.swing.JLabel();
        jLabel66 = new javax.swing.JLabel();
        jPasswordField2 = new javax.swing.JPasswordField();
        jPasswordField3 = new javax.swing.JPasswordField();
        jPasswordField4 = new javax.swing.JPasswordField();
        jButton30 = new javax.swing.JButton();
        jLabel67 = new javax.swing.JLabel();
        jLabel68 = new javax.swing.JLabel();
        jLabel69 = new javax.swing.JLabel();
        jLabel94 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel77 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuItem9 = new javax.swing.JMenuItem();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem14 = new javax.swing.JMenuItem();
        jMenuItem17 = new javax.swing.JMenuItem();
        jMenuItem15 = new javax.swing.JMenuItem();
        jMenu5 = new javax.swing.JMenu();
        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem19 = new javax.swing.JMenuItem();
        jMenuItem20 = new javax.swing.JMenuItem();

        jMenuItem16.setText("jMenuItem16");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jDesktopPane1.setBackground(new java.awt.Color(255, 255, 255));

        album_add.setClosable(true);
        album_add.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        album_add.setTitle("Add Album");
        album_add.setPreferredSize(new java.awt.Dimension(1100, 580));
        album_add.setVisible(false);

        jDesktopPane2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel1.setText("Type :");
        jDesktopPane2.add(jLabel1);
        jLabel1.setBounds(590, 40, 110, 40);

        jLabel2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel2.setText("Title :");
        jDesktopPane2.add(jLabel2);
        jLabel2.setBounds(90, 100, 100, 40);

        jLabel3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel3.setText("Artist/Singer:\t");
        jDesktopPane2.add(jLabel3);
        jLabel3.setBounds(90, 160, 110, 40);

        jLabel4.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel4.setText("Director:\t");
        jDesktopPane2.add(jLabel4);
        jLabel4.setBounds(90, 220, 100, 40);

        jLabel5.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel5.setText("Producer / Music :");
        jDesktopPane2.add(jLabel5);
        jLabel5.setBounds(90, 280, 150, 40);

        jLabel6.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel6.setText("Genre:");
        jDesktopPane2.add(jLabel6);
        jLabel6.setBounds(90, 340, 100, 40);

        jLabel7.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel7.setText("Release Year:");
        jDesktopPane2.add(jLabel7);
        jLabel7.setBounds(590, 100, 120, 40);

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel8.setText("Duration:");
        jDesktopPane2.add(jLabel8);
        jLabel8.setBounds(590, 160, 100, 40);

        jLabel9.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel9.setText("Price:\t");
        jDesktopPane2.add(jLabel9);
        jLabel9.setBounds(590, 220, 100, 40);

        jLabel10.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel10.setText("Stock Quantity:\t");
        jDesktopPane2.add(jLabel10);
        jLabel10.setBounds(590, 280, 130, 40);

        jLabel11.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel11.setText("Description/Remarks:\t");
        jDesktopPane2.add(jLabel11);
        jLabel11.setBounds(590, 340, 200, 40);

        jLabel12.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel12.setText("Language :");
        jDesktopPane2.add(jLabel12);
        jLabel12.setBounds(90, 400, 100, 40);

        jButton1.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton1.setText("SAVE");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jButton1);
        jButton1.setBounds(750, 470, 100, 40);

        jButton2.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton2.setText("CLEAR");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jButton2);
        jButton2.setBounds(900, 470, 110, 40);

        jComboBox1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Select", "Music", "Film", "Documentary", "Series", "ShortFilm" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jComboBox1);
        jComboBox1.setBounds(800, 40, 260, 40);

        jTextField1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane2.add(jTextField1);
        jTextField1.setBounds(250, 100, 260, 40);

        jTextField2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField2);
        jTextField2.setBounds(250, 160, 260, 40);

        jTextField3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField3);
        jTextField3.setBounds(250, 220, 260, 40);

        jTextField4.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField4);
        jTextField4.setBounds(250, 280, 260, 40);

        jComboBox2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Select", "Action", "Adventure", "Comedy", "Drama", "Horror", "Romantic", "Thriller", "ScienceFiction", "Mystery", "Musical", "Fantasy", "Historical", "Crime", "Animation", "Documentary", "Other" }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jComboBox2);
        jComboBox2.setBounds(250, 340, 260, 40);

        jComboBox3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Select", "Hindi", "English", "Tamil", "Telugu", "Kannada", "Malayalam", "Punjabi", "Marathi", "Gujarati", "Bengali", "Urdu", "Korean", "Japanese", "Spanish", "French", "Other" }));
        jDesktopPane2.add(jComboBox3);
        jComboBox3.setBounds(250, 400, 260, 40);

        jTextField5.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane2.add(jTextField5);
        jTextField5.setBounds(800, 100, 260, 40);

        jTextField6.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField6);
        jTextField6.setBounds(800, 160, 260, 40);

        jScrollPane1.setAutoscrolls(true);

        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        jDesktopPane2.add(jScrollPane1);
        jScrollPane1.setBounds(800, 340, 260, 111);

        jTextField7.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField7ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField7);
        jTextField7.setBounds(800, 220, 260, 40);

        jTextField8.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField8ActionPerformed(evt);
            }
        });
        jDesktopPane2.add(jTextField8);
        jTextField8.setBounds(800, 280, 260, 40);

        jLabel45.setFont(new java.awt.Font("Georgia", 1, 30)); // NOI18N
        jLabel45.setText("Add Album");
        jDesktopPane2.add(jLabel45);
        jLabel45.setBounds(130, 10, 190, 70);

        jLabel79.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane2.add(jLabel79);
        jLabel79.setBounds(0, 0, 1090, 540);

        javax.swing.GroupLayout album_addLayout = new javax.swing.GroupLayout(album_add.getContentPane());
        album_add.getContentPane().setLayout(album_addLayout);
        album_addLayout.setHorizontalGroup(
            album_addLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane2)
        );
        album_addLayout.setVerticalGroup(
            album_addLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane2)
        );

        jDesktopPane1.add(album_add);
        album_add.setBounds(80, 60, 1100, 580);

        album_update.setClosable(true);
        album_update.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        album_update.setTitle("Update Album");
        album_update.setPreferredSize(new java.awt.Dimension(1100, 580));
        album_update.setVisible(false);

        jDesktopPane3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel13.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel13.setText("Search by Album ID or Title:");
        jDesktopPane3.add(jLabel13);
        jLabel13.setBounds(450, 30, 270, 40);

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel14.setText("Type :");
        jDesktopPane3.add(jLabel14);
        jLabel14.setBounds(70, 110, 49, 40);

        jLabel15.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel15.setText("Title :");
        jDesktopPane3.add(jLabel15);
        jLabel15.setBounds(70, 160, 46, 40);

        jLabel16.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel16.setText("Artist/Singer :");
        jDesktopPane3.add(jLabel16);
        jLabel16.setBounds(70, 210, 113, 40);

        jLabel17.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel17.setText("Director :");
        jDesktopPane3.add(jLabel17);
        jLabel17.setBounds(70, 260, 75, 40);

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel18.setText("Producer / Music Label :\t");
        jDesktopPane3.add(jLabel18);
        jLabel18.setBounds(70, 310, 196, 40);

        jLabel19.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel19.setText("Genre :\t");
        jDesktopPane3.add(jLabel19);
        jLabel19.setBounds(70, 360, 59, 40);

        jLabel20.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel20.setText("Language :");
        jDesktopPane3.add(jLabel20);
        jLabel20.setBounds(590, 110, 88, 40);

        jLabel21.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel21.setText("Release Year :");
        jDesktopPane3.add(jLabel21);
        jLabel21.setBounds(590, 160, 112, 40);

        jLabel22.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel22.setText("Duration :");
        jDesktopPane3.add(jLabel22);
        jLabel22.setBounds(590, 210, 82, 40);

        jLabel23.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel23.setText("Price :");
        jDesktopPane3.add(jLabel23);
        jLabel23.setBounds(590, 260, 50, 40);

        jLabel24.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel24.setText("Stock Quantity :\t");
        jDesktopPane3.add(jLabel24);
        jLabel24.setBounds(590, 310, 128, 40);

        jLabel25.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel25.setText("Description :\t");
        jDesktopPane3.add(jLabel25);
        jLabel25.setBounds(590, 360, 102, 40);

        jTextField9.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField9);
        jTextField9.setBounds(730, 30, 260, 40);

        jComboBox4.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "", "Music", "Film", "Documentary", "Series", "ShortFilm", "" }));
        jDesktopPane3.add(jComboBox4);
        jComboBox4.setBounds(300, 110, 250, 40);

        jTextField10.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField10);
        jTextField10.setBounds(300, 160, 250, 40);

        jTextField11.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField11);
        jTextField11.setBounds(300, 210, 250, 40);

        jTextField12.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField12);
        jTextField12.setBounds(300, 260, 250, 40);

        jComboBox5.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "", "Hindi", "English", "Tamil", "Telugu", "Kannada", "Malayalam", "Punjabi", "Marathi", "Gujarati", "Bengali", "Urdu", "Korean", "Japanese", "Spanish", "French", "Other" }));
        jComboBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox5ActionPerformed(evt);
            }
        });
        jDesktopPane3.add(jComboBox5);
        jComboBox5.setBounds(740, 110, 250, 40);

        jComboBox6.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "", "Action", "Adventure", "Comedy", "Drama", "Horror", "Romantic", "Thriller", "ScienceFiction", "Mystery", "Musical", "Fantasy", "Historical", "Crime", "Animation", "Documentary", "Other" }));
        jDesktopPane3.add(jComboBox6);
        jComboBox6.setBounds(300, 360, 250, 40);

        jTextField13.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField13);
        jTextField13.setBounds(300, 310, 250, 40);

        jTextField14.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField14);
        jTextField14.setBounds(740, 160, 250, 40);

        jTextField15.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField15);
        jTextField15.setBounds(740, 210, 250, 40);

        jTextArea2.setColumns(20);
        jTextArea2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextArea2.setRows(5);
        jScrollPane2.setViewportView(jTextArea2);

        jDesktopPane3.add(jScrollPane2);
        jScrollPane2.setBounds(740, 360, 250, 111);

        jTextField16.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField16);
        jTextField16.setBounds(740, 260, 250, 40);

        jTextField17.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane3.add(jTextField17);
        jTextField17.setBounds(740, 310, 250, 40);

        jButton3.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton3.setText("UPDATE");
        jButton3.setOpaque(false);
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jDesktopPane3.add(jButton3);
        jButton3.setBounds(230, 450, 130, 40);

        jButton4.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton4.setText("CLEAR");
        jButton4.setOpaque(false);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jDesktopPane3.add(jButton4);
        jButton4.setBounds(430, 450, 120, 40);

        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/search.png"))); // NOI18N
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jDesktopPane3.add(jButton5);
        jButton5.setBounds(1010, 30, 40, 40);

        jLabel46.setFont(new java.awt.Font("Georgia", 1, 30)); // NOI18N
        jLabel46.setText("Update Album");
        jDesktopPane3.add(jLabel46);
        jLabel46.setBounds(70, 20, 310, 60);

        jLabel80.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane3.add(jLabel80);
        jLabel80.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout album_updateLayout = new javax.swing.GroupLayout(album_update.getContentPane());
        album_update.getContentPane().setLayout(album_updateLayout);
        album_updateLayout.setHorizontalGroup(
            album_updateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane3)
        );
        album_updateLayout.setVerticalGroup(
            album_updateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane3)
        );

        jDesktopPane1.add(album_update);
        album_update.setBounds(80, 60, 1100, 580);

        album_delete.setClosable(true);
        album_delete.setTitle("Delete Album");
        album_delete.setPreferredSize(new java.awt.Dimension(1100, 580));
        album_delete.setVisible(false);

        jDesktopPane4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel26.setText("Enter Album ID or Title:\t");
        jDesktopPane4.add(jLabel26);
        jLabel26.setBounds(410, 30, 194, 40);

        jTextField18.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField18.setOpaque(false);
        jDesktopPane4.add(jTextField18);
        jTextField18.setBounds(630, 30, 280, 40);

        jButton6.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/search.png"))); // NOI18N
        jButton6.setText("Search");
        jButton6.setOpaque(false);
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jDesktopPane4.add(jButton6);
        jButton6.setBounds(930, 30, 140, 40);

        jTable1.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable1.setToolTipText("");
        jTable1.setAutoscrolls(false);
        jTable1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jTable1.setRowHeight(25);
        jTable1.setRowMargin(2);
        jScrollPane3.setViewportView(jTable1);

        jDesktopPane4.add(jScrollPane3);
        jScrollPane3.setBounds(0, 110, 1080, 250);

        jCheckBox1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jCheckBox1.setText("Confirm Deletion");
        jCheckBox1.setOpaque(false);
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });
        jDesktopPane4.add(jCheckBox1);
        jCheckBox1.setBounds(110, 410, 171, 40);

        jButton7.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton7.setText("Delete Album\t");
        jButton7.setOpaque(false);
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        jDesktopPane4.add(jButton7);
        jButton7.setBounds(330, 410, 159, 40);

        jButton8.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton8.setText("CANCEL");
        jButton8.setOpaque(false);
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jDesktopPane4.add(jButton8);
        jButton8.setBounds(840, 410, 130, 40);

        jLabel47.setFont(new java.awt.Font("Georgia", 1, 30)); // NOI18N
        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel47.setText("Delete Album");
        jDesktopPane4.add(jLabel47);
        jLabel47.setBounds(0, 10, 360, 70);

        jLabel81.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane4.add(jLabel81);
        jLabel81.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout album_deleteLayout = new javax.swing.GroupLayout(album_delete.getContentPane());
        album_delete.getContentPane().setLayout(album_deleteLayout);
        album_deleteLayout.setHorizontalGroup(
            album_deleteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane4)
        );
        album_deleteLayout.setVerticalGroup(
            album_deleteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane4)
        );

        jDesktopPane1.add(album_delete);
        album_delete.setBounds(80, 60, 1100, 580);

        cust_add.setClosable(true);
        cust_add.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        cust_add.setTitle("Add Customer");
        cust_add.setPreferredSize(new java.awt.Dimension(1100, 580));
        cust_add.setVisible(false);
        cust_add.getContentPane().setLayout(null);

        jLabel27.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel27.setText("Customer Name :");
        cust_add.getContentPane().add(jLabel27);
        jLabel27.setBounds(270, 180, 170, 40);

        jLabel28.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel28.setText("Mobile Number :");
        cust_add.getContentPane().add(jLabel28);
        jLabel28.setBounds(270, 260, 170, 40);

        jLabel29.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel29.setText("Email ID :");
        cust_add.getContentPane().add(jLabel29);
        jLabel29.setBounds(270, 340, 170, 40);

        jTextField19.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField19.setText(" ");
        jTextField19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField19ActionPerformed(evt);
            }
        });
        cust_add.getContentPane().add(jTextField19);
        jTextField19.setBounds(460, 180, 310, 40);

        jTextField20.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField20.setText(" ");
        cust_add.getContentPane().add(jTextField20);
        jTextField20.setBounds(460, 260, 310, 40);

        jTextField21.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField21.setText(" ");
        cust_add.getContentPane().add(jTextField21);
        jTextField21.setBounds(460, 340, 310, 40);

        jButton9.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton9.setText("SAVE ");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        cust_add.getContentPane().add(jButton9);
        jButton9.setBounds(330, 450, 150, 40);

        jButton10.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton10.setText("CLEAR");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });
        cust_add.getContentPane().add(jButton10);
        jButton10.setBounds(560, 450, 130, 40);

        jLabel41.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel41.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel41.setText("Add Customer ");
        cust_add.getContentPane().add(jLabel41);
        jLabel41.setBounds(0, 60, 1080, 90);

        jLabel82.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image2.jpg"))); // NOI18N
        cust_add.getContentPane().add(jLabel82);
        jLabel82.setBounds(0, 0, 1080, 540);

        jDesktopPane1.add(cust_add);
        cust_add.setBounds(80, 60, 1100, 580);

        cust_update.setClosable(true);
        cust_update.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        cust_update.setTitle("Update Customer");
        cust_update.setPreferredSize(new java.awt.Dimension(1100, 580));
        cust_update.setVisible(false);

        jDesktopPane8.setBackground(new java.awt.Color(255, 255, 255));

        jTextField22.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField22ActionPerformed(evt);
            }
        });
        jDesktopPane8.add(jTextField22);
        jTextField22.setBounds(540, 190, 290, 40);

        jLabel30.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel30.setText("Search by ID or Mobile :\t");
        jDesktopPane8.add(jLabel30);
        jLabel30.setBounds(260, 190, 240, 40);

        jButton11.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/search.png"))); // NOI18N
        jButton11.setText("Search");
        jButton11.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });
        jDesktopPane8.add(jButton11);
        jButton11.setBounds(860, 190, 115, 40);

        jLabel31.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel31.setText("Customer Name :");
        jDesktopPane8.add(jLabel31);
        jLabel31.setBounds(260, 260, 200, 40);

        jLabel32.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel32.setText("Mobile Number :");
        jDesktopPane8.add(jLabel32);
        jLabel32.setBounds(260, 330, 200, 40);

        jLabel33.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel33.setText("Email :");
        jDesktopPane8.add(jLabel33);
        jLabel33.setBounds(260, 400, 200, 40);

        jTextField23.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane8.add(jTextField23);
        jTextField23.setBounds(540, 260, 290, 40);

        jTextField24.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane8.add(jTextField24);
        jTextField24.setBounds(540, 330, 290, 40);

        jTextField25.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane8.add(jTextField25);
        jTextField25.setBounds(540, 400, 290, 40);

        jButton12.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton12.setText("UPDATE");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });
        jDesktopPane8.add(jButton12);
        jButton12.setBounds(670, 480, 130, 40);

        jLabel42.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel42.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel42.setText("Update Customer ");
        jDesktopPane8.add(jLabel42);
        jLabel42.setBounds(0, 70, 1080, 100);

        jButton17.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton17.setText("CLEAR");
        jButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton17ActionPerformed(evt);
            }
        });
        jDesktopPane8.add(jButton17);
        jButton17.setBounds(430, 480, 130, 40);

        jLabel83.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image2.jpg"))); // NOI18N
        jDesktopPane8.add(jLabel83);
        jLabel83.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout cust_updateLayout = new javax.swing.GroupLayout(cust_update.getContentPane());
        cust_update.getContentPane().setLayout(cust_updateLayout);
        cust_updateLayout.setHorizontalGroup(
            cust_updateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 1080, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        cust_updateLayout.setVerticalGroup(
            cust_updateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jDesktopPane1.add(cust_update);
        cust_update.setBounds(80, 60, 1100, 580);

        cust_list.setClosable(true);
        cust_list.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        cust_list.setTitle("Customer List");
        cust_list.setPreferredSize(new java.awt.Dimension(1100, 580));
        cust_list.setVisible(false);

        jDesktopPane5.setBackground(new java.awt.Color(255, 255, 255));

        jTable2.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable2.setRowHeight(25);
        jScrollPane4.setViewportView(jTable2);

        jDesktopPane5.add(jScrollPane4);
        jScrollPane4.setBounds(0, 210, 1084, 280);

        jLabel43.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel43.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel43.setText("Customer List");
        jDesktopPane5.add(jLabel43);
        jLabel43.setBounds(0, 80, 1080, 100);

        jLabel84.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image2.jpg"))); // NOI18N
        jDesktopPane5.add(jLabel84);
        jLabel84.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout cust_listLayout = new javax.swing.GroupLayout(cust_list.getContentPane());
        cust_list.getContentPane().setLayout(cust_listLayout);
        cust_listLayout.setHorizontalGroup(
            cust_listLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane5)
        );
        cust_listLayout.setVerticalGroup(
            cust_listLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane5)
        );

        jDesktopPane1.add(cust_list);
        cust_list.setBounds(80, 60, 1100, 580);

        cust_del.setClosable(true);
        cust_del.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        cust_del.setTitle("Delete Customer");
        cust_del.setPreferredSize(new java.awt.Dimension(1100, 580));
        cust_del.setVisible(false);

        jDesktopPane6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel34.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel34.setText("Enter Customer Mobile :");
        jDesktopPane6.add(jLabel34);
        jLabel34.setBounds(230, 150, 240, 40);

        jTextField26.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jDesktopPane6.add(jTextField26);
        jTextField26.setBounds(480, 150, 260, 40);

        jButton13.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/search.png"))); // NOI18N
        jButton13.setText("Search");
        jButton13.setOpaque(false);
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });
        jDesktopPane6.add(jButton13);
        jButton13.setBounds(790, 150, 130, 40);

        jLabel35.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel35.setText("Customer Name :");
        jDesktopPane6.add(jLabel35);
        jLabel35.setBounds(310, 220, 170, 40);

        jLabel36.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel36.setText("Mobile Number :");
        jDesktopPane6.add(jLabel36);
        jLabel36.setBounds(310, 290, 170, 40);

        jLabel37.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel37.setText("Email ID :");
        jDesktopPane6.add(jLabel37);
        jLabel37.setBounds(360, 360, 120, 40);

        jTextField27.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane6.add(jTextField27);
        jTextField27.setBounds(480, 220, 260, 40);

        jTextField28.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane6.add(jTextField28);
        jTextField28.setBounds(480, 290, 260, 40);

        jTextField29.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane6.add(jTextField29);
        jTextField29.setBounds(480, 360, 260, 40);

        jCheckBox2.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jCheckBox2.setText("Confirm Delete");
        jCheckBox2.setOpaque(false);
        jDesktopPane6.add(jCheckBox2);
        jCheckBox2.setBounds(480, 410, 200, 40);

        jButton14.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton14.setText("DELETE");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });
        jDesktopPane6.add(jButton14);
        jButton14.setBounds(400, 470, 111, 40);

        jButton15.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton15.setText("CLEAR");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });
        jDesktopPane6.add(jButton15);
        jButton15.setBounds(580, 470, 101, 40);

        jLabel44.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel44.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel44.setText("Delete Customer");
        jDesktopPane6.add(jLabel44);
        jLabel44.setBounds(0, 50, 1060, 90);

        jLabel85.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image2.jpg"))); // NOI18N
        jDesktopPane6.add(jLabel85);
        jLabel85.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout cust_delLayout = new javax.swing.GroupLayout(cust_del.getContentPane());
        cust_del.getContentPane().setLayout(cust_delLayout);
        cust_delLayout.setHorizontalGroup(
            cust_delLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane6)
        );
        cust_delLayout.setVerticalGroup(
            cust_delLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane6)
        );

        jDesktopPane1.add(cust_del);
        cust_del.setBounds(80, 60, 1100, 580);

        bill_gen.setClosable(true);
        bill_gen.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        bill_gen.setTitle("Generate Bill");
        bill_gen.setPreferredSize(new java.awt.Dimension(1100, 580));
        bill_gen.setVisible(false);

        jDesktopPane12.setBackground(new java.awt.Color(255, 255, 255));

        jLabel95.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel95.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel95.setText("Type:");
        jDesktopPane12.add(jLabel95);
        jLabel95.setBounds(40, 190, 200, 40);

        jComboBox10.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox10.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Select", "Music", "Film", "Documentary", "Series", "ShortFilm" }));
        jComboBox10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox10ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jComboBox10);
        jComboBox10.setBounds(260, 190, 260, 40);

        jLabel96.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel96.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel96.setText("Title :");
        jDesktopPane12.add(jLabel96);
        jLabel96.setBounds(570, 190, 200, 40);

        jTextField35.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane12.add(jTextField35);
        jTextField35.setBounds(790, 190, 260, 40);

        jLabel97.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel97.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel97.setText("Customer number :");
        jDesktopPane12.add(jLabel97);
        jLabel97.setBounds(570, 140, 200, 40);

        jTextField36.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane12.add(jTextField36);
        jTextField36.setBounds(790, 140, 260, 40);

        jLabel98.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel98.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel98.setText("Customer Name :");
        jDesktopPane12.add(jLabel98);
        jLabel98.setBounds(40, 140, 200, 40);

        jTextField37.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField37.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField37ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jTextField37);
        jTextField37.setBounds(260, 140, 260, 40);

        jTable9.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable9.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable9.setOpaque(false);
        jTable9.setRowHeight(25);
        jTable9.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                jTable9AncestorAdded(evt);
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        jScrollPane12.setViewportView(jTable9);

        jDesktopPane12.add(jScrollPane12);
        jScrollPane12.setBounds(0, 340, 1080, 140);

        jLabel99.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel99.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel99.setText("Price :");
        jDesktopPane12.add(jLabel99);
        jLabel99.setBounds(570, 240, 200, 40);

        jTextField38.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField38.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField38ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jTextField38);
        jTextField38.setBounds(790, 240, 260, 40);

        jLabel100.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel100.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel100.setText("Total :");
        jDesktopPane12.add(jLabel100);
        jLabel100.setBounds(620, 300, 150, 40);

        jLabel101.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel101.setOpaque(true);
        jDesktopPane12.add(jLabel101);
        jLabel101.setBounds(790, 300, 230, 40);

        jLabel102.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel102.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel102.setText("Quantity :");
        jDesktopPane12.add(jLabel102);
        jLabel102.setBounds(40, 240, 200, 40);

        jTextField39.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane12.add(jTextField39);
        jTextField39.setBounds(260, 240, 260, 40);

        jButton31.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton31.setText("ADD");
        jButton31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton31ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jButton31);
        jButton31.setBounds(230, 290, 71, 40);

        jButton32.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton32.setText("Generate Bill");
        jButton32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton32ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jButton32);
        jButton32.setBounds(270, 490, 137, 40);

        jButton33.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton33.setText("Print");
        jDesktopPane12.add(jButton33);
        jButton33.setBounds(810, 490, 73, 40);

        jLabel57.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel57.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel57.setText("Invoice Number :");
        jDesktopPane12.add(jLabel57);
        jLabel57.setBounds(570, 90, 200, 40);

        jTextField33.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField33ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jTextField33);
        jTextField33.setBounds(790, 90, 260, 40);

        jButton28.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton28.setText("Clear");
        jButton28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton28ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jButton28);
        jButton28.setBounds(410, 290, 75, 40);

        jLabel58.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel58.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel58.setText("Date :");
        jDesktopPane12.add(jLabel58);
        jLabel58.setBounds(40, 90, 200, 40);

        jTextField34.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField34.setOpaque(false);
        jTextField34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField34ActionPerformed(evt);
            }
        });
        jDesktopPane12.add(jTextField34);
        jTextField34.setBounds(260, 90, 260, 40);

        jLabel59.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel59.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel59.setText("Generate Bill");
        jDesktopPane12.add(jLabel59);
        jLabel59.setBounds(10, 10, 1080, 90);

        jLabel60.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/9406250_26678 (1).jpg"))); // NOI18N
        jLabel60.setToolTipText("");
        jDesktopPane12.add(jLabel60);
        jLabel60.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout bill_genLayout = new javax.swing.GroupLayout(bill_gen.getContentPane());
        bill_gen.getContentPane().setLayout(bill_genLayout);
        bill_genLayout.setHorizontalGroup(
            bill_genLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 1084, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        bill_genLayout.setVerticalGroup(
            bill_genLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 539, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jDesktopPane1.add(bill_gen);
        bill_gen.setBounds(90, 90, 1100, 580);

        view_today_sales.setClosable(true);
        view_today_sales.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        view_today_sales.setPreferredSize(new java.awt.Dimension(1100, 580));
        view_today_sales.setVisible(false);

        jDesktopPane11.setBackground(new java.awt.Color(255, 255, 255));

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane6.setViewportView(jTable4);

        jDesktopPane11.add(jScrollPane6);
        jScrollPane6.setBounds(0, 90, 1084, 350);

        jTextField31.setEditable(false);
        jTextField31.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane11.add(jTextField31);
        jTextField31.setBounds(870, 470, 180, 40);

        jButton22.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton22.setText("Load Today's Sale");
        jButton22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton22ActionPerformed(evt);
            }
        });
        jDesktopPane11.add(jButton22);
        jButton22.setBounds(340, 470, 175, 40);

        jLabel51.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel51.setText("Today's Sales");
        jDesktopPane11.add(jLabel51);
        jLabel51.setBounds(0, 10, 1090, 70);

        jLabel52.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel52.setText("Total :");
        jDesktopPane11.add(jLabel52);
        jLabel52.setBounds(780, 470, 60, 40);

        jLabel88.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image4.jpg"))); // NOI18N
        jDesktopPane11.add(jLabel88);
        jLabel88.setBounds(0, 0, 1090, 540);

        javax.swing.GroupLayout view_today_salesLayout = new javax.swing.GroupLayout(view_today_sales.getContentPane());
        view_today_sales.getContentPane().setLayout(view_today_salesLayout);
        view_today_salesLayout.setHorizontalGroup(
            view_today_salesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane11)
        );
        view_today_salesLayout.setVerticalGroup(
            view_today_salesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane11)
        );

        jDesktopPane1.add(view_today_sales);
        view_today_sales.setBounds(90, 90, 1100, 580);

        print_last_invc.setClosable(true);
        print_last_invc.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        print_last_invc.setTitle("Print Last Invoice");
        print_last_invc.setPreferredSize(new java.awt.Dimension(1100, 580));
        print_last_invc.setVisible(false);

        jDesktopPane10.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setOpaque(false);
        jPanel1.setLayout(null);

        jButton20.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton20.setText("PRINT");
        jButton20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton20ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton20);
        jButton20.setBounds(50, 40, 95, 30);

        jButton21.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton21.setText("CLOSE");
        jPanel1.add(jButton21);
        jButton21.setBounds(240, 40, 97, 29);

        jDesktopPane10.add(jPanel1);
        jPanel1.setBounds(340, 400, 380, 110);

        jTextArea3.setColumns(20);
        jTextArea3.setRows(5);
        jScrollPane8.setViewportView(jTextArea3);

        jDesktopPane10.add(jScrollPane8);
        jScrollPane8.setBounds(0, 0, 1090, 370);

        jLabel87.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image4.jpg"))); // NOI18N
        jDesktopPane10.add(jLabel87);
        jLabel87.setBounds(0, 0, 1090, 540);

        javax.swing.GroupLayout print_last_invcLayout = new javax.swing.GroupLayout(print_last_invc.getContentPane());
        print_last_invc.getContentPane().setLayout(print_last_invcLayout);
        print_last_invcLayout.setHorizontalGroup(
            print_last_invcLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane10)
        );
        print_last_invcLayout.setVerticalGroup(
            print_last_invcLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane10)
        );

        jDesktopPane1.add(print_last_invc);
        print_last_invc.setBounds(90, 90, 1100, 580);

        report_daily.setClosable(true);
        report_daily.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        report_daily.setResizable(true);
        report_daily.setTitle("Daily Report");
        report_daily.setPreferredSize(new java.awt.Dimension(1100, 580));
        report_daily.setVisible(false);

        jDesktopPane9.setBackground(new java.awt.Color(255, 255, 255));

        jLabel49.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel49.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel49.setText("Daily Report");
        jDesktopPane9.add(jLabel49);
        jLabel49.setBounds(0, 10, 1090, 80);

        jButton19.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton19.setText("Click Here");
        jButton19.setOpaque(false);
        jButton19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton19ActionPerformed(evt);
            }
        });
        jDesktopPane9.add(jButton19);
        jButton19.setBounds(240, 440, 120, 40);

        jScrollPane5.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N

        jTable3.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jTable3.setRowHeight(25);
        jScrollPane5.setViewportView(jTable3);

        jDesktopPane9.add(jScrollPane5);
        jScrollPane5.setBounds(0, 110, 1080, 290);

        jLabel50.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane9.add(jLabel50);
        jLabel50.setBounds(740, 440, 330, 40);

        jLabel70.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel70.setText("Check Daily Report :");
        jDesktopPane9.add(jLabel70);
        jLabel70.setBounds(60, 440, 180, 40);

        jLabel71.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel71.setText("Current Status :");
        jDesktopPane9.add(jLabel71);
        jLabel71.setBounds(580, 440, 140, 40);

        jLabel89.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane9.add(jLabel89);
        jLabel89.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout report_dailyLayout = new javax.swing.GroupLayout(report_daily.getContentPane());
        report_daily.getContentPane().setLayout(report_dailyLayout);
        report_dailyLayout.setHorizontalGroup(
            report_dailyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane9)
        );
        report_dailyLayout.setVerticalGroup(
            report_dailyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 0, Short.MAX_VALUE)
        );

        jDesktopPane1.add(report_daily);
        report_daily.setBounds(50, 60, 1100, 40);

        report_month.setClosable(true);
        report_month.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        report_month.setTitle("Monthly Report");
        report_month.setPreferredSize(new java.awt.Dimension(1100, 580));
        report_month.setVisible(false);

        jDesktopPane15.setBackground(new java.awt.Color(255, 255, 255));

        jTable7.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable7.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable7.setRowHeight(25);
        jScrollPane10.setViewportView(jTable7);

        jDesktopPane15.add(jScrollPane10);
        jScrollPane10.setBounds(0, 90, 1080, 360);

        jButton26.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton26.setText("Load Monthly");
        jButton26.setOpaque(false);
        jButton26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton26ActionPerformed(evt);
            }
        });
        jDesktopPane15.add(jButton26);
        jButton26.setBounds(90, 470, 170, 40);

        jButton27.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton27.setText("Export");
        jButton27.setOpaque(false);
        jButton27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton27ActionPerformed(evt);
            }
        });
        jDesktopPane15.add(jButton27);
        jButton27.setBounds(400, 470, 90, 40);

        jTextField32.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jTextField32.setText("Total Sale Amount");
        jTextField32.setOpaque(false);
        jDesktopPane15.add(jTextField32);
        jTextField32.setBounds(680, 470, 160, 40);

        jLabel55.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane15.add(jLabel55);
        jLabel55.setBounds(860, 470, 210, 40);

        jLabel56.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel56.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel56.setText("Monthly Report");
        jDesktopPane15.add(jLabel56);
        jLabel56.setBounds(0, 10, 1080, 70);

        jLabel90.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane15.add(jLabel90);
        jLabel90.setBounds(0, 0, 1090, 540);

        javax.swing.GroupLayout report_monthLayout = new javax.swing.GroupLayout(report_month.getContentPane());
        report_month.getContentPane().setLayout(report_monthLayout);
        report_monthLayout.setHorizontalGroup(
            report_monthLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane15)
        );
        report_monthLayout.setVerticalGroup(
            report_monthLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane15)
        );

        jDesktopPane1.add(report_month);
        report_month.setBounds(90, 90, 1100, 580);

        report_low.setClosable(true);
        report_low.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        report_low.setTitle("Low Stock Report");
        report_low.setPreferredSize(new java.awt.Dimension(1100, 580));
        report_low.setVisible(false);

        jDesktopPane14.setBackground(new java.awt.Color(255, 255, 255));

        jTable6.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable6.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable6.setRowHeight(25);
        jScrollPane9.setViewportView(jTable6);

        jDesktopPane14.add(jScrollPane9);
        jScrollPane9.setBounds(0, 140, 1090, 280);

        jButton24.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton24.setText("Load Low Stock");
        jButton24.setOpaque(false);
        jButton24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton24ActionPerformed(evt);
            }
        });
        jDesktopPane14.add(jButton24);
        jButton24.setBounds(130, 470, 160, 40);

        jButton25.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton25.setText("Export");
        jButton25.setOpaque(false);
        jButton25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton25ActionPerformed(evt);
            }
        });
        jDesktopPane14.add(jButton25);
        jButton25.setBounds(360, 470, 87, 40);

        jLabel54.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane14.add(jLabel54);
        jLabel54.setBounds(860, 470, 180, 40);

        jLabel72.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel72.setText("Current Status :");
        jDesktopPane14.add(jLabel72);
        jLabel72.setBounds(680, 470, 140, 40);

        jLabel73.setFont(new java.awt.Font("Georgia", 0, 40)); // NOI18N
        jLabel73.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel73.setText("Low Stock Report");
        jDesktopPane14.add(jLabel73);
        jLabel73.setBounds(0, 20, 1090, 90);

        jLabel91.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane14.add(jLabel91);
        jLabel91.setBounds(-10, 0, 1100, 540);

        javax.swing.GroupLayout report_lowLayout = new javax.swing.GroupLayout(report_low.getContentPane());
        report_low.getContentPane().setLayout(report_lowLayout);
        report_lowLayout.setHorizontalGroup(
            report_lowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane14, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1084, Short.MAX_VALUE)
        );
        report_lowLayout.setVerticalGroup(
            report_lowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane14)
        );

        jDesktopPane1.add(report_low);
        report_low.setBounds(90, 90, 1100, 580);

        export_csv.setClosable(true);
        export_csv.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        export_csv.setTitle("Export Report");
        export_csv.setPreferredSize(new java.awt.Dimension(1100, 580));
        export_csv.setVisible(false);

        jDesktopPane13.setBackground(new java.awt.Color(255, 255, 255));

        jTable5.setFont(new java.awt.Font("Georgia", 0, 16)); // NOI18N
        jTable5.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable5.setRowHeight(25);
        jScrollPane7.setViewportView(jTable5);

        jDesktopPane13.add(jScrollPane7);
        jScrollPane7.setBounds(0, 130, 1084, 290);

        jButton23.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jButton23.setText("EXPORT");
        jButton23.setOpaque(false);
        jButton23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton23ActionPerformed(evt);
            }
        });
        jDesktopPane13.add(jButton23);
        jButton23.setBounds(300, 470, 120, 40);

        jLabel53.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane13.add(jLabel53);
        jLabel53.setBounds(850, 470, 210, 40);

        jLabel74.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel74.setText("Current Status :");
        jDesktopPane13.add(jLabel74);
        jLabel74.setBounds(720, 470, 127, 40);

        jLabel75.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel75.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel75.setText("Export Report");
        jDesktopPane13.add(jLabel75);
        jLabel75.setBounds(0, 20, 1090, 80);

        jLabel92.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 5.jpg"))); // NOI18N
        jDesktopPane13.add(jLabel92);
        jLabel92.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout export_csvLayout = new javax.swing.GroupLayout(export_csv.getContentPane());
        export_csv.getContentPane().setLayout(export_csvLayout);
        export_csvLayout.setHorizontalGroup(
            export_csvLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane13)
        );
        export_csvLayout.setVerticalGroup(
            export_csvLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane13)
        );

        jDesktopPane1.add(export_csv);
        export_csv.setBounds(90, 90, 1100, 580);

        user_add.setClosable(true);
        user_add.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        user_add.setPreferredSize(new java.awt.Dimension(1100, 580));
        user_add.setVisible(false);

        jDesktopPane7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel38.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(255, 255, 255));
        jLabel38.setText("Username :");
        jDesktopPane7.add(jLabel38);
        jLabel38.setBounds(360, 150, 110, 40);

        jLabel39.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(255, 255, 255));
        jLabel39.setText("Password :");
        jDesktopPane7.add(jLabel39);
        jLabel39.setBounds(360, 220, 110, 40);

        jTextField30.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane7.add(jTextField30);
        jTextField30.setBounds(510, 150, 260, 40);

        jPasswordField1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jPasswordField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordField1ActionPerformed(evt);
            }
        });
        jDesktopPane7.add(jPasswordField1);
        jPasswordField1.setBounds(510, 220, 260, 40);

        jLabel40.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(255, 255, 255));
        jLabel40.setText("Role :");
        jDesktopPane7.add(jLabel40);
        jLabel40.setBounds(360, 290, 110, 40);

        jComboBox7.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Select Role", "Admin", "Employee" }));
        jComboBox7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox7ActionPerformed(evt);
            }
        });
        jDesktopPane7.add(jComboBox7);
        jComboBox7.setBounds(510, 290, 260, 40);

        jButton16.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton16.setText("ADD USER");
        jButton16.setOpaque(false);
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });
        jDesktopPane7.add(jButton16);
        jButton16.setBounds(510, 380, 135, 40);

        jLabel48.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel48.setForeground(new java.awt.Color(255, 255, 255));
        jLabel48.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel48.setText("Add User");
        jDesktopPane7.add(jLabel48);
        jLabel48.setBounds(30, 20, 1090, 90);

        jButton18.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton18.setText("CLEAR");
        jButton18.setOpaque(false);
        jButton18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton18ActionPerformed(evt);
            }
        });
        jDesktopPane7.add(jButton18);
        jButton18.setBounds(670, 380, 100, 40);

        jLabel93.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 6.png"))); // NOI18N
        jDesktopPane7.add(jLabel93);
        jLabel93.setBounds(0, 0, 1090, 540);

        javax.swing.GroupLayout user_addLayout = new javax.swing.GroupLayout(user_add.getContentPane());
        user_add.getContentPane().setLayout(user_addLayout);
        user_addLayout.setHorizontalGroup(
            user_addLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane7)
        );
        user_addLayout.setVerticalGroup(
            user_addLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane7)
        );

        jDesktopPane1.add(user_add);
        user_add.setBounds(80, 60, 1100, 580);

        pswd_change.setClosable(true);
        pswd_change.setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        pswd_change.setPreferredSize(new java.awt.Dimension(1100, 580));
        pswd_change.setVisible(false);

        jDesktopPane16.setBackground(new java.awt.Color(255, 255, 255));

        jLabel64.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel64.setForeground(new java.awt.Color(255, 255, 255));
        jLabel64.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel64.setText("Old Password :");
        jDesktopPane16.add(jLabel64);
        jLabel64.setBounds(360, 160, 190, 40);

        jLabel65.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel65.setForeground(new java.awt.Color(255, 255, 255));
        jLabel65.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel65.setText("New Password :");
        jDesktopPane16.add(jLabel65);
        jLabel65.setBounds(360, 220, 190, 40);

        jLabel66.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel66.setForeground(new java.awt.Color(255, 255, 255));
        jLabel66.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel66.setText("Confirm New Password :");
        jDesktopPane16.add(jLabel66);
        jLabel66.setBounds(340, 280, 210, 40);

        jPasswordField2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jPasswordField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordField2ActionPerformed(evt);
            }
        });
        jDesktopPane16.add(jPasswordField2);
        jPasswordField2.setBounds(570, 160, 260, 40);

        jPasswordField3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane16.add(jPasswordField3);
        jPasswordField3.setBounds(570, 220, 260, 40);

        jPasswordField4.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jDesktopPane16.add(jPasswordField4);
        jPasswordField4.setBounds(570, 280, 260, 40);

        jButton30.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jButton30.setText("DONE");
        jButton30.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton30ActionPerformed(evt);
            }
        });
        jDesktopPane16.add(jButton30);
        jButton30.setBounds(500, 350, 100, 40);

        jLabel67.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jLabel67.setForeground(new java.awt.Color(255, 255, 255));
        jLabel67.setText("               ");
        jDesktopPane16.add(jLabel67);
        jLabel67.setBounds(570, 420, 290, 40);

        jLabel68.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel68.setForeground(new java.awt.Color(255, 255, 255));
        jLabel68.setText("Current Status :");
        jDesktopPane16.add(jLabel68);
        jLabel68.setBounds(390, 420, 160, 40);

        jLabel69.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel69.setForeground(new java.awt.Color(255, 255, 255));
        jLabel69.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel69.setText("Change Password");
        jDesktopPane16.add(jLabel69);
        jLabel69.setBounds(0, 20, 1080, 110);

        jLabel94.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image 6.png"))); // NOI18N
        jDesktopPane16.add(jLabel94);
        jLabel94.setBounds(0, 0, 1080, 540);

        javax.swing.GroupLayout pswd_changeLayout = new javax.swing.GroupLayout(pswd_change.getContentPane());
        pswd_change.getContentPane().setLayout(pswd_changeLayout);
        pswd_changeLayout.setHorizontalGroup(
            pswd_changeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane16)
        );
        pswd_changeLayout.setVerticalGroup(
            pswd_changeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane16)
        );

        jDesktopPane1.add(pswd_change);
        pswd_change.setBounds(110, 100, 1100, 580);

        jLabel78.setFont(new java.awt.Font("Times New Roman", 1, 50)); // NOI18N
        jLabel78.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel78.setText("Welcome to Film Fleet.....");
        jDesktopPane1.add(jLabel78);
        jLabel78.setBounds(0, 300, 790, 150);

        jLabel77.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/home.jpg"))); // NOI18N
        jDesktopPane1.add(jLabel77);
        jLabel77.setBounds(0, 0, 1280, 720);

        jMenu3.setText("Inventory Management");
        jMenu3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenu3.setPreferredSize(new java.awt.Dimension(200, 30));

        jMenuItem1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem1.setText("Add Albums  ");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem1);

        jMenuItem2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem2.setText("Update Albums  ");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem2);

        jMenuItem3.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem3.setText("Delete Albums  ");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem3);

        jMenuBar1.add(jMenu3);

        jMenu4.setText("Customer Management");
        jMenu4.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N

        jMenuItem5.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem5.setText("Add Customer");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem5);

        jMenuItem12.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem12.setText("Update Customer");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem12);

        jMenuItem6.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem6.setText("View Customer");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem6);

        jMenuItem7.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem7.setText("Delete Customer");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem7);

        jMenuBar1.add(jMenu4);

        jMenu1.setText("Sales & Billing");
        jMenu1.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N

        jMenuItem8.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem8.setText("Generate Bill");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem8);

        jMenuItem9.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem9.setText("View Today's Sales");
        jMenuItem9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem9ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem9);

        jMenuItem13.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem13.setText("Print Last Invoice");
        jMenuItem13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem13ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem13);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Reports");
        jMenu2.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N

        jMenuItem14.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem14.setText("Daily Sales Report");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem14);

        jMenuItem17.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem17.setText("Monthly Sales Report");
        jMenuItem17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem17ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem17);

        jMenuItem15.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem15.setText("Export Report to CSV");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem15);

        jMenuBar1.add(jMenu2);

        jMenu5.setText("Account");
        jMenu5.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N

        jMenuItem11.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem11.setText("Add User");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem11);

        jMenuItem19.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem19.setText("Logout");
        jMenuItem19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem19ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem19);

        jMenuItem20.setFont(new java.awt.Font("Georgia", 0, 18)); // NOI18N
        jMenuItem20.setText("Exit Application");
        jMenuItem20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem20ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem20);

        jMenuBar1.add(jMenu5);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1280, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        // TODO add your handling code here:
        album_add.setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
        // TODO add your handling code here:
        cust_update.setVisible(true);
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        try{
                    // 1. Collect form values
        String type = jComboBox1.getSelectedItem().toString();
        String title = jTextField1.getText();
        String singer = jTextField3.getText();
        String director = jTextField4.getText();
        String producer = jTextField2.getText(); // assumed to be producer field
        String genre = jComboBox2.getSelectedItem().toString();
        String language = jComboBox3.getSelectedItem().toString();
        int year = Integer.parseInt(jTextField5.getText());
        String duration = jTextField6.getText();
        double price = Double.parseDouble(jTextField7.getText());
        int stock = Integer.parseInt(jTextField8.getText());
        String description = jTextArea1.getText();

        // 2. Use DBCon
        DB.DBCon db = new DB.DBCon(); // adjust package if needed

        String sql = "INSERT INTO album_mstr (type, title, singer, director, producer, genre, language, release_year, duration, price, stock, description) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setString(1, type);
        db.pstmt.setString(2, title);
        db.pstmt.setString(3, singer);
        db.pstmt.setString(4, director);
        db.pstmt.setString(5, producer);
        db.pstmt.setString(6, genre);
        db.pstmt.setString(7, language);
        db.pstmt.setInt(8, year);
        db.pstmt.setString(9, duration);
        db.pstmt.setDouble(10, price);
        db.pstmt.setInt(11, stock);
        db.pstmt.setString(12, description);

        int result = db.pstmt.executeUpdate();
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "Album saved successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save album.");
        }

        // Optional: Close connection
        db.con.close();

        }
        catch(Exception e){
            e.printStackTrace();
        }
    DefaultTableModel cartModel;
    double grandTotal = 0;
    // Cart table model
cartModel = new DefaultTableModel(new String[]{"Album ID", "Title", "Qty", "Price", "Amount"}, 0);
        
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField8ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
    // Clear text fields
    jTextField1.setText(""); // title
    jTextField2.setText(""); // singer
    jTextField3.setText(""); // director
    jTextField4.setText(""); // producer
    jTextField5.setText(""); // release year
    jTextField6.setText(""); // duration
    jTextField7.setText(""); // price
    jTextField8.setText(""); // stock

    // Clear text area
    jTextArea1.setText(""); // description

    // Reset combo boxes to "Select"
    jComboBox1.setSelectedIndex(0); // type
    jComboBox2.setSelectedIndex(0); // genre
    jComboBox3.setSelectedIndex(0); // language
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        try {
        String searchText = jTextField9.getText().trim(); // album_id or title

        DB.DBCon db = new DB.DBCon();
        String sql = "UPDATE album_mstr SET type=?, title=?, singer=?, director=?, producer=?, genre=?, language=?, release_year=?, duration=?, price=?, stock=?, description=? WHERE album_id = ? OR title = ?";
        db.pstmt = db.con.prepareStatement(sql);

        db.pstmt.setString(1, jComboBox4.getSelectedItem().toString());
        db.pstmt.setString(2, jTextField10.getText());
        db.pstmt.setString(3, jTextField11.getText());
        db.pstmt.setString(4, jTextField12.getText());
        db.pstmt.setString(5, jTextField13.getText());
        db.pstmt.setString(6, jComboBox5.getSelectedItem().toString());
        db.pstmt.setString(7, jComboBox6.getSelectedItem().toString());
        db.pstmt.setInt(8, Integer.parseInt(jTextField14.getText()));
        db.pstmt.setString(9, jTextField15.getText());
        db.pstmt.setDouble(10, Double.parseDouble(jTextField16.getText()));
        db.pstmt.setInt(11, Integer.parseInt(jTextField17.getText()));
        db.pstmt.setString(12, jTextArea1.getText());

        // Where condition
        try {
            db.pstmt.setInt(13, Integer.parseInt(searchText));
        } catch (NumberFormatException e) {
            db.pstmt.setInt(13, -1);
        }
        db.pstmt.setString(14, searchText);

        int rows = db.pstmt.executeUpdate();
        if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Album updated successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Update failed. Album not found.");
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        ex.printStackTrace();
    }
    }//GEN-LAST:event_jButton3ActionPerformed
       
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
            // TODO add your handling code here:
            try {
            String searchText = jTextField9.getText().trim(); // ID or Title
            DB.DBCon db = new DB.DBCon();
            String sql = "SELECT * FROM album_mstr WHERE album_id = ? OR title = ?";
            db.pstmt = db.con.prepareStatement(sql);

            try {
                db.pstmt.setInt(1, Integer.parseInt(searchText));
            } catch (NumberFormatException e) {
                db.pstmt.setInt(1, -1); // fallback for non-ID input
            }
            db.pstmt.setString(2, searchText);

            db.rst = db.pstmt.executeQuery();
            if (db.rst.next()) {
                jComboBox4.setSelectedItem(db.rst.getString("type"));
                jTextField10.setText(db.rst.getString("title"));
                jTextField11.setText(db.rst.getString("singer"));
                jTextField12.setText(db.rst.getString("director"));
                jTextField13.setText(db.rst.getString("producer"));
                jComboBox5.setSelectedItem(db.rst.getString("genre"));
                jComboBox6.setSelectedItem(db.rst.getString("language"));
                jTextField14.setText(String.valueOf(db.rst.getInt("release_year")));
                jTextField15.setText(db.rst.getString("duration"));
                jTextField16.setText(String.valueOf(db.rst.getDouble("price")));
                jTextField17.setText(String.valueOf(db.rst.getInt("stock")));
                jTextArea2.setText(db.rst.getString("description"));
            } else {
                JOptionPane.showMessageDialog(this, "No album found.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        album_update.setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
    jTextField9.setText("");
    jTextField10.setText("");
    jTextField11.setText("");
    jTextField12.setText("");
    jTextField13.setText("");
    jTextField14.setText("");
    jTextField15.setText("");
    jTextField16.setText("");
    jTextField17.setText("");
    jTextArea1.setText("");
    jComboBox4.setSelectedIndex(0);
    jComboBox5.setSelectedIndex(0);
    jComboBox6.setSelectedIndex(0);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
    jTextField18.setText("");
    jCheckBox1.setSelected(false);
    jTable1.setModel(new javax.swing.table.DefaultTableModel());
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        try {
        String keyword = jTextField18.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Album ID or Title.");
            return;
        }

        DB.DBCon db = new DB.DBCon();
        String sql = "SELECT album_id, title, type, genre, language, price, stock FROM album_mstr WHERE album_id = ? OR title = ?";
        db.pstmt = db.con.prepareStatement(sql);

        try {
            db.pstmt.setInt(1, Integer.parseInt(keyword));
        } catch (NumberFormatException e) {
            db.pstmt.setInt(1, -1); // fallback if not a number
        }
        db.pstmt.setString(2, keyword);

        db.rst = db.pstmt.executeQuery();

        // Fill result into table
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
            new String[]{"ID", "Title", "Type", "Genre", "Language", "Price", "Stock"}, 0);

        while (db.rst.next()) {
            model.addRow(new Object[]{
                db.rst.getInt("album_id"),
                db.rst.getString("title"),
                db.rst.getString("type"),
                db.rst.getString("genre"),
                db.rst.getString("language"),
                db.rst.getDouble("price"),
                db.rst.getInt("stock")
            });
        }

        jTable1.setModel(model);

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No album found.");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        if (!jCheckBox1.isSelected()) {
        JOptionPane.showMessageDialog(this, "Please check the confirmation box to delete.");
        return;
    }

    int selectedRow = jTable1.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select an album from the table.");
        return;
    }

    int albumId = (int) jTable1.getValueAt(selectedRow, 0); // album_id from column 0

    try {
        DB.DBCon db = new DB.DBCon();
        String sql = "DELETE FROM album_mstr WHERE album_id = ?";
        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setInt(1, albumId);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete album ID " + albumId + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int rows = db.pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Album deleted successfully.");

                // Refresh table
                ((javax.swing.table.DefaultTableModel) jTable1.getModel()).removeRow(selectedRow);
                jCheckBox1.setSelected(false);
            } else {
                JOptionPane.showMessageDialog(this, "Deletion failed.");
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:
        album_delete.setVisible(true);
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // TODO add your handling code here:
            try {
        String name = jTextField19.getText().trim();
        String mobile = jTextField20.getText().trim();
        String email = jTextField21.getText().trim();

        if (name.isEmpty() || mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Mobile Number are required.");
            return;
        }

        DB.DBCon db = new DB.DBCon();
        String sql = "INSERT INTO customer_mstr (cust_name, mobile, email) VALUES (?, ?, ?)";
        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setString(1, name);
        db.pstmt.setString(2, mobile);
        db.pstmt.setString(3, email);

        int result = db.pstmt.executeUpdate();
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "Customer added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Customer not added.");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        // TODO add your handling code here:
    jTextField19.setText("");
    jTextField20.setText("");
    jTextField21.setText("");
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        // TODO add your handling code here:
        cust_add.setVisible(true);
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        // TODO add your handling code here:
        try {
        String keyword = jTextField22.getText().trim();
        DB.DBCon db = new DB.DBCon();
        String sql = "SELECT * FROM customer_mstr WHERE cust_id = ? OR mobile = ?";
        db.pstmt = db.con.prepareStatement(sql);
        try {
            db.pstmt.setInt(1, Integer.parseInt(keyword));
        } catch (NumberFormatException e) {
            db.pstmt.setInt(1, -1);
        }
        db.pstmt.setString(2, keyword);

        db.rst = db.pstmt.executeQuery();
        if (db.rst.next()) {
            jTextField23.setText(db.rst.getString("cust_name"));
            jTextField24.setText(db.rst.getString("mobile"));
            jTextField25.setText(db.rst.getString("email"));
        } else {
            JOptionPane.showMessageDialog(this, "Customer not found.");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        // TODO add your handling code here:
        cust_list.setVisible(true);
        try {
        DB.DBCon db = new DB.DBCon();
        db.rst = db.con.createStatement().executeQuery("SELECT * FROM customer_mstr");

        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
            new String[]{"ID", "Name", "Mobile", "Email"}, 0);

        while (db.rst.next()) {
            model.addRow(new Object[]{
                db.rst.getInt("cust_id"),
                db.rst.getString("cust_name"),
                db.rst.getString("mobile"),
                db.rst.getString("email")
            });
        }

        jTable2.setModel(model);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
    }
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
        // TODO add your handling code here:
        cust_del.setVisible(true);
    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
        String key = jTextField26.getText().trim();
    if (key.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter Customer ID or Mobile.");
        return;
    }

    try {
        DB.DBCon db = new DB.DBCon();
        String sql = "SELECT cust_id, cust_name, mobile, email FROM customer_mstr "
                   + "WHERE cust_id = ? OR mobile = ?";
        db.pstmt = db.con.prepareStatement(sql);

        // Try parse as ID, else fallback
        try {
            db.pstmt.setInt(1, Integer.parseInt(key));
        } catch (NumberFormatException e) {
            db.pstmt.setInt(1, -1);
        }
        db.pstmt.setString(2, key);

        db.rst = db.pstmt.executeQuery();
        if (db.rst.next()) {
            // Fill fields
            jTextField27.setText(db.rst.getString("cust_name"));
            jTextField28.setText(db.rst.getString("mobile"));
            jTextField29.setText(db.rst.getString("email"));
        } else {
            JOptionPane.showMessageDialog(this, "Customer not found.");
            // Clear previous values
            jTextField27.setText("");
            jTextField28.setText("");
            jTextField29.setText("");
        }

        db.con.close();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        ex.printStackTrace();
    }
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        // TODO add your handling code here:
        String mobile = jTextField26.getText().trim();
    if (mobile.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Search and load a customer first.");
        return;
    }

    if (!jCheckBox2.isSelected()) {
        JOptionPane.showMessageDialog(this, "Please confirm deletion by checking the box.");
        return;
    }

    try {
        DB.DBCon db = new DB.DBCon();
        String sql = "DELETE FROM customer_mstr WHERE mobile = ?";
        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setString(1, mobile);

        int conf = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (conf == JOptionPane.YES_OPTION) {
            int deleted = db.pstmt.executeUpdate();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, "Customer deleted successfully.");
                // Clear UI
                jButton15.doClick();
            } else {
                JOptionPane.showMessageDialog(this, "Deletion failed.");
            }
        }

        db.con.close();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        ex.printStackTrace();
    }
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        // TODO add your handling code here:
    jTextField26.setText("");
    jTextField27.setText("");
    jTextField28.setText("");
    jTextField29.setText("");
    jCheckBox1.setSelected(false);
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:
        try {
        String keyword = jTextField22.getText().trim();
        String name = jTextField23.getText();
        String mobile = jTextField24.getText();
        String email = jTextField25.getText();

        DB.DBCon db = new DB.DBCon();
        String sql = "UPDATE customer_mstr SET cust_name=?, mobile=?, email=? WHERE cust_id = ? OR mobile = ?";
        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setString(1, name);
        db.pstmt.setString(2, mobile);
        db.pstmt.setString(3, email);
        try {
            db.pstmt.setInt(4, Integer.parseInt(keyword));
        } catch (NumberFormatException e) {
            db.pstmt.setInt(4, -1);
        }
        db.pstmt.setString(5, keyword);

        int updated = db.pstmt.executeUpdate();
        JOptionPane.showMessageDialog(this, (updated > 0) ? "Customer updated!" : "Update failed.");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
        // TODO add your handling code here
        String uname = jTextField30.getText().trim();
    String pwd   = String.valueOf(jPasswordField1.getPassword()).trim();
    String role  = jComboBox7.getSelectedItem().toString();

    if (uname.isEmpty() || pwd.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Username / Password required.");
        return;
    }

    try {
        DB.DBCon db = new DB.DBCon();

        // Check duplicate username
        String chk = "SELECT eid FROM login WHERE `user` = ?";
        db.pstmt = db.con.prepareStatement(chk);
        db.pstmt.setString(1, uname);
        db.rst = db.pstmt.executeQuery();
        if (db.rst.next()) {
            JOptionPane.showMessageDialog(this, "User already exists.");
            return;
        }

        // Insert new user
        String sql = "INSERT INTO login (`user`, pswd, utype) VALUES (?, ?, ?)";
        db.pstmt = db.con.prepareStatement(sql);
        db.pstmt.setString(1, uname);
        db.pstmt.setString(2, pwd); // TODO: hash the password before storing!
        db.pstmt.setString(3, role);

        db.pstmt.executeUpdate();

        JOptionPane.showMessageDialog(this, "User added.");

        // Clear inputs
        jTextField30.setText("");
        jPasswordField1.setText("");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }    
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jMenuItem19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem19ActionPerformed
        // TODO add your handling code here:
        int c = JOptionPane.showConfirmDialog(this,"Logout now?","Confirm",JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
        this.dispose();                       // or setVisible(false);
        new Login().setVisible(true);         // your login JFrame
    }
    }//GEN-LAST:event_jMenuItem19ActionPerformed

    private void jMenuItem20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem20ActionPerformed
        // TODO add your handling code here:
        int c = JOptionPane.showConfirmDialog(this,"Exit application?","Confirm",JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
        System.exit(0);
    }
    }//GEN-LAST:event_jMenuItem20ActionPerformed

    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox5ActionPerformed

    private void jTextField19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField19ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField19ActionPerformed

    private void jTextField22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField22ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField22ActionPerformed

    private void jComboBox7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox7ActionPerformed

    private void jPasswordField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField1ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        // TODO add your handling code here:
        user_add.setVisible(true);
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
        // TODO add your handling code here:
        bill_gen.setVisible(true);
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenuItem9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem9ActionPerformed
        // TODO add your handling code here:
        view_today_sales.setVisible(true);
    }//GEN-LAST:event_jMenuItem9ActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_jButton19ActionPerformed

    private void jButton20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton20ActionPerformed
        // TODO add your handling code here:
        try {
        jTextArea3.print();  // built-in print support
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Print error: " + e.getMessage());
    }
    }//GEN-LAST:event_jButton20ActionPerformed

    private void jMenuItem13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem13ActionPerformed
        // TODO add your handling code here:
          print_last_invc.setVisible(true);
          loadLastInvoice();
    }//GEN-LAST:event_jMenuItem13ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        // TODO add your handling code here:
            loadTodaysSales();  // just call the method

    }//GEN-LAST:event_jButton22ActionPerformed

    private void jButton23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton23ActionPerformed
        // TODO add your handling code here:
        exportToCSV(jTable5);
    }//GEN-LAST:event_jButton23ActionPerformed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed
        // TODO add your handling code here:
        export_csv.setVisible(true);
    }//GEN-LAST:event_jMenuItem15ActionPerformed

    private void jButton24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton24ActionPerformed
        // TODO add your handling code here:
            loadLowStockReport();

    }//GEN-LAST:event_jButton24ActionPerformed

    private void jButton25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton25ActionPerformed
        // TODO add your handling code here:
            exportToCSV(jTable6); // uses the exportToCSV() method you already built

    }//GEN-LAST:event_jButton25ActionPerformed

    private void jButton26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton26ActionPerformed
        // TODO add your handling code here:
            loadMonthlySales();
    }//GEN-LAST:event_jButton26ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
        // TODO add your handling code here:
            exportToCSV(jTable7); // using your export method

    }//GEN-LAST:event_jButton27ActionPerformed

    private void jMenuItem17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem17ActionPerformed
        // TODO add your handling code here:
        report_month.setVisible(true);
    }//GEN-LAST:event_jMenuItem17ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed
        // TODO add your handling code here:
        report_daily.setVisible(true);
    }//GEN-LAST:event_jMenuItem14ActionPerformed
    String currentUser; // e.g., set from Login
    private void jButton30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton30ActionPerformed
        // TODO add your handling code here:
    String oldPass = new String(jPasswordField2.getPassword()).trim();
    String newPass = new String(jPasswordField3.getPassword()).trim();
    String confirmPass = new String(jPasswordField4.getPassword()).trim();

    if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
        jLabel67.setText("All fields are required.");
        return;
    }

    if (!newPass.equals(confirmPass)) {
        jLabel67.setText("New passwords do not match.");
        return;
    }

    try {
        DB.DBCon db = new DB.DBCon();

        // Step 1: Check old password
        PreparedStatement psCheck = db.con.prepareStatement(
            "SELECT * FROM login WHERE user=? AND pswd=?");
        psCheck.setString(1, currentUser);  // use actual logged-in user
        psCheck.setString(2, oldPass);
        ResultSet rs = psCheck.executeQuery();

        if (!rs.next()) {
            jLabel67.setText("Incorrect current password.");
            return;
        }

        // Step 2: Update password
        PreparedStatement psUpdate = db.con.prepareStatement(
            "UPDATE login SET pswd=? WHERE user=?");
        psUpdate.setString(1, newPass);
        psUpdate.setString(2, currentUser);
        psUpdate.executeUpdate();

        jLabel67.setText("Password changed successfully.");
        jPasswordField2.setText("");
        jPasswordField3.setText("");
        jPasswordField4.setText("");

    } catch (Exception e) {
        e.printStackTrace();
        jLabel67.setText("Error: " + e.getMessage());
    }
    
    }//GEN-LAST:event_jButton30ActionPerformed

    private void jPasswordField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField2ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton17ActionPerformed

    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton18ActionPerformed

    private void jButton31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton31ActionPerformed
                // TODO add your handling code here:
        
    }//GEN-LAST:event_jButton31ActionPerformed

    private void jButton28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton28ActionPerformed
        // TODO add your handling code here:
    jComboBox10.setSelectedIndex(0);
    jTextField35.setText(""); // Title
    jTextField36.setText(""); // Customer ID or mobile
    jTextField37.setText(""); // Customer name
    jTextField38.setText(""); // Price
    jTextField39.setText(""); // Quantity
    jTextField33.setText(""); // Invoice number
    jLabel101.setText("₹ 0.00");
    DefaultTableModel model = (DefaultTableModel) jTable9.getModel();
    model.setRowCount(0);
    }//GEN-LAST:event_jButton28ActionPerformed

    private void jTextField37ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField37ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField37ActionPerformed

    private void jButton32ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton32ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton32ActionPerformed

    private void jTextField34ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField34ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField34ActionPerformed

    private void jTextField33ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField33ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField33ActionPerformed

    private void jTextField38ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField38ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField38ActionPerformed

    private void jTable9AncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_jTable9AncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_jTable9AncestorAdded

    private void jComboBox10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox10ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox10ActionPerformed
    


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JInternalFrame album_add;
    private javax.swing.JInternalFrame album_delete;
    private javax.swing.JInternalFrame album_update;
    private javax.swing.JInternalFrame bill_gen;
    private javax.swing.JInternalFrame cust_add;
    private javax.swing.JInternalFrame cust_del;
    private javax.swing.JInternalFrame cust_list;
    private javax.swing.JInternalFrame cust_update;
    private javax.swing.JInternalFrame export_csv;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton22;
    private javax.swing.JButton jButton23;
    private javax.swing.JButton jButton24;
    private javax.swing.JButton jButton25;
    private javax.swing.JButton jButton26;
    private javax.swing.JButton jButton27;
    private javax.swing.JButton jButton28;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton30;
    private javax.swing.JButton jButton31;
    private javax.swing.JButton jButton32;
    private javax.swing.JButton jButton33;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JComboBox jComboBox1;
    private javax.swing.JComboBox jComboBox10;
    private javax.swing.JComboBox jComboBox2;
    private javax.swing.JComboBox jComboBox3;
    private javax.swing.JComboBox jComboBox4;
    private javax.swing.JComboBox jComboBox5;
    private javax.swing.JComboBox jComboBox6;
    private javax.swing.JComboBox jComboBox7;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JDesktopPane jDesktopPane10;
    private javax.swing.JDesktopPane jDesktopPane11;
    private javax.swing.JDesktopPane jDesktopPane12;
    private javax.swing.JDesktopPane jDesktopPane13;
    private javax.swing.JDesktopPane jDesktopPane14;
    private javax.swing.JDesktopPane jDesktopPane15;
    private javax.swing.JDesktopPane jDesktopPane16;
    private javax.swing.JDesktopPane jDesktopPane2;
    private javax.swing.JDesktopPane jDesktopPane3;
    private javax.swing.JDesktopPane jDesktopPane4;
    private javax.swing.JDesktopPane jDesktopPane5;
    private javax.swing.JDesktopPane jDesktopPane6;
    private javax.swing.JDesktopPane jDesktopPane7;
    private javax.swing.JDesktopPane jDesktopPane8;
    private javax.swing.JDesktopPane jDesktopPane9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel100;
    private javax.swing.JLabel jLabel101;
    private javax.swing.JLabel jLabel102;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel89;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JLabel jLabel97;
    private javax.swing.JLabel jLabel98;
    private javax.swing.JLabel jLabel99;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem12;
    private javax.swing.JMenuItem jMenuItem13;
    private javax.swing.JMenuItem jMenuItem14;
    private javax.swing.JMenuItem jMenuItem15;
    private javax.swing.JMenuItem jMenuItem16;
    private javax.swing.JMenuItem jMenuItem17;
    private javax.swing.JMenuItem jMenuItem19;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem20;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JPasswordField jPasswordField2;
    private javax.swing.JPasswordField jPasswordField3;
    private javax.swing.JPasswordField jPasswordField4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTable jTable5;
    private javax.swing.JTable jTable6;
    private javax.swing.JTable jTable7;
    private javax.swing.JTable jTable9;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JTextArea jTextArea3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField15;
    private javax.swing.JTextField jTextField16;
    private javax.swing.JTextField jTextField17;
    private javax.swing.JTextField jTextField18;
    private javax.swing.JTextField jTextField19;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField20;
    private javax.swing.JTextField jTextField21;
    private javax.swing.JTextField jTextField22;
    private javax.swing.JTextField jTextField23;
    private javax.swing.JTextField jTextField24;
    private javax.swing.JTextField jTextField25;
    private javax.swing.JTextField jTextField26;
    private javax.swing.JTextField jTextField27;
    private javax.swing.JTextField jTextField28;
    private javax.swing.JTextField jTextField29;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField30;
    private javax.swing.JTextField jTextField31;
    private javax.swing.JTextField jTextField32;
    private javax.swing.JTextField jTextField33;
    private javax.swing.JTextField jTextField34;
    private javax.swing.JTextField jTextField35;
    private javax.swing.JTextField jTextField36;
    private javax.swing.JTextField jTextField37;
    private javax.swing.JTextField jTextField38;
    private javax.swing.JTextField jTextField39;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    private javax.swing.JInternalFrame print_last_invc;
    private javax.swing.JInternalFrame pswd_change;
    private javax.swing.JInternalFrame report_daily;
    private javax.swing.JInternalFrame report_low;
    private javax.swing.JInternalFrame report_month;
    private javax.swing.JInternalFrame user_add;
    private javax.swing.JInternalFrame view_today_sales;
    // End of variables declaration//GEN-END:variables
}

package controller;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Product;
import model.SalesDetail;

public class CashierController implements Initializable {

    // ============================================
    // FXML INJECTIONS
    // ============================================
    @FXML private ImageView imgCashierProfile;
    @FXML private Label lblCashier, lblShift, lblOrderCount, lblPaymentStatus, clockLabel;
    @FXML private ScrollPane scroll;
    @FXML private GridPane gridProduct;
    @FXML private ComboBox<String> comboPayment, comboCategory;
    @FXML private ImageView imgPayment;
    @FXML private TableView<SalesDetail> tblVaucher;
    @FXML private TableColumn<SalesDetail, String> colVProduct;
    @FXML private TableColumn<SalesDetail, Integer> colVQty;
    @FXML private TableColumn<SalesDetail, Double> colVPrice, colVSubTotal;
    @FXML private TextField txtTotal, txtPaid, txtChange;
    @FXML private Button btnRemove, btnPrint, btnLoginOut;
    @FXML private TextArea voucherArea;
    @FXML private Button btnThemeToggle;
    @FXML private AnchorPane rootPane;
    @FXML private AnchorPane receiptPanel;
    @FXML private StackPane mainStackPane;

    // ============================================
    // DATA COLLECTIONS
    // ============================================
    private final ObservableList<String> categoryNames = FXCollections.observableArrayList();
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ObservableList<SalesDetail> cartItems = FXCollections.observableArrayList();

    // ============================================
    // DATABASE
    // ============================================
    private final DatabaseConnection db = new DatabaseConnection();
    private Connection connection;
    private PreparedStatement preparedStatement;
    private ResultSet resultSet;

    // ============================================
    // CONSTANTS
    // ============================================
    private static final String IMAGE_BASE = "file:images/";
    private static final String PROFILE_BASE = "file:/C:/Web Developing/CSS/image/";
    private static final String VOUCHER_DIR = "C:\\Textvoucher\\";
    private static final double PROFILE_SIZE = 50.0;
    private static final double PRODUCT_IMAGE_SIZE = 100.0;
    private static final double CARD_WIDTH = 175.0;
    private static final double CARD_HEIGHT = 210.0;

    private boolean isLightMode = false;

    // ============================================
    // INITIALIZATION
    // ============================================
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load CSS explicitly
        if (rootPane != null) {
            rootPane.getStylesheets().clear();
            rootPane.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
        }
        
        setupProfile();
        setupPaymentMethods();
        setupTableColumns();
        setupClock();
        fixAllBackgrounds();
        loadInitialData();
        
        // Set dark mode as default
        applyDarkMode();
    }

    private void setupProfile() {
        String username = LoginController.getUsername();
        String imageName = LoginController.getImage();
        if (lblCashier != null) lblCashier.setText(username != null ? username : "Cashier");
        if (lblShift != null) lblShift.setText("SHIFT: DAY");
        if (imageName != null && !imageName.isEmpty()) {
            try {
                Image img = new Image(PROFILE_BASE + imageName);
                imgCashierProfile.setImage(img);
                imgCashierProfile.setFitWidth(PROFILE_SIZE);
                imgCashierProfile.setFitHeight(PROFILE_SIZE);
                imgCashierProfile.setPreserveRatio(false);
                Rectangle clip = new Rectangle(PROFILE_SIZE, PROFILE_SIZE);
                clip.setArcWidth(PROFILE_SIZE);
                clip.setArcHeight(PROFILE_SIZE);
                imgCashierProfile.setClip(clip);
            } catch (Exception ignored) {
                System.out.println("Profile image not found: " + imageName);
            }
        }
    }

    private void setupPaymentMethods() {
        comboPayment.setItems(FXCollections.observableArrayList("Kpay", "Aya pay", "Cash"));
    }

    private void setupTableColumns() {
        colVProduct.setCellValueFactory(new PropertyValueFactory<>("name"));
        colVPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colVQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colVSubTotal.setCellValueFactory(new PropertyValueFactory<>("subTotal"));
        tblVaucher.setItems(cartItems);
    }

    private void setupClock() {
        Timeline clock = new Timeline(
            new KeyFrame(Duration.ZERO, e -> updateClockDisplay()),
            new KeyFrame(Duration.seconds(1))
        );
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void updateClockDisplay() {
        if (clockLabel != null) {
            LocalTime now = LocalTime.now();
            clockLabel.setText(String.format("%02d:%02d:%02d", 
                now.getHour(), now.getMinute(), now.getSecond()));
        }
    }

    private void fixAllBackgrounds() {
        if (scroll != null) {
            scroll.setStyle("-fx-background: #0a1220; -fx-background-color: #0a1220; -fx-border-color: transparent;");
            javafx.application.Platform.runLater(() -> {
                scroll.lookupAll(".viewport").forEach(n -> 
                    n.setStyle("-fx-background-color: #0a1220;"));
            });
        }
        if (gridProduct != null) {
            gridProduct.setStyle("-fx-background-color: transparent;");
        }
    }

    private void loadInitialData() {
        try {
            loadCategories();
            loadProducts();
        } catch (Exception e) {
            showError("Failed to load initial data: " + e.getMessage());
        }
    }

    // ============================================
    // DARK MODE TOGGLE
    // ============================================
    @FXML
    void clickThemeToggle(ActionEvent event) {
        isLightMode = !isLightMode;
        
        if (isLightMode) {
            rootPane.getStyleClass().add("light-mode");
            btnThemeToggle.setText("☀️");
            applyLightMode();
        } else {
            rootPane.getStyleClass().remove("light-mode");
            btnThemeToggle.setText("🌙");
            applyDarkMode();
        }
    }

    private void applyLightMode() {
        // Root pane
        if (rootPane != null) {
            rootPane.setStyle("-fx-background-color: #f0f2f5;");
        }
        
        // Receipt panel
        if (receiptPanel != null) {
            receiptPanel.setStyle("-fx-background-color: #ffffff;");
            receiptPanel.getStyleClass().add("light-mode");
        }
        
        // StackPane
        if (mainStackPane != null) {
            mainStackPane.setStyle("-fx-background-color: #ffffff;");
            mainStackPane.getStyleClass().add("light-mode");
        }
        
        // Voucher Area (TextArea)
        if (voucherArea != null) {
            voucherArea.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-text-fill: #333333; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-radius: 10px; " +
                "-fx-background-radius: 10px;"
            );
            voucherArea.getStyleClass().add("light-mode");
        }
        
        // Scroll pane
        if (scroll != null) {
            scroll.setStyle("-fx-background: #f0f2f5; -fx-background-color: #f0f2f5; -fx-border-color: #cbd5e1;");
            javafx.application.Platform.runLater(() -> {
                scroll.lookupAll(".viewport").forEach(n -> 
                    n.setStyle("-fx-background-color: #f0f2f5;"));
            });
        }
        
        // Grid pane
        if (gridProduct != null) {
            gridProduct.setStyle("-fx-background-color: transparent;");
        }
        
        // Apply to all children
        applyThemeToAllChildren(rootPane, true);
    }

    private void applyDarkMode() {
        // Root pane
        if (rootPane != null) {
            rootPane.setStyle("-fx-background-color: #060b14;");
        }
        
        // Receipt panel
        if (receiptPanel != null) {
            receiptPanel.setStyle("-fx-background-color: #0a1220;");
            receiptPanel.getStyleClass().remove("light-mode");
        }
        
        // StackPane
        if (mainStackPane != null) {
            mainStackPane.setStyle("-fx-background-color: #0a1220;");
            mainStackPane.getStyleClass().remove("light-mode");
        }
        
        // Voucher Area (TextArea)
        if (voucherArea != null) {
            voucherArea.setStyle(
                "-fx-background-color: #040810; " +
                "-fx-text-fill: #e8edf5; " +
                "-fx-border-color: #162544; " +
                "-fx-border-radius: 10px; " +
                "-fx-background-radius: 10px;"
            );
            voucherArea.getStyleClass().remove("light-mode");
        }
        
        // Scroll pane
        if (scroll != null) {
            scroll.setStyle("-fx-background: #060b14; -fx-background-color: #060b14; -fx-border-color: transparent;");
            javafx.application.Platform.runLater(() -> {
                scroll.lookupAll(".viewport").forEach(n -> 
                    n.setStyle("-fx-background-color: #060b14;"));
            });
        }
        
        // Grid pane
        if (gridProduct != null) {
            gridProduct.setStyle("-fx-background-color: transparent;");
        }
        
        // Apply to all children
        applyThemeToAllChildren(rootPane, false);
    }

    private void applyThemeToAllChildren(Parent parent, boolean isLightMode) {
        if (parent == null) return;
        
        for (Node node : parent.getChildrenUnmodifiable()) {
            // Apply to TextArea
            if (node instanceof TextArea) {
                TextArea textArea = (TextArea) node;
                if (isLightMode) {
                    textArea.setStyle(
                        "-fx-background-color: #ffffff; " +
                        "-fx-text-fill: #333333; " +
                        "-fx-border-color: #cbd5e1; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
                    );
                    textArea.getStyleClass().add("light-mode");
                } else {
                    textArea.setStyle(
                        "-fx-background-color: #040810; " +
                        "-fx-text-fill: #e8edf5; " +
                        "-fx-border-color: #162544; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
                    );
                    textArea.getStyleClass().remove("light-mode");
                }
            }
            
            // Apply to TableView
            if (node instanceof TableView) {
                TableView<?> tableView = (TableView<?>) node;
                if (isLightMode) {
                    tableView.setStyle("-fx-background-color: #ffffff; -fx-border-color: #d0d0d0;");
                    tableView.getStyleClass().add("light-mode");
                } else {
                    tableView.setStyle("-fx-background-color: #1a2332; -fx-border-color: #2a3a4a;");
                    tableView.getStyleClass().remove("light-mode");
                }
                tableView.refresh();
            }
            
            // Apply to TextField
            if (node instanceof TextField) {
                TextField textField = (TextField) node;
                if (isLightMode) {
                    textField.setStyle(
                        "-fx-background-color: #ffffff; " +
                        "-fx-text-fill: #333333; " +
                        "-fx-border-color: #cbd5e1; " +
                        "-fx-border-radius: 5px; " +
                        "-fx-background-radius: 5px;"
                    );
                } else {
                    textField.setStyle(
                        "-fx-background-color: #1a2332; " +
                        "-fx-text-fill: white; " +
                        "-fx-border-color: #2a3a4a; " +
                        "-fx-border-radius: 5px; " +
                        "-fx-background-radius: 5px;"
                    );
                }
            }
            
            // Apply to Label
            if (node instanceof Label) {
                Label label = (Label) node;
                if (isLightMode) {
                    label.setStyle("-fx-text-fill: #333333;");
                } else {
                    label.setStyle("-fx-text-fill: #e0e0e0;");
                }
            }
            
            // Apply to AnchorPane
            if (node instanceof AnchorPane) {
                AnchorPane pane = (AnchorPane) node;
                if (isLightMode) {
                    pane.setStyle("-fx-background-color: #ffffff;");
                    pane.getStyleClass().add("light-mode");
                } else {
                    pane.setStyle("-fx-background-color: #0a1220;");
                    pane.getStyleClass().remove("light-mode");
                }
                applyThemeToAllChildren(pane, isLightMode);
            }
            
            // Apply to StackPane
            if (node instanceof StackPane) {
                StackPane stackPane = (StackPane) node;
                if (isLightMode) {
                    stackPane.setStyle("-fx-background-color: #ffffff;");
                    stackPane.getStyleClass().add("light-mode");
                } else {
                    stackPane.setStyle("-fx-background-color: #0a1220;");
                    stackPane.getStyleClass().remove("light-mode");
                }
                applyThemeToAllChildren(stackPane, isLightMode);
            }
            
            // Apply to any other Region
            if (node instanceof Region) {
                Region region = (Region) node;
                if (isLightMode) {
                    region.getStyleClass().add("light-mode");
                } else {
                    region.getStyleClass().remove("light-mode");
                }
            }
            
            if (node instanceof Parent) {
                applyThemeToAllChildren((Parent) node, isLightMode);
            }
        }
    }

    // ============================================
    // CART MANAGEMENT
    // ============================================
    private void addToCart(Product product, int quantity) {
        if (product.getStock() <= 0 || quantity > product.getStock()) {
            showWarning("Out Of Stock!");
            return;
        }

        boolean found = false;
        for (SalesDetail item : cartItems) {
            if (item.getProduct_ID() == product.getProduct_ID()) {
                int newQty = item.getQuantity() + quantity;
                if (newQty <= 0) {
                    cartItems.remove(item);
                } else {
                    item.setQuantity(newQty);
                    item.setSubTotal(product.getPrice() * newQty);
                }
                found = true;
                break;
            }
        }

        if (!found && quantity > 0) {
            double subtotal = product.getPrice() * quantity;
            cartItems.add(new SalesDetail(product, product.getProduct_ID(),
                product.getName(), product.getPrice(), quantity, subtotal));
        }

        refreshCart();
    }

    private void refreshCart() {
        tblVaucher.refresh();
        updateGrandTotal();
        updateOrderCount();
    }

    private void updateGrandTotal() {
        double total = 0;
        for (SalesDetail item : cartItems) {
            total += item.getSubTotal();
        }
        txtTotal.setText(String.format("%.2f", total));
    }

    private void updateOrderCount() {
        if (lblOrderCount != null) {
            lblOrderCount.setText(cartItems.size() + " ITEMS");
        }
    }

    // ============================================
    // PRODUCT GRID
    // ============================================
    private void populateGrid(ObservableList<Product> products) {
        gridProduct.getChildren().clear();
        int column = 0, row = 0;
        for (Product product : products) {
            VBox card = buildProductCard(product);
            gridProduct.add(card, column, row);
            column++;
            if (column == 3) { column = 0; row++; }
        }
    }

    private VBox buildProductCard(Product product) {
        VBox card = new VBox();
        card.getStyleClass().add("product-card");
        card.setAlignment(Pos.CENTER);
        card.setSpacing(8);
        card.setPrefWidth(CARD_WIDTH);
        card.setPrefHeight(CARD_HEIGHT);

        ImageView imgView = new ImageView();
        imgView.setFitWidth(PRODUCT_IMAGE_SIZE);
        imgView.setFitHeight(PRODUCT_IMAGE_SIZE);
        imgView.setPreserveRatio(true);
        try {
            imgView.setImage(new Image(IMAGE_BASE + product.getImage_Path()));
        } catch (Exception ignored) {}

        Label lblName = new Label(product.getName());
        lblName.setWrapText(true);
        lblName.setAlignment(Pos.CENTER);
        lblName.getStyleClass().add("product-card-title");

        Label lblPrice = new Label(String.format("%.0f MMK", product.getPrice()));
        lblPrice.getStyleClass().add("product-card-price");

        HBox qtyControls = new HBox(8);
        qtyControls.setAlignment(Pos.CENTER);

        int currentQty = getCartQuantity(product);
        Label lblQty = new Label(String.valueOf(currentQty));
        lblQty.getStyleClass().add("product-card-qty-label");

        Button btnMinus = new Button("−");
        btnMinus.getStyleClass().add("qty-control-btn");
        btnMinus.setOnAction(e -> {
            int q = Integer.parseInt(lblQty.getText());
            if (q > 0) {
                addToCart(product, -1);
                lblQty.setText(String.valueOf(q - 1));
            }
        });

        Button btnPlus = new Button("+");
        btnPlus.getStyleClass().add("qty-control-btn");
        btnPlus.setOnAction(e -> {
            int q = Integer.parseInt(lblQty.getText());
            addToCart(product, 1);
            lblQty.setText(String.valueOf(q + 1));
        });

        qtyControls.getChildren().addAll(btnMinus, lblQty, btnPlus);
        card.getChildren().addAll(imgView, lblName, lblPrice, qtyControls);

        return card;
    }

    private int getCartQuantity(Product product) {
        for (SalesDetail item : cartItems) {
            if (item.getProduct_ID() == product.getProduct_ID()) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    // ============================================
    // EVENT HANDLERS - FIXED "ALL" FUNCTIONALITY
    // ============================================
    @FXML
    void clickCombo(ActionEvent event) {
        String selected = comboCategory.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // FIXED: Case-insensitive check for "ALL"
        if ("ALL".equalsIgnoreCase(selected)) {
            try {
                loadAllProducts();
            } catch (SQLException | ClassNotFoundException e) {
                showError("Failed to load all products: " + e.getMessage());
            }
            return;
        }

        productList.clear();
        try {
            connection = db.getDB();
            preparedStatement = connection.prepareStatement(
                "SELECT Category_ID FROM Category WHERE Name=?");
            preparedStatement.setString(1, selected);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                int categoryId = resultSet.getInt(1);
                preparedStatement = connection.prepareStatement(
                    "SELECT Name,Brand,Price,Stock,Product_ID,Image_Path " +
                    "FROM Product WHERE Category_ID=?");
                preparedStatement.setInt(1, categoryId);
                resultSet = preparedStatement.executeQuery();

                while (resultSet.next()) {
                    productList.add(new Product(
                        resultSet.getString("Name"),
                        resultSet.getString("Brand"),
                        resultSet.getDouble("Price"),
                        resultSet.getInt("Stock"),
                        resultSet.getInt("Product_ID"),
                        resultSet.getString("Image_Path")
                    ));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            showError("Failed to load products: " + e.getMessage());
        } finally {
            closeConnection();
        }
        populateGrid(productList);
    }

    // FIXED: Improved method to load ALL products with try-with-resources
    private void loadAllProducts() throws SQLException, ClassNotFoundException {
        productList.clear();
        try (Connection conn = db.getDB();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT Name,Brand,Price,Stock,Product_ID,Image_Path FROM Product");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                productList.add(new Product(
                    rs.getString("Name"),
                    rs.getString("Brand"),
                    rs.getDouble("Price"),
                    rs.getInt("Stock"),
                    rs.getInt("Product_ID"),
                    rs.getString("Image_Path")
                ));
            }
        }
        populateGrid(productList);
    }

    @FXML
    void clickPayment(ActionEvent event) {
        String selected = comboPayment.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (lblPaymentStatus != null) {
            lblPaymentStatus.setVisible(true);
        }

        if ("Cash".equals(selected)) {
            imgPayment.setImage(null);
            txtPaid.setDisable(false);
            if (lblPaymentStatus != null) lblPaymentStatus.setText("ENTER CASH AMOUNT");
        } else {
            try {
                imgPayment.setImage(new Image("file:images/QR.png"));
            } catch (Exception ignored) {}
            txtPaid.setDisable(true);
            if (lblPaymentStatus != null) lblPaymentStatus.setText("SCAN QR CODE");
        }
    }

    @FXML
    void clickvoucherRemove(ActionEvent event) {
        SalesDetail selected = tblVaucher.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartItems.remove(selected);
            refreshCart();
        }
    }

    @FXML
    void clickPrint(ActionEvent event) {
        if (cartItems.isEmpty()) {
            showWarning("Cart is empty!");
            return;
        }

        if (!validatePayment()) return;

        try {
            processSale();
        } catch (Exception e) {
            showError("Failed to process sale: " + e.getMessage());
        }
    }

    private boolean validatePayment() {
        try {
            double paid = Double.parseDouble(txtPaid.getText());
            double total = Double.parseDouble(txtTotal.getText());
            if (paid < total) {
                showWarning("Insufficient payment! Please check the amount.");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showWarning("Please enter a valid payment amount.");
            return false;
        }
    }

    private void processSale() throws SQLException, ClassNotFoundException, IOException, DocumentException {
        connection = db.getDB();

        preparedStatement = connection.prepareStatement("SELECT MAX(Sales_ID) FROM Sales");
        resultSet = preparedStatement.executeQuery();
        int salesId = resultSet.next() ? resultSet.getInt(1) + 1 : 1;

        preparedStatement = connection.prepareStatement(
            "INSERT INTO Sales(Total,Sales_Date,Sales_Time,User_ID) VALUES(?,?,?,?)");
        preparedStatement.setDouble(1, 0);
        preparedStatement.setDate(2, Date.valueOf(LocalDate.now()));
        preparedStatement.setTime(3, Time.valueOf(LocalTime.now()));
        preparedStatement.setInt(4, 2);
        preparedStatement.executeUpdate();

        double grandTotal = 0;
        for (SalesDetail item : cartItems) {
            preparedStatement = connection.prepareStatement(
                "INSERT INTO SalesDetail(Product_ID,Sales_ID,Quantity,SubTotal) VALUES(?,?,?,?)");
            preparedStatement.setInt(1, item.getProduct_ID());
            preparedStatement.setInt(2, salesId);
            preparedStatement.setInt(3, item.getQuantity());
            preparedStatement.setDouble(4, item.getSubTotal());
            preparedStatement.executeUpdate();
            grandTotal += item.getSubTotal();

            updateProductStock(item.getProduct_ID(), item.getQuantity());
        }

        preparedStatement = connection.prepareStatement(
            "UPDATE Sales SET Total=? WHERE Sales_ID=?");
        preparedStatement.setDouble(1, grandTotal);
        preparedStatement.setInt(2, salesId);
        preparedStatement.executeUpdate();

        closeConnection();

        double paid = Double.parseDouble(txtPaid.getText());
        double change = paid - grandTotal;
        txtChange.setText(String.format("%.2f", change));

        String voucherText = generateVoucherText(grandTotal, paid, change);
        voucherArea.setText(voucherText);

        generatePDF(grandTotal, paid, change);
        saveTextReceipt(voucherText);

        cartItems.clear();
        refreshCart();
        loadProducts();

        showInfo("Sale completed successfully!");
    }

    private void updateProductStock(int productId, int quantitySold) throws SQLException {
        preparedStatement = connection.prepareStatement(
            "SELECT Stock FROM Product WHERE Product_ID=?");
        preparedStatement.setInt(1, productId);
        resultSet = preparedStatement.executeQuery();

        if (resultSet.next()) {
            int currentStock = resultSet.getInt(1);
            preparedStatement = connection.prepareStatement(
                "UPDATE Product SET Stock=? WHERE Product_ID=?");
            preparedStatement.setInt(1, currentStock - quantitySold);
            preparedStatement.setInt(2, productId);
            preparedStatement.executeUpdate();
        }
    }

    private String generateVoucherText(double total, double paid, double change) {
        StringBuilder sb = new StringBuilder();
        sb.append("\t\t\t\t\t*****Sales Record*****\n\n");
        sb.append("Date: ").append(LocalDateTime.now()).append("\t CID:Cashier1\n\n");
        sb.append(repeatChar('-', 77)).append("\n");
        sb.append(String.format("%-30s %-15s %-15s %-15s\n", 
            "Item Name", "Qty", "Price", "Amount"));
        sb.append(repeatChar('-', 77)).append("\n");

        for (SalesDetail item : cartItems) {
            sb.append(String.format("%-30s %-15d %-15.2f %-15.2f\n",
                item.getName(), item.getQuantity(), item.getPrice(), item.getSubTotal()));
        }

        sb.append(repeatChar('-', 77)).append("\n\n");
        sb.append(String.format("\t\t\t\tTotal Amount: %.2f MMK\n", total));
        sb.append(String.format("\t\t\t\tPaid: %.2f MMK\n", paid));
        sb.append(String.format("\t\t\t\tChange: %.2f MMK\n", change));

        return sb.toString();
    }

    private void generatePDF(double total, double paid, double change) 
            throws IOException, DocumentException {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss")
            .format(new java.util.Date());
        new File(VOUCHER_DIR).mkdirs();

        Document document = new Document();
        PdfWriter.getInstance(document, 
            new FileOutputStream(VOUCHER_DIR + "voucher_" + timestamp + ".pdf"));
        document.open();

        document.add(new Paragraph("Sales Record\n\n"));
        document.add(new Paragraph("Date: " + LocalDateTime.now() + "\n\n"));

        PdfPTable table = new PdfPTable(4);
        table.addCell("Item Name");
        table.addCell("Qty");
        table.addCell("Price");
        table.addCell("SubTotal");

        for (SalesDetail item : cartItems) {
            table.addCell(item.getName());
            table.addCell(String.valueOf(item.getQuantity()));
            table.addCell(String.valueOf(item.getPrice()));
            table.addCell(String.valueOf(item.getSubTotal()));
        }

        document.add(table);
        document.add(new Paragraph("\nTotal Amount: " + total + "\t\tMMK"));
        document.add(new Paragraph("Paid: " + paid + "\t\tMMK"));
        document.add(new Paragraph("Change: " + change + "\t\tMMK"));

        document.close();
    }

    private void saveTextReceipt(String text) throws IOException {
        new File(VOUCHER_DIR).mkdirs();
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(VOUCHER_DIR + "voucher.txt", true))) {
            pw.println(text);
        }
    }

    @FXML
    void clickLogOut(ActionEvent event) throws IOException {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/HomePage.fxml"));
        Stage stage = POSMain.getPrimaryStage();
        Scene scene = new Scene(pane);
        scene.getStylesheets().add(getClass()
            .getResource("/view/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    // ============================================
    // DATA LOADING - FIXED WITH IMPROVED "ALL" FEATURE
    // ============================================
    private void loadCategories() throws SQLException, ClassNotFoundException {
        categoryNames.clear();
        // Add "ALL" option at the beginning
        categoryNames.add("ALL");
        
        try (Connection conn = db.getDB();
             PreparedStatement ps = conn.prepareStatement("SELECT Name FROM Category");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                categoryNames.add(rs.getString("Name"));
            }
        }
        comboCategory.setItems(categoryNames);
        // Set "ALL" as default selection
        comboCategory.getSelectionModel().select("ALL");
    }

    private void loadProducts() throws SQLException, ClassNotFoundException {
        // This now loads ALL products by default using the improved method
        loadAllProducts();
    }

    // ============================================
    // UTILITY METHODS
    // ============================================
    private void closeConnection() {
        try { if (resultSet != null) resultSet.close(); } catch (SQLException ignored) {}
        try { if (preparedStatement != null) preparedStatement.close(); } catch (SQLException ignored) {}
        try { if (connection != null) connection.close(); } catch (SQLException ignored) {}
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(null, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private String repeatChar(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) sb.append(c);
        return sb.toString();
    }
}
package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import model.Sales;
import model.SalesDetail;

public class DashboardController implements Initializable {

    @FXML
    private LineChart<String, Number> salesLineChart;

    @FXML
    private PieChart productChart;
    
    @FXML
    private VBox adminTotalSales;
    
    @FXML
    private VBox adminOrderToday;
    
    @FXML
    private VBox adminTopProduct;
    
    @FXML
    private VBox ActiveCashier;
    
    ObservableList<Sales> slist = FXCollections.observableArrayList();
    ObservableList<SalesDetail> plist = FXCollections.observableArrayList();

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        // Load all data initially
        loadAllData();
        
        // Set up auto-refresh every 10 seconds for real-time updates
        Timeline autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(10), e -> loadAllData())
        );
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }
    
    /**
     * Load all dashboard data at once
     */
    private void loadAllData() {
        loadTotalSales();
        loadOrdersToday();
        loadTopProduct();
        loadActiveCashiers();
        loadLineChart();
        loadPieChart();
    }
    
    // ============================================
    // 1. TOTAL SALES TODAY (Real-time)
    // ============================================
    private void loadTotalSales() {
        if (adminTotalSales == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            // Get today's total sales
            String query = "SELECT COALESCE(SUM(Total), 0) FROM Sales WHERE Sales_Date = ?";
            pstmt = con.prepareStatement(query);
            pstmt.setDate(1, Date.valueOf(LocalDate.now()));
            rs = pstmt.executeQuery();
            
            double totalSales = 0;
            if (rs.next()) {
                totalSales = rs.getDouble(1);
            }
            
            // Update the VBox
            adminTotalSales.getChildren().clear();
            
            Label titleLabel = new Label("💰 Total Sales Today");
            titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8ba4cc; -fx-font-weight: 600;");
            
            Label valueLabel = new Label(String.format("%.2f MMK", totalSales));
            valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #3b82f6; -fx-font-weight: 800;");
            
            Label subtitleLabel = new Label("Real-time revenue");
            subtitleLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4a6fa5;");
            
            adminTotalSales.getChildren().addAll(titleLabel, valueLabel, subtitleLabel);
            
        } catch (Exception e) {
            System.err.println("Error loading total sales: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // 2. ORDERS TODAY (Real-time)
    // ============================================
    private void loadOrdersToday() {
        if (adminOrderToday == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            // Get today's order count
            String query = "SELECT COUNT(*) FROM Sales WHERE Sales_Date = ?";
            pstmt = con.prepareStatement(query);
            pstmt.setDate(1, Date.valueOf(LocalDate.now()));
            rs = pstmt.executeQuery();
            
            int orderCount = 0;
            if (rs.next()) {
                orderCount = rs.getInt(1);
            }
            
            // Update the VBox
            adminOrderToday.getChildren().clear();
            
            Label titleLabel = new Label("📋 Orders Today");
            titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8ba4cc; -fx-font-weight: 600;");
            
            Label valueLabel = new Label(String.valueOf(orderCount));
            valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #e8edf5; -fx-font-weight: 800;");
            
            Label subtitleLabel = new Label("completed transactions");
            subtitleLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4a6fa5;");
            
            adminOrderToday.getChildren().addAll(titleLabel, valueLabel, subtitleLabel);
            
        } catch (Exception e) {
            System.err.println("Error loading orders: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // 3. TOP PRODUCT TODAY
    // ============================================
    private void loadTopProduct() {
        if (adminTopProduct == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            String query = "SELECT p.Name, SUM(sd.Quantity) as TotalQty " +
                          "FROM SalesDetail sd " +
                          "JOIN Product p ON sd.Product_ID = p.Product_ID " +
                          "JOIN Sales s ON sd.Sales_ID = s.Sales_ID " +
                          "WHERE s.Sales_Date = ? " +
                          "GROUP BY p.Name " +
                          "ORDER BY TotalQty DESC " +
                          "LIMIT 1";
            pstmt = con.prepareStatement(query);
            pstmt.setDate(1, Date.valueOf(LocalDate.now()));
            rs = pstmt.executeQuery();
            
            adminTopProduct.getChildren().clear();
            
            Label titleLabel = new Label("🏆 Top Product");
            titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8ba4cc; -fx-font-weight: 600;");
            
            if (rs.next()) {
                String productName = rs.getString("Name");
                int totalQty = rs.getInt("TotalQty");
                
                Label valueLabel = new Label(productName);
                valueLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #10b981; -fx-font-weight: 800;");
                
                Label qtyLabel = new Label(totalQty + " units sold");
                qtyLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4a6fa5;");
                
                adminTopProduct.getChildren().addAll(titleLabel, valueLabel, qtyLabel);
            } else {
                Label valueLabel = new Label("No sales yet");
                valueLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #e8edf5; -fx-font-weight: 800;");
                adminTopProduct.getChildren().addAll(titleLabel, valueLabel);
            }
            
        } catch (Exception e) {
            System.err.println("Error loading top product: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // 4. ACTIVE CASHIERS
    // ============================================
    private void loadActiveCashiers() {
        if (ActiveCashier == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            String query = "SELECT COUNT(*) FROM Users WHERE Role = 'Cashier' AND status = 1";
            pstmt = con.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            int activeCount = 0;
            if (rs.next()) {
                activeCount = rs.getInt(1);
            }
            
            ActiveCashier.getChildren().clear();
            
            Label titleLabel = new Label("👥 Active Cashiers");
            titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8ba4cc; -fx-font-weight: 600;");
            
            Label valueLabel = new Label(String.valueOf(activeCount));
            valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #f59e0b; -fx-font-weight: 800;");
            
            Label subtitleLabel = new Label("currently working");
            subtitleLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4a6fa5;");
            
            ActiveCashier.getChildren().addAll(titleLabel, valueLabel, subtitleLabel);
            
        } catch (Exception e) {
            System.err.println("Error loading active cashiers: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // 5. LINE CHART - Daily Sales Trend
    // ============================================
    private void loadLineChart() {
        if (salesLineChart == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            XYChart.Series<String, Number> lineSeries = new XYChart.Series<>();
            lineSeries.setName("Sales (Trend)");
            
            String query = "SELECT Sales_Date, SUM(Total) as DailyTotal " +
                          "FROM Sales " +
                          "GROUP BY Sales_Date " +
                          "ORDER BY Sales_Date ASC";
            pstmt = con.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                LocalDate date = rs.getDate("Sales_Date").toLocalDate();
                double total = rs.getDouble("DailyTotal");
                lineSeries.getData().add(new XYChart.Data<>(date.toString(), total));
            }
            
            // Update chart (clear old data first)
            salesLineChart.getData().clear();
            salesLineChart.getData().add(lineSeries);
            
        } catch (Exception e) {
            System.err.println("Error loading line chart: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // 6. PIE CHART - Top Products
    // ============================================
    private void loadPieChart() {
        if (productChart == null) return;
        
        DatabaseConnection db = new DatabaseConnection();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            con = db.getDB();
            if (con == null) return;
            
            String query = "SELECT p.Name, SUM(sd.Quantity) as TotalQty " +
                          "FROM SalesDetail sd " +
                          "JOIN Product p ON sd.Product_ID = p.Product_ID " +
                          "GROUP BY p.Name " +
                          "ORDER BY TotalQty DESC " +
                          "LIMIT 8";
            pstmt = con.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            // Update chart (clear old data first)
            productChart.getData().clear();
            
            while (rs.next()) {
                String name = rs.getString("Name");
                int qty = rs.getInt("TotalQty");
                productChart.getData().add(new PieChart.Data(name, qty));
            }
            
        } catch (Exception e) {
            System.err.println("Error loading pie chart: " + e.getMessage());
        } finally {
            closeResources(con, pstmt, rs);
        }
    }
    
    // ============================================
    // HELPER: Close Database Resources
    // ============================================
    private void closeResources(Connection con, PreparedStatement pstmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (pstmt != null) pstmt.close(); } catch (SQLException ignored) {}
        try { if (con != null) con.close(); } catch (SQLException ignored) {}
    }
}
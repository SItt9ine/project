package controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import model.Product;

public class AdminController implements Initializable {
    
    @FXML
    private Button btnThemeToggle;
    
    @FXML
    private ImageView imgAdminProfile;

    @FXML
    private Label lblAdmin;

    @FXML
    private Button btnDashbord;

    @FXML
    private Button btnCategory;

    @FXML
    private Button btnProduct;

    @FXML
    private Button btnUser;
    
    @FXML
    private StackPane adminStackpane;

    @FXML
    private AnchorPane adminPane;

    @FXML
    private Label lblWelcome;
    
    @FXML
    private AnchorPane adminRoot;
    
    @FXML
    private Button btnThemeToggle1;
    
    @FXML
    private LineChart<String, Number> salesChart;
    @FXML
    private CategoryAxis xAxis;
    @FXML
    private NumberAxis yAxis;

    private boolean isLightMode = false;
    private XYChart.Series<String, Number> salesSeries;
    private boolean chartInitialized = false;

    // ============================================
    // DARK MODE TOGGLE
    // ============================================
    @FXML
    void clickThemeToggle(ActionEvent event) {
        toggleTheme();
    }

    @FXML
    void clickThemeToggle1(ActionEvent event) {
        toggleTheme();
    }

    private void toggleTheme() {
        if (adminRoot == null) return;
        
        isLightMode = !isLightMode;
        
        if (isLightMode) {
            adminRoot.getStyleClass().add("light-mode");
            if (btnThemeToggle != null) btnThemeToggle.setText("☀️");
            if (btnThemeToggle1 != null) btnThemeToggle1.setText("☀️");
            applyLightMode();
        } else {
            adminRoot.getStyleClass().remove("light-mode");
            if (btnThemeToggle != null) btnThemeToggle.setText("🌙");
            if (btnThemeToggle1 != null) btnThemeToggle1.setText("🌙");
            applyDarkMode();
        }
    }

    private void applyLightMode() {
        if (adminRoot != null) {
            adminRoot.setStyle("-fx-background-color: #f0f2f5;");
            adminRoot.getStyleClass().add("light-mode");
        }
        
        if (adminPane != null) {
            adminPane.setStyle("-fx-background-color: #f0f2f5;");
            adminPane.getStyleClass().add("light-mode");
        }
        
        if (adminStackpane != null) {
            adminStackpane.setStyle("-fx-background-color: #ffffff;");
            adminStackpane.getStyleClass().add("light-mode");
        }
        
        // Update chart colors for LIGHT MODE
        updateChartColors(true);
        
        applyButtonStyle(btnDashbord, true);
        applyButtonStyle(btnCategory, true);
        applyButtonStyle(btnProduct, true);
        applyButtonStyle(btnUser, true);
        
        if (lblAdmin != null) lblAdmin.setStyle("-fx-text-fill: #333333; -fx-font-weight: bold;");
        if (lblWelcome != null) lblWelcome.setStyle("-fx-text-fill: #333333;");
        
        applyThemeToAllChildren(adminPane, true);
        
        if (adminStackpane != null) {
            applyThemeToAllChildren(adminStackpane, true);
        }
    }

    private void applyDarkMode() {
        if (adminRoot != null) {
            adminRoot.setStyle("-fx-background-color: #0a1220;");
            adminRoot.getStyleClass().remove("light-mode");
        }
        
        if (adminPane != null) {
            adminPane.setStyle("-fx-background-color: #0a1220;");
            adminPane.getStyleClass().remove("light-mode");
        }
        
        if (adminStackpane != null) {
            adminStackpane.setStyle("-fx-background-color: #0a1220;");
            adminStackpane.getStyleClass().remove("light-mode");
        }
        
        // Update chart colors for DARK MODE
        updateChartColors(false);
        
        applyButtonStyle(btnDashbord, false);
        applyButtonStyle(btnCategory, false);
        applyButtonStyle(btnProduct, false);
        applyButtonStyle(btnUser, false);
        
        if (lblAdmin != null) lblAdmin.setStyle("-fx-text-fill: #e8edf5; -fx-font-weight: bold;");
        if (lblWelcome != null) lblWelcome.setStyle("-fx-text-fill: #e8edf5;");
        
        applyThemeToAllChildren(adminPane, false);
        
        if (adminStackpane != null) {
            applyThemeToAllChildren(adminStackpane, false);
        }
    }

    // ============================================
    // CHART COLOR UPDATER - FIXED
    // ============================================
    private void updateChartColors(boolean isLightMode) {
        // If chart is null, try to find it
        if (salesChart == null) {
            findChartInPane();
            if (salesChart == null) return;
        }
        
        // If chart has no data, set up default data
        if (salesChart.getData().isEmpty()) {
            setupDefaultChartData();
        }
        
        // Get the series
        if (!salesChart.getData().isEmpty()) {
            salesSeries = salesChart.getData().get(0);
        }
        
        // Chart background
        if (isLightMode) {
            salesChart.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 10px; -fx-background-radius: 10px;");
            salesChart.setLegendVisible(true);
            
            if (xAxis != null) {
                xAxis.setStyle("-fx-tick-label-fill: #475569; -fx-axis-color: #94a3b8;");
            }
            if (yAxis != null) {
                yAxis.setStyle("-fx-tick-label-fill: #475569; -fx-axis-color: #94a3b8;");
            }
            
            // Update series colors for light mode
            if (salesSeries != null) {
                for (XYChart.Data<String, Number> data : salesSeries.getData()) {
                    Node node = data.getNode();
                    if (node != null) {
                        node.setStyle("-fx-stroke: #3b82f6; -fx-stroke-width: 3px;");
                    }
                }
            }
            
            // Update symbol colors for light mode
            updateSymbolColors("#3b82f6", "#3b82f6", "#60a5fa", true);
            
        } else {
            salesChart.setStyle("-fx-background-color: #0a1220; -fx-border-color: #162544; -fx-border-radius: 10px; -fx-background-radius: 10px;");
            salesChart.setLegendVisible(true);
            
            if (xAxis != null) {
                xAxis.setStyle("-fx-tick-label-fill: #8ba4cc; -fx-axis-color: #4a6fa5;");
            }
            if (yAxis != null) {
                yAxis.setStyle("-fx-tick-label-fill: #8ba4cc; -fx-axis-color: #4a6fa5;");
            }
            
            if (salesSeries != null) {
                for (XYChart.Data<String, Number> data : salesSeries.getData()) {
                    Node node = data.getNode();
                    if (node != null) {
                        node.setStyle("-fx-stroke: #4fc3f7; -fx-stroke-width: 3px;");
                    }
                }
            }
            
            // Update symbol colors for dark mode
            updateSymbolColors("#4fc3f7", "#4fc3f7", "#81d4fa", false);
        }
        
        // Refresh the chart
        salesChart.requestLayout();
        salesChart.applyCss();
    }

    private void updateSymbolColors(String lineColor, String symbolFillColor, String symbolBorderColor, boolean isLightMode) {
        if (salesChart == null) return;
        
        String bgColor = isLightMode ? "#ffffff" : "#0a1220";
        
        for (XYChart.Series<String, Number> series : salesChart.getData()) {
            for (XYChart.Data<String, Number> data : series.getData()) {
                Node node = data.getNode();
                if (node != null) {
                    node.setStyle(
                        "-fx-background-color: " + symbolFillColor + ", " + bgColor + ";" +
                        "-fx-background-insets: 0, 2;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 5px;" +
                        "-fx-border-color: " + symbolBorderColor + ";" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-width: 2px;" +
                        "-fx-pref-width: 10px;" +
                        "-fx-pref-height: 10px;" +
                        "-fx-cursor: hand;"
                    );
                    
                    // Add hover effect
                    final Node finalNode = node;
                    final String finalLineColor = lineColor;
                    final String finalSymbolColor = symbolFillColor;
                    final String finalBgColor = bgColor;
                    
                    node.setOnMouseEntered(e -> {
                        finalNode.setStyle(
                            "-fx-background-color: " + finalSymbolColor + ", " + finalBgColor + ";" +
                            "-fx-background-insets: 0, 2;" +
                            "-fx-background-radius: 10px;" +
                            "-fx-padding: 7px;" +
                            "-fx-border-color: " + finalLineColor + ";" +
                            "-fx-border-radius: 10px;" +
                            "-fx-border-width: 3px;" +
                            "-fx-pref-width: 14px;" +
                            "-fx-pref-height: 14px;" +
                            "-fx-cursor: hand;"
                        );
                    });
                    
                    node.setOnMouseExited(e -> {
                        finalNode.setStyle(
                            "-fx-background-color: " + finalSymbolColor + ", " + finalBgColor + ";" +
                            "-fx-background-insets: 0, 2;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-padding: 5px;" +
                            "-fx-border-color: " + finalLineColor + ";" +
                            "-fx-border-radius: 8px;" +
                            "-fx-border-width: 2px;" +
                            "-fx-pref-width: 10px;" +
                            "-fx-pref-height: 10px;" +
                            "-fx-cursor: hand;"
                        );
                    });
                }
            }
        }
    }

    private void findChartInPane() {
        if (adminPane == null) return;
        
        for (Node node : adminPane.getChildren()) {
            findChartRecursive(node);
        }
    }

    private void findChartRecursive(Node node) {
        if (node instanceof LineChart) {
            salesChart = (LineChart<String, Number>) node;
            
            if (salesChart.getXAxis() instanceof CategoryAxis) {
                xAxis = (CategoryAxis) salesChart.getXAxis();
            }
            if (salesChart.getYAxis() instanceof NumberAxis) {
                yAxis = (NumberAxis) salesChart.getYAxis();
            }
            
            chartInitialized = true;
            return;
        }
        
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                findChartRecursive(child);
            }
        }
    }

    private void setupDefaultChartData() {
        if (salesChart == null) return;
        
        // Clear existing data
        salesChart.getData().clear();
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Sales");
        
        // Add sample data
        String[] dates = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        int[] values = {120, 150, 200, 180, 250, 300, 280};
        
        for (int i = 0; i < dates.length; i++) {
            series.getData().add(new XYChart.Data<>(dates[i], values[i]));
        }
        
        salesChart.getData().add(series);
        salesSeries = series;
        
        // Apply current theme to the new data
        if (isLightMode) {
            updateChartColors(true);
        } else {
            updateChartColors(false);
        }
    }

    private void applyButtonStyle(Button btn, boolean isLightMode) {
        if (btn == null) return;
        if (isLightMode) {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #555555; -fx-font-size: 14px; -fx-padding: 12px 20px;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b0b0b0; -fx-font-size: 14px; -fx-padding: 12px 20px;");
        }
    }

    private void applyThemeToAllChildren(Parent parent, boolean isLightMode) {
        if (parent == null) return;
        
        for (Node node : parent.getChildrenUnmodifiable()) {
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
            
            if (node instanceof Label) {
                Label label = (Label) node;
                if (isLightMode) {
                    label.setStyle("-fx-text-fill: #333333;");
                } else {
                    label.setStyle("-fx-text-fill: #e0e0e0;");
                }
            }
            
            if (node instanceof Button) {
                Button button = (Button) node;
                if (button != btnDashbord && button != btnCategory && 
                    button != btnProduct && button != btnUser) {
                    if (isLightMode) {
                        button.setStyle("-fx-background-color: #e8e8e8; -fx-text-fill: #333333; -fx-border-color: #cccccc; -fx-border-radius: 5px; -fx-background-radius: 5px;");
                    } else {
                        button.setStyle("-fx-background-color: #2a3a4a; -fx-text-fill: white; -fx-border-color: #3a4a5a; -fx-border-radius: 5px; -fx-background-radius: 5px;");
                    }
                }
            }
            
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

    @FXML
    void clickCategory(ActionEvent event) throws IOException {
        if (adminPane == null) return;
        adminPane.getChildren().clear();
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/Category.fxml"));
        if (isLightMode) {
            pane.getStyleClass().add("light-mode");
            pane.setStyle("-fx-background-color: #ffffff;");
            applyThemeToAllChildren(pane, true);
        } else {
            pane.setStyle("-fx-background-color: #0a1220;");
            applyThemeToAllChildren(pane, false);
        }
        adminPane.getChildren().add(pane);
    }	

    @FXML
    void clickDashbord(ActionEvent event) throws IOException {
        if (adminPane == null) return;
        adminPane.getChildren().clear();
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/Dashboard.fxml"));
        
        // Add the pane first
        adminPane.getChildren().add(pane);
        
        // Find the chart after it's added
        Platform.runLater(() -> {
            findChartInPane();
            if (isLightMode) {
                updateChartColors(true);
            } else {
                updateChartColors(false);
            }
        });
        
        if (isLightMode) {
            pane.getStyleClass().add("light-mode");
            pane.setStyle("-fx-background-color: #ffffff;");
            applyThemeToAllChildren(pane, true);
        } else {
            pane.setStyle("-fx-background-color: #0a1220;");
            applyThemeToAllChildren(pane, false);
        }
    }

    @FXML
    void clickProduct(ActionEvent event) throws IOException {
        if (adminPane == null) return;
        adminPane.getChildren().clear();
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/Product.fxml"));
        if (isLightMode) {
            pane.getStyleClass().add("light-mode");
            pane.setStyle("-fx-background-color: #ffffff;");
            applyThemeToAllChildren(pane, true);
        } else {
            pane.setStyle("-fx-background-color: #0a1220;");
            applyThemeToAllChildren(pane, false);
        }
        adminPane.getChildren().add(pane);
    }

    @FXML
    void clickUser(ActionEvent event) throws IOException {
        if (adminPane == null) return;
        adminPane.getChildren().clear();
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/Users.fxml"));
        if (isLightMode) {
            pane.getStyleClass().add("light-mode");
            pane.setStyle("-fx-background-color: #ffffff;");
            applyThemeToAllChildren(pane, true);
        } else {
            pane.setStyle("-fx-background-color: #0a1220;");
            applyThemeToAllChildren(pane, false);
        }
        adminPane.getChildren().add(pane);
    }
    
    @FXML
    void clickLogout(ActionEvent event) throws IOException {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/HomePage.fxml"));
        Stage pstage = POSMain.getPrimaryStage();
        Scene scene = new Scene(pane);
        scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
        pstage.setScene(scene);
        pstage.show();
    }

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        try {
            if (adminRoot != null) {
                adminRoot.getStylesheets().clear();
                adminRoot.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
            }
            
            String uname = LoginController.getUsername();
            String uImage = LoginController.getImage();
            
            if (lblAdmin != null) {
                lblAdmin.setText(uname != null ? uname : "Admin");
            }
            
            if (uImage != null && !uImage.isEmpty() && imgAdminProfile != null) {
                try {
                    Image profileImg1 = new Image("file:/C:/Web Developing/CSS/image/" + uImage);
                    imgAdminProfile.setImage(profileImg1);
                    
                    double psize = 60.0;
                    imgAdminProfile.setFitWidth(psize);
                    imgAdminProfile.setFitHeight(psize);
                    imgAdminProfile.setPreserveRatio(false);
                    
                    Rectangle pClip = new Rectangle(psize, psize);
                    pClip.setArcWidth(psize);
                    pClip.setArcHeight(psize);
                    imgAdminProfile.setClip(pClip);
                } catch (Exception e) {
                    System.out.println("Error loading profile image: " + e.getMessage());
                }
            }
            
            if (btnThemeToggle != null) {
                btnThemeToggle.setText("🌙");
                btnThemeToggle.setOnAction(this::clickThemeToggle);
            }
            if (btnThemeToggle1 != null) {
                btnThemeToggle1.setText("🌙");
                btnThemeToggle1.setOnAction(this::clickThemeToggle1);
            }
            
            isLightMode = false;
            
            if (adminRoot != null) {
                adminRoot.getStyleClass().remove("light-mode");
                adminRoot.setStyle("-fx-background-color: #0a1220;");
            }
            if (adminPane != null) {
                adminPane.setStyle("-fx-background-color: #0a1220;");
            }
            if (adminStackpane != null) {
                adminStackpane.setStyle("-fx-background-color: #0a1220;");
                adminStackpane.getStyleClass().remove("light-mode");
            }
            
            // Load Dashboard by default
            javafx.application.Platform.runLater(() -> {
                try {
                    AnchorPane dashboardPane = FXMLLoader.load(getClass().getResource("/view/Dashboard.fxml"));
                    adminPane.getChildren().add(dashboardPane);
                    
                    // Find the chart and setup data
                    findChartInPane();
                    
                    if (salesChart != null) {
                        // Setup default data if chart has no data
                        if (salesChart.getData().isEmpty()) {
                            setupDefaultChartData();
                        }
                        // Apply dark mode colors
                        updateChartColors(false);
                    }
                    
                    applyDarkMode();
                } catch (IOException e) {
                    System.out.println("Error loading dashboard: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            System.out.println("Error in AdminController initialize: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
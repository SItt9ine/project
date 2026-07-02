package controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class LoginController implements Initializable{
	
	 @FXML
	    private Label lblPwd;

	    @FXML
	    private Label lbluserName;
	    
	    @FXML
	    private Label lblHomePage;


    @FXML
    private ImageView imgHome;

    @FXML
    private TextField txtUsername;

    @FXML
    private RadioButton rbtAdmin;

    @FXML
    private RadioButton rbtCashier;

    @FXML
    private Button btnLogin;

    @FXML
    private PasswordField pwdPassword;
    
    @FXML
    private Button btnClear;
    
  	static String username="";
    public static String getUsername() {
		return username;
	}
    static String uImage="";
    public static String getImage(){
    	return uImage;
    }

	public static void setUsername(String username) {
		LoginController.username = username;
	}

	@FXML
    void clickClear(ActionEvent event) {
    	txtUsername.clear();
    	pwdPassword.clear();
    	rbtAdmin.setSelected(false);
    	rbtCashier.setSelected(false);
    }

    @FXML
    void clickLogin(ActionEvent event) throws ClassNotFoundException, SQLException, IOException  {
    	String uname=txtUsername.getText();
    	String pwd = pwdPassword.getText();
    	String role = "";
    	if(rbtAdmin.isSelected()) {
    		role="Admin";
    	}
    	if(rbtCashier.isSelected()) {
    		role="Cashier";
    	}
    	DatabaseConnection db = new DatabaseConnection();
    	Connection con = db.getDB();
    	PreparedStatement pstmt = con.prepareStatement("SELECT  Username,Password,Role,Image FROM Users WHERE Username=? and Password=? and Role=?");
    	pstmt.setString(1, uname);
    	pstmt.setString(2, pwd);
    	pstmt.setString(3, role);
    	ResultSet rs = pstmt.executeQuery();
  
    	Stage pstage;
    	if(rs.next()) {
			username = uname;
			uImage=rs.getString("Image");
    		if(role.equals("Admin")) {
    			AnchorPane adminPane = FXMLLoader.load(getClass().getResource("/view/Admin.fxml"));
    			pstage = POSMain.getPrimaryStage();
    			Scene scene = new Scene(adminPane);
    			scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
    			pstage.setScene(scene);
    			pstage.show();
    			//System.out.println("Admin");
    			
    		}else {
    			AnchorPane cashierPane = FXMLLoader.load(getClass().getResource("/view/Cashier.fxml"));
    			pstage = POSMain.getPrimaryStage();
    			Scene scene = new Scene(cashierPane);
    			scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
    			pstage.setScene(scene);
    			pstage.show();
    			System.out.println("Cashier");
    		}
    		
    	}
    	else {
    		JOptionPane.showMessageDialog(null, "Login Fail!");
    	}
    	con.close();
 
    }

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		imgHome.setImage(new Image("file:///C:/Web Developing/CSS/image/pos logo.jpg"));
		ToggleGroup group = new ToggleGroup();
		rbtAdmin.setToggleGroup(group);
		rbtCashier.setToggleGroup(group);
	}

}

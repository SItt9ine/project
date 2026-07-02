package controller;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import model.Product;
import model.Users;

public class UserController implements Initializable {

	@FXML
	private TableView<Users> tblUser;

	@FXML
	private TableColumn<?, ?> colID;

	@FXML
	private TableColumn<?, ?> colUsername;

	@FXML
	private TableColumn<?, ?> colPassword;

	@FXML
	private TableColumn<?, ?> colDateOfBirth;

	@FXML
	private TableColumn<?, ?> colEmail;

	@FXML
	private TableColumn<?, ?> colAddress;
	
	@FXML
    private TableColumn<?, ?> colRole;

    @FXML
    private TableColumn<?, ?> colImage;
    
    @FXML
    private TableColumn<?, ?> colStatus;

	@FXML
	private TextField txtUsername;

	@FXML
	private TextArea tareaAddress;

	@FXML
	private ComboBox<String> comboRole;

	@FXML
	private DatePicker dob;

	@FXML
	private TextField txtEmail;

	@FXML
	private PasswordField pwd;

	@FXML
	private Button btnSave;

	@FXML
	private Button btnClear;

	@FXML
	private Button btnUpload;

	@FXML
	private ImageView imgUser;

	@FXML
	private Button btnNew;

	@FXML
	private Button btnEdit;

	@FXML
	private Button btnDelete;

	DatabaseConnection db = new DatabaseConnection();
	Connection con;
	PreparedStatement pstmt;
	int result;
	ResultSet rs;
	File fname;
	Users u;
	ObservableList<String> list = FXCollections.observableArrayList();
	ObservableList<Users> ulist = FXCollections.observableArrayList();

	@FXML
	void clickClear(ActionEvent event) {
		txtUsername.clear();
		pwd.clear();
		dob.setValue(null);
		txtEmail.clear();
		tareaAddress.clear();
		comboRole.setValue(null);
		imgUser.setVisible(false);
	}

	@FXML
	void clickSave(ActionEvent event) throws ClassNotFoundException, SQLException {
		Button btn = (Button) event.getSource();
		con = db.getDB();
		if (btn.getText().equals("Save")) {
		String uname = txtUsername.getText();
		String password = pwd.getText();
		LocalDate dateofBirth = dob.getValue();
		String email = txtEmail.getText();
		String address = tareaAddress.getText();
		String role = comboRole.getValue();
		String imgPath = fname.getName();
		try {
			pstmt = con.prepareStatement("Insert into Users(Username,Password,DateOfBirth,Email,Address,Role,Image) Values(?,?,?,?,?,?,?)");
			pstmt.setString(1, uname);
			pstmt.setString(2, password);
			pstmt.setDate(3, Date.valueOf(dateofBirth));
			pstmt.setString(4, email);
			pstmt.setString(5, address);
			pstmt.setString(6, role);
			pstmt.setString(7, imgPath);
			result = pstmt.executeUpdate();
			if (result > 0) {
				JOptionPane.showMessageDialog(null, "Insert User Successful!");
			}
			ulist.clear();
			Userlist();
			tblUser.setItems(ulist);
			
			File destFolder = new File("images");
			if (destFolder.exists()) {
				Path destPath = (Path) Paths.get(destFolder.getAbsolutePath(), fname.getName());
				Files.copy(fname.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
			} else {
				destFolder.mkdir();
			}
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		}else {
			pstmt = con.prepareStatement("UPDATE Users SET Password=?,Address=?,Role=? WHERE User_ID=?");
			pstmt.setString(1, pwd.getText());
			pstmt.setString(2, tareaAddress.getText());
			pstmt.setString(3, comboRole.getValue());
			pstmt.setInt(4, u.getUser_ID());
			int result = pstmt.executeUpdate();
			if (result > 0) {
				JOptionPane.showMessageDialog(null, "Update Product Successful!");
			}
		}
			con.close();
			ulist.clear();
			Userlist();
			tblUser.setItems(ulist);
			
		}
		



	@FXML
	void clickUpload(ActionEvent event) {
		FileChooser fc = new FileChooser();
		fc.setTitle("Choose Image");
		fc.getExtensionFilters()
				.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.GIF", "*.jfif"));
		fname = fc.showOpenDialog(null);
		if (fname != null) {
			imgUser.setImage(new Image(fname.toURI().toString()));
		}
	}

	public void Userlist() {
		ulist.clear();
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("Select * From Users WHERE status=1");
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int id = rs.getInt(1);
				String uname = rs.getString(2);
				String password = rs.getString(3);
				LocalDate dob = rs.getObject(4, LocalDate.class);
				String email = rs.getString(5);
				String address = rs.getString(6);
				String role = rs.getString(7);
				String img = rs.getString(8);
				int st = rs.getInt(9);
				Users u = new Users(id, uname, password, dob, email, address, role, img, st);
				ulist.add(u);
			}
			con.close();
			tblUser.setItems(ulist);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	 @FXML
	 void clickDelete(ActionEvent event) { 
		 u = tblUser.getSelectionModel().getSelectedItem();
		 if(u==null) {
			 JOptionPane.showMessageDialog(null, "Please choose user to delete!");
		 }else {
			 try {
				con = db.getDB();
				pstmt = con.prepareStatement("DELETE FROM Users Where User_ID=?");
				pstmt.setInt(1, u.getUser_ID());
				result = pstmt.executeUpdate();
				if(result >0) {
					JOptionPane.showMessageDialog(null, "User deleted successful!");	
				}
				con.close();
				ulist.clear();
				Userlist();
				tblUser.setItems(ulist);
			 } catch (ClassNotFoundException | SQLException e) {
			
				e.printStackTrace();
			 }
		 }
		 
	  }
	 

	@FXML
	void clickEdit(ActionEvent event) {
		u = tblUser.getSelectionModel().getSelectedItem();
		btnSave.setText("Edit");
		if (u == null) {
			JOptionPane.showMessageDialog(null, "Please choose a user from the table!");
		} else {
			txtUsername.setText(u.getUsername());
			pwd.setText(u.getPassword());
			dob.setValue(u.getDateOfBirth());
			txtEmail.setText(u.getEmail());
			tareaAddress.setText(u.getAddress());
			comboRole.setValue(u.getRole());

			txtUsername.setEditable(false);
			dob.setEditable(false);
			txtEmail.setEditable(false);
			imgUser.setImage(new Image(
					"file:///C:/Users/Yamin%20Hlaing/Yamin-workspace/PointOFSales/images/" + u.getImage()));

		}

	}

	@FXML
	void clickNew(ActionEvent event) {
		txtUsername.clear();
		pwd.clear();
		dob.setValue(null);
		;
		txtEmail.clear();
		tareaAddress.clear();
		comboRole.setValue(null);
		imgUser.setVisible(false);

	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		list.add("Admin");
		list.add("Cashier");
		comboRole.setItems(list);
		colID.setCellValueFactory(new PropertyValueFactory("User_ID"));
		colUsername.setCellValueFactory(new PropertyValueFactory("Username"));
		colPassword.setCellValueFactory(new PropertyValueFactory("Password"));
		colDateOfBirth.setCellValueFactory(new PropertyValueFactory("DateOfBirth"));
		colEmail.setCellValueFactory(new PropertyValueFactory("Email"));
		colAddress.setCellValueFactory(new PropertyValueFactory("Address"));
		colRole.setCellValueFactory(new PropertyValueFactory("Role"));
		colImage.setCellValueFactory(new PropertyValueFactory("Image"));
		colStatus.setCellValueFactory(new PropertyValueFactory("status"));
		Userlist();

	}

}

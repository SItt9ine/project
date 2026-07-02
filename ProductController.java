package controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import model.Product;

public class ProductController implements Initializable { // constant show

	@FXML
	private TableView<Product> tblProduct;

	@FXML
	private TableColumn<?, ?> colID;

	@FXML
	private TableColumn<?, ?> colName;

	@FXML
	private TableColumn<?, ?> colBrand;

	@FXML
	private TableColumn<?, ?> colPrice;

	@FXML
	private TableColumn<?, ?> colStock;

	@FXML
	private TableColumn<?, ?> colCategory_ID;

	@FXML
	private TableColumn<?, ?> colImage;

	@FXML
	private Button btnNew;

	@FXML
	private Button btnUpdate;

	@FXML
	private Button btnDelete;

	@FXML
	private Button btnSave;

	@FXML
	private Button btnClear;

	@FXML
	private TextField txtName;

	@FXML
	private TextField txtBrand;

	@FXML
	private TextField txtPrice;

	@FXML
	private TextField txtStock;

	@FXML
	private ComboBox<String> comboCategory;

	@FXML
	private Button btnUpload;

	@FXML
	private ImageView imgProduct;

	DatabaseConnection db = new DatabaseConnection();
	Connection con;
	PreparedStatement pstmt;
	int result;
	ResultSet rs;
	File fname;
	Product p;
	ObservableList<String> clist = FXCollections.observableArrayList();
	ObservableList<Product> plist = FXCollections.observableArrayList();

	@FXML
	void clickclear(ActionEvent event) {
		txtName.clear();
		txtBrand.clear();
		txtPrice.clear();
		txtStock.clear();
		comboCategory.setValue(null);
	    imgProduct.setVisible(false);

	}

	@FXML
	void clicksave(ActionEvent event) throws IOException, SQLException, ClassNotFoundException {
		Button btn = (Button) event.getSource();
		con = db.getDB();
		if (btn.getText().equals("Save")) {
			String name = txtName.getText(); // control+space (variable name)
			String brand = txtBrand.getText();
			double price = Double.parseDouble(txtPrice.getText());
			int stock = Integer.parseInt(txtStock.getText());
			String c_name = comboCategory.getValue();
			String img = fname.getName();

			try {
				
				pstmt = con.prepareStatement("SELECT Category_ID FROM Category WHERE Name=?");
				pstmt.setString(1, c_name);
				rs = pstmt.executeQuery();
				int cid = 0;
				if (rs.next()) {
					cid = rs.getInt(1);
				}
				pstmt = con.prepareStatement(
						"INSERT INTO Product(Name,Brand,Price,Stock,Category_ID,Image_Path) VALUES(?,?,?,?,?,?)");
				pstmt.setString(1, name);
				pstmt.setString(2, brand);
				pstmt.setDouble(3, price);
				pstmt.setInt(4, stock);
				pstmt.setInt(5, cid);
				pstmt.setString(6, img);
				int result = pstmt.executeUpdate();
				if (result > 0) {
					JOptionPane.showMessageDialog(null, "Insert Product Successful!");
				}
				plist.clear();
				produtList();
				tblProduct.setItems(plist);

				File destFolder = new File("images");
				if (destFolder.exists()) {
					Path destPath = (Path) Paths.get(destFolder.getAbsolutePath(), fname.getName());
					Files.copy(fname.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
				} else {
					destFolder.mkdir();
				}	
				con.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		} else {
			pstmt = con.prepareStatement("UPDATE Product SET Price=?,Stock= Stock + ? WHERE Product_ID=?");
			pstmt.setDouble(1, Double.parseDouble(txtPrice.getText()));
			pstmt.setInt(2, Integer.parseInt(txtStock.getText()) );
			pstmt.setInt(3, p.getProduct_ID());
			int result = pstmt.executeUpdate();
			if (result > 0) {
				JOptionPane.showMessageDialog(null, "Update Product Successful!");
			}
			con.close();
			plist.clear();
			produtList();
			tblProduct.setItems(plist);
			
		}

	}

	@FXML
	void clickupload(ActionEvent event) {
		FileChooser fc = new FileChooser();
		fc.setTitle("Choose Image");
		fc.getExtensionFilters()
				.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.GIF", "*.jfif"));
		fname = fc.showOpenDialog(null);
		if (fname != null) {
			imgProduct.setImage(new Image(fname.toURI().toString()));
		}

	}

	public void categoryList() {
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("SELECT Name From Category");
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String name = rs.getString(1);
				clist.add(name);
			}
			con.close();
		} catch (ClassNotFoundException | SQLException e) {

			e.printStackTrace();
		}

	}

	public void produtList() {
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("SELECT * From Product");
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int pid = rs.getInt(1);
				String name = rs.getString(2);
				String brand = rs.getString(3);
				double price = rs.getDouble(4);
				int stock = rs.getInt(5);
				int cid = rs.getInt(6);
				String img = rs.getString(7);
				Product p = new Product(pid, name, brand, price, stock, cid, img);
				plist.add(p);
			}
			con.close();
		} catch (ClassNotFoundException | SQLException e) {

			e.printStackTrace();
		}
	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		categoryList();
		comboCategory.setItems(clist);
		colID.setCellValueFactory(new PropertyValueFactory("Product_ID"));
		colName.setCellValueFactory(new PropertyValueFactory("Name"));
		colBrand.setCellValueFactory(new PropertyValueFactory("Brand"));
		colPrice.setCellValueFactory(new PropertyValueFactory("Price"));
		colStock.setCellValueFactory(new PropertyValueFactory("Stock"));
		colCategory_ID.setCellValueFactory(new PropertyValueFactory("Category_ID"));
		colImage.setCellValueFactory(new PropertyValueFactory("Image_Path"));
		produtList();
		tblProduct.setItems(plist);

	}

	@FXML
	void clickDelete(ActionEvent event) {
		p = tblProduct.getSelectionModel().getSelectedItem();
		if (p == null) {
			JOptionPane.showMessageDialog(null, "Please choose product from table to delete!");
		} else {
			try {
				con = db.getDB();
				pstmt = con.prepareStatement("DELETE FROM Product WHERE Product_ID = ?");
				pstmt.setInt(1, p.getProduct_ID());
				result = pstmt.executeUpdate();
				if (result > 0) {
					JOptionPane.showMessageDialog(null, "Product deleted successful!");
				}
				con.close();
				plist.clear();
				produtList();
				tblProduct.setItems(plist);
			} catch (ClassNotFoundException | SQLException e) {

				e.printStackTrace();
			}
		}
	}

	@FXML
	void clickNew(ActionEvent event) {
		btnSave.setText("Save");
		txtName.clear();
		txtBrand.clear();
		txtPrice.clear();
		txtStock.clear();
		comboCategory.setValue(null);
		imgProduct.setVisible(false);

	}

	@FXML
	void clickUpdate(ActionEvent event) throws IOException {
		p = tblProduct.getSelectionModel().getSelectedItem();
		btnSave.setText("Update");
		if (p == null) {
			JOptionPane.showMessageDialog(null, "Please choose a product from table!");
		} else {
			txtName.setText(p.getName());
			txtBrand.setText(p.getBrand());
			txtPrice.setText(String.valueOf(p.getPrice()));
			txtStock.setText(String.valueOf(p.getStock()));
			// comboCategory.setValue(p.getCategory_ID());
			txtName.setEditable(false);
			txtBrand.setEditable(false);
			imgProduct.setImage(new Image(
					"file:///C:/Users/Yamin%20Hlaing/Yamin-workspace/PointOFSales/images/"+ p.getImage_Path()));

			try {
				con = db.getDB();
				pstmt = con.prepareStatement("SELECT Name FROM Category WHERE Category_ID=?");
				pstmt.setInt(1, p.getCategory_ID());
				rs = pstmt.executeQuery();
				String cname = "";
				if (rs.next()) {
					cname = rs.getString(1);
				}
				comboCategory.setValue(cname);
				con.close();
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		}

	}

}

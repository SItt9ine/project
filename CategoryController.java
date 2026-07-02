package controller;

import java.io.File;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Category;

public class CategoryController implements Initializable {

	@FXML
	private TableView<Category> tblCategory;

	@FXML
	private TableColumn<?, ?> colID;

	@FXML
	private TableColumn<?, ?> colName;

	@FXML
	private TextField txtinput;

	@FXML
	private Button btnNew;

	@FXML
	private Button btnEdit;

	@FXML
	private Button btnDelete;

	@FXML
	private Button btnSave;

	@FXML
	private Button btnClear;

	DatabaseConnection db = new DatabaseConnection();
	Connection con;
	PreparedStatement pstmt;
	ResultSet rs;
	int result;
	Category c;
	ObservableList<Category> clist = FXCollections.observableArrayList();

	@FXML
	void clickClear(ActionEvent event) {
		txtinput.clear();

	}

	@FXML
	void clickDelete(ActionEvent event) {
		c = tblCategory.getSelectionModel().getSelectedItem();
		if (c == null) {
			JOptionPane.showMessageDialog(null, "Please choose category from table to delete!");
		} else {
			try {
				con = db.getDB();
				pstmt = con.prepareStatement("DELETE FROM Category WHERE Category_ID = ?");
				pstmt.setInt(1, c.getCategory_ID());
				result = pstmt.executeUpdate();
				if (result > 0) {
					JOptionPane.showMessageDialog(null, "Category deleted successful!");
				}
				con.close();
				clist.clear();
				categoryList();
				tblCategory.setItems(clist);
			} catch (ClassNotFoundException | SQLException e) {
				System.out.println("Something was wrong");

				e.printStackTrace();
			}
		}
	}

	@FXML
	void clickEdit(ActionEvent event) {
		c = tblCategory.getSelectionModel().getSelectedItem();
		btnSave.setText("Update");
		if (c == null) {
			JOptionPane.showMessageDialog(null, "Please choose a categeory from table to edit!");
		} else {
			txtinput.setText(c.getName());
			btnSave.setText("Update");
		}

	}

	@FXML
	void clickNew(ActionEvent event) {
		txtinput.clear();

	}

	@FXML
	void clickSave(ActionEvent event) throws ClassNotFoundException, SQLException {
		Button btn = (Button) event.getSource();
		con = db.getDB();
		String name = txtinput.getText();
		if (btn.getText().equals("Save")) {
			try {
				pstmt = con.prepareStatement(
						"INSERT INTO Category(Name) VALUES(?)");
				pstmt.setString(1, name);
				int result = pstmt.executeUpdate();
				if (result > 0) {
					JOptionPane.showMessageDialog(null, "Insert Product Successful!");
				}
				clist.clear();
				categoryList();
				tblCategory.setItems(clist);
				con.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		} else {
			pstmt = con.prepareStatement("UPDATE Category SET Name=? WHERE Category_ID=?");
			pstmt.setString(1, name);
			pstmt.setInt(2, c.getCategory_ID());
			int result = pstmt.executeUpdate();
			if (result > 0) {
				JOptionPane.showMessageDialog(null, "Update Product Successful!");
			}
			con.close();
			clist.clear();
			categoryList();
			tblCategory.setItems(clist);
		}
	}

	public void categoryList() {
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("SELECT * From Category");
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int id = rs.getInt(1);
				String name = rs.getString(2);
				Category c = new Category(id, name);
				clist.add(c);
			}
			con.close();
			tblCategory.setItems(clist);
		} catch (ClassNotFoundException | SQLException e) {

			e.printStackTrace();
		}
	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		colID.setCellValueFactory(new PropertyValueFactory("Category_ID"));
		colName.setCellValueFactory(new PropertyValueFactory("Name"));
		categoryList();
		if(txtinput==null){
			System.out.println("txtinput is null?");
		}else{
			System.out.println("txtinput is loaded correctly");
		}

	}

}///lee lrr


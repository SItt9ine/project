
package controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import model.Product;
import model.ProductCard;
import model.SalesDetail;

public class CController implements Initializable {

	@FXML
	private FlowPane CardPane;
	@FXML
	private Button btnPrint;

	@FXML
	private Label lblTotal;

	@FXML
	private TextField txtTotal;

	@FXML
	private TextArea voucherArea;

	@FXML
	private TableView<SalesDetail> tblVoucher;

	@FXML
	private TableColumn<?, ?> colVName;

	@FXML
	private TableColumn<?, ?> colVQty;

	@FXML
	private TableColumn<?, ?> colVPrice;

	@FXML
	private TableColumn<?, ?> colVSTotal;

	@FXML
	private TextField txtPaid;

	@FXML
	private TextField txtChange;

	@FXML
	private Button btnRemove;

	@FXML
	private ComboBox<String> comboCategory;

	@FXML
	private Label lblWelcome;

	@FXML
	private Button btnLogout;

	@FXML
	void clickLogout(ActionEvent event) throws IOException {

		AnchorPane pane = FXMLLoader.load(getClass().getResource("/view/HomePage.fxml"));
		Stage pstage = POSMain.getPrimaryStage();
		Scene scene = new Scene(pane);
		scene.getStylesheets().add("/view/style.css");
		pstage.setScene(scene);
		pstage.show();

	}

	ObservableList<String> c_names = FXCollections.observableArrayList();
	ObservableList<Product> pList = FXCollections.observableArrayList();
	ObservableList<SalesDetail> salesList = FXCollections.observableArrayList();
	DatabaseConnection db = new DatabaseConnection();
	Connection con;
	PreparedStatement pstmt;
	ResultSet rs;
	int result;

	public void clickAddtoCart(Product pdt, int qty) throws ClassNotFoundException, SQLException {
		double total = 0;
		// Product pdt = tblProduct.getSelectionModel().getSelectedItem();
		// System.out.println(pdt.getProduct_ID() + "\t" + pdt.getName() + "\t" +
		// pdt.getPrice());
		// int qty = Integer.parseInt(txtQuantity.getText());
		double stotal = pdt.getPrice() * qty;
		SalesDetail salesItem = new SalesDetail(pdt, pdt.getProduct_ID(), pdt.getName(), pdt.getPrice(), qty, stotal);
		salesList.add(salesItem);
		for (SalesDetail si : salesList) {
			System.out.println(si.getName() + "\t" + si.getPrice() + si.getQuantity() + si.getSubTotal());
			total += si.getSubTotal();
		}
		tblVoucher.setItems(salesList);
		// tblVoucher.getItems().add(item);

		txtTotal.setText(String.valueOf(total));
	}

	@FXML
	void clickPrint(ActionEvent event) throws SQLException, ClassNotFoundException {
		con = db.getDB();
		pstmt = con.prepareStatement("SELECT MAX(Sales_ID) FROM Sales");
		rs = pstmt.executeQuery();
		int sid = 0;
		if (rs.next()) {
			sid = rs.getInt(1);
			pstmt = con.prepareStatement("INSERT INTO Sales(Total,Sales_Date,Sales_Time,User_ID) VALUES (?,?,?,?)");
			pstmt.setDouble(1, 0);
			pstmt.setDate(2, Date.valueOf(LocalDate.now()));
			pstmt.setTime(3, Time.valueOf(LocalTime.now()));
			pstmt.setInt(4, 2);
			result = pstmt.executeUpdate();
			if (result > 0) {
				System.out.println("Sales Record Successsful!");
			}
		} else {
			pstmt = con.prepareStatement("INSERT INTO Sales(Total,Sales_Date,Sales_Time,User_ID) VALUES (?,?,?,?)");
			pstmt.setDouble(1, 0);
			pstmt.setDate(2, Date.valueOf(LocalDate.now()));
			pstmt.setTime(3, Time.valueOf(LocalTime.now()));
			pstmt.setInt(4, 2);
			if (result > 0) {
				System.out.println("Sales Record Successsful!");
			}
		}
		double total = 0;

		// int pid=pdt.getProduct_ID();
		for (SalesDetail item : salesList) {
			pstmt = con.prepareStatement(
					"INSERT INTO SalesDetail(Product_ID,Sales_ID,Quantity,SubTotal) VALUES (?,?,?,?)");
			pstmt.setInt(1, item.getProduct_ID());
			pstmt.setInt(2, (sid + 1));
			pstmt.setInt(3, item.getQuantity());
			pstmt.setDouble(4, item.getSubTotal());
			result = pstmt.executeUpdate();
			if (result > 0) {
				System.out.println("Insert SalesDetail Record Successful!");
			}
			total += item.getSubTotal();

			pstmt = con.prepareStatement("SELECT Stock FROM Product WHERE Product_ID=?");
			pstmt.setInt(1, item.getProduct_ID());
			rs = pstmt.executeQuery();
			int stock = 0;
			if (rs.next()) {
				stock = rs.getInt(1);
			}
			pstmt = con.prepareStatement("UPDATE Product SET Stock=? WHERE Product_ID=?");
			pstmt.setInt(1, stock - item.getQuantity());
			pstmt.setInt(2, item.getProduct_ID());
			result = pstmt.executeUpdate();
			if (result > 0) {
				System.out.println("Update Stock Successful!");
			}
		}
		txtTotal.setText(String.valueOf(total));
		double paid = Double.parseDouble(txtPaid.getText());
		double change = paid - total;
		txtChange.setText(String.valueOf(change));
		pstmt = con.prepareStatement("UPDATE Sales SET Total=? WHERE Sales_ID=?");
		pstmt.setDouble(1, total);
		pstmt.setInt(2, sid + 1);
		pstmt.executeUpdate();
		con.close();

		String voucher = "******Sales Record******";
		voucher += "\n Date:" + LocalDateTime.now() + "\t CID:Cashier1";
		voucher += "\n-----------------------------------------------";
		voucher += "\n Item Name \t\t Qty \t\t Price \t\t Amount";
		voucher += "\n-----------------------------------------------";
		for (SalesDetail item : salesList) {
			voucher += "\n" + item.getName() + "\t\t" + item.getQuantity() + "\t\t" + item.getPrice() + "\t\t"
					+ item.getSubTotal();
		}
		voucher += "\n\t\t\t\tTotal Amount:" + total;
		voucher += "\n\t\t\t\tPaid        :" + paid;
		voucher += "\n\t\t\t\tChange      :" + change;
		voucherArea.setText(voucher);
	}

	@FXML
	void clickVoucherRemove(ActionEvent event) {
		SalesDetail salesItem = tblVoucher.getSelectionModel().getSelectedItem();
		for (SalesDetail item : salesList) {
			// if (item != null) {
			System.out.println(item.toString());
			if (salesItem.getProduct_ID() == item.getProduct_ID()) {
				salesList.remove(item);
				break;
			}
			// }
		}
		double total = 0;
		for (SalesDetail item : salesList) {
			total += item.getSubTotal();
		}
		txtTotal.setText(String.valueOf(total));

	}

	@FXML
	void selectCategory(ActionEvent event) {
		CardPane.getChildren().clear();
		String c_name = comboCategory.getSelectionModel().getSelectedItem();
		pList.clear();
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("SELECT Category_ID FROM Category WHERE Name=?");
			pstmt.setString(1, c_name);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				int cid = rs.getInt(1);
				pstmt = con
						.prepareStatement("SELECT * FROM Product WHERE Category_ID=?");
				pstmt.setInt(1, cid);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					int pid = rs.getInt(1);
					String n = rs.getString(2);
					String b = rs.getString(3);
					double p = rs.getDouble(4);
					int s = rs.getInt(5);
					cid = rs.getInt(6);
					String path = rs.getString(7);
					Product pdt = new Product(pid, n, b, p, s, cid, path);
					pList.add(pdt);
				}
			}
			con.close();
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		for (Product p : pList) {
			ProductCard card = new ProductCard(p, this);
			CardPane.getChildren().add(card);
			CardPane.setHgap(20);
			CardPane.setVgap(20);
		}
	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
		// String uname=LoginController.getUsername();
		// lblWelcome.setText("Welcome "+uname);
		categoryList();
		productList();
		colVName.setCellValueFactory(new PropertyValueFactory("Name"));
		colVPrice.setCellValueFactory(new PropertyValueFactory("Price"));
		colVQty.setCellValueFactory(new PropertyValueFactory("Quantity"));
		colVSTotal.setCellValueFactory(new PropertyValueFactory("SubTotal"));

		for (Product p : pList) {
			ProductCard card = new ProductCard(p, this);
			CardPane.getChildren().add(card);
			CardPane.setHgap(20);
			CardPane.setVgap(20);
		}
	}

	public void categoryList() {
		try {
			con = db.getDB();
			pstmt = con.prepareStatement("SELECT Name FROM Category");
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String name = rs.getString(1);
				c_names.add(name);
			}
			comboCategory.setItems(c_names);
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		;
	}

	public void productList() {
		try {
			con = db.getDB();
			PreparedStatement pstmt = con.prepareStatement("SELECT * FROM Product");
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				int pid = rs.getInt(1);
				String n = rs.getString(2);
				String b = rs.getString(3);
				double p = rs.getDouble(4);
				int s = rs.getInt(5);
				int cid = rs.getInt(6);
				String path = rs.getString(7);
				Product pdt = new Product(pid, n, b, p, s, cid, path);
				pList.add(pdt);
			}
			// tblProduct.setItems(plist);

			con.close();
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}

/*
 * package controller;
 * 
 * import java.sql.Connection; import java.sql.Date; import
 * java.sql.PreparedStatement; import java.sql.ResultSet; import
 * java.sql.SQLException; import java.sql.Time; import java.time.LocalDate;
 * import java.time.LocalTime;
 * 
 * import javax.swing.JOptionPane;
 * 
 * import javafx.collections.FXCollections; import
 * javafx.collections.ObservableList; import javafx.event.ActionEvent; import
 * javafx.fxml.FXML; import javafx.scene.control.Button; import
 * javafx.scene.control.ComboBox; import javafx.scene.control.Label; import
 * javafx.scene.control.TableColumn; import javafx.scene.control.TableView;
 * import javafx.scene.control.TextArea; import javafx.scene.control.TextField;
 * import javafx.scene.control.cell.PropertyValueFactory; import
 * javafx.scene.layout.FlowPane; import model.Product; import model.ProductCard;
 * import model.SalesDetail;
 * 
 * public class CController {
 * 
 * @FXML private Button btnPrint;
 * 
 * @FXML private Label lblTotal;
 * 
 * @FXML private TextField txtTotal;
 * 
 * @FXML private TableView<SalesDetail> tblVoucher;
 * 
 * @FXML private TableColumn<?,?> colVName;
 * 
 * @FXML private TableColumn<?,?> colVQty;
 * 
 * @FXML private TableColumn<?,?> colVPrice;
 * 
 * @FXML private TableColumn<?,?> colVSTotal;
 * 
 * @FXML private TextField txtPaid;
 * 
 * @FXML private TextField txtChange;
 * 
 * @FXML private Button btnRemove;
 * 
 * @FXML private ComboBox<String> comboCategory;
 * 
 * @FXML private FlowPane CardPane;
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * ObservableList<Product> plist = FXCollections.observableArrayList();
 * DatabaseConnection db = new DatabaseConnection(); Connection con;
 * 
 * public void initialize() throws ClassNotFoundException, SQLException {
 * 
 * colVName.setCellValueFactory(new PropertyValueFactory("Name"));
 * colVQty.setCellValueFactory(new PropertyValueFactory("Quantity"));
 * colVPrice.setCellValueFactory(new PropertyValueFactory("Price"));
 * colVSTotal.setCellValueFactory(new PropertyValueFactory("SubTotal"));
 * 
 * con = db.getDB(); PreparedStatement pstmt =
 * con.prepareStatement("SELECT * FROM Product"); ResultSet rs =
 * pstmt.executeQuery(); while (rs.next()) { int pid = rs.getInt(1); String n =
 * rs.getString(2); String b = rs.getString(3); double p = rs.getDouble(4); int
 * s = rs.getInt(5); int cid=rs.getInt(6); String path=rs.getString(7); Product
 * pdt = new Product(pid, n, b, p, s,cid,path); plist.add(pdt); }
 * //tblProduct.setItems(plist); for(Product p:plist) { ProductCard card=new
 * ProductCard(p,this); CardPane.getChildren().add(card); CardPane.setHgap(20);
 * CardPane.setVgap(20); } ObservableList<String>
 * categoryList=FXCollections.observableArrayList(); PreparedStatement
 * c_pstmt=con.prepareStatement("SELECT Name FROM Category"); ResultSet
 * c_rs=c_pstmt.executeQuery(); while(c_rs.next()) { String
 * cname=c_rs.getString(1); categoryList.add(cname); }
 * comboCategory.setItems(categoryList); con.close(); }
 * 
 * static ObservableList<SalesDetail> itemList =
 * FXCollections.observableArrayList();
 * 
 * 
 * 
 * public void clickAddtoCart(Product pdt,int qty) throws
 * ClassNotFoundException, SQLException { double total = 0; //Product pdt =
 * tblProduct.getSelectionModel().getSelectedItem();
 * //System.out.println(pdt.getProduct_ID() + "\t" + pdt.getName() + "\t" +
 * pdt.getPrice()); //int qty = Integer.parseInt(txtQuantity.getText()); double
 * stotal = pdt.getPrice() * qty; SalesDetail salesItem = new SalesDetail(pdt,
 * pdt.getProduct_ID(), pdt.getName(), pdt.getPrice(), qty, stotal);
 * itemList.add(salesItem); for(SalesDetail si:itemList) {
 * System.out.println(si.getName()+"\t"+si.getPrice()+si.getQuantity()+si.
 * getSubTotal()); total+=si.getSubTotal(); } tblVoucher.setItems(itemList);
 * //tblVoucher.getItems().add(item);
 * 
 * txtTotal.setText(String.valueOf(total)); }
 * 
 * @FXML void clickPrint(ActionEvent event) throws ClassNotFoundException,
 * SQLException { String voucher=""; con = db.getDB(); PreparedStatement
 * pstmt_sales = con.prepareStatement("INSERT INTO Sales(Total) VALUES(0)");
 * pstmt_sales.executeUpdate();
 * 
 * PreparedStatement pstmt_salesID =
 * con.prepareStatement("SELECT MAX(Sales_ID) FROM Sales"); ResultSet rs_salesID
 * = pstmt_salesID.executeQuery(); int sales_id = 0; if (rs_salesID.next()) {
 * sales_id = rs_salesID.getInt(1); }
 * 
 * 
 * for (SalesDetail item : itemList) { PreparedStatement pstmt = con
 * .prepareStatement("INSERT INTO SaleItem(Sales_ID,Product_ID,Quantity,SubTotal) VALUES (?,?,?,?)"
 * ); pstmt.setInt(1, sales_id); pstmt.setInt(2, item.getProduct_ID());
 * pstmt.setInt(3, item.getQuantity()); pstmt.setDouble(4, item.getSubTotal());
 * pstmt.executeUpdate();
 * 
 * PreparedStatement pstmt_pstock =
 * con.prepareStatement("SELECT Stock FROM Product WHERE Product_ID=?");
 * pstmt_pstock.setInt(1, item.getProduct_ID()); ResultSet rs_pstock =
 * pstmt_pstock.executeQuery(); int pstock = 0; if (rs_pstock.next()) { pstock =
 * rs_pstock.getInt(1); }
 * 
 * PreparedStatement pstmt_stock =
 * con.prepareStatement("UPDATE Product SET Stock=? WHERE Product_ID=?");
 * pstmt_stock.setInt(1, pstock - item.getQuantity()); pstmt_stock.setInt(2,
 * item.getProduct_ID()); pstmt_stock.executeUpdate();
 * 
 * voucher=item.getName()+"\t"+item.getPrice()+"\t"+item.getQuantity()+"\t"+item
 * .getSubTotal(); //total+=item.getSubTotal(); }
 * 
 * LocalDate date = LocalDate.now(); LocalTime time = LocalTime.now();
 * 
 * PreparedStatement pstmt_record = con
 * .prepareStatement("UPDATE Sales SET Total=?,Sales_Date=?,Sales_Time=? WHERE Sales_ID=?"
 * ); pstmt_record.setDouble(1,Double.parseDouble(txtTotal.getText()));
 * pstmt_record.setDate(2, Date.valueOf(date)); pstmt_record.setTime(3,
 * Time.valueOf(time)); pstmt_record.setInt(4, sales_id);
 * pstmt_record.executeUpdate();
 * 
 * //String voucher = taVoucher.getText() + "\n\n\n\n" + "\t\tTotal Amount:" +
 * txtTotal.getText(); //JOptionPane.showMessageDialog(null, voucher);
 * //txtTotal.setText(String.valueOf(total));
 * 
 * double paid=Double.parseDouble(txtPaid.getText()); double
 * charge=paid-Double.parseDouble(txtTotal.getText());
 * 
 * voucher+="Total Amount:"+txtTotal.getText()+"\n";
 * voucher+="Paid\t:"+txtPaid.getText()+"\n";
 * txtChange.setText(String.valueOf(charge)); txtChange.setEditable(false);
 * txtTotal.setEditable(false); voucher+="Change\t:"+txtChange.getText();
 * 
 * JOptionPane.showMessageDialog(null, voucher);
 * 
 * }
 * 
 * @FXML void selectCategory(ActionEvent event) { ComboBox<String> combo =
 * (ComboBox<String>) event.getSource(); String c_name =
 * combo.getSelectionModel().getSelectedItem(); plist.clear(); try { con =
 * db.getDB(); PreparedStatement pstmt =
 * con.prepareStatement("SELECT Category_ID FROM Category WHERE Name=?");
 * pstmt.setString(1, c_name); ResultSet rs = pstmt.executeQuery(); if
 * (rs.next()) { int cid = rs.getInt(1); pstmt = con
 * .prepareStatement("SELECT Name,Brand,Price,Stock,Product_ID FROM Product WHERE Category_ID=?"
 * ); pstmt.setInt(1, cid); rs = pstmt.executeQuery(); while (rs.next()) {
 * String name = rs.getString(1); String brand = rs.getString(2); double price =
 * rs.getDouble(3); int stock = rs.getInt(4); int pid = rs.getInt(5); Product p
 * = new Product(name, brand, price, stock, pid); plist.add(p); } } con.close();
 * } catch (ClassNotFoundException | SQLException e) { // TODO Auto-generated
 * catch block e.printStackTrace(); } }
 * 
 * 
 * 
 * @FXML void clickVoucherRemove(ActionEvent event) { double total=0;
 * SalesDetail si=tblVoucher.getSelectionModel().getSelectedItem();
 * tblVoucher.getItems().remove(si); for(SalesDetail item:itemList) {
 * //System.out.println(si.getName()+"\t"+si.getPrice()+si.getQuantity()+si.
 * getSubTotal()); total+=item.getSubTotal(); } tblVoucher.setItems(itemList);
 * //tblVoucher.getItems().add(item);
 * 
 * txtTotal.setText(String.valueOf(total)); } }
 */

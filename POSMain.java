package controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class POSMain extends Application {
	static Stage primaryStage;  //user define variable

	public static Stage getPrimaryStage() {
		return primaryStage;
	}

	public static void setPrimaryStage(Stage primaryStage) {
		POSMain.primaryStage = primaryStage;
	}

	public static void main(String[] args) {
        launch(args);
	}

	@Override
	public void start(Stage stage) throws Exception {
		this.primaryStage=stage;
		Parent root=FXMLLoader.load(getClass().getResource("/view/Homepage.fxml"));
		Scene scene = new Scene(root);
		scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());
		primaryStage.setScene(scene);
		primaryStage.show();
		}

}

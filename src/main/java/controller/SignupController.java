package controller;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Model;
import model.User;

public class SignupController {
	@FXML
	private TextField username;
	@FXML
	private TextField password;
	@FXML
	private TextField firstName;
	@FXML
	private TextField lastName;
	@FXML
	private Button createUser;
	@FXML
	private Button close;
	@FXML
	private Label status;
	
	private Stage stage;
	private Stage parentStage;
	private Model model;
	
	public SignupController(Stage parentStage, Model model) {
		this.stage = new Stage();
		this.parentStage = parentStage;
		this.model = model;
	}

	@FXML
	public void initialize() {
		createUser.setOnAction(event -> signupUser());

		close.setOnAction(event -> {
			stage.close();
			parentStage.show();
		});
	}

	public void signupUser(){
		if (!username.getText().isEmpty() && !password.getText().isEmpty() && !firstName.getText().isEmpty() && !lastName.getText().isEmpty()) {
			User user;
			try {
				user = model.getUserDao().createUser(username.getText(), password.getText(),  firstName.getText(), lastName.getText());
				if (user != null) {
					status.setText("Created " + user.getUsername());
					status.setTextFill(Color.GREEN);
					username.clear();
					password.clear();
					firstName.clear();
					lastName.clear();
				} else {
					status.setText("Cannot create user");
					status.setTextFill(Color.RED);
					password.clear();
				}
			} catch (SQLException e) {
				status.setText(e.getMessage());
				status.setTextFill(Color.RED);
				password.clear();
			}catch (IllegalArgumentException e) {
				status.setText(e.getMessage());
				status.setTextFill(Color.RED);
				password.clear();
			}

		} else {
			status.setText("Empty username or password or firstname or lastname");
			status.setTextFill(Color.RED);
			password.clear();
		}
	}

	public void signupShowStage(Pane root) {
		Scene scene = new Scene(root, 500, 500);
		stage.setScene(scene);
		stage.setResizable(true);
		stage.setTitle("Sign up");
		stage.show();
	}
}

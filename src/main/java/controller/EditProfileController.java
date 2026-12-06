package controller;

import java.sql.SQLException;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import model.Model;
import model.User;


public class EditProfileController {
    @FXML
    private Label usernameLabel;
    @FXML
    private TextField fristNameTextField;
    @FXML
    private TextField lastNameTextField;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Label error;

    private Model model;
    private Stage stage;
    private LoanDashboardController loanDashboardController;
    public EditProfileController(Model model, Stage stage, LoanDashboardController loanDashboardController) {
        this.model = model;
        this.stage = stage;
        this.loanDashboardController = loanDashboardController;
    }

    @FXML
    private void initialize() {
        usernameLabel.setText(model.getCurrentUser().getUsername());
        fristNameTextField.setText(model.getCurrentUser().getFirstName());
        lastNameTextField.setText(model.getCurrentUser().getLastName());
        saveButton.setOnAction(e -> save());
        cancelButton.setOnAction(e -> stageClose());
    }
    private void save() {
        String username = model.getCurrentUser().getUsername();
        String firstName = fristNameTextField.getText().trim();
        String lastName = lastNameTextField.getText().trim();
        try{
            model.getUserDao().updateUserFirstNameAndLastName(username, firstName, lastName);
            model.getCurrentUser().setFirstName(firstName);
            model.getCurrentUser().setLastName(lastName);
            loanDashboardController.loadNames();
            stage.close();
            loanDashboardController.getStage().show();
        }catch(SQLException e){
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }catch(IllegalArgumentException e){
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    private void stageClose() {
        stage.close();
        loanDashboardController.getStage().show();
    }

    public void editProfileShowStage(Parent root) {
        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Edit Profile");
        stage.show();
    }

}

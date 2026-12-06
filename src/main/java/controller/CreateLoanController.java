package controller;

import java.sql.SQLException;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import model.Model;
import model.User;

public class CreateLoanController {
    @FXML
    private Button createButton;
    @FXML
    private Button cancelButton;

    @FXML
    private TextField itemCodeColumn;
    @FXML
    private TextField itemNameColumn;
    @FXML
    private TextField borrowerNameColumn;
    @FXML
    private ComboBox<String> categoryColumn;
    @FXML
    private DatePicker dueDateColumn;
    @FXML
    private TextArea noteColumn;
    @FXML
    private Label error;



    private Model model;
    private Stage stage;
    private LoanDashboardController loanDashboardController;
    public CreateLoanController(Model model, Stage stage, LoanDashboardController loanDashboardController) {
        this.model = model;
        this.stage = stage;
        this.loanDashboardController = loanDashboardController;
    }
    @FXML
    public void initialize() {
        categoryColumn.getItems().addAll("Tools", "Electronics", "Outdoor", "Other");
        createButton.setOnAction(e -> handleCreate());
        cancelButton.setOnAction(e -> handleCancel());
    }

    @FXML
    private void handleCreate() {
        //loanID設成0，為了讓他運作，但他會被忽略，在LoanDaoImpl
        try{
        User currentUser = model.getCurrentUser();
        model.getLoanDao().createLoan(currentUser, itemCodeColumn.getText().trim(), itemNameColumn.getText().trim(),
                borrowerNameColumn.getText().trim(), categoryColumn.getValue(),
                LocalDate.now(), dueDateColumn.getValue(), noteColumn.getText().trim());
        loanDashboardController.loadLoans();
        stage.close();
        loanDashboardController.getStage().show();

        }catch (SQLException | IllegalArgumentException e){
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    @FXML
    private void handleCancel() {
        stage.close();
        loanDashboardController.getStage().show();
    }

}

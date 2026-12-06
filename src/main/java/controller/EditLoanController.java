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
import model.Loan;
import model.Model;
import model.User;

public class EditLoanController {
    @FXML
    private Label loanIDLabel;
    @FXML
    private TextField itemCodeTextField;
    @FXML
    private TextField itemNameTextField;
    @FXML
    private TextField borrowerNameTextField;
    @FXML
    private ComboBox<String> categoryComboBox;
    @FXML
    private Label loanDateLabel;
    @FXML
    private DatePicker dueDatePicker;
    @FXML
    private TextArea noteTextArea;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Label errorLabel;


    private Model model;
    private Stage stage;
    private LoanDashboardController loanDashboardController;
    private Loan loan;

    public EditLoanController(Model model, Stage stage, LoanDashboardController loanDashboardController, Loan loan) {
        this.model = model;
        this.stage = stage;
        this.loanDashboardController = loanDashboardController;
        this.loan = loan;
    }

    @FXML
    public void initialize() {
        loanIDLabel.setText(String.valueOf(loan.getLoanID()));
        itemCodeTextField.setText(loan.getItemCode());
        itemNameTextField.setText(loan.getItemName());
        borrowerNameTextField.setText(loan.getBorrowerName());
        categoryComboBox.setValue(loan.getCategory());
        categoryComboBox.getItems().addAll("Tools", "Electronics", "Outdoor", "Other");
        loanDateLabel.setText(loan.getLoanDate().toString());
        dueDatePicker.setValue(loan.getDueDate());
        noteTextArea.setText(loan.getNote());

        saveButton.setOnAction(e -> save(loan));
        deleteButton.setOnAction(e -> deleteLoan());
        cancelButton.setOnAction(e -> {
            stage.close();
            loanDashboardController.getStage().show();
        });
    }

    public void save(Loan loan){
        User currentUser = model.getCurrentUser();

        String itemCode = itemCodeTextField.getText();
        String itemName = itemNameTextField.getText();
        String borrowerName = borrowerNameTextField.getText();
        String category = categoryComboBox.getValue();
        LocalDate loanDate = loan.getLoanDate();
        LocalDate dueDate = dueDatePicker.getValue();
        String note = noteTextArea.getText();

        try {
            model.getLoanDao().updateLoan(loan.getLoanID(), currentUser, itemCode, itemName, borrowerName, category, loanDate ,dueDate, note);
            loanDashboardController.loadLoans();
            stage.close();
            loanDashboardController.getStage().show();
        }catch (SQLException | IllegalArgumentException e){
            errorLabel.setText(e.getMessage());
            errorLabel.setTextFill(Color.RED);
        }
    }
    public void deleteLoan(){
        User currentUser = model.getCurrentUser();
        try {
            model.getLoanDao().deleteLoan(loan.getLoanID(), currentUser.getUsername());
            loanDashboardController.loadLoans();
            stage.close();
            loanDashboardController.getStage().show();

        }catch(SQLException e){
            errorLabel.setText(e.getMessage());
            errorLabel.setTextFill(Color.RED);
        }
    }
}

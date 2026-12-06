package controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Loan;
import model.Model;

import java.util.*;

public class LoanDashboardController {
    @FXML
    private Label userNameLabel;
    @FXML
    private Label welcome;
    @FXML
    private TableView<Loan> loanTable;
    @FXML
    private TableColumn<Loan, Integer> loanIdColumn;
    @FXML
    private TableColumn<Loan, String> itemCodeColumn;
    @FXML
    private TableColumn<Loan, String> itemNameColumn;
    @FXML
    private TableColumn<Loan, String> borrowerNameColumn;
    @FXML
    private TableColumn<Loan, String> categoryColumn;
    @FXML
    private TableColumn<Loan, LocalDate> loanDateColumn;
    @FXML
    private TableColumn<Loan, LocalDate> dueDateColumn;
    @FXML
    private TableColumn<Loan, LocalDate> returnDateColumn;
    @FXML
    private TableColumn<Loan, String> noteColumn;
    @FXML
    private TableColumn<Loan, String> statusColumn;
    @FXML
    private TableColumn<Loan, Void> editColumn;
    @FXML
    private TableColumn<Loan, Void> markReturnColumn;
    @FXML
    private Button refreshButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button editProfileButton;
    @FXML
    private Button createLoanButton;
    @FXML
    private Button exportButton;
    @FXML
    private Button logOutButton;
    @FXML
    private Button closeButton;
    @FXML
    private Label error;


    private Model model;
    private Stage stage;

    public LoanDashboardController(Model model) {
        this.stage = new Stage();
        this.model = model;
    }

    public Stage getStage() {
        return stage;
    }

    @FXML
    public void initialize() {
        loadNames();
        userNameLabel.setText("Username: " + model.getCurrentUser().getUsername());

        loanIdColumn.setCellValueFactory(new PropertyValueFactory<>("loanID"));
        itemCodeColumn.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        borrowerNameColumn.setCellValueFactory(new PropertyValueFactory<>("borrowerName"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        loanDateColumn.setCellValueFactory(new PropertyValueFactory<>("loanDate"));
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        // If return date is null, show --
        returnDateColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        returnDateColumn.setCellFactory(column -> new TableCell<Loan, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if(empty){
                    setText(null);
                }else if (date == null){
                    setText("--");
                }else {
                    setText(date.toString());
                }
            }
        });
        // If return date is null or empty, show --
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        noteColumn.setCellFactory(column -> new TableCell<Loan, String>() {
            @Override
            protected void updateItem(String note, boolean empty) {
                super.updateItem(note, empty);
                if(empty){
                    setText(null);
                }else if (note == null || note.isEmpty()){
                    setText("--");
                }else{
                    setText(note);
                }
            }
        });
        // If status is Overdue, show read word. If status is Returned or On loan, show green words.
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<Loan, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(status);
                    if ("Returned".equals(status) || "On loan".equals(status)) {
                        setTextFill(Color.GREEN);
                    } else {
                        setTextFill(Color.RED);
                    }
                }
            }
        });

        // mark return and edit depend on return date, so do not need setCellValueFactory
        markReturnColumn.setCellFactory(column -> new TableCell<Loan, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }
                Loan loan = getTableView().getItems().get(getIndex());
                if (loan.getReturnDate() != null) {
                    setGraphic(new Label("Returned"));
                }else{
                    Button returnButton = new Button("Mark Return");
                    returnButton.setOnAction(event -> markReturn(loan));
                    setGraphic(returnButton);
                }

            }
        });
        editColumn.setCellFactory(column -> new TableCell<Loan, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }
                Loan loan = getTableView().getItems().get(getIndex());
                if (loan.getReturnDate() != null) {
                    setGraphic(new Label("Cannot edit"));
                }else{
                    Button returnButton = new Button("Edit");
                    returnButton.setOnAction(event -> editLoan(loan));
                    setGraphic(returnButton);
                }

            }
        });

        loadLoans();

        refreshButton.setOnAction(event -> refresh());
        editProfileButton.setOnAction(event -> editProfile());
        createLoanButton.setOnAction(event -> openCreateLoanView());
        exportButton.setOnAction(event -> export());
        logOutButton.setOnAction(event -> logOut());
        closeButton.setOnAction(event -> closeLoanDashboard());
    };

    // Reload loans and names
    public void refresh(){
        loadLoans();
        loadNames();
    }

    public void editProfile() {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/EditProfile.fxml"));
            Stage editProfileStage = new Stage();
            EditProfileController editProfileController = new EditProfileController(model, editProfileStage, this);

            loader.setController(editProfileController);
            Parent root = loader.load();

            editProfileController.editProfileShowStage(root);
            stage.close();

        }catch(IOException e){
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    public void openCreateLoanView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreateLoanView.fxml"));
            Stage createLoanViewStage = new Stage();
            CreateLoanController createLoanController = new CreateLoanController(model, createLoanViewStage, this);
            loader.setController(createLoanController);
            Parent root = loader.load();

            createLoanViewStage.setTitle("Create a Loan");
            Scene scene = new Scene(root);
            createLoanViewStage.setScene(scene);
            createLoanViewStage.show();
            stage.close();

        }catch (IOException e){
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }

    // https://docs.oracle.com/javase/8/javafx/api/javafx/stage/FileChooser.html
    // https://docs.oracle.com/javase/8/docs/api/java/io/File.html
    // https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/nio/file/Files.html
    public void export(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Loan");
        fileChooser.setInitialFileName("loan.txt");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("TXT files", "*.txt")
        );

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        try{
            List<Loan> loans = model.getLoanDao().getLoans(model.getCurrentUser());
            loans.sort(Comparator.comparing(Loan::getLoanDate)
                            .reversed()
                            .thenComparing(Comparator.comparing(Loan::getLoanID).reversed())
                        );

            StringBuilder builder = new StringBuilder();
            builder.append("LoanDesk\n");
            builder.append("Username: ");
            builder.append(model.getCurrentUser().getUsername());
            builder.append("\n");
            builder.append("Name: ");
            builder.append(model.getCurrentUser().getFirstName());
            builder.append(" ");
            builder.append(model.getCurrentUser().getLastName());
            builder.append("\n");
            builder.append("Export Date: ");
            builder.append(LocalDate.now().toString());
            builder.append("\n\n");

            if(!loans.isEmpty()){
                builder.append("Loan ID, Item Code, Item Name, Borrow Name, Category, Loan Date, Due Date, ReturnDate, Note\n");
                for (Loan loan : loans) {
                    builder.append(loan.getLoanID());
                    builder.append(", ");
                    builder.append(loan.getItemCode())
                            .append(", ");
                    builder.append(loan.getItemName())
                            .append(", ");
                    builder.append(loan.getBorrowerName());
                    builder.append(", ");
                    builder.append(loan.getCategory())
                            .append(", ");
                    builder.append(loan.getLoanDate().toString())
                            .append(", ");
                    builder.append(loan.getDueDate().toString())
                            .append(", ");
                    if (loan.getReturnDate() != null) {
                        builder.append(loan.getReturnDate().toString());
                    }else{
                        builder.append("--");
                    }
                    builder.append(", ");
                    if (loan.getNote() != null && !loan.getNote().isEmpty()) {
                            builder.append(loan.getNote());
                    }else{
                        builder.append("--");
                    }
                    builder.append("\n");
                }
            }else{
                builder.append("There are no loan records.");
            }

            Files.writeString(file.toPath(), builder.toString());

        } catch (SQLException | IOException e) {
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }

    public void logOut(){
        model.setCurrentUser(null);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"));

            // Customize controller instance
            Stage loginStage = new Stage();
            LoginController loginController = new LoginController(loginStage, model);

            loader.setController(loginController);

            GridPane root = loader.load();

            loginController.loginShowStage(root);
            stage.close();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    public void closeLoanDashboard() {
        stage.close();
    }

    // https://docs.oracle.com/javase/8/docs/api/java/util/Comparator.html
    public void loadLoans() {
        try{
            String username = model.getCurrentUser().getUsername();
            List<Loan> loans = model.getLoanDao().getLoans(model.getCurrentUser());
            loans.sort(Comparator.comparing(Loan::getLoanDate)
                    .reversed()
                    .thenComparing(Comparator.comparing(Loan::getLoanID).reversed())
            );
            loanTable.setItems(FXCollections.observableArrayList(loans));
        } catch (SQLException e) {
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    public void loadNames() {
        welcome.setText("Welcome   " + model.getCurrentUser().getFirstName() + " " + model.getCurrentUser().getLastName());
    }
    public void markReturn(Loan loan) {
        try {
            model.getLoanDao().markReturn(loan.getLoanID());
            loadLoans();
        }catch (SQLException e){
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }
    public void editLoan(Loan loan) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/EditLoanView.fxml"));
            Stage editLoanStage = new Stage();
            EditLoanController editLoanController = new EditLoanController(model, editLoanStage, this, loan);
            loader.setController(editLoanController);
            Parent root = loader.load();

            editLoanStage.setTitle("Edit Loan");
            editLoanStage.setScene(new Scene(root));
            editLoanStage.show();
            stage.close();

        }catch(IOException e){
            e.printStackTrace();
            error.setText(e.getMessage());
            error.setTextFill(Color.RED);
        }
    }

    public void dashboardShowStage(Pane root) {
        Scene scene = new Scene(root, 1600, 800);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Loan Dashboard");
        stage.show();
    }
}

package model;


import java.time.LocalDate; //https://docs.oracle.com/javase/8/docs/api/java/time/LocalDate.html

public class Loan {
    private int loanID;
    private User user;

    private String itemCode;
    private String itemName;
    private String borrowerName;
    private String category;

    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String note;

    public Loan(int loanID, User user, String itemCode, String itemName, String borrowerName, String category,
                LocalDate loanDate, LocalDate dueDate, LocalDate returnDate ,String note) {
        itemCode = itemCode.trim().toUpperCase();
        itemName = itemName.trim();
        borrowerName = borrowerName.trim();

        LoanValidator.isValidItemCode(itemCode);
        LoanValidator.isValidItemName(itemName);
        LoanValidator.isValidBorrowerName(borrowerName);
        LoanValidator.isDueDateBeforeOrEqualLoanDate(loanDate, dueDate);
        LoanValidator.isValidNate(note);


        this.loanID = loanID;
        this.user = user;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.borrowerName = borrowerName;
        this.category = category;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.note = note;
    }

    public int getLoanID() {
        return loanID;
    }
    public User getUser() {
        return user;
    }
    public String getItemCode() {
        return itemCode;
    }
    public String getItemName() {
        return itemName;
    }
    public String getBorrowerName() {
        return borrowerName;
    }
    public String getCategory() {
        return category;
    }
    public LocalDate getLoanDate() {
        return loanDate;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public LocalDate getReturnDate() {
        return returnDate;
    }
    public String getNote() {
        return note;
    }
    public String getStatus(){
        if (returnDate != null){
            return "Returned";
        }
        if (dueDate.isBefore(LocalDate.now())){
            return "Overdue";
        }
        return "On loan";
    }


}

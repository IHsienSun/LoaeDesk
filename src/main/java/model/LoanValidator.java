package model;

import java.time.LocalDate;

public class LoanValidator {
    public static void isValidItemCode(String itemCode){
        String code = itemCode.trim().toUpperCase();
        if (code.length() < 1 || code.length() > 20){
            throw new IllegalArgumentException("Item code must be between 1 and 20 characters");
        }
        if (!code.matches("[A-Z0-9-]+")){
            throw new IllegalArgumentException("Item code must be letters, number or -");
        };
        return;
    }
    public static void isValidItemName(String itemName){
        String name = itemName.trim();
        if (name.length() < 1 || name.length() > 80){
            throw new IllegalArgumentException("Item name must be between 1 and 80 characters");
        }
        return;
    }
    public static void isDueDateBeforeOrEqualLoanDate(LocalDate loanDate, LocalDate dueDate) {
        if (!(loanDate.isBefore(dueDate) || loanDate.isEqual(dueDate))){
            throw new IllegalArgumentException("Loan date must be before due date or equal due date");
        }
        return;
    }
    public static void isValidBorrowerName(String borrowerName){
        if (borrowerName.length() < 1 || borrowerName.length() > 60){
            throw new IllegalArgumentException("Borrower name must be between 1 and 60 characters");
        }
        return;
    }
    public static void isValidNate(String note){
        if (note != null){
            if (note.length() > 250){
                throw new IllegalArgumentException("Nate must be in 250 characters");
            }
        }
    }
}

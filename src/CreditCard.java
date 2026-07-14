import java.io.Serializable;

public class CreditCard implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bankName;
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    private String cardHolderName;
    private double creditLimit;
    private double currentBalance; // Outstanding dues

    public CreditCard(String bankName, String cardNumber, String expiryDate, String cvv, String cardHolderName, double creditLimit) {
        this.bankName = bankName;
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
        this.cardHolderName = cardHolderName;
        this.creditLimit = creditLimit;
        this.currentBalance = 0.0;
    }

    public String getBankName() {
        return bankName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getCvv() {
        return cvv;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public double getCurrentBalance() {
        return currentBalance;
    }

    public boolean spend(double amount) {
        if (amount > 0 && (currentBalance + amount) <= creditLimit) {
            currentBalance += amount;
            return true;
        }
        return false;
    }

    public boolean payDues(double amount) {
        if (amount > 0 && amount <= currentBalance) {
            currentBalance -= amount;
            return true;
        }
        return false;
    }
}

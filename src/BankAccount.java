import java.io.Serializable;

public class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bankName;
    private String accountNumber;
    private String upiPin; // 4-digit PIN for UPI transfers
    private double balance;
    private DebitCard debitCard;

    public BankAccount(String bankName, String accountNumber, String upiPin, double balance, DebitCard debitCard) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.upiPin = upiPin;
        this.balance = balance;
        this.debitCard = debitCard;
    }

    public String getBankName() {
        return bankName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public boolean validateUpiPin(String pin) {
        return this.upiPin.equals(pin);
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public DebitCard getDebitCard() {
        return debitCard;
    }
}

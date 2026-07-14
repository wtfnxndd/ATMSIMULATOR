import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String phoneNumber;
    private String upiId;
    private String appPasscode; // 6-digit App PIN
    
    private List<BankAccount> bankAccounts;
    private List<CreditCard> creditCards;
    private List<Transaction> transactions;

    public UserProfile(String name, String phoneNumber, String appPasscode) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.appPasscode = appPasscode;
        this.upiId = phoneNumber + "@paytm"; // Default generated UPI ID
        this.bankAccounts = new ArrayList<>();
        this.creditCards = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getUpiId() {
        return upiId;
    }

    public String getAppPasscode() {
        return appPasscode;
    }

    public List<BankAccount> getBankAccounts() {
        return bankAccounts;
    }

    public List<CreditCard> getCreditCards() {
        return creditCards;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void addBankAccount(BankAccount account) {
        this.bankAccounts.add(account);
    }

    public void addCreditCard(CreditCard card) {
        this.creditCards.add(card);
    }

    public void addTransaction(Transaction tx) {
        // Add to the front of history for reverse-chronological order
        this.transactions.add(0, tx);
    }
}

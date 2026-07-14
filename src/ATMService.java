import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ATMService {
    private UserProfile currentProfile;
    private static final String DATA_DIR = "data";
    private Random random = new Random();

    public ATMService() {
        // Ensure data directory exists
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public boolean register(String name, String phone, String passcode) {
        if (profileExists(phone)) {
            return false;
        }
        UserProfile newProfile = new UserProfile(name, phone, passcode);
        saveProfile(newProfile);
        return true;
    }

    public boolean login(String phone, String passcode) {
        UserProfile profile = loadProfile(phone);
        if (profile != null && profile.getAppPasscode().equals(passcode)) {
            currentProfile = profile;
            return true;
        }
        return false;
    }

    public void logout() {
        currentProfile = null;
    }

    public UserProfile getCurrentProfile() {
        return currentProfile;
    }

    public void saveCurrentProfile() {
        if (currentProfile != null) {
            saveProfile(currentProfile);
        }
    }

    public boolean profileExists(String phone) {
        File file = new File(DATA_DIR + "/profile_" + phone + ".dat");
        return file.exists();
    }

    public void saveProfile(UserProfile profile) {
        try {
            FileOutputStream fos = new FileOutputStream(DATA_DIR + "/profile_" + profile.getPhoneNumber() + ".dat");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(profile);
            oos.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public UserProfile loadProfile(String phone) {
        try {
            File file = new File(DATA_DIR + "/profile_" + phone + ".dat");
            if (!file.exists()) return null;
            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);
            UserProfile profile = (UserProfile) ois.readObject();
            ois.close();
            fis.close();
            return profile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Find profile on disk by UPI ID
    public UserProfile findProfileByUpi(String upiId) {
        File dir = new File(DATA_DIR);
        File[] files = dir.listFiles((d, name) -> name.startsWith("profile_") && name.endsWith(".dat"));
        if (files != null) {
            for (File file : files) {
                try (FileInputStream fis = new FileInputStream(file);
                     ObjectInputStream ois = new ObjectInputStream(fis)) {
                    UserProfile profile = (UserProfile) ois.readObject();
                    if (profile.getUpiId().equalsIgnoreCase(upiId)) {
                        return profile;
                    }
                } catch (Exception e) {
                    // Ignore corrupted files
                }
            }
        }
        return null;
    }

    // Helper: generate card credentials
    private String generateCardNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(1000 + random.nextInt(9000));
            if (i < 3) sb.append(" ");
        }
        return sb.toString();
    }

    private String generateCvv() {
        return String.valueOf(100 + random.nextInt(900));
    }

    private String generateAccountNumber() {
        return "ACT" + (100000 + random.nextInt(900000));
    }

    // Link Bank Account
    public boolean linkBankAccount(String bankName, double initialDeposit, String upiPin) {
        if (currentProfile == null) return false;
        
        String accNum = generateAccountNumber();
        String cardNum = generateCardNumber();
        String cvv = generateCvv();
        
        DebitCard debitCard = new DebitCard(cardNum, "12/31", cvv, currentProfile.getName());
        BankAccount bankAccount = new BankAccount(bankName, accNum, upiPin, initialDeposit, debitCard);
        
        currentProfile.addBankAccount(bankAccount);
        currentProfile.addTransaction(new Transaction("Bank Link", initialDeposit, "Linked " + bankName + " (" + accNum + ")"));
        
        saveCurrentProfile();
        return true;
    }

    // Add Credit Card
    public boolean addCreditCard(String bankName, double creditLimit) {
        if (currentProfile == null) return false;
        
        String cardNum = generateCardNumber();
        String cvv = generateCvv();
        
        CreditCard creditCard = new CreditCard(bankName, cardNum, "06/31", cvv, currentProfile.getName(), creditLimit);
        currentProfile.addCreditCard(creditCard);
        currentProfile.addTransaction(new Transaction("Credit Card Link", creditLimit, "Linked " + bankName + " Credit Card"));
        
        saveCurrentProfile();
        return true;
    }

    // Send money via UPI
    public boolean sendUpiPayment(String targetUpiId, BankAccount sourceBank, double amount, String upiPin) {
        if (currentProfile == null || sourceBank == null || amount <= 0) return false;
        
        // Validate PIN
        if (!sourceBank.validateUpiPin(upiPin)) {
            return false;
        }

        // Validate Balance
        if (sourceBank.getBalance() < amount) {
            return false;
        }

        // Find recipient profile
        UserProfile recipient = findProfileByUpi(targetUpiId);
        if (recipient == null) {
            return false;
        }

        // Check if recipient has a linked bank account
        if (recipient.getBankAccounts().isEmpty()) {
            return false;
        }
        
        BankAccount targetBank = recipient.getBankAccounts().get(0); // pay to primary account

        // Perform transaction
        if (sourceBank.withdraw(amount)) {
            targetBank.deposit(amount);
            
            // Log for sender
            currentProfile.addTransaction(new Transaction("UPI Sent", amount, "To: " + targetUpiId + " (From " + sourceBank.getBankName() + ")"));
            // Log for recipient
            recipient.addTransaction(new Transaction("UPI Received", amount, "From: " + currentProfile.getUpiId() + " (To " + targetBank.getBankName() + ")"));
            
            // Save both profiles
            saveCurrentProfile();
            saveProfile(recipient);
            return true;
        }
        
        return false;
    }

    // Pay with Credit Card
    public boolean payWithCreditCard(CreditCard card, double amount, String merchantDetails) {
        if (currentProfile == null || card == null || amount <= 0) return false;
        if (card.spend(amount)) {
            currentProfile.addTransaction(new Transaction("Card Spend", amount, merchantDetails + " (" + card.getBankName() + " CC)"));
            saveCurrentProfile();
            return true;
        }
        return false;
    }

    // Repay Credit Card Dues using Bank Account
    public boolean repayCreditCard(CreditCard card, BankAccount sourceBank, double amount, String upiPin) {
        if (currentProfile == null || card == null || sourceBank == null || amount <= 0) return false;
        if (!sourceBank.validateUpiPin(upiPin)) return false;
        if (sourceBank.getBalance() < amount) return false;
        if (card.getCurrentBalance() < amount) return false;

        if (sourceBank.withdraw(amount)) {
            card.payDues(amount);
            currentProfile.addTransaction(new Transaction("Card Repayment", amount, card.getBankName() + " CC Dues"));
            saveCurrentProfile();
            return true;
        }
        return false;
    }
}

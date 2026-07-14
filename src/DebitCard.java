import java.io.Serializable;

public class DebitCard implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    private String cardHolderName;

    public DebitCard(String cardNumber, String expiryDate, String cvv, String cardHolderName) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
        this.cardHolderName = cardHolderName;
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
}

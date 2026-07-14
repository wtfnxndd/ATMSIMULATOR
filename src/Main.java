import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.Font;
import java.awt.Color;

public class Main {
    public static void main(String[] args) {
        // Setup modern look and feel
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            // Customize some global UI properties for a more professional look
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            
            // Custom Colors
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Button.font", new Font("Inter", Font.BOLD, 14));
            UIManager.put("Label.font", new Font("Inter", Font.PLAIN, 14));
            UIManager.put("TextField.font", new Font("Inter", Font.PLAIN, 14));
            
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(() -> {
            ATMService atmService = new ATMService();
            LoginFrame loginFrame = new LoginFrame(atmService);
            loginFrame.setVisible(true);
        });
    }
}

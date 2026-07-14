import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {
    private ATMService atmService;
    private JLabel balanceLabel;
    private JTabbedPane tabbedPane;
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    // Home View Elements
    private JLabel headerNameLabel;
    private JLabel headerUpiIdLabel;

    public DashboardFrame(ATMService service) {
        this.atmService = service;
        
        setTitle("UPI Pay - Dashboard");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Container
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        headerPanel.setPreferredSize(new Dimension(800, 60));
        
        // Left User Identity Block
        JPanel userBlock = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        // Circular Avatar placeholder
        JLabel avatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(142, 68, 173));
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Inter", Font.BOLD, 14));
                String initials = "";
                UserProfile profile = atmService.getCurrentProfile();
                if (profile != null && profile.getName().length() > 0) {
                    initials = String.valueOf(profile.getName().charAt(0)).toUpperCase();
                }
                FontMetrics fm = g2.getFontMetrics();
                int x = (36 - fm.stringWidth(initials)) / 2;
                int y = (36 + fm.getAscent() - fm.getDescent()) / 2 - 2;
                g2.drawString(initials, x, y);
            }
        };
        avatarLabel.setPreferredSize(new Dimension(36, 36));
        
        JPanel textBlock = new JPanel();
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));
        headerNameLabel = new JLabel("Welcome");
        headerNameLabel.setFont(new Font("Inter", Font.BOLD, 14));
        headerUpiIdLabel = new JLabel("UPI");
        headerUpiIdLabel.setFont(new Font("Inter", Font.ITALIC, 11));
        headerUpiIdLabel.setForeground(Color.GRAY);
        textBlock.add(headerNameLabel);
        textBlock.add(headerUpiIdLabel);
        
        userBlock.add(avatarLabel);
        userBlock.add(textBlock);
        
        // Right Action Block
        JButton logoutButton = new JButton("Lock Wallet");
        logoutButton.setFont(new Font("Inter", Font.BOLD, 12));
        logoutButton.addActionListener(e -> {
            atmService.logout();
            new LoginFrame(atmService).setVisible(true);
            this.dispose();
        });
        
        headerPanel.add(userBlock, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        updateHeaderAndData();
        
        // Tabbed Panel
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Inter", Font.BOLD, 13));
        
        tabbedPane.addTab("Home / Pay", createHomePanel());
        tabbedPane.addTab("Bank Accounts", createBanksPanel());
        tabbedPane.addTab("Credit Cards", createCreditCardsPanel());
        tabbedPane.addTab("Passbook History", createHistoryPanel());
        
        tabbedPane.addChangeListener(e -> {
            updateHeaderAndData();
            int selected = tabbedPane.getSelectedIndex();
            // Refresh tables and views dynamically
            if (selected == 0) {
                tabbedPane.setComponentAt(0, createHomePanel());
            } else if (selected == 1) {
                tabbedPane.setComponentAt(1, createBanksPanel());
            } else if (selected == 2) {
                tabbedPane.setComponentAt(2, createCreditCardsPanel());
            } else if (selected == 3) {
                tabbedPane.setComponentAt(3, createHistoryPanel());
            }
        });
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }
    
    private void updateHeaderAndData() {
        UserProfile p = atmService.getCurrentProfile();
        if (p != null) {
            headerNameLabel.setText(p.getName() + " (" + p.getPhoneNumber() + ")");
            headerUpiIdLabel.setText(p.getUpiId());
        }
    }
    
    // --- HOME PANEL ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Quick Balance Card
        JPanel balanceCard = new JPanel();
        balanceCard.setLayout(new BoxLayout(balanceCard, BoxLayout.Y_AXIS));
        balanceCard.setBackground(new Color(142, 68, 173));
        balanceCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel balanceTitle = new JLabel("TOTAL ASSET BALANCE (ALL BANKS)");
        balanceTitle.setForeground(new Color(230, 210, 250));
        balanceTitle.setFont(new Font("Inter", Font.BOLD, 12));
        
        double totalBalance = 0;
        UserProfile user = atmService.getCurrentProfile();
        if (user != null) {
            for (BankAccount ba : user.getBankAccounts()) {
                totalBalance += ba.getBalance();
            }
        }
        
        balanceLabel = new JLabel(currencyFormat.format(totalBalance));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font("Inter", Font.BOLD, 36));
        
        balanceCard.add(balanceTitle);
        balanceCard.add(Box.createVerticalStrut(5));
        balanceCard.add(balanceLabel);
        
        panel.add(balanceCard, BorderLayout.NORTH);
        
        // UPI Send Form
        JPanel payForm = new JPanel(new GridBagLayout());
        payForm.setBorder(BorderFactory.createTitledBorder("Send Money via UPI"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel targetLabel = new JLabel("Recipient UPI ID:");
        targetLabel.setFont(new Font("Inter", Font.BOLD, 12));
        payForm.add(targetLabel, gbc);
        
        gbc.gridx = 1;
        JTextField upiIdField = new JTextField(20);
        upiIdField.putClientProperty("JTextField.placeholderText", "e.g. mobile@paytm");
        payForm.add(upiIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel sourceLabel = new JLabel("Pay From Account:");
        sourceLabel.setFont(new Font("Inter", Font.BOLD, 12));
        payForm.add(sourceLabel, gbc);
        
        gbc.gridx = 1;
        JComboBox<String> bankSelector = new JComboBox<>();
        if (user != null) {
            for (BankAccount ba : user.getBankAccounts()) {
                bankSelector.addItem(ba.getBankName() + " (" + ba.getAccountNumber() + ")");
            }
        }
        payForm.add(bankSelector, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel amountLabel = new JLabel("Amount (₹):");
        amountLabel.setFont(new Font("Inter", Font.BOLD, 12));
        payForm.add(amountLabel, gbc);
        
        gbc.gridx = 1;
        JTextField amountField = new JTextField(15);
        amountField.putClientProperty("JTextField.placeholderText", "Amount In Rupees");
        payForm.add(amountField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel pinLabel = new JLabel("Enter 4-Digit UPI PIN:");
        pinLabel.setFont(new Font("Inter", Font.BOLD, 12));
        payForm.add(pinLabel, gbc);
        
        gbc.gridx = 1;
        JPasswordField pinField = new JPasswordField(6);
        pinField.putClientProperty("JTextField.placeholderText", "UPI PIN");
        payForm.add(pinField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel responseLabel = new JLabel(" ");
        responseLabel.setFont(new Font("Inter", Font.ITALIC, 11));
        responseLabel.setForeground(Color.RED);
        payForm.add(responseLabel, gbc);
        
        gbc.gridy++;
        JButton payButton = new JButton("Confirm & Send UPI Payment");
        payButton.setBackground(new Color(46, 204, 113));
        payButton.setForeground(Color.WHITE);
        payButton.setFont(new Font("Inter", Font.BOLD, 14));
        payButton.setEnabled(false);
        payForm.add(payButton, gbc);

        // Validation for Payment Form
        Runnable runValidator = () -> {
            String target = upiIdField.getText().trim();
            String amtStr = amountField.getText().trim();
            String pinStr = new String(pinField.getPassword()).trim();
            
            if (target.isEmpty() || amtStr.isEmpty() || pinStr.isEmpty()) {
                responseLabel.setText(" ");
                payButton.setEnabled(false);
                return;
            }
            
            if (user != null && target.equalsIgnoreCase(user.getUpiId())) {
                responseLabel.setForeground(Color.RED);
                responseLabel.setText("Cannot send payments to yourself.");
                payButton.setEnabled(false);
                return;
            }
            
            UserProfile recipient = atmService.findProfileByUpi(target);
            if (recipient == null) {
                responseLabel.setForeground(Color.RED);
                responseLabel.setText("UPI ID not registered on this simulator.");
                payButton.setEnabled(false);
                return;
            }
            
            try {
                double amt = Double.parseDouble(amtStr);
                if (amt <= 0) {
                    responseLabel.setForeground(Color.RED);
                    responseLabel.setText("Amount must be greater than zero.");
                    payButton.setEnabled(false);
                    return;
                }
                
                int index = bankSelector.getSelectedIndex();
                if (index < 0) {
                    responseLabel.setForeground(Color.RED);
                    responseLabel.setText("No bank accounts linked to draw funds.");
                    payButton.setEnabled(false);
                    return;
                }
                
                BankAccount ba = user.getBankAccounts().get(index);
                if (amt > ba.getBalance()) {
                    responseLabel.setForeground(Color.RED);
                    responseLabel.setText("Insufficient balance. Target account max: " + currencyFormat.format(ba.getBalance()));
                    payButton.setEnabled(false);
                    return;
                }

                if (!pinStr.matches("\\d{4}")) {
                    responseLabel.setForeground(Color.RED);
                    responseLabel.setText("UPI PIN must be exactly 4 digits.");
                    payButton.setEnabled(false);
                    return;
                }

                responseLabel.setForeground(new Color(46, 204, 113));
                responseLabel.setText("Transfer Details valid (Payee: " + recipient.getName() + "). Ready to transfer.");
                payButton.setEnabled(true);

            } catch (NumberFormatException e) {
                responseLabel.setForeground(Color.RED);
                responseLabel.setText("Amount must be a numeric value.");
                payButton.setEnabled(false);
            }
        };

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { swingValidate(); }
            public void removeUpdate(DocumentEvent e) { swingValidate(); }
            public void changedUpdate(DocumentEvent e) { swingValidate(); }
            private void swingValidate() { SwingUtilities.invokeLater(runValidator); }
        };
        upiIdField.getDocument().addDocumentListener(dl);
        amountField.getDocument().addDocumentListener(dl);
        pinField.getDocument().addDocumentListener(dl);
        bankSelector.addActionListener(e -> runValidator.run());

        payButton.addActionListener(e -> {
            int index = bankSelector.getSelectedIndex();
            if (index >= 0 && user != null) {
                BankAccount ba = user.getBankAccounts().get(index);
                double amt = Double.parseDouble(amountField.getText().trim());
                String pin = new String(pinField.getPassword()).trim();
                String target = upiIdField.getText().trim();
                
                if (atmService.sendUpiPayment(target, ba, amt, pin)) {
                    JOptionPane.showMessageDialog(this, "UPI Payment Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    upiIdField.setText("");
                    amountField.setText("");
                    pinField.setText("");
                    tabbedPane.setComponentAt(0, createHomePanel());
                } else {
                    JOptionPane.showMessageDialog(this, "Payment failed. Please verify your 4-digit UPI PIN.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        panel.add(payForm, BorderLayout.CENTER);
        return panel;
    }
    
    // --- BANKS PANEL ---
    private JPanel createBanksPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Left Column: List of accounts
        JPanel listColumn = new JPanel();
        listColumn.setLayout(new BoxLayout(listColumn, BoxLayout.Y_AXIS));
        listColumn.setBorder(BorderFactory.createTitledBorder("Your Linked Accounts"));
        
        JScrollPane scrollPane = new JScrollPane(listColumn);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        
        UserProfile user = atmService.getCurrentProfile();
        if (user != null && !user.getBankAccounts().isEmpty()) {
            for (BankAccount ba : user.getBankAccounts()) {
                JPanel card = new JPanel(new BorderLayout(5, 5));
                card.setBackground(new Color(245, 246, 250));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                card.setMaximumSize(new Dimension(380, 140));
                
                JLabel bankLabel = new JLabel(ba.getBankName());
                bankLabel.setFont(new Font("Inter", Font.BOLD, 14));
                JLabel accLabel = new JLabel("AC No: XXXXXX" + ba.getAccountNumber().substring(Math.max(0, ba.getAccountNumber().length() - 4)));
                accLabel.setFont(new Font("Inter", Font.PLAIN, 12));
                accLabel.setForeground(Color.GRAY);
                
                JLabel balLabel = new JLabel("Balance: " + currencyFormat.format(ba.getBalance()));
                balLabel.setFont(new Font("Inter", Font.BOLD, 12));
                balLabel.setForeground(new Color(39, 174, 96));
                
                JPanel textPanel = new JPanel();
                textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
                textPanel.setOpaque(false);
                textPanel.add(bankLabel);
                textPanel.add(accLabel);
                textPanel.add(balLabel);
                
                // Show Debit Card Info inside a popup button
                JButton viewCardBtn = new JButton("View Debit Card");
                viewCardBtn.setFont(new Font("Inter", Font.BOLD, 11));
                viewCardBtn.addActionListener(e -> {
                    DebitCard dc = ba.getDebitCard();
                    JOptionPane.showMessageDialog(this, 
                        "--- VIRTUAL DEBIT CARD ---\n" +
                        "Bank Name: " + ba.getBankName() + "\n" +
                        "Card Number: " + dc.getCardNumber() + "\n" +
                        "Expiry Date: " + dc.getExpiryDate() + "\n" +
                        "CVV: " + dc.getCvv() + "\n" +
                        "Cardholder Name: " + dc.getCardHolderName(),
                        "Debit Card Info",
                        JOptionPane.INFORMATION_MESSAGE);
                });
                
                card.add(textPanel, BorderLayout.CENTER);
                card.add(viewCardBtn, BorderLayout.SOUTH);
                
                listColumn.add(card);
                listColumn.add(Box.createVerticalStrut(10));
            }
        } else {
            JLabel noAccounts = new JLabel("No bank accounts linked yet.");
            noAccounts.setAlignmentX(Component.CENTER_ALIGNMENT);
            listColumn.add(noAccounts);
        }
        
        // Right Column: Link Form
        JPanel linkForm = new JPanel(new GridBagLayout());
        linkForm.setBorder(BorderFactory.createTitledBorder("Link / Create New Bank Account"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel chooseLabel = new JLabel("Select Bank Branch:");
        chooseLabel.setFont(new Font("Inter", Font.BOLD, 12));
        linkForm.add(chooseLabel, gbc);
        
        gbc.gridx = 1;
        JComboBox<String> selectBankBox = new JComboBox<>(new String[]{
            "State Bank of India", "HDFC Bank", "ICICI Bank", "Axis Bank", "Punjab National Bank"
        });
        linkForm.add(selectBankBox, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel initialLabel = new JLabel("Initial Balance (₹):");
        initialLabel.setFont(new Font("Inter", Font.BOLD, 12));
        linkForm.add(initialLabel, gbc);
        
        gbc.gridx = 1;
        JTextField depositField = new JTextField(10);
        depositField.putClientProperty("JTextField.placeholderText", "Min ₹500");
        linkForm.add(depositField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel pinLabel = new JLabel("Set 4-Digit UPI PIN:");
        pinLabel.setFont(new Font("Inter", Font.BOLD, 12));
        linkForm.add(pinLabel, gbc);
        
        gbc.gridx = 1;
        JTextField pinField = new JTextField(6);
        pinField.putClientProperty("JTextField.placeholderText", "Enter 4 Digits");
        linkForm.add(pinField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel linkFeedback = new JLabel(" ");
        linkFeedback.setFont(new Font("Inter", Font.ITALIC, 11));
        linkFeedback.setForeground(Color.RED);
        linkForm.add(linkFeedback, gbc);
        
        gbc.gridy++;
        JButton confirmLinkBtn = new JButton("Link Bank Account");
        confirmLinkBtn.setBackground(new Color(142, 68, 173));
        confirmLinkBtn.setForeground(Color.WHITE);
        confirmLinkBtn.setFont(new Font("Inter", Font.BOLD, 14));
        confirmLinkBtn.setEnabled(false);
        linkForm.add(confirmLinkBtn, gbc);
        
        // Validator for Link Bank Account Form
        Runnable linkValidator = () -> {
            String dep = depositField.getText().trim();
            String pin = pinField.getText().trim();
            
            if (dep.isEmpty() || pin.isEmpty()) {
                linkFeedback.setText(" ");
                confirmLinkBtn.setEnabled(false);
                return;
            }
            
            try {
                double amount = Double.parseDouble(dep);
                if (amount < 500) {
                    linkFeedback.setForeground(Color.RED);
                    linkFeedback.setText("Minimum initial deposit of ₹500 required.");
                    confirmLinkBtn.setEnabled(false);
                    return;
                }
                
                if (!pin.matches("\\d{4}")) {
                    linkFeedback.setForeground(Color.RED);
                    linkFeedback.setText("UPI PIN must be exactly 4 digits.");
                    confirmLinkBtn.setEnabled(false);
                    return;
                }
                
                linkFeedback.setForeground(new Color(46, 204, 113));
                linkFeedback.setText("Details valid. Ready to link bank.");
                confirmLinkBtn.setEnabled(true);
            } catch (NumberFormatException ex) {
                linkFeedback.setForeground(Color.RED);
                linkFeedback.setText("Balance must be a valid number.");
                confirmLinkBtn.setEnabled(false);
            }
        };

        DocumentListener dlBanks = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { swingValidate(); }
            public void removeUpdate(DocumentEvent e) { swingValidate(); }
            public void changedUpdate(DocumentEvent e) { swingValidate(); }
            private void swingValidate() { SwingUtilities.invokeLater(linkValidator); }
        };
        depositField.getDocument().addDocumentListener(dlBanks);
        pinField.getDocument().addDocumentListener(dlBanks);

        confirmLinkBtn.addActionListener(e -> {
            String bank = (String) selectBankBox.getSelectedItem();
            double amt = Double.parseDouble(depositField.getText().trim());
            String pin = pinField.getText().trim();
            
            if (atmService.linkBankAccount(bank, amt, pin)) {
                JOptionPane.showMessageDialog(this, "Bank Account linked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                tabbedPane.setComponentAt(1, createBanksPanel());
            } else {
                JOptionPane.showMessageDialog(this, "Linking failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(scrollPane);
        panel.add(linkForm);
        
        return panel;
    }
    
    // --- CREDIT CARDS PANEL ---
    private JPanel createCreditCardsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // List Column
        JPanel listColumn = new JPanel();
        listColumn.setLayout(new BoxLayout(listColumn, BoxLayout.Y_AXIS));
        listColumn.setBorder(BorderFactory.createTitledBorder("Your Linked Credit Cards"));
        
        JScrollPane scrollPane = new JScrollPane(listColumn);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        
        UserProfile user = atmService.getCurrentProfile();
        if (user != null && !user.getCreditCards().isEmpty()) {
            for (CreditCard cc : user.getCreditCards()) {
                JPanel card = new JPanel(new BorderLayout(5, 5));
                card.setBackground(new Color(44, 62, 80)); // Credit Card dark theme
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
                ));
                card.setMaximumSize(new Dimension(380, 160));
                
                JLabel bankLabel = new JLabel(cc.getBankName().toUpperCase() + " CREDIT");
                bankLabel.setForeground(Color.WHITE);
                bankLabel.setFont(new Font("Inter", Font.BOLD, 13));
                
                JLabel numLabel = new JLabel("CARD: " + cc.getCardNumber());
                numLabel.setForeground(new Color(220, 220, 220));
                numLabel.setFont(new Font("Courier New", Font.BOLD, 14));
                
                JLabel limitLabel = new JLabel("Limit: " + currencyFormat.format(cc.getCreditLimit()));
                limitLabel.setForeground(Color.YELLOW);
                limitLabel.setFont(new Font("Inter", Font.BOLD, 11));
                
                JLabel duesLabel = new JLabel("Dues Owed: " + currencyFormat.format(cc.getCurrentBalance()));
                duesLabel.setForeground(new Color(241, 196, 15));
                duesLabel.setFont(new Font("Inter", Font.BOLD, 12));
                
                JPanel infoText = new JPanel();
                infoText.setLayout(new BoxLayout(infoText, BoxLayout.Y_AXIS));
                infoText.setOpaque(false);
                infoText.add(bankLabel);
                infoText.add(numLabel);
                infoText.add(limitLabel);
                infoText.add(duesLabel);
                
                // Card details popup (expiry, CVV)
                JButton revealBtn = new JButton("View CVV / Exp");
                revealBtn.setFont(new Font("Inter", Font.PLAIN, 10));
                revealBtn.addActionListener(e -> {
                    JOptionPane.showMessageDialog(this, 
                        "Cardholder Name: " + cc.getCardHolderName() + "\n" +
                        "Card Number: " + cc.getCardNumber() + "\n" +
                        "CVV: " + cc.getCvv() + "\n" +
                        "Expiry: " + cc.getExpiryDate() + "\n" +
                        "Outstanding Dues: " + currencyFormat.format(cc.getCurrentBalance()) + "\n" +
                        "Available Credit: " + currencyFormat.format(cc.getCreditLimit() - cc.getCurrentBalance()),
                        "Sensative Card Details",
                        JOptionPane.INFORMATION_MESSAGE);
                });
                
                // Purchase merchant simulator
                JButton payMerchantBtn = new JButton("Simulate Spending (₹)");
                payMerchantBtn.addActionListener(e -> {
                    String amtStr = JOptionPane.showInputDialog(this, "Enter spending amount below:", "Simulate Merchant Payment", JOptionPane.QUESTION_MESSAGE);
                    if (amtStr != null && !amtStr.trim().isEmpty()) {
                        try {
                            double amt = Double.parseDouble(amtStr.trim());
                            String merchant = JOptionPane.showInputDialog(this, "Enter Merchant Name:", "Amazon.in");
                            if (merchant == null || merchant.trim().isEmpty()) merchant = "Merchant Spend";
                            if (atmService.payWithCreditCard(cc, amt, merchant)) {
                                JOptionPane.showMessageDialog(this, "Card authorized successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                                tabbedPane.setComponentAt(2, createCreditCardsPanel());
                            } else {
                                JOptionPane.showMessageDialog(this, "Authorization declined. Check credit limit.", "Declined", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                        }
                    }
                });
                
                JPanel bottomActions = new JPanel(new GridLayout(1, 2, 5, 0));
                bottomActions.setOpaque(false);
                bottomActions.add(revealBtn);
                bottomActions.add(payMerchantBtn);
                
                card.add(infoText, BorderLayout.CENTER);
                card.add(bottomActions, BorderLayout.SOUTH);
                
                listColumn.add(card);
                listColumn.add(Box.createVerticalStrut(10));
            }
        } else {
            JLabel noCards = new JLabel("No Credit Cards linked yet.");
            noCards.setAlignmentX(Component.CENTER_ALIGNMENT);
            listColumn.add(noCards);
        }
        
        // Link card form / Repayment Form
        JPanel actionsForm = new JPanel();
        actionsForm.setLayout(new BoxLayout(actionsForm, BoxLayout.Y_AXIS));
        
        JPanel linkSubForm = new JPanel(new GridBagLayout());
        linkSubForm.setBorder(BorderFactory.createTitledBorder("Apply Virtual Credit Card"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel chooseLabel = new JLabel("Select Issuer Bank:");
        chooseLabel.setFont(new Font("Inter", Font.BOLD, 11));
        linkSubForm.add(chooseLabel, gbc);
        
        gbc.gridx = 1;
        JComboBox<String> ccBankBox = new JComboBox<>(new String[]{
            "SBI Credit Dept", "HDFC Credit", "ICICI Bank Cards", "Axis Bank Cards"
        });
        linkSubForm.add(ccBankBox, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        JLabel limitLabel = new JLabel("Desired Limit (₹):");
        limitLabel.setFont(new Font("Inter", Font.BOLD, 11));
        linkSubForm.add(limitLabel, gbc);
        
        gbc.gridx = 1;
        JTextField limitField = new JTextField(8);
        limitField.putClientProperty("JTextField.placeholderText", "e.g. ₹50000");
        linkSubForm.add(limitField, gbc);
        
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JButton confirmCCBtn = new JButton("Issue Credit Card");
        confirmCCBtn.setFont(new Font("Inter", Font.BOLD, 12));
        confirmCCBtn.setBackground(new Color(142, 68, 173));
        confirmCCBtn.setForeground(Color.WHITE);
        confirmCCBtn.addActionListener(e -> {
            String bName = (String) ccBankBox.getSelectedItem();
            try {
                double lim = Double.parseDouble(limitField.getText().trim());
                if (lim < 1000) {
                    JOptionPane.showMessageDialog(this, "Minimum credit limit is ₹1,000.", "Invalid Limit", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (atmService.addCreditCard(bName, lim)) {
                    JOptionPane.showMessageDialog(this, "Credit Card issued successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    tabbedPane.setComponentAt(2, createCreditCardsPanel());
                } else {
                    JOptionPane.showMessageDialog(this, "Issue failed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid credit limit.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });
        linkSubForm.add(confirmCCBtn, gbc);
        
        // Repayment form
        JPanel repaySubForm = new JPanel(new GridBagLayout());
        repaySubForm.setBorder(BorderFactory.createTitledBorder("Repay Credit Card Dues"));
        GridBagConstraints gbcRepay = new GridBagConstraints();
        gbcRepay.insets = new Insets(5, 5, 5, 5);
        gbcRepay.fill = GridBagConstraints.HORIZONTAL;
        gbcRepay.gridx = 0; gbcRepay.gridy = 0;
        
        JLabel rCCListLabel = new JLabel("Repay Card:");
        rCCListLabel.setFont(new Font("Inter", Font.BOLD, 11));
        repaySubForm.add(rCCListLabel, gbcRepay);
        
        gbcRepay.gridx = 1;
        JComboBox<String> repayCCSelector = new JComboBox<>();
        if (user != null) {
            for (CreditCard cc : user.getCreditCards()) {
                repayCCSelector.addItem(cc.getBankName() + " (" + cc.getCardNumber().substring(Math.max(0, cc.getCardNumber().length() - 4)) + ")");
            }
        }
        repaySubForm.add(repayCCSelector, gbcRepay);
        
        gbcRepay.gridx = 0; gbcRepay.gridy++;
        JLabel rBankLabel = new JLabel("From Bank:");
        rBankLabel.setFont(new Font("Inter", Font.BOLD, 11));
        repaySubForm.add(rBankLabel, gbcRepay);
        
        gbcRepay.gridx = 1;
        JComboBox<String> repayBankSelector = new JComboBox<>();
        if (user != null) {
            for (BankAccount ba : user.getBankAccounts()) {
                repayBankSelector.addItem(ba.getBankName() + " (" + ba.getAccountNumber() + ")");
            }
        }
        repaySubForm.add(repayBankSelector, gbcRepay);
        
        gbcRepay.gridx = 0; gbcRepay.gridy++;
        JLabel rAmtLabel = new JLabel("Amount (₹):");
        rAmtLabel.setFont(new Font("Inter", Font.BOLD, 11));
        repaySubForm.add(rAmtLabel, gbcRepay);
        
        gbcRepay.gridx = 1;
        JTextField repayAmtField = new JTextField(8);
        repayAmtField.putClientProperty("JTextField.placeholderText", "Amount");
        repaySubForm.add(repayAmtField, gbcRepay);
        
        gbcRepay.gridx = 0; gbcRepay.gridy++;
        JLabel rPinLabel = new JLabel("UPI PIN:");
        rPinLabel.setFont(new Font("Inter", Font.BOLD, 11));
        repaySubForm.add(rPinLabel, gbcRepay);
        
        gbcRepay.gridx = 1;
        JPasswordField repayPinField = new JPasswordField(6);
        repayPinField.putClientProperty("JTextField.placeholderText", "4 Digits");
        repaySubForm.add(repayPinField, gbcRepay);
        
        gbcRepay.gridx = 0; gbcRepay.gridy++;
        gbcRepay.gridwidth = 2;
        JButton repayBtn = new JButton("Repay CC Dues");
        repayBtn.setFont(new Font("Inter", Font.BOLD, 12));
        repayBtn.setBackground(new Color(39, 174, 96));
        repayBtn.setForeground(Color.WHITE);
        repayBtn.addActionListener(e -> {
            int ccIndex = repayCCSelector.getSelectedIndex();
            int bIndex = repayBankSelector.getSelectedIndex();
            if (ccIndex >= 0 && bIndex >= 0 && user != null) {
                CreditCard cc = user.getCreditCards().get(ccIndex);
                BankAccount ba = user.getBankAccounts().get(bIndex);
                try {
                    double amt = Double.parseDouble(repayAmtField.getText().trim());
                    String pin = new String(repayPinField.getPassword()).trim();
                    if (atmService.repayCreditCard(cc, ba, amt, pin)) {
                        JOptionPane.showMessageDialog(this, "Credit Card repayment authorized successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        tabbedPane.setComponentAt(2, createCreditCardsPanel());
                    } else {
                        JOptionPane.showMessageDialog(this, "Repayment failed. Please check balance, dues outstanding, and UPI PIN.", "Declined", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Ensure both a credit card and bank account are linked first.", "Missing Accounts", JOptionPane.WARNING_MESSAGE);
            }
        });
        repaySubForm.add(repayBtn, gbcRepay);
        
        actionsForm.add(linkSubForm);
        actionsForm.add(Box.createVerticalStrut(15));
        actionsForm.add(repaySubForm);
        
        panel.add(scrollPane);
        panel.add(actionsForm);
        
        return panel;
    }
    
    // --- PASSBOOK HISTORY PANEL ---
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        String[] columnNames = {"Date", "Type / Action", "Transaction Details", "Amount"};
        List<Transaction> history = null;
        UserProfile user = atmService.getCurrentProfile();
        if (user != null) {
            history = user.getTransactions();
        }
        
        int rowCount = (history == null) ? 0 : history.size();
        Object[][] data = new Object[rowCount][4];
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        if (history != null) {
            for (int i = 0; i < history.size(); i++) {
                Transaction t = history.get(i);
                data[i][0] = dtf.format(t.getTimestamp());
                data[i][1] = t.getType().toUpperCase();
                data[i][2] = t.getDetails();
                data[i][3] = currencyFormat.format(t.getAmount());
            }
        }
        
        JTable table = new JTable(new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read only
            }
        });
        
        table.setRowHeight(30);
        table.setFont(new Font("Inter", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
        table.setFillsViewportHeight(true);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
}

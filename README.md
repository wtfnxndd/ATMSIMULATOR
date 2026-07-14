# 💳 UPI Wallet Simulator

A highly polished, interactive desktop wallet application (inspired by modern digital wallets like Paytm, PhonePe, and Google Pay) built using **Core Java** and styled with the professional **FlatLaf** modern Look and Feel library.

---

## 🌟 Key Features

### 👤 Profile Registration & Security
*   **App Lock Security:** Login page secured with 10-digit mobile number validation and a 6-digit App Passcode.
*   **Dynamic Inputs Validation:** Real-time character/numeric length checking with visual hints that guide registration before submission.
*   **Auto Bank Setup:** Registering a new wallet profile auto-provisions a starting **State Bank of India** account loaded with ₹10,000 (Default UPI PIN: `1234`) for immediate transfer testing.

### 💾 Persistent File Database
*   No SQL setup required. The application automatically establishes a local file-based database under the `data/` folder.
*   Profiles, account balances, virtual cards, and ledgers are serialized to disk (`profile_[phoneNumber].dat`) upon every successful transaction.
*   P2P UPI payments write updates to both sender and receiver profiles in real time.

### 🏦 Multi-Bank & Debit Card Manager
*   **Link Branch Accounts:** Instantly create simulated accounts across major banks (SBI, HDFC, ICICI, Axis, PNB) with setting limits.
*   **Virtual Debit Cards:** Automatically issues unique 16-digit cards, CVVs, and expirations for visual checking.
*   **UPI PIN Authentication:** Validates each bank account's separate 4-digit UPI PIN to authorize transfers.

### 💎 UPI Peer-to-Peer Payments
*   Transfer money instantly via recipient UPI IDs (e.g. `9876543210@paytm`).
*   Checks balance limits and tests destination ID existence dynamically as you type before letting you submit.

### 🎗️ Virtual Credit Card Center
*   Apply for virtual credit cards with custom limits.
*   Simulate merchant charges (e.g., online shopping, subscriptions) which debit your card balance.
*   Pay credit card interest dues instantly using any of your linked bank accounts.

---

## 🏗️ Project Architecture

```
ATMSIMULATOR/
├── data/                       # Local Serialized Profile Databases (*.dat)
├── lib/
│   └── flatlaf.jar             # FlatLaf Modern Swing Theme Dependency
├── src/
│   ├── Main.java               # Application Bootstrap & Setup Theme
│   ├── ATMService.java         # Central Database Engine & Processing Logic
│   ├── UserProfile.java        # Core Entity encapsulating Accounts, Cards & Ledger
│   ├── BankAccount.java        # Linked Bank Account instance
│   ├── DebitCard.java          # Bank associated Virtual Debit Card
│   ├── CreditCard.java         # Virtual Card containing dues & limit properties
│   ├── Transaction.java        # Unified Ledger transaction instances
│   ├── LoginFrame.java         # UI: Lock Screen, Registration Forms
│   └── DashboardFrame.java     # UI: Main Dashboard Tabs
├── run.bat                     # Quick Compile & Launch Batch Script
└── README.md                   # Project Documentation
```

---

## 🚀 How to Run the App

1.  Clone or download the project workspace on your machine.
2.  Ensure you have **Java Development Kit (JDK 8 or higher)** installed.
3.  Double-click the **`run.bat`** file in the root directory. This will compile all files inside `src/` and boot the UI framework automatically.
4.  *Alternative Powershell execution:*
    ```powershell
    # Compile
    javac -cp "lib\flatlaf.jar" src\*.java
    # Run
    java -cp "lib\flatlaf.jar;src" Main
    ```

---

## 🧪 Testing Scenarios

1.  **Peer-to-Peer Transfer:**
    *   Open two instances of the application.
    *   On the first instance, click **"Register Profile"** and create Account A (e.g., Mobile: `9999999999`).
    *   On the second instance, click **"Register Profile"** and create Account B (e.g., Mobile: `8888888888`).
    *   Go to **"Home / Pay"** on Account A, type the recipient ID `8888888888@paytm`, type amount `₹1,500`, select paying account, enter standard PIN `1234` and hit send.
    *   Log in to Account B (or refresh its layout) to confirm the funds transferred and the ledger updated.
2.  **Add Banks / Cards:**
    *   Open **"Bank Accounts"** tab, choose a bank, set initial balance, set PIN, and click link. Explore your generated Visa/Mastercard virtual details inside the list!

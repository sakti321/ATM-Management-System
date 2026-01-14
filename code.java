import java.sql.*;
import java.util.Scanner;

class ATM {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");

            Connection con = DriverManager.getConnection(
                    "jdbc:oracle:thin:@localhost:1521:xe",
                    "system",
                    "sakti"
            );

            Statement st = con.createStatement();

            try {
                st.executeUpdate(
                        "CREATE TABLE atm_user (" +
                        "acc_no NUMBER PRIMARY KEY, " +
                        "name VARCHAR2(50), " +
                        "pin NUMBER(4), " +
                        "balance NUMBER)"
                );
                System.out.println("Table Created Successfully");
            } catch (SQLException e) {
                System.out.println("Table Drop Sucessfully");
            }

            System.out.println("\n--- User Registration ---");
            System.out.print("Enter Account Number: ");
            int accNo = sc.nextInt();

            System.out.print("Enter Name: ");
            String name = sc.next();

            System.out.print("Set 4-digit PIN: ");
            int pin = sc.nextInt();

            System.out.print("Enter Initial Balance: ");
            int balance = sc.nextInt();

            PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO atm_user VALUES(?,?,?,?)"
            );
            psInsert.setInt(1, accNo);
            psInsert.setString(2, name);
            psInsert.setInt(3, pin);
            psInsert.setInt(4, balance);

            psInsert.executeUpdate();
            System.out.println("User Registered Successfully");

            System.out.println("\n--- ATM Login ---");
            System.out.print("Enter Account Number: ");
            int acc = sc.nextInt();

            System.out.print("Enter PIN: ");
            int p = sc.nextInt();

            PreparedStatement psLogin = con.prepareStatement(
                    "SELECT * FROM atm_user WHERE acc_no=? AND pin=?"
            );
            psLogin.setInt(1, acc);
            psLogin.setInt(2, p);

            ResultSet rs = psLogin.executeQuery();

            if (rs.next()) {
                int choice;
                do {
                    System.out.println("\n--- ATM MENU ---");
                    System.out.println("1. Balance Enquiry");
                    System.out.println("2. Deposit");
                    System.out.println("3. Withdraw");
                    System.out.println("4. Exit");
                    System.out.print("Enter choice: ");
                    choice = sc.nextInt();

                    switch (choice) {
                        case 1:
                            System.out.println("Current Balance: " + rs.getInt("balance"));
                            break;

                        case 2:
                            System.out.print("Enter Deposit Amount: ");
                            int dep = sc.nextInt();
                            st.executeUpdate(
                                    "UPDATE atm_user SET balance = balance + " + dep +
                                    " WHERE acc_no = " + acc
                            );
                            System.out.println("Amount Deposited");
                            break;

                        case 3:
                            System.out.print("Enter Withdraw Amount: ");
                            int wd = sc.nextInt();
                            if (wd <= rs.getInt("balance")) {
                                st.executeUpdate(
                                        "UPDATE atm_user SET balance = balance - " + wd +
                                        " WHERE acc_no = " + acc
                                );
                                System.out.println("Withdraw Successful");
                            } else {
                                System.out.println("Insufficient Balance");
                            }
                            break;

                        case 4:
                            System.out.println("Thank you for using ATM");
                            break;

                        default:
                            System.out.println("Invalid Choice");
                    }
                } while (choice != 4);
            } else {
                System.out.println("Invalid Login Credentials");
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

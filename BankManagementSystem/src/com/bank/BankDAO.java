package com.bank;

import java.sql.*;

public class BankDAO {

    // CREATE ACCOUNT
    public static int createAccount(String name, double balance) {
        int accNo = -1;
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return -1;

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO accounts(name,balance) VALUES (?,?)",
                Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, name);
            ps.setDouble(2, balance);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) accNo = rs.getInt(1);

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return accNo;
    }

    // DEPOSIT
    public static String deposit(int accNo, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return "DB Connection Failed";

            PreparedStatement check =
                con.prepareStatement("SELECT * FROM accounts WHERE account_no=?");
            check.setInt(1, accNo);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) return "Account not found";

            PreparedStatement ps1 =
                con.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_no=?");
            ps1.setDouble(1, amount);
            ps1.setInt(2, accNo);
            ps1.executeUpdate();

            PreparedStatement ps2 =
                con.prepareStatement(
                    "INSERT INTO transactions(account_no,txn_type,amount) VALUES (?,?,?)");
            ps2.setInt(1, accNo);
            ps2.setString(2, "DEPOSIT");
            ps2.setDouble(3, amount);
            ps2.executeUpdate();

            con.close();
            return "Deposit Successful";

        } catch (Exception e) {
            e.printStackTrace();
            return "Deposit Failed";
        }
    }

    // WITHDRAW
    public static String withdraw(int accNo, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return "DB Connection Failed";

            PreparedStatement check =
                con.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_no=?");
            check.setInt(1, accNo);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) return "Account not found";

            double balance = rs.getDouble("balance");
            if (balance < amount) return "Insufficient Balance";

            PreparedStatement ps1 =
                con.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_no=?");
            ps1.setDouble(1, amount);
            ps1.setInt(2, accNo);
            ps1.executeUpdate();

            PreparedStatement ps2 =
                con.prepareStatement(
                    "INSERT INTO transactions(account_no,txn_type,amount) VALUES (?,?,?)");
            ps2.setInt(1, accNo);
            ps2.setString(2, "WITHDRAW");
            ps2.setDouble(3, amount);
            ps2.executeUpdate();

            con.close();
            return "Withdraw Successful";

        } catch (Exception e) {
            e.printStackTrace();
            return "Withdraw Failed";
        }
    }

    // VIEW ACCOUNT
    public static ResultSet viewAccount(int accNo) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                con.prepareStatement(
                    "SELECT * FROM accounts WHERE account_no=?");
            ps.setInt(1, accNo);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

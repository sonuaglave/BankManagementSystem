package com.bank;

import javax.swing.*;
import java.sql.ResultSet;

public class BankApp {

    public static void main(String[] args) {

        JFrame f = new JFrame("Bank Management System");
        f.setSize(450,450);
        f.setLayout(null);

        JTextField name = new JTextField();
        JTextField acc = new JTextField();
        JTextField amt = new JTextField();
        JTextArea out = new JTextArea();

        JButton create = new JButton("Create");
        JButton deposit = new JButton("Deposit");
        JButton withdraw = new JButton("Withdraw");
        JButton view = new JButton("View");

        f.add(new JLabel("Name")).setBounds(20,20,80,25);
        f.add(new JLabel("Account No")).setBounds(20,60,80,25);
        f.add(new JLabel("Amount")).setBounds(20,100,80,25);

        name.setBounds(120,20,200,25);
        acc.setBounds(120,60,200,25);
        amt.setBounds(120,100,200,25);

        create.setBounds(20,140,150,30);
        deposit.setBounds(200,140,150,30);
        withdraw.setBounds(20,180,150,30);
        view.setBounds(200,180,150,30);

        out.setBounds(20,230,380,160);

        f.add(name); f.add(acc); f.add(amt);
        f.add(create); f.add(deposit); f.add(withdraw); f.add(view);
        f.add(out);

        // CREATE
        create.addActionListener(e -> {
            int accNo = BankDAO.createAccount(
                name.getText(),
                Double.parseDouble(amt.getText())
            );
            out.setText("Account Created\nAccount No: " + accNo);
            acc.setText(String.valueOf(accNo));
        });

        // DEPOSIT
        deposit.addActionListener(e ->
            out.setText(
                BankDAO.deposit(
                    Integer.parseInt(acc.getText()),
                    Double.parseDouble(amt.getText())
                )
            )
        );

        // WITHDRAW
        withdraw.addActionListener(e ->
            out.setText(
                BankDAO.withdraw(
                    Integer.parseInt(acc.getText()),
                    Double.parseDouble(amt.getText())
                )
            )
        );

        // VIEW (✅ THIS IS WHAT YOU ASKED)
        view.addActionListener(e -> {
            try {
                ResultSet rs =
                    BankDAO.viewAccount(Integer.parseInt(acc.getText()));

                if (rs != null && rs.next()) {
                    out.setText(
                        "Account No: " + rs.getInt("account_no") +
                        "\nName: " + rs.getString("name") +
                        "\nBalance: " + rs.getDouble("balance")
                    );
                } else {
                    out.setText("Account not found");
                }
            } catch (Exception ex) {
                out.setText("Error while viewing");
            }
        });

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}

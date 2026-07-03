package com.wazalendo.registration;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MemberRegistrationFrame extends JFrame {

    private final JTextField memberIdField = new JTextField(20);
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField ninField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField depositField = new JTextField(20);

    private final MemberDAO memberDAO = new MemberDAO();

    public MemberRegistrationFrame() {
        super("Wazalendo SACCO - Member Registration");
        buildUi();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void buildUi() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addFormRow(formPanel, gbc, 0, "Member ID:", memberIdField);
        addFormRow(formPanel, gbc, 1, "Full Name:", fullNameField);
        addFormRow(formPanel, gbc, 2, "National ID (NIN):", ninField);
        addFormRow(formPanel, gbc, 3, "Phone Number:", phoneField);
        addFormRow(formPanel, gbc, 4, "Initial Deposit (UGX):", depositField);

        JButton registerButton = new JButton("Register");
        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");

       
        registerButton.addActionListener(e -> handleRegister());

        clearButton.addActionListener(e -> clearFields());

        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Exit the application?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(registerButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    
    private void handleRegister() {
        String memberId = memberIdField.getText();
        String fullName = fullNameField.getText();
        String nin = ninField.getText();
        String phone = phoneField.getText();
        String depositText = depositField.getText();

        List<String> errors = ValidationUtils.validate(memberId, fullName, nin, phone, depositText);

        if (!errors.isEmpty()) {
            String message = "Please fix the following before registering:\n\n"
                    + String.join("\n", errors);
            JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double deposit = Double.parseDouble(depositText.trim());
        Member member = new Member(memberId.trim(), fullName.trim(), nin.trim(), phone.trim(), deposit);

        try {
            memberDAO.insertMember(member);
            JOptionPane.showMessageDialog(this,
                    "Member " + member.getFullName() + " registered successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the member record.\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        memberIdField.setText("");
        fullNameField.setText("");
        ninField.setText("");
        phoneField.setText("");
        depositField.setText("");
        memberIdField.requestFocus();
    }
}

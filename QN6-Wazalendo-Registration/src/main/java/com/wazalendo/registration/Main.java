package com.wazalendo.registration;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MemberRegistrationFrame frame = new MemberRegistrationFrame();
            frame.setVisible(true);
        });
    }
}

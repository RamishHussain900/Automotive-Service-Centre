package apuasystem;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        UITheme.setup();
        SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
    }
}

import javax.swing.*;
import java.awt.*;

public class Util {
    /**
     * @param the type from the database
     * @return a user friendly name for the type
     */
    static String getFriendlyType(String type) {
        if (type == null || type.trim().isEmpty()) return "Text";
        type = type.toUpperCase().trim();

        if (type.contains("INT")) return "Integer";

        if (type.contains("DECIMAL") ||
            type.contains("NUMERIC") ||
            type.contains("FLOAT") ||
            type.contains("DOUBLE") ||
            type.contains("REAL")) return "Decimal";

        if (type.contains("BOOL") ||
            type.contains("BIT")) return "True/False";

        return "Text";
    }

    /**
     * Converts user input to valid input for the type
     * @param input the user input
     * @param type  the type from the database
     * @return the valid and sanitized input
     */
    static String sanitizeInput(String input, String type) {
        type = getFriendlyType(type);

        input = input.trim();
        if (input.isEmpty() || input.toUpperCase().equals("NULL"))
            return "";

        input = input.replaceAll("[^a-zA-Z0-9. _%-]", "");

        switch(type) {
            case "Text":
                return input;
            case "Integer":
                return input.replaceAll("[^0-9-]", "")
                            .replaceAll("(?<!^)-", "");
            case "Decimal":
                return input.replaceAll("[^0-9-.]", "")
                            .replaceAll("(?<!^)-", "");
            case "True/False":
                if (input.toUpperCase().equals("YES")) return "True";
                if (input.toUpperCase().equals("Y")) return "True";
                if (input.toUpperCase().equals("TRUE")) return "True";
                if (input.toUpperCase().equals("T")) return "True";
                if (input.toUpperCase().equals("1")) return "True";
                if (input.toUpperCase().equals("NO")) return "False";
                if (input.toUpperCase().equals("N")) return "False";
                if (input.toUpperCase().equals("FALSE")) return "False";
                if (input.toUpperCase().equals("F")) return "False";
                if (input.toUpperCase().equals("0")) return "False";
                return "";
            default:
                return "";
        }
    }

    static void showInvalidInput(Component component) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(component);
        JDialog dialog = new JDialog(parent, "Invalid Input", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel label = new JLabel("Invalid characters in inputs were removed");
        label.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);

        dialog.add(label, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }
}

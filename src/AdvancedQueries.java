import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import java.util.List;
import java.util.ArrayList;

public class AdvancedQueries extends JPanel {
    private Database database;
    private List<JButton> buttons;

    private List<Database.Tuple> tuples;
    private List<Database.Column> columns;

    public AdvancedQueries(Database database) {
        this.database = database;
        this.tuples = null;
        buttons = new ArrayList<>();

        // set style
        setLayout(new BorderLayout(0, 8));

        // add label and styling
        JLabel titleLabel = new JLabel("Advanced Queries",
                SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        add(titleLabel, BorderLayout.NORTH);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // add queries
        addQuery("Query 1", this::query1);
        addQuery("Query 2", this::query2);
        addQuery("Query 3", this::query3);
        addQuery("Query 4", this::query4);
        addQuery("Query 5", this::query5);
        addQuery("Query 6", this::query6);

        // add buttons
        for (JButton button : buttons)
            buttonPanel.add(button);
        add(buttonPanel, BorderLayout.CENTER);
    }

    private void query1() {
        String sql = """
                SELECT Planet.Name AS PlanetName, Element.Name AS ElementName,
                       PlanetElement.PercentMass
                FROM Planet JOIN PlanetElement JOIN Element ON
                    Planet.PlanetId = PlanetElement.PlanetId AND
                    PlanetElement.NumProtons = Element.NumProtons
                WHERE PlanetElement.PlanetId = ?
                ORDER BY PercentMass DESC
                LIMIT ?
                """;

        String description = "Finds the names of the most common " +
                "elements by mass on a given planet.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("PlanetId", "Integer");
        menu.addField("Limit", "Integer");
        menu.setVisible(true);
    }

    private void query2() {
        String sql = """
                SELECT Star.Color,
                       AVG(Star.Mass) AS AverageMass,
                       COUNT(*) AS NumberOfStars
                FROM Star
                GROUP BY Star.Color
                ORDER BY AVG(Star.Mass) DESC
                LIMIT ?
                """;

        String description = "Identifies the top star colors with the highest average " +
                "mass and how many stars of each color there are.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("Limit", "Integer");
        menu.setVisible(true);
    }

    private void query3() {
        String sql = """
                SELECT Planet.Name AS PlanetName, COUNT(*) AS NumberOfElements
                FROM Planet JOIN PlanetElement ON
                    Planet.PlanetId = PlanetElement.PlanetId
                GROUP BY PlanetElement.PlanetId
                HAVING COUNT(*) >= ?
                ORDER BY COUNT(*) DESC
                """;

        String description = "Determines which planets have at least " +
                "a certain number of elements on them.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("Minimum Number of Elements", "Integer");
        menu.setVisible(true);
    }

    private void query4() {
        String sql = """
                SELECT Galaxy.Name AS GalaxyName,
                       COUNT(DISTINCT Star.StarId) AS NumberOfStars
                FROM Galaxy
                LEFT JOIN GalaxyBlackHole
                    ON Galaxy.GalaxyId = GalaxyBlackHole.GalaxyId
                LEFT JOIN BlackHoleStar
                    ON GalaxyBlackHole.BlackHoleId = BlackHoleStar.BlackHoleId
                LEFT JOIN Star
                    ON BlackHoleStar.StarId = Star.StarId
                GROUP BY Galaxy.GalaxyId, Galaxy.Name
                HAVING COUNT(DISTINCT Star.StarId) >= ?
                ORDER BY NumberOfStars DESC
                """;

        String description = "Lists galaxies with the number of stars that orbit " +
                "their black holes, keeping only galaxies with at " +
                "least a given minimum number of stars (use 0 to " +
                "include galaxies with no black holes).";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("Minimum Amount of Stars", "Integer");
        menu.setVisible(true);
    }

    private void query5() {
        String sql = """
                SELECT Star.Name AS StarName, Star.Radius AS StarRadius
                FROM Star
                WHERE Star.Radius > (
                    SELECT Star.Radius
                    FROM Star
                    WHERE Star.StarId = ?
                )
                ORDER BY Star.Radius DESC
                """;

        String description = "Finds all stars that are " +
                "bigger than a particular star.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("StarId", "Integer");
        menu.setVisible(true);
    }

    private void query6() {
        String sql = """
                SELECT DISTINCT Element.NumProtons,
                       Element.Name AS ElementName
                FROM PlanetElement
                JOIN Element
                    ON PlanetElement.NumProtons = Element.NumProtons
                WHERE PlanetElement.NumProtons NOT IN (
                    SELECT MoonElement.NumProtons
                    FROM MoonElement
                )
                ORDER BY Element.NumProtons
                """;

        String description = "Finds the elements that are found on " +
                "at least one planet but on no moons.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.setVisible(true);
    }

    /**
     * Adds a query.
     * 
     * @param name the name to appear on its button
     * @param func the function to call
     */
    private void addQuery(String name, Runnable func) {
        JButton button = new JButton(name) {
            @Override
            public void fireActionPerformed(ActionEvent e) {
                func.run();
                super.fireActionPerformed(e);
            }
        };
        buttons.add(button);
    }

    /**
     * Adds a listener to each button.
     * 
     * @param l the ActionListener to add
     */
    public void addListener(ActionListener l) {
        for (JButton button : buttons) {
            button.addActionListener(l);
        }
    }

    /**
     * Clears previous tuples and columns.
     */
    public void clear() {
        tuples = null;
        columns = null;
    }

    /**
     * @return a list of the tuples that resulted from the query.
     */
    public List<Database.Tuple> getTuples() {
        if (tuples == null)
            return null;
        else
            return new ArrayList<>(tuples);
    }

    /**
     * @return a list of the columns of the query.
     */
    public List<Database.Column> getColumns() {
        if (columns == null)
            return null;
        else
            return new ArrayList<>(columns);
    }

    /**
     * Creates a description.
     * 
     * @param desc the text description to display
     * @return a customized JLabel
     */
    private JLabel description(String desc) {
        return new JLabel(
                "<html><div style='width:250px; " +
                        "text-align:center; font-size:12px;'>" +
                        "<p style='line-height: 2;'>" + desc + "</p>" +
                        "</div></html>");
    }

    private class FieldMenu extends JDialog {
        private List<Field> fields;
        private JButton confirm;
        private boolean valid;
        private JPanel footer;

        public FieldMenu(String desc, String sql) {
            super((JFrame) null, "Advanced Query", true);
            setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

            valid = false;
            fields = new ArrayList<>();

            confirm = new JButton("Confirm") {
                @Override
                public void fireActionPerformed(ActionEvent e) {
                    if (!sanitizeInputs()) {
                        Util.showInvalidInput(null);
                        return;
                    }
                    ;
                    valid = true;
                    super.fireActionPerformed(e);
                }
            };
            confirm.addActionListener(e -> {
                if (!valid)
                    return;

                Database.AdvancedQueryResult aqr = database.runAdvancedQuery(
                        sql, getTypes(), getValues());

                tuples = aqr.tuples;
                columns = aqr.columns;

                dispose();
            });

            JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
            header.add(description(desc));
            add(header);

            footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
            footer.add(confirm);
            add(footer);

            pack();

            setLocationRelativeTo(null);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        }

        /**
         * Adds an input field.
         * 
         * @param name the name of the field
         * @param type the type of the field
         */
        public void addField(String name, String type) {
            Field field = new Field(name, type);
            fields.add(field);

            remove(footer);
            add(field);
            add(footer);

            revalidate();
            repaint();
            pack();
        }

        /**
         * @return an ordered list of types
         */
        private List<String> getTypes() {
            List<String> types = new ArrayList<>();
            for (Field field : fields) {
                types.add(field.type);
            }
            return types;
        }

        /**
         * @return an ordered list of values
         */
        private List<String> getValues() {
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                values.add(field.input.getText());
            }
            return values;
        }

        /**
         * Sanitizes all inputs
         * 
         * @return whether the inputs were all valid or not
         */
        private boolean sanitizeInputs() {
            valid = true;
            for (Field field : fields) {
                String input = field.input.getText().trim();
                String sanitized = Util.sanitizeInput(input, field.type);
                if (!input.equals(sanitized))
                    valid = false;
                field.input.setText(sanitized);
            }
            return valid;
        }

        private class Field extends JPanel {
            public JLabel name;
            public JTextField input;
            public String type;

            public Field(String strName, String type) {
                this.name = new JLabel(strName);
                this.input = new JTextField(15);
                this.type = type;

                setLayout(new GridLayout(1, 2, 10, 0));
                name.setHorizontalAlignment(SwingConstants.RIGHT);
                add(name);
                add(input);
            }
        }
    }
}
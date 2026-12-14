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
        setLayout(new FlowLayout(FlowLayout.CENTER));

        addQuery("Query 1", this::query1);
        addQuery("Query 2", this::query2);
        addQuery("Query 3", this::query3);
        addQuery("Query 4", this::query4);
        addQuery("Query 5", this::query5);
        addQuery("Query 6", this::query6);

        for (JButton button : buttons) add(button);
    }

    private void query1() {
        String sql =
            """
            SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
            FROM StarPlanet JOIN Planet JOIN PlanetMoon
            ON StarPlanet.PlanetId = Planet.PlanetId
                AND Planet.PlanetId = PlanetMoon.PlanetId
            WHERE StarPlanet.StarId = ?
            GROUP BY Planet.PlanetId
            ORDER BY COUNT(*)
            LIMIT ?
            """;

        String description = 
            "Identifies the total number of moons " +
            "each planet has in a given solar system.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("StarId", "Integer");
        menu.addField("Limit", "Integer");
        menu.setVisible(true);
    }

    private void query2() {
        String sql = 
            """
            SELECT Star.Color, AVG(Star.Mass) AS AverageMass,
            COUNT(*) AS NumberOfStars
            FROM Star
            GROUP BY Star.Color
            ORDER BY AVG(Star.Mass) DESC
            LIMIT ?
            """;

        String description = 
            "Identifies the top star colors with the highest average " +
            "mass and how many stars of each color there are.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("Limit", "Integer");
        menu.setVisible(true);
    }

    private void query3() {
        String sql =
            """
            SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
            FROM StarPlanet JOIN Planet JOIN PlanetMoon
            ON StarPlanet.PlanetId = Planet.PlanetId
                AND Planet.PlanetId = PlanetMoon.PlanetId
            WHERE StarPlanet.StarId = ?
            GROUP BY Planet.PlanetId
            HAVING COUNT(*) > ?
            """;

        String description = 
            "Determines which planets " +
            "in a given solar system have at " +
            "least a given amount of moons.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("StarId", "Integer");
        menu.addField("Minimum Number of Moons", "Integer");
        menu.setVisible(true);
    }

    private void query4() {
        String sql =
            """
            SELECT Galaxy.GalaxyId, COUNT(BlackHoleStar.StarId) AS NumberOfStars
            FROM Galaxy
            LEFT JOIN GalaxyBlackHole
                ON Galaxy.GalaxyId = GalaxyBlackHole.GalaxyId
            LEFT JOIN BlackHoleStar
                ON GalaxyBlackHole.BlackHoleId = BlackHoleStar.BlackHoleId
            LEFT JOIN Star
                ON BlackHoleStar.StarId = Star.StarId
            GROUP BY Galaxy.GalaxyId
            HAVING COUNT(BlackHoleStar.StarId) >= ?;
            """;

        String description = 
            "Lists every galaxy with the number " +
            "of stars that orbit its black holes, " +
            "including galaxies with no black holes, " +
            "and keeping only the galaxies with at " +
            "least a given amount of stars.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("Minimum Amount of Stars", "Integer");
        menu.setVisible(true);
    }

    private void query5() {
        String sql =
            """
            SELECT PlanetMoon.PlanetId,
                   COUNT(PlanetMoon.MoonId) AS NumberOfMoons
            FROM StarPlanet JOIN PlanetMoon
                ON StarPlanet.PlanetId = PlanetMoon.PlanetId
            WHERE StarPlanet.StarId = ?
            GROUP BY PlanetMoon.PlanetId
            HAVING COUNT(PlanetMoon.MoonId) > (
                SELECT COUNT(PlanetMoon.MoonId)
                FROM StarPlanet JOIN PlanetMoon
                    ON StarPlanet.PlanetId = PlanetMoon.PlanetId
                WHERE StarPlanet.StarId = ?
                GROUP BY PlanetMoon.PlanetId
                ORDER BY COUNT(PlanetMoon.MoonId) DESC
                LIMIT 1
            )
            """;

        String description = 
            "Determines which planets, if any, " +
            "in solar system of StarA have more " +
            "moons than the planet with the most " +
            "moons in the solar system of StarB. ";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.addField("StarAId", "Integer");
        menu.addField("StarBId", "Integer");
        menu.setVisible(true);
    }

    private void query6() {
        String sql =
            """
            SELECT DISTINCT PlanetElement.NumProtons
            FROM PlanetElement
            WHERE PlanetElement.NumProtons NOT IN (
                SELECT MoonElement.NumProtons
                FROM MoonElement
            )
            """;

        String description = 
            "Finds the elements that are found on " +
            "at least one planet but on no moons.";

        FieldMenu menu = new FieldMenu(description, sql);
        menu.setVisible(true);
    }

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

    public void addListener(ActionListener l) {
        for (JButton button : buttons) {
            button.addActionListener(l);
        }
    }

    public void clear() {
        tuples = null;
        columns = null;
    }

    public List<Database.Tuple> getTuples() {
        if (tuples == null) return null;
        else return new ArrayList<>(tuples);
    }

    public List<Database.Column> getColumns() {
        if (columns == null) return null;
        else return new ArrayList<>(columns);
    }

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
                    };
                    valid = true;
                    super.fireActionPerformed(e);
                }
            };
            confirm.addActionListener(e -> {
                if (!valid) return;
                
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

        private List<String> getTypes() {
            List<String> types = new ArrayList<>();
            for (Field field : fields) {
                types.add(field.type);
            }
            return types;
        }

        private List<String> getValues() {
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                values.add(field.input.getText());
            }
            return values;
        }

        private boolean sanitizeInputs() {
            valid = true;
            for (Field field : fields) {
                String input = field.input.getText().trim();
                String sanitized = Util.sanitizeInput(input, field.type);
                if (!input.equals(sanitized)) valid = false;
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

import javax.swing.*;
import java.awt.*;

/**
 * The main GUI application.
 */
public class App extends JFrame {
    // menus and UI elements
    private CreateMenu createMenu;
    private ReadMenu readMenu;
    private UpdateMenu updateMenu;
    private DeleteMenu deleteMenu;
    private MenuPanel selectedMenu;
    private JPanel menuPanel;

    /**
     * Constructs the main GUI.
     */
    public App(Database database) {
        // menus
        createMenu = new CreateMenu(database);
        readMenu = new ReadMenu(database);
        updateMenu = new UpdateMenu(database);
        deleteMenu = new DeleteMenu(database);
        selectedMenu = null;

        // set style
        setTitle("Main Application");
        setSize(1200, 800);
        readMenu.setPreferredSize(new Dimension(1100, 500));
        setLayout(new BorderLayout());

        // select panel that contains menus
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // create menu
        JButton createMenuButton = new JButton("Create");
        createMenuButton.addActionListener(e -> changeMenu(createMenu));
        selectPanel.add(createMenuButton);

        // read menu
        JButton readMenuButton = new JButton("Read");
        readMenuButton.addActionListener(e -> changeMenu(readMenu));
        selectPanel.add(readMenuButton);

        // update menu
        JButton updateMenuButton = new JButton("Update");
        updateMenuButton.addActionListener(e -> changeMenu(updateMenu));
        selectPanel.add(updateMenuButton);

        // delete menu
        JButton deleteMenuButton = new JButton("Delete");
        deleteMenuButton.addActionListener(e -> changeMenu(deleteMenu));
        selectPanel.add(deleteMenuButton);

        // panel for the current menu
        menuPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // add panels
        add(selectPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);

        // set options
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Changes the currently active menu.
     * @param menu The menu to change to
     */
    private void changeMenu(MenuPanel menu) {
        if (selectedMenu != null) menuPanel.remove(selectedMenu);
        selectedMenu = menu;
        if (selectedMenu != null) {
            menuPanel.add(selectedMenu);
            selectedMenu.open();
        }
        menuPanel.revalidate();
        menuPanel.repaint();
    }
}

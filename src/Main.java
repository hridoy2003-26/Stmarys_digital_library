import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initialiseDatabase();
        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            new ConsoleApp().start();
        } else {
            SwingUtilities.invokeLater(() -> new DigitalLibraryApp().setVisible(true));
        }
    }
}

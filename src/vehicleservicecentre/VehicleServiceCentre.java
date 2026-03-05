package vehicleservicecentre;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vehicleservicecentre.gui.LoginForm;

public class VehicleServiceCentre {

    public static void main(String[] args) {
        // Set Look and Feel to System default for better aesthetics
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}

package aplicacion;

import vista.VentanaBellman;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaBellman ventana = new VentanaBellman();
            ventana.setVisible(true);
        });
    }
}

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import vista.FrmOrdenamiento;

public class App {
    
    private static final String TITULO_APLICACION = "Sistema de Ordenamiento de Documentos";
    
    public static void main(String[] args) {
        configurarApariencia();
        
        SwingUtilities.invokeLater(() -> {
            try {
                FrmOrdenamiento frame = new FrmOrdenamiento();
                frame.setVisible(true);
                System.out.println("Aplicación iniciada: " + TITULO_APLICACION);
            } catch (Exception e) {
                System.err.println("Error al iniciar la aplicación: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
    
    private static void configurarApariencia() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("No se pudo configurar la apariencia del sistema: " + e.getMessage());
        }
    }
}

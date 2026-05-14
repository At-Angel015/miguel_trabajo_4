package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import modelos.Documento;
import servicios.DocumentosServicio;
import servicios.DocumentosServicio.AlgoritmoOrdenamiento;
import servicios.DocumentosServicio.CriterioOrdenamiento;
import servicios.Util;

public class FrmOrdenamiento extends JFrame {
    
    private enum Algoritmo {
        BURBUJA(new DocumentosServicio.Burbuja()),
        INSERCION(new DocumentosServicio.Insercion()),
        RAPIDO(new DocumentosServicio.Rapido()),
        MEZCLA(new DocumentosServicio.Mezcla());
        
        private final AlgoritmoOrdenamiento instancia;
        
        Algoritmo(AlgoritmoOrdenamiento instancia) {
            this.instancia = instancia;
        }
        
        public AlgoritmoOrdenamiento getInstancia() {
            return instancia;
        }
    }
    
    private enum Criterio {
        NOMBRE_DOCUMENTO(CriterioOrdenamiento.NOMBRE_DOCUMENTO),
        DOCUMENTO_NOMBRE(CriterioOrdenamiento.DOCUMENTO_NOMBRE);
        
        private final CriterioOrdenamiento criterio;
        
        Criterio(CriterioOrdenamiento criterio) {
            this.criterio = criterio;
        }
        
        public CriterioOrdenamiento getCriterio() {
            return criterio;
        }
    }
    
    private static final String[] OPCIONES_CRITERIO = {
        "Nombre Completo, Tipo de Documento",
        "Tipo de Documento, Nombre Completo"
    };
    
    private final JToolBar barraHerramientas;
    private final JComboBox<String> cmbCriterio;
    private final JTextField txtTiempo;
    private final JTextField txtBuscar;
    private final JTable tblDocumentos;
    private final JButton btnBuscar;
    
    private final ExecutorService executor;
    private Future<?> tareaActual;
    private final AtomicBoolean ejecutando;
    
    public FrmOrdenamiento() {
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "Ordenamiento-Worker");
            t.setDaemon(true);
            return t;
        });
        this.ejecutando = new AtomicBoolean(false);
        
        this.barraHerramientas = new JToolBar();
        this.cmbCriterio = new JComboBox<>(OPCIONES_CRITERIO);
        this.txtTiempo = new JTextField(15);
        this.txtTiempo.setEditable(false);
        this.txtBuscar = new JTextField(20);
        this.btnBuscar = new JButton("Buscar");
        this.tblDocumentos = new JTable();
        
        configurarVentana();
        configurarComponentes();
        cargarDatos();
    }
    
    private void configurarVentana() {
        setSize(800, 500);
        setTitle("Sistema de Ordenamiento de Documentos");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    }
    
    private void configurarComponentes() {
        JScrollPane scrollTabla = new JScrollPane(tblDocumentos);
        
        configurarBotonesAlgoritmo();
        configurarComboCriterio();
        configurarBarraBusqueda();
        
        getContentPane().add(barraHerramientas, BorderLayout.NORTH);
        getContentPane().add(scrollTabla, BorderLayout.CENTER);
    }
    
    private void configurarBotonesAlgoritmo() {
        for (Algoritmo algoritmo : Algoritmo.values()) {
            JButton boton = crearBoton(algoritmo.getInstancia().getNombre(), 
                    "/iconos/Ordenar.png");
            boton.addActionListener(e -> ejecutarAlgoritmo(algoritmo));
            barraHerramientas.add(boton);
        }
    }
    
    private JButton crearBoton(String tooltip, String rutaIcono) {
        JButton boton = new JButton();
        try {
            boton.setIcon(new ImageIcon(getClass().getResource(rutaIcono)));
        } catch (Exception e) {
            System.err.println("Icono no encontrado: " + rutaIcono);
        }
        boton.setToolTipText(tooltip);
        return boton;
    }
    
    private void configurarComboCriterio() {
        cmbCriterio.setMaximumRowCount(5);
        barraHerramientas.add(cmbCriterio);
        barraHerramientas.add(txtTiempo);
    }
    
    private void configurarBarraBusqueda() {
        btnBuscar.addActionListener(e -> realizarBusqueda());
        txtBuscar.addActionListener(e -> realizarBusqueda());
        barraHerramientas.add(btnBuscar);
        barraHerramientas.add(txtBuscar);
    }
    
    private void cargarDatos() {
        String rutaArchivo = System.getProperty("user.dir") + "/src/datos/Datos.csv";
        DocumentosServicio.cargar(rutaArchivo);
        actualizarTabla();
    }
    
    private void actualizarTabla() {
        SwingUtilities.invokeLater(() -> {
            Object[][] datos = DocumentosServicio.getDatosTabla();
            String[][] datosConIndice = new String[datos.length][5];
            for (int i = 0; i < datos.length; i++) {
                datosConIndice[i][0] = String.valueOf(i + 1);
                datosConIndice[i][1] = (String) datos[i][0];
                datosConIndice[i][2] = (String) datos[i][1];
                datosConIndice[i][3] = (String) datos[i][2];
                datosConIndice[i][4] = (String) datos[i][3];
            }
            String[] encabezados = {"#", "Primer Apellido", "Segundo Apellido", "Nombres", "Documento"};
            tblDocumentos.setModel(new DefaultTableModel(datosConIndice, encabezados));
        });
    }
    
    private void ejecutarAlgoritmo(Algoritmo algoritmo) {
        if (cmbCriterio.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione un criterio de ordenamiento.", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!ejecutando.compareAndSet(false, true)) {
            JOptionPane.showMessageDialog(this, 
                "Ya hay un ordenamiento en ejecución.", 
                "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Util.iniciarCronometro();
        iniciarCronometroUI();
        
        CriterioOrdenamiento criterio = Criterio.values()[cmbCriterio.getSelectedIndex()]
                .getCriterio();
        AlgoritmoOrdenamiento instancia = algoritmo.getInstancia();
        
        tareaActual = executor.submit(() -> {
            DocumentosServicio.ordenar(criterio, instancia);
            ejecutando.set(false);
            SwingUtilities.invokeLater(this::actualizarTabla);
        });
    }
    
    private void iniciarCronometroUI() {
        new Thread(() -> {
            while (ejecutando.get()) {
                Util.pausarMilisegundos(100);
                SwingUtilities.invokeLater(() -> 
                    txtTiempo.setText(Util.getTextoTiempoCronometro()));
            }
        }, "Cronometro-UI").start();
    }
    
    private void realizarBusqueda() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Ingrese texto para buscar.", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<Documento> resultados = DocumentosServicio.buscar(texto);
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No se encontraron resultados.", 
                "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        mostrarResultadosBusqueda(resultados);
    }
    
    private void mostrarResultadosBusqueda(List<Documento> resultados) {
        String[][] datos = resultados.stream()
                .map(d -> new String[] {
                        d.getApellido1(),
                        d.getApellido2(),
                        d.getNombre(),
                        d.getDocumento()
                })
                .toArray(String[][]::new);
        
        String[] encabezadosBusqueda = {
            "Primer Apellido", 
            "Segundo Apellido", 
            "Nombres", 
            "Documento"
        };
        
        SwingUtilities.invokeLater(() -> {
            tblDocumentos.setModel(new DefaultTableModel(datos, encabezadosBusqueda));
        });
    }
    
    public void dispose() {
        if (tareaActual != null && !tareaActual.isDone()) {
            tareaActual.cancel(true);
        }
        executor.shutdownNow();
        try {
            executor.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        super.dispose();
    }
}

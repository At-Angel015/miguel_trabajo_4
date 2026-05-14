package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import modelos.Documento;

public class DocumentosServicio {
    
    public enum CriterioOrdenamiento {
        NOMBRE_DOCUMENTO(
            Comparator.comparing(Documento::getNombreCompleto)
                .thenComparing(Documento::getDocumento)
        ),
        DOCUMENTO_NOMBRE(
            Comparator.comparing(Documento::getDocumento)
                .thenComparing(Documento::getNombreCompleto)
        );
        
        private final Comparator<Documento> comparator;
        
        CriterioOrdenamiento(Comparator<Documento> comparator) {
            this.comparator = comparator;
        }
        
        public Comparator<Documento> getComparator() {
            return comparator;
        }
    }
    
    public interface AlgoritmoOrdenamiento {
        void ordenar(List<Documento> lista, Comparator<Documento> comparator);
        String getNombre();
    }
    
    public static class Burbuja implements AlgoritmoOrdenamiento {
        @Override
        public void ordenar(List<Documento> lista, Comparator<Documento> comparator) {
            for (int i = 0; i < lista.size() - 1; i++) {
                for (int j = i + 1; j < lista.size(); j++) {
                    if (comparator.compare(lista.get(i), lista.get(j)) > 0) {
                        intercambiar(lista, i, j);
                    }
                }
            }
        }
        
        @Override
        public String getNombre() {
            return "Burbuja";
        }
    }
    
    public static class Insercion implements AlgoritmoOrdenamiento {
        @Override
        public void ordenar(List<Documento> lista, Comparator<Documento> comparator) {
            for (int i = 1; i < lista.size(); i++) {
                int j = i;
                while (j > 0 && comparator.compare(lista.get(j - 1), lista.get(j)) > 0) {
                    intercambiar(lista, j - 1, j);
                    j--;
                }
            }
        }
        
        @Override
        public String getNombre() {
            return "Inserción";
        }
    }
    
    public static class Rapido implements AlgoritmoOrdenamiento {
        @Override
        public void ordenar(List<Documento> lista, Comparator<Documento> comparator) {
            ordenarRapido(lista, 0, lista.size() - 1, comparator);
        }
        
        private void ordenarRapido(List<Documento> lista, int inicio, int fin, Comparator<Documento> comparator) {
            if (inicio >= fin) return;
            int pivote = particionar(lista, inicio, fin, comparator);
            ordenarRapido(lista, inicio, pivote - 1, comparator);
            ordenarRapido(lista, pivote + 1, fin, comparator);
        }
        
        private int particionar(List<Documento> lista, int inicio, int fin, Comparator<Documento> comparator) {
            Documento pivote = lista.get(inicio);
            int i = inicio + 1;
            int j = fin;
            
            while (true) {
                while (i <= fin && comparator.compare(lista.get(i), pivote) <= 0) i++;
                while (j >= inicio + 1 && comparator.compare(lista.get(j), pivote) > 0) j--;
                if (i >= j) break;
                intercambiar(lista, i, j);
            }
            
            intercambiar(lista, inicio, j);
            return j;
        }
        
        @Override
        public String getNombre() {
            return "Rápido";
        }
    }
    
    public static class Mezcla implements AlgoritmoOrdenamiento {
        @Override
        public void ordenar(List<Documento> lista, Comparator<Documento> comparator) {
            if (lista == null || lista.isEmpty()) return;
            ordenarMezcla(lista, 0, lista.size() - 1, comparator);
        }
        
        private void ordenarMezcla(List<Documento> lista, int inicio, int fin, Comparator<Documento> comparator) {
            if (inicio < fin) {
                int mitad = (inicio + fin) / 2;
                ordenarMezcla(lista, inicio, mitad, comparator);
                ordenarMezcla(lista, mitad + 1, fin, comparator);
                mezclar(lista, inicio, mitad, fin, comparator);
            }
        }
        
        private void mezclar(List<Documento> lista, int inicio, int mitad, int fin, Comparator<Documento> comparator) {
            int n1 = mitad - inicio + 1;
            int n2 = fin - mitad;
            
            List<Documento> izquierda = lista.subList(inicio, inicio + n1);
            List<Documento> derecha = lista.subList(mitad + 1, mitad + 1 + n2);
            
            List<Documento> tempIzq = List.copyOf(izquierda);
            List<Documento> tempDer = List.copyOf(derecha);
            
            int i = 0, j = 0, k = inicio;
            
            while (i < n1 && j < n2) {
                if (comparator.compare(tempIzq.get(i), tempDer.get(j)) <= 0) {
                    lista.set(k, tempIzq.get(i));
                    i++;
                } else {
                    lista.set(k, tempDer.get(j));
                    j++;
                }
                k++;
            }
            
            while (i < n1) {
                lista.set(k, tempIzq.get(i));
                i++;
                k++;
            }
            
            while (j < n2) {
                lista.set(k, tempDer.get(j));
                j++;
                k++;
            }
        }
        
        @Override
        public String getNombre() {
            return "Mezcla";
        }
    }
    
    private static List<Documento> documentos;
    private static final String[] ENCABEZADOS = {"#", "Primer Apellido", "Segundo Apellido", "Nombres", "Documento"};
    
    public static String[] getEncabezados() {
        return ENCABEZADOS.clone();
    }
    
    public static void cargar(String nombreArchivo) {
        try {
            if (!Files.exists(Paths.get(nombreArchivo))) {
                System.err.println("Archivo no encontrado: " + nombreArchivo);
                documentos = new ArrayList<>();
                return;
            }
            
            documentos = Files.lines(Paths.get(nombreArchivo))
                    .skip(1)
                    .map(linea -> linea.split(";"))
                    .filter(partes -> partes.length >= 4)
                    .map(partes -> new Documento(
                            partes[0].trim(),
                            partes[1].trim(),
                            partes[2].trim(),
                            partes[3].trim()))
                    .collect(Collectors.toList());
            
            System.out.println("Documentos cargados: " + documentos.size());
            
        } catch (Exception e) {
            System.err.println("Error al cargar archivo: " + e.getMessage());
            documentos = new ArrayList<>();
        }
    }
    
    public static List<Documento> obtenerDocumentos() {
        return List.copyOf(documentos);
    }
    
    public static void ordenar(CriterioOrdenamiento criterio, AlgoritmoOrdenamiento algoritmo) {
        algoritmo.ordenar(documentos, criterio.getComparator());
    }
    
    public static void establecerDocumentos(List<Documento> nuevosDocumentos) {
        documentos = new ArrayList<>(nuevosDocumentos);
    }
    
    public static Object[][] getDatosTabla() {
        return documentos.stream()
                .map(d -> new Object[] {
                        d.getApellido1(),
                        d.getApellido2(),
                        d.getNombre(),
                        d.getDocumento()
                })
                .toArray(Object[][]::new);
    }
    
    public static List<Documento> buscar(String textoBuscado) {
        String textoLower = textoBuscado.toLowerCase();
        return documentos.stream()
                .filter(d -> d.getNombreCompleto().toLowerCase().contains(textoLower) ||
                        d.getApellido1().toLowerCase().contains(textoLower) ||
                        d.getApellido2().toLowerCase().contains(textoLower) ||
                        d.getDocumento().toLowerCase().contains(textoLower))
                .collect(Collectors.toList());
    }
    
    private static void intercambiar(List<Documento> lista, int i, int j) {
        var aux = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, aux);
    }
}

package servicios;

import java.text.DecimalFormat;
import java.util.concurrent.atomic.AtomicBoolean;

public class Util {
    
    private static long inicio;
    private static final DecimalFormat DF_HORAS = new DecimalFormat("00");
    private static final DecimalFormat DF_MILIS = new DecimalFormat("000");
    
    public static void iniciarCronometro() {
        inicio = System.currentTimeMillis();
    }
    
    public static long getTiempoCronometro() {
        return System.currentTimeMillis() - inicio;
    }
    
    public static String getTextoTiempoCronometro() {
        long tiempo = getTiempoCronometro();
        long ms = tiempo % 1000;
        tiempo = (tiempo - ms) / 1000;
        long s = tiempo % 60;
        tiempo = (tiempo - s) / 60;
        long m = tiempo % 60;
        tiempo = (tiempo - m) / 60;
        long h = tiempo % 60;
        return DF_HORAS.format(h) + ":" + DF_HORAS.format(m) + ":" + 
               DF_HORAS.format(s) + "." + DF_MILIS.format(ms);
    }
    
    public static void pausar(int segundos) {
        try {
            Thread.sleep(segundos * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public static void pausarMilisegundos(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

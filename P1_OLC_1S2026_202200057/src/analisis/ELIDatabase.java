package analisis;
import java.util.*;

public class ELIDatabase {
    public String nombre;
    public String rutaArchivo;
    public Map<String, ELITable> tablas = new LinkedHashMap<>();

    public ELIDatabase(String nombre, String rutaArchivo) {
        this.nombre = nombre;
        this.rutaArchivo = rutaArchivo;
    }
}
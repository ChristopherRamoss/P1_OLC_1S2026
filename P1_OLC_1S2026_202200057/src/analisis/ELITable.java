package analisis;
import java.util.*;

public class ELITable {
    public String nombre;
    public Map<String, String> campos = new LinkedHashMap<>(); 
    public List<Map<String, Object>> registros = new ArrayList<>();

    public ELITable(String nombre) {
        this.nombre = nombre;
    }
}
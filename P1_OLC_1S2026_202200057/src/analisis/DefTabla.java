package analisis;
import java.util.List;
public class DefTabla {
    public String nombre;
    public List<Object> campos;
    public DefTabla(String nombre, List<Object> campos) {
        this.nombre = nombre;
        this.campos = campos;
    }
}
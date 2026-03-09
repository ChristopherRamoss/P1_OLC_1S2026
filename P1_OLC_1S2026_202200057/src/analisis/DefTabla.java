
package analisis;

import java.util.*;

public class DefTabla {
    public String nombre;
    public List<Object> campos;
    
    public DefTabla(String nombre, List<Object> campos) {
        this.nombre = nombre;
        this.campos = campos;
    }
    
    @Override
    public String toString() {
        return "DefTabla[nombre=" + nombre + ", campos=" + campos + "]";
    }
}
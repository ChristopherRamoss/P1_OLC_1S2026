
package analisis;

import java.util.*;

public class Read {
    public String tabla;
    public List<String> campos;
    public Object filtro;
    
    public Read(String tabla, List<String> campos, Object filtro) {
        this.tabla = tabla;
        this.campos = campos;
        this.filtro = filtro;
    }
    
    @Override
    public String toString() {
        return "Read[tabla=" + tabla + ", campos=" + campos + ", filtro=" + filtro + "]";
    }
}
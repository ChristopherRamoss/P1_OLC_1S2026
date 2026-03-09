
package analisis;

import java.util.*;

public class Update {
    public String tabla;
    public List<Object> asignaciones;
    public Object filtro;
    
    public Update(String tabla, List<Object> asignaciones, Object filtro) {
        this.tabla = tabla;
        this.asignaciones = asignaciones;
        this.filtro = filtro;
    }
    
    @Override
    public String toString() {
        return "Update[tabla=" + tabla + ", asignaciones=" + asignaciones + ", filtro=" + filtro + "]";
    }
}
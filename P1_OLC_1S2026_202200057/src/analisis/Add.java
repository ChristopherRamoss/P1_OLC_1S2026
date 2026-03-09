
package analisis;

import java.util.*;

public class Add {
    public String tabla;
    public List<Object> asignaciones;
    
    public Add(String tabla, List<Object> asignaciones) {
        this.tabla = tabla;
        this.asignaciones = asignaciones;
    }
    
    @Override
    public String toString() {
        return "Add[tabla=" + tabla + ", asignaciones=" + asignaciones + "]";
    }
}
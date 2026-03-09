
package analisis;

public class FiltroLog {
    public Object izq;
    public String operador;
    public Object der;
    
    public FiltroLog(Object izq, String operador, Object der) {
        this.izq = izq;
        this.operador = operador;
        this.der = der;
    }
    
    @Override
    public String toString() {
        return "(" + izq + " " + operador + " " + der + ")";
    }
}
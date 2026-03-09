
package analisis;

public class Asignacion {
    public String campo;
    public Object valor;
    
    public Asignacion(String campo, Object valor) {
        this.campo = campo;
        this.valor = valor;
    }
    
    @Override
    public String toString() {
        return campo + "=" + valor;
    }
}

package analisis;

public class FiltroRel {
    public String campo;
    public String operador;
    public Object valor;
    
    public FiltroRel(String campo, String operador, Object valor) {
        this.campo = campo;
        this.operador = operador;
        this.valor = valor;
    }
    
    @Override
    public String toString() {
        return campo + " " + operador + " " + valor;
    }
}

package analisis;

public class FiltroNot {
    public Object expr;
    
    public FiltroNot(Object expr) {
        this.expr = expr;
    }
    
    @Override
    public String toString() {
        return "!" + expr;
    }
}
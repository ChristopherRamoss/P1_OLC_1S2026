
package analisis;

public class Campo {
    public String nombre;
    public String tipo;
    
    public Campo(String nombre, String tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }
    
    @Override
    public String toString() {
        return nombre + ":" + tipo;
    }
}

package analisis;

public class DefBD {
    public String nombre;
    public String ruta;
    
    public DefBD(String nombre, String ruta) {
        this.nombre = nombre;
        this.ruta = ruta;
    }
    
    @Override
    public String toString() {
        return "DefBD[nombre=" + nombre + ", ruta=" + ruta + "]";
    }
}
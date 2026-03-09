
package analisis;

public class Export {
    public String nombreArchivo;
    
    public Export(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }
    
    @Override
    public String toString() {
        return "Export[archivo=" + nombreArchivo + "]";
    }
}
package analisis;
public class Read {
    public String tabla;
    public Object campos; // Puede ser List<String> o "*"
    public Object filtro;
    public Read(String tabla, Object campos, Object filtro) {
        this.tabla = tabla;
        this.campos = campos;
        this.filtro = filtro;
    }
}
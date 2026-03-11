package analisis;
import org.json.*;
import java.io.*;
import java.util.*;

public class ELIUtil {

    public static ELIDatabase cargarBaseDesdeJSON(String ruta) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) sb.append(linea);
        }
        JSONObject obj = new JSONObject(sb.toString());
        String nombre = obj.getString("database");
        ELIDatabase db = new ELIDatabase(nombre, ruta);
        JSONObject tablasObj = obj.getJSONObject("tables");
        for (String tablaNombre : tablasObj.keySet()) {
            JSONObject tablaJSON = tablasObj.getJSONObject(tablaNombre);
            ELITable tabla = new ELITable(tablaNombre);
            JSONObject schema = tablaJSON.getJSONObject("schema");
            for (String campo : schema.keySet())
                tabla.campos.put(campo, schema.getString(campo));
            JSONArray records = tablaJSON.getJSONArray("records");
            for (int i = 0; i < records.length(); i++) {
                JSONObject rec = records.getJSONObject(i);
                Map<String, Object> reg = new HashMap<>();
                for (String campo : rec.keySet())
                    reg.put(campo, rec.get(campo));
                tabla.registros.add(reg);
            }
            db.tablas.put(tablaNombre, tabla);
        }
        return db;
    }

    public static void guardarPersistencia(ELIDatabase db) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("database", db.nombre);
        JSONObject tablasObj = new JSONObject();
        for (String tn : db.tablas.keySet()) {
            ELITable tabla = db.tablas.get(tn);
            JSONObject tablaObj = new JSONObject();
            JSONObject schema = new JSONObject();
            for (String campo : tabla.campos.keySet())
                schema.put(campo, tabla.campos.get(campo));
            tablaObj.put("schema", schema);
            JSONArray records = new JSONArray();
            for (Map<String, Object> reg : tabla.registros) {
                JSONObject regObj = new JSONObject();
                for (String campo : reg.keySet())
                    regObj.put(campo, reg.get(campo));
                records.put(regObj);
            }
            tablaObj.put("records", records);
            tablasObj.put(tn, tablaObj);
        }
        obj.put("tables", tablasObj);
        try (PrintWriter pw = new PrintWriter(db.rutaArchivo)) {
            pw.write(obj.toString(2));
        }
    }

    public static void exportConsulta(String tabla, List<Map<String, Object>> resultado, Map<String, String> camposSeleccionados, String archivo) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("table", tabla);
        JSONObject fieldsObj = new JSONObject();
        for (String campo : camposSeleccionados.keySet())
            fieldsObj.put(campo, camposSeleccionados.get(campo));
        obj.put("fields", fieldsObj);
        JSONArray records = new JSONArray();
        for (Map<String, Object> reg : resultado) {
            JSONObject regObj = new JSONObject();
            for (String campo : camposSeleccionados.keySet())
                if (reg.containsKey(campo))
                    regObj.put(campo, reg.get(campo));
            records.put(regObj);
        }
        obj.put("records", records);
        try (PrintWriter pw = new PrintWriter(archivo)) {
            pw.write(obj.toString(2));
        }
    }
    
    
    public static boolean cumpleFiltro(Map<String, Object> registro, Object filtro) {
    // Si no hay filtro, cumple todo
    if (filtro == null) return true;

    // Filtro relacional simple (como: campo > valor)
    if (filtro instanceof FiltroRel) {
        FiltroRel fr = (FiltroRel) filtro;
        Object valorCampo = registro.get(fr.campo);
        Object valorFiltro = fr.valor;
        switch (fr.operador) {
            case "==": return valorCampo != null && valorCampo.equals(valorFiltro);
            case "!=": return valorCampo == null || !valorCampo.equals(valorFiltro);
            case ">":
                if (valorCampo instanceof Number && valorFiltro instanceof Number) {
                    return ((Number) valorCampo).doubleValue() > ((Number) valorFiltro).doubleValue();
                }
                return false;
            case "<":
                if (valorCampo instanceof Number && valorFiltro instanceof Number) {
                    return ((Number) valorCampo).doubleValue() < ((Number) valorFiltro).doubleValue();
                }
                return false;
            case ">=":
                if (valorCampo instanceof Number && valorFiltro instanceof Number) {
                    return ((Number) valorCampo).doubleValue() >= ((Number) valorFiltro).doubleValue();
                }
                return false;
            case "<=":
                if (valorCampo instanceof Number && valorFiltro instanceof Number) {
                    return ((Number) valorCampo).doubleValue() <= ((Number) valorFiltro).doubleValue();
                }
                return false;
        }
        return false;
    }
    // Filtro lógico AND, OR
    else if (filtro instanceof FiltroLog) {
        FiltroLog fl = (FiltroLog) filtro;
        boolean izq = cumpleFiltro(registro, fl.izq);
        boolean der = cumpleFiltro(registro, fl.der);
        return fl.operador.equals("&&") ? izq && der : izq || der;
    }
    // Filtro NOT
    else if (filtro instanceof FiltroNot) {
        FiltroNot fn = (FiltroNot) filtro;
        return !cumpleFiltro(registro, fn.expr);
    }
    // Si no es un filtro reconocible
    return true;
}
}
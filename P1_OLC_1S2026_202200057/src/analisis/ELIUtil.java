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
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"database\": \"" + db.nombre + "\",\n");
        json.append("  \"tables\": {\n");
        int tablaCount = 0;
        for (String tn : db.tablas.keySet()) {
            ELITable tabla = db.tablas.get(tn);
            json.append("    \"" + tn + "\": {\n");
            json.append("      \"schema\": {\n");
            int campoCount = 0;
            for (String campo : tabla.campos.keySet()) {
                json.append("        \"" + campo + "\": \"" + tabla.campos.get(campo) + "\"");
                campoCount++;
                json.append(campoCount < tabla.campos.size() ? ",\n" : "\n");
            }
            json.append("      },\n");
            json.append("      \"records\": [\n");
            int recCount = 0;
            for (Map<String, Object> reg : tabla.registros) {
                json.append("        {\n");
                int campoRecCount = 0;
                for (String campo : reg.keySet()) {
                    json.append("          \"" + campo + "\": " + (reg.get(campo) instanceof String ? "\"" + reg.get(campo) + "\"" : reg.get(campo)));
                    campoRecCount++;
                    json.append(campoRecCount < reg.size() ? ",\n" : "\n");
                }
                json.append("        }");
                recCount++;
                json.append(recCount < tabla.registros.size() ? ",\n" : "\n");
            }
            json.append("      ]\n");
            json.append("    }");
            tablaCount++;
            json.append(tablaCount < db.tablas.size() ? ",\n" : "\n");
        }
        json.append("  }\n");
        json.append("}\n");

        try (PrintWriter pw = new PrintWriter(db.rutaArchivo)) {
            pw.write(json.toString());
        }
    }

    public static void exportConsulta(String tabla, List<Map<String, Object>> resultado, Map<String, String> camposSeleccionados, String archivo) throws Exception {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"table\": \"" + tabla + "\",\n");
        json.append("  \"fields\": {\n");
        int campoCount = 0;
        for (String campo : camposSeleccionados.keySet()) {
            json.append("    \"" + campo + "\": \"" + camposSeleccionados.get(campo) + "\"");
            campoCount++;
            json.append(campoCount < camposSeleccionados.size() ? ",\n" : "\n");
        }
        json.append("  },\n");
        json.append("  \"records\": [\n");
        int recCount = 0;
        for (Map<String, Object> reg : resultado) {
            json.append("    {\n");
            int campoRecCount = 0;
            for (String campo : camposSeleccionados.keySet()) {
                if (reg.containsKey(campo)) {
                    json.append("      \"" + campo + "\": " +
                        (reg.get(campo) instanceof String ? "\"" + reg.get(campo) + "\"" : reg.get(campo)));
                    campoRecCount++;
                    json.append(campoRecCount < camposSeleccionados.size() ? ",\n" : "\n");
                }
            }
            json.append("    }");
            recCount++;
            json.append(recCount < resultado.size() ? ",\n" : "\n");
        }
        json.append("  ]\n");
        json.append("}\n");
        try (PrintWriter pw = new PrintWriter(archivo)) {
            pw.write(json.toString());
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
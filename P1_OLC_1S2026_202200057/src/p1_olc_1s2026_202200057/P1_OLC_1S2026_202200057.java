package p1_olc_1s2026_202200057;

import analisis.sym;
import analisis.*;
import java.io.*;
import java.util.*;
import java_cup.runtime.Symbol;

public class P1_OLC_1S2026_202200057 {

ELIDatabase baseActiva = null;
String nombreBaseActiva = null;
String rutaPersistencia = null;
List<Map<String, Object>> ultimoRead = null;
Map<String, String> camposRead = null;
String nombreTablaRead = null;
    
    
    static class TablaSimbolos {
        private Map<String, Map<String, Object>> simbolos = new LinkedHashMap<>();
        
        public void agregarTabla(String nombreTabla, List<Object> campos) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("tipo", "TABLA");
            info.put("campos", campos);
            simbolos.put(nombreTabla, info);
        }
        
        public void agregarBaseDatos(String nombre, String ruta) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("tipo", "BASE_DATOS");
            info.put("ruta", ruta);
            simbolos.put(nombre, info);
        }
        
        public void mostrar() {
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║     TABLA DE SÍMBOLOS GENERADA         ║");
            System.out.println("╚════════════════════════════════════════╝\n");
            
            if (simbolos.isEmpty()) {
                System.out.println("  [Vacía - No se definieron símbolos]");
                return;
            }
            
            int contador = 1;
            for (String nombre : simbolos.keySet()) {
                Map<String, Object> info = simbolos.get(nombre);
                System.out.println("┌─ Símbolo #" + contador);
                System.out.println("│  Nombre: " + nombre);
                System.out.println("│  Tipo: " + info.get("tipo"));
                
                if (info.get("tipo").equals("TABLA")) {
                    List<Object> campos = (List<Object>) info.get("campos");
                    System.out.println("│  Campos:");
                    for (Object campo : campos) {
                        System.out.println("│    └─ " + campo);
                    }
                } else if (info.get("tipo").equals("BASE_DATOS")) {
                    System.out.println("│  Ruta: " + info.get("ruta"));
                }
                
                System.out.println("└─────────────────────────────────────");
                contador++;
            }
        }
    }

    public static void main(String[] args) {
        try {
            StringBuilder entrada = new StringBuilder();
            
            // Opción 1: Leer desde archivo si se pasa como argumento
            if (args.length > 0) {
                entrada = leerArchivo(args[0]);
                System.out.println("✓ Archivo leído: " + args[0]);
            } else {
                // Opción 2: Leer desde consola
                entrada = leerDesdeConsola();
            }
            
            if (entrada.length() == 0) {
                System.out.println("❌ No se ingresó código.");
                return;
            }
            
            System.out.println("\n" + "=".repeat(50));
            System.out.println("ANÁLISIS LÉXICO");
            System.out.println("=".repeat(50));
            
            analizarTokens(entrada.toString());
            
            System.out.println("\n" + "=".repeat(50));
            System.out.println("ANÁLISIS SINTÁCTICO");
            System.out.println("=".repeat(50));
            
            analizarSintactico(entrada.toString());
            
        } catch (Exception e) {
            System.out.println("\n❌ Error durante la compilación:");
            System.out.println("   " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static StringBuilder leerDesdeConsola() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder entrada = new StringBuilder();
        
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   COMPILADOR DEL LENGUAJE ELI v1.0     ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("\nIngrese código ELI (deje una línea vacía al terminar):\n");
        
        String linea;
        while (!(linea = br.readLine()).isEmpty()) {
            entrada.append(linea).append("\n");
        }
        
        return entrada;
    }
    
    private static StringBuilder leerArchivo(String ruta) throws IOException {
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                contenido.append(linea).append("\n");
            }
        }
        return contenido;
    }
    
    private static void analizarTokens(String codigo) throws Exception {
        Lexer lexer = new Lexer(new StringReader(codigo));
        Symbol tok;
        int tokenCount = 0;
        
        System.out.println("\n┌─ TOKENS ENCONTRADOS:");
        System.out.println("│");
        
        List<String> tokens = new ArrayList<>();
        while ((tok = lexer.next_token()).sym != sym.EOF) {
            String tokenName = sym.terminalNames[tok.sym];
            String tokenValue = tok.value != null ? tok.value.toString() : "";
            String linea = String.format("│  #%-3d %-20s → %s", 
                tokenCount + 1, tokenName, tokenValue);
            System.out.println(linea);
            tokens.add(tokenName);
            tokenCount++;
        }
        
        System.out.println("│");
        System.out.println("└─ Total de tokens: " + tokenCount + "\n");
    }
    
private static void analizarSintactico(String codigo) throws Exception {
    try {
        analisis.Lexer lexer = new analisis.Lexer(new java.io.StringReader(codigo));
        analisis.parser p = new analisis.parser(lexer);

        Object resultado = p.parse().value;

        ELIDatabase baseActiva = null;
        List<Map<String, Object>> ultimoRead = null;
        Map<String, String> camposRead = null;
        String nombreTablaRead = null;

        if (resultado instanceof List) {
            List<Object> sentencias = (List<Object>) resultado;
            for (Object nodo : sentencias) {

                if (nodo instanceof DefBD) {
                    DefBD def = (DefBD) nodo;
                    File f = new File(def.ruta);
                    baseActiva = f.exists()
                        ? ELIUtil.cargarBaseDesdeJSON(def.ruta)
                        : new ELIDatabase(def.nombre, def.ruta);
                }

                else if (nodo instanceof DefTabla) {
                    DefTabla tabla = (DefTabla) nodo;
                    ELITable nuevaTabla = new ELITable(tabla.nombre);
                    for (Object campoObj : tabla.campos) {
                        Campo c = (Campo) campoObj;
                        nuevaTabla.campos.put(c.nombre, c.tipo);
                    }
                    baseActiva.tablas.put(tabla.nombre, nuevaTabla);
                    try {
                        ELIUtil.guardarPersistencia(baseActiva);
                    } catch (Exception e) {
                        System.out.println("Error de persistencia: " + e.getMessage());
                    }
                }

                else if (nodo instanceof Add) {
                    Add add = (Add) nodo;
                    ELITable t = baseActiva.tablas.get(add.tabla);
                    Map<String, Object> reg = new HashMap<>();
                    for (Object asignObj : add.asignaciones) {
                        Asignacion asig = (Asignacion) asignObj;
                        reg.put(asig.campo, asig.valor);
                    }
                    t.registros.add(reg);
                    try {
                        ELIUtil.guardarPersistencia(baseActiva);
                    } catch (Exception e) {
                        System.out.println("Error de persistencia: " + e.getMessage());
                    }
                }

                else if (nodo instanceof Read) {
                    Read r = (Read) nodo;
                    ELITable t = baseActiva.tablas.get(r.tabla);
                    ultimoRead = new ArrayList<>();
                    camposRead = new LinkedHashMap<>();
                    nombreTablaRead = r.tabla;
                    for (Map<String, Object> reg : t.registros) {
                        // Si tienes un método cumpleFiltro, úsalo aquí
                        boolean cumple = true; // Por defecto true si no hay filtro
                        if (r.filtro != null) {
                            cumple = ELIUtil.cumpleFiltro(reg, r.filtro);
                        }
                        if (cumple) {
                            Map<String, Object> regFiltrado = new LinkedHashMap<>();
                            List<String> camposSeleccionados = r.campos instanceof List
                                ? (List<String>) r.campos
                                : new ArrayList<>(t.campos.keySet());
                            for (String campo : camposSeleccionados) {
                                regFiltrado.put(campo, reg.get(campo));
                                camposRead.put(campo, t.campos.get(campo));
                            }
                            ultimoRead.add(regFiltrado);
                        }
                    }
                    System.out.println("\n=== Resultados de consulta ===");
                    int nr = 1;
                    for (Map<String, Object> reg : ultimoRead) {
                        System.out.println("#" + nr++ + ": " + reg);
                    }
                }

                else if (nodo instanceof Export) {
                    Export exp = (Export) nodo;
                    if (ultimoRead == null || camposRead == null || nombreTablaRead == null) {
                        System.out.println("Error: no hay consulta previa válida para exportar.");
                    } else {
                        try {
                            ELIUtil.exportConsulta(nombreTablaRead, ultimoRead, camposRead, exp.nombreArchivo);
                            System.out.println("Consulta exportada a " + exp.nombreArchivo);
                        } catch (Exception e) {
                            System.out.println("Error al exportar: " + e.getMessage());
                        }
                    }
                }

            }
        }
    } catch (Exception e) {
        System.out.println("Error sintáctico o funcional: " + e.getMessage());
    }
}
    //modificacion
    //modificacion
    
    private static void mostrarAST(Object nodo, TablaSimbolos ts, String prefijo) {
        if (nodo instanceof DefBD) {
            DefBD bd = (DefBD) nodo;
            System.out.println(prefijo + "├─ DATABASE");
            System.out.println(prefijo + "│  ├─ Nombre: " + bd.nombre);
            System.out.println(prefijo + "│  └─ Ruta: " + bd.ruta);
            ts.agregarBaseDatos(bd.nombre, bd.ruta);
            
        } else if (nodo instanceof UsoBD) {
            UsoBD uso = (UsoBD) nodo;
            System.out.println(prefijo + "├─ USE");
            System.out.println(prefijo + "│  └─ Base de datos: " + uso.nombre);
            
        } else if (nodo instanceof DefTabla) {
            DefTabla tabla = (DefTabla) nodo;
            System.out.println(prefijo + "├─ TABLE");
            System.out.println(prefijo + "│  ├─ Nombre: " + tabla.nombre);
            System.out.println(prefijo + "│  └─ Campos:");
            
            for (Object campo : tabla.campos) {
                System.out.println(prefijo + "│     └─ " + campo);
            }
            
            ts.agregarTabla(tabla.nombre, tabla.campos);
            
        } else if (nodo instanceof Read) {
            Read read = (Read) nodo;
            System.out.println(prefijo + "├─ READ");
            System.out.println(prefijo + "│  ├─ Tabla: " + read.tabla);
            System.out.println(prefijo + "│  ├─ Campos: " + read.campos);
            if (read.filtro != null) {
                System.out.println(prefijo + "│  └─ Filtro: " + read.filtro);
            }
            
        } else if (nodo instanceof Add) {
            Add add = (Add) nodo;
            System.out.println(prefijo + "├─ ADD");
            System.out.println(prefijo + "│  ├─ Tabla: " + add.tabla);
            System.out.println(prefijo + "│  └─ Valores: " + add.asignaciones);
            
        } else if (nodo instanceof Update) {
            Update update = (Update) nodo;
            System.out.println(prefijo + "├─ UPDATE");
            System.out.println(prefijo + "│  ├─ Tabla: " + update.tabla);
            System.out.println(prefijo + "│  ├─ Asignaciones: " + update.asignaciones);
            if (update.filtro != null) {
                System.out.println(prefijo + "│  └─ Filtro: " + update.filtro);
            }
            
        } else if (nodo instanceof Clear) {
            Clear clear = (Clear) nodo;
            System.out.println(prefijo + "├─ CLEAR");
            System.out.println(prefijo + "│  └─ Tabla: " + clear.tabla);
            
        } else if (nodo instanceof Export) {
            Export export = (Export) nodo;
            System.out.println(prefijo + "├─ EXPORT");
            System.out.println(prefijo + "│  └─ Archivo: " + export.nombreArchivo);
            
        } else {
            System.out.println(prefijo + "├─ " + nodo.getClass().getSimpleName() + ": " + nodo);
        }
    }
    
    public static ELIDatabase cargarBaseDesdeJSON(String ruta) throws Exception {
    StringBuilder sb = new StringBuilder();
    try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
        String linea;
        while ((linea = br.readLine()) != null) sb.append(linea);
    }
    org.json.JSONObject obj = new org.json.JSONObject(sb.toString());
    String nombre = obj.getString("database");
    ELIDatabase db = new ELIDatabase(nombre, ruta);
    org.json.JSONObject tablasObj = obj.getJSONObject("tables");
    for (String tablaNombre : tablasObj.keySet()) {
        org.json.JSONObject tablaJSON = tablasObj.getJSONObject(tablaNombre);
        ELITable tabla = new ELITable(tablaNombre);
        // cargar campos (schema)
        org.json.JSONObject schema = tablaJSON.getJSONObject("schema");
        for (String campo : schema.keySet()) {
            tabla.campos.put(campo, schema.getString(campo));
        }
        // cargar registros
        org.json.JSONArray records = tablaJSON.getJSONArray("records");
        for (int i = 0; i < records.length(); i++) {
            org.json.JSONObject rec = records.getJSONObject(i);
            Map<String, Object> reg = new HashMap<>();
            for (String campo : rec.keySet()) reg.put(campo, rec.get(campo));
            tabla.registros.add(reg);
        }
        db.tablas.put(tablaNombre, tabla);
    }
    return db;
}
}
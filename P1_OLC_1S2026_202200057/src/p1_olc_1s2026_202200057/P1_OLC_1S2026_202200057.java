package p1_olc_1s2026_202200057;

import analisis.*;
import java.io.*;
import java.util.*;
import java_cup.runtime.Symbol;

public class P1_OLC_1S2026_202200057 {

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
        Lexer lexer = new Lexer(new StringReader(codigo));
        parser p = new parser(lexer);
        
        try {
            Object resultado = p.parse().value;
            
            if (resultado instanceof List) {
                List<Object> sentencias = (List<Object>) resultado;
                
                System.out.println("\n┌─ ÁRBOL SINTÁCTICO ABSTRACTO (AST):");
                System.out.println("│");
                
                TablaSimbolos tablaSimbolos = new TablaSimbolos();
                
                for (int i = 0; i < sentencias.size(); i++) {
                    Object sentencia = sentencias.get(i);
                    System.out.println("│  Sentencia #" + (i + 1) + ":");
                    mostrarAST(sentencia, tablaSimbolos, "│    ");
                }
                
                System.out.println("│");
                System.out.println("└─ Total de sentencias: " + sentencias.size());
                
                tablaSimbolos.mostrar();
            }
            
            System.out.println("\n✔ Análisis sintáctico EXITOSO");
            
        } catch (Exception e) {
            System.out.println("\n❌ Error sintáctico:");
            System.out.println("   " + e.getMessage());
            throw e;
        }
    }
    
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
}
package p1_olc_1s2026_202200057;

import analisis.Lexer;
import analisis.parser;
import analisis.sym;
import java.io.*;
import java_cup.runtime.Symbol;

public class P1_OLC_1S2026_202200057 {

    public static void main(String[] args) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Ingrese código ELI:");
            StringBuilder entrada = new StringBuilder();
            String linea;

            while (!(linea = br.readLine()).equals("")) {
                entrada.append(linea).append("\n");
            }

            System.out.println("\n====== TOKENS ======");
            Lexer lexTest = new Lexer(new StringReader(entrada.toString()));
            Symbol tok;

            while ((tok = lexTest.next_token()).sym != sym.EOF) {
                System.out.println(sym.terminalNames[tok.sym] + " -> " + tok.value);
            }

            System.out.println("====================");

            Lexer lexer = new Lexer(new StringReader(entrada.toString()));
            parser p = new parser(lexer);
            p.parse();

            System.out.println("\n✔ Análisis sintáctico correcto");

        } catch (Exception e) {
            System.out.println("\n❌ Error sintáctico:");
            System.out.println(e.getMessage());
        }
    }
}
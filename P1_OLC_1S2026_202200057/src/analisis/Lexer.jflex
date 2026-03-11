package analisis;

import java_cup.runtime.Symbol;

%%

%public
%class Lexer
%cup
%unicode
%line
%column

%{

    private Symbol symbol(int type){
        return new Symbol(type, yyline, yycolumn, yytext());
    }

    private Symbol symbol(int type, Object value){
        return new Symbol(type, yyline, yycolumn, value);
    }

%}

LETRA = [a-zA-Z]
DIGITO = [0-9]
ID = {LETRA}({LETRA}|{DIGITO}|_)*
NUMERO_INT = {DIGITO}+
NUMERO_FLOAT = {DIGITO}+\.{DIGITO}+
CADENA = \"([^\"\\]|\\.)*\"

%%

/* ============================================================================
 * COMENTARIOS
 * ============================================================================ */

/* Comentarios de una línea */
"##"[^\n]*                          { /* Se ignora el comentario de línea */ }

/* Comentarios multilínea */
"#*" {
    int nivel = 1;
    int linea_inicio = yyline;
    int col_inicio = yycolumn;
    
    while(nivel > 0) {
        int c = zzReader.read();
        if(c == -1) {
            System.err.println("Error: Comentario multilínea no cerrado en línea " + (linea_inicio+1));
            break;
        }
        if(c == '#') {
            int siguiente = zzReader.read();
            if(siguiente == '*') {
                nivel--;
            } else if(siguiente != -1) {
                yychar--;
            }
        } else if(c == '*') {
            int siguiente = zzReader.read();
            if(siguiente == '#') {
                nivel++;
            } else if(siguiente != -1) {
                yychar--;
            }
        }
    }
}

/* ============================================================================
 * PALABRAS RESERVADAS
 * ============================================================================ */

"database"      { return symbol(sym.DATABASE); }
"use"           { return symbol(sym.USE); }
"table"         { return symbol(sym.TABLE); }
"store"         { return symbol(sym.STORE); }
"at"            { return symbol(sym.AT); }
"read"          { return symbol(sym.READ); }
"fields"        { return symbol(sym.FIELDS); }
"filter"        { return symbol(sym.FILTER); }
"add"           { return symbol(sym.ADD); }
"update"        { return symbol(sym.UPDATE); }
"set"           { return symbol(sym.SET); }
"clear"         { return symbol(sym.CLEAR); }
"export"        { return symbol(sym.EXPORT); }

/* Tipos de datos */
"int"           { return symbol(sym.INT); }
"float"         { return symbol(sym.FLOAT); }
"bool"          { return symbol(sym.BOOL); }
"string"        { return symbol(sym.STRING); }
"array"         { return symbol(sym.ARRAY); }
"object"        { return symbol(sym.OBJECT); }
"null"          { return symbol(sym.NULL); }

/* Valores booleanos */
"true"          { return symbol(sym.TRUE, true); }
"false"         { return symbol(sym.FALSE, false); }

/* ============================================================================
 * OPERADORES RELACIONALES
 * ============================================================================ */

"=="            { return symbol(sym.IGUAL); }
"!="            { return symbol(sym.NO_IGUAL); }
">="            { return symbol(sym.MAYOR_IGUAL); }
"<="            { return symbol(sym.MENOR_IGUAL); }
">"             { return symbol(sym.MAYOR); }
"<"             { return symbol(sym.MENOR); }

/* ============================================================================
 * OPERADORES LÓGICOS
 * ============================================================================ */

"&&"            { return symbol(sym.AND); }
"||"            { return symbol(sym.OR); }
"!"             { return symbol(sym.NOT); }

/* ============================================================================
 * SIGNOS DE AGRUPACIÓN Y PUNTUACIÓN
 * ============================================================================ */

"{"             { return symbol(sym.LLAVE_A); }
"}"             { return symbol(sym.LLAVE_C); }
"("             { return symbol(sym.PAREN_A); }
")"             { return symbol(sym.PAREN_C); }
"["             { return symbol(sym.CORCHETE_A); }
"]"             { return symbol(sym.CORCHETE_C); }

/* ============================================================================
 * OPERADORES Y PUNTUADORES
 * ============================================================================ */

":"             { return symbol(sym.DOS_PUNTOS); }
";"             { return symbol(sym.PUNTO_COMA); }
","             { return symbol(sym.COMA); }
"="             { return symbol(sym.ASIGNACION); }
"*"             { return symbol(sym.ASTERISCO); }

/* ============================================================================
 * LITERALES Y IDENTIFICADORES
 * ============================================================================ */

{CADENA} {
    String contenido = yytext();
    String valor = contenido.substring(1, contenido.length() - 1);
    valor = valor.replace("\\n", "\n")
                 .replace("\\t", "\t")
                 .replace("\\r", "\r")
                 .replace("\\\\", "\\")
                 .replace("\\\"", "\"");
    return symbol(sym.CADENA, valor);
}

{NUMERO_FLOAT}  { return symbol(sym.NUM_FLOAT, Float.parseFloat(yytext())); }

{NUMERO_INT}    { return symbol(sym.NUM_INT, Integer.parseInt(yytext())); }

{ID}            { return symbol(sym.ID, yytext()); }

/* ============================================================================
 * ESPACIOS EN BLANCO
 * ============================================================================ */

[ \t\r\n]+      { /* ignorar espacios */ }

/* ============================================================================
 * CARACTERES INESPERADOS
 * ============================================================================ */

. { return symbol(sym.ERROR, "Caracter ilegal: " + yytext()); }

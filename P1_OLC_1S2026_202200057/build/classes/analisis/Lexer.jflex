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

%}

LETRA = [a-zA-Z]
DIGITO = [0-9]
ID = {LETRA}({LETRA}|{DIGITO})*

%%

"database"     { return symbol(sym.DATABASE); }
"table"        { return symbol(sym.TABLE); }
"int"          { return symbol(sym.INT); }
"string"       { return symbol(sym.STRING); }

"{"             { return symbol(sym.LLAVE_A); }
"}"             { return symbol(sym.LLAVE_C); }
":"             { return symbol(sym.DOS_PUNTOS); }
";"             { return symbol(sym.PUNTO_COMA); }

{ID}            { return symbol(sym.ID); }
{DIGITO}+       { return symbol(sym.NUM); }

[ \t\r\n]+      { /* ignorar espacios */ }

. { System.out.println("Caracter ilegal: " + yytext()); }

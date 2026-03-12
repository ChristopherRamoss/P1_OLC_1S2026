
# Gramática en BNF

## Programa
<programa> ::= <lista_sentencias>

## Lista de Sentencias
<lista_sentencias> ::= <sentencia>
                     | <lista_sentencias> <sentencia>

## Sentencia
<sentencia> ::= <defin_base_datos>
              | <uso_base_datos>
              | <defin_tabla>
              | <sentencia_read>
              | <sentencia_add>
              | <sentencia_update>
              | <sentencia_clear>
              | <sentencia_export>

---

## Definición de Base de Datos
<defin_base_datos> ::= "DATABASE" <ID> "{" "STORE" "AT" <CADENA> "}"

## Uso de Base de Datos
<uso_base_datos> ::= "USE" <ID> ";"

---

## Definición de Tabla
<defin_tabla> ::= "TABLE" <ID> "{" <lista_campos> "}"

<lista_campos> ::= <campo>
                 | <lista_campos> <campo>

<campo> ::= <ID> ":" <tipo_dato> ";"

<tipo_dato> ::= "INT" | "FLOAT" | "BOOL" | "STRING" | "ARRAY" | "OBJECT"

---

## Sentencia READ
<sentencia_read> ::= "READ" <ID> "{" <seleccion_campos> <expresion_filtro> "}" ";"
                   | "READ" <ID> "{" <seleccion_campos> "}" ";"

<seleccion_campos> ::= "FIELDS" ":" <lista_nombres_campos> ";"
                     | "FIELDS" ":" "*" ";"

<lista_nombres_campos> ::= <ID>
                         | <lista_nombres_campos> "," <ID>

---

## Expresión de Filtro
<expresion_filtro> ::= "FILTER" ":" <expresion_relacional> ";"

<expresion_relacional> ::= <ID> "=" <valor>
                         | <ID> "!=" <valor>
                         | <ID> ">" <valor>
                         | <ID> "<" <valor>
                         | <ID> ">=" <valor>
                         | <ID> "<=" <valor>
                         | "(" <expresion_relacional> ")"
                         | <expresion_relacional> "AND" <expresion_relacional>
                         | <expresion_relacional> "OR" <expresion_relacional>
                         | "NOT" <expresion_relacional>

---

## Sentencia ADD
<sentencia_add> ::= "ADD" <ID> "{" <clausula_set> "}" ";"

---

## Sentencia UPDATE
<sentencia_update> ::= "UPDATE" <ID> "{" <clausula_set> <expresion_filtro> "}" ";"
                     | "UPDATE" <ID> "{" <clausula_set> "}" ";"

<clausula_set> ::= "SET" ":" <lista_asignaciones>

<lista_asignaciones> ::= <asignacion>
                       | <lista_asignaciones> "," <asignacion>

<asignacion> ::= <ID> ":=" <valor>

---

## Sentencia CLEAR
<sentencia_clear> ::= "CLEAR" <ID> ";"

---

## Sentencia EXPORT
<sentencia_export> ::= "EXPORT" <CADENA> ";"

---

## Valores
<valor> ::= <NUM_INT>
          | <NUM_FLOAT>
          | <CADENA>
          | "TRUE"
          | "FALSE"
          | "NULL"
          | "[" <valores_arreglo> "]"

<valores_arreglo> ::= <valor>
                    | <valores_arreglo> "," <valor>
                    | ε
# Gramática en BNF

## Programa
<programa> ::= <lista_sentencias>

## Lista de Sentencias
<lista_sentencias> ::= <sentencia>
                     | <lista_sentencias> <sentencia>

## Sentencia
<sentencia> ::= <defin_base_datos>
              | <uso_base_datos>
              | <defin_tabla>
              | <sentencia_read>
              | <sentencia_add>
              | <sentencia_update>
              | <sentencia_clear>
              | <sentencia_export>

---

## Definición de Base de Datos
<defin_base_datos> ::= "DATABASE" <ID> "{" "STORE" "AT" <CADENA> "}"

## Uso de Base de Datos
<uso_base_datos> ::= "USE" <ID> ";"

---

## Definición de Tabla
<defin_tabla> ::= "TABLE" <ID> "{" <lista_campos> "}"

<lista_campos> ::= <campo>
                 | <lista_campos> <campo>

<campo> ::= <ID> ":" <tipo_dato> ";"

<tipo_dato> ::= "INT" | "FLOAT" | "BOOL" | "STRING" | "ARRAY" | "OBJECT"

---

## Sentencia READ
<sentencia_read> ::= "READ" <ID> "{" <seleccion_campos> <expresion_filtro> "}" ";"
                   | "READ" <ID> "{" <seleccion_campos> "}" ";"

<seleccion_campos> ::= "FIELDS" ":" <lista_nombres_campos> ";"
                     | "FIELDS" ":" "*" ";"

<lista_nombres_campos> ::= <ID>
                         | <lista_nombres_campos> "," <ID>

---

## Expresión de Filtro
<expresion_filtro> ::= "FILTER" ":" <expresion_relacional> ";"

<expresion_relacional> ::= <ID> "=" <valor>
                         | <ID> "!=" <valor>
                         | <ID> ">" <valor>
                         | <ID> "<" <valor>
                         | <ID> ">=" <valor>
                         | <ID> "<=" <valor>
                         | "(" <expresion_relacional> ")"
                         | <expresion_relacional> "AND" <expresion_relacional>
                         | <expresion_relacional> "OR" <expresion_relacional>
                         | "NOT" <expresion_relacional>

---

## Sentencia ADD
<sentencia_add> ::= "ADD" <ID> "{" <clausula_set> "}" ";"

---

## Sentencia UPDATE
<sentencia_update> ::= "UPDATE" <ID> "{" <clausula_set> <expresion_filtro> "}" ";"
                     | "UPDATE" <ID> "{" <clausula_set> "}" ";"

<clausula_set> ::= "SET" ":" <lista_asignaciones>

<lista_asignaciones> ::= <asignacion>
                       | <lista_asignaciones> "," <asignacion>

<asignacion> ::= <ID> ":=" <valor>

---

## Sentencia CLEAR
<sentencia_clear> ::= "CLEAR" <ID> ";"

---

## Sentencia EXPORT
<sentencia_export> ::= "EXPORT" <CADENA> ";"

---

## Valores
<valor> ::= <NUM_INT>
          | <NUM_FLOAT>
          | <CADENA>
          | "TRUE"
          | "FALSE"
          | "NULL"
          | "[" <valores_arreglo> "]"

<valores_arreglo> ::= <valor>
                    | <valores_arreglo> "," <valor>
                    | ε


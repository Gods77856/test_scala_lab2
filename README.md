# Base de Conocimiento - Parcial Paradigmas (Lab 2)

Usa este indice como panel de control: entra al patron que necesitas, copia el
template y adapta solo los nombres marcados en los comentarios.

## Indice de Patrones de Codigo (Cheat Sheet)

Patrones listos para copiar desde [GUT.md](GUT.md):

| Necesitas resolver... | Patron |
| --- | --- |
| Modelar una familia de entidades con clase abstracta y subclases | [1. Jerarquia de Clases](GUT.md#1-jerarquia-de-clases-template) |
| Definir reglas intercambiables, validadores o filtros | [2. Contratos y Filtros](GUT.md#2-contratos-y-filtros-traits--objects-template) |
| Convertir una lista de objetos en strings/resultados | [3. Transformacion Polimorfica con map](GUT.md#3-transformacion-polimorfica-map-template) |
| Quedarte solo con los elementos que cumplen una regla | [4. Filtrado Polimorfico con filter](GUT.md#4-filtrado-polimorfico-filter-template) |
| Devolver cantidades por tipo en un `Map` | [5. Estadisticas con groupBy](GUT.md#5-estadisticas-agrupar-y-contar-template) |

## Guia de Resolucion de Consignas

Recetas por tipo de enunciado desde [EJERCICIOS.md](EJERCICIOS.md):

| Si el parcial pide... | Receta |
| --- | --- |
| Agregar una entidad nueva al modelo | [Caso 1: Agregar una nueva entidad](EJERCICIOS.md#caso-1-agregar-una-nueva-entidad) |
| Crear un filtro, condicion logica o heuristica | [Caso 2: Crear un nuevo filtro](EJERCICIOS.md#caso-2-crear-un-nuevo-filtro) |
| Generar reportes, estadisticas o conteos | [Caso 3: Generar reportes y conteos](EJERCICIOS.md#caso-3-generar-reportes-y-conteos) |
| Procesar listas heterogeneas sin preguntar por subtipos | [Caso 4: Procesamiento de listas heterogeneas](EJERCICIOS.md#caso-4-procesamiento-de-listas-heterogeneas) |

## Archivos clave del laboratorio

- [src/main/scala/lab2/textanalysis/Mention.scala](src/main/scala/lab2/textanalysis/Mention.scala): esqueleto para practicar.
- [src/test/scala/lab2/textanalysis/MentionSpec.scala](src/test/scala/lab2/textanalysis/MentionSpec.scala): especificacion ejecutable de lo esperado.
- [solutions/MentionSolution.scala](solutions/MentionSolution.scala): solucion completa de referencia.

## Comandos utiles

```bash
sbt compile
sbt test
sbt Test/compile
sbt "runMain lab2.textanalysis.MainExamen"
```

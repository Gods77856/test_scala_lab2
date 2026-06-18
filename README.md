# Base de Conocimiento - Parcial Paradigmas (Lab 2)

Usa este indice como panel de control: entra al patron que necesitas, copia el
template y adapta solo los nombres marcados en los comentarios.

Para el examen ya tomado, empieza por la
[auditoria completa del parcial 2026](PARCIAL_EVALUADO.md): incluye el veredicto
de cobertura, la solucion por archivo, casos borde y una correccion importante
al uso de `\b` con entidades como `C++`.

Si necesitas los archivos de entrega completos, usa
[templates/parcial_2026](templates/parcial_2026/README.md); fueron preparados
sobre el esqueleto oficial, no sobre una reconstruccion aproximada.

## Cobertura del Lab 2 real

Este repositorio cubre los temas que aparecen en la consigna y en las
diapositivas de POO en Scala:

| Tema evaluado | Donde esta cubierto |
| --- | --- |
| Jerarquia `NamedEntity`, subclases e intermedias | [GUT.md - Jerarquia](GUT.md#1-jerarquia-de-clases-template) |
| Clases abstractas, herencia y despacho dinamico | [GUT.md - Jerarquia](GUT.md#1-jerarquia-de-clases-template) |
| Traits, objetos singleton y contratos | [GUT.md - Contratos](GUT.md#2-contratos-y-filtros-traits--objects-template) |
| `Dictionary.loadFromFile` y `loadAll` | [GUT.md - Carga de Diccionarios](GUT.md#6-carga-de-diccionarios-template) |
| `Analyzer.detectEntities` y `countByType` | [GUT.md - Deteccion](GUT.md#7-deteccion-de-entidades-template) |
| `Formatters.formatNERResult` y estadisticas ordenadas | [GUT.md - Formateo](GUT.md#8-formateo-de-salida-template) |
| Integracion en `Main.scala` | [GUT.md - Flujo Completo](GUT.md#9-flujo-completo-template) |
| Punto estrella de estadisticas jerarquicas | [GUT.md - Estadisticas Jerarquicas](GUT.md#10-estadisticas-jerarquicas-template) |
| Matching polimorfico sin falsos positivos | [GUT.md - Matching Seguro](GUT.md#11-matching-polimorfico-y-seguro-template) |
| Relevancia heredable y filtros compuestos | [GUT.md - Relevancia](GUT.md#12-propiedad-heredable-y-filtro-compuesto-template) |
| Nueva rama de jerarquia y carga de datos | [GUT.md - Integracion](GUT.md#13-nueva-rama-de-jerarquia-e-integracion-template) |
| Formato agrupado y doble orden | [GUT.md - Formato Agrupado](GUT.md#14-formato-agrupado-con-doble-orden-template) |
| Mostrar filtrados y contar todos | [GUT.md - Dos Flujos](GUT.md#15-dos-flujos-simultaneos-en-main-template) |
| Defensa conceptual de la solucion | [EJERCICIOS.md - Defensa](EJERCICIOS.md#caso-11-defender-decisiones-de-diseno) |

## Indice de Patrones de Codigo (Cheat Sheet)

Patrones listos para copiar desde [GUT.md](GUT.md):

| Necesitas resolver... | Patron |
| --- | --- |
| Modelar una familia de entidades con clase abstracta y subclases | [1. Jerarquia de Clases](GUT.md#1-jerarquia-de-clases-template) |
| Definir reglas intercambiables, validadores o filtros | [2. Contratos y Filtros](GUT.md#2-contratos-y-filtros-traits--objects-template) |
| Convertir una lista de objetos en strings/resultados | [3. Transformacion Polimorfica con map](GUT.md#3-transformacion-polimorfica-map-template) |
| Quedarte solo con los elementos que cumplen una regla | [4. Filtrado Polimorfico con filter](GUT.md#4-filtrado-polimorfico-filter-template) |
| Devolver cantidades por tipo en un `Map` | [5. Estadisticas con groupBy](GUT.md#5-estadisticas-agrupar-y-contar-template) |
| Cargar diccionarios `data/*.txt` y crear entidades desde strings | [6. Carga de Diccionarios](GUT.md#6-carga-de-diccionarios-template) |
| Detectar entidades dentro de un texto | [7. Deteccion de Entidades](GUT.md#7-deteccion-de-entidades-template) |
| Formatear reportes NER y estadisticas | [8. Formateo de Salida](GUT.md#8-formateo-de-salida-template) |
| Integrar `Dictionary`, `Analyzer`, `Formatters` y `Main` | [9. Flujo Completo](GUT.md#9-flujo-completo-template) |
| Resolver el punto estrella de estadisticas jerarquicas | [10. Estadisticas Jerarquicas](GUT.md#10-estadisticas-jerarquicas-template) |
| Evitar `Java` dentro de `JavaScript` y soportar `C++` | [11. Matching Seguro](GUT.md#11-matching-polimorfico-y-seguro-template) |
| Agregar flags heredables y combinar condiciones | [12. Propiedad Heredable](GUT.md#12-propiedad-heredable-y-filtro-compuesto-template) |
| Integrar una clase, factory, archivo y `loadAll` | [13. Nueva Rama](GUT.md#13-nueva-rama-de-jerarquia-e-integracion-template) |
| Agrupar, contar y ordenar en dos niveles | [14. Formato Agrupado](GUT.md#14-formato-agrupado-con-doble-orden-template) |
| Alimentar salida y estadisticas con listas diferentes | [15. Dos Flujos](GUT.md#15-dos-flujos-simultaneos-en-main-template) |

## Guia de Resolucion de Consignas

Recetas por tipo de enunciado desde [EJERCICIOS.md](EJERCICIOS.md):

| Si el parcial pide... | Receta |
| --- | --- |
| Agregar una entidad nueva al modelo | [Caso 1: Agregar una nueva entidad](EJERCICIOS.md#caso-1-agregar-una-nueva-entidad) |
| Crear un filtro, condicion logica o heuristica | [Caso 2: Crear un nuevo filtro](EJERCICIOS.md#caso-2-crear-un-nuevo-filtro) |
| Generar reportes, estadisticas o conteos | [Caso 3: Generar reportes y conteos](EJERCICIOS.md#caso-3-generar-reportes-y-conteos) |
| Procesar listas heterogeneas sin preguntar por subtipos | [Caso 4: Procesamiento de listas heterogeneas](EJERCICIOS.md#caso-4-procesamiento-de-listas-heterogeneas) |
| Completar `Dictionary.scala` | [Caso 6: Cargar diccionarios](EJERCICIOS.md#caso-6-cargar-diccionarios) |
| Completar `Analyzer.detectEntities` | [Caso 7: Detectar entidades en texto](EJERCICIOS.md#caso-7-detectar-entidades-en-texto) |
| Completar `Formatters.scala` | [Caso 8: Formatear resultados](EJERCICIOS.md#caso-8-formatear-resultados) |
| Completar `Main.scala` | [Caso 9: Integrar el sistema completo](EJERCICIOS.md#caso-9-integrar-el-sistema-completo) |
| Resolver el punto estrella de jerarquias | [Caso 10: Resolver estadisticas jerarquicas](EJERCICIOS.md#caso-10-resolver-estadisticas-jerarquicas) |
| Defender la solucion oralmente o por escrito | [Caso 11: Defender decisiones de diseno](EJERCICIOS.md#caso-11-defender-decisiones-de-diseno) |
| Resolver falsos positivos y politicas por subtipo | [Caso 12: Matching polimorfico](EJERCICIOS.md#caso-12-evitar-falsos-positivos-con-matching-polimorfico) |
| Agregar relevancia y una rama de clases | [Caso 13: Relevancia y jerarquia](EJERCICIOS.md#caso-13-agregar-relevancia-y-una-rama-de-clases) |
| Formatear grupos con orden determinista | [Caso 14: Agrupar y ordenar](EJERCICIOS.md#caso-14-agrupar-contar-y-ordenar-en-dos-niveles) |
| Separar datos visibles de estadisticas | [Caso 15: Dos flujos](EJERCICIOS.md#caso-15-separar-datos-visibles-de-datos-estadisticos) |

## Archivos clave del laboratorio

- [src/main/scala/lab2/textanalysis/Mention.scala](src/main/scala/lab2/textanalysis/Mention.scala): esqueleto para practicar.
- [src/test/scala/lab2/textanalysis/MentionSpec.scala](src/test/scala/lab2/textanalysis/MentionSpec.scala): especificacion ejecutable de lo esperado.
- [src/main/scala/lab2/exampatterns/ExamPatterns.scala](src/main/scala/lab2/exampatterns/ExamPatterns.scala): solucion compilable de todos los patrones del parcial evaluado.
- [src/test/scala/lab2/exampatterns/ExamPatternsSpec.scala](src/test/scala/lab2/exampatterns/ExamPatternsSpec.scala): pruebas de regex, herencia, relevancia y formato exacto.
- [GUT.md](GUT.md) y [EJERCICIOS.md](EJERCICIOS.md): soluciones, patrones y recetas para chequear la resolucion.

## Comandos utiles

```bash
sbt compile
sbt Test/compile
sbt test  # despues de completar los ???
sbt "runMain lab2.textanalysis.MainExamen"
```

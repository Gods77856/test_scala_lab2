# Laboratorio 2 - Analizador Extensible de Textos (Mock Exam)

## Objetivo del proyecto

Este proyecto es un simulacro interactivo para afianzar Programacion Orientada a Objetos en Scala. El objetivo principal es modelar un dominio pequeno pero extensible, detectar menciones de una red social, filtrarlas con heuristicas intercambiables y producir estadisticas usando colecciones.

La regla de diseno central es trabajar con polimorfismo: evitar `if`, `match`, `isInstanceOf` o `asInstanceOf` para preguntar por tipos concretos cuando alcanza con enviar un mensaje al objeto.

## Estructura esencial

```text
.
├── build.sbt
├── project/
│   └── build.properties
├── README.md
├── GUT.md
├── EJERCICIOS.md
├── src/
│   ├── main/
│   │   └── scala/
│   │       └── lab2/
│   │           └── textanalysis/
│   │               └── Mention.scala
│   └── test/
│       └── scala/
│           └── lab2/
│               └── textanalysis/
│                   └── MentionSpec.scala
└── solutions/
    ├── README.md
    └── MentionSolution.scala
```

## Como usar el laboratorio

1. Leer [GUT.md](GUT.md) para repasar los conceptos minimos de POO que se evaluan.
2. Resolver los `TODO` de [Mention.scala](src/main/scala/lab2/textanalysis/Mention.scala).
3. Usar [EJERCICIOS.md](EJERCICIOS.md) como guia de resolucion si te bloqueas.
4. Ejecutar los tests hasta que pasen.
5. Comparar contra [MentionSolution.scala](solutions/MentionSolution.scala) solo despues de intentar resolverlo.

## Comandos

Compilar el proyecto:

```bash
sbt compile
```

Ejecutar la suite completa:

```bash
sbt test
```

Ejecutar solo la compilacion de tests:

```bash
sbt Test/compile
```

Ejecutar el programa principal, una vez resueltos los `TODO`:

```bash
sbt "runMain lab2.textanalysis.MainExamen"
```

## Que evalua la suite

- Que `UserMention` y `HashtagMention` implementen correctamente `mentionType`.
- Que `describe` se herede desde `Mention` y use despacho dinamico.
- Que `ParityFilter` acepte menciones con longitud par y rechace longitud impar.
- Que `MentionAnalyzer.filterValid` dependa del contrato `MentionFilter`, no de `ParityFilter` en particular.
- Que `MentionAnalyzer.descriptions` funcione con nuevos subtipos de `Mention`.
- Que `MentionAnalyzer.countByType` produzca un `Map[String, Int]`.
- Que el flujo completo del simulacro conserve `#scala`, `#poo` y `@ada`.

## Archivos de estudio

- [GUT.md](GUT.md): guia teorica compacta sobre herencia, traits, polimorfismo, encapsulacion y colecciones.
- [EJERCICIOS.md](EJERCICIOS.md): guia practica de resolucion paso a paso.
- [solutions/MentionSolution.scala](solutions/MentionSolution.scala): solucion completa de referencia.

## Referencias oficiales de Scala

- Scala 3 Book, herramientas de modelado de dominio: https://docs.scala-lang.org/scala3/book/domain-modeling-tools.html
- Scala 3 Book, modelado orientado a objetos: https://docs.scala-lang.org/scala3/book/domain-modeling-oop.html
- Scala Tour, traits: https://docs.scala-lang.org/tour/traits.html
- Scala 3 Book, metodos de colecciones: https://docs.scala-lang.org/scala3/book/collections-methods.html
- Scala 3 Book, tipos de colecciones y `Map`: https://docs.scala-lang.org/scala3/book/collections-classes.html

# Guia de Ejercicios

Este documento acompana los `TODO` de `src/main/scala/lab2/textanalysis/Mention.scala`. La idea es que puedas resolver el laboratorio de forma incremental: implementas una parte, corres los tests y observas que cambia.

## Antes de empezar

No modifiques las firmas publicas. Los tests esperan exactamente estos nombres y tipos:

```scala
def mentionType: String
def isValid(m: Mention): Boolean
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention]
def descriptions(mentions: List[Mention]): List[String]
def countByType(mentions: List[Mention]): Map[String, Int]
```

Puedes cambiar los cuerpos marcados con `???`, pero conserva paquetes, clases, objetos y nombres de metodos.

## Ejercicio 1: clases concretas de la jerarquia

Objetivo: practicar herencia, clases abstractas y despacho dinamico.

Archivo: `src/main/scala/lab2/textanalysis/Mention.scala`.

Debes completar:

```scala
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = ???
}

final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = ???
}
```

Razonamiento:

- `Mention` declara `def mentionType: String`, pero no sabe que valor devolver.
- Cada subtipo concreto debe implementar ese metodo.
- `describe` ya esta implementado en la clase base y llama a `mentionType`.
- Por eso no necesitas reescribir `describe` en las clases hijas.

Solucion esperada:

```scala
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
}

final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = "Hashtag"
}
```

Tests relacionados:

- `UserMention define su tipo y hereda describe`
- `HashtagMention define su tipo y hereda describe`

## Ejercicio 2: heuristica de filtrado

Objetivo: practicar traits como contratos e implementaciones intercambiables.

Debes completar:

```scala
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean = ???
}
```

Razonamiento:

- `MentionFilter` exige un metodo `isValid`.
- `ParityFilter` valida por paridad de longitud.
- Una mencion es valida si `m.text.length` es par.
- En Scala, el operador modulo `%` devuelve el resto de la division.

Solucion esperada:

```scala
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}
```

Ejemplos:

```text
"@martin" -> longitud 7 -> invalida
"#scala"  -> longitud 6 -> valida
"#poo"    -> longitud 4 -> valida
"@ada"    -> longitud 4 -> valida
```

Test relacionado:

- `ParityFilter acepta menciones con longitud par y rechaza longitud impar`

## Ejercicio 3: filtrar usando abstracciones

Objetivo: evitar acoplar el analizador a un filtro concreto.

Debes completar:

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  ???
```

Razonamiento:

- La funcion recibe cualquier `MentionFilter`.
- Por lo tanto, no debe mencionar directamente a `ParityFilter`.
- `List.filter` recibe una funcion que devuelve `Boolean`.
- `filter.isValid` ya cumple ese contrato.

Solucion esperada:

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(filter.isValid)
```

Test relacionado:

- `MentionAnalyzer.filterValid usa el filtro recibido`

Ese test crea un filtro distinto a `ParityFilter`. Si tu codigo usa directamente `ParityFilter`, el test falla. Esa es una verificacion importante de extensibilidad.

## Ejercicio 4: obtener descripciones con polimorfismo

Objetivo: procesar una lista heterogenea sin preguntar por tipos concretos.

Debes completar:

```scala
def descriptions(mentions: List[Mention]): List[String] =
  ???
```

Razonamiento:

- Cada elemento de la lista es visto como `Mention`.
- Toda `Mention` sabe responder a `describe`.
- El resultado debe ser una lista de strings.
- No debes usar `if`, `match`, `isInstanceOf` ni `asInstanceOf`.

Solucion esperada:

```scala
def descriptions(mentions: List[Mention]): List[String] =
  mentions.map(_.describe)
```

Test relacionado:

- `MentionAnalyzer.descriptions procesa menciones polimorficamente`

Ese test agrega una clase `UrlMention` dentro de la prueba. Si tu solucion es realmente polimorfica, funciona sin cambios.

## Ejercicio 5: estadisticas por tipo

Objetivo: usar colecciones de Scala para producir un conteo agrupado.

Debes completar:

```scala
def countByType(mentions: List[Mention]): Map[String, Int] =
  ???
```

Razonamiento:

1. Agrupar menciones por `mentionType`.
2. Calcular el tamano de cada grupo.
3. Devolver un `Map[String, Int]`.

Solucion esperada:

```scala
def countByType(mentions: List[Mention]): Map[String, Int] =
  mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

Lectura del tipo:

```text
List[Mention]
  -> groupBy(_.mentionType)
  -> Map[String, List[Mention]]
  -> mapValues(_.size)
  -> Map[String, Int]
```

Test relacionado:

- `MentionAnalyzer.countByType cuenta menciones por tipo`

## Flujo completo esperado

Entrada:

```scala
val mentions = List(
  new UserMention("@martin"),
  new HashtagMention("#scala"),
  new HashtagMention("#poo"),
  new UserMention("@ada")
)
```

Despues de aplicar `ParityFilter` quedan:

```text
#scala
#poo
@ada
```

Descripciones esperadas:

```text
[Hashtag] #scala
[Hashtag] #poo
[Usuario] @ada
```

Conteo esperado:

```scala
Map(
  "Hashtag" -> 2,
  "Usuario" -> 1
)
```

## Estrategia recomendada de resolucion

1. Implementa solo `UserMention` y `HashtagMention`.
2. Ejecuta `sbt test` y observa que tests pasan y cuales siguen fallando.
3. Implementa `ParityFilter`.
4. Ejecuta nuevamente los tests.
5. Implementa `filterValid`, luego `descriptions`, luego `countByType`.
6. Cuando todo pase, compara con `solutions/MentionSolution.scala`.

## Errores comunes

- Devolver `"usuario"` en lugar de `"Usuario"`.
- Reimplementar `describe` innecesariamente en cada clase hija.
- Escribir `mentions.filter(ParityFilter.isValid)` dentro de `filterValid` e ignorar el filtro recibido.
- Usar `match` para distinguir `UserMention` de `HashtagMention`.
- Olvidar `.toMap` despues de `view.mapValues`.
- Cambiar nombres de clases u objetos y romper los tests.

## Extension sugerida

Cuando termines, intenta agregar una nueva clase:

```scala
final class UrlMention(text: String) extends Mention(text) {
  override def mentionType: String = "URL"
}
```

Luego prueba que `MentionAnalyzer.descriptions` y `MentionAnalyzer.countByType` funcionen sin modificarlos. Esa es la prueba practica de que el diseno es extensible.

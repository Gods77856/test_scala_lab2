# GUT - Guia Util de Teoria

Esta guia resume las ideas que necesitas aplicar para resolver el laboratorio y reconocer el tipo de decisiones que suelen aparecer en parciales de POO.

## 1. El objetivo pedagogico

El punto no es solamente que el codigo funcione. El objetivo es que el modelo exprese bien el dominio:

- Una mencion sabe cual es su texto.
- Cada subtipo de mencion sabe cual es su tipo.
- Un filtro sabe decidir si una mencion es valida.
- El analizador coordina objetos y colecciones sin conocer detalles internos innecesarios.

En POO, los datos y el comportamiento relacionado tienden a vivir juntos. Si una entidad debe "describirse", esa responsabilidad debe estar en la entidad o en su jerarquia, no dispersa en condicionales externos.

## 2. Herencia y jerarquias de tipos

La herencia permite representar una relacion conceptual del tipo "A es un B". En este laboratorio:

```scala
final class UserMention(text: String) extends Mention(text)
```

se lee como: una `UserMention` es una `Mention`.

`Mention` es abstracta porque define una idea comun, pero incompleta. Toda mencion tiene `text` y puede describirse, pero el valor de `mentionType` depende del subtipo concreto.

La misma idea aparece en otros dominios:

- `Person`, `Place` y `Organization` podrian extender `NamedEntity`.
- `University` podria extender `Organization`.
- Un feed `LocalhostFeed` podria extender un contrato base de feeds.

La pregunta de diseno es: "este nuevo concepto pertenece a la misma familia y debe poder usarse donde se espera el tipo base?". Si la respuesta es si, una jerarquia puede ser razonable.

## 3. Polimorfismo: la regla de oro

El polimorfismo permite operar de forma uniforme sobre objetos distintos:

```scala
val mentions: List[Mention] = List(
  new UserMention("@ada"),
  new HashtagMention("#scala")
)

mentions.map(_.describe)
```

La lista tiene elementos de distintos subtipos, pero el codigo solo necesita saber que todos son `Mention`.

La catedra suele ser estricta con esta regla:

```scala
// Mal cuando el polimorfismo alcanza.
if (m.isInstanceOf[UserMention]) "[Usuario] ..."
else "[Hashtag] ..."
```

```scala
// Bien: se envia un mensaje al objeto.
m.describe
```

El objeto concreto decide como responder a traves de su implementacion de `mentionType`. Si manana aparece `UrlMention`, el codigo que llama a `describe` no necesita cambiar.

## 4. Encapsulacion y responsabilidades

Encapsular significa ubicar cada decision en el lugar que corresponde:

- `Mention` concentra comportamiento comun de las menciones.
- `UserMention` y `HashtagMention` definen solo lo especifico de cada subtipo.
- `MentionFilter` define el contrato de validacion.
- `ParityFilter` implementa una heuristica concreta.
- `MentionAnalyzer` procesa colecciones y coordina objetos.

Evita que una clase haga todo. Tambien evita que el analizador conozca detalles de cada subtipo si puede operar sobre `Mention`.

Una senal de mal diseno es que cada nuevo subtipo obligue a editar muchos `if` o `match` distribuidos por el sistema.

## 5. Traits como contratos extensibles

Un `trait` define operaciones que otros objetos o clases deben ofrecer:

```scala
trait MentionFilter {
  def isValid(m: Mention): Boolean
}
```

El analizador puede depender de `MentionFilter` y no de un filtro puntual. Eso permite reemplazar comportamientos:

```scala
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}
```

Si aparece un `UpperCaseFilter`, un `MinimumLengthFilter` o un filtro de articulos, se agrega otra implementacion del trait. No hace falta reescribir `MentionAnalyzer.filterValid`.

Esta forma de diseno corresponde al principio de depender de abstracciones: el cliente del filtro solo necesita saber que existe `isValid`.

## 6. Objetos singleton

En Scala, `object` define un singleton: existe una unica instancia. Es adecuado para filtros sin estado mutable:

```scala
object ParityFilter extends MentionFilter
```

Si el filtro necesitara configuracion, por ejemplo una longitud minima configurable, podria convenir una clase:

```scala
final class MinimumLengthFilter(minLength: Int) extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length >= minLength
}
```

## 7. Colecciones idiomaticas en Scala

Scala combina muy bien POO con operaciones funcionales sobre colecciones.

`filter` conserva elementos:

```scala
mentions.filter(filter.isValid)
```

`map` transforma elementos:

```scala
mentions.map(_.describe)
```

`foreach` ejecuta una accion por cada elemento, por ejemplo imprimir:

```scala
mentions.foreach(m => println(m.describe))
```

`groupBy` agrupa por una clave:

```scala
mentions.groupBy(_.mentionType)
```

El resultado de `groupBy(_.mentionType)` tiene tipo conceptual `Map[String, List[Mention]]`. Para convertirlo en conteos:

```scala
mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

El resultado final es `Map[String, Int]`.

## 8. Checklist mental para examenes

Antes de entregar, revisa:

- No preguntaste por clases concretas con `isInstanceOf`, `asInstanceOf` o `getClass`.
- No usaste `if` o `match` para decidir como tratar cada subtipo.
- Las firmas pedidas se conservan exactamente.
- El comportamiento especifico esta en la clase u objeto especifico.
- El codigo cliente depende de tipos abstractos cuando corresponde.
- Agregar un nuevo subtipo no obliga a reescribir el procesamiento general.
- Agregar una nueva heuristica implica implementar el trait, no modificar toda la arquitectura.

## 9. Lectura de los tests como especificacion

Los tests no son solo verificacion: tambien son una forma precisa de leer el enunciado.

Ejemplo:

```scala
mention.mentionType shouldBe "Usuario"
```

Esto fija el valor exacto esperado. Si devuelves `"User"` o `"usuario"`, el concepto puede estar bien, pero la implementacion no satisface la especificacion del laboratorio.

Cuando un test crea un subtipo nuevo dentro de la prueba, como `UrlMention`, esta verificando extensibilidad real: el analizador debe funcionar con un subtipo que no existia cuando escribiste el codigo principal.

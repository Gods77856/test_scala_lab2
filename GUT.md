# Snippets y Templates Listos para Usar

Este archivo es una biblioteca de patrones para copiar, pegar y adaptar. En cada
snippet, cambia solamente los nombres marcados con `CAMBIAR AQUI` y conserva las
firmas que pida el enunciado o el test.

Regla central del Lab 2: si tenes una `List[ClaseBase]`, no preguntes por la
clase concreta con `isInstanceOf`, `asInstanceOf`, `getClass` o `match`. Envia
mensajes polimorficos: `_.describe`, `_.entityType`, `filter.isValid`, etc.

## 1. Jerarquia de Clases (Template)

**Usalo cuando pidan:** modelar entidades, publicaciones, menciones, usuarios,
items, productos, tecnologias o cualquier familia donde varios subtipos deban
usarse como una misma clase base.

### Template generico

```scala
// 1. CLASE BASE ABSTRACTA
abstract class BaseEntity(val text: String) { // CAMBIAR AQUI: BaseEntity y text
  def entityType: String                      // CAMBIAR AQUI: nombre del metodo

  // Comportamiento comun: usa despacho dinamico.
  def describe: String = s"[$entityType] $text"
}

// 2. CLASE CONCRETA
final class SpecificEntity(text: String) extends BaseEntity(text) { // CAMBIAR AQUI
  override def entityType: String = "Specific"                      // CAMBIAR AQUI
}
```

### Aplicado al laboratorio

```scala
abstract class Mention(val text: String) {
  def mentionType: String

  def describe: String = s"[$mentionType] $text"
}

final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
}

final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = "Hashtag"
}
```

### Como adaptar en parcial

- Cambia `Mention` por la clase base que pida la consigna.
- Cambia `text` por el atributo comun que deben compartir los subtipos.
- Cambia `mentionType` por el metodo abstracto que diferencie subtipos.
- Devuelve el `String` exacto esperado por los tests, respetando mayusculas.
- No reimplementes `describe` en cada subclase si la clase base ya puede hacerlo.

## 2. Contratos y Filtros (Traits + Objects) (Template)

**Usalo cuando pidan:** heuristicas, reglas de validacion, filtros
intercambiables, analizadores configurables o condiciones que puedan cambiar.

### Template generico

```scala
// 1. EL CONTRATO
trait EntityFilter { // CAMBIAR AQUI: nombre del trait
  def isValid(e: BaseEntity): Boolean // CAMBIAR AQUI: tipo y nombre del metodo
}

// 2. UNA IMPLEMENTACION SIN ESTADO
object SpecificFilter extends EntityFilter { // CAMBIAR AQUI: nombre del filtro
  override def isValid(e: BaseEntity): Boolean = {
    // CAMBIAR AQUI: logica de validacion.
    // Ejemplos:
    // e.text.startsWith("#")
    // e.text.length % 2 == 0
    // e.text.contains("Scala")
    ???
  }
}
```

### Aplicado al laboratorio

```scala
trait MentionFilter {
  def isValid(m: Mention): Boolean
}

object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}
```

### Variantes copiables

```scala
object HashtagOnlyFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.startsWith("#")
}
```

```scala
final class MinimumLengthFilter(minLength: Int) extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length >= minLength
}
```

### Como adaptar en parcial

- Usa `object` si el filtro no necesita datos configurables.
- Usa `final class` si el filtro necesita parametros, como `minLength`.
- El analizador debe recibir el trait, no una implementacion concreta.
- Dentro del filtro usa datos publicos de la clase base o metodos polimorficos.

## 3. Transformacion Polimorfica (Map) (Template)

**Usalo cuando pidan:** extraer descripciones, nombres, tipos, formatos,
resumenes o convertir `List[Entidad]` en `List[String]` u otra lista de igual
cantidad de elementos.

### Template generico

```scala
def getDescriptions(entities: List[BaseEntity]): List[String] = {
  // Envia el mismo mensaje a todos. Cada objeto sabe como responder.
  entities.map(_.describe) // CAMBIAR AQUI: describe por el metodo pedido
}
```

### Aplicado al laboratorio

```scala
def descriptions(mentions: List[Mention]): List[String] =
  mentions.map(_.describe)
```

### Variantes copiables

```scala
def types(mentions: List[Mention]): List[String] =
  mentions.map(_.mentionType)
```

```scala
def rawTexts(mentions: List[Mention]): List[String] =
  mentions.map(_.text)
```

### Como adaptar en parcial

- Usa `map` cuando entra una lista y sale otra lista con la misma cantidad.
- Evita `if` o `match` para armar strings segun el subtipo.
- Si el formato depende del subtipo, movelo a un metodo de la clase base y
  sobrescribilo o alimentalo desde un metodo abstracto.

## 4. Filtrado Polimorfico (Filter) (Template)

**Usalo cuando pidan:** conservar solo elementos validos, aplicar reglas de
negocio, descartar casos o procesar una lista usando un trait.

### Template generico

```scala
def filterValid(entities: List[BaseEntity], filter: EntityFilter): List[BaseEntity] = {
  // Delega la validacion al contrato recibido.
  entities.filter(filter.isValid) // CAMBIAR AQUI: isValid por el metodo del trait
}
```

### Aplicado al laboratorio

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(filter.isValid)
```

### Variante con condicion directa

```scala
def onlyHashtags(mentions: List[Mention]): List[Mention] =
  mentions.filter(_.text.startsWith("#"))
```

### Como adaptar en parcial

- Usa `filter` cuando la salida sea una lista con menos o igual cantidad.
- Si la consigna recibe un filtro por parametro, usa ese parametro.
- No escribas `mentions.filter(ParityFilter.isValid)` si la firma recibe
  `filter: MentionFilter`; eso rompe la extensibilidad.

## 5. Estadisticas: Agrupar y Contar (Template)

**Usalo cuando pidan:** devolver `Map[String, Int]`, `Map[Tipo, Int]`, conteos,
estadisticas por tipo, cantidades por categoria o frecuencia de apariciones.

### Template generico

```scala
def countByType(entities: List[BaseEntity]): Map[String, Int] = {
  entities
    .groupBy(_.entityType) // CAMBIAR AQUI: propiedad usada como clave
    .view
    .mapValues(_.size)
    .toMap
}
```

### Aplicado al laboratorio

```scala
def countByType(mentions: List[Mention]): Map[String, Int] =
  mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

### Lectura del tipo paso a paso

```text
List[Mention]
  -> groupBy(_.mentionType)
  -> Map[String, List[Mention]]
  -> view.mapValues(_.size)
  -> MapView[String, Int]
  -> toMap
  -> Map[String, Int]
```

### Variantes copiables

Contar por texto exacto:

```scala
def countByText(mentions: List[Mention]): Map[String, Int] =
  mentions.groupBy(_.text).view.mapValues(_.size).toMap
```

Contar despues de filtrar:

```scala
def countValidByType(
    mentions: List[Mention],
    filter: MentionFilter
): Map[String, Int] =
  mentions
    .filter(filter.isValid)
    .groupBy(_.mentionType)
    .view
    .mapValues(_.size)
    .toMap
```

### Como adaptar en parcial

- La clave del `groupBy` debe coincidir con lo que pida el enunciado.
- Si la firma devuelve `Map[String, Int]`, la clave debe ser `String`.
- Si usas `.view.mapValues`, agrega `.toMap` al final.
- El orden de impresion de un `Map` no forma parte del contrato.

## Checklist rapido antes de entregar

- Las firmas publicas coinciden exactamente con la consigna.
- No preguntaste por subtipos con `isInstanceOf`, `asInstanceOf`, `getClass` o
  `match` cuando alcanzaba con polimorfismo.
- Cada subclase implementa solo lo especifico.
- El comportamiento comun vive en la clase base.
- Los filtros implementan el trait pedido.
- Las funciones generales reciben abstracciones (`Mention`, `MentionFilter`) y
  no clases concretas innecesarias.
- Los valores esperados por tests respetan mayusculas, espacios y acentos si los
  hubiera en el enunciado.

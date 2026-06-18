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

### Jerarquia exacta de la consigna Lab 2

Usa esta version cuando el parcial vuelva al dominio real de entidades
nombradas (`NamedEntity`) en vez del mini-ejemplo de menciones:

```scala
abstract class NamedEntity(val text: String) {
  def entityType: String

  def describe: String = s"[$entityType] $text"
}

class Person(text: String) extends NamedEntity(text) {
  override def entityType: String = "Person"
}

class Organization(text: String) extends NamedEntity(text) {
  override def entityType: String = "Organization"
}

class University(text: String) extends Organization(text) {
  override def entityType: String = "University"
}

class Place(text: String) extends NamedEntity(text) {
  override def entityType: String = "Place"
}

class Technology(text: String) extends NamedEntity(text) {
  override def entityType: String = "Technology"
}

class ProgrammingLanguage(text: String) extends Technology(text) {
  override def entityType: String = "ProgrammingLanguage"
}
```

La idea importante: `University` es una `Organization`, y
`ProgrammingLanguage` es una `Technology`. Por eso heredan de clases
intermedias y redefinen `entityType`.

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

## 6. Carga de Diccionarios (Template)

**Usalo cuando pidan:** completar `Dictionary.scala`, leer archivos
`data/*.txt`, convertir cada linea en una entidad o unir todos los diccionarios.

En la consigna real, un diccionario es un archivo de texto plano donde cada
linea contiene una entidad conocida. Ejemplos:

```text
data/people.txt          -> Person
data/universities.txt    -> University
data/languages.txt       -> ProgrammingLanguage
data/organizations.txt   -> Organization
data/places.txt          -> Place
```

### Constructor desde `entityType`

```scala
private def createEntity(text: String, entityType: String): NamedEntity =
  entityType match {
    case "Person"              => new Person(text)
    case "University"          => new University(text)
    case "ProgrammingLanguage" => new ProgrammingLanguage(text)
    case "Organization"        => new Organization(text)
    case "Place"               => new Place(text)
    case other                 => throw new IllegalArgumentException(s"Tipo desconocido: $other")
  }
```

Este `match` es aceptable porque esta en el borde del sistema: transforma datos
externos (`String` leidos de archivos) en objetos del dominio. Lo que se evita
en POO es hacer `match` sobre subclases ya construidas cuando alcanza con
polimorfismo.

### Leer un archivo con `scala.io.Source`

```scala
import scala.io.Source

object Dictionary {
  private def createEntity(text: String, entityType: String): NamedEntity =
    entityType match {
      case "Person"              => new Person(text)
      case "University"          => new University(text)
      case "ProgrammingLanguage" => new ProgrammingLanguage(text)
      case "Organization"        => new Organization(text)
      case "Place"               => new Place(text)
      case other                 => throw new IllegalArgumentException(s"Tipo desconocido: $other")
    }

  def loadFromFile(filePath: String, entityType: String): List[NamedEntity] = {
    val source = Source.fromFile(filePath)
    try {
      source
        .getLines()
        .map(_.trim)
        .filter(_.nonEmpty)
        .map(line => createEntity(line, entityType))
        .toList
    } finally {
      source.close()
    }
  }

  def loadAll(): List[NamedEntity] =
    loadFromFile("data/people.txt", "Person") ++
      loadFromFile("data/universities.txt", "University") ++
      loadFromFile("data/languages.txt", "ProgrammingLanguage") ++
      loadFromFile("data/organizations.txt", "Organization") ++
      loadFromFile("data/places.txt", "Place")
}
```

### Si el esqueleto trae `FileIO`

Si `FileIO.scala` ya provee una funcion para leer lineas, usa esa funcion y
reemplaza solo la parte de `Source`:

```scala
def loadFromFile(filePath: String, entityType: String): List[NamedEntity] =
  FileIO
    .readLines(filePath) // CAMBIAR AQUI: nombre exacto que provea FileIO
    .map(_.trim)
    .filter(_.nonEmpty)
    .map(line => createEntity(line, entityType))
```

## 7. Deteccion de Entidades (Template)

**Usalo cuando pidan:** completar `Analyzer.detectEntities(text, dictionary)`.

Recorre el diccionario y conserva las entidades que reconocen el texto. Si una
entidad aparece mas de una vez, debe retornarse una sola vez. Como el
diccionario ya tiene una instancia por entidad, alcanza con `filter`. La politica
de busqueda vive en `matches`, no en el analizador.

```scala
object Analyzer {
  def detectEntities(
      text: String,
      dictionary: List[NamedEntity]
  ): List[NamedEntity] =
    dictionary.filter(_.matches(text))
}
```

La implementacion segura de `matches`, incluyendo fronteras, case sensitivity y
entidades como `C++`, esta en el [Snippet 11](#11-matching-polimorfico-y-seguro-template).

### Variante legacy: substring uniforme

Usala solo si un esqueleto viejo **no tiene `matches`** y el enunciado pide
explicitamente substring case-insensitive. Produce falsos positivos como `Java`
dentro de `JavaScript`, por lo que no sirve para el parcial 2026:

```scala
def detectEntities(
    text: String,
    dictionary: List[NamedEntity]
): List[NamedEntity] = {
  val normalizedText = text.toLowerCase

  dictionary.filter(entity =>
    normalizedText.contains(entity.text.toLowerCase)
  )
}
```

### Deteccion y conteo juntos

```scala
def detectInManyTexts(
    texts: List[String],
    dictionary: List[NamedEntity]
): List[NamedEntity] =
  texts.flatMap(text => detectEntities(text, dictionary))
```

Usa `flatMap` cuando cada elemento de la lista produce otra lista y queres
aplanar todo en una sola `List[NamedEntity]`.

## 8. Formateo de Salida (Template)

**Usalo cuando pidan:** completar `Formatters.scala`, devolver bloques de texto,
mostrar entidades detectadas o imprimir estadisticas ordenadas.

### Resultado NER por post

```scala
object Formatters {
  def formatNERResult(
      postTitle: String,
      entities: List[NamedEntity]
  ): String = {
    val header = "Post: \"" + postTitle + "\""

    if (entities.isEmpty) {
      s"$header\nEntidades detectadas:\n  (sin entidades detectadas)"
    } else {
      val entityLines = entities.map(entity => s"  ${entity.describe}")

      (header :: "Entidades detectadas:" :: entityLines).mkString("\n")
    }
  }
}
```

Este `if` no rompe la regla de polimorfismo: pregunta si la lista esta vacia,
no pregunta de que subclase es cada entidad.

### Estadisticas ordenadas de mayor a menor

```scala
def formatEntityStats(counts: Map[String, Int]): String = {
  val lines = counts
    .toList
    .sortBy { case (_, count) => -count }
    .map { case (entityType, count) => s"$entityType: $count" }

  ("=== Estadisticas de entidades ===" :: lines).mkString("\n")
}
```

Si hay empate y el test exige orden estable, agrega un segundo criterio:

```scala
.sortBy { case (entityType, count) => (-count, entityType) }
```

## 9. Flujo Completo (Template)

**Usalo cuando pidan:** completar `Main.scala` o integrar carga, descarga,
deteccion, formato y estadisticas globales.

La forma mental del flujo completo es:

```text
diccionario
  -> posts / titulos
  -> entidades detectadas por titulo
  -> imprimir resultado de cada titulo
  -> juntar todas las entidades
  -> contar por tipo
  -> imprimir estadisticas
```

Template adaptable:

```scala
object Main {
  def main(args: Array[String]): Unit = {
    val dictionary = Dictionary.loadAll()
    println(s"Diccionario cargado: ${dictionary.size} entidades.")

    val feedUrl = "https://www.reddit.com/r/scala/.json?count=10"
    println()
    println("Descargando posts de:")
    println(feedUrl)
    println()

    val posts = FileIO.fetchPosts(feedUrl)        // CAMBIAR AQUI: nombre real
    val titles = FileIO.extractTitles(posts)      // CAMBIAR AQUI: nombre real

    val allDetected = titles.flatMap { title =>
      val detected = Analyzer.detectEntities(title, dictionary)
      println(Formatters.formatNERResult(title, detected))
      println()
      detected
    }

    val counts = Analyzer.countByType(allDetected)
    println(Formatters.formatEntityStats(counts))
  }
}
```

Si `FileIO` ya devuelve directamente `List[String]` con titulos, elimina el paso
intermedio y usa esa lista como `titles`.

## 10. Estadisticas Jerarquicas (Template)

**Usalo cuando pidan:** el punto estrella. La idea es que los tipos padre
incluyan el total propio mas el de sus subtipos:

```text
Technology: 8
  ProgrammingLanguage: 8

Organization: 5
  University: 2
  (Organization directa): 3
```

### Opcion recomendada: comportamiento polimorfico

Si el esqueleto permite agregar un metodo a la clase base, modela la jerarquia
como comportamiento de cada entidad:

```scala
abstract class NamedEntity(val text: String) {
  def entityType: String
  def describe: String = s"[$entityType] $text"

  def hierarchyTypes: List[String] = List(entityType)
}

class Organization(text: String) extends NamedEntity(text) {
  override def entityType: String = "Organization"
  override def hierarchyTypes: List[String] = List("Organization")
}

class University(text: String) extends Organization(text) {
  override def entityType: String = "University"
  override def hierarchyTypes: List[String] = List("Organization", "University")
}

class Technology(text: String) extends NamedEntity(text) {
  override def entityType: String = "Technology"
  override def hierarchyTypes: List[String] = List("Technology")
}

class ProgrammingLanguage(text: String) extends Technology(text) {
  override def entityType: String = "ProgrammingLanguage"
  override def hierarchyTypes: List[String] =
    List("Technology", "ProgrammingLanguage")
}
```

Luego contar por todos los tipos de la ruta:

```scala
def countByHierarchy(entities: List[NamedEntity]): Map[String, Int] =
  entities
    .flatMap(_.hierarchyTypes)
    .groupBy(identity)
    .view
    .mapValues(_.size)
    .toMap
```

### Contar directos y acumulados por separado

```scala
def directCounts(entities: List[NamedEntity]): Map[String, Int] =
  entities.groupBy(_.entityType).view.mapValues(_.size).toMap

def accumulatedCounts(entities: List[NamedEntity]): Map[String, Int] =
  entities.flatMap(_.hierarchyTypes).groupBy(identity).view.mapValues(_.size).toMap

def directOrganizationCount(entities: List[NamedEntity]): Int =
  directCounts(entities).getOrElse("Organization", 0)
```

### Si no podes modificar `NamedEntity`

Usa un helper centralizado como plan B. No es tan elegante como el metodo
polimorfico, pero mantiene el conocimiento jerarquico en un solo lugar:

```scala
def hierarchyTypes(entity: NamedEntity): List[String] =
  entity match {
    case _: University          => List("Organization", "University")
    case _: ProgrammingLanguage => List("Technology", "ProgrammingLanguage")
    case _                      => List(entity.entityType)
  }

def countByHierarchy(entities: List[NamedEntity]): Map[String, Int] =
  entities
    .flatMap(hierarchyTypes)
    .groupBy(identity)
    .view
    .mapValues(_.size)
    .toMap
```

Defensa: este `match` existe porque el esqueleto no dejo expresar la jerarquia
como metodo polimorfico. Si podes elegir, preferi la version con
`hierarchyTypes` dentro de las clases.

## 11. Matching Polimorfico y Seguro (Template)

**Usalo cuando pidan:** evitar falsos positivos, variar sensibilidad a
mayusculas por subtipo, reconocer entidades con espacios o simbolos y delegar
la busqueda a cada entidad.

No uses `\b` como solucion general: falla con entidades que terminan en
simbolos, por ejemplo `C++`. Si la consigna dice que no puede haber letras o
digitos adyacentes, expresa exactamente esa frontera:

```scala
import java.util.regex.Pattern

abstract class NamedEntity(val text: String) {
  def entityType: String

  protected final def boundedPattern(caseInsensitive: Boolean): Pattern = {
    val source =
      s"(?<![\\p{L}\\p{N}])${Pattern.quote(text)}(?![\\p{L}\\p{N}])"
    val flags =
      if (caseInsensitive) Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
      else 0
    Pattern.compile(source, flags)
  }

  def matches(targetText: String): Boolean =
    boundedPattern(caseInsensitive = true).matcher(targetText).find()
}
```

Overrides copiables:

```scala
class Technology(text: String) extends NamedEntity(text) {
  override def entityType: String = "Technology"
  override def matches(targetText: String): Boolean =
    boundedPattern(caseInsensitive = false).matcher(targetText).find()
}

class Person(text: String) extends NamedEntity(text) {
  override def entityType: String = "Person"
  override def matches(targetText: String): Boolean = targetText.contains(text)
}
```

`Pattern.quote` es obligatorio cuando `text` viene de un diccionario: impide
que `+`, `.`, `(` u otros metacaracteres cambien el significado de la regex.

El analizador solo coordina y aprovecha despacho dinamico:

```scala
def detectEntities(
    text: String,
    dictionary: List[NamedEntity]
): List[NamedEntity] =
  dictionary.filter(_.matches(text))
```

## 12. Propiedad Heredable y Filtro Compuesto (Template)

**Usalo cuando pidan:** un valor por defecto en la jerarquia, excepciones por
clase y deteccion que combine matching con una regla de negocio.

```scala
abstract class NamedEntity(val text: String) {
  def entityType: String
  def matches(targetText: String): Boolean = ???
  def isRelevant: Boolean = true
}

class Organization(text: String) extends NamedEntity(text) {
  override def entityType: String = "Organization"
  override def isRelevant: Boolean = false
}

class University(text: String) extends Organization(text) {
  override def entityType: String = "University"
  override def isRelevant: Boolean = true
}

def detectRelevant(
    text: String,
    dictionary: List[NamedEntity]
): List[NamedEntity] =
  dictionary.filter(entity => entity.isRelevant && entity.matches(text))
```

Conserva `detectEntities`: dos consumidores pueden necesitar universos
distintos. El orden `isRelevant && matches` evita buscar texto cuando la entidad
ya fue descartada.

## 13. Nueva Rama de Jerarquia e Integracion (Template)

**Usalo cuando pidan:** agregar una clase abstracta intermedia y una clase hoja.

```scala
abstract class Event(text: String) extends NamedEntity(text)

class Conference(text: String) extends Event(text) {
  override def entityType: String = "Conference"
}
```

Checklist de integracion de cualquier subtipo nuevo:

1. Definir la clase y solo los overrides pedidos.
2. Agregar el caso a la factory de `Dictionary`.
3. Crear o actualizar el archivo de datos.
4. Agregar la carga a `loadAll`.
5. Probar que los metodos heredados tengan el comportamiento correcto.

## 14. Formato Agrupado con Doble Orden (Template)

**Usalo cuando pidan:** agrupar por tipo, contar, ordenar grupos y ordenar
elementos dentro de cada grupo.

```scala
def formatGroupedNERResult(
    postTitle: String,
    entities: List[NamedEntity]
): String = {
  val header = s"""Post: "$postTitle"\nEntidades detectadas:"""
  val body =
    if (entities.isEmpty) "  (sin entidades detectadas)"
    else {
      entities
        .groupBy(_.entityType)
        .toList
        .sortBy(_._1)
        .flatMap { case (entityType, group) =>
          val groupHeader = s"  $entityType (${group.size}):"
          val entityLines = group.sortBy(_.text).map(e => s"    ${e.text}")
          groupHeader :: entityLines
        }
        .mkString("\n")
    }

  s"$header\n$body"
}
```

La forma intermedia es:

```text
List[NamedEntity]
  -> Map[String, List[NamedEntity]]
  -> List[(String, List[NamedEntity])]
  -> List[String]
  -> String
```

## 15. Dos Flujos Simultaneos en Main (Template)

**Usalo cuando pidan:** mostrar datos filtrados pero calcular estadisticas sobre
todos los datos.

```scala
val allDetected = titles.flatMap { title =>
  val allEntities = Analyzer.detectEntities(title, dictionary)
  val visibleEntities = Analyzer.detectRelevant(title, dictionary)
  println(Formatters.formatGroupedNERResult(title, visibleEntities))
  allEntities
}

val counts = Analyzer.countByType(allDetected)
println(Formatters.formatEntityStats(counts))
```

El valor final del bloque de `flatMap` es deliberadamente `allEntities`. No
reutilices `visibleEntities` para las estadisticas si la consigna dice “todas”.

La solucion completa y el analisis de cada punto estan en
[PARCIAL_EVALUADO.md](PARCIAL_EVALUADO.md).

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
- Probaste entidades con metacaracteres (`C++`, `.NET`) y falsos prefijos
  (`Java` dentro de `JavaScript`).
- Si hay dos detectores, verificaste cual alimenta la pantalla y cual las
  estadisticas.
- Todo `Map` que se imprime con orden explicito se convirtio y ordeno antes.
- Una entidad nueva fue integrada tambien en `Dictionary` y `loadAll`.

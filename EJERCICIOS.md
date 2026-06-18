# Flujos de Resolucion para el Parcial

Usa este archivo como troubleshooting: identifica el sintoma del test o del
enunciado, salta al caso correspondiente y aplica la receta mecanica. Los
templates copiables estan en [GUT.md](GUT.md).

Los criterios que mas se repiten en Lab 2 son:

- **Modelado:** representar el dominio con clases, traits y objetos adecuados.
- **Polimorfismo:** operar sobre tipos base sin preguntar por subclases.
- **Encapsulacion:** ubicar cada responsabilidad en la clase u objeto correcto.
- **Colecciones:** usar `map`, `filter`, `groupBy` y `Map` de forma idiomatica.

## Caso 1: Agregar una nueva entidad

**Sintomas comunes:**

- El test dice `Not found: type X`, `Unresolved reference` o falta una clase.
- El enunciado pide agregar un nuevo tipo, por ejemplo `UrlMention`,
  `Technology`, `Publication`, `Organization` o `NamedEntity`.
- El test instancia `new X(...)` y espera que pueda usarse en una `List[Base]`.

**Receta:**

1. Ubica la clase base abstracta del modelo. En este laboratorio es `Mention`.
2. Verifica que atributo comun recibe el constructor. En `Mention`, es `text`.
3. Copia el [Snippet 1: Jerarquia de Clases](GUT.md#1-jerarquia-de-clases-template).
4. Crea la subclase con `extends ClaseBase(...)`.
5. Implementa los metodos abstractos con el valor exacto que pida el test.
6. Si la clase base ya tiene comportamiento comun, no lo dupliques.

**Aplicado a `Mention`:**

```scala
final class UrlMention(text: String) extends Mention(text) {
  override def mentionType: String = "URL"
}
```

**Respuestas esperadas del laboratorio base:**

```scala
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
}

final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = "Hashtag"
}
```

**Chequeo mental:**

- `new UserMention("@ada").describe` debe devolver `"[Usuario] @ada"`.
- Si agregas `UrlMention`, `MentionAnalyzer.descriptions` no deberia cambiar.

## Caso 2: Crear un nuevo filtro

**Sintomas comunes:**

- El enunciado pide "validar", "aceptar", "rechazar", "conservar",
  "descartar", "filtrar" o "aplicar una heuristica".
- El test espera un metodo con retorno `Boolean`.
- Hay un trait parecido a `MentionFilter`, `EntityFilter`, `Rule` o `Predicate`.

**Receta:**

1. Busca el trait que define el contrato. En este laboratorio es `MentionFilter`.
2. Copia el [Snippet 2: Contratos y Filtros](GUT.md#2-contratos-y-filtros-traits--objects-template).
3. Crea un `object` si la regla no tiene configuracion.
4. Crea una `final class` si la regla necesita parametros.
5. Implementa la condicion usando datos/metodos del tipo base.
6. No uses `isInstanceOf` ni `match` para decidir por clase concreta.

**Aplicado a `ParityFilter`:**

```scala
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}
```

**Otras reglas tipicas:**

```scala
object StartsWithHashFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.startsWith("#")
}
```

```scala
final class ContainsTextFilter(fragment: String) extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.contains(fragment)
}
```

**Chequeo mental:**

- `@ada` tiene longitud 4, entonces `ParityFilter.isValid(...)` debe ser `true`.
- `@martin` tiene longitud 7, entonces debe ser `false`.

## Caso 3: Generar reportes y conteos

**Sintomas comunes:**

- La firma devuelve `Map[String, Int]`, `Map[Tipo, Int]` o algo equivalente.
- El enunciado usa palabras como "cantidad", "conteo", "estadistica",
  "frecuencia", "por tipo", "por categoria" o "agrupar".
- El test compara contra `Map("A" -> 2, "B" -> 1)`.

**Receta:**

1. Identifica la lista de entrada.
2. Identifica la clave de agrupacion: tipo, categoria, nombre, texto, etc.
3. Copia el [Snippet 5: Estadisticas](GUT.md#5-estadisticas-agrupar-y-contar-template).
4. Cambia solo la expresion dentro de `groupBy`.
5. Deja `.view.mapValues(_.size).toMap` para obtener un `Map` materializado.

**Aplicado a `Mention`:**

```scala
def countByType(mentions: List[Mention]): Map[String, Int] =
  mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

**Entrada y salida esperada:**

```scala
val mentions = List[Mention](
  new HashtagMention("#scala"),
  new HashtagMention("#poo"),
  new UserMention("@ada")
)

MentionAnalyzer.countByType(mentions)
// Map("Hashtag" -> 2, "Usuario" -> 1)
```

**Errores comunes:**

- Olvidar `.toMap`.
- Agrupar por `_.text` cuando el test espera agrupar por `_.mentionType`.
- Construir el mapa a mano con casos fijos y perder extensibilidad.

## Caso 4: Procesamiento de listas heterogeneas

**Sintomas comunes:**

- Tenes una `List[ClaseBase]` con varios subtipos adentro.
- El enunciado pide obtener descripciones, nombres, formatos o textos.
- El test agrega una subclase nueva dentro de la prueba para comprobar
  extensibilidad.

**Receta para transformar:**

1. Si debe salir una lista con la misma cantidad de elementos, usa `map`.
2. Copia el [Snippet 3: Transformacion Polimorfica](GUT.md#3-transformacion-polimorfica-map-template).
3. Invoca un metodo definido en la clase base.
4. No preguntes por subclases.

**Aplicado a `descriptions`:**

```scala
def descriptions(mentions: List[Mention]): List[String] =
  mentions.map(_.describe)
```

**Receta para filtrar:**

1. Si debe salir una lista con menos o igual cantidad de elementos, usa `filter`.
2. Copia el [Snippet 4: Filtrado Polimorfico](GUT.md#4-filtrado-polimorfico-filter-template).
3. Si recibis un filtro por parametro, usalo.

**Aplicado a `filterValid`:**

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(filter.isValid)
```

**Chequeo mental:**

Este codigo debe funcionar aunque exista una clase nueva:

```scala
final class UrlMention(text: String) extends Mention(text) {
  override def mentionType: String = "URL"
}

val mentions = List[Mention](
  new UserMention("@ada"),
  new HashtagMention("#scala"),
  new UrlMention("https://scala-lang.org")
)

MentionAnalyzer.descriptions(mentions)
// List("[Usuario] @ada", "[Hashtag] #scala", "[URL] https://scala-lang.org")
```

## Caso 5: Leer tests como especificacion exacta

**Sintomas comunes:**

- Tu idea parece correcta, pero el test falla por un string o una firma.
- El error muestra una comparacion `expected` vs `actual`.
- Cambiaste un nombre "para que quede mas claro" y ahora no compila.

**Receta:**

1. Copia nombres de clases, objetos, metodos y parametros desde el test.
2. Copia strings esperados exactamente: mayusculas, espacios y acentos.
3. No cambies paquetes ni firmas publicas.
4. Si el test crea una implementacion alternativa, tu codigo debe depender del
   trait o clase base, no de una clase concreta.

**Firmas importantes de este laboratorio:**

```scala
def mentionType: String
def isValid(m: Mention): Boolean
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention]
def descriptions(mentions: List[Mention]): List[String]
def countByType(mentions: List[Mention]): Map[String, Int]
```

## Caso 6: Cargar diccionarios

**Sintomas comunes:**

- El parcial pide completar `Dictionary.scala`.
- Hay archivos `data/people.txt`, `data/universities.txt`, `data/languages.txt`,
  `data/organizations.txt` o `data/places.txt`.
- La firma se parece a `loadFromFile(filePath, entityType)` o `loadAll()`.

**Receta:**

1. Lee el archivo linea por linea.
2. Hace `trim` para sacar espacios sobrantes.
3. Filtra lineas vacias con `.filter(_.nonEmpty)`.
4. Convierte cada linea en la clase correcta segun `entityType`.
5. En `loadAll`, concatena todas las listas con `++`.

**Solucion base para adaptar:**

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
      source.getLines().map(_.trim).filter(_.nonEmpty)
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

**Defensa corta:**

El `match` aparece solo para convertir strings externos del archivo en objetos.
Una vez creados los objetos, el resto del sistema debe operar con polimorfismo.

## Caso 7: Detectar entidades en texto

**Sintomas comunes:**

- El parcial pide completar `Analyzer.detectEntities(text, dictionary)`.
- Te dan un texto libre y una `List[NamedEntity]`.
- Debes devolver las entidades cuyo metodo `matches` reconoce el texto.

**Receta:**

1. Recorre el diccionario, no el texto palabra por palabra.
2. Conserva las entidades donde `entity.matches(text)` sea verdadero.
3. Usa `filter`, porque queres una sublista del diccionario.
4. No dupliques entidades por cantidad de apariciones en el texto.

**Solucion base:**

```scala
object Analyzer {
  def detectEntities(
      text: String,
      dictionary: List[NamedEntity]
  ): List[NamedEntity] =
    dictionary.filter(_.matches(text))
}
```

La clase base y sus subtipos deciden mayusculas y fronteras. Ver
[Caso 12](#caso-12-evitar-falsos-positivos-con-matching-polimorfico).

**Solo para esqueletos legacy sin `matches`:**

La siguiente variante ignora mayusculas pero produce falsos positivos. No usarla
en el parcial 2026:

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

## Caso 8: Formatear resultados

**Sintomas comunes:**

- El parcial pide completar `Formatters.formatNERResult`.
- La salida esperada tiene varias lineas.
- Si no hay entidades, debe aparecer `(sin entidades detectadas)`.
- Para estadisticas, piden ordenar de mayor a menor cantidad.

**Receta para NER por post:**

1. Construye primero la linea `Post: "titulo"`.
2. Si `entities.isEmpty`, devuelve el post y la linea sin entidades.
3. Si hay entidades, transforma cada una con `entity.describe`.
4. Une todo con `.mkString("\n")`.

**Solucion base:**

```scala
def formatNERResult(postTitle: String, entities: List[NamedEntity]): String = {
  val header = "Post: \"" + postTitle + "\""

  if (entities.isEmpty) {
    s"$header\nEntidades detectadas:\n  (sin entidades detectadas)"
  } else {
    val entityLines = entities.map(entity => s"  ${entity.describe}")

    (header :: "Entidades detectadas:" :: entityLines).mkString("\n")
  }
}
```

**Receta para estadisticas:**

1. Convierte el `Map` en lista con `.toList`.
2. Ordena con `.sortBy { case (_, count) => -count }`.
3. Formatea cada par con `s"$entityType: $count"`.
4. Agrega el encabezado.

**Solucion base:**

```scala
def formatEntityStats(counts: Map[String, Int]): String = {
  val lines = counts.toList
    .sortBy { case (_, count) => -count }
    .map { case (entityType, count) => s"$entityType: $count" }

  ("=== Estadisticas de entidades ===" :: lines).mkString("\n")
}
```

## Caso 9: Integrar el sistema completo

**Sintomas comunes:**

- El parcial pide completar `Main.scala`.
- Ya existen `Dictionary`, `Analyzer`, `Formatters` y `FileIO`.
- Hay que mostrar resultados por post y estadisticas globales.

**Receta:**

1. Carga el diccionario con `Dictionary.loadAll()`.
2. Obtiene posts/titulos usando el `FileIO` provisto.
3. Para cada titulo, detecta entidades.
4. Imprime el resultado formateado de ese titulo.
5. Junta todas las entidades detectadas con `flatMap`.
6. Cuenta por tipo con `Analyzer.countByType`.
7. Imprime las estadisticas con `Formatters.formatEntityStats`.

**Template adaptable:**

```scala
val dictionary = Dictionary.loadAll()
val posts = FileIO.fetchPosts(feedUrl)      // CAMBIAR por la funcion provista
val titles = FileIO.extractTitles(posts)    // CAMBIAR por la funcion provista

val allDetected = titles.flatMap { title =>
  val detected = Analyzer.detectEntities(title, dictionary)
  println(Formatters.formatNERResult(title, detected))
  println()
  detected
}

val counts = Analyzer.countByType(allDetected)
println(Formatters.formatEntityStats(counts))
```

**Chequeo mental:**

Si un titulo contiene `"Scala"` y `"EPFL"`, el informe debe mostrar
`[ProgrammingLanguage] Scala` y `[University] EPFL`. Al final, ambas entidades
deben aportar a las estadisticas globales.

## Caso 10: Resolver estadisticas jerarquicas

**Sintomas comunes:**

- El enunciado habla de "punto estrella".
- Pide que `Technology` incluya tambien `ProgrammingLanguage`.
- Pide que `Organization` incluya tambien `University`.
- Pide mostrar conteos directos y acumulados.

**Receta recomendada si podes modificar la jerarquia:**

1. Agrega en `NamedEntity` un metodo `hierarchyTypes`.
2. Por defecto, devuelve `List(entityType)`.
3. En `University`, devuelve `List("Organization", "University")`.
4. En `ProgrammingLanguage`, devuelve `List("Technology", "ProgrammingLanguage")`.
5. Cuenta con `flatMap(_.hierarchyTypes).groupBy(identity)`.

**Solucion base:**

```scala
def countByHierarchy(entities: List[NamedEntity]): Map[String, Int] =
  entities
    .flatMap(_.hierarchyTypes)
    .groupBy(identity)
    .view
    .mapValues(_.size)
    .toMap
```

**Si no podes modificar `NamedEntity`:**

Usa el helper del [Snippet 10](GUT.md#10-estadisticas-jerarquicas-template). En
una defensa, aclara que es un plan B porque el esqueleto no dejo ubicar ese
comportamiento dentro de las clases.

## Caso 11: Defender decisiones de diseno

**Preguntas probables y respuestas cortas:**

**Por que `describe` funciona para todas las subclases?**

Porque `describe` esta definido en la clase base y llama a `entityType`. El
metodo `entityType` se resuelve por despacho dinamico segun la instancia real:
`Person`, `University`, `ProgrammingLanguage`, etc.

**Por que no conviene usar `match` para imprimir cada entidad?**

Porque cada nuevo subtipo obligaria a modificar el codigo que imprime. Con
polimorfismo, el codigo general solo llama a `entity.describe`.

**Por que `University` hereda de `Organization`?**

Porque una universidad es conceptualmente una organizacion. Eso permite expresar
la relacion del dominio y resolver estadisticas jerarquicas.

**Por que `ProgrammingLanguage` hereda de `Technology`?**

Porque un lenguaje de programacion es una tecnologia. La herencia representa esa
relacion conceptual.

**Por que `Dictionary` puede usar `match` con strings?**

Porque esta convirtiendo datos externos en objetos del dominio. El problema no
es usar `match` nunca, sino usarlo para preguntar por subtipos cuando el
polimorfismo ya resuelve el comportamiento.

**Donde esta la encapsulacion?**

El texto y el comportamiento de descripcion estan en la entidad. La carga de
archivos esta en `Dictionary`/`FileIO`. La deteccion y conteo estan en
`Analyzer`. El formato de strings esta en `Formatters`.

## Caso 12: Evitar falsos positivos con matching polimorfico

**Sintomas comunes:**

- `Java` no debe detectarse dentro de `JavaScript`.
- `C++` o `.NET` deben funcionar aunque contengan metacaracteres.
- Algunos subtipos distinguen mayusculas y otros no.

**Receta:**

1. Agrega `matches` en la clase base.
2. Construye fronteras con `(?<![\p{L}\p{N}])` y
   `(?![\p{L}\p{N}])` si esa es la definicion del enunciado.
3. Escapa la entidad con `Pattern.quote`.
4. Sobrescribe solo en las clases cuya politica cambia.
5. Reemplaza la condicion del `Analyzer` por `_.matches(text)`.

No uses `\b` automaticamente. No hay frontera de palabra despues del ultimo
`+` de `C++` cuando lo sigue un espacio. Copia la implementacion completa del
[Snippet 11](GUT.md#11-matching-polimorfico-y-seguro-template).

**Tests minimos:** `Java`/`JavaScript`, `C++`/`C++17`, mayusculas, parentesis y
una entidad de varias palabras.

## Caso 13: Agregar relevancia y una rama de clases

**Sintomas comunes:**

- El enunciado agrega un metodo concreto con valor por defecto.
- Un padre cambia el valor y una hoja debe volver a cambiarlo.
- Se agrega una clase abstracta intermedia y una concreta.

**Receta:**

1. Pon el default en la clase base, por ejemplo `isRelevant = true`.
2. Sobrescribe `false` en los padres indicados.
3. Sobrescribe `true` en las hojas que sean excepciones.
4. Deja abstracta una clase intermedia si no tiene un `entityType` propio.
5. Integra la hoja en la factory, el archivo de datos y `loadAll`.

Para el parcial evaluado, `Conference` hereda relevancia y matching de
`NamedEntity`; `ProgrammingLanguage` hereda el matching case-sensitive de
`Technology`, pero sobrescribe su relevancia. Ver [Snippets 12 y 13](GUT.md#12-propiedad-heredable-y-filtro-compuesto-template).

## Caso 14: Agrupar, contar y ordenar en dos niveles

**Sintomas comunes:**

- Piden un encabezado por tipo con cantidad.
- Los tipos y los elementos deben estar ordenados.
- La salida es una unica cadena multilinea.

**Receta:**

1. `groupBy(_.entityType)` para obtener el mapa de grupos.
2. `.toList.sortBy(_._1)` para ordenar categorias.
3. `flatMap` porque cada categoria produce encabezado y varias lineas.
4. Dentro del bloque, `group.sortBy(_.text)`.
5. Unir una sola vez con `.mkString("\n")`.
6. Preservar exactamente el caso vacio del formatter anterior.

No formatees con `describe` si el ejemplo pide solo `text`. Usa el
[Snippet 14](GUT.md#14-formato-agrupado-con-doble-orden-template).

## Caso 15: Separar datos visibles de datos estadisticos

**Sintomas comunes:**

- La pantalla usa un filtro, pero el total final usa todos los resultados.
- Dos metodos de deteccion deben coexistir.

**Receta:**

```scala
val allDetected = titles.flatMap { title =>
  val allEntities = Analyzer.detectEntities(title, dictionary)
  val visibleEntities = Analyzer.detectRelevant(title, dictionary)
  println(Formatters.formatGroupedNERResult(title, visibleEntities))
  allEntities
}
```

El ultimo valor del bloque es lo que acumula `flatMap`. Si devuelves
`visibleEntities`, el programa compila pero las estadisticas quedan
semanticamente mal. Ver [Snippet 15](GUT.md#15-dos-flujos-simultaneos-en-main-template).

## Flujo de resolucion recomendado

Para el esqueleto chico de practica (`Mention.scala`):

1. Completa primero la jerarquia: `UserMention` y `HashtagMention`.
2. Corre `sbt test` o `sbt Test/compile` para ver el proximo error.
3. Implementa el filtro pedido.
4. Implementa procesamiento de listas con `filter` y `map`.
5. Implementa estadisticas con `groupBy`.
6. Revisa que no queden `???`.

Para un esqueleto parecido a la consigna real del Lab 2:

1. Completa `NamedEntity.scala`: clase base, subclases directas e intermedias.
2. Completa `Dictionary.scala`: `loadFromFile`, constructor por tipo y `loadAll`.
3. Completa `Analyzer.scala`: `detectEntities` y `countByType`.
4. Completa `Formatters.scala`: resultado por post y estadisticas ordenadas.
5. Completa `Main.scala`: carga, deteccion por titulo, acumulacion y salida final.
6. Si aparece el punto estrella, agrega conteos jerarquicos.
7. Recien al final compara con las soluciones explicadas en [GUT.md](GUT.md) y
   en este archivo.

Para el parcial evaluado de 2026, seguir ademas la auditoria y solucion completa
de [PARCIAL_EVALUADO.md](PARCIAL_EVALUADO.md).

## Anti-patrones que suelen desaprobarse

```scala
// Mal: el analizador queda acoplado a un filtro concreto.
mentions.filter(ParityFilter.isValid)
```

```scala
// Bien: usa el contrato recibido.
mentions.filter(filter.isValid)
```

```scala
// Mal: pregunta por subtipos concretos.
mentions.map {
  case _: UserMention => "Usuario"
  case _: HashtagMention => "Hashtag"
}
```

```scala
// Bien: envia un mensaje polimorfico.
mentions.map(_.mentionType)
```

```scala
// Mal: conteo fijo que no escala a nuevos subtipos.
Map(
  "Usuario" -> mentions.count(_.mentionType == "Usuario"),
  "Hashtag" -> mentions.count(_.mentionType == "Hashtag")
)
```

```scala
// Bien: agrupa por la propiedad polimorfica.
mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

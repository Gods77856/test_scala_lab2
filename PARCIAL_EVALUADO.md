# Auditoria del Parcial Lab 2 (2026)

Fuente analizada: `parcial_lab_2.pdf` (7 paginas) y el esqueleto oficial enlazado
en la consigna.

## Veredicto

Antes de esta revision, el repositorio cubria bien la arquitectura base, pero no
alcanzaba para resolver el 100 % del parcial: faltaban el matching polimorfico
con fronteras correctas, la relevancia heredable, la rama `Event`, el formato
agrupado con doble orden y el uso simultaneo de dos flujos en `Main`.

Despues de esta revision, todos los puntos del parcial evaluado tienen:

- una explicacion y receta en este archivo y en `GUT.md`;
- una implementacion compilable en
  `src/main/scala/lab2/exampatterns/ExamPatterns.scala`;
- tests de los casos borde en
  `src/test/scala/lab2/exampatterns/ExamPatternsSpec.scala`;
- enlaces rapidos desde `README.md` y troubleshooting en `EJERCICIOS.md`.

Esto cubre el 100 % de **este parcial y variaciones razonables de los mismos
patrones**. Ningun repositorio puede garantizar literalmente cualquier parcial
futuro si cambia el temario, las librerias o el dominio; la estrategia segura es
copiar la estructura y adaptar firmas, nombres y formato exactos del nuevo
esqueleto.

## Matriz punto por punto

| Punto | Que evaluaba | Cobertura anterior | Cobertura actual |
| --- | --- | --- | --- |
| 1.a | Matching case-insensitive sin quedar dentro de letras/digitos | Incompleta: solo `contains` | Completa: patron con fronteras y texto escapado |
| 1.b | Override case-sensitive en `Technology` | Faltaba | Completa y heredada por `ProgrammingLanguage` |
| 1.c | Nombre completo case-sensitive en `Person` | Faltaba | Completa con `contains` |
| 1.d | Delegar desde `Analyzer` | Parcial | Completa con `dictionary.filter(_.matches(text))` |
| 2.a | Relevancia por defecto y overrides heredados | Faltaba | Completa |
| 2.b | Rama abstracta `Event`, `Conference`, archivo y carga | Faltaba | Completa |
| 2.c | Combinar dos predicados sin reemplazar el metodo anterior | Parcial | Completa |
| 3.a | Agrupar, contar y ordenar en dos niveles | Faltaba | Completa |
| 3.b | Mostrar relevantes pero contar todas | Faltaba | Completa con dos colecciones separadas |

## Correccion importante a la recomendacion de Gemini

No conviene usar `\b` para este enunciado. `\b` representa una transicion entre
un caracter de palabra y uno que no lo es. En `C++ programming`, tanto el ultimo
`+` como el espacio son caracteres que no forman palabra, por lo que no hay
frontera despues de `C++`.

El parcial define su propia frontera: la entidad no puede ser parte de una
secuencia mas larga de **letras o digitos**. Esa regla se expresa directamente:

```scala
import java.util.regex.Pattern

val source =
  s"(?<![\\p{L}\\p{N}])${Pattern.quote(text)}(?![\\p{L}\\p{N}])"
```

- `Pattern.quote(text)` hace literales `+`, `.`, `(` y otros metacaracteres.
- `\p{L}` cubre letras Unicode y `\p{N}` numeros Unicode.
- El `lookbehind` evita una letra/digito inmediatamente antes.
- El `lookahead` evita una letra/digito inmediatamente despues.
- No se divide el titulo con `split`: asi funcionan entidades de varias palabras
  y puntuacion como `C++`.

## Solucion copiable por archivo

Conservar siempre el paquete, comentarios o firmas que traiga el nuevo
esqueleto. Copiar solamente los miembros necesarios.

### `NamedEntity.scala`

```scala
import java.util.regex.Pattern

abstract class NamedEntity(val text: String) {
  def entityType: String
  def describe: String = s"[$entityType] $text"
  def isRelevant: Boolean = true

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

class Person(text: String) extends NamedEntity(text) {
  override def entityType: String = "Person"
  override def matches(targetText: String): Boolean = targetText.contains(text)
}

class Organization(text: String) extends NamedEntity(text) {
  override def entityType: String = "Organization"
  override def isRelevant: Boolean = false
}

class University(text: String) extends Organization(text) {
  override def entityType: String = "University"
  override def isRelevant: Boolean = true
}

class Place(text: String) extends NamedEntity(text) {
  override def entityType: String = "Place"
  override def isRelevant: Boolean = false
}

class Technology(text: String) extends NamedEntity(text) {
  override def entityType: String = "Technology"
  override def isRelevant: Boolean = false
  override def matches(targetText: String): Boolean =
    boundedPattern(caseInsensitive = false).matcher(targetText).find()
}

class ProgrammingLanguage(text: String) extends Technology(text) {
  override def entityType: String = "ProgrammingLanguage"
  override def isRelevant: Boolean = true
}

abstract class Event(text: String) extends NamedEntity(text)

class Conference(text: String) extends Event(text) {
  override def entityType: String = "Conference"
}
```

Por herencia, `Conference` queda relevante y usa matching base; `University`
recupera relevancia aunque su padre no sea relevante; `ProgrammingLanguage`
recupera relevancia pero conserva el matching case-sensitive de `Technology`.

### `Dictionary.scala`

Agregar el caso de construccion:

```scala
case "Conference" => new Conference(name)
```

Y agregar al final de `loadAll`, respetando el operador que use el esqueleto:

```scala
loadFromFile("data/places.txt", "Place") :::
loadFromFile("data/conferences.txt", "Conference")
```

`data/conferences.txt` puede contener:

```text
ICFP
Scala Days
Strange Loop
JVM Language Summit
ScalaMatsuri
```

### `Analyzer.scala`

```scala
def detectEntities(
    text: String,
    dictionary: List[NamedEntity]
): List[NamedEntity] =
  dictionary.filter(_.matches(text))

def detectRelevant(
    text: String,
    dictionary: List[NamedEntity]
): List[NamedEntity] =
  dictionary.filter(entity => entity.isRelevant && entity.matches(text))
```

El orden de `&&` aprovecha cortocircuito: una entidad irrelevante ni siquiera
necesita ejecutar su regex. `detectEntities` debe seguir existiendo porque las
estadisticas lo usan.

### `Formatters.scala`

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

La conversion `.toList` es necesaria para ordenar los grupos del `Map`. Se
ordena el grupo de entidades, no solo una lista de textos, lo que deja el codigo
facil de extender si luego el formato necesita otro atributo.

### `Main.scala`

La estadistica necesita todas las entidades, pero la pantalla solo las
relevantes. En el esqueleto oficial, reemplazar el bloque interior por:

```scala
titles.flatMap { title =>
  val allEntities = Analyzer.detectEntities(title, dictionary)
  val relevantEntities = Analyzer.detectRelevant(title, dictionary)
  println(Formatters.formatGroupedNERResult(title, relevantEntities))
  allEntities
}
```

El resultado del `flatMap` exterior sigue siendo `allDetected`; por eso
`Analyzer.countByType(allDetected)` conserva organizaciones, lugares y
tecnologias irrelevantes en las estadisticas.

No hace falta acumular `relevantDetected`: solo se usa para imprimir cada post.

## Casos borde que deben probarse

| Entidad / tipo | Texto | Resultado |
| --- | --- | --- |
| `Java`, base | `Java is great` | `true` |
| `Java`, base | `I use JavaScript` | `false` |
| `Java`, base | `(java) is verbose` | `true` |
| `C++`, base | `I love C++ programming` | `true` |
| `C++`, base | `C++17` | `false` |
| `Python`, `Technology` | `Python is great` | `true` |
| `Python`, `Technology` | `python is great` | `false` |
| `Martin Odersky`, `Person` | `Martin Odersky visited EPFL` | `true` |
| `Martin Odersky`, `Person` | `Odersky visited EPFL` | `false` |
| `Scala`, `ProgrammingLanguage` | `Scala.js` | `true` por frontera despues de `a` |

Tambien probar:

- lista vacia en el formatter;
- dos entidades del mismo tipo recibidas en orden inverso;
- grupos recibidos en orden inverso;
- subtipo relevante cuyo padre es irrelevante;
- `detectEntities` y `detectRelevant` sobre el mismo titulo;
- una entidad con metacaracteres regex (`C++`, `C#`, `.NET`).

## Que estudiar para variaciones del recuperatorio

1. **Herencia de comportamiento.** Un override en una clase intermedia afecta a
   sus subclases salvo que vuelvan a sobrescribirlo.
2. **Despacho dinamico.** `dictionary.filter(_.matches(text))` llama a la version
   correspondiente a la instancia real.
3. **Predicados compuestos.** Combinar reglas con `&&`, sin fusionar o eliminar
   metodos con responsabilidades diferentes.
4. **Regex segura.** Escapar datos externos y traducir literalmente la nocion de
   frontera del enunciado; no memorizar `\b` como solucion universal.
5. **Colecciones.** Distinguir `map`, `filter`, `flatMap`, `groupBy`, `sortBy`,
   `mapValues` y materializacion con `toList`/`toMap`.
6. **Orden determinista.** Un `Map` no expresa por si solo el orden pedido; antes
   de formatear hay que convertir y ordenar, incluyendo desempates si existen.
7. **Datos versus presentacion.** Detectar, filtrar, contar y formatear son pasos
   distintos. Guardar dos valores cuando dos consumidores requieren reglas
   diferentes.
8. **Integracion de un subtipo.** Clase, factory/match de `Dictionary`, archivo de
   datos y `loadAll` son cuatro lugares que revisar.
9. **Contrato textual exacto.** Mantener encabezados, espacios, saltos, acentos y
   comportamiento vacio del formatter original.
10. **Restricciones de entrega.** No agregar dependencias; compilar con el
    `build.sbt` dado; entregar exactamente los archivos solicitados.

## Procedimiento durante el examen

1. Copiar el esqueleto y ejecutar `sbt compile` antes de modificarlo.
2. Marcar sustantivos (clases), verbos (metodos) y palabras como “todas”,
   “unicamente”, “sigue” y “sobreescribe”.
3. Cambiar primero el modelo; luego `Dictionary`, `Analyzer`, `Formatters` y
   finalmente `Main`.
4. Copiar el patron mas cercano, conservando las firmas del esqueleto.
5. Ejecutar tests o, si no existen, crear ejemplos minimos de cada caso borde.
6. Buscar `???`, `TODO`, `contains(` antiguo y llamadas al formatter reemplazado.
7. Ejecutar `sbt clean test` y una corrida integrada con el mock.
8. Verificar el contenido del comprimido con `tar -tf archivo.tar.xz` antes de
   entregarlo.

## Errores que hacen perder puntos aunque compile

- Usar una sola logica de matching dentro de `Analyzer`.
- Usar `toLowerCase.contains` y mantener el falso positivo `Java`/`JavaScript`.
- Usar `\b` sin probar entidades que terminan en simbolos.
- No escapar el texto de la entidad antes de construir la regex.
- Sobrescribir `matches` en `ProgrammingLanguage` y duplicar innecesariamente lo
  que ya hereda de `Technology`.
- Olvidar que `University` y `ProgrammingLanguage` deben recuperar relevancia.
- Hacer concreta a `Event` o implementar alli un `entityType` inventado.
- Reemplazar `detectEntities` en vez de mantener ambos detectores.
- Calcular estadisticas con la lista relevante.
- Ordenar grupos pero no entidades, o viceversa.
- Imprimir `describe` dentro del grupo cuando la consigna pide solo `text`.
- Omitir `Entidades detectadas:` en el caso vacio.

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

## Flujo de resolucion recomendado

1. Completa primero la jerarquia: `UserMention` y `HashtagMention`.
2. Corre `sbt test` o `sbt Test/compile` para ver el proximo error.
3. Implementa el filtro pedido.
4. Implementa procesamiento de listas con `filter` y `map`.
5. Implementa estadisticas con `groupBy`.
6. Revisa que no queden `???`.
7. Compara con [solutions/MentionSolution.scala](solutions/MentionSolution.scala)
   solo despues de intentar resolverlo.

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

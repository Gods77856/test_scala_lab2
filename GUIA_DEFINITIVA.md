# Guia Definitiva - Pensar en Objetos con Scala

Esta guia integra lo aprendido en el laboratorio con una mirada mas general.
La idea no es memorizar codigo, sino aprender a decidir donde vive cada
responsabilidad cuando modelamos un problema con Programacion Orientada a
Objetos en Scala.

El laboratorio trabaja con un analizador extensible de menciones de texto:

- Hay menciones concretas, como `UserMention` y `HashtagMention`.
- Todas pertenecen a una familia comun: `Mention`.
- Hay filtros intercambiables, como `ParityFilter`.
- El analizador procesa listas sin preguntar por clases concretas.
- Las colecciones de Scala se usan para filtrar, transformar y contar.

La regla conceptual mas importante es esta:

> En POO, cuando un objeto puede responder por si mismo, el codigo cliente no
> debe preguntarle "que clase sos?", sino enviarle un mensaje.

---

## 1. Evaluacion de las recomendaciones iniciales

Las recomendaciones propuestas son utiles, pero conviene adaptarlas al
laboratorio y evitar algunos absolutismos.

| Recomendacion | Utilidad | Ajuste para este laboratorio |
| --- | --- | --- |
| Diferenciar POO de funcional | Muy util | En este laboratorio usamos POO para modelar el dominio y funciones de colecciones para procesar listas. No compiten: se combinan. |
| Usar clases abstractas para relaciones "es un..." | Muy util | `UserMention` es una `Mention`; `HashtagMention` tambien. Por eso tiene sentido una jerarquia. |
| Evitar `if`, `match` o `isInstanceOf` por tipo | Muy util | La regla aplica especialmente cuando se distinguen subtipos de `Mention`. `if` y `match` no son malos siempre, pero aca no deben reemplazar al polimorfismo. |
| Usar traits como estrategias | Directamente aplicable | `MentionFilter` permite cambiar la heuristica de validacion sin modificar `MentionAnalyzer`. |
| Usar `groupBy` para contar | Directamente aplicable | `countByType` combina un metodo polimorfico (`mentionType`) con colecciones (`groupBy`, `mapValues`, `toMap`). |
| Ejemplos generales como notificaciones | Utiles como analogia | Para estudiar este repo conviene aterrizar esos ejemplos en `Mention`, `MentionFilter` y `MentionAnalyzer`. |

Conclusion: las recomendaciones son buenas como mapa mental, pero la guia
definitiva debe mostrar como se aplican exactamente en el laboratorio.

---

## 2. Mapa mental del laboratorio

El sistema se puede leer asi:

```text
Mention(text)
  |
  |-- UserMention
  |-- HashtagMention
  |-- UrlMention       <- ejemplo de extension futura

MentionFilter
  |
  |-- ParityFilter
  |-- HashtagOnlyFilter     <- ejemplo de extension futura
  |-- MinimumLengthFilter   <- ejemplo de extension futura

MentionAnalyzer
  |
  |-- filterValid
  |-- descriptions
  |-- countByType
```

Cada pieza tiene una responsabilidad clara:

- `Mention` define lo comun a toda mencion.
- `UserMention` y `HashtagMention` definen lo especifico de cada subtipo.
- `MentionFilter` define el contrato de validacion.
- `ParityFilter` implementa una regla concreta.
- `MentionAnalyzer` coordina listas de menciones sin acoplarse a subtipos.
- `MainExamen` muestra un flujo completo de uso.

---

## 3. POO y funcional: que hace cada paradigma aca

Una confusion comun es pensar que hay que elegir entre POO y programacion
funcional. En Scala, y en este laboratorio, se usan juntas.

Usamos POO para modelar el dominio:

```scala
abstract class Mention(val text: String) {
  def mentionType: String

  def describe: String = s"[$mentionType] $text"
}
```

Aca `Mention` no es solo una bolsa de datos. Tambien sabe describirse.

Usamos operaciones funcionales para procesar colecciones:

```scala
mentions.filter(filter.isValid)
mentions.map(_.describe)
mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

La idea final es:

- Los objetos saben responder mensajes.
- Las listas saben recorrerse, filtrarse, transformarse y agruparse.

---

## 4. Herencia y clase abstracta: "es una Mention"

La herencia sirve cuando varios conceptos pertenecen a la misma familia.

En el laboratorio:

- Una `UserMention` es una `Mention`.
- Una `HashtagMention` es una `Mention`.
- Una futura `UrlMention` tambien podria ser una `Mention`.

La clase abstracta concentra lo comun:

```scala
abstract class Mention(val text: String) {
  def mentionType: String

  def describe: String = s"[$mentionType] $text"
}
```

Paso a paso:

1. `val text: String` queda en la clase base porque toda mencion tiene texto.
2. `def mentionType: String` queda abstracto porque cada subtipo lo decide.
3. `describe` queda implementado una sola vez porque todas las menciones se
   describen con el mismo formato.
4. El subtipo solo completa la parte que cambia.

Clases concretas:

```scala
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
}

final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = "Hashtag"
}
```

Por eso no hace falta reimplementar `describe` en cada clase hija. Si lo
hiciesemos, duplicariamos logica.

Ejemplo de despacho dinamico:

```scala
val mention: Mention = new HashtagMention("#scala")

mention.describe
```

Aunque la variable esta tipada como `Mention`, el objeto real es un
`HashtagMention`. Entonces:

1. Se ejecuta `describe`, definido en `Mention`.
2. Dentro de `describe` se llama a `mentionType`.
3. Scala usa la implementacion real: `HashtagMention.mentionType`.
4. El resultado es `"[Hashtag] #scala"`.

Ese mecanismo es polimorfismo en accion.

---

## 5. Polimorfismo: la regla central

El polimorfismo permite tratar objetos distintos a traves de un tipo comun.

Ejemplo:

```scala
val mentions: List[Mention] = List(
  new UserMention("@ada"),
  new HashtagMention("#scala")
)

mentions.map(_.describe)
```

La lista contiene subtipos distintos, pero el codigo no necesita saber cual es
cual. Solo sabe que cada elemento es una `Mention` y, por lo tanto, puede
recibir el mensaje `describe`.

### Forma incorrecta en este laboratorio

```scala
def describeBad(m: Mention): String =
  if (m.isInstanceOf[UserMention]) s"[Usuario] ${m.text}"
  else if (m.isInstanceOf[HashtagMention]) s"[Hashtag] ${m.text}"
  else s"[Desconocido] ${m.text}"
```

Problemas:

- El codigo externo esta decidiendo por el objeto.
- Cada subtipo nuevo obliga a modificar esta funcion.
- El conocimiento queda repetido fuera de la jerarquia.
- Se rompe la extensibilidad que los tests buscan verificar.

### Forma correcta

```scala
def describeGood(m: Mention): String =
  m.describe
```

O para una lista:

```scala
def descriptions(mentions: List[Mention]): List[String] =
  mentions.map(_.describe)
```

Si manana aparece:

```scala
final class UrlMention(text: String) extends Mention(text) {
  override def mentionType: String = "URL"
}
```

`descriptions` sigue funcionando sin cambios:

```scala
val mentions = List[Mention](
  new UserMention("@ada"),
  new HashtagMention("#scala"),
  new UrlMention("https://scala-lang.org")
)

MentionAnalyzer.descriptions(mentions)
```

Resultado:

```text
[Usuario] @ada
[Hashtag] #scala
[URL] https://scala-lang.org
```

Este es el criterio practico: si agregar un subtipo nuevo no obliga a tocar el
procesamiento general, el diseno esta usando bien el polimorfismo.

---

## 6. Traits como estrategias intercambiables

Un `trait` define un contrato. En este laboratorio:

```scala
trait MentionFilter {
  def isValid(m: Mention): Boolean
}
```

Esto significa:

> Cualquier filtro de menciones debe saber responder si una `Mention` es
> valida o no.

`ParityFilter` es una estrategia concreta:

```scala
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}
```

Paso a paso:

1. Recibe una `Mention`.
2. Mira la longitud de `m.text`.
3. Calcula el resto de dividir por 2.
4. Si el resto es 0, la longitud es par.
5. Devuelve `true` o `false`.

Ejemplos:

```text
"@martin" -> longitud 7 -> invalida
"#scala"  -> longitud 6 -> valida
"#poo"    -> longitud 4 -> valida
"@ada"    -> longitud 4 -> valida
```

Lo importante es que `MentionAnalyzer` no depende de `ParityFilter`
directamente:

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(filter.isValid)
```

El metodo recibe cualquier implementacion de `MentionFilter`.

Eso permite agregar nuevas reglas sin modificar el analizador:

```scala
object HashtagOnlyFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.startsWith("#")
}
```

O una regla configurable:

```scala
final class MinimumLengthFilter(minLength: Int) extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length >= minLength
}
```

Uso:

```scala
val mentions = List[Mention](
  new UserMention("@ada"),
  new HashtagMention("#scala"),
  new HashtagMention("#poo")
)

MentionAnalyzer.filterValid(mentions, HashtagOnlyFilter)
MentionAnalyzer.filterValid(mentions, new MinimumLengthFilter(5))
```

La idea de diseno es:

- Para una nueva forma de mencionar algo, agrego una subclase de `Mention`.
- Para una nueva forma de validar, agrego una implementacion de `MentionFilter`.
- No modifico el codigo general si la abstraccion ya era correcta.

---

## 7. El rol de MentionAnalyzer

`MentionAnalyzer` no representa una mencion ni un filtro. Representa operaciones
generales sobre listas de menciones.

```scala
object MentionAnalyzer {
  def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
    mentions.filter(filter.isValid)

  def descriptions(mentions: List[Mention]): List[String] =
    mentions.map(_.describe)

  def countByType(mentions: List[Mention]): Map[String, Int] =
    mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
}
```

Cada metodo tiene una idea precisa.

### filterValid

```scala
mentions.filter(filter.isValid)
```

Lee asi:

> De la lista de menciones, conservar solo las que el filtro recibido considera
> validas.

El punto clave es "el filtro recibido". Si escribimos esto:

```scala
mentions.filter(ParityFilter.isValid)
```

el metodo queda atado a una sola heuristica y deja de ser extensible.

### descriptions

```scala
mentions.map(_.describe)
```

Lee asi:

> Transformar cada mencion en su descripcion.

No pregunta si es `UserMention`, `HashtagMention` o `UrlMention`. Solo envia el
mensaje `describe`.

### countByType

```scala
mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

Lee asi:

1. Agrupar menciones por tipo.
2. Tomar cada grupo.
3. Reemplazar la lista de menciones por su tamano.
4. Materializar el resultado como `Map[String, Int]`.

Ejemplo:

```scala
val mentions = List[Mention](
  new HashtagMention("#scala"),
  new HashtagMention("#poo"),
  new UserMention("@ada")
)

MentionAnalyzer.countByType(mentions)
```

Resultado conceptual:

```scala
Map(
  "Hashtag" -> 2,
  "Usuario" -> 1
)
```

Importante: un `Map` no debe usarse como si tuviera un orden de impresion fijo.
Los tests comparan el valor del mapa, no el orden textual de las lineas.

---

## 8. Colecciones de Scala paso a paso

Las colecciones permiten expresar recorridos sin escribir bucles manuales.

### filter

Conserva elementos que cumplen una condicion:

```scala
val validMentions = mentions.filter(ParityFilter.isValid)
```

Si `mentions` contiene:

```text
@martin
#scala
#poo
@ada
```

entonces quedan:

```text
#scala
#poo
@ada
```

porque sus longitudes son pares.

### map

Transforma cada elemento:

```scala
val descriptions = validMentions.map(_.describe)
```

Resultado:

```text
[Hashtag] #scala
[Hashtag] #poo
[Usuario] @ada
```

### foreach

Ejecuta una accion por cada elemento. Se usa cuando importa el efecto, por
ejemplo imprimir:

```scala
descriptions.foreach(println)
```

`map` devuelve una nueva lista. `foreach` se usa para producir efectos y devuelve
`Unit`.

### groupBy

Agrupa elementos por una clave:

```scala
val grouped: Map[String, List[Mention]] =
  validMentions.groupBy(_.mentionType)
```

Resultado conceptual:

```scala
Map(
  "Hashtag" -> List(new HashtagMention("#scala"), new HashtagMention("#poo")),
  "Usuario" -> List(new UserMention("@ada"))
)
```

Luego se convierten las listas en cantidades:

```scala
val counts: Map[String, Int] =
  grouped.view.mapValues(_.size).toMap
```

---

## 9. Flujo completo del laboratorio

El programa principal arma datos, aplica un filtro, imprime descripciones y
muestra estadisticas.

```scala
val mentions = List(
  new UserMention("@martin"),
  new HashtagMention("#scala"),
  new HashtagMention("#poo"),
  new UserMention("@ada")
)

val validMentions = MentionAnalyzer.filterValid(mentions, ParityFilter)

println("Menciones validas:")
MentionAnalyzer.descriptions(validMentions).foreach(println)

println()
println("Estadisticas:")
MentionAnalyzer.countByType(validMentions).foreach { case (tipo, cantidad) =>
  println(s"$tipo: $cantidad")
}
```

Lectura paso a paso:

1. Se crea una lista heterogenea de menciones.
2. Todas se guardan como elementos compatibles con `Mention`.
3. `filterValid` aplica la estrategia `ParityFilter`.
4. Quedan las menciones con texto de longitud par.
5. `descriptions` convierte cada objeto en texto usando polimorfismo.
6. `countByType` agrupa por `mentionType` y cuenta.
7. La impresion final recorre los resultados.

Salida esperada para las menciones validas:

```text
[Hashtag] #scala
[Hashtag] #poo
[Usuario] @ada
```

Estadisticas esperadas:

```scala
Map(
  "Hashtag" -> 2,
  "Usuario" -> 1
)
```

---

## 10. Como resolver un ejercicio parecido

Usa este procedimiento cuando aparezca un problema nuevo de POO.

### Paso 1: encontrar las entidades

Pregunta:

> Que cosas existen en el dominio?

En este laboratorio:

- Menciones.
- Filtros.
- Analizador.

### Paso 2: separar estado y comportamiento

Pregunta:

> Que datos tiene cada cosa y que sabe hacer?

Ejemplo:

- Una `Mention` tiene `text`.
- Una `Mention` sabe `describe`.
- Cada subtipo sabe su `mentionType`.
- Un `MentionFilter` sabe `isValid`.

### Paso 3: buscar relaciones "es un..."

Pregunta:

> Este concepto deberia poder usarse donde se espera el tipo base?

Si la respuesta es si:

```scala
final class UserMention(text: String) extends Mention(text)
```

### Paso 4: poner lo comun arriba y lo variable abajo

Lo comun:

```scala
def describe: String = s"[$mentionType] $text"
```

Lo variable:

```scala
override def mentionType: String = "Usuario"
```

### Paso 5: eliminar preguntas por tipo

Si aparece algo como esto:

```scala
if (m.isInstanceOf[UserMention]) ...
```

pregunta:

> Que mensaje podria responder el objeto para que no tenga que preguntar su
> clase?

En este laboratorio, la respuesta suele ser:

```scala
m.describe
m.mentionType
filter.isValid(m)
```

### Paso 6: usar traits para comportamientos intercambiables

Si el enunciado dice "pueden cambiar las reglas", "agregar nuevas heuristicas",
"validar de distintas formas" o "buscar con criterios diferentes", probablemente
conviene un trait.

Ejemplo:

```scala
trait MentionFilter {
  def isValid(m: Mention): Boolean
}
```

Luego cada regla concreta implementa ese contrato.

### Paso 7: usar colecciones para el procesamiento

Para listas:

- Si quiero conservar algunos elementos: `filter`.
- Si quiero transformar cada elemento: `map`.
- Si quiero ejecutar una accion: `foreach`.
- Si quiero agrupar por una clave: `groupBy`.
- Si quiero contar por grupo: `groupBy(...).view.mapValues(_.size).toMap`.

---

## 11. Como extender el laboratorio sin romperlo

### Agregar un nuevo tipo de mencion

Se agrega una clase hija:

```scala
final class UrlMention(text: String) extends Mention(text) {
  override def mentionType: String = "URL"
}
```

No deberia ser necesario modificar:

- `MentionAnalyzer.descriptions`
- `MentionAnalyzer.countByType`
- `ParityFilter`

Eso demuestra que la jerarquia esta bien aprovechada.

### Agregar un nuevo filtro

Se agrega una nueva implementacion de `MentionFilter`:

```scala
object UserOnlyFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.startsWith("@")
}
```

No deberia ser necesario modificar:

- `MentionAnalyzer.filterValid`
- `UserMention`
- `HashtagMention`

Eso demuestra que el filtro esta modelado como estrategia.

### Agregar una nueva estadistica

Si se pide contar textos por longitud:

```scala
def countByLength(mentions: List[Mention]): Map[Int, Int] =
  mentions.groupBy(_.text.length).view.mapValues(_.size).toMap
```

Si se pide contar por tipo, ya existe:

```scala
def countByType(mentions: List[Mention]): Map[String, Int] =
  mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

La diferencia esta en la clave de agrupamiento.

---

## 12. Errores comunes y como detectarlos

### Error: preguntar por el subtipo concreto

```scala
if (m.isInstanceOf[UserMention]) ...
```

Correccion:

```scala
m.describe
```

### Error: ignorar el filtro recibido

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(ParityFilter.isValid)
```

Correccion:

```scala
def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
  mentions.filter(filter.isValid)
```

### Error: duplicar `describe` en cada subtipo

```scala
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
  override def describe: String = s"[Usuario] $text"
}
```

Correccion: dejar `describe` en `Mention` y solo definir `mentionType`.

### Error: olvidar `.toMap`

```scala
mentions.groupBy(_.mentionType).view.mapValues(_.size)
```

Correccion:

```scala
mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
```

### Error: asumir orden fijo en un Map

Un `Map` representa asociaciones clave-valor. El orden de impresion no es parte
central del contrato. Por eso es mejor comparar:

```scala
Map("Hashtag" -> 2, "Usuario" -> 1)
```

y no depender de que se imprima primero `"Hashtag"` o `"Usuario"`.

---

## 13. Checklist final antes de entregar

Revisa:

- Las firmas publicas pedidas por el laboratorio no cambiaron.
- `UserMention` devuelve exactamente `"Usuario"`.
- `HashtagMention` devuelve exactamente `"Hashtag"`.
- `describe` esta definido una sola vez en `Mention`.
- `ParityFilter` usa `m.text.length % 2 == 0`.
- `filterValid` usa el `filter` recibido por parametro.
- `descriptions` usa `map(_.describe)`.
- `countByType` usa `groupBy(_.mentionType)` y devuelve `Map[String, Int]`.
- El codigo principal no usa `isInstanceOf`, `asInstanceOf` ni `getClass`.
- No hay `match` o `if` para distinguir `UserMention` de `HashtagMention`.
- Agregar una `UrlMention` no obliga a modificar el analizador.
- Agregar un nuevo filtro no obliga a modificar el analizador.
- `sbt test` pasa completo.

---

## 14. Idea final

El aprendizaje central del laboratorio es aprender a distribuir decisiones:

- Lo comun de una familia vive en una clase abstracta.
- Lo especifico de cada variante vive en la clase hija.
- Lo intercambiable vive detras de un trait.
- El codigo cliente depende de abstracciones.
- Las colecciones expresan transformaciones sobre listas.

Cuando el diseno esta bien encaminado, agregar comportamiento nuevo no exige
reescribir todo: se agrega una clase, un objeto o un metodo en el lugar que
corresponde.

package lab2.textanalysis

/*
 * Laboratorio 2 - Analizador Extensible de Textos
 *
 * Resolucion completa:
 * - Se conservaron las firmas publicas pedidas en EJERCICIOS.md.
 * - Las marcas EJERCICIO de este archivo siguen la misma numeracion que la
 *   guia, para que cada bloque pueda auditarse contra su test asociado.
 * - La jerarquia se resuelve con herencia y despacho dinamico.
 * - Las heuristicas se modelan con traits para poder agregar nuevos filtros.
 * - El procesamiento no usa if, match, isInstanceOf ni asInstanceOf para
 *   distinguir subtipos de Mention: se apoya en polimorfismo.
 */

// EJERCICIO 1: clase base abstracta.
// Mention representa el contrato comun de la jerarquia: toda mencion conserva
// su texto y expone un tipo legible. La clase base tambien define describe,
// que reutiliza mentionType y por eso se beneficia del despacho dinamico
// cuando el objeto real es UserMention, HashtagMention u otro subtipo futuro.
abstract class Mention(val text: String) {
  def mentionType: String

  def describe: String = s"[$mentionType] $text"
}

// EJERCICIO 1.A resuelto:
// UserMention solo define lo especifico del subtipo. No reimplementa describe
// porque ese comportamiento comun ya vive en Mention.
final class UserMention(text: String) extends Mention(text) {
  override def mentionType: String = "Usuario"
}

// EJERCICIO 1.B resuelto:
// HashtagMention cumple el mismo contrato abstracto con su propio tipo.
final class HashtagMention(text: String) extends Mention(text) {
  override def mentionType: String = "Hashtag"
}

// EJERCICIO 2: contrato de heuristicas.
// Cualquier filtro de menciones debe implementar isValid.
trait MentionFilter {
  def isValid(m: Mention): Boolean
}

// EJERCICIO 2 resuelto:
// ParityFilter es un objeto singleton porque la heuristica no necesita estado.
// Al depender de Mention, funciona para UserMention, HashtagMention o cualquier
// subtipo futuro que respete la jerarquia.
object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}

// EJERCICIO 3: procesamiento polimorfico.
// Este objeto coordina colecciones de Mention sin conocer clases concretas.
object MentionAnalyzer {
  // EJERCICIO 3.A resuelto:
  // Se usa el filtro recibido por parametro, no ParityFilter directamente.
  // Esto mantiene el analizador extensible ante nuevas heuristicas.
  def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
    mentions.filter(filter.isValid)

  // EJERCICIO 3.B resuelto:
  // Cada Mention sabe describirse. El analizador no pregunta por subtipos:
  // solo envia el mensaje describe a cada objeto de la lista.
  def descriptions(mentions: List[Mention]): List[String] =
    mentions.map(_.describe)

  // EJERCICIO 3.C resuelto:
  // groupBy produce Map[String, List[Mention]]. Luego mapValues calcula el
  // tamano de cada grupo, y toMap materializa el resultado como Map[String, Int].
  // El orden de impresion del Map no forma parte del contrato del ejercicio.
  def countByType(mentions: List[Mention]): Map[String, Int] =
    mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
}

// Programa de demostracion. En esta rama de resolucion se puede ejecutar con:
// sbt "runMain lab2.textanalysis.MainExamen"
object MainExamen {
  def main(args: Array[String]): Unit = {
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
  }
}

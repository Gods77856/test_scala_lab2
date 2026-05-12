package lab2.textanalysis

/*
 * Laboratorio 2 - Analizador Extensible de Textos
 *
 * Instrucciones:
 * - Resolver unicamente los cuerpos marcados con TODO/???.
 * - Conservar nombres, paquetes y firmas: los tests dependen de ellos.
 * - Leer GUT.md para teoria y EJERCICIOS.md para la guia paso a paso.
 * - Las marcas EJERCICIO de este archivo siguen la misma numeracion que la
 *   guia, para que cada bloque pueda verificarse contra su test asociado.
 * - No usar if, match, isInstanceOf ni asInstanceOf para distinguir subtipos
 *   de Mention cuando puedas resolverlo con polimorfismo.
 */

// EJERCICIO 1: clase base abstracta.
// Toda mencion tiene texto y sabe describirse. El tipo concreto queda delegado
// a las subclases mediante mentionType, que se resolvera por despacho dinamico
// cuando el objeto real sea UserMention, HashtagMention u otro subtipo futuro.
abstract class Mention(val text: String) {
  def mentionType: String

  def describe: String = s"[$mentionType] $text"
}

// EJERCICIO 1.A:
// Implementar mentionType para una mencion de usuario.
// Valor esperado por los tests: "Usuario".
final class UserMention(text: String) extends Mention(text) {
  // TODO: reemplazar ??? por el String exacto que identifica este subtipo.
  override def mentionType: String = ???
}

// EJERCICIO 1.B:
// Implementar mentionType para una mencion de hashtag.
// Valor esperado por los tests: "Hashtag".
final class HashtagMention(text: String) extends Mention(text) {
  // TODO: reemplazar ??? por el String exacto que identifica este subtipo.
  override def mentionType: String = ???
}

// EJERCICIO 2: contrato de heuristicas.
// Cualquier filtro de menciones debe implementar isValid.
trait MentionFilter {
  def isValid(m: Mention): Boolean
}

// EJERCICIO 2:
// Implementar una heuristica que acepta solo menciones cuyo texto tiene
// longitud par. Pista: usar m.text.length y el operador modulo (%).
object ParityFilter extends MentionFilter {
  // TODO: retornar true si la longitud de m.text es par.
  override def isValid(m: Mention): Boolean = ???
}

// EJERCICIO 3: procesamiento polimorfico.
// Este objeto coordina colecciones de Mention sin conocer clases concretas.
object MentionAnalyzer {
  // EJERCICIO 3.A:
  // TODO: filtrar usando el filtro recibido por parametro.
  // Importante: no acoplar esta funcion a ParityFilter.
  def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
    ???

  // EJERCICIO 3.B:
  // TODO: obtener las descripciones llamando a describe en cada Mention.
  // Importante: no preguntar si la mencion es UserMention o HashtagMention.
  def descriptions(mentions: List[Mention]): List[String] =
    ???

  // EJERCICIO 3.C:
  // TODO: agrupar por mentionType y convertir cada grupo en su cantidad.
  // Resultado esperado: Map[String, Int].
  // Nota: el orden de impresion del Map no forma parte del contrato.
  def countByType(mentions: List[Mention]): Map[String, Int] =
    ???
}

// Programa de demostracion. Una vez resueltos los TODO se puede ejecutar con:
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

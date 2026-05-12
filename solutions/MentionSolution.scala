package lab2.textanalysis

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

trait MentionFilter {
  def isValid(m: Mention): Boolean
}

object ParityFilter extends MentionFilter {
  override def isValid(m: Mention): Boolean =
    m.text.length % 2 == 0
}

object MentionAnalyzer {
  def filterValid(mentions: List[Mention], filter: MentionFilter): List[Mention] =
    mentions.filter(filter.isValid)

  def descriptions(mentions: List[Mention]): List[String] =
    mentions.map(_.describe)

  def countByType(mentions: List[Mention]): Map[String, Int] =
    mentions.groupBy(_.mentionType).view.mapValues(_.size).toMap
}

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

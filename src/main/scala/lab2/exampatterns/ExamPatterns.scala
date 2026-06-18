package lab2.exampatterns

import java.util.regex.Pattern

/** Implementacion compilable de los patrones agregados en el parcial 2026. */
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

object Analyzer {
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

  def countByType(entities: List[NamedEntity]): Map[String, Int] =
    entities.groupBy(_.entityType).view.mapValues(_.size).toMap
}

object Formatters {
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
            val entityLines = group.sortBy(_.text).map(entity => s"    ${entity.text}")
            groupHeader :: entityLines
          }
          .mkString("\n")
      }

    s"$header\n$body"
  }
}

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

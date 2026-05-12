package lab2.textanalysis

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

final class MentionSpec extends AnyFunSuite with Matchers {
  test("UserMention define su tipo y hereda describe") {
    val mention = new UserMention("@ada")

    mention.text shouldBe "@ada"
    mention.mentionType shouldBe "Usuario"
    mention.describe shouldBe "[Usuario] @ada"
  }

  test("HashtagMention define su tipo y hereda describe") {
    val mention = new HashtagMention("#scala")

    mention.text shouldBe "#scala"
    mention.mentionType shouldBe "Hashtag"
    mention.describe shouldBe "[Hashtag] #scala"
  }

  test("ParityFilter acepta menciones con longitud par y rechaza longitud impar") {
    ParityFilter.isValid(new UserMention("@ada")) shouldBe true
    ParityFilter.isValid(new HashtagMention("#scala")) shouldBe true
    ParityFilter.isValid(new UserMention("@martin")) shouldBe false
  }

  test("MentionAnalyzer.filterValid usa el filtro recibido") {
    object HashtagOnlyFilter extends MentionFilter {
      override def isValid(m: Mention): Boolean = m.text.startsWith("#")
    }

    val mentions = List(
      new UserMention("@ada"),
      new HashtagMention("#scala"),
      new HashtagMention("#poo")
    )

    MentionAnalyzer.filterValid(mentions, HashtagOnlyFilter)
      .map(_.text) shouldBe List("#scala", "#poo")
  }

  test("MentionAnalyzer.descriptions procesa menciones polimorficamente") {
    final class UrlMention(text: String) extends Mention(text) {
      override def mentionType: String = "URL"
    }

    val mentions = List[Mention](
      new UserMention("@ada"),
      new HashtagMention("#scala"),
      new UrlMention("https://scala-lang.org")
    )

    MentionAnalyzer.descriptions(mentions) shouldBe List(
      "[Usuario] @ada",
      "[Hashtag] #scala",
      "[URL] https://scala-lang.org"
    )
  }

  test("MentionAnalyzer.countByType cuenta menciones por tipo") {
    val mentions = List[Mention](
      new HashtagMention("#scala"),
      new HashtagMention("#poo"),
      new UserMention("@ada")
    )

    MentionAnalyzer.countByType(mentions) shouldBe Map(
      "Hashtag" -> 2,
      "Usuario" -> 1
    )
  }

  test("flujo completo del simulacro con ParityFilter") {
    val mentions = List[Mention](
      new UserMention("@martin"),
      new HashtagMention("#scala"),
      new HashtagMention("#poo"),
      new UserMention("@ada")
    )

    val validMentions = MentionAnalyzer.filterValid(mentions, ParityFilter)

    validMentions.map(_.text) shouldBe List("#scala", "#poo", "@ada")
    MentionAnalyzer.descriptions(validMentions) shouldBe List(
      "[Hashtag] #scala",
      "[Hashtag] #poo",
      "[Usuario] @ada"
    )
    MentionAnalyzer.countByType(validMentions) shouldBe Map(
      "Hashtag" -> 2,
      "Usuario" -> 1
    )
  }
}

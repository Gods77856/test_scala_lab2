package lab2.exampatterns

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

final class ExamPatternsSpec extends AnyFunSuite with Matchers {
  test("matching base ignora case y exige fronteras de letras o digitos") {
    val java = new Conference("Java")
    java.matches("Java is great") shouldBe true
    java.matches("I use JavaScript") shouldBe false
    java.matches("(java) is verbose") shouldBe true

    val cpp = new Conference("C++")
    cpp.matches("I love C++ programming") shouldBe true
    cpp.matches("C++17") shouldBe false
  }

  test("Technology es case-sensitive y ProgrammingLanguage hereda esa regla") {
    val python = new ProgrammingLanguage("Python")
    python.matches("Python is great") shouldBe true
    python.matches("I love python scripting") shouldBe false
  }

  test("Person busca el nombre completo case-sensitive") {
    val person = new Person("Martin Odersky")
    person.matches("Martin Odersky visited EPFL") shouldBe true
    person.matches("martin odersky visited EPFL") shouldBe false
  }

  test("detectRelevant combina relevancia y matching sin cambiar detectEntities") {
    val dictionary = List[NamedEntity](
      new Organization("Google"),
      new University("EPFL"),
      new Place("Lausanne"),
      new ProgrammingLanguage("Scala"),
      new Conference("ICFP")
    )
    val text = "Google presents Scala at ICFP in Lausanne with EPFL"

    Analyzer.detectEntities(text, dictionary).map(_.text) shouldBe
      List("Google", "EPFL", "Lausanne", "Scala", "ICFP")
    Analyzer.detectRelevant(text, dictionary).map(_.text) shouldBe
      List("EPFL", "Scala", "ICFP")
  }

  test("formato agrupado ordena grupos y entidades y conserva cantidades") {
    val entities = List[NamedEntity](
      new ProgrammingLanguage("Scala"),
      new Person("Odersky"),
      new Conference("Scala Days"),
      new Conference("ICFP")
    )

    Formatters.formatGroupedNERResult("Scala future", entities) shouldBe
      """Post: "Scala future"
        |Entidades detectadas:
        |  Conference (2):
        |    ICFP
        |    Scala Days
        |  Person (1):
        |    Odersky
        |  ProgrammingLanguage (1):
        |    Scala""".stripMargin
  }

  test("formato agrupado conserva la salida vacia del formatter original") {
    Formatters.formatGroupedNERResult("Nada", Nil) shouldBe
      """Post: "Nada"
        |Entidades detectadas:
        |  (sin entidades detectadas)""".stripMargin
  }
}

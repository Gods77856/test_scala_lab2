object Dictionary {
  def loadFromFile(filePath: String, entityType: String): List[NamedEntity] = {
    FileIO.readLines(filePath).map { name =>
      entityType match {
        case "Person"              => new Person(name)
        case "Organization"        => new Organization(name)
        case "University"          => new University(name)
        case "Place"               => new Place(name)
        case "Technology"          => new Technology(name)
        case "ProgrammingLanguage" => new ProgrammingLanguage(name)
        case "Conference"          => new Conference(name)
        case other =>
          throw new IllegalArgumentException(s"Tipo desconocido: $other")
      }
    }
  }

  def loadAll(): List[NamedEntity] = {
    loadFromFile("data/people.txt", "Person") :::
      loadFromFile("data/universities.txt", "University") :::
      loadFromFile("data/languages.txt", "ProgrammingLanguage") :::
      loadFromFile("data/organizations.txt", "Organization") :::
      loadFromFile("data/places.txt", "Place") :::
      loadFromFile("data/conferences.txt", "Conference")
  }
}

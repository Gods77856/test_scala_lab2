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

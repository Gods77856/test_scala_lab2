object Formatters {
  def formatNERResult(postTitle: String, entities: List[NamedEntity]): String = {
    val header = s"""Post: "$postTitle"\nEntidades detectadas:"""
    val body =
      if (entities.isEmpty) "  (sin entidades detectadas)"
      else entities.map(entity => s"  ${entity.describe}").mkString("\n")
    s"$header\n$body"
  }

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

  def formatEntityStats(counts: Map[String, Int]): String = {
    val lines = counts.toList
      .sortBy { case (entityType, count) => (-count, entityType) }
      .map { case (entityType, count) => s"$entityType: $count" }
    ("=== Estadísticas de entidades ===" :: lines).mkString("\n")
  }
}

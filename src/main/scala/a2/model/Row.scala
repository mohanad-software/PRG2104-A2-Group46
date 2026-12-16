package a2.model


/** One accepted CSV record: the entity, the year and the three production columns used by Q1–Q4. */
final case class Row(entity: String, year: String, maize: Double, rice: Double, wheat: Double)
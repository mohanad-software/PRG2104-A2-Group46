package a2.model

/** The reasons a record is rejected while loading. */
sealed trait ParseError

/** The record has a different number of fields from the header. */
final case class WrongColumnCount(expected: Int, found: Int) extends ParseError

/** A required column is missing or empty. */
final case class MissingField(column: String) extends ParseError

/** A numeric column does not hold a finite number. */
final case class BadNumber(column: String, text: String) extends ParseError

/** The record is identical to an earlier accepted record. */
final case class DuplicateRecord(record: String) extends ParseError
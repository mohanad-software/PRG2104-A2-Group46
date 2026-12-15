package a2.io

import scala.annotation.tailrec
import scala.io.Source
import scala.util.Using


/** Reads a CSV file into records of fields (RFC 4180 quoting). */
object CsvLoader:

  /** Reads the whole file; a failure to open or read it comes back as Left. */
  def loadCSV(path: String): Either[Throwable, List[List[String]]] =
    Using(Source.fromFile(path, "UTF-8"))(source => parse(source.mkString.stripPrefix("\uFEFF"))).toEither

  /** Splits CSV text into records. Blank lines are skipped. */
  def parse(text: String): List[List[String]] =
    go(text, 0, false, Nil, Nil, Nil)

  @tailrec
  private def go(
                  text: String,
                  i: Int,
                  inQuotes: Boolean,
                  field: List[Char],
                  fields: List[String],
                  records: List[List[String]]
                ): List[List[String]] =
    if i >= text.length then finishRecord(field, fields, records).reverse
    else
      val c = text(i)
      if inQuotes then
        if c == '"' && text.startsWith("\"", i + 1) then go(text, i + 2, true, '"' :: field, fields, records)
        else if c == '"' then go(text, i + 1, false, field, fields, records)
        else go(text, i + 1, true, c :: field, fields, records)
      else
        c match
          case '"'  => go(text, i + 1, true, field, fields, records)
          case ','  => go(text, i + 1, false, Nil, field.reverse.mkString :: fields, records)
          case '\r' => go(text, i + 1, false, field, fields, records)
          case '\n' => go(text, i + 1, false, Nil, Nil, finishRecord(field, fields, records))
          case _    => go(text, i + 1, false, c :: field, fields, records)

  private def finishRecord(
                            field: List[Char],
                            fields: List[String],
                            records: List[List[String]]
                          ): List[List[String]] =
    val record = (field.reverse.mkString :: fields).reverse
    if record == List("") then records else record :: records
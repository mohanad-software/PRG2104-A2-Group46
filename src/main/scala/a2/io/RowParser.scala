package a2.io

import a2.model.*


/** Turns CSV records into rows, applying the brief's rejection rules. */
object RowParser:
  private val EntityColumn = "Entity"
  private val YearColumn = "Year"
  private val MaizeColumn = "Maize Production (tonnes)"
  private val RiceColumn = "Rice  Production ( tonnes)"
  private val WheatColumn = "Wheat Production (tonnes)"

  private final case class Columns(entity: Int, year: Int, maize: Int, rice: Int, wheat: Int)

  /** Parses every record after the header; blank lines are skipped and not counted. */
  def parseAll(records: List[List[String]]): LoadResult =
    records match
      case Nil => LoadResult(0, Nil, Nil)
      case header :: body =>
        val columns = columnsOf(header)
        val lines = body.filterNot(isBlank)
        val start = (Set.empty[List[String]], List.empty[Row], List.empty[ParseError])
        val (_, accepted, rejected) = lines.foldLeft(start) { case ((seen, good, bad), record) =>
          parseRecord(header.size, columns, record) match
            case Left(error)                         => (seen, good, error :: bad)
            case Right(_) if seen.contains(record)   => (seen, good, DuplicateRecord(record.mkString(",")) :: bad)
            case Right(row)                          => (seen + record, row :: good, bad)
        }
        LoadResult(lines.size, accepted.reverse, rejected.reverse)

  private def isBlank(record: List[String]): Boolean =
    record.size <= 1 && record.forall(_.trim.isEmpty)

  private def columnsOf(header: List[String]): Columns =
    val names = header.map(_.trim)
    Columns(
      names.indexOf(EntityColumn),
      names.indexOf(YearColumn),
      names.indexOf(MaizeColumn),
      names.indexOf(RiceColumn),
      names.indexOf(WheatColumn)
    )

  private def parseRecord(width: Int, columns: Columns, record: List[String]): Either[ParseError, Row] =
    if record.size != width then Left(WrongColumnCount(width, record.size))
    else
      for
        entity <- text(columns.entity, EntityColumn, record)
        year   <- text(columns.year, YearColumn, record)
        maize  <- number(columns.maize, MaizeColumn, record)
        rice   <- number(columns.rice, RiceColumn, record)
        wheat  <- number(columns.wheat, WheatColumn, record)
      yield Row(entity, year, maize, rice, wheat)

  private def text(index: Int, column: String, record: List[String]): Either[ParseError, String] =
    record.lift(index).map(_.trim).filter(_.nonEmpty).toRight(MissingField(column))

  private def number(index: Int, column: String, record: List[String]): Either[ParseError, Double] =
    text(index, column, record).flatMap { value =>
      value.toDoubleOption.filter(_.isFinite).toRight(BadNumber(column, value))
    }
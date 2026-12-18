package a2

import a2.analysis.{Median, RepeatRate, TopN, TopPercent}
import a2.io.{CsvLoader, RowParser}
import a2.model.*
import a2.report.DataQuality

class PipelineSuite extends munit.FunSuite:
  private val header =
    "Entity,Year,Maize Production (tonnes),Rice  Production ( tonnes),Wheat Production (tonnes)"

  private def load(lines: String*): LoadResult =
    RowParser.parseAll(CsvLoader.parse((header +: lines).mkString("\n")))

  private def rowsOf(lines: String*): List[Row] = load(lines*).rows

  test("Q1 keeps the 4 largest maize totals") {
    // Totals: A = 10 + 20 = 30, B = 5, C = 40, D = 1, E = 2. Largest four: C, A, B, E.
    val rows = rowsOf("A,2000,10,0,0", "A,2001,20,0,0", "B,2000,5,0,0", "C,2000,40,0,0", "D,2000,1,0,0", "E,2000,2,0,0")
    assertEquals(TopN.run(rows), Seq(("C", 40.0), ("A", 30.0), ("B", 5.0), ("E", 2.0)))
  }

  test("Q1 treats totals equal at 2 dp as tied and orders them by name") {
    // X = 10.001 and Y = 10.004 both round to 10.00, so X comes first even though Y is larger.
    val rows = rowsOf("Y,2000,10.004,0,0", "X,2000,10.001,0,0")
    assertEquals(TopN.run(rows).map(_._1), Seq("X", "Y"))
  }

  test("Q2 takes the middle value, or the mean of the two middle values, and sorts by key") {
    // A rice 1, 3, 2 sorted is 1, 2, 3 so the median is 2. B rice 4, 2, 10, 6 sorted is 2, 4, 6, 10 so (4 + 6) / 2 = 5.
    val rows = rowsOf(
      "B,2000,0,4,0", "B,2001,0,2,0", "B,2002,0,10,0", "B,2003,0,6,0",
      "A,2000,0,1,0", "A,2001,0,3,0", "A,2002,0,2,0"
    )
    assertEquals(Median.run(rows), Seq(("A", 2.0), ("B", 5.0)))
  }

  // ai-assisted: #1 (D)
  test("Q3 keeps the top 30% by wheat whose rice is above the mean of all entities") {
    // 10 entities, so k = ceil(30 * 10 / 100) = 3. Wheat is 10, 9, 8, ... for E01, E02, ...
    // Rice is 1 (E01), 9 (E02) and 5 for all others, so the mean rice is (1 + 9 + 8 * 5) / 10 = 5.
    // Top 3 by wheat: E01, E02, E03. Rice above 5: only E02 (E01 is 1, E03 is exactly 5).
    val lines = (1 to 10).map { i =>
      val rice = i match
        case 1 => 1
        case 2|3|4 => 9
        case _ => 5
      f"E$i%02d,2000,0,$rice,${11 - i}"
    }
    assertEquals(
      TopPercent.run(rowsOf(lines *)),
      Seq(("E02", 9.0, 9.0), ("E03", 8.0, 9.0))
    )
  }

  test("Q4 counts entities with more than one distinct year") {
    // A (2000, 2001) and D (2001, 2002) repeat. B has one year. C appears twice but only in 2000. So 2 of 4 = 50.
    val rows = rowsOf(
      "A,2000,0,0,0", "A,2001,0,0,0", "B,2000,0,0,0", "C,2000,0,1,0", "C,2000,0,2,0", "D,2001,0,0,0", "D,2002,0,0,0"
    )
    assertEquals(RepeatRate.run(rows), 50.0)
  }

  test("Q4 is 0 when there are no rows") {
    assertEquals(RepeatRate.run(Nil), 0.0)
  }

  test("the CSV splitter handles quoted commas and doubled quotes") {
    // "b,c" is one field and "d""e" is d"e.
    val text = "a,\"b,c\",\"d\"\"e\"\n1,2,3\n"
    assertEquals(CsvLoader.parse(text), List(List("a", "b,c", "d\"e"), List("1", "2", "3")))
  }

  test("fixture: messy.csv gives read 7, accepted 3, rejected 4, one error of each type") {
    // 7 records after the blank line is skipped: 3 good, then wrong column count, missing field, bad number, duplicate.
    val result = CsvLoader
      .loadCSV("src/test/resources/fixtures/messy.csv")
      .map(RowParser.parseAll)
      .getOrElse(fail("fixture could not be read"))
    assertEquals(
      DataQuality.lines(result),
      List("read|7", "accepted|3", "rejected|4", "bad_number|1", "duplicate|1", "missing_field|1", "wrong_column_count|1")
    )
    assertEquals(result.read, result.accepted + result.rejected)
  }

  test("fixture: a quoted entity name containing a comma is accepted whole") {
    val result = CsvLoader
      .loadCSV("src/test/resources/fixtures/messy.csv")
      .map(RowParser.parseAll)
      .getOrElse(fail("fixture could not be read"))
    assert(result.rows.exists(_.entity == "Beta, Land"))
  }

  test("a missing file comes back as Left and not as a crash") {
    assert(CsvLoader.loadCSV("no/such/file.csv").isLeft)
  }

  test("an empty input reads nothing") {
    assertEquals(RowParser.parseAll(Nil).read, 0)
  }
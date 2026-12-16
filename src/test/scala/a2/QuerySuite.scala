package a2

import a2.query.Query

class QuerySuite extends munit.FunSuite:

  /** The same shape as Query but with no variance marks. */
  trait Plain[A, B]:
    def run(input: A): B

  private val length = Query[String, Int](_.length)
  private val twice = Query[Int, Int](_ * 2)

  test("andThen runs the left query, then the right one") {
    assertEquals(length.andThen(twice).run("abc"), 6)
  }

  test("map transforms the result") {
    assertEquals(length.map(_ + 1).run("abc"), 4)
  }

  test("filter keeps only the matching elements") {
    val words = Query[String, Seq[String]](_.split(" ").toSeq)
    assertEquals(words.filter[String](_.length > 2).run("a bb ccc dddd"), Seq("ccc", "dddd"))
  }

  test("a query accepting any input can stand in for a String query (A is contravariant)") {
    val anyToLength = Query[Any, Int](_.toString.length)
    val onStrings: Query[String, Int] = anyToLength
    assertEquals(onStrings.run("hello"), 5)
  }

  test("a query returning Int can stand in for one returning Any (B is covariant)") {
    val asAny: Query[String, Any] = length
    assertEquals(asAny.run("abc"), 3)
  }

  test("without variance marks the same assignment does not compile") {
    val errors = compileErrors("val p: Plain[String, Any] = (??? : Plain[String, Int])")
    assert(errors.nonEmpty)
  }
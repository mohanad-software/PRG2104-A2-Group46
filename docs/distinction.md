# Distinction Challenge: D1, composable queries

We added a small library, `Query[-A, +B]`, in `a2.query`. A query is a function-like object (`run(input: A): B`) that can be combined with `map` (change the result), `filter` (keep matching elements of a sequence result) and `andThen` (feed one query's result into the next). Q1–Q3 are now compositions of queries; for example, Q1 is `totals.andThen(largest)`. The program's output is unchanged, and six tests in `QuerySuite` cover the library.

`B` is covariant because a query returning an `Int` can safely be used where a query returning `Any` is expected; without `+B`, assigning a `Query[String, Int]` to a `Query[String, Any]` would not compile. `A` is contravariant because a query that accepts any input can safely be used where a query for `String` is expected; without `-A`, assigning a `Query[Any, Int]` to a `Query[String, Int]` would not compile. A test with an unmarked copy of the trait confirms the compiler rejects the first assignment.

Trade-off: small queries are reusable and easy to test, but each step builds a new collection, so this uses more memory and time than a single loop. We accepted that because the dataset is small.

Run it with `sbt "run data/dataset.csv"`; Q1–Q3 run through `Query`.
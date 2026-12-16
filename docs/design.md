# Design

Date: 16/12/2026

## Packages

- `model`: the data types. `Row` is one accepted record, `ParseError` is the reason a record was rejected, and `LoadResult` holds the counts and accepted rows.
- `io`: reading the file. `CsvLoader` reads the CSV into records, and `RowParser` turns each record into a `Row` or a `ParseError`.
- `analysis`: the questions. `TopN` (Q1), `Median` (Q2), `TopPercent` (Q3) and `RepeatRate` (Q4), plus `Helpers` for shared sorting.
- `query`: the Distinction Challenge library, `Query`.
- `report`: output. `DataQuality` builds the data-quality lines, `Format` turns results into output lines, and `Report` builds the sections.

`analysis` and `query` never import `io` or `report`, so the questions only work on data and never read files or print. `Main` only connects the layers: load, parse, run the analyses, print.

## Traits

- `Analysis[R]` is the shared shape of every question. It has a `name` and a `run` method that takes the accepted rows and returns a result of type `R`. Each question is an object extending it.
- `Query[-A, +B]` is a small function-like type for the Distinction Challenge (see below).

Adding a fifth analysis means one new file in `analysis`, one formatter in `Format` if its result has a new shape, and one entry in the list in `Main`.

## Error ADT

`ParseError` is a sealed trait with four cases, one per reason a record is rejected:

- `WrongColumnCount`: the record has a different number of fields from the header.
- `MissingField`: a required column is empty.
- `BadNumber`: a numeric column is not a finite number.
- `DuplicateRecord`: the record is identical to an earlier accepted one.

`RowParser` returns `Either[ParseError, Row]` for each record, so a bad record never crashes the program. The data-quality report counts `read`, `accepted` and `rejected`, and one line per error type.

## Distinction Challenge

We chose D1, the composable query API: `Query[-A, +B]` with `map`, `filter` and `andThen`, and Q1–Q3 re-expressed as compositions of queries. Decided on 16 Dec 2026.
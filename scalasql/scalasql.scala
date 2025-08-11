//> using scala 3.7.2
//> using dep com.lihaoyi::scalasql-namedtuples:0.1.20

import scalasql.simple.*
import scalasql.dialects.H2Dialect.*
import SimpleTable.Record

lazy val db: DbApi = ???

case class City(
  id: Int,
  name: String,
  countryCode: String,
  district: String,
  population: Long
)

object City extends SimpleTable[City]

val fewLargestCities: Seq[City] = db.run(
  City.select
      .sortBy((c: Record[City, Expr]) => c.population).desc
      .drop(5).take(3)
)

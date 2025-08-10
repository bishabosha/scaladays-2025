//> using dep in.nvilla::regsafe:0.0.1
//> using scala 3.2.0-RC1
//> using jvm temurin:17

extension (a: Any) def ==> (b: Any): Unit = assert(a == b)

import regsafe.*

def test =

  val date = Regex("""(\d{4})-(\d{2})-(\d{2})""")

  date.unapply("2004-01-20").get ==> ("2004", "01", "20")

  val rational = Regex("""(\d+)(?:\.(\d+))?""")
  rational.unapply("3.1415").get ==> ("3", Some("1415"))
  rational.unapply("23").get     ==> ("23", None)

import refined.*
import predicates.{*, given}

def randString = scala.util.Random.nextString(10)

val one: Int Refined Positive = 1
val ten: Int Refined Min[10] = 10
val fail: String Refined MaxChars[10] = "1234567890"

val maybe: Option[String Refined MaxChars[10]] = Refined.dyn(randString)

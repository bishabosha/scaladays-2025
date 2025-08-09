type Elem[X] <: Any = X match
  case String    => Char
  case Option[t] => t
  case Seq[t]    => t

import scala.compiletime.ops.int.S
import scala.compiletime.ops.string.*
import scala.compiletime.ops.string.CharAt
import scala.compiletime.ops.string.Length
import scala.compiletime.ops.string.Substring
import scala.compiletime.ops.string.+
import scala.compiletime.ops.any.==

def foo =
  summon[Elem[String]      =:= Char]
  summon[Elem[Some[Int]]   =:= Int]
  summon[Elem[List[Float]] =:= Float]
  summon[Last[Int *: String *: EmptyTuple] =:= String]
  summon[S[23] =:= 24]
  summon[64 == 128 =:= false]
  summon[NamedTuple.From[Some[Int]] =:= (value: Int)]
  summon[("abc" + "def") =:= "abcdef"]
  summon[Substring["scala", 3, 5] =:= "la"]
  summon[CharAt["scala", 1] =:= 'c']
  summon[Length["scala"] =:= 5]

type Last[X <: Tuple] = X match
  case head *: EmptyTuple => head
  case _    *: tail       => Last[tail]

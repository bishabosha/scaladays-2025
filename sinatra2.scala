import scala.language.experimental.modularity

import scala.compiletime.ops.string.*
import scala.compiletime.ops.int.S
import NamedTuple.AnyNamedTuple
import NamedTuple.NamedTuple

def routes(body: => Unit) = ()

object http:
  class Response[R](val value: R)

  class GetBuilder(tracked val ctx: Ctx):
    infix def in[R](body: ctx.type ?=> R): Response[R] =
      Response(body(using ctx))

  class Ctx(tracked val pattern: String) extends Selectable:
    type Fields = ParamsOf[pattern.type]
    def selectDynamic(name: String): Any = ???

  class Params(tracked val ctx: Ctx) extends Selectable:
    type Fields = ctx.Fields
    def selectDynamic(name: String): Any = ???

  infix def get(pattern: String): GetBuilder(Ctx(pattern)) = GetBuilder(Ctx(pattern))

  def params(using ctx: Ctx): Params(ctx) = Params(ctx)

type ParamsOf[P <: String] = Spread[CollectParamNamesFrom[P, 0, Length[P]]]

// Helper boolean: whether index I is at end of string Str
type AtEnd[I <: Int, Len <: Int] = scala.compiletime.ops.any.==[I, Len]

// Find next occurrence of character C in Str, starting at index I (or Length[Str] if none)
type FindCharFrom[C <: Char, Str <: String, I <: Int, Len <: Int] <: Int = AtEnd[I, Len] match
  case true  => Len
  case false => CharAt[Str, I] match
    case C => I
    case _ => FindCharFrom[C, Str, S[I], Len]

// Helpers for parameter name slicing
private type NextColon[Str <: String, I <: Int, Len <: Int] = FindCharFrom[':', Str, I, Len]
private type NameEnd[Str <: String, Colon <: Int, Len <: Int]  = FindCharFrom['/', Str, S[Colon], Len]

type CollectParamNamesFrom[Str <: String, I <: Int, Len <: Int] <: Tuple = Res[NextColon[Str, I, Len]] match
  case Res[Len] => EmptyTuple
  case Res[colon] => Res[NameEnd[Str, colon, Len]] match
    case Res[end] => Substring[Str, S[colon], end] *: CollectParamNamesFrom[Str, end, Len]

case class Res[T]()

// Build a tuple of String types with the same arity as Names
type TypesOf[Names <: Tuple] = Tuple.Map[Names, [X] =>> String]
type Spread[Names <: Tuple] = NamedTuple[Names, TypesOf[Names]]

@main
def testMatch =
  import http.*

  class Foo(tracked val pattern: String):
    type Fields = pattern.type // e.g. Fields on a Selectable

  routes:
    http get "/hello/:name" in:
      s"Hello ${params.name}!"
    http get "/foo/:a/bar/:g" in:
      s"Hello ${params.a}! You said: ${params.g}!"
    http get "/hello/:name" in: (ctx: http.Ctx("/hello/:name")) ?=>
      s"Hello ${params(using ctx).name}!"

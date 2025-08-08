import scala.language.experimental.modularity

import scala.compiletime.ops.string.*
import scala.compiletime.ops.int.S
import NamedTuple.AnyNamedTuple
import NamedTuple.NamedTuple
import ParamParsers.ParamsOf
import scala.util.chaining.*
import java.net.URI

object http:
  infix def get(pattern: String): GetBuilder(Ctx(pattern)) = GetBuilder(Ctx(pattern))

  class Ctx(tracked val pattern: String) extends Selectable:
    type Fields = ParamsOf[pattern.type]
    def selectDynamic(name: String)(using RawParams): Any =
      summon[RawParams].raw.get(name)

  class GetBuilder(tracked val ctx: Ctx):
    infix def in[R](body: (ctx.type, RawParams) ?=> R)(using RoutesBuilder): ExchangeBuilder[R] =
      ExchangeBuilder("GET", ctx, body).tap(summon[RoutesBuilder].register(_))

  def params(using ctx: Ctx): ctx.type = ctx

  def routes(body: RoutesBuilder ?=> Unit): RoutesBuilder =
    val builder = RoutesBuilder()
    body(using builder)
    builder

  class RoutesBuilder:
    private val _routes = scala.collection.mutable.ListBuffer.empty[ExchangeBuilder[?]]
    def register[R](exchange: ExchangeBuilder[R]): Unit =
      _routes += exchange

  // stubbed, it should use the ctx pattern to match against incoming requests
  class ExchangeBuilder[R](val method: String, val ctx: Ctx, val body: (ctx.type, RawParams) ?=> R):
    export ctx.pattern
    def matches(uri: URI): Option[RawParams] = ???
    def eval(uri: URI): Option[R] = matches(uri).map: rawParams =>
      body(using ctx, rawParams)

  // would be provided at runtime by parsing the real request URI and query string
  class RawParams(val raw: Map[String, Any])

object ParamParsers:
  import Result.{Res, Err}
  import ParseState.{PathPart, QueryPart}
  import Name.{Path, Query}

  type ParamsOf[P <: String] =
    Spread[Traverse[P, PathPart, 0, Length[P], EmptyTuple]]

  enum Result:
    case End()
    case Res[T]()
    case Err[E]()

  enum Name:
    case Path[T <: String]()
    case Query[T <: String]()

  enum ParseState:
    case PathPart()
    case QueryPart()

  // Helper boolean: whether index I is at end of string Str
  type AtEnd[I <: Int, Len <: Int] = scala.compiletime.ops.any.==[I, Len]

  // Find next occurrence of character C in Str, starting at index I (or Length[Str] if none)
  type FindCharFrom[C <: Char, Str <: String, I <: Int, Len <: Int] <: Result = AtEnd[I, Len] match
    case true  => Res[Len]
    case false => CharAt[Str, I] match
      case '?' => Err[I]
      case C => Res[I]
      case _ => FindCharFrom[C, Str, S[I], Len]

  // Helpers for parameter name slicing
  private type NextColon[Str <: String, I <: Int, Len <: Int] = FindCharFrom[':', Str, I, Len]
  private type NameEnd[Str <: String, Start <: Int, Len <: Int]  = FindCharFrom['/', Str, Start, Len]
  private type NameQEnd[Str <: String, Start <: Int, Len <: Int]  = FindCharFrom['&', Str, Start, Len]

  type Traverse[Str <: String, State <: ParseState, I <: Int, Len <: Int, Acc <: Tuple] <: Tuple =
    (State, NextColon[Str, I, Len]) match
      case (_, Res[Len]) => Acc // will be reverse order
      case (PathPart, Err[q]) => Traverse[Str, QueryPart, S[q], Len, Acc]
      case (PathPart, Res[c]) => NameEnd[Str, S[c], Len] match
        case Res[e] => Traverse[Str, PathPart, e, Len, Path[Substring[Str, S[c], e]] *: Acc]
        case Err[q] => Traverse[Str, QueryPart, S[q], Len, Path[Substring[Str, S[c], q]] *: Acc]
      case (QueryPart, Res[c]) => NameQEnd[Str, S[c], Len] match
        case Res[e] => Traverse[Str, QueryPart, e, Len, Query[Substring[Str, S[c], e]] *: Acc]

  // Build a tuple of String types with the same arity as Names
  type TypesOf[Names <: Tuple] = Tuple.Map[Names, [X] =>> X match {
    case Path[?] => String
    case Query[?] => Seq[String]
  }]
  type NamesOf[Names <: Tuple] = Tuple.Map[Names, [X] =>> X match {
    case Path[t] => t
    case Query[t] => t
  }]
  type Spread[Names <: Tuple] = NamedTuple[NamesOf[Names], TypesOf[Names]]
end ParamParsers

@main
def testMatch =
  import http.*

  routes:
    http get "/hello/:name" in:
      s"Hello ${params.name}!"
    http get "/foo/:a/bar/:g" in:
      s"Hello ${params.a}! You said: ${params.g}!"
    http get "/posts/:id?:title&:author" in:
      s"Post ${params.id} with query title=${params.title}&author=${params.author}!"

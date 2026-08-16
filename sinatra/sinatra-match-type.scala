import scala.language.experimental.modularity

import scala.compiletime.ops.string.*
import scala.compiletime.ops.int.S
import NamedTuple.AnyNamedTuple
import NamedTuple.NamedTuple
import ParamParsers.ParamsOf
import scala.util.chaining.*
import java.net.URI

object http:

  object api:

    infix def get(pattern: String): GetBuilder(pattern) = GetBuilder(pattern)

  class GetBuilder(tracked val pattern: String):
    type Parsed = ParamsOf[pattern.type]
    infix def apply[R](body: Params[Parsed] ?=> R)(using RoutesBuilder): ExchangeBuilder[R] =
      ExchangeBuilder("GET", pattern, body).tap(summon[RoutesBuilder].register(_))

  class Params[T <: AnyNamedTuple](raw: Map[String, Any]) extends Selectable:
    type Fields = T
    def selectDynamic(name: String): Any =
      raw.get(name)

  def params(using params: Params[?]): params.type = params

  def routes(body: RoutesBuilder ?=> Unit): RoutesBuilder =
    val builder = RoutesBuilder()
    body(using builder)
    builder

  class RoutesBuilder:
    private val _routes = scala.collection.mutable.ListBuffer.empty[ExchangeBuilder[?]]
    def register[R](exchange: ExchangeBuilder[R]): Unit =
      _routes += exchange

  // stubbed, it should use the ctx pattern to match against incoming requests
  class ExchangeBuilder[R](
      val method: String,
      val pattern: String,
      val body: (Params[ParamsOf[pattern.type]]) ?=> R
  ):
    /** inspect the URI and match against the pattern */
    def matches(uri: URI): Option[Map[String, Any]] = ???
    def eval(uri: URI): Option[R] = matches(uri).map: rawParams =>
      body(using Params(rawParams))

object ParamParsers:
  import Result.{Res, Qry}
  import ParseState.{PathPart, QueryPart}
  import Name.{Path, Query}

  type ParamsOf[P <: String] =
    Spread[Traverse[P, PathPart, 0, Length[P], EmptyTuple]]

  type Spread[Parts <: Tuple] = NamedTuple[NamesOf[Parts], TypesOf[Parts]]

  type NamesOf[Parts <: Tuple] = Tuple.Map[Parts, [X] =>> X match {
    case Path[t] => t
    case Query[t] => t
  }]
  type TypesOf[Parts <: Tuple] = Tuple.Map[Parts, [X] =>> X match {
    case Path[?] => String
    case Query[?] => Seq[String]
  }]

  enum Result:
    case Res[T]()
    case Qry[E]()

  enum Name:
    case Path[T <: String]()
    case Query[T <: String]()

  enum ParseState:
    case PathPart()
    case QueryPart()

  // Helper boolean: whether index I is at end of string Str
  type AtEnd[I <: Int, EoL <: Int] = scala.compiletime.ops.any.==[I, EoL]

  // Find next occurrence of character C in Str, starting at index I (or Length[Str] if none)
  type FindCharFrom[C <: Char, Str <: String, I <: Int, EoL <: Int] <: Result =
    AtEnd[I, EoL] match
      case true  => Res[EoL]
      case false => CharAt[Str, I] match
        case '?' => Qry[I]
        case C => Res[I]
        case _ => FindCharFrom[C, Str, S[I], EoL]

  // Helpers for parameter name slicing
  private type NextColon[Str <: String, I <: Int, EoL <: Int] =
    FindCharFrom[':', Str, I, EoL]
  private type NextSlash[Str <: String, Start <: Int, EoL <: Int] =
    FindCharFrom['/', Str, Start, EoL]
  private type NextAmp[Str <: String, Start <: Int, EoL <: Int] =
    FindCharFrom['&', Str, Start, EoL]

  type Traverse[
        Str <: String,
        State <: ParseState,
        I <: Int,
        EoL <: Int,
        Acc <: Tuple
  ] <: Tuple =
    (State, NextColon[Str, I, EoL]) match
      case (_, Res[EoL]) => // found EoL before `:`
        Tuple.Reverse[Acc] // ensure same order as the pattern string
      case (PathPart, Qry[q]) => // found `?` before `:`
        Traverse[Str, QueryPart, S[q], EoL, Acc]
      case (PathPart, Res[c]) => // found `:` in path section
        NextSlash[Str, S[c], EoL] match
          case Res[e] => // found next `/` or EOF (also end of name)
            Traverse[Str, PathPart, e, EoL, Path[Substring[Str, S[c], e]] *: Acc]
          case Qry[q] => // found `?` (also end of name)
            Traverse[Str, QueryPart, S[q], EoL, Path[Substring[Str, S[c], q]] *: Acc]
      case (QueryPart, Res[c]) => // found `:` in query section
        NextAmp[Str, S[c], EoL] match
          case Res[e] => // found next `&` or EOF (also end of name)
            Traverse[Str, QueryPart, e, EoL, Query[Substring[Str, S[c], e]] *: Acc]

end ParamParsers

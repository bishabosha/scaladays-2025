import scala.language.experimental.modularity
import scala.compiletime.ops.string.*
import sttp.tapir.*
import sttp.tapir.server.netty.sync.NettySyncServer
import NamedTuple.AnyNamedTuple
import NamedTuple.NamedTuple

@main
def test =
  val helloWorldEndpoint = endpoint.get.in("hello" / path[String]("name"))
    .out(stringBody)
    .handleSuccess(name => s"Hello, $name!")

  NettySyncServer()
    .port(8080)
    .addEndpoint(helloWorldEndpoint)
    .startAndWait()

def routes(body: => Unit) = ()

class GetBuilder(tracked val path0: String):
  infix def in(body: (ctx: Ctx(path0)) ?=> Unit): Unit = body(using ctx = Ctx(path0))

class Ctx(tracked val path: String):
  val params: Params(path) = Params(path)

class Params(tracked val path: String) extends Selectable:
  type Fields = ParamsOf[path.type]
  def selectDynamic(name: String): Any = ???

object http:
  infix def get(path: String): GetBuilder(path) = GetBuilder(path)

def params(using ctx: Ctx): ctx.params.type = ctx.params

type ParamsOf[P <: String] =
  NamedTuple[Substring[P, 8, 12] *: EmptyTuple, String *: EmptyTuple]

@main
def testMatch =
  routes:
    http get "/hello/:name" in:
      s"Hello ${params.name}!"
    http get "/hello/:name" in: (ctx: Ctx("/hello/:name")) ?=>
      s"Hello ${params(using ctx).name}!"

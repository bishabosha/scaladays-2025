import sttp.tapir.*
import sttp.tapir.server.netty.sync.NettySyncServer

@main
def test =
  val helloWorldEndpoint = endpoint.get.in("hello" / path[String]("name"))
    .out(stringBody)
    .handleSuccess(name => s"Hello, $name!")

  NettySyncServer()
    .port(8080)
    .addEndpoint(helloWorldEndpoint)
    .startAndWait()

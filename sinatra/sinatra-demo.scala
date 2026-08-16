import http.*
import http.api.*

@main
def sinatra =
  routes:
    get("/hello/:name"):
      s"Hello ${params.name}!"
    get("/foo/:a/bar/:g"):
      s"Hello ${params.a}! You said: ${params.g}!"
    get("/posts/:id?:title&:author"):
      s"Post ${params.id} with query title=${params.title}&author=${params.author}!"

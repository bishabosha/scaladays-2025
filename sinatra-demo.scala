import http.*

@main
def sinatra =
  routes:
    http get "/hello/:name" in:
      s"Hello ${params.name}!"
    http get "/foo/:a/bar/:g" in:
      s"Hello ${params.a}! You said: ${params.g}!"
    http get "/posts/:id?:title&:author" in:
      s"Post ${params.id} with query title=${params.title}&author=${params.author}!"

//> using platform scala-js
//> using dep "com.raquo::laminar::17.2.1"
//> using dep org.scala-js::scalajs-dom::2.8.1
//> using options -Wunused:all
//> using jsVersion "1.19.0"

import com.raquo.laminar.api.L.*
import org.scalajs.dom

case class Form(zip: String, city: String)

val formVar = VarLenses(Form("", ""))

def zipField = input(
  placeholder("12345"),
  maxLength(5),
  controlled(
    value <-- formVar.zip.view,
    onInput.mapToValue.filter(_.forall(Character.isDigit)) --> formVar.zip.updater
  )
)

def cityField = input(
  placeholder("San Francisco"),
  controlled(
    value <-- formVar.city.view,
    onInput.mapToValue --> formVar.city.updater
  )
)

def page = form(
  onSubmit
    .preventDefault
    .mapTo(formVar.baseVar.now()) --> (form => dom.window.alert(form.toString())),
  p(
    label("Zip code: "),
    zipField,
    button(
      tpe := "button",
      "Set SF zip code",
      onClick.mapTo("94110") --> formVar.zip.updater
    )
  ),
  p(
    label("City: "),
    cityField,
    button(
      tpe := "button",
      "Set SF city",
      onClick.mapTo("San Francisco") --> formVar.city.updater
    )
  ),
  p(
    "Your zip code: ",
    text <-- formVar.zip.view
  ),
  p(
    "Your city: ",
    text <-- formVar.city.view
  ),
  button(typ("submit"), "Submit")
)

def styles = modSeq(
  maxWidth := "400px",
  margin := "0 auto",
)

@main def view: Unit = {
  render(
    dom.document.body,
    div(
      styles,
      h1("Laminar Form Example"),
      page
    )
  )
}

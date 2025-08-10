object implicits {
  sealed trait Nat
  case object Zero extends Nat
  case class Succ[N <: Nat](n: N) extends Nat

  type _0 = Zero.type
  type S[N <: Nat] = Succ[N]

  type _1 = S[_0]
  type _2 = S[_1]
  type _3 = S[_2]
  type _4 = S[_3]

  trait <[A <: Nat, B <: Nat]

  object < {
    implicit def ltBasic[B <: Nat]: <[_0, Succ[B]] = ???
    implicit def inductive[A <: Nat, B <: Nat](implicit lt: <[A, B]): <[Succ[A], Succ[B]] = ???
    def apply[A <: Nat, B <: Nat](implicit lt: <[A, B]): <[A, B] = lt
  }

  def test =
    <[_0, _1] // Should compile
    <[_1, _2] // Should compile
    <[_1, _4] // Should compile
    // <[_4, _0] // does not compile, as expected
    // <[_4, _2] // does not compile, as expected
}

object matchTypes {
  import scala.compiletime.ops.int.<
  object lt {
    def apply[A <: Int, B <: Int](using ev: A < B =:= true): ev.type = ev
  }

  def test =
    lt[0, 1] // Should compile
    lt[1, 2] // Should compile
    lt[1, 4] // Should compile
    // lt[4, 0] // does not compile, as expected
    // lt[4, 2] // does not compile, as expected
}

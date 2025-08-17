import scala.compiletime.ops.int.S
import refined.*
import predicates.*

object refined:
  infix opaque type Refined[A, F[_ <: A] <: Boolean] <: A = A

  object Refined:
    case class DynamicTest[A, F[_ <: A] <: Boolean](test: (a: A) => F[a.type])
    def dyn[A](a: A)[F[_ <: A] <: Boolean](using tester: DynamicTest[A, F]): Option[Refined[A, F]] =
      if tester.test(a) then Some(a)
      else None

    inline implicit def apply[A, F[_ <: A] <: Boolean](a: A)(using inline ev: F[a.type] =:= true): Refined[A, F] =
      a


object predicates:
  import scala.compiletime.ops.int.>=
  import scala.compiletime.ops.int.<=
  import scala.compiletime.ops.string.Length

  inline given [Lim <: Int: ValueOf] => Refined.DynamicTest[String, MaxChars[Lim]](
    a => (a.length <= valueOf[Lim]).asInstanceOf[MaxChars[Lim][a.type]]
  )

  type Positive[A <: Int] <: Boolean = A match
    case S[?] => true
    case _ => false

  type Min[Lim <: Int] = [A <: Int] =>> A >= Lim

  type MaxChars[Lim <: Int] = [A <: String] =>> Length[A] <= Lim

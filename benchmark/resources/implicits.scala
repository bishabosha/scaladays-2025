sealed trait HList
case object HNil extends HList
case class ::[H, T <: HList](head: H, tail: T) extends HList

type HNil = HNil.type

object HList {
  trait Last[L <: HList] { type Out }
  type Aux[L <: HList, O] = Last[L] { type Out = O }
  implicit def lastSingle[H]: Aux[H :: HNil, H] = new Last[H :: HNil] { type Out = H }
  implicit def lastInductive[H, T <: HList](implicit tailLast: Last[T]): Aux[H :: T, tailLast.Out] =
    new Last[H :: T] { type Out = tailLast.Out }

  def isLast[X, T <: HList](implicit last: Aux[T, X]): Unit = ()
}

object Example {
  type Foo =
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    Int ::
    String ::
    HNil

  def test = HList.isLast[String, Foo]
}

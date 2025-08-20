sealed trait HList
case object HNil extends HList
case class ::[H, T <: HList](head: H, tail: T) extends HList

object HList {
  trait Last[L <: HList] { type Out }
  type IsLast[X, L <: HList] = Last[L] { type Out = X }
  implicit def base[H]: IsLast[H, H :: HNil.type] =
    new Last[H :: HNil.type] { type Out = H }
  implicit def inductive[H, T <: HList](implicit rest: Last[T]): IsLast[rest.Out, H :: T] =
    new Last[H :: T] { type Out = rest.Out }
  def isLast[X, L <: HList](implicit last: IsLast[X, L]): Unit = ()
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
    String ::
    HNil.type

  def test = HList.isLast[String, Foo]
}

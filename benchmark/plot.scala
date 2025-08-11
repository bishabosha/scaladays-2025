import org.knowm.xchart._
import scala.jdk.CollectionConverters._

object BenchmarkPlot {
  final case class Result(label: String, score: Double, error: Double)

  @main def showPlot(): Unit = {
    val data = List(
      Result("newMatchTypes",      90004382.060, 2932311.963),
      Result("newMatchTypesSmall", 53760537.243,  947304.178),
      Result("oldImplicits",       870727560.040, 2836508.667),
      Result("oldImplicitsSmall",  156354774.960, 1231828.365)
    )

    // Grouped bar chart: implementation vs size
    val impls = List("newMatchTypes", "oldImplicits")

    val fullMap  = data.filterNot(_.label.endsWith("Small")).map(r => r.label -> r).toMap
    val smallMap = data.filter(_.label.endsWith("Small")).map(r => r.label.stripSuffix("Small") -> r).toMap

    val chart = new CategoryChartBuilder()
      .width(900).height(600)
      .title("HList Last Derivation Bench (ns/op, lower is better)")
      .xAxisTitle("Implementation").yAxisTitle("ns/op")
      .build()

    chart.getStyler.setLegendVisible(true)
    chart.addSeries("Full",  impls.asJava, impls.map(i => java.lang.Double.valueOf(fullMap(i).score)).asJava)
    chart.addSeries("Small", impls.asJava, impls.map(i => java.lang.Double.valueOf(smallMap(i).score)).asJava)

    // Print table + derived metrics
    println("Benchmark                          avg (ns/op)        error (ns)")
    data.foreach { r =>
      println(f"${r.label}%-30s ${r.score}%,15.3f  ±${r.error}%,12.3f")
    }

    val speedupFull  = fullMap("oldImplicits").score / fullMap("newMatchTypes").score
    val speedupSmall = smallMap("oldImplicits").score / smallMap("newMatchTypes").score
    val scaleNew  = fullMap("newMatchTypes").score / smallMap("newMatchTypes").score
    val scaleOld  = fullMap("oldImplicits").score / smallMap("oldImplicits").score

    println(f"\nSpeedup (old/new) Full : $speedupFull%.2fx")
    println(f"Speedup (old/new) Small: $speedupSmall%.2fx")
    println(f"Scaling Full/Small new : $scaleNew%.2fx")
    println(f"Scaling Full/Small old : $scaleOld%.2fx")

    new SwingWrapper(chart).displayChart()
  }
}

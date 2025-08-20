import org.knowm.xchart._
import scala.jdk.CollectionConverters._

object BenchmarkPlot {
  final case class Result(label: String, score: Double, error: Double)

  @main def showPlot(): Unit = {
    val data = List(
      Result("matchTypes",      79141773.750, 740331.847),
      Result("matchTypesSmall", 48709989.623,  666858.975),
      Result("implicits",       923496092.400, 5047578.413),
      Result("implicitsSmall",  166655253.320, 1480228.366)
    )

    // Grouped bar chart: implementation vs size
    val impls = List("matchTypes", "implicits")

    val fullMap  = data.filterNot(_.label.endsWith("Small")).map(r => r.label -> r).toMap
    val smallMap = data.filter(_.label.endsWith("Small")).map(r => r.label.stripSuffix("Small") -> r).toMap

    val chart = new CategoryChartBuilder()
      .width(900).height(600)
      .title("HList Last Derivation Bench (ms/op, lower is better)")
      .xAxisTitle("Implementation").yAxisTitle("ms/op")
      .build()

    chart.getStyler.setLegendVisible(true)
    chart.addSeries("n = 100",  impls.asJava, impls.map(i => java.lang.Double.valueOf(fullMap(i).score / 1_000_000.0)).asJava)
    chart.addSeries("n = 50", impls.asJava, impls.map(i => java.lang.Double.valueOf(smallMap(i).score / 1_000_000.0)).asJava)

    // Print table + derived metrics
    println("Benchmark                          avg (ns/op)        error (ns)")
    data.foreach { r =>
      println(f"${r.label}%-30s ${r.score}%,15.3f  ±${r.error}%,12.3f")
    }

    val speedupFull  = fullMap("implicits").score / fullMap("matchTypes").score
    val speedupSmall = smallMap("implicits").score / smallMap("matchTypes").score
    val scaleNew  = fullMap("matchTypes").score / smallMap("matchTypes").score
    val scaleOld  = fullMap("implicits").score / smallMap("implicits").score

    println(f"\nSpeedup (old/new) Full : $speedupFull%.2fx")
    println(f"Speedup (old/new) Small: $speedupSmall%.2fx")
    println(f"Scaling Full/Small new : $scaleNew%.2fx")
    println(f"Scaling Full/Small old : $scaleOld%.2fx")

    new SwingWrapper(chart).displayChart()
  }
}

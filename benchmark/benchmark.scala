package bench

import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.BenchmarkMode
import org.openjdk.jmh.annotations.Fork
import org.openjdk.jmh.annotations.Measurement
import org.openjdk.jmh.annotations.Mode
import org.openjdk.jmh.annotations.OutputTimeUnit
import org.openjdk.jmh.annotations.Scope
import org.openjdk.jmh.annotations.State
import org.openjdk.jmh.annotations.Warmup

import java.util.concurrent.TimeUnit

object Benchmarks {
  @State(Scope.Benchmark)
  class ConcreteSetup extends SetupClasspath(
    sys.props("java.class.path"),
    Map(
      "implicits"   -> Seq(os.pwd / "resources"/"implicits.scala"),
      "match-types" -> Seq(os.pwd / "resources"/"match-types.scala")
    )
  )
}

@BenchmarkMode(Array(Mode.AverageTime))
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 25, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 50, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(0)
class Benchmarks {
  @Benchmark
  def oldImplicits(state: Benchmarks.ConcreteSetup): Unit = {
    state.Compiler.run("implicits")
  }
  @Benchmark
  def newMatchTypes(state: Benchmarks.ConcreteSetup): Unit = {
    state.Compiler.run("match-types")
  }
}

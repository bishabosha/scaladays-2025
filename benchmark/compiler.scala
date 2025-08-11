package bench

import dotty.tools.dotc.Driver
import dotty.tools.dotc.core.Contexts.Context
import dotty.tools.io.AbstractFile
import dotty.tools.io.Path
import dotty.tools.io.PlainFile

trait SetupClasspath(val classpath: String, files: Map[String, Seq[os.Path]]):
  val sources: Map[String, List[AbstractFile]] =
    files.map(
      (n, fs) =>
        n -> fs.map(f => PlainFile.apply(Path(f.toNIO))).toList
    )

  object Compiler extends Driver:
    override def sourcesRequired: Boolean = false
    def run(key: String): Unit =
      val ictx = initCtx
      val args = Array("--classpath", classpath, "-Ystop-after:erasure")
      setup(args, ictx).map(_(1)).getOrElse(ictx) match
        case given Context =>
          val cmp = newCompiler
          doCompile(cmp, sources(key))

import org.ekrich.config.{
  ConfigFactory,
  ConfigParseOptions,
  ConfigRenderOptions
}
import java.io.{File, PrintStream}
import scala.util.control.NonFatal

/**
 * Prints a .conf file, resolved, as JSON: the adapter of the HOCON conformance
 * suite.
 */
object HoconJson {
  def main(args: Array[String]): Unit = {
    val json =
      try
        // a missing include that is not optional is an error, as the specification says
        ConfigFactory
          .parseFile(
            new File(args(0)),
            ConfigParseOptions.defaults.setAllowMissing(false)
          )
          .resolve()
          .root
          .render(ConfigRenderOptions.concise)
      catch {
        case e @ (NonFatal(_) | _: StackOverflowError) =>
          System.err.println(e)
          sys.exit(1)
      }
    // UTF-8 whatever the locale; a lone surrogate has no UTF-8 form, so it
    // goes out as the JSON escape it came in as
    val out = new StringBuilder
    var i = 0
    while (i < json.length) {
      val c = json.charAt(i)
      if (Character.isHighSurrogate(c) && i + 1 < json.length && Character
            .isLowSurrogate(json.charAt(i + 1))) {
        i += 1
        out.append(c).append(json.charAt(i))
      } else if (Character.isSurrogate(c)) out.append("\\u%04x".format(c.toInt))
      else out.append(c)
      i += 1
    }
    new PrintStream(System.out, true, "UTF-8").println(out)
  }
}

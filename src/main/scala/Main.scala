import scala.io.Source
import scala.util.matching.Regex

@main
def parseJson(): Unit = {
    val jsonLines = Source.fromFile("src/test/scala/resources/tests/step1/valid.json").getLines.toList.map(_.trim)

    trait JsonValue[T] {
        def mapify(value: String): Map[String, T]
    }

    def parseJsonString(value: String) = {

    }

    case class JsonObject(value: String)
    case class JsonString(value: String)
    case class JsonNumber(value: String)
    case class JsonArray(value: String)
    case class JsonBool(value: String)
    case class JsonNull(value: String)
    jsonLines.map(println)
    println(jsonLines(0).head)
    println(jsonLines(0).last)
}

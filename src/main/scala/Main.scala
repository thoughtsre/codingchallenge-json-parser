
import lib.helper
import lib.JsonParserExceptions.*
import lib.JsonParser

@main
def parseJson(filename: String): Unit = {
    
    val jsonString = helper.loadJson(filename)

    println(jsonString)

    try {
        val parseResult = JsonParser(jsonString)
        println(parseResult)
    } catch {
        case e: NotAJSONException => sys.exit(1)
    }

}

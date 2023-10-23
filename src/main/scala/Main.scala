
import lib.helper
import lib.JsonParserExceptions._
import lib.JsonParser
import java.io.File

@main
def parseJson(): Unit = {
    
    val filename = "src/test/scala/resources/test/pass0.json"
    val jsonString = helper.loadJson(filename)

    try {
        val parseResult = JsonParser(jsonString)
        println(parseResult)
    } catch {
        case e: NotAJSONException => sys.exit(1)
    }
    
//    val allFiles = (new File("src/test/scala/resources/test")
//        .listFiles
//        .filter(_.isFile)
//        .filter(_.getName.endsWith("json"))
//        .toList
//        )
//
//    def tryParseJson(f: File): Tuple2[String, Boolean] = {
//        val isFail = f.getName.startsWith("fail")
//        val str = helper.loadJson(f.toString)
//
//        println(str)
//
//        if (isFail) {
//            println(s"${f.toString} should fail")
//        } else {
//            println(s"${f.toString} should pass")
//        }
//
//        try {
//            JsonParser(str)
//        } catch {
//            case _ => if (isFail) {
//                println("Should fail. Has failed.")
//                return (f.getName, true)
//            } else {
//                println("Should pass. Has failed.")
//                return (f.getName, false)
//            }
//        }
//
//        if (isFail) {
//            println("Should fail. Has passed.")
//            (f.getName, false)
//        } else {
//            println("Should pass. Has passed.")
//            (f.getName, true)
//        }
//
//    }
//    println(allFiles)
//    val states = allFiles.map(tryParseJson)//.foreach(s => assert(s, s"value: $s"))
    
//    states.foreach(println)

}

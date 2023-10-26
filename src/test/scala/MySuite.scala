import org.scalatest.funsuite.AnyFunSuite
import lib.JsonParser
import lib.helper
import lib.JsonParserExceptions._
import java.io.File
import scala.util.matching.Regex
import org.scalactic.Prettifier.default

class JsonSuite extends AnyFunSuite {
    
    test("Success JSON should not throw while failed JSON should throw") {
        
        val allFiles = (new File("src/test/scala/resources/test")
            .listFiles
            .filter(_.isFile)
            .filter(_.getName.endsWith("json"))
            .toList
            .sorted
            )
        
        val nTests: Int = allFiles.length
        
        println(s"$nTests files to test.")
        
        def tryParseJson(f: File): (String, Boolean, String) = {
            val isFail = f.getName.startsWith("fail")
            val str = helper.loadJson(f.toString)
            
            println(s"Parsing ${f.getName}")
            
            if (isFail) {
                println(s"${f.toString} should fail")
            } else {
                println(s"${f.toString} should pass")
            }
            
            try {
                JsonParser(str)
            } catch {
                case _ => if (isFail) {
                    println("Should fail. Has failed.")
                    return (f.getName, true, str)
                } else {
                    println("Should pass. Has failed.")
                    return (f.getName, false, str)
                }
            }
            
            if (isFail) {
                println("Should fail. Has passed.")
                (f.getName, false, str)
            } else {
                println("Should pass. Has passed.")
                (f.getName, true, str)
            }
            
        }
        
        allFiles.map(f => tryParseJson(f)).foreach((n, b, s) => assert(b, s"$n: $s"))
        
    }
}
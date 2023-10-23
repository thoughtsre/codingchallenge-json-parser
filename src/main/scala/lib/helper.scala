package lib

import scala.io.Source

object helper {
    
    def loadJson(filename: String): String = {
        val jsonLines = Source.fromFile(filename).getLines.toList.map(_.trim).mkString
        
        try {
            assert(jsonLines.length > 0)
        } catch {
            case e: AssertionError => {
                println("File is empty!")
                sys.exit(1)
            }
        }
        
        escape_backslash(jsonLines)
    }
    
    def escape_backslash(s: String): String = {
        val regex_expr = "(?<!\\\\)\\\\(?!(\\\\|[bnfrt]|u\\w{4}|\"))"
        
        s.replaceAll(regex_expr, "\\\\\\\\")
    }
    
}

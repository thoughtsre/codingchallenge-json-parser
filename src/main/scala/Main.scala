import scala.util.parsing.combinator.*
import lib.helper

@main
def parseJson(): Unit = {
    
    sealed trait Json
    final case class JsonNull(nullval: Null) extends Json
    final case class JsonString(str: String) extends Json
    final case class JsonBoolean(bool: Boolean) extends Json
    final case class JsonNumber(num: BigDecimal) extends Json
    final case class JsonArray(elems: List[Json]) extends Json
    final case class JsonObject(obj: List[(String, Json)]) extends Json
    
    object JsonParser extends JavaTokenParsers {
        def rawStr: Parser[Json] = (jObj
            | jArr
            | "true" ^^ { _ => JsonBoolean(true) }
            | "false" ^^ ( _ => JsonBoolean(false))
            | "null" ^^ { _ => JsonNull(null) }
            | stringLiteral ^^ JsonString
            | floatingPointNumber ^^ { s => JsonNumber(BigDecimal(s))}
        )
        
        def jObj: Parser[JsonObject] = "{"~>!repsep(jItem, ",")<~!"}" ^^ JsonObject
        
        def jItem: Parser[(String, Json)] = stringLiteral~"""\s?:\s?""".r ~ rawStr ^^ {
            case (k~_)~v => k->v
        }
        
        def jArr: Parser[JsonArray] = "["~>!repsep(rawStr, ",")<~!"]" ^^ JsonArray
        
        def apply(in: String): Json = {
            parseAll(rawStr, in) match {
                case Success(result, _) => result match {
                    case JsonObject(_) => result
                    case JsonArray(_) => result
                    case _ => {
                        print(result)
                        println("Not a valid JSON. Should either be an Object or Array")
                        sys.exit(1)
                    }
                }
                case NoSuccess(msg, next) => {
                    scala.sys.error(msg + ". " + next.pos + ". " + next.source + ". " + next.first + "-->" + next.rest.first)
                    sys.exit(1)
                }
            }
        }

    }
    
    trait JsonMapper[T] {
        def mapify(value: T): Any
    }

    object JsonMapper {
        def mapify[T](value: T)(implicit mapper: JsonMapper[T]): Any = mapper.mapify(value)

        def apply[T](implicit mapper: JsonMapper[T]) = mapper
    }

    implicit class JsonEnrichment[T](value: T) {
        def toMappedVals(implicit mapper: JsonMapper[T]) = mapper.mapify(value)
    }

    implicit object JsonOverallMapper extends JsonMapper[Json] {
        def mapify(value: Json) = value match {
            case obj: JsonObject => JsonObjectMapper.mapify(obj)
            case arr: JsonArray => JsonArrayMapper.mapify(arr)
            case nullval: JsonNull => JsonNullMapper.mapify(nullval)
            case num: JsonNumber => JsonNumberMapper.mapify(num)
            case bool: JsonBoolean => JsonBooleanMapper.mapify(bool)
            case str: JsonString => JsonStringMapper.mapify(str)
        }
    }

    implicit object JsonNullMapper extends JsonMapper[JsonNull] {
        def mapify(value: JsonNull): Null = value.nullval
    }

    implicit object JsonStringMapper extends JsonMapper[JsonString] {
        def mapify(value: JsonString): String = value.str
    }

    implicit object JsonBooleanMapper extends JsonMapper[JsonBoolean] {
        def mapify(value: JsonBoolean): Boolean = value.bool
    }

    implicit object JsonNumberMapper extends JsonMapper[JsonNumber] {
        def mapify(value: JsonNumber): BigDecimal = value.num
    }

    implicit object JsonObjectMapper extends JsonMapper[JsonObject] {
        def mapify(value: JsonObject): Map[String, Any] = value.obj.map((k, v) => (k, v.toMappedVals)).toMap
    }

    implicit object JsonArrayMapper extends JsonMapper[JsonArray] {
        def mapify(value: JsonArray): List[Any] = value.elems.map(e => e.toMappedVals)
    }
    
    val stepNumber: Int = 4
    val jsonName: String = "valid2"
    
//    val currentFilename: String = s"src/main/scala/resources/step${stepNumber}/${jsonName}.json"
    
    /*
    The JSON looks like this:
        {"key": "value","key-n": 101,"key-o": {"inner key": "inner value"},"key-l": ["list value"]}
     */
    val currentFilename: String = s"src/test/scala/resources/test/pass0.json"
    
    val jsonString = helper.loadJson(currentFilename)
    println(jsonString)
    
    val parseResult = JsonParser(jsonString)
    
    println(parseResult)
    
    
    /*
    The output looks like this:
        JsonObject(
            List(("key",JsonString("value")),
                ("key-n",JsonNumber(101)),
                ("key-o",JsonObject(List(("inner key",JsonString("inner value"))))),
                ("key-l",JsonArray(List(JsonString("list value"))))
            )
        )
     */
    
    val mappedResult = parseResult.toMappedVals

    println(mappedResult)
    
//    val mapifyResult = mapify(parseResult)
//
//    println(parseResult)
//    println(mapifyResult)
//
//    val circeParseResult = parse(jsonString)
//
//    println(circeParseResult.getOrElse(Json.Null))
    
}

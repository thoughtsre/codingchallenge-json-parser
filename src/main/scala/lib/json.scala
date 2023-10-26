package lib

import scala.util.parsing.combinator.*
import scala.util.matching.Regex

sealed trait Json

final case class JsonNull(nullval: Null) extends Json

final case class JsonString(str: String) extends Json

final case class JsonBoolean(bool: Boolean) extends Json

final case class JsonNumber(num: BigDecimal) extends Json

final case class JsonArray(elems: List[Json]) extends Json

final case class JsonObject(obj: List[(String, Json)]) extends Json

object JsonParserExceptions {
    class NotAJSONException extends RuntimeException
}

import JsonParserExceptions.*

import scala.collection.immutable.List

object JsonParser extends JavaTokenParsers {
    
    val maxArrayNesting: Int = 20
    
    def rawStr: Parser[Json] = (jObj
        | jArr
        | "true" ^^ { _ => JsonBoolean(true) }
        | "false" ^^ (_ => JsonBoolean(false))
        | "null" ^^ { _ => JsonNull(null) }
        | stringLiteral ^^ { s => stringsNoIllegalEscape(s) }
        | floatingPointNumber ^^ { s => numbersNoLeadingZeros(s) }
        )
    
    def numbersNoLeadingZeros(s: String) = {
        
        s.matches("""^0\d+.*""") match {
            case true => {
                println(s"Leading zeros found! $s")
                throw new NotAJSONException
            }
            case false => JsonNumber(BigDecimal(s))
        }
    }
    
    def stringsNoIllegalEscape(s: String) = {
        
        s.matches("\"(\\w*\\W*)*(\\\\(?!([bnfrt\"]|u\\w{4}|\\\\)))(\\w*)*\"$") match {
            case true => {
                println(s"Illegal string escape. $s")
                throw new NotAJSONException
            }
            case false => JsonString(s)
        }
    }
    
    def jObj: Parser[JsonObject] = "{" ~>! repsep(jItem, ",") <~! "}" ^^ JsonObject
    
    def jItem: Parser[(String, Json)] = stringLiteral ~ """\s?:\s?""".r ~ rawStr ^^ {
        case (k ~ _) ~ v => k -> v
    }
    
    def jArr: Parser[JsonArray] = "[" ~>! repsep(rawStr, ",") <~! "]" ^^ JsonArray
    
    def apply(in: String): Json = {
        parseAll(rawStr, in) match {
            case Success(result, _) => result match {

                case JsonObject(_) => result
                case JsonArray(_) => result
                case _ => {
                    print(result)
                    println("Not a valid JSON. Should either be an Object or Array")
                    throw new NotAJSONException
                }
            }
            case NoSuccess(msg, next) => {
                scala.sys.error(msg + ". " + next.pos + ". " + next.source + ". " + next.first + "-->" + next.rest.first)
                throw new NotAJSONException
            }
        }
    }
    
}
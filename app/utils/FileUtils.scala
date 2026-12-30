package utils

import java.io.BufferedInputStream
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

import scala.collection.BufferedIterator

object FileUtils {

  def detectGedcomCharset(path: Path): Charset = {
    val bufferSize = 4096
    val buffer     = new Array[Byte](bufferSize)

    val in        = new BufferedInputStream(Files.newInputStream(path))
    val bytesRead = in.read(buffer)
    in.close()
    val headerBytes = buffer.take(bytesRead)

    // Decode as ASCII-compatible to find CHAR line
    val header = new String(headerBytes, StandardCharsets.ISO_8859_1)

    val charset = header.linesIterator
      .find(_.contains(" CHAR "))
      .map(_.trim)
      .collect {
        case line if line.endsWith("UTF-8")  => StandardCharsets.UTF_8
        case line if line.endsWith("UTF-16") => StandardCharsets.UTF_16
        case line if line.endsWith("ASCII")  => StandardCharsets.US_ASCII
        case line if line.endsWith("ANSEL")  => StandardCharsets.ISO_8859_1 // closest practical match
      }

    charset.getOrElse(StandardCharsets.ISO_8859_1)
  }

  def readGedcomAsString(filePath: String): String = {
    val charset = detectGedcomCharset(Paths.get(filePath))
    val s       = Files.readString(Paths.get(filePath), charset)
    charset.name match {
      case "ISO-8859-1" =>
        AnselDecoder.decode(s)
      case _ => s
    }
  }

  def readGedcomAsIterator(filePath: String): BufferedIterator[String] & AutoCloseable = {
    val charset = detectGedcomCharset(Paths.get(filePath))
    val source  = scala.io.Source.fromFile(filePath, charset.name)

    val lineIterator = charset.name match {
      case "ISO-8859-1" =>
        source.getLines().map { line =>
          AnselDecoder.decode(line)
        }
      case _ =>
        source.getLines()
    }

    new BufferedIterator[String] with AutoCloseable {
      private val underlying = lineIterator.buffered
      def hasNext: Boolean   = underlying.hasNext
      def next(): String     = underlying.next()
      def head: String       = underlying.head
      def close(): Unit      = source.close()
    }
  }

}

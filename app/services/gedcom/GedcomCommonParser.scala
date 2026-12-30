package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import scala.util.matching.Regex

import cats.data.Ior
import models.gedcom.GedcomNode
import models.gedcom.GedcomObject
import utils.FileUtils

@Singleton
class GedcomCommonParser @Inject() () {
  // private val lineRegexp: Regex             = "^([0-9]+)\\s+.*".r
  private val tagAndXrefRegexp: Regex       = "^\\s*[0-9]+\\s+([_A-Za-z]+)\\s*(@([^@]+)@|)\\s*(.+|)".r
  private val level0TagAndXrefRegexp: Regex = "^\\s*0\\s+(?:@([^@]+)@\\s*)?([_A-Za-z]+)(?:\\s(.*))?".r
  private val continuableRegexp: Regex      = "^\\s*[0-9]+\\s+(?:@[^@]+@\\s+)?(CONC|CONT|AUTH|TITL|PUBL|TEXT|SOUR|NOTE).*".r

  private def cleanLine(line: String): String =
    if (continuableRegexp.matches(line)) line
    else line.stripTrailing()

  @SuppressWarnings(Array("org.wartremover.warts.While"))
  def getBlocks(gedcomString: Iterator[String], level: Int = 0): Iterator[(Int, Vector[String])] = {
    Iterator.unfold(gedcomString.map(_.stripLeading()).zip(Iterator.from(1)).buffered) { it =>
      while (it.hasNext && it.head._1.trim.isEmpty) {
        it.next()
        ()
      }

      if (!it.hasNext) {
        None
      } else {
        val (rawLine, lineNo) = it.next()

        val line = cleanLine(rawLine)

        if (!line.startsWith(s"$level"))
          throw new RuntimeException(
            s"Expected block start level $level at line $lineNo, found: $line"
          )

        val b = Vector.newBuilder[String]
        b += line

        while (
          it.hasNext &&
          it.head._1.nonEmpty &&
          !it.head._1.startsWith(s"$level")
        ) {
          b += cleanLine(it.next()._1)
        }

        Some(((lineNo, b.result()), it))
      }
    }
  }

  def getSamplePlaces(
      gedcomPath: String,
      sampleSize: Int,
      separatorOption: Option[String] = None,
      paddingOrderOption: Option[String] = None
  ): Set[List[String]] = {
    val placePattern              = "[ ]*[0-9]+[ ]*PLAC[ ]*(.*)".r
    val gedcomIterator            = FileUtils.readGedcomAsIterator(gedcomPath)
    val uniquePlaces: Set[String] = gedcomIterator
      .collect {
        case placePattern(place) => place.trim
      }
      .take(sampleSize)
      .toSet

    (for {
      separator    <- separatorOption.map(_.head) // convert to char to avoid using .split with a regex
      paddingOrder <- paddingOrderOption
    } yield {
      val splitLines = uniquePlaces.map(_.split(separator).map(_.trim).toList)
      val maxSize    = splitLines.map(_.size).max
      splitLines.map { parts =>
        val padSize = maxSize - parts.size
        if (paddingOrder == "left") {
          List.fill(padSize)("") ++ parts
        } else {
          parts ++ List.fill(padSize)("")
        }
      }
    }).getOrElse(uniquePlaces.map(List(_)))
  }

  final def getTree(gedcomPath: String): GedcomObject = {
    val gedcomIterator = FileUtils.readGedcomAsIterator(gedcomPath)
    GedcomObject(getListNodes(gedcomIterator).toSeq)
  }

  private[gedcom] final def getListNodes(
      gedcomString: Iterator[String],
      level: Int = 0,
      rootLineNumber: Int = 0
  ): Iterator[GedcomNode] = {
    getBlocks(gedcomString, level).map {
      case (lineNumber, block) =>
        val head                     = block.head
        val (xref, tagName, content) = head match {
          case level0TagAndXrefRegexp(xref, tagName, content) =>
            (Option(xref), tagName, Option(content).filter(_.nonEmpty))
          case tagAndXrefRegexp(tagName, _, xref, content) =>
            val newOption = Option(content) match {
              case Some(s) if s.isEmpty => None
              case o                    => o
            }
            (Option(xref), tagName, newOption)
          case _ => throw new RuntimeException(s"Could not find tag in `$head`")
        }
        if (block.tail.nonEmpty) {
          val subTree: Seq[GedcomNode] =
            getListNodes(block.tail.iterator, level + 1, lineNumber + rootLineNumber).toSeq
          GedcomNode(
            line = head,
            lineNumber = lineNumber + rootLineNumber,
            name = tagName,
            level = level,
            xref = xref,
            content = content,
            children = subTree
          )
        } else {
          GedcomNode(
            line = head,
            lineNumber = lineNumber + rootLineNumber,
            name = tagName,
            level = level,
            xref = xref,
            content = content,
            children = Seq.empty[GedcomNode]
          )
        }
    }
  }

  def readTagContent(node: GedcomNode): Ior[List[String], Map[String, String]] = {
    def unescape(content: Option[String]): String = content.getOrElse("").replace("@@", "@")

    val value = node.children
      .foldLeft(unescape(node.content)) { (text, child) =>
        child.name match {
          case "CONC" => text + unescape(child.content)
          case "CONT" => text + "\n" + unescape(child.content)
          case _      => text
        }
      }
      .stripTrailing()

    val result = Map(node.name -> value)

    if (value.isEmpty)
      Ior.Both(List(s"Line ${node.lineNumber}: `${node.line}`. ${node.name} content is missing"), result)
    else Ior.Right(result)
  }

  /* A `NOTE @N1@` pointer to a note record. Inline notes have no xref and are not links */
  def isNoteLink(node: GedcomNode): Boolean = node.name == "NOTE" && node.xref.isDefined

  def readNoteLinks(node: GedcomNode): Seq[String] =
    node.children.filter(isNoteLink).flatMap(_.xref.toList).distinct

  def withoutNoteLinks(node: GedcomNode): GedcomNode =
    node.copy(children = node.children.filterNot(isNoteLink))

  def readChildren(
      parent: Option[GedcomNode],
      supported: Set[String],
      handledElsewhere: Set[String] = Set.empty
  ): Ior[List[String], Map[String, String]] =
    parent.toList
      .flatMap(node => node.children.toList.map(child => (node.name, child)))
      .foldLeft(Ior.right[List[String], Map[String, String]](Map.empty)) {
        case (result, (parentName, child)) if result.right.exists(_.contains(child.name)) =>
          val warning = s"Line ${child.lineNumber}: `${child.line}` in $parentName is repeated and has been ignored"
          result.combine(Ior.Both(List(warning), Map.empty[String, String]))

        case (result, (_, child)) if supported.contains(child.name) =>
          result.combine(readTagContent(child))

        case (result, (_, child)) if handledElsewhere.contains(child.name) =>
          result

        case (result, (parentName, child)) =>
          val warning = s"Line ${child.lineNumber}: `${child.line}` in $parentName is not supported"
          result.combine(Ior.Both(List(warning), Map.empty[String, String]))
      }

  def requireXref(node: GedcomNode, expectedName: String): String =
    (node.name == expectedName, node.xref) match {
      case (true, Some(xref)) => xref
      case (true, None)       => failWithException(node.lineNumber, node.line, "xref is missing")
      case (false, Some(_))   =>
        failWithException(node.lineNumber, node.line, s"tag name is invalid $expectedName is expected")
      case (false, None) =>
        failWithException(
          node.lineNumber,
          node.line,
          s"tag name is invalid $expectedName is expected and xref is missing"
        )
    }

  def failWithException(lineNumber: Int, line: String, reason: String): Nothing =
    throw new RuntimeException(s"line $lineNumber: `$line` $reason")

}

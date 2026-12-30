package services.gedcom

import java.util.Locale
import javax.inject.Inject

import scala.concurrent.duration.DurationInt
import scala.concurrent.Await
import scala.concurrent.ExecutionContext

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import models.gedcom.GedcomNode
import models.gedcom.GedcomPlaceBlock
import models.gedcom.PlaceSubdivisionMapping
import models.gedcom.PlaceSubdivisionMapping.*
import models.journeyCache.UserAnswersKey.*
import models.AuthenticatedRequest
import repositories.JourneyCacheRepository

class GedcomPlaceParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable,
    journeyCacheRepository: JourneyCacheRepository
)(
    implicit ec: ExecutionContext
) {

  def geoCoordinateToDecimal(value: String): Option[Double] = {
    value.trim match {
      case s"$direction$number" if Set("N", "S", "E", "W").contains(direction.toUpperCase(Locale.ENGLISH)) =>
        number.toDoubleOption.map { n =>
          if (direction.equalsIgnoreCase("S") || direction.equalsIgnoreCase("W")) -n
          else n
        }

      case _ => None
    }
  }

  def readPlaceBlock(node: GedcomNode, jobId: String): Ior[Seq[String], Option[GedcomPlaceBlock]] = {
    val placeLine = node.content
    val insee     = node.children.find(_.name == "INSEE").flatMap(_.content).flatMap(_.toIntOption)
    val latitude  = node.children
      .find(_.name == "MAP")
      .flatMap(_.children.find(_.name == "LATI").flatMap(_.content))
      .flatMap(geoCoordinateToDecimal)
    val longitude = node.children
      .find(_.name == "MAP")
      .flatMap(_.children.find(_.name == "LONG").flatMap(_.content))
      .flatMap(geoCoordinateToDecimal)

    val ignoredContent: Seq[String] = node.children
      .filterNot(child => Seq("INSEE", "MAP").contains(child.name) || gedcomCommonParser.isNoteLink(child))
      .map { node =>
        s"Line ${node.lineNumber}: `${node.line}` " +
          s"in Place is not supported"
      }
    val ignoredContentMap = node.children.find(_.name == "MAP").fold(Seq.empty[String]) { mapNode =>
      mapNode.children
        .filterNot(child => Seq("LATI", "LONG").contains(child.name))
        .map { node =>
          s"Line ${node.lineNumber}: `${node.line}` " +
            s"in Place is not supported"
        }
    }

    val place = placeLine
      .filter(_.trim.nonEmpty)
      .map { line =>
        GedcomPlaceBlock(
          gedcomHashIdTable.getPlaceIdFromString(jobId, line),
          line,
          Map.empty,
          insee,
          latitude,
          longitude,
          gedcomCommonParser.readNoteLinks(node)
        )
      }

    (place, ignoredContent ++ ignoredContentMap) match {
      case (Some(block), warnings) if warnings.nonEmpty =>
        Ior.both(warnings, Some(block))
      case (Some(block), _) =>
        Ior.right(Some(block))
      case (None, warnings) if warnings.nonEmpty =>
        Ior.left(warnings)
      case (None, _) =>
        Ior.right(None)
    }
  }

  @SuppressWarnings(Array("org.wartremover.warts.EnumValueOf"))
  def readPlaceLineName(
      places: Seq[GedcomPlaceBlock]
  )(implicit request: AuthenticatedRequest[?]): Seq[GedcomPlaceBlock] = {
    Await.result(
      for {
        maybeSeparator     <- journeyCacheRepository.get(PlacesElementsSeparatorQuestion)
        maybePadding       <- journeyCacheRepository.get(PlacesElementsPaddingQuestion)
        maybeFieldsMapping <- journeyCacheRepository.get(PlacesElementsQuestion)
      } yield {
        (maybeSeparator, maybePadding, maybeFieldsMapping) match {
          case (Some(separator), Some(paddingOrder), Some(fieldsMapping)) =>
            val uniquePlaces    = places.distinctBy(_.id)
            val maxSize         = places.map(_.placeLine.split(separator.separator).length).maxOption.getOrElse(0)
            val fieldsToIndices = fieldsMapping.hierarchy.zipWithIndex.groupMap(_._1)(_._2)

            uniquePlaces.map { place =>
              val subdivisions       = place.placeLine.split(separator.separator).map(_.trim).toSeq
              val padSize            = maxSize - subdivisions.size
              val paddedSubdivisions = if (paddingOrder.padding == "left") {
                List.fill(padSize)("") ++ subdivisions
              } else {
                subdivisions ++ List.fill(padSize)("")
              }

              val namedSubdivisions = fieldsToIndices.map {
                case (fieldType, indices) =>
                  PlaceSubdivisionMapping
                    .valueOf(fieldType) -> indices
                    .map(paddedSubdivisions)
                    .filter(_.trim.nonEmpty)
                    .mkString(separator.separator + " ")
              }

              place.copy(placeDivisions = namedSubdivisions)
            }

          case _ => throw new RuntimeException("Some elements missing from cache")
        }
      },
      2.minutes
    )
  }

  def placeBlocks2Sql(places: Seq[GedcomPlaceBlock], base: Int): Iterator[BatchSql] = {
    val sqlStatement =
      s"""INSERT INTO `genea_place` (`place_id`, `place_lieudit`, `place_ville`, `place_cp`, `place_insee`, `place_departement`, `place_region`, `place_pays`, `place_longitude`, `place_latitude`, `base`)
         |VALUES ({place_id} + @startPlace, {locality}, {town}, {postcode}, {insee}, {subdivision}, {division}, {country}, {longitude}, {latitude}, {base});""".stripMargin

    val parametersGroups = places.iterator.map { data =>
      Seq[NamedParameter](
        "place_id"    -> data.id,
        "base"        -> base,
        "locality"    -> data.placeDivisions.get(Locality),
        "town"        -> data.placeDivisions.get(City),
        "postcode"    -> data.placeDivisions.get(Postcode),
        "insee"       -> data.insee,
        "subdivision" -> data.placeDivisions.get(Subdivision),
        "division"    -> data.placeDivisions.get(Division),
        "country"     -> data.placeDivisions.get(Country),
        "longitude"   -> data.longitude,
        "latitude"    -> data.latitude
      )
    }

    parametersGroups.grouped(100).map { parameters =>
      BatchSql(sqlStatement, parameters.head, parameters.tail*)
    }
  }

}

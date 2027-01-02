package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import scala.collection.concurrent.TrieMap
import scala.concurrent.duration.DurationInt
import scala.concurrent.Await
import scala.concurrent.ExecutionContext
import scala.concurrent.Future

import anorm.BatchSql
import anorm.Row
import anorm.SQL
import anorm.SimpleSql
import config.AppConfig
import models.gedcom.GedcomFamilyBlock
import models.gedcom.GedcomNode
import models.gedcom.GedcomPlaceBlock
import models.gedcom.GedcomSourRecordBlock
import models.AuthenticatedRequest
import models.DatabaseExecutionContext
import play.api.db.Database

@Singleton
class GedcomImportService @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomIndividualParser: GedcomIndividualParser,
    gedcomFamilyParser: GedcomFamilyParser,
    gedcomSourRecordParser: GedcomSourRecordParser,
    gedcomNoteRecordParser: GedcomNoteRecordParser,
    gedcomNoteLinkParser: GedcomNoteLinkParser,
    gedcomRepoRecordParser: GedcomRepoRecordParser,
    gedcomMediaRecordParser: GedcomMediaRecordParser,
    gedcomEventParser: GedcomEventParser,
    gedcomPlaceParser: GedcomPlaceParser,
    gedcomHashIdTable: GedcomHashIdTable,
    config: AppConfig,
    db: Database,
    databaseExecutionContext: DatabaseExecutionContext
)(implicit ec: ExecutionContext) {

  def insertGedcomInDatabase(gedcomPath: String, dbId: Int, jobId: String)(
      implicit request: AuthenticatedRequest[?]
  ): Future[Boolean] = {
    val gedcomObject = gedcomCommonParser.getTree(gedcomPath)
    gedcomHashIdTable.updateJobStatus(jobId, "File parsed")
    val sqlStatements = convertTree2SQL(gedcomObject.nodes, dbId, jobId)

    Future {
      gedcomHashIdTable.updateJobStatus(jobId, "Writing database in progress")
      db.withTransaction { implicit conn =>
        startTransaction.map(_.execute()).toSeq.reduce(_ && _)

        sqlStatements.zipWithIndex.foldLeft(0) {
          case (result, (sql, idx)) =>
            val step =
              if (idx <= 1) 1
              else if (idx <= 100) 10
              else if (idx <= 1000) 100
              else if (idx <= 10000) 1000
              else 10000

            if (idx % step == 0) {
              gedcomHashIdTable.updateJobStatus(jobId, s"$idx sql statements executed"): Unit
            }
            sql.execute().sum + result
        }

        commitTransaction.map(_.execute()).toSeq.reduce(_ && _)
      }
    }(using databaseExecutionContext)
  }

  def startTransaction: Iterator[SimpleSql[Row]] = Iterator(
    SQL("SET FOREIGN_KEY_CHECKS=1").on(),
    SQL("START TRANSACTION").on(),
    SQL("select * from genea_individuals WHERE indi_id > 0 LOCK IN SHARE MODE").on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startIndi FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_individuals'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startEvent FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_events_details'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startFamily FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_familles'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startPlace FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_place'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startSourRecord FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_sour_records'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startSourCitation FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_sour_citations'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startNote FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_notes'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startRepo FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_repository'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startAddress FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_address'"
    ).on(),
    SQL(
      s"SELECT `AUTO_INCREMENT` INTO @startMedia FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '${config.databaseName}' AND TABLE_NAME = 'genea_multimedia'"
    ).on()
  )

  def commitTransaction: Iterator[SimpleSql[Row]] = Iterator(SQL("COMMIT;").on())

  def convertTree2SQL(nodes: Seq[GedcomNode], base: Int, jobId: String)(
      implicit request: AuthenticatedRequest[?]
  ): Iterator[BatchSql] = {
    val indis = nodes
      .filter(_.name == "INDI")
      .flatMap(node => gedcomIndividualParser.readIndiBlock(node, jobId).right)

    val families: TrieMap[Int, GedcomFamilyBlock] = TrieMap.from(
      nodes
        .filter(_.name == "FAM")
        .flatMap(node => gedcomFamilyParser.readFamilyBlock(node, jobId).right.map(fam => fam.id -> fam))
    )

    // Only repositories having a record can be linked, a dangling pointer would break the foreign key
    val repoIds: Map[String, Int] = nodes
      .filter(_.name == "REPO")
      .flatMap(_.xref.toList)
      .map(xref => xref -> gedcomHashIdTable.getRepoIdFromString(jobId, xref))
      .toMap

    val sourRecords: TrieMap[Int, GedcomSourRecordBlock] = TrieMap.from(
      nodes
        .filter(_.name == "SOUR")
        .flatMap(node => gedcomSourRecordParser.readSourRecordBlock(node, jobId).right)
        .map(sour => sour.id -> sour.copy(repo = sour.repoXref.flatMap(repoIds.get)))
    )

    // Only notes having a record can be linked, a dangling pointer would break the foreign key
    val noteIds: Map[String, Int] = nodes
      .filter(_.name == "NOTE")
      .flatMap(_.xref.toList)
      .map(xref => xref -> gedcomHashIdTable.getNoteIdFromString(jobId, xref))
      .toMap

    val noteRecordsSqls = nodes.iterator
      .filter(_.name == "NOTE")
      .flatMap(node => gedcomNoteRecordParser.readNoteRecordBlock(node, jobId).right)
      .grouped(100)
      .map(notes => gedcomNoteRecordParser.gedcomNoteRecordBlock2Sql(notes, base))

    val repoRecordsSqls = nodes.iterator
      .filter(_.name == "REPO")
      .flatMap(node => gedcomRepoRecordParser.readRepoRecordBlock(node, jobId).right)
      .grouped(100)
      .flatMap { repos =>
        gedcomRepoRecordParser.gedcomRepoRecordBlock2Sql(repos, base) ++
          gedcomNoteLinkParser.noteLinks2Sql(
            "rel_repo_notes",
            "repo_id",
            "@startRepo",
            repos.flatMap(repo => repo.noteXrefs.map(repo.id -> _)),
            noteIds
          )
      }

    val mediaRecords = nodes
      .filter(_.name == "OBJE")
      .flatMap(node => gedcomMediaRecordParser.readMediaRecordBlock(node, jobId).right.toList)

    val mediaRecordsSqls = gedcomMediaRecordParser
      .distinctFiles(mediaRecords)
      .grouped(100)
      .flatMap(medias => gedcomMediaRecordParser.gedcomMediaRecordBlock2Sql(medias, base).toList)

    Await.result(
      Future.traverse(indis) { indi =>
        Future {
          indi.famsLinks.foreach { famLink =>
            families.updateWith(famLink) {
              case Some(family) =>
                (family.husb, family.wife, indi.sex) match {
                  case (Some(husbId), _, _) if husbId == indi.id                                 => Some(family)
                  case (_, Some(wifeId), _) if wifeId == indi.id                                 => Some(family)
                  case (Some(husbId), Some(wifeId), _) if wifeId != indi.id && husbId != indi.id =>
                    throw new RuntimeException(
                      s"Family ${family.id} already has both husband and wife defined, cannot add indi ${indi.id} as either"
                    )
                  case (None, _, "M")        => Some(family.copy(husb = Some(indi.id)))
                  case (Some(_), None, "M")  => Some(family.copy(wife = Some(indi.id)))
                  case (_, None, "F")        => Some(family.copy(wife = Some(indi.id)))
                  case (None, Some(_), "F")  => Some(family.copy(husb = Some(indi.id)))
                  case (None, _, _)          => Some(family.copy(husb = Some(indi.id)))
                  case (_, None, _)          => Some(family.copy(wife = Some(indi.id)))
                  case (Some(_), Some(_), _) =>
                    throw new RuntimeException(
                      s"Family ${family.id} already has both husband and wife defined, cannot add indi ${indi.id} as either"
                    )
                }

              case None =>
                if (indi.sex == "F") {
                  Some(
                    GedcomFamilyBlock(
                      famLink,
                      Some(indi.id),
                      None,
                      Set.empty,
                      Seq.empty,
                      None,
                      Seq.empty,
                      Seq.empty,
                      None
                    )
                  )
                } else {
                  Some(
                    GedcomFamilyBlock(
                      famLink,
                      None,
                      Some(indi.id),
                      Set.empty,
                      Seq.empty,
                      None,
                      Seq.empty,
                      Seq.empty,
                      None
                    )
                  )
                }
            }
          }

          indi.famcLinks.foreach { famLink =>
            families.updateWith(famLink) {
              case Some(family) => Some(family.copy(children = family.children + indi.id))
              case None         =>
                Some(GedcomFamilyBlock(famLink, None, None, Set(indi.id), Seq.empty, None, Seq.empty, Seq.empty, None))
            }
          }
        }
      },
      2.minutes
    )

    val indiSqls =
      indis.iterator.grouped(100).flatMap { indis =>
        gedcomIndividualParser.gedcomIndiBlock2Sql(indis, jobId, base) ++
          gedcomEventParser.gedcomIndividualEventBlock2Sql(indis, base, jobId, noteIds) ++
          gedcomNoteLinkParser.noteLinks2Sql(
            "rel_indi_notes",
            "indi_id",
            "@startIndi",
            indis.flatMap(indi => indi.noteXrefs.map(indi.id -> _)),
            noteIds
          )
      }
    val familySqls =
      families.values.iterator.grouped(100).flatMap { families =>
        Iterator.single(gedcomFamilyParser.gedcomFamilyBlock2Sql(families, base)) ++
          gedcomFamilyParser.gedcomChildren2Sql(families, jobId, base).iterator ++
          gedcomEventParser.gedcomFamilyEventBlock2Sql(families, base, jobId, noteIds) ++
          gedcomNoteLinkParser.noteLinks2Sql(
            "rel_familles_notes",
            "familles_id",
            "@startFamily",
            families.flatMap(family => family.noteXrefs.map(family.id -> _)),
            noteIds
          )
      }
    val sourRecordsSqls =
      sourRecords.values.iterator.grouped(100).flatMap { sourRecords =>
        Iterator.single(gedcomSourRecordParser.gedcomSourRecordBlock2Sql(sourRecords, base)) ++
          gedcomNoteLinkParser.noteLinks2Sql(
            "rel_sour_records_notes",
            "sour_records_id",
            "@startSourRecord",
            sourRecords.flatMap(sour => sour.noteXrefs.map(sour.id -> _)),
            noteIds
          )
      }

    val placesBlocks: Seq[GedcomPlaceBlock] =
      indis.flatMap(_.events.map(_.place)).flatten ++ families.flatMap(_._2.events.map(_.place)).flatten
    val placesWithDivisions = gedcomPlaceParser.readPlaceLineName(placesBlocks)
    val placesSqls          = gedcomPlaceParser.placeBlocks2Sql(placesWithDivisions, base)

    // Uses every occurrence of a place: the same place can carry different notes
    val placeNoteSqls = gedcomNoteLinkParser.noteLinks2Sql(
      "rel_place_notes",
      "place_id",
      "@startPlace",
      placesBlocks.flatMap(place => place.noteXrefs.map(place.id -> _)),
      noteIds
    )

    // Order matters: notes and owners must be inserted before the links
    placesSqls ++ noteRecordsSqls ++ placeNoteSqls ++ mediaRecordsSqls ++ repoRecordsSqls ++ sourRecordsSqls ++ indiSqls ++ familySqls
  }

  def convertTree2SQLWarnings(nodes: Seq[GedcomNode], jobId: String): Iterator[String] = {
    val indisWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "INDI")
      .flatMap(node => gedcomIndividualParser.readIndiBlock(node, jobId).left.getOrElse(List.empty))

    val familiesWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "FAM")
      .flatMap(node => gedcomFamilyParser.readFamilyBlock(node, jobId).left.getOrElse(List.empty))

    val sourRecordsWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "SOUR")
      .flatMap(node => gedcomSourRecordParser.readSourRecordBlock(node, jobId).left.getOrElse(List.empty))

    val noteRecordsWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "NOTE")
      .flatMap(node => gedcomNoteRecordParser.readNoteRecordBlock(node, jobId).left.getOrElse(List.empty))

    val repoRecordsWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "REPO")
      .flatMap(node => gedcomRepoRecordParser.readRepoRecordBlock(node, jobId).left.getOrElse(List.empty))

    val mediaRecordsWarnings: Iterator[String] = nodes.iterator
      .filter(_.name == "OBJE")
      .flatMap(node => gedcomMediaRecordParser.readMediaRecordBlock(node, jobId).left.getOrElse(List.empty)) ++
      gedcomMediaRecordParser.readDuplicateWarnings(nodes, jobId)

    val ignoredContent: Iterator[String] = nodes.iterator
      .filterNot(node => List("INDI", "FAM", "SOUR", "NOTE", "REPO", "OBJE").contains(node.name))
      .map { node =>
        s"Line ${node.lineNumber}: `${node.line}` in root is not supported"
      }

    indisWarnings ++ familiesWarnings ++ sourRecordsWarnings ++ noteRecordsWarnings ++ repoRecordsWarnings ++ mediaRecordsWarnings ++
      gedcomNoteLinkParser.readWarnings(nodes) ++ gedcomSourRecordParser.readMissingRepoWarnings(
        nodes
      ) ++ ignoredContent
  }

}

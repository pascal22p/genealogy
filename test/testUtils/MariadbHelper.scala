package testUtils

import scala.concurrent.ExecutionContext
import scala.concurrent.Future
import scala.util.Failure
import scala.util.Success
import scala.util.Try

import anorm.SQL
import models.LoggingWithRequest
import org.scalatest.BeforeAndAfterEach
import play.api.db.Database
import play.api.mvc.Request
import play.api.test.FakeRequest
import play.api.Application
import repositories.JourneyCacheRepository
import play.api.inject.bind
import org.mockito.Mockito.reset

trait MariadbHelper extends BaseSpec with BeforeAndAfterEach with LoggingWithRequest {
  lazy val db: Database                                  = app.injector.instanceOf[Database]
  implicit lazy val ec: ExecutionContext                 = app.injector.instanceOf[ExecutionContext]
  val mockJourneyCacheRepository: JourneyCacheRepository = mock[JourneyCacheRepository]

  val testDataBase: String = "genealogie-test"

  implicit override lazy val app: Application = localGuiceApplicationBuilder()
    .configure(
      "database.name"  -> testDataBase,
      "db.default.url" ->
        "jdbc:mariadb://localhost:3306?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&preserveInstants=true&sessionVariables=sql_mode='STRICT_ALL_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION'", // trufflehog:ignore
      "upload-path" -> "test/resources/gedcom/"
    )
    .overrides(
      bind[JourneyCacheRepository].toInstance(mockJourneyCacheRepository)
    )
    .build()

  def executeSql(queries: String, logMe: Boolean = false)(implicit request: Request[?]): Future[Boolean] = Future {
    db.withConnection { implicit conn =>
      queries.trim
        .split(";")
        .filter(_.trim.nonEmpty)
        .map { query =>
          if (logMe) logger.error("Query: " + query)

          val trimmed = query.trim
          Try {
            if (trimmed.toLowerCase.startsWith("select")) {
              val stmt     = conn.createStatement()
              val rs       = stmt.executeQuery(trimmed)
              val meta     = rs.getMetaData
              val colCount = meta.getColumnCount

              var hasRows = false
              while (rs.next()) {
                hasRows = true
                val values = (1 to colCount).map { i =>
                  val colName = meta.getColumnName(i)
                  val value   = rs.getObject(i)
                  val cls     = Option(value).map(_.getClass.getName).getOrElse("null")
                  s"$colName -> value=$value, class=$cls"
                }
                println(s"RAW ROW: ${values.mkString(", ")}")
              }
              rs.close()
              stmt.close()
              hasRows
            } else {
              SQL(trimmed).execute()
            }
          } match {
            case Success(bool)  => bool
            case Failure(error) =>
              logger.error("Error with query: " + query)
              throw error
          }
        }
        .reduce(_ && _)
    }
  }

  def createTables(implicit request: Request[?]): Future[Boolean] = {
    val source = scala.io.Source.fromFile("doc/tables.sql")
    val lines  =
      try source.mkString
      finally source.close()
    val queries =
      s"""DROP DATABASE IF EXISTS `$testDataBase`;
         |CREATE DATABASE `$testDataBase`;
         |USE `$testDataBase`;
         |""".stripMargin
        + lines
    executeSql(queries)
  }

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockJourneyCacheRepository)
    createTables(using FakeRequest()).map(_ => ()).futureValue
  }

}

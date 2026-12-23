package controllers.exportGedcom

import javax.inject.Inject

import scala.concurrent.ExecutionContext
import scala.concurrent.Future

import actions.AuthAction
import config.AppConfig
import play.api.mvc.Action
import play.api.mvc.AnyContent
import play.api.mvc.BaseController
import play.api.mvc.ControllerComponents
import services.gedcomExport.GedcomExportService
import services.GenealogyDatabaseService

class GedcomExportController @Inject() (
    authAction: AuthAction,
    genealogyDatabaseService: GenealogyDatabaseService,
    gedcomExportService: GedcomExportService,
    appConfig: AppConfig,
    val controllerComponents: ControllerComponents
)(implicit ec: ExecutionContext)
    extends BaseController {

  def exportGedcom(baseId: Int): Action[AnyContent] = authAction.async { implicit request =>
    if (appConfig.exportGedcom) {
      genealogyDatabaseService.getGenealogyDatabase(baseId).flatMap {
        case None =>
          scala.concurrent.Future.successful(NotFound("database not found"))

        case Some(_) =>
          val seePrivacy =
            request.localSession.sessionData.userData.fold(false)(_.seePrivacy)

          gedcomExportService.exportGedcom(baseId, seePrivacy).map { content =>
            val pretty = content.linesIterator
              .filter(_.trim.nonEmpty)
              .map { line =>
                val tabCount = line.trim.head.asDigit
                " ".repeat(tabCount) + " " + line.trim
              }
              .mkString("\n")

            Ok(pretty)
              .as("text/plain; charset=UTF-8")
              .withHeaders(
                CONTENT_DISPOSITION ->
                  "attachment; filename=\"genealogy.ged\""
              )
          }
      }
    } else {
      Future.successful(NotImplemented)
    }
  }
}

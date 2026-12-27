package services.gedcomExport

import javax.inject.Inject

import scala.concurrent.ExecutionContext
import scala.concurrent.Future

import cats.implicits.*
import com.google.inject.Singleton
import models.AuthenticatedRequest
import models.SourRecord
import services.FamilyService
import services.PersonDetailsService
import services.PersonService
import views.txt.exportGedcom.GedcomExportView

@Singleton
class GedcomExportService @Inject() (
    personDetailsService: PersonDetailsService,
    personService: PersonService,
    familyService: FamilyService,
    gedcomExportView: GedcomExportView
)(implicit ec: ExecutionContext) {

  def exportGedcom(
      baseId: Int,
      seePrivacy: Boolean
  )(implicit request: AuthenticatedRequest[?]): Future[String] =
    for {
      people <- personDetailsService.getAllPersonDetails(baseId)

      visiblePeople =
        if (seePrivacy) people
        else people.filter(_.privacyRestriction.isEmpty)

      peopleWithEvents <- visiblePeople
        .traverse(person => personService.getPerson(person.id))
        .map(_.flatten)

      families <- familyService.getAllFamilies(baseId)

      visibleFamilies =
        if (seePrivacy) families
        else families.filter(_.privacyRestriction.isEmpty)
    } yield {
      val sourRecords: Seq[SourRecord] =
        (peopleWithEvents.flatMap(_.events.eventsDetails.flatMap(_.sourCitations.flatMap(_.record))) ++
          visibleFamilies.flatMap(_.events.eventsDetails.flatMap(_.sourCitations.flatMap(_.record)))).distinctBy(_.id)
      gedcomExportView(
        peopleWithEvents,
        visibleFamilies,
        sourRecords
      ).body
    }
}

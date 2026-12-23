package services

import javax.inject.Inject
import javax.inject.Singleton

import scala.concurrent.ExecutionContext
import scala.concurrent.Future

import cats.*
import cats.data.OptionT
import cats.implicits.*
import models.*
import models.EventType.IndividualEvent
import queries.GetSqlQueries
import io.opentelemetry.instrumentation.annotations.WithSpan

@Singleton
class PersonDetailsService @Inject() (
    mariadbQueries: GetSqlQueries,
    eventService: EventService
)(
    implicit ec: ExecutionContext
) {

  @WithSpan
  def getPersonDetails(id: Int): OptionT[Future, PersonDetails] =
    mariadbQueries.getPersonDetails(id)

  @WithSpan
  def getLatestPersonDetails(dbId: Int, maxNumber: Int): Future[List[PersonDetails]] =
    mariadbQueries.getLatestPersonDetails(dbId, maxNumber)

  @WithSpan
  def searchPersonDetails(dbId: Int, words: Seq[String]): Future[List[PersonDetails]] =
    mariadbQueries.searchIndividuals(dbId, words)

  @WithSpan
  def getParents(id: Int): Future[List[Parents]] = {
    mariadbQueries.getFamiliesFromIndividualId(id).flatMap { families =>
      families.map { familyQueryData =>
        for {
          parent1 <- familyQueryData.family.parent1.traverse(id => getPersonDetails(id).value).map(_.flatten)
          events1 <- parent1.traverse(i => eventService.getIndividualEvents(i.id))
          parent2 <- familyQueryData.family.parent2.traverse(id => getPersonDetails(id).value).map(_.flatten)
          events2 <- parent2.traverse(i => eventService.getIndividualEvents(i.id))
        } yield {
          Parents(
            familyQueryData,
            parent1.map(parent =>
              Person(
                parent,
                Events(events1.getOrElse(List.empty[EventDetail]), Some(parent.id), IndividualEvent),
                Attributes(List.empty, Some(parent.id), IndividualEvent),
                List.empty
              )
            ),
            parent2.map(parent =>
              Person(
                parent,
                Events(events2.getOrElse(List.empty[EventDetail]), Some(parent.id), IndividualEvent),
                Attributes(List.empty, Some(parent.id), IndividualEvent),
                List.empty
              )
            )
          )
        }
      }.sequence
    }
  }

  def getAllPersonDetails(dbId: Int)(implicit request: AuthenticatedRequest[?]): Future[List[PersonDetails]] =
    mariadbQueries.getAllPersonDetails(dbId)

}

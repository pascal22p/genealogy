package testUtils

import java.time.temporal.ChronoUnit
import java.time.Instant

import models.Attributes
import models.Child
import models.EventDetail
import models.EventType
import models.EventType.UnknownEvent
import models.Events
import models.Family
import models.MaleSex
import models.Parents
import models.Person
import models.PersonDetails
import models.Place
import models.ResnType
import models.Sex
import org.scalatest.concurrent.IntegrationPatience
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.BeforeAndAfterEach
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import org.scalatestplus.play.PlaySpec
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.Injecting
import play.api.Application

trait BaseSpec
    extends PlaySpec
    with GuiceOneAppPerSuite
    with ScalaFutures
    with Injecting
    with IntegrationPatience
    with MockitoSugar
    with BeforeAndAfterEach {
  protected def localGuiceApplicationBuilder(): GuiceApplicationBuilder =
    GuiceApplicationBuilder()

  implicit override lazy val app: Application = localGuiceApplicationBuilder().build()

  def fakePerson(
      details: PersonDetails = fakePersonDetails(),
      events: Events =
        Events(List(fakeEventDetail(eventType = EventType.IndividualEvent)), None, EventType.IndividualEvent),
      attributes: Attributes =
        Attributes(List(fakeEventDetail(tag = Some("WILL"))), None, EventType.IndividualAttribute),
      parents: List[Parents] = List.empty,
      families: List[Family] = List.empty
  ): Person =
    Person(details, events, attributes, parents, families)

  def fakePersonDetails(
      base: Int = 1,
      id: Int = 1,
      firstname: String = "Firstname",
      surname: String = "Surname", // SURN
      sex: Sex = MaleSex,          // SEX
      timestamp: Instant = Instant.now().truncatedTo(ChronoUnit.SECONDS),
      firstnamePrefix: String = "firstnamePrefix",         // NPFX
      surnamePrefix: String = "surnamePrefix",             // SPFX
      nameSuffix: String = "nameSuffix",                   // NSFX
      nameGiven: String = "nameGiven",                     // GIVN
      nameNickname: String = "nameNickname",               // NICK
      privacyRestriction: Option[ResnType.ResnType] = None // RESN

  ): PersonDetails = PersonDetails(
    base,
    id,
    firstname,
    surname,
    sex,
    timestamp,
    firstnamePrefix,
    surnamePrefix,
    nameSuffix,
    nameGiven,
    nameNickname,
    privacyRestriction
  )

  def fakeEventDetail(
      base: Int = 1,
      events_details_id: Int = 1,
      place: Option[Place] = None,
      addr_id: Option[Int] = None,
      events_details_descriptor: String = "BIRT",
      events_details_gedcom_date: String = "1 JAN 1901",
      events_details_age: String = "",
      events_details_cause: String = "",
      jd_count: Option[Int] = None,
      jd_precision: Option[Int] = None,
      jd_calendar: Option[String] = None,
      events_details_famc: Option[Int] = None,
      events_details_adop: Option[String] = None,
      events_details_timestamp: Instant = Instant.now,
      tag: Option[String] = Some("BIRTH"),
      description: Option[String] = None,
      eventType: EventType = UnknownEvent,
      sourCount: Int = 0,
      ownerId: Option[Int] = None,
      privacyRestriction: Option[ResnType.ResnType] = None
  ): EventDetail = EventDetail(
    base,
    events_details_id,
    place,
    addr_id,
    events_details_descriptor,
    events_details_gedcom_date,
    events_details_age,
    events_details_cause,
    jd_count,
    jd_precision,
    jd_calendar,
    events_details_famc,
    events_details_adop,
    events_details_timestamp,
    tag,
    description,
    eventType,
    sourCount,
    ownerId,
    privacyRestriction
  )

  def fakePlace(
      id: Int = 1,
      lieuDit: String = "Lieu Dit",
      city: String = "City",
      postCode: String = "Postcode",
      inseeNumber: Option[Int] = None,
      county: String = "County",
      region: String = "Region",
      country: String = "Country",
      longitude: Option[Double] = None,
      latitude: Option[Double] = None,
      base: Int = 1
  ): Place = Place(id, lieuDit, city, postCode, inseeNumber, county, region, country, longitude, latitude, base)

  def fakeFamily(
      id: Int = 1,
      parent1: Option[Person] = None,
      parent2: Option[Person] = None,
      timestamp: Instant = Instant.now,
      privacyRestriction: Option[String] = None,
      refn: String = "refn",
      children: List[Child] = List.empty,
      events: Events = Events(List(fakeEventDetail(tag = Some("MARR"))), None, EventType.UnknownEvent)
  ): Family =
    Family(id, parent1, parent2, timestamp, privacyRestriction, refn, children, events: Events)

}

package testUtils

import java.time.temporal.ChronoUnit
import java.time.Instant

import models.gedcom.GedcomNode
import models.Attributes
import models.Child
import models.EventDetail
import models.EventType
import models.EventType.UnknownEvent
import models.Events
import models.Family
import models.MaleSex
import models.Media
import models.Parents
import models.Person
import models.PersonDetails
import models.Place
import models.ResnType
import models.Sex
import models.SourCitation
import models.SourCitationType
import models.SourRecord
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

  def fakePerson(id: Int)(
      details: PersonDetails = fakePersonDetails(id = id),
      events: Events = Events(
        List(fakeEventDetail(events_details_id = id)(eventType = EventType.IndividualEvent)),
        None,
        EventType.IndividualEvent
      ),
      attributes: Attributes = Attributes(List.empty, None, EventType.IndividualAttribute),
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

  def fakeEventDetail(events_details_id: Int)(
      base: Int = 1,
      place: Option[Place] = Some(fakePlace()),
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
      privacyRestriction: Option[ResnType.ResnType] = None,
      sourCitations: List[SourCitation] = List(fakeSourCitation(events_details_id)())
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
    privacyRestriction,
    sourCitations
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

  def fakeFamily(id: Int)(
      parent1: Option[Person] = None,
      parent2: Option[Person] = None,
      timestamp: Instant = Instant.now,
      privacyRestriction: Option[String] = None,
      refn: String = "refn",
      children: List[Child] = List.empty,
      events: Events = Events(List(fakeEventDetail(id)(tag = Some("MARR"))), None, EventType.UnknownEvent)
  ): Family =
    Family(id, parent1, parent2, timestamp, privacyRestriction, refn, children, events: Events)

  def fakeSourRecord(id: Int)(
      auth: String = "auth",
      title: String = "title",
      abbr: String = "abbr",
      publ: String = "publ",
      agnc: String = "agnc",
      rin: String = "rin",
      repoId: Option[Int] = None,
      repoCaln: String = "repoCaln",
      repoMedi: String = "repoMedi",
      timestamp: Instant = Instant.now().truncatedTo(ChronoUnit.SECONDS)
  ): SourRecord =
    SourRecord(id, auth, title, abbr, publ, agnc, rin, repoId, repoCaln, repoMedi, timestamp)

  def fakeSourCitation(id: Int)(
      record: Option[SourRecord] = Some(fakeSourRecord(id)()),
      page: String = "page",
      even: String = "BIRT",
      role: String = "CHIL",
      dates: String = "1 JAN 1901",
      text: String = "text",
      quay: Option[Int] = Some(3),
      subm: String = "subm",
      timestamp: Instant = Instant.now().truncatedTo(ChronoUnit.SECONDS),
      ownerId: Option[Int] = None,
      sourceType: SourCitationType.SourCitationType = SourCitationType.EventSourCitation,
      medias: List[Media] = List.empty
  ): SourCitation =
    SourCitation(id, record, page, even, role, dates, text, quay, subm, timestamp, ownerId, sourceType, medias)

  def fakeChanNode(date: String = "12 MAR 2026", time: String = "12:13:14") =
    GedcomNode(
      "CHAN",
      "1 CHAN",
      1,
      1,
      None,
      None,
      List(
        GedcomNode(
          "DATE",
          s"2 DATE $date",
          2,
          1,
          None,
          Some(date),
          List(
            GedcomNode("TIME", s"3 TIME $time", 3, 1, None, Some(time), List.empty)
          )
        )
      )
    )
}

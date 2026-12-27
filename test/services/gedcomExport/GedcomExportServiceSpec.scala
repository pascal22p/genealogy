package services.gedcomExport

import java.time.LocalDateTime

import scala.concurrent.ExecutionContext
import scala.concurrent.ExecutionContext.global
import scala.concurrent.Future

import models.AuthenticatedRequest
import models.ResnType
import models.Session
import models.SessionData
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.reset
import org.mockito.Mockito.verify
import org.mockito.Mockito.when
import org.scalatestplus.play.PlaySpec
import play.api.test.FakeRequest
import views.txt.exportGedcom.GedcomExportView
import services.FamilyService
import services.PersonDetailsService
import services.PersonService
import testUtils.BaseSpec

class GedcomExportServiceSpec extends BaseSpec {

  private val mockPersonDetailsService      = mock[PersonDetailsService]
  private val mockPersonService             = mock[PersonService]
  private val mockFamilyService             = mock[FamilyService]
  private lazy val injectedGedcomExportView = inject[GedcomExportView]
  given ExecutionContext                    = global
  given AuthenticatedRequest[?]             =
    AuthenticatedRequest(FakeRequest(), Session("sessionId", SessionData(), LocalDateTime.now), None)

  private lazy val sut =
    new GedcomExportService(
      mockPersonDetailsService,
      mockPersonService,
      mockFamilyService,
      injectedGedcomExportView
    )

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockPersonDetailsService, mockPersonService, mockFamilyService)
  }

  "GedcomExportService.export" should {

    "export all individuals when privacy access is allowed" in {
      val person1 = fakePerson(1)()
      val person2 = fakePerson(2)()
      val people  = Seq(person1, person2)

      when(mockPersonDetailsService.getAllPersonDetails(1))
        .thenReturn(Future.successful(people.map(_.details)))

      when(mockPersonService.getPerson(any(), any(), any(), any()))
        .thenReturn(
          Future.successful(Some(people.head)),
          Future.successful(Some(people(1)))
        )

      when(mockFamilyService.getAllFamilies(any())).thenReturn(
        Future.successful(List(fakeFamily(1)(parent1 = Some(person1), parent2 = Some(person2))))
      )

      val result =
        sut
          .exportGedcom(1, seePrivacy = true)
          .futureValue
          .linesIterator
          .map(_.trim)
          .filter(_.nonEmpty)
          .mkString("\n")

      result mustBe
        """0 HEAD
          |1 SOUR genealogy
          |1 GEDC
          |2 VERS 5.5.1
          |1 CHAR UTF-8
          |0 @I1@ INDI
          |1 NAME Firstname /Surname/
          |2 NPFX firstnamePrefix
          |2 GIVN nameGiven
          |2 NICK nameNickname
          |2 SPFX surnamePrefix
          |2 SURN Surname
          |2 NSFX nameSuffix
          |1 SEX M
          |1 BIRTH
          |2 DATE 1 JAN 1901
          |2 PLAC Lieu Dit, City, County, Region, Country
          |2 SOUR @S1@
          |3 PAGE page
          |3 EVEN BIRT
          |4 ROLE CHIL
          |3 DATA
          |4 DATE 1 JAN 1901
          |4 TEXT text
          |3 QUAY 3
          |0 @I2@ INDI
          |1 NAME Firstname /Surname/
          |2 NPFX firstnamePrefix
          |2 GIVN nameGiven
          |2 NICK nameNickname
          |2 SPFX surnamePrefix
          |2 SURN Surname
          |2 NSFX nameSuffix
          |1 SEX M
          |1 BIRTH
          |2 DATE 1 JAN 1901
          |2 PLAC Lieu Dit, City, County, Region, Country
          |2 SOUR @S2@
          |3 PAGE page
          |3 EVEN BIRT
          |4 ROLE CHIL
          |3 DATA
          |4 DATE 1 JAN 1901
          |4 TEXT text
          |3 QUAY 3
          |0 @F1@ FAM
          |1 HUSB @I1@
          |1 WIFE @I2@
          |1 MARR
          |2 DATE 1 JAN 1901
          |2 PLAC Lieu Dit, City, County, Region, Country
          |2 SOUR @S1@
          |3 PAGE page
          |3 EVEN BIRT
          |4 ROLE CHIL
          |3 DATA
          |4 DATE 1 JAN 1901
          |4 TEXT text
          |3 QUAY 3
          |0 @S1@ SOUR
          |1 DATA
          |2 AGNC agnc
          |1 AUTH auth
          |1 TITL title
          |1 ABBR abbr
          |1 PUBL publ
          |1 RIN rin
          |0 @S2@ SOUR
          |1 DATA
          |2 AGNC agnc
          |1 AUTH auth
          |1 TITL title
          |1 ABBR abbr
          |1 PUBL publ
          |1 RIN rin
          |0 TRLR""".stripMargin

      verify(mockPersonDetailsService).getAllPersonDetails(1)
    }

    "exclude privacy restricted individuals when privacy access is not allowed" in {
      val visiblePerson    = fakePerson(2)()
      val restrictedPerson =
        fakePerson(1)(details = fakePersonDetails(privacyRestriction = Some(ResnType.PrivacyResn)))

      val people = List(
        visiblePerson,
        restrictedPerson
      )

      when(mockPersonDetailsService.getAllPersonDetails(1))
        .thenReturn(Future.successful(people.map(_.details)))

      when(mockPersonService.getPerson(2))
        .thenReturn(Future.successful(List(people.head)))

      when(mockFamilyService.getAllFamilies(any())).thenReturn(
        Future.successful(List.empty)
      )

      val result =
        sut
          .exportGedcom(1, seePrivacy = false)
          .futureValue
          .linesIterator
          .map(_.trim)
          .filter(_.nonEmpty)
          .mkString("\n")

      result mustBe """0 HEAD
                      |1 SOUR genealogy
                      |1 GEDC
                      |2 VERS 5.5.1
                      |1 CHAR UTF-8
                      |0 @I2@ INDI
                      |1 NAME Firstname /Surname/
                      |2 NPFX firstnamePrefix
                      |2 GIVN nameGiven
                      |2 NICK nameNickname
                      |2 SPFX surnamePrefix
                      |2 SURN Surname
                      |2 NSFX nameSuffix
                      |1 SEX M
                      |1 BIRTH
                      |2 DATE 1 JAN 1901
                      |2 PLAC Lieu Dit, City, County, Region, Country
                      |2 SOUR @S2@
                      |3 PAGE page
                      |3 EVEN BIRT
                      |4 ROLE CHIL
                      |3 DATA
                      |4 DATE 1 JAN 1901
                      |4 TEXT text
                      |3 QUAY 3
                      |0 @S2@ SOUR
                      |1 DATA
                      |2 AGNC agnc
                      |1 AUTH auth
                      |1 TITL title
                      |1 ABBR abbr
                      |1 PUBL publ
                      |1 RIN rin
                      |0 TRLR""".stripMargin

      verify(mockPersonDetailsService).getAllPersonDetails(1)
    }

    "export no individuals when all individuals are privacy restricted" in {
      val restrictedPerson1 = fakePersonDetails(id = 2, privacyRestriction = Some(ResnType.PrivacyResn))
      val restrictedPerson2 = fakePersonDetails(id = 3, privacyRestriction = Some(ResnType.PrivacyResn))

      val people = List(
        restrictedPerson1,
        restrictedPerson2
      )

      when(mockPersonDetailsService.getAllPersonDetails(1))
        .thenReturn(Future.successful(people))

      when(mockFamilyService.getAllFamilies(any())).thenReturn(
        Future.successful(List.empty)
      )

      val result =
        sut
          .exportGedcom(1, seePrivacy = false)
          .futureValue
          .linesIterator
          .map(_.trim)
          .filter(_.nonEmpty)
          .mkString("\n")

      result mustBe """0 HEAD
                      |1 SOUR genealogy
                      |1 GEDC
                      |2 VERS 5.5.1
                      |1 CHAR UTF-8
                      |0 TRLR""".stripMargin

    }

    "export an empty database without attempting to load anything else" in {
      when(mockPersonDetailsService.getAllPersonDetails(1))
        .thenReturn(Future.successful(Nil))

      when(mockFamilyService.getAllFamilies(any())).thenReturn(
        Future.successful(List.empty)
      )

      val result =
        sut
          .exportGedcom(1, seePrivacy = false)
          .futureValue
          .linesIterator
          .map(_.trim)
          .filter(_.nonEmpty)
          .mkString("\n")

      result mustBe """0 HEAD
                      |1 SOUR genealogy
                      |1 GEDC
                      |2 VERS 5.5.1
                      |1 CHAR UTF-8
                      |0 TRLR""".stripMargin

      verify(mockPersonDetailsService).getAllPersonDetails(1)
    }
  }
}

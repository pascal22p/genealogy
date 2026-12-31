package services.gedcom

import java.time.LocalDateTime

import scala.concurrent.Future

import anorm.ResultSetParser
import anorm.Row
import anorm.RowParser
import anorm.SQL
import anorm.SqlParser
import anorm.SqlParser.int
import anorm.SqlStringInterpolation
import anorm.Success
import models.forms.PlacesElementsForm
import models.forms.PlacesElementsPaddingForm
import models.forms.PlacesElementsSeparatorForm
import models.gedcom.PlaceSubdivisionMapping
import models.journeyCache.UserAnswersKey.PlacesElementsPaddingQuestion
import models.journeyCache.UserAnswersKey.PlacesElementsQuestion
import models.journeyCache.UserAnswersKey.PlacesElementsSeparatorQuestion
import models.AuthenticatedRequest
import models.Session
import models.SessionData
import models.UserData
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.eq as eqTo
import org.mockito.Mockito.when
import play.api.mvc.AnyContentAsEmpty
import play.api.test.FakeRequest
import testUtils.MariadbHelper
import testUtils.NotesTortureExpected

class GedcomImportServiceTortureSpec extends MariadbHelper {

  lazy val sut: GedcomImportService = app.injector.instanceOf[GedcomImportService]

  private val gedcomBasePath: String                                     = "test/resources/gedcom/"
  val gedcomPath: String                                                 = gedcomBasePath + "TGC551LF.ged"
  val authenticatedRequest: AuthenticatedRequest[AnyContentAsEmpty.type] =
    AuthenticatedRequest(
      FakeRequest(),
      Session("", SessionData(Some(UserData(0, "", "", false, false))), LocalDateTime.now),
      None
    )

  val expectedOutput: Map[String, String] = Map(
    "genea_individuals" -> """(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = M, indi_nom = ANSEL, indi_resn = None, indi_prenom = Charlie Accented, indi_id = 1, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = ANSEL, indi_resn = None, indi_prenom = Lucy Special, indi_id = 2, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Caregiver, indi_resn = None, indi_prenom = Teresa Mary, indi_id = 3, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Filelinks, indi_resn = None, indi_prenom = Extra URL, indi_id = 4, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = M, indi_nom = Filelinks, indi_resn = None, indi_prenom = General Custom, indi_id = 5, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Filelinks, indi_resn = None, indi_prenom = Nonstandard Multimedia, indi_id = 6, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = M, indi_nom = Filelinks, indi_resn = None, indi_prenom = Standard GEDCOM, indi_id = 7, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Jones, indi_resn = None, indi_prenom = Mary First, indi_id = 8, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Matriarch, indi_resn = None, indi_prenom = Torture GEDCOM, indi_id = 9, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = F, indi_nom = Smith, indi_resn = None, indi_prenom = Elizabeth Second, indi_id = 10, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = , indi_nom = Torture, indi_resn = Some(locked), indi_prenom = Chris Locked, indi_id = 11, indi_spfx = , indi_givn = )
                             |(indi_npfx = Prof., indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = Jr., indi_nick = Joe, base = 1, indi_sexe = M, indi_nom = Torture, indi_resn = None, indi_prenom = Joseph Tag, indi_id = 12, indi_spfx = Le, indi_givn = Joseph)
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = , indi_nom = Torture, indi_resn = None, indi_prenom = Pat Smith, indi_id = 13, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = , indi_nom = Torture, indi_resn = Some(privacy), indi_prenom = Sandy Privacy, indi_id = 14, indi_spfx = , indi_givn = )
                             |(indi_npfx = , indi_timestamp = xxxx-xx-xx xx:xx:xx, indi_nsfx = , indi_nick = , base = 1, indi_sexe = M, indi_nom = Torture, indi_resn = None, indi_prenom = William Joseph, indi_id = 15, indi_spfx = , indi_givn = )""".stripMargin,
    "rel_familles_indi" -> """(indi_id = 1, familles_id = 2, rela_type = , rela_stat = None)
                             |(indi_id = 4, familles_id = 4, rela_type = , rela_stat = None)
                             |(indi_id = 5, familles_id = 4, rela_type = , rela_stat = None)
                             |(indi_id = 6, familles_id = 4, rela_type = , rela_stat = None)
                             |(indi_id = 11, familles_id = 5, rela_type = , rela_stat = None)
                             |(indi_id = 12, familles_id = 3, rela_type = , rela_stat = None)
                             |(indi_id = 12, familles_id = 7, rela_type = , rela_stat = None)
                             |(indi_id = 13, familles_id = 6, rela_type = , rela_stat = None)
                             |(indi_id = 14, familles_id = 5, rela_type = , rela_stat = None)
                             |(indi_id = 15, familles_id = 1, rela_type = , rela_stat = None)""".stripMargin,
    "rel_indi_events" -> """(indi_id = 1, events_tag = BIRT, events_attestation = None, events_details_id = 1, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 1, events_tag = DEAT, events_attestation = None, events_details_id = 2, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 2, events_tag = BIRT, events_attestation = None, events_details_id = 3, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 2, events_tag = DEAT, events_attestation = None, events_details_id = 4, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 3, events_tag = BIRT, events_attestation = None, events_details_id = 5, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 4, events_tag = BIRT, events_attestation = None, events_details_id = 6, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 5, events_tag = BIRT, events_attestation = None, events_details_id = 7, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 5, events_tag = DEAT, events_attestation = None, events_details_id = 8, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 6, events_tag = BIRT, events_attestation = None, events_details_id = 9, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 6, events_tag = DEAT, events_attestation = None, events_details_id = 10, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 7, events_tag = BIRT, events_attestation = None, events_details_id = 11, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 8, events_tag = BIRT, events_attestation = None, events_details_id = 12, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 8, events_tag = DEAT, events_attestation = None, events_details_id = 13, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 9, events_tag = BIRT, events_attestation = None, events_details_id = 14, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 9, events_tag = DEAT, events_attestation = None, events_details_id = 15, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 10, events_tag = BIRT, events_attestation = None, events_details_id = 16, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 10, events_tag = DEAT, events_attestation = None, events_details_id = 17, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 11, events_tag = BIRT, events_attestation = None, events_details_id = 18, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BIRT, events_attestation = None, events_details_id = 19, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = DEAT, events_attestation = None, events_details_id = 20, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BAPM, events_attestation = None, events_details_id = 21, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CHR, events_attestation = None, events_details_id = 22, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CHR, events_attestation = None, events_details_id = 23, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BLES, events_attestation = None, events_details_id = 24, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BARM, events_attestation = None, events_details_id = 25, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BASM, events_attestation = None, events_details_id = 26, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = ADOP, events_attestation = None, events_details_id = 27, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CHRA, events_attestation = None, events_details_id = 28, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CONF, events_attestation = None, events_details_id = 29, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = FCOM, events_attestation = None, events_details_id = 30, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = ORDN, events_attestation = None, events_details_id = 31, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = GRAD, events_attestation = None, events_details_id = 32, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = EMIG, events_attestation = None, events_details_id = 33, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = IMMI, events_attestation = None, events_details_id = 34, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = NATU, events_attestation = None, events_details_id = 35, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CENS, events_attestation = None, events_details_id = 36, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = RETI, events_attestation = None, events_details_id = 37, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = PROB, events_attestation = None, events_details_id = 38, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = BURI, events_attestation = None, events_details_id = 39, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = WILL, events_attestation = None, events_details_id = 40, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CREM, events_attestation = None, events_details_id = 41, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = EVEN, events_attestation = None, events_details_id = 42, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = RESI, events_attestation = None, events_details_id = 43, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = OCCU, events_attestation = None, events_details_id = 44, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = OCCU, events_attestation = None, events_details_id = 45, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = EDUC, events_attestation = None, events_details_id = 46, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = DSCR, events_attestation = None, events_details_id = 47, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = RELI, events_attestation = None, events_details_id = 48, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = SSN, events_attestation = None, events_details_id = 49, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = IDNO, events_attestation = None, events_details_id = 50, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = PROP, events_attestation = None, events_details_id = 51, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = CAST, events_attestation = None, events_details_id = 52, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = NCHI, events_attestation = None, events_details_id = 53, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = NMR, events_attestation = None, events_details_id = 54, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = TITL, events_attestation = None, events_details_id = 55, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 12, events_tag = NATI, events_attestation = None, events_details_id = 56, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 13, events_tag = BIRT, events_attestation = None, events_details_id = 57, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 14, events_tag = BIRT, events_attestation = None, events_details_id = 58, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 15, events_tag = BIRT, events_attestation = None, events_details_id = 59, timestamp = xxxx-xx-xx xx:xx:xx)
                           |(indi_id = 15, events_tag = DEAT, events_attestation = None, events_details_id = 60, timestamp = xxxx-xx-xx xx:xx:xx)""".stripMargin,
    "rel_familles_events"  -> """(events_tag = MARR, timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 5, events_attestation = None, events_details_id = 61)""".stripMargin,
    "genea_events_details" -> """(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 15 JUN 1900, events_details_descriptor = , events_details_id = 1, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 5 JUL 1974, events_details_descriptor = , events_details_id = 2, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 12 AUG 1905, events_details_descriptor = , events_details_id = 3, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1990, events_details_descriptor = , events_details_id = 4, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 6 JUN 1944, events_details_descriptor = , events_details_id = 5, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1875, events_details_descriptor = , events_details_id = 6, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1872, events_details_descriptor = , events_details_id = 7, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 7 DEC 1941, events_details_descriptor = , events_details_id = 8, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1870, events_details_descriptor = , events_details_id = 9, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = , events_details_descriptor = , events_details_id = 10, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1835, events_details_descriptor = , events_details_id = 11, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = BEF 1970, events_details_descriptor = , events_details_id = 12, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = AFT 2000, events_details_descriptor = , events_details_id = 13, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 12 FEB 1840, events_details_descriptor = , events_details_id = 14, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 15 JUN 1915, events_details_descriptor = , events_details_id = 15, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = BET MAY 1979 AND AUG 1979, events_details_descriptor = , events_details_id = 16, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = FROM APR 2000 TO 5 MAR 2001, events_details_descriptor = , events_details_id = 17, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(1), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = MAR 1999, events_details_descriptor = , events_details_id = 18, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(2), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1965, events_details_descriptor = , events_details_id = 19, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(3), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = ABT 15 JAN 2001, events_details_descriptor = , events_details_id = 20, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = ABT 31 DEC 1997, events_details_descriptor = , events_details_id = 21, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = CAL 31 DEC 1997, events_details_descriptor = , events_details_id = 22, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = EST 30 DEC 1997, events_details_descriptor = , events_details_id = 23, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = BEF 31 DEC 1997, events_details_descriptor = , events_details_id = 24, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = AFT 31 DEC 1997, events_details_descriptor = , events_details_id = 25, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = FROM 31 DEC 1997, events_details_descriptor = , events_details_id = 26, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = TO 31 DEC 1997, events_details_descriptor = , events_details_id = 27, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = BET 31 DEC 1997 AND 1 FEB 1998, events_details_descriptor = , events_details_id = 28, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = FROM 31 DEC 1997 TO 2 JAN 1998, events_details_descriptor = , events_details_id = 29, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = INT 31 DEC 1997 (a test), events_details_descriptor = , events_details_id = 30, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = (No idea of the date), events_details_descriptor = , events_details_id = 31, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 32, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1997, events_details_descriptor = , events_details_id = 33, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = DEC 1997, events_details_descriptor = , events_details_id = 34, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 5 AUG 1100 B.C., events_details_descriptor = , events_details_id = 35, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 2 TVT 5758, events_details_descriptor = , events_details_id = 36, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 11 NIVO 0006, events_details_descriptor = , events_details_id = 37, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = FROM 25 SVN 5757 TO 26 IYR 5757, events_details_descriptor = , events_details_id = 38, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 5 VEND 0010, events_details_descriptor = , events_details_id = 39, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = INT 2 TVT 5758 (interpreted Hebrew date), events_details_descriptor = , events_details_id = 40, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = , events_details_descriptor = , events_details_id = 41, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 5 MAY 0005, events_details_descriptor = , events_details_id = 42, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 43, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 44, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1998, events_details_descriptor = , events_details_id = 45, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 46, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 47, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 48, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 49, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 50, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 51, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 52, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 53, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 54, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 55, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 56, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(5), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 1 JAN 2001, events_details_descriptor = , events_details_id = 57, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(6), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 15 FEB 2000, events_details_descriptor = , events_details_id = 58, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = ABT 1930, events_details_descriptor = , events_details_id = 59, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = None, jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = INT 1995 (from estimated age), events_details_descriptor = , events_details_id = 60, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )
                                |(place_id = Some(4), jd_precision = None, events_details_cause = , events_details_famc = None, events_details_gedcom_date = 31 DEC 1997, events_details_descriptor = , events_details_id = 61, jd_calendar = None, events_details_adop = None, base = 1, events_details_timestamp = xxxx-xx-xx xx:xx:xx, addr_id = None, jd_count = None, events_details_age = )""".stripMargin,
    "genea_familles" -> """(familles_resn = None, familles_husb = Some(1), familles_refn = , familles_refn_type = , familles_wife = Some(2), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 1)
                          |(familles_resn = None, familles_husb = None, familles_refn = , familles_refn_type = , familles_wife = Some(6), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 2)
                          |(familles_resn = None, familles_husb = None, familles_refn = , familles_refn_type = , familles_wife = Some(3), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 3)
                          |(familles_resn = None, familles_husb = Some(7), familles_refn = , familles_refn_type = , familles_wife = Some(9), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 4)
                          |(familles_resn = None, familles_husb = Some(12), familles_refn = , familles_refn_type = , familles_wife = Some(8), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 5)
                          |(familles_resn = None, familles_husb = Some(12), familles_refn = , familles_refn_type = , familles_wife = Some(10), base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 6)
                          |(familles_resn = None, familles_husb = Some(15), familles_refn = , familles_refn_type = , familles_wife = None, base = Some(1), familles_timestamp = xxxx-xx-xx xx:xx:xx, familles_id = 7)""".stripMargin,
    "genea_place" -> """(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 1, place_ville = Some(Las Vegas))
                       |(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(Salt Lake City), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 2, place_ville = Some(UT))
                       |(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(New York), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 3, place_ville = Some(New York))
                       |(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 4, place_ville = Some())
                       |(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 5, place_ville = Some(London))
                       |(place_longitude = None, place_pays = None, place_cp = None, place_region = None, place_lieudit = Some(Chicago), place_insee = None, place_departement = None, place_latitude = None, base = Some(1), place_id = 6, place_ville = Some(IL))""".stripMargin,
    "genea_sour_records" -> """(sour_records_id = 1, repo_medi = Book (or other description of this source), sour_records_abbr = All About GEDCOM Tags, sour_records_title = Everything You Every Wanted to Know about GEDCOM Tags, But Were Afraid to Ask!
                              |You can start new lines in this field too., repo_caln = 920.23, repo_id = Some(1), base = 1, sour_records_publ = Details of the publisher of this source using multiple lines if necessary.
                              |Here is a new line in this field, sour_records_agnc = Responsible agency for data in this source, sour_records_rin = 1, sour_records_timestamp = xxxx-xx-xx xx:xx:xx, sour_records_auth = Author or Authorss of this Source using multiple lines if necessary.
                              |Here is a new line in this field)
                              |(sour_records_id = 2, repo_medi = , sour_records_abbr = What I Know About GEDCOM, sour_records_title = All I Know About GEDCOM, I Learned on the Internet, repo_caln = , repo_id = None, base = 1, sour_records_publ = , sour_records_agnc = , sour_records_rin = 2, sour_records_timestamp = xxxx-xx-xx xx:xx:xx, sour_records_auth = Second Source Author)""".stripMargin,
    "rel_events_sources" -> """(events_details_id = 19, sour_citations_id = 1)
                              |(events_details_id = 20, sour_citations_id = 2)
                              |(events_details_id = 21, sour_citations_id = 3)
                              |(events_details_id = 22, sour_citations_id = 4)
                              |(events_details_id = 23, sour_citations_id = 5)
                              |(events_details_id = 24, sour_citations_id = 6)
                              |(events_details_id = 25, sour_citations_id = 7)
                              |(events_details_id = 26, sour_citations_id = 8)
                              |(events_details_id = 27, sour_citations_id = 9)
                              |(events_details_id = 28, sour_citations_id = 10)
                              |(events_details_id = 29, sour_citations_id = 11)
                              |(events_details_id = 30, sour_citations_id = 12)
                              |(events_details_id = 31, sour_citations_id = 13)
                              |(events_details_id = 32, sour_citations_id = 14)
                              |(events_details_id = 33, sour_citations_id = 15)
                              |(events_details_id = 34, sour_citations_id = 16)
                              |(events_details_id = 35, sour_citations_id = 17)
                              |(events_details_id = 36, sour_citations_id = 18)
                              |(events_details_id = 37, sour_citations_id = 19)
                              |(events_details_id = 38, sour_citations_id = 20)
                              |(events_details_id = 39, sour_citations_id = 21)
                              |(events_details_id = 40, sour_citations_id = 22)
                              |(events_details_id = 42, sour_citations_id = 23)
                              |(events_details_id = 43, sour_citations_id = 24)
                              |(events_details_id = 44, sour_citations_id = 25)
                              |(events_details_id = 45, sour_citations_id = 26)
                              |(events_details_id = 46, sour_citations_id = 27)
                              |(events_details_id = 47, sour_citations_id = 28)
                              |(events_details_id = 48, sour_citations_id = 29)
                              |(events_details_id = 49, sour_citations_id = 30)
                              |(events_details_id = 50, sour_citations_id = 31)
                              |(events_details_id = 51, sour_citations_id = 32)
                              |(events_details_id = 52, sour_citations_id = 33)
                              |(events_details_id = 53, sour_citations_id = 34)
                              |(events_details_id = 54, sour_citations_id = 35)
                              |(events_details_id = 55, sour_citations_id = 36)
                              |(events_details_id = 56, sour_citations_id = 37)
                              |(events_details_id = 61, sour_citations_id = 38)""".stripMargin,
    "genea_sour_citations" ->
      """(sour_citations_even = , sour_citations_data_dates = , sour_citations_even_role = , sour_citations_data_text = , base = 1, sour_citations_subm = , sour_citations_quay = Some(2), sour_citations_page = 42, sour_citations_id = 1, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some death source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 2, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Sample baptism Source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 3, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Sample CHR Source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 4, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some christening source text.
        |This is the second christening structure., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 5, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some blessing source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 6, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some Bar Mitzvah source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 7, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some Bas Mitzvah source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 8, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some adoption source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 9, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some christening source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 10, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some CONF Source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 11, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some first communion source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 12, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some ordination source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 13, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some graduation source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 14, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some emigration source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 15, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some immigration source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 16, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some naturalization source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 17, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some census source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 18, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some retirement source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 19, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some probate source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 20, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some burial source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 21, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some will source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 22, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some generic event source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 23, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some residence source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 24, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some occupation source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 25, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some occupation source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 26, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some education source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 27, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some physical description source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 28, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some religion source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 29, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some Social security number source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 30, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some national identification number source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 31, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some possessions source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 32, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some caste name source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 33, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some number of children source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 34, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some number of marriages source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 35, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some title source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 36, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Some nationality source text., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 37, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)
        |(sour_citations_even = , sour_citations_data_dates = 31 DEC 1900, sour_citations_even_role = , sour_citations_data_text = Text from marriage source., base = 1, sour_citations_subm = , sour_citations_quay = Some(3), sour_citations_page = 42, sour_citations_id = 38, sour_records_id = 1, sour_citations_timestamp = xxxx-xx-xx xx:xx:xx)""".stripMargin,
    "genea_notes"            -> NotesTortureExpected.value,
    "rel_sour_records_notes" -> """(notes_id = 11, sour_records_id = 1)
                                  |(notes_id = 12, sour_records_id = 2)""".stripMargin,
    "rel_sour_citations_notes" -> """(notes_id = 8, sour_citations_id = 32)""",
    "rel_indi_notes"           -> """(notes_id = 3, indi_id = 12)
                                    |(notes_id = 14, indi_id = 7)
                                    |(notes_id = 16, indi_id = 11)
                                    |(notes_id = 17, indi_id = 6)
                                    |(notes_id = 18, indi_id = 5)
                                    |(notes_id = 19, indi_id = 4)
                                    |(notes_id = 20, indi_id = 1)
                                    |(notes_id = 21, indi_id = 2)
                                    |(notes_id = 22, indi_id = 3)
                                    |(notes_id = 23, indi_id = 15)
                                    |(notes_id = 24, indi_id = 14)
                                    |(notes_id = 25, indi_id = 13)
                                    |(notes_id = 26, indi_id = 8)
                                    |(notes_id = 27, indi_id = 10)""".stripMargin,
    "rel_familles_notes" -> """(notes_id = 28, familles_id = 7)
                              |(notes_id = 29, familles_id = 3)
                              |(notes_id = 30, familles_id = 6)
                              |(notes_id = 31, familles_id = 4)
                              |(notes_id = 32, familles_id = 1)
                              |(notes_id = 33, familles_id = 2)""".stripMargin,
    "rel_events_notes" -> """(events_details_id = 19, notes_id = 6)""",
    "genea_repository" -> """(repo_name = Family History Library, addr_id = Some(1), repo_rin = 1, repo_timestamp = xxxx-xx-xx xx:xx:xx, repo_id = 1, base = 1)""",
    "genea_address"    -> """(addr_post = 84111, addr_email2 = , addr_fax3 = , addr_phon2 = +1-801-240-1278 (gifts & donations), addr_www1 = , addr_phon3 = +1-801-240-2584 (support), addr_www2 = , addr_www3 = , addr_email1 = , addr_fax1 = , addr_fax2 = , addr_phon1 = +1-801-240-2331 (information), addr_stae = Utah, addr_ctry = USA, addr_email3 = , base = 1, addr_id = 1, addr_city = Salt Lake City, addr_addr = 35 North West Temple
                            |Salt Lake City, UT 84111
                            |USA)""".stripMargin,
    "rel_repo_notes" -> """(notes_id = 2, repo_id = 1)""",
    "genea_infos"    -> """(ged_corp = , nom = test, descriptif = , subm = None, entetes = , medias = None, id = 1)"""
  )

  "gedcom2sql" must {
    "work with TGC551LF.ged" in {
      when(mockJourneyCacheRepository.get(eqTo(PlacesElementsSeparatorQuestion))(using any(), any())).thenReturn(
        Future.successful(Some(PlacesElementsSeparatorForm(",")))
      )
      when(mockJourneyCacheRepository.get(eqTo(PlacesElementsPaddingQuestion))(using any(), any())).thenReturn(
        Future.successful(Some(PlacesElementsPaddingForm("left")))
      )
      when(mockJourneyCacheRepository.get(eqTo(PlacesElementsQuestion))(using any(), any())).thenReturn(
        Future.successful(
          Some(
            PlacesElementsForm(List(PlaceSubdivisionMapping.Locality.toString, PlaceSubdivisionMapping.City.toString))
          )
        )
      )

      val parser: ResultSetParser[Option[Int]] = {
        int("insert_id").singleOpt
      }

      val rowParser: RowParser[Row] =
        RowParser { row =>
          Success(row)
        }

      val result = (for {
        _ <- Future {
          db.withConnection { implicit conn =>
            SQL("SET FOREIGN_KEY_CHECKS=1;")
            SQL(
              "INSERT INTO `genea_infos` (`nom`, `descriptif`, `entetes`, `ged_corp`, `subm`) VALUES ({name}, '', '', '', NULL)"
            )
              .on("name" -> "test")
              .executeInsert[Option[Int]](parser)
          }
        }
        _      <- sut.insertGedcomInDatabase(gedcomPath, 1, "jobId")(using authenticatedRequest)
        result <- Future {
          db.withConnection { implicit conn =>
            val tables =
              SQL"""
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
              """.as(SqlParser.str("table_name").*)

            tables.map { t =>
              val rows =
                SQL(s"SELECT * FROM `$t` ORDER BY 1, 2")
                  .as(rowParser.*)

              val parsedRows = rows
                .map { row =>
                  row.asMap
                    .map {
                      case (col, _) if col.contains("timestamp") =>
                        s"${col.split("\\.").last} = xxxx-xx-xx xx:xx:xx"
                      case (col, value) =>
                        s"${col.split("\\.").last} = ${Option(value).getOrElse("NULL")}"
                    }
                    .mkString("(", ", ", ")")
                }
                .mkString("\n")

              t -> parsedRows
            }.toMap
          }
        }
      } yield result).futureValue

      result.foreach { (key, value) =>
        val expected = expectedOutput.getOrElse(key, "").split("\n")
        val actual   = value.split("\n")

        if (key == "rel_repo_notes") {
          println(value)
        }

        withClue(s" in table $key") {
          actual.zipAll(expected, "<missing row>", "<no row expected>").zipWithIndex.foreach {
            case ((actualLine, expectedLine), index) =>
              withClue(s" at line ${index + 1}:\nactual:   $actualLine\nexpected: $expectedLine\n") {
                actualLine mustBe expectedLine
              }
          }
        }
      }
    }
  }
}

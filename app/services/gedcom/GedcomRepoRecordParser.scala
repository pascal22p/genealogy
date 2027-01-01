package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import cats.syntax.traverse.*
import models.gedcom.GedcomAddressBlock
import models.gedcom.GedcomNode
import models.gedcom.GedcomRepoRecordBlock

@Singleton
class GedcomRepoRecordParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable
) {

  // Tags which can be repeated up to 3 times
  private val contactTags: Set[String] = Set("PHON", "EMAIL", "FAX", "WWW")

  private def readContacts(node: GedcomNode, tag: String): Ior[List[String], List[String]] = {
    val (kept, ignored) = node.children.toList.filter(_.name == tag).splitAt(3)
    val warnings        =
      ignored.map(child => s"Line ${child.lineNumber}: `${child.line}` only 3 $tag are supported")
    val values: Ior[List[String], List[String]] =
      kept.traverse(child => gedcomCommonParser.readTagContent(child).map(_.getOrElse(child.name, "")))
    if (warnings.isEmpty) values else values.addLeft(warnings)
  }

  def readRepoRecordBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomRepoRecordBlock] = {
    /*
    n @<XREF:REPO>@ REPO {1:1}
      +1 NAME <NAME_OF_REPOSITORY> {1:1}
      +1 <<ADDRESS_STRUCTURE>> {0:1}
        n ADDR <ADDRESS_LINE> {0:1}
          +1 CONT <ADDRESS_LINE> {0:M}
          +1 [ADR1|ADR2|ADR3] {0:1} // Not supported
          +1 [CITY|STAE|POST|CTRY] {0:1}
        n [PHON|EMAIL|FAX|WWW] {0:3}
      +1 <<NOTE_STRUCTURE>> {0:M} // Only pointers to note records
      +1 REFN <USER_REFERENCE_NUMBER> {0:M} // Not supported
      +1 RIN <AUTOMATED_RECORD_ID> {0:1}
      +1 <<CHANGE_DATE>> {0:1} // Not supported
     */

    val xref     = gedcomCommonParser.requireXref(node, "REPO")
    val addrNode = node.children.find(_.name == "ADDR")

    // Contact tags can be repeated, they are read separately
    val fieldsIor = gedcomCommonParser.readChildren(
      Some(
        node.copy(children =
          node.children.filterNot(child => contactTags.contains(child.name) || gedcomCommonParser.isNoteLink(child))
        )
      ),
      supported = Set("NAME", "ADDR", "RIN")
    )
    val addressIor = gedcomCommonParser.readChildren(
      addrNode,
      supported = Set("CITY", "STAE", "POST", "CTRY"),
      handledElsewhere = Set("CONC", "CONT")
    )

    for {
      fields   <- fieldsIor
      address  <- addressIor
      phones   <- readContacts(node, "PHON")
      emails   <- readContacts(node, "EMAIL")
      faxes    <- readContacts(node, "FAX")
      websites <- readContacts(node, "WWW")
    } yield {
      val hasAddress = addrNode.isDefined || node.children.exists(child => contactTags.contains(child.name))
      GedcomRepoRecordBlock(
        gedcomHashIdTable.getRepoIdFromString(jobId, xref),
        fields.getOrElse("NAME", ""),
        fields.getOrElse("RIN", ""),
        Option.when(hasAddress)(
          GedcomAddressBlock(
            gedcomHashIdTable.getAddressId(jobId),
            fields.getOrElse("ADDR", ""),
            address.getOrElse("CITY", ""),
            address.getOrElse("STAE", ""),
            address.getOrElse("POST", ""),
            address.getOrElse("CTRY", ""),
            phones,
            emails,
            faxes,
            websites
          )
        ),
        gedcomCommonParser.readNoteLinks(node)
      )
    }
  }

  /* Addresses are inserted first as repositories reference them */
  def gedcomRepoRecordBlock2Sql(nodes: Seq[GedcomRepoRecordBlock], base: Int): Seq[BatchSql] = {
    val addressStatement =
      """INSERT INTO `genea_address` (`addr_id`, `base`, `addr_addr`, `addr_city`, `addr_stae`, `addr_post`, `addr_ctry`, `addr_phon1`, `addr_phon2`, `addr_phon3`, `addr_email1`, `addr_email2`, `addr_email3`, `addr_fax1`, `addr_fax2`, `addr_fax3`, `addr_www1`, `addr_www2`, `addr_www3`)
        |VALUES ({addr_id} + @startAddress, {base}, {addr_addr}, {addr_city}, {addr_stae}, {addr_post}, {addr_ctry}, {addr_phon1}, {addr_phon2}, {addr_phon3}, {addr_email1}, {addr_email2}, {addr_email3}, {addr_fax1}, {addr_fax2}, {addr_fax3}, {addr_www1}, {addr_www2}, {addr_www3})""".stripMargin

    val repoStatement =
      """INSERT INTO `genea_repository` (`repo_id`, `base`, `repo_name`, `repo_rin`, `addr_id`, `repo_timestamp`)
        |VALUES ({repo_id} + @startRepo, {base}, {repo_name}, {repo_rin}, {addr_id} + @startAddress, {repo_timestamp})""".stripMargin

    def numbered(prefix: String, values: Seq[String]): Seq[NamedParameter] =
      (0 to 2).map[NamedParameter](i => s"$prefix${i + 1}" -> values.lift(i).getOrElse(""))

    def batch(statement: String, parameters: Seq[Seq[NamedParameter]]): Option[BatchSql] =
      parameters.headOption.map(head => BatchSql(statement, head, parameters.drop(1)*))

    val addressParameters = nodes.flatMap(_.address.toList).map { address =>
      Seq[NamedParameter](
        "addr_id"   -> address.id,
        "base"      -> base,
        "addr_addr" -> address.address,
        "addr_city" -> address.city,
        "addr_stae" -> address.state,
        "addr_post" -> address.postcode,
        "addr_ctry" -> address.country
      ) ++ numbered("addr_phon", address.phones) ++ numbered("addr_email", address.emails) ++
        numbered("addr_fax", address.faxes) ++ numbered("addr_www", address.websites)
    }

    val repoParameters = nodes.map { repo =>
      Seq[NamedParameter](
        "repo_id"        -> repo.id,
        "base"           -> base,
        "repo_name"      -> repo.name,
        "repo_rin"       -> repo.rin,
        "addr_id"        -> repo.address.map(_.id),
        "repo_timestamp" -> Option.empty[String]
      )
    }

    batch(addressStatement, addressParameters).toList ++ batch(repoStatement, repoParameters).toList
  }
}

package services.gedcom

import testUtils.BaseSpec

class GedcomHashIdTableSpec extends BaseSpec {

  "getRepoIdFromString" must {
    "return sequential ids and the same id for a known xref" in {
      val sut = new GedcomHashIdTable

      sut.getRepoIdFromString("job1", "R1") mustBe 0
      sut.getRepoIdFromString("job1", "R2") mustBe 1
      sut.getRepoIdFromString("job1", "R1") mustBe 0
      sut.getRepoIdFromString("job1", "R3") mustBe 2
    }

    "be scoped per job" in {
      val sut = new GedcomHashIdTable

      sut.getRepoIdFromString("job1", "R1") mustBe 0
      sut.getRepoIdFromString("job2", "R2") mustBe 0
      sut.getRepoIdFromString("job2", "R1") mustBe 1
      sut.getRepoIdFromString("job1", "R2") mustBe 1
    }
  }

  "getAddressId" must {
    "return sequential ids scoped per job" in {
      val sut = new GedcomHashIdTable

      sut.getAddressId("job1") mustBe 0
      sut.getAddressId("job1") mustBe 1
      sut.getAddressId("job2") mustBe 0
      sut.getAddressId("job1") mustBe 2
    }
  }

  "clearAllData" must {
    "reset the repo and address ids of the given job only" in {
      val sut = new GedcomHashIdTable

      sut.getRepoIdFromString("job1", "R1") mustBe 0
      sut.getAddressId("job1") mustBe 0
      sut.getRepoIdFromString("job2", "R1") mustBe 0
      sut.getAddressId("job2") mustBe 0

      sut.clearAllData("job1")

      sut.getRepoIdFromString("job1", "R2") mustBe 0
      sut.getRepoIdFromString("job1", "R1") mustBe 1
      sut.getAddressId("job1") mustBe 0
      sut.getRepoIdFromString("job2", "R2") mustBe 1
      sut.getAddressId("job2") mustBe 1
    }
  }
}

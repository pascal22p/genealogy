package utils

import testUtils.BaseSpec

class IsWebUrlSpec extends BaseSpec {

  "IsWebUrl" must {
    "accept http and https URLs" in {
      IsWebUrl("http://example.com") mustBe true
      IsWebUrl("HTTPS://example.com") mustBe true
    }

    "reject any other value" in {
      Seq(
        "javascript:alert(1)",
        "JavaScript:alert(1)",
        " javascript:alert(1)",
        "data:text/html,<script>alert(1)</script>",
        "vbscript:msgbox(1)",
        "//example.com",
        "www.example.com",
        ""
      ).foreach(url => IsWebUrl(url) mustBe false)
    }
  }
}

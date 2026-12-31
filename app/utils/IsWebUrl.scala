package utils

import java.util.Locale

/* Allow list of schemes which are safe to use as a link target */
object IsWebUrl {
  def apply(url: String): Boolean = {
    val lowerCase = url.toLowerCase(Locale.ENGLISH)
    lowerCase.startsWith("http://") || lowerCase.startsWith("https://")
  }
}

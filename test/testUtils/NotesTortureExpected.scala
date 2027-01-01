package testUtils

object NotesTortureExpected {
  val value: String =
    """(notes_id = 1, base = 1, notes_text = Test link to a graphics file about the main Submitter of this file., notes_timestamp = Some(1999-05-24 16:39:55.0))
      |(notes_id = 2, base = 1, notes_text = Comments on "Family History Library" REPOSITORY Record.
      |
      |This record uses all possible GEDCOM tags for a REPOSITORY record. Some things to look for are:
      |
      |1. The address is specified twice. Once in a multi-line address record and once in separate lines. The first method is usually enough. The second method is to be more specific about parts of the address. Is everything imported?
      |
      |2. There are multiple phone numbers. Are they all imported?, notes_timestamp = Some(2000-03-12 11:44:05.0))
      |(notes_id = 3, base = 1, notes_text = Comments on "Joseph Tag Torture" INDIVIDUAL Record.
      |
      |This record contains all possible types of data that can be stored in an INDIVIDUAL (INDI) GEDCOM record. Here are some comments on the data tested here and things to look for when this file is imported into any GEDCOM application:
      |
      |1. This record has two NAME structures. How will a program handle this type of data which is allowed in GEDCOM? (Because some GEDCOM files get very bothered by a second name, the files TGC551.ged and TGC551LF files are identical to the TGC55.ged and TGC55LF.ged files except only one name structure is used for this individual - hence the "1" in their names).
      |
      |2. The first NAME structure has all possible subordinate tags for a NAME structure including source and notes a source citation and some notes. The second NAME structure (when used) has a source citation and some notes. Are these all imported?
      |
      |3. The Birth and Death events use all possible fields including subordinate tags, sources, multimedia links (in Birth), and notes. The birth data has an attached family link which is sometimes needed in case of ambiguous parentage.
      |
      |4. This individual has two spouses. The links to the spouses have attached notes.
      |
      |5. This individual has two sets of parents - natural parents and adoptive parents. Each parent link has attached notes. The adoptive parents has a subordinate pedigree (PEDI) tag.
      |
      |6. This individual has all possible events (including a generic event or EVEN structure). The GEDCOM tags for the events are given in the TYPE tag of each event. Some comments are:
      |a. The baptism record has all possible tags for event detail.
      |b. There are 2 christening records to see how programs react to duplicate events (which are allowed).
      |c. The adoption event has a family link to give more information about adoptive parentage.
      |d. The cremation event (CREM) has no data except a "Y" in the first line to indicate that the event has occurred. The importing software should keep this event in this record even though it contains no data (The GEDCOM tag is not in this TYPE tag).
      |e. The LDS Baptism event tests all possible detail tags for an LDS ordinance.
      |f. The LDS confirmation has no data except a "Y" in the first line to indicate that the event has occurred. The importing software should keep this event in this record even though it contains no data.
      |g. The date fields in the various events test the possible GEDCOM methods for expressing dates, approximate dates, date ranges, and interpreted dates. There are also a few Hebrew dates, French Republic dates. and "B.C" dates.
      |
      |7. The residence structure use all possible subordinate tags in the address part of the residence.
      |
      |8. This individual has all possible attributes. The GEDCOM tags for the attributes are given in the TYPE tag of each attribute. Some notes are:
      |a. There are 2 occupation attributes to test how programs handle multiple tags of the same type (which is allowed).
      |b. The first OCCU attribute uses all possible subordinate tags for an attribute.
      |
      |9. This record has three note structures. The first is this set of notes which is in a separate NOTE record. The other two are NOTE structures embedded in the record. Are all imported and kept separate? Furthermore, the two embedded note structures have subordinate source citations. The second set of notes has a source citation to a SOURCE record and the third set of notes has an embedded source citation.
      |
      |10. This record has three source citations. Two are citations to a SOURCE record; one is an embedded source citation (used in older GEDCOM files).
      |
      |11. This record has one link to a multimedia file. For more testing of multimedia links, see the "Standard GEDCOM Filelinks," "Nonstandard Multimedia Filelinks," "General Custom Filelinks," and "Extra URL Filelinks" INDIVIDUAL records.
      |
      |12. This individual has one alias and two associations. All possible tags in the first association link are used.
      |
      |13. This record is linked to a submitter and to two submitters with interest in the ancestors and descendants of this individual.
      |
      |14. This record has all remaining tags allowed in individual records for user reference number, record ID, record file number, ancestral file number, and the changed date., notes_timestamp = Some(2001-01-12 00:36:39.0))
      |(notes_id = 4, base = 1, notes_text = Notes on this LDS event. All possible LDS ordinance detail tags are used in this event., notes_timestamp = Some(2000-03-06 22:05:42.0))
      |(notes_id = 5, base = 1, notes_text = Notes on this LDS Spouse Sealing Event., notes_timestamp = Some(1999-05-26 22:38:25.0))
      |(notes_id = 6, base = 1, notes_text = Some specific note about the birth event.
      |
      |These notes are in a separate NOTE record. These notes also have their own source citation structure., notes_timestamp = Some(2000-06-18 01:09:46.0))
      |(notes_id = 7, base = 1, notes_text = These are notes in a NOTE record. It is a bit redundant, but you can add source citations directly to NOTE records in addition to adding source citations to the initial GEDCOM structure that the notes are about.
      |
      |This example source citation in a NOTE record has all possible source citation fields filled in., notes_timestamp = Some(1999-06-09 13:16:57.0))
      |(notes_id = 8, base = 1, notes_text = A possessions source note., notes_timestamp = Some(2000-06-18 01:37:42.0))
      |(notes_id = 9, base = 1, notes_text = This is a second source citation in this record., notes_timestamp = Some(2000-03-06 22:18:51.0))
      |(notes_id = 10, base = 1, notes_text = These notes can be used to add more information about the multimedia file linked to this SOURCE record., notes_timestamp = Some(2000-03-12 09:49:23.0))
      |(notes_id = 11, base = 1, notes_text = Comments on "Everything You Every Wanted to Know about GEDCOM Tags" SOURCE Record.
      |
      |This is a set of notes about this SOURCE record. These notes are for anything else needed. There are other places to enter notes about the storage of the source (in the Repository link) and about the data in the source (in the DATA structure).
      |
      |This particular SOURCE record uses all possible GEDCOM tags for a SOURCE record. Some things to check are:
      |
      |1. Are the separate notes structures in the Repository link and the DATA structure preserved on importing?
      |
      |2. Does the software recognize two sets of event types in the DATA structure?
      |
      |3. Are the multimedia links preserved?
      |
      |4. This record as two sets of notes - this one in a separate record and a second one embedded in the SOURCE record. Are they both imported and kept separate?, notes_timestamp = Some(2000-06-13 17:04:24.0))
      |(notes_id = 12, base = 1, notes_text = Comments on "All I Know About GEDCOM, I Learned on the Internet" SOURCE record.
      |
      |This is another SOURCE record. How does the importing software handle multiple sources in the GEDCOM file? This source only fills a few GEDCOM structures., notes_timestamp = Some(2000-03-12 12:46:21.0))
      |(notes_id = 13, base = 1, notes_text = How does software handle embedded SOURCE records on import? Such source citations are common in old GEDCOM files. More modern GEDCOM files should use source citations to SOURCE records., notes_timestamp = Some(2000-03-12 10:56:56.0))
      |(notes_id = 14, base = 1, notes_text = Comments on "Standard GEDCOM Filelinks" INDIVIDUAL Record.
      |
      |The GEDCOM standard lets you link records to multimedia objects kept in separate files. When GEDCOM 5.5 was released, it only mentioned allowing links to a small number of multimedia files types and some of them are Windows-only file types. The recommended list is
      |
      |bmp - Windows but map file
      |gif - Bit map, 256 color GIF files (common on the Internet)
      |jpeg - Bit-mapped files developed for photographs (also common on the Internet)
      |ole - Linked object
      |pcx - Windows paintbrush file
      |tiff - Tagged image format file
      |wav - Windows sound file
      |
      |This INDIVIDUAL record has links to this limited set of multimedia files (except for ole). These links are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag.
      |
      |It does not make sense to limit files links to this small set of file types. It does not allow for future file types and, for example, it ignores movie files types. You can visit the "Nonstandard Multimedia Filelinks" record to see links to other types of multimedia files. You can visit the "General Custom Filelinks" and the "Extra URL Filelinks" records to see links to any file type and to universal resource locators.
      |
      |NOTE: The path names for the linked files here are just the file names. A good GEDCOM program should search for the files and might look first in the same folder as this test GEDCOM file. A weaker program might be unable to locate these files and you will have to enter the full path names.
      |
      |EMBEDDED Multimedia Object:
      |GEDCOM 5.5 has a method for encoding multimedia objects and storing them in MULTIMEDIA Records. This INDIVIDUAL has a link to such an embedded object. The object has encoded data, written using the GEDCOM 5.5 encoding algorithm, for the image of a small flower. To my knowledge, there are no genealogy programs that can actually read and decode such objects. The main reason for inclusion of the object here is to see how programs will treat this record. Good programs will leave them in the file (it is bad manners to delete someone's data). Bad programs will simple delete the object from the file., notes_timestamp = Some(2001-01-11 15:41:51.0))
      |(notes_id = 15, base = 1, notes_text = A note about this LDS spouse sealing source., notes_timestamp = Some(2000-03-12 12:32:13.0))
      |(notes_id = 16, base = 1, notes_text = Comments on "Chris Locked Torture" record.
      |
      |These notes test line breaking in note records with multiple lines. These notes are for a locked individual and thus you should not be able to edit them.
      |
      |TEST #1: Line breaks in the middle of a word
      |These lines appear together. The word TEST should appear as a single word and not be broken onto two lines.
      |
      |TEST #2: Translation of "at" signs
      |The GEDCOM standard says the "@" sign should appear in any text in the file as double "@@" signs. This recommendation is superfluous, because there is never a case when an "@" sign in data can be confused with other GEDCOM uses of the "@" sign. The question here is how does the software import:
      |
      |A single @ sign in some notes entered by using two characters.
      |
      |If all "at" signs above appear above as 2 or 4 at signs, that GEDCOM software is not converting double at signs to single at signs.
      |
      |TEST #3: Bad line breaks between word but a forgotten space
      |A little below, the words "End" and "Start" are on two lines in the note record. The line with "End," however, forgot the required trailing blank. Thus, a proper importing of these bad notes should combine the two words with no space between "End" and "Start". Here is EndStart as described above. They should appear as one word.
      |
      |TEST #4: Blank lines
      |The above paragraphs should have blank lines between them., notes_timestamp = Some(2001-01-11 15:35:25.0))
      |(notes_id = 17, base = 1, notes_text = Comments on "Nonstandard Multimedia Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks"  for those file types). This INDIVIDUAL record has links to other types of multimedia files including movie files, other image file types, and some Macintosh file types.
      |
      |What will a genealogy program do when in encounters to logical extensions to GEDCOM file links? Good programs will follow the links. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data).
      |
      |Some other possible multimedia file type not yet linked to this record are:
      |avi - Microsoft movie file
      |midi - sound file
      |mp3 - music file, notes_timestamp = Some(2001-01-11 15:43:04.0))
      |(notes_id = 18, base = 1, notes_text = Comments on "General Custom Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of multimedia file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks" for those file types). The INDIVIDUAL record "Nonstandard Multimedia Filelinks" has sample links to other types of multimedia files not included in the standard GEDCOM list. This INDIVIDUAL record has links to some non-multimedia files types.
      |
      |What will a genealogy program do when it encounters such logical extensions to GEDCOM file links? Good programs will follow the links. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data)., notes_timestamp = Some(2000-06-20 01:06:34.0))
      |(notes_id = 19, base = 1, notes_text = Comments on "Extra URL Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of multimedia file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks" for those file types) or even to limit them to local files. This INDIVIDUAL record has a series of links with universal resource locators (URL) in the FILE tag and the file "URL" in the FORM tag.
      |
      |The sample URL links include links to a web sites, a link to an FTP site, and a link to send email.
      |
      |This extension of file links to URL links is non-standard GEDCOM. What will a genealogy program do when in encounters URL file links? Cleaver programs will find the file on the Internet using your default browser, FTP program, or email program. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data)., notes_timestamp = Some(2000-06-20 01:09:48.0))
      |(notes_id = 20, base = 1, notes_text = Comments on "Charlie Accented ANSEL" INDIVIDUAL Record.
      |
      |To represent accented characters, the ANSEL character set uses two-byte codes. The first byte is E0 to FB or FE (hexadecimal); the second byte is the letter to be accented.
      |
      |These notes have all possible accented characters. How many of the characters are represented correctly? Even programs that fully support ANSEL will not draw all these accented characters correctly. Many of them correspond to accents that can not be found in any langauge and therefore do not correspond to any computer fonts.
      |
      |code: E0 (Unicode: hook above, 0309) low rising tone mark
      |ẢB̉C̉D̉ẺF̉G̉H̉ỈJ̉K̉L̉M̉
      |N̉ỎP̉Q̉R̉S̉T̉ỦV̉W̉X̉ỶZ̉
      |ảb̉c̉d̉ẻf̉g̉h̉ỉj̉k̉l̉m̉
      |n̉ỏp̉q̉r̉s̉t̉ủv̉w̉x̉ỷz̉
      |
      |code: E1 (Unicode: grave, 0300) grave accent
      |ÀB̀C̀D̀ÈF̀G̀H̀ÌJ̀K̀L̀M̀
      |ǸÒP̀Q̀R̀S̀T̀ÙV̀ẀX̀ỲZ̀
      |àb̀c̀d̀èf̀g̀h̀ìj̀k̀l̀m̀
      |ǹòp̀q̀r̀s̀t̀ùv̀ẁx̀ỳz̀
      |
      |code: E2 (Unicode: acute, 0301) acute accent:
      |ÁB́ĆD́ÉF́ǴH́ÍJ́ḰĹḾ
      |ŃÓṔQ́ŔŚT́ÚV́ẂX́ÝŹ
      |áb́ćd́éf́ǵh́íj́ḱĺḿ
      |ńíṕq́ŕśt́úv́ẃx́ýź
      |
      |code: E3 (Unicode: circumflex, 0302) circumflex accent
      |ÂB̂ĈD̂ÊF̂ĜĤÎĴK̂L̂M̂
      |N̂ÔP̂Q̂R̂ŜT̂ÛV̂ŴX̂ŶẐ
      |âb̂ĉd̂êf̂ĝĥîĵk̂l̂m̂
      |n̂ôp̂q̂r̂ŝt̂ûv̂ŵx̂ŷẑ
      |
      |code: E4 (Unicode: tilde, 0303) tilde
      |ÃB̃C̃D̃ẼF̃G̃H̃ĨJ̃K̃L̃M̃
      |ÑÕP̃Q̃R̃S̃T̃ŨṼW̃X̃ỸZ̃
      |Ñb̃c̃d̃ẽf̃g̃h̃ĩj̃k̃l̃m̃
      |ñõp̃q̃r̃s̃t̃ũṽw̃x̃ỹz̃
      |
      |code: E5 (Unicode: macron, 0304) macron
      |ĀB̄C̄D̄ĒF̄ḠH̄ĪJ̄K̄L̄M̄
      |N̄ŌP̄Q̄R̄S̄T̄ŪV̄W̄X̄ȲZ̄
      |āb̄c̄d̄ēf̄ḡh̄īj̄k̄l̄m̄
      |n̄ōp̄q̄r̄s̄t̄ūv̄w̄x̄ȳz̄
      |
      |code: E6 (Unicode: breve, 0306) breve
      |ĂB̆C̆D̆ĔF̆ĞH̆ĬJ̆K̆L̆M̆
      |N̆ŎP̆Q̆R̆S̆T̆ŬV̆W̆X̆Y̆Z̆
      |ăb̆c̆d̆ĕf̆ğh̆ĭj̆k̆l̆m̆
      |n̆ŏp̆q̆r̆s̆t̆ŭv̆w̆x̆y̆z̆
      |
      |code: E7 (Unicode: dot above, 0307) dot above
      |ȦḂĊḊĖḞĠḢİJ̇K̇L̇Ṁ
      |ṄȮṖQ̇ṘṠṪU̇V̇ẆẊẎŻ
      |ȧḃċḋėḟġḣi̇j̇k̇l̇ṁ
      |ṅȯṗq̇ṙṡṫu̇v̇ẇẋẏż
      |
      |code: E8 (Unicode: diaeresis, 0308) umlaut (dieresis)
      |ÄB̈C̈D̈ËF̈G̈ḦÏJ̈K̈L̈M̈
      |N̈ÖP̈Q̈R̈S̈T̈ÜV̈ẄẌŸZ̈
      |äb̈c̈d̈ëf̈g̈ḧïj̈k̈l̈m̈
      |n̈öp̈q̈r̈s̈ẗüv̈ẅẍÿz̈
      |
      |code: E9 (Unicode: caron, 030C) hacek
      |ǍB̌ČĎĚF̌ǦȞǏJ̌ǨĽM̌
      |ŇǑP̌Q̌ŘŠŤǓV̌W̌X̌Y̌Ž
      |ǎb̌čďěf̌ǧȟǐǰǩľm̌
      |ňǒp̌q̌řšťǔv̌w̌x̌y̌ž
      |
      |code: EA (Unicode: ring above, 030A) circle above (angstrom)
      |ÅB̊C̊D̊E̊F̊G̊H̊I̊J̊K̊L̊M̊
      |N̊O̊P̊Q̊R̊S̊T̊ŮV̊W̊X̊Y̊Z̊
      |åb̊c̊d̊e̊f̊g̊h̊i̊j̊k̊l̊m̊
      |n̊o̊p̊q̊r̊s̊t̊ův̊ẘx̊ẙz̊
      |
      |code: EB (Unicode: ligature left half, FE20) ligature, left half
      |A︠B︠C︠D︠E︠F︠G︠H︠I︠J︠K︠L︠M︠
      |N︠O︠P︠Q︠R︠S︠T︠U︠V︠W︠X︠Y︠Z︠
      |a︠b︠c︠d︠e︠f︠g︠h︠i︠j︠k︠l︠m︠
      |n︠o︠p︠q︠r︠s︠t︠u︠v︠w︠x︠y︠z︠
      |
      |code: EC (Unicode: ligature right half, FE21) ligature, right half
      |A︡B︡C︡D︡E︡F︡G︡H︡I︡J︡K︡L︡M︡
      |N︡O︡P︡Q︡R︡S︡T︡U︡V︡W︡X︡Y︡Z︡
      |a︡b︡c︡d︡e︡f︡g︡h︡i︡j︡k︡l︡m︡
      |n︡o︡p︡q︡r︡s︡t︡u︡v︡w︡x︡y︡z︡
      |
      |code: ED (Unicode: comma above right, 0315) high comma, off center
      |A̕B̕C̕D̕E̕F̕G̕H̕I̕J̕K̕L̕M̕
      |N̕O̕P̕Q̕R̕S̕T̕U̕V̕W̕X̕Y̕Z̕
      |a̕b̕c̕d̕e̕f̕g̕h̕i̕j̕k̕l̕m̕
      |n̕o̕p̕q̕r̕s̕t̕u̕v̕w̕x̕y̕z̕
      |
      |code: EE (Unicode: double acute, 030B) double acute accent
      |A̋B̋C̋D̋E̋F̋G̋H̋I̋J̋K̋L̋M̋
      |N̋ŐP̋Q̋R̋S̋T̋ŰV̋W̋X̋Y̋Z̋
      |a̋b̋c̋d̋e̋f̋g̋h̋i̋j̋k̋l̋m̋
      |n̋őp̋q̋r̋s̋t̋űv̋w̋x̋y̋z̋
      |
      |code: EF (Unicode: candrabindu, 0310) candrabindu
      |A̐B̐C̐D̐E̐F̐G̐H̐I̐J̐K̐L̐M̐
      |N̐O̐P̐Q̐R̐S̐T̐U̐V̐W̐X̐Y̐Z̐
      |a̐b̐c̐d̐e̐f̐g̐h̐i̐j̐k̐l̐m̐
      |n̐o̐p̐q̐r̐s̐t̐u̐v̐w̐x̐y̐z̐
      |
      |code: F0 (Unicode: cedilla, 0327) cedilla
      |A̧B̧ÇḐȨF̧ĢḨI̧J̧ĶĻM̧
      |ŅO̧P̧Q̧ŖŞŢU̧V̧W̧X̧Y̧Z̧
      |a̧b̧çḑȩf̧ģḩi̧j̧ķļm̧
      |ņo̧p̧q̧ŗşţu̧v̧w̧x̧y̧z̧
      |
      |code: F1 (Unicode: ogonek, 0328) right hook
      |ĄB̨C̨D̨ĘF̨G̨H̨ĮJ̨K̨L̨M̨
      |N̨ǪP̨Q̨R̨S̨T̨ŲV̨W̨X̨Y̨Z̨
      |ąb̨c̨d̨ęf̨g̨h̨įj̨k̨l̨m̨
      |n̨ǫp̨q̨r̨s̨t̨ųv̨w̨x̨y̨z̨
      |
      |code: F2 (Unicode: dot below, 0323) dot below
      |ẠḄC̣ḌẸF̣G̣ḤỊJ̣ḲḶṂ
      |ṆỌP̣Q̣ṚṢṬỤṾẈX̣ỴẒ
      |ạḅc̣ḍẹf̣g̣ḥịj̣ḳḷṃ
      |ṇọp̣q̣ṛṣṭụṿẉx̣ỵẓ
      |
      |code: F3 (Unicode: diaeresis below, 0324) double dot below
      |A̤B̤C̤D̤E̤F̤G̤H̤I̤J̤K̤L̤M̤
      |N̤O̤P̤Q̤R̤S̤T̤ṲV̤W̤X̤Y̤Z̤
      |a̤b̤c̤d̤e̤f̤g̤h̤i̤j̤k̤l̤m̤
      |n̤o̤p̤q̤r̤s̤t̤ṳv̤w̤x̤y̤z̤
      |
      |code: F4 (Unicode: ring below, 0325) circle below
      |ḀB̥C̥D̥E̥F̥G̥H̥I̥J̥K̥L̥M̥
      |N̥O̥P̥Q̥R̥S̥T̥U̥V̥W̥X̥Y̥Z̥
      |ḁb̥c̥d̥e̥f̥g̥h̥i̥j̥k̥l̥m̥
      |n̥o̥p̥q̥r̥s̥t̥u̥v̥w̥x̥y̥z̥
      |
      |code: F5 (Unicode: double low line, 0333) double underscore
      |A̳B̳C̳D̳E̳F̳G̳H̳I̳J̳K̳L̳M̳
      |N̳O̳P̳Q̳R̳S̳T̳U̳V̳W̳X̳Y̳Z̳
      |a̳b̳c̳d̳e̳f̳g̳h̳i̳j̳k̳l̳m̳
      |n̳o̳p̳q̳r̳s̳t̳u̳v̳w̳x̳y̳z̳
      |
      |code: F6 (Unicode: line below, 0332) underscore
      |A̲B̲C̲D̲E̲F̲G̲H̲I̲J̲K̲L̲M̲
      |N̲O̲P̲Q̲R̲S̲T̲U̲V̲W̲X̲Y̲Z̲
      |a̲b̲c̲d̲e̲f̲g̲h̲i̲j̲k̲l̲m̲
      |n̲o̲p̲q̲r̲s̲t̲u̲v̲w̲x̲y̲z̲
      |
      |code: F7 (Unicode: comma below, 0326) left hook
      |A̦B̦C̦D̦E̦F̦G̦H̦I̦J̦K̦L̦M̦
      |N̦O̦P̦Q̦R̦ȘȚU̦V̦W̦X̦Y̦Z̦
      |a̦b̦c̦d̦e̦f̦g̦h̦i̦j̦k̦l̦m̦
      |n̦o̦p̦q̦r̦șțu̦v̦w̦x̦y̦z̦
      |
      |code: F8 (Unicode: left half ring below, 031C) right cedilla
      |A̜B̜C̜D̜E̜F̜G̜H̜I̜J̜K̜L̜M̜
      |N̜O̜P̜Q̜R̜S̜T̜U̜V̜W̜X̜Y̜Z̜
      |a̜b̜c̜d̜e̜f̜g̜h̜i̜j̜k̜l̜m̜
      |n̜o̜p̜q̜r̜s̜t̜u̜v̜w̜x̜y̜z̜
      |
      |code: F9 (Unicode: breve below, 032E) half circle below
      |A̮B̮C̮D̮E̮F̮G̮ḪI̮J̮K̮L̮M̮
      |N̮O̮P̮Q̮R̮S̮T̮U̮V̮W̮X̮Y̮Z̮
      |a̮b̮c̮d̮e̮f̮g̮ḫi̮j̮k̮l̮m̮
      |n̮o̮p̮q̮r̮s̮t̮u̮v̮w̮x̮y̮z̮
      |
      |code: FA (Unicode: double tilde left half, FE22) double tilde, left half
      |A︢B︢C︢D︢E︢F︢G︢H︢I︢J︢K︢L︢M︢
      |N︢O︢P︢Q︢R︢S︢T︢U︢V︢W︢X︢Y︢Z︢
      |a︢b︢c︢d︢e︢f︢g︢h︢i︢j︢k︢l︢m︢
      |n︢o︢p︢q︢r︢s︢t︢u︢v︢w︢x︢y︢z︢
      |
      |code: FB (Unicode: double tilde right half, FE23) double tilde, right half
      |A︣B︣C︣D︣E︣F︣G︣H︣I︣J︣K︣L︣M︣
      |N︣O︣P︣Q︣R︣S︣T︣U︣V︣W︣X︣Y︣Z︣
      |a︣b︣c︣d︣e︣f︣g︣h︣i︣j︣k︣l︣m︣
      |n︣o︣p︣q︣r︣s︣t︣u︣v︣w︣x︣y︣z︣
      |
      |code: FE (Unicode: comma above, 0313) high comma, centered
      |A̓B̓C̓D̓E̓F̓G̓H̓I̓J̓K̓L̓M̓
      |N̓O̓P̓Q̓R̓S̓T̓U̓V̓W̓X̓Y̓Z̓
      |a̓b̓c̓d̓e̓f̓g̓h̓i̓j̓k̓l̓m̓
      |n̓o̓p̓q̓r̓s̓t̓u̓v̓w̓x̓y̓z̓, notes_timestamp = Some(2001-01-12 00:32:24.0))
      |(notes_id = 21, base = 1, notes_text = Comments on "Lucy Special ANSEL" INDIVIDUAL Record.
      |
      |The following are the special characters supported by the ANSEL character set. The first two letters are the Hex code. The following text describes the character. Finally, that character, or a character as close as possible to that character, should appear in the parentheses.
      |
      |A1 slash l - uppercase (Ł)
      |A2 slash o - uppercase (Ø)
      |A3 slash d - uppercase (Đ)
      |A4 thorn - uppercase (Þ)
      |A5 ligature ae - uppercase (Æ)
      |A6 ligature oe - uppercase (Œ)
      |A7 single prime (ʹ)
      |A8 middle dot (·)
      |A9 musical flat (♭)
      |AA registered sign (®)
      |AB plus-or-minus (±)
      |AC hook o - uppercase (Ơ)
      |AD hook u - uppercase (Ư)
      |AE left half ring (ʼ)
      |BO right half ring (ʻ)
      |B1 slash l - lowercase (ł)
      |B2 slash o - lowercase (ø)
      |B3 slash d - lowercase (đ)
      |B4 thorn - lowercase (þ)
      |B5 ligature ae - lowercase (æ)
      |B6 ligature oe - lowercase (œ)
      |B7 double prime (ʺ)
      |B8 dotless i - lowercase (ı)
      |B9 british pound (£)
      |BA eth (ð)
      |BC hook o - lowercase (ơ)
      |BD hook u - lowercase (ư)
      |BE empty box - LDS extension (□)
      |BF black box - LDS extensions (■)
      |CO degree sign (°)
      |C1 script l (ℓ)
      |C2 phonograph copyright mark (℗)
      |C3 copyright symbol (©)
      |C4 musical sharp (♯)
      |C5 inverted question mark (¿)
      |C6 inverted exclamation mark (¡)
      |CD midline e - LDS extension (e)
      |CE midline o - LDS extension (o)
      |CF es zet (ß), notes_timestamp = Some(2000-06-13 16:28:45.0))
      |(notes_id = 22, base = 1, notes_text = Comments on "Teresa Mary Caregiver" INDIVIDUAL Record.
      |
      |This record is the adoptive mother of "Joseph Tag Torture". She is linked to a family record, but there is no husband in that record., notes_timestamp = Some(2000-06-13 17:14:28.0))
      |(notes_id = 23, base = 1, notes_text = Comments on "William Joseph Torture" INDIVIDUAL Record.
      |
      |This record is the natural father of "Joseph Tag Torture". He is linked to a family record, but there is no wife in that record., notes_timestamp = Some(2001-01-11 15:31:12.0))
      |(notes_id = 24, base = 1, notes_text = Comments on "Sandy Privacy Torture" INDIVIDUAL Record.
      |
      |This record has a restriction setting of "privacy." In public applications of GEDCOM files, "privacy" records should be hidden from all viewing and printing. It is less clear how GEDCOM software on your own PC reading your own copies of GEDCOM files should treat "privacy" records. At a minimum, it should import and preserve the "privacy" setting., notes_timestamp = Some(2001-01-11 15:36:50.0))
      |(notes_id = 25, base = 1, notes_text = Comments on "Pat Smith Torture" INDIVIDUAL Record.
      |
      |The record simply provides a child to "Joseph Tag Torture" in his family with "Mary First Jones" as his spouse., notes_timestamp = Some(2001-01-11 15:40:04.0))
      |(notes_id = 26, base = 1, notes_text = Comments on "Mary First Jones" INDIVIDUAL Record.
      |
      |This record is used to provide the first wife to "Joseph Tag Torture." Not many other tags are used., notes_timestamp = Some(2001-01-11 15:38:17.0))
      |(notes_id = 27, base = 1, notes_text = Comments on "Elizabeth Second Smith" INDIVIDUAL Record.
      |
      |This record is used to provide a second wife to "Joseph Tag Torture." Not many other tags are used., notes_timestamp = Some(2001-01-11 15:38:55.0))
      |(notes_id = 28, base = 1, notes_text = Comments on "William Joseph Torture-<unknown>" FAMILY Record.
      |
      |This record has the natural father of "Joseph Tag Torture." The wife is not known., notes_timestamp = Some(2001-01-11 16:49:33.0))
      |(notes_id = 29, base = 1, notes_text = Comments on "<unknown>-Teresa Mary Caregiver" FAMILY Record.
      |
      |This record has the adoptive mother of "Joseph Tag Torture." The husband is not known., notes_timestamp = Some(2001-01-11 16:50:06.0))
      |(notes_id = 30, base = 1, notes_text = Comments on "Joseph Tag Torture-Elizabeth Second Smith" FAMILY Record.
      |
      |This record has a second marriage for "Joseph Tag Torture" and the family has one child., notes_timestamp = Some(2001-01-11 16:50:21.0))
      |(notes_id = 31, base = 1, notes_text = Comments on "Standard GEDCOM Filelinks-Torture GEDCOM Matriarch" FAMILY record.
      |
      |The children in this family test logical extensions to the GEDCOM method for linking to a multimedia file., notes_timestamp = Some(2001-01-11 16:51:33.0))
      |(notes_id = 32, base = 1, notes_text = Comments on "Charlie Accented ANSEL-Lucy Special ANSEL" FAMILY Record.
      |
      |The two spouses in this family test reading of the ANSEL character set., notes_timestamp = Some(2001-01-11 16:52:38.0))
      |(notes_id = 33, base = 1, notes_text = Comments on "<unknown>-Nonstandard Multimedia Filelinks" FAMILY Record.
      |
      |The record is simply used to make family connections between records in this file., notes_timestamp = Some(2001-01-11 16:53:38.0))""".stripMargin
}

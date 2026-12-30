package testUtils

object NotesTortureExpected {
  val value: String =
    """(notes_id = 1, base = 1, notes_text = Test link to a graphics file about the main Submitter of this file., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 2, base = 1, notes_text = Comments on "Family History Library" REPOSITORY Record.
      |
      |This record uses all possible GEDCOM tags for a REPOSITORY record. Some things to look for are:
      |
      |1. The address is specified twice. Once in a multi-line address record and once in separate lines. The first method is usually enough. The second method is to be more specific about parts of the address. Is everything imported?
      |
      |2. There are multiple phone numbers. Are they all imported?, notes_timestamp = xxxx-xx-xx xx:xx:xx)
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
      |14. This record has all remaining tags allowed in individual records for user reference number, record ID, record file number, ancestral file number, and the changed date., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 4, base = 1, notes_text = Notes on this LDS event. All possible LDS ordinance detail tags are used in this event., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 5, base = 1, notes_text = Notes on this LDS Spouse Sealing Event., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 6, base = 1, notes_text = Some specific note about the birth event.
      |
      |These notes are in a separate NOTE record. These notes also have their own source citation structure., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 7, base = 1, notes_text = These are notes in a NOTE record. It is a bit redundant, but you can add source citations directly to NOTE records in addition to adding source citations to the initial GEDCOM structure that the notes are about.
      |
      |This example source citation in a NOTE record has all possible source citation fields filled in., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 8, base = 1, notes_text = A possessions source note., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 9, base = 1, notes_text = This is a second source citation in this record., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 10, base = 1, notes_text = These notes can be used to add more information about the multimedia file linked to this SOURCE record., notes_timestamp = xxxx-xx-xx xx:xx:xx)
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
      |4. This record as two sets of notes - this one in a separate record and a second one embedded in the SOURCE record. Are they both imported and kept separate?, notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 12, base = 1, notes_text = Comments on "All I Know About GEDCOM, I Learned on the Internet" SOURCE record.
      |
      |This is another SOURCE record. How does the importing software handle multiple sources in the GEDCOM file? This source only fills a few GEDCOM structures., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 13, base = 1, notes_text = How does software handle embedded SOURCE records on import? Such source citations are common in old GEDCOM files. More modern GEDCOM files should use source citations to SOURCE records., notes_timestamp = xxxx-xx-xx xx:xx:xx)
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
      |GEDCOM 5.5 has a method for encoding multimedia objects and storing them in MULTIMEDIA Records. This INDIVIDUAL has a link to such an embedded object. The object has encoded data, written using the GEDCOM 5.5 encoding algorithm, for the image of a small flower. To my knowledge, there are no genealogy programs that can actually read and decode such objects. The main reason for inclusion of the object here is to see how programs will treat this record. Good programs will leave them in the file (it is bad manners to delete someone's data). Bad programs will simple delete the object from the file., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 15, base = 1, notes_text = A note about this LDS spouse sealing source., notes_timestamp = xxxx-xx-xx xx:xx:xx)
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
      |The above paragraphs should have blank lines between them., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 17, base = 1, notes_text = Comments on "Nonstandard Multimedia Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks"  for those file types). This INDIVIDUAL record has links to other types of multimedia files including movie files, other image file types, and some Macintosh file types.
      |
      |What will a genealogy program do when in encounters to logical extensions to GEDCOM file links? Good programs will follow the links. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data).
      |
      |Some other possible multimedia file type not yet linked to this record are:
      |avi - Microsoft movie file
      |midi - sound file
      |mp3 - music file, notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 18, base = 1, notes_text = Comments on "General Custom Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of multimedia file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks" for those file types). The INDIVIDUAL record "Nonstandard Multimedia Filelinks" has sample links to other types of multimedia files not included in the standard GEDCOM list. This INDIVIDUAL record has links to some non-multimedia files types.
      |
      |What will a genealogy program do when it encounters such logical extensions to GEDCOM file links? Good programs will follow the links. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data)., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 19, base = 1, notes_text = Comments on "Extra URL Filelinks" INDIVIDUAL Record.
      |
      |File links in GEDCOM are created by having an OBJE structure with the path name to the file in a subordinate FILE tag and the format of the file in a subordinate FORM tag. It does not make sense to limit file links to the small set of multimedia file types mentioned in the GEDCOM standard (see INDIVIDUAL record "Standard GEDCOM Filelinks" for those file types) or even to limit them to local files. This INDIVIDUAL record has a series of links with universal resource locators (URL) in the FILE tag and the file "URL" in the FORM tag.
      |
      |The sample URL links include links to a web sites, a link to an FTP site, and a link to send email.
      |
      |This extension of file links to URL links is non-standard GEDCOM. What will a genealogy program do when in encounters URL file links? Cleaver programs will find the file on the Internet using your default browser, FTP program, or email program. Weaker programs will simply delete them from your file (it is bad manners to delete someone's data)., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 20, base = 1, notes_text = Comments on "Charlie Accented ANSEL" INDIVIDUAL Record.
      |
      |To represent accented characters, the ANSEL character set uses two-byte codes. The first byte is E0 to FB or FE (hexadecimal); the second byte is the letter to be accented.
      |
      |These notes have all possible accented characters. How many of the characters are represented correctly? Even programs that fully support ANSEL will not draw all these accented characters correctly. Many of them correspond to accents that can not be found in any langauge and therefore do not correspond to any computer fonts.
      |
      |code: E0 (Unicode: hook above, 0309) low rising tone mark
      |àAàBàCàDàEàFàGàHàIàJàKàLàM
      |àNàOàPàQàRàSàTàUàVàWàXàYàZ
      |àaàbàcàdàeàfàgàhàiàjàkàlàm
      |ànàoàpàqàràsàtàuàvàwàxàyàz
      |
      |code: E1 (Unicode: grave, 0300) grave accent
      |ÀáBáCáDÈáFáGáHÌáJáKáLáM
      |áNÒáPáQáRáSáTÙáVáWáXáYáZ
      |àábácádèáfágáhìájákálám
      |ánòápáqárásátùáváwáxáyáz
      |
      |code: E2 (Unicode: acute, 0301) acute accent:
      |ÁâBâCâDÉâFâGâHÍâJâKâLâM
      |âNÓâPâQâRâSâTÚâVâWâXÝâZ
      |áâbâcâdéâfâgâhíâjâkâlâm
      |âníâpâqârâsâtúâvâwâxýâz
      |
      |code: E3 (Unicode: circumflex, 0302) circumflex accent
      |ÂãBãCãDÊãFãGãHÎãJãKãLãM
      |ãNÔãPãQãRãSãTÛãVãWãXãYãZ
      |âãbãcãdêãfãgãhîãjãkãlãm
      |ãnôãpãqãrãsãtûãvãwãxãyãz
      |
      |code: E4 (Unicode: tilde, 0303) tilde
      |äAäBäCäDäEäFäGäHäIäJäKäLäM
      |äNäOäPäQäRäSäTäUäVäWäXäYäZ
      |äNäbäcädäeäfägähäiäjäkäläm
      |änäoäpäqäräsätäuäväwäxäyäz
      |
      |code: E5 (Unicode: macron, 0304) macron
      |åAåBåCåDåEåFåGåHåIåJåKåLåM
      |åNåOåPåQåRåSåTåUåVåWåXåYåZ
      |åaåbåcådåeåfågåhåiåjåkålåm
      |ånåoåpåqåråsåtåuåvåwåxåyåz
      |
      |code: E6 (Unicode: breve, 0306) breve
      |æAæBæCæDæEæFæGæHæIæJæKæLæM
      |æNæOæPæQæRæSæTæUæVæWæXæYæZ
      |æaæbæcædæeæfægæhæiæjækælæm
      |ænæoæpæqæræsætæuævæwæxæyæz
      |
      |code: E7 (Unicode: dot above, 0307) dot above
      |çAçBçCçDçEçFçGçHçIçJçKçLçM
      |çNçOçPçQçRçSçTçUçVçWçXçYçZ
      |çaçbçcçdçeçfçgçhçiçjçkçlçm
      |çnçoçpçqçrçsçtçuçvçwçxçyçz
      |
      |code: E8 (Unicode: diaeresis, 0308) umlaut (dieresis)
      |ÄèBèCèDËèFèGèHÏèJèKèLèM
      |èNÖèPèQèRèSèTÜèVèWèXèZ
      |äèbècèdëèfègèhïèjèkèlèm
      |ènöèpèqèrèsètüèvèwèxÿèz
      |
      |code: E9 (Unicode: caron, 030C) hacek
      |éAéBéCéDéEéFéGéHéIéJéKéLéM
      |éNéOéPéQéRéSéTéUéVéWéXéYéZ
      |éaébécédéeéfégéhéiéjékélém
      |énéoépéqérésétéuévéwéxéyéz
      |
      |code: EA (Unicode: ring above, 030A) circle above (angstrom)
      |êAêBêCêDêEêFêGêHêIêJêKêLêM
      |êNêOêPêQêRêSêTêUêVêWêXêYêZ
      |êaêbêcêdêeêfêgêhêiêjêkêlêm
      |ênêoêpêqêrêsêtêuêvêwêxêyêz
      |
      |code: EB (Unicode: ligature left half, FE20) ligature, left half
      |ëAëBëCëDëEëFëGëHëIëJëKëLëM
      |ëNëOëPëQëRëSëTëUëVëWëXëYëZ
      |ëaëbëcëdëeëfëgëhëiëjëkëlëm
      |ënëoëpëqërësëtëuëvëwëxëyëz
      |
      |code: EC (Unicode: ligature right half, FE21) ligature, right half
      |ìAìBìCìDìEìFìGìHìIìJìKìLìM
      |ìNìOìPìQìRìSìTìUìVìWìXìYìZ
      |ìaìbìcìdìeìfìgìhìiìjìkìlìm
      |ìnìoìpìqìrìsìtìuìvìwìxìyìz
      |
      |code: ED (Unicode: comma above right, 0315) high comma, off center
      |íAíBíCíDíEíFíGíHíIíJíKíLíM
      |íNíOíPíQíRíSíTíUíVíWíXíYíZ
      |íaíbícídíeífígíhíiíjíkílím
      |íníoípíqírísítíuívíwíxíyíz
      |
      |code: EE (Unicode: double acute, 030B) double acute accent
      |îAîBîCîDîEîFîGîHîIîJîKîLîM
      |îNîOîPîQîRîSîTîUîVîWîXîYîZ
      |îaîbîcîdîeîfîgîhîiîjîkîlîm
      |înîoîpîqîrîsîtîuîvîwîxîyîz
      |
      |code: EF (Unicode: candrabindu, 0310) candrabindu
      |ïAïBïCïDïEïFïGïHïIïJïKïLïM
      |ïNïOïPïQïRïSïTïUïVïWïXïYïZ
      |ïaïbïcïdïeïfïgïhïiïjïkïlïm
      |ïnïoïpïqïrïsïtïuïvïwïxïyïz
      |
      |code: F0 (Unicode: cedilla, 0327) cedilla
      |ðAðBÇðDðEðFðGðHðIðJðKðLðM
      |ðNðOðPðQðRðSðTðUðVðWðXðYðZ
      |ðaðbçðdðeðfðgðhðiðjðkðlðm
      |ðnðoðpðqðrðsðtðuðvðwðxðyðz
      |
      |code: F1 (Unicode: ogonek, 0328) right hook
      |ñAñBñCñDñEñFñGñHñIñJñKñLñM
      |ñNñOñPñQñRñSñTñUñVñWñXñYñZ
      |ñañbñcñdñeñfñgñhñiñjñkñlñm
      |ñnñoñpñqñrñsñtñuñvñwñxñyñz
      |
      |code: F2 (Unicode: dot below, 0323) dot below
      |òAòBòCòDòEòFòGòHòIòJòKòLòM
      |òNòOòPòQòRòSòTòUòVòWòXòYòZ
      |òaòbòcòdòeòfògòhòiòjòkòlòm
      |ònòoòpòqòròsòtòuòvòwòxòyòz
      |
      |code: F3 (Unicode: diaeresis below, 0324) double dot below
      |óAóBóCóDóEóFóGóHóIóJóKóLóM
      |óNóOóPóQóRóSóTóUóVóWóXóYóZ
      |óaóbócódóeófógóhóiójókólóm
      |ónóoópóqórósótóuóvówóxóyóz
      |
      |code: F4 (Unicode: ring below, 0325) circle below
      |ôAôBôCôDôEôFôGôHôIôJôKôLôM
      |ôNôOôPôQôRôSôTôUôVôWôXôYôZ
      |ôaôbôcôdôeôfôgôhôiôjôkôlôm
      |ônôoôpôqôrôsôtôuôvôwôxôyôz
      |
      |code: F5 (Unicode: double low line, 0333) double underscore
      |õAõBõCõDõEõFõGõHõIõJõKõLõM
      |õNõOõPõQõRõSõTõUõVõWõXõYõZ
      |õaõbõcõdõeõfõgõhõiõjõkõlõm
      |õnõoõpõqõrõsõtõuõvõwõxõyõz
      |
      |code: F6 (Unicode: line below, 0332) underscore
      |öAöBöCöDöEöFöGöHöIöJöKöLöM
      |öNöOöPöQöRöSöTöUöVöWöXöYöZ
      |öaöböcödöeöfögöhöiöjökölöm
      |önöoöpöqörösötöuövöwöxöyöz
      |
      |code: F7 (Unicode: comma below, 0326) left hook
      |÷A÷B÷C÷D÷E÷F÷G÷H÷I÷J÷K÷L÷M
      |÷N÷O÷P÷Q÷R÷S÷T÷U÷V÷W÷X÷Y÷Z
      |÷a÷b÷c÷d÷e÷f÷g÷h÷i÷j÷k÷l÷m
      |÷n÷o÷p÷q÷r÷s÷t÷u÷v÷w÷x÷y÷z
      |
      |code: F8 (Unicode: left half ring below, 031C) right cedilla
      |øAøBøCøDøEøFøGøHøIøJøKøLøM
      |øNøOøPøQøRøSøTøUøVøWøXøYøZ
      |øaøbøcødøeøføgøhøiøjøkøløm
      |ønøoøpøqørøsøtøuøvøwøxøyøz
      |
      |code: F9 (Unicode: breve below, 032E) half circle below
      |ùAùBùCùDùEùFùGùHùIùJùKùLùM
      |ùNùOùPùQùRùSùTùUùVùWùXùYùZ
      |ùaùbùcùdùeùfùgùhùiùjùkùlùm
      |ùnùoùpùqùrùsùtùuùvùwùxùyùz
      |
      |code: FA (Unicode: double tilde left half, FE22) double tilde, left half
      |úAúBúCúDúEúFúGúHúIúJúKúLúM
      |úNúOúPúQúRúSúTúUúVúWúXúYúZ
      |úaúbúcúdúeúfúgúhúiújúkúlúm
      |únúoúpúqúrúsútúuúvúwúxúyúz
      |
      |code: FB (Unicode: double tilde right half, FE23) double tilde, right half
      |ûAûBûCûDûEûFûGûHûIûJûKûLûM
      |ûNûOûPûQûRûSûTûUûVûWûXûYûZ
      |ûaûbûcûdûeûfûgûhûiûjûkûlûm
      |ûnûoûpûqûrûsûtûuûvûwûxûyûz
      |
      |code: FE (Unicode: comma above, 0313) high comma, centered
      |þAþBþCþDþEþFþGþHþIþJþKþLþM
      |þNþOþPþQþRþSþTþUþVþWþXþYþZ
      |þaþbþcþdþeþfþgþhþiþjþkþlþm
      |þnþoþpþqþrþsþtþuþvþwþxþyþz, notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 21, base = 1, notes_text = Comments on "Lucy Special ANSEL" INDIVIDUAL Record.
      |
      |The following are the special characters supported by the ANSEL character set. The first two letters are the Hex code. The following text describes the character. Finally, that character, or a character as close as possible to that character, should appear in the parentheses.
      |
      |A1 slash l - uppercase (¡)
      |A2 slash o - uppercase (¢)
      |A3 slash d - uppercase (£)
      |A4 thorn - uppercase (¤)
      |A5 ligature ae - uppercase (¥)
      |A6 ligature oe - uppercase (¦)
      |A7 single prime (§)
      |A8 middle dot (¨)
      |A9 musical flat (©)
      |AA registered sign (ª)
      |AB plus-or-minus («)
      |AC hook o - uppercase (¬)
      |AD hook u - uppercase ()
      |AE left half ring (®)
      |BO right half ring (°)
      |B1 slash l - lowercase (±)
      |B2 slash o - lowercase (²)
      |B3 slash d - lowercase (³)
      |B4 thorn - lowercase (´)
      |B5 ligature ae - lowercase (µ)
      |B6 ligature oe - lowercase (¶)
      |B7 double prime (·)
      |B8 dotless i - lowercase (¸)
      |B9 british pound (¹)
      |BA eth (º)
      |BC hook o - lowercase (¼)
      |BD hook u - lowercase (½)
      |BE empty box - LDS extension (¾)
      |BF black box - LDS extensions (¿)
      |CO degree sign (À)
      |C1 script l (Á)
      |C2 phonograph copyright mark (Â)
      |C3 copyright symbol (Ã)
      |C4 musical sharp (Ä)
      |C5 inverted question mark (Å)
      |C6 inverted exclamation mark (Æ)
      |CD midline e - LDS extension (Í)
      |CE midline o - LDS extension (Î)
      |CF es zet (Ï), notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 22, base = 1, notes_text = Comments on "Teresa Mary Caregiver" INDIVIDUAL Record.
      |
      |This record is the adoptive mother of "Joseph Tag Torture". She is linked to a family record, but there is no husband in that record., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 23, base = 1, notes_text = Comments on "William Joseph Torture" INDIVIDUAL Record.
      |
      |This record is the natural father of "Joseph Tag Torture". He is linked to a family record, but there is no wife in that record., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 24, base = 1, notes_text = Comments on "Sandy Privacy Torture" INDIVIDUAL Record.
      |
      |This record has a restriction setting of "privacy." In public applications of GEDCOM files, "privacy" records should be hidden from all viewing and printing. It is less clear how GEDCOM software on your own PC reading your own copies of GEDCOM files should treat "privacy" records. At a minimum, it should import and preserve the "privacy" setting., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 25, base = 1, notes_text = Comments on "Pat Smith Torture" INDIVIDUAL Record.
      |
      |The record simply provides a child to "Joseph Tag Torture" in his family with "Mary First Jones" as his spouse., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 26, base = 1, notes_text = Comments on "Mary First Jones" INDIVIDUAL Record.
      |
      |This record is used to provide the first wife to "Joseph Tag Torture." Not many other tags are used., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 27, base = 1, notes_text = Comments on "Elizabeth Second Smith" INDIVIDUAL Record.
      |
      |This record is used to provide a second wife to "Joseph Tag Torture." Not many other tags are used., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 28, base = 1, notes_text = Comments on "William Joseph Torture-<unknown>" FAMILY Record.
      |
      |This record has the natural father of "Joseph Tag Torture." The wife is not known., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 29, base = 1, notes_text = Comments on "<unknown>-Teresa Mary Caregiver" FAMILY Record.
      |
      |This record has the adoptive mother of "Joseph Tag Torture." The husband is not known., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 30, base = 1, notes_text = Comments on "Joseph Tag Torture-Elizabeth Second Smith" FAMILY Record.
      |
      |This record has a second marriage for "Joseph Tag Torture" and the family has one child., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 31, base = 1, notes_text = Comments on "Standard GEDCOM Filelinks-Torture GEDCOM Matriarch" FAMILY record.
      |
      |The children in this family test logical extensions to the GEDCOM method for linking to a multimedia file., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 32, base = 1, notes_text = Comments on "Charlie Accented ANSEL-Lucy Special ANSEL" FAMILY Record.
      |
      |The two spouses in this family test reading of the ANSEL character set., notes_timestamp = xxxx-xx-xx xx:xx:xx)
      |(notes_id = 33, base = 1, notes_text = Comments on "<unknown>-Nonstandard Multimedia Filelinks" FAMILY Record.
      |
      |The record is simply used to make family connections between records in this file., notes_timestamp = xxxx-xx-xx xx:xx:xx)""".stripMargin
}

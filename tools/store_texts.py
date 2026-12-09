#!/usr/bin/env python3
"""Store listing texts for Nibras Scan 1.3.0 (Google Play + Huawei AppGallery), 22 languages.

Run:  python3 tools/store_texts.py            -> store/listings/{listing,appgallery}_<lang>.txt
Limits enforced: name <= 30, short <= 80, AppGallery brief <= 25, full <= 4000, what's new <= 500.
The set of strings per language is the same, see FIELDS. No Quran text or Quran-specific claims anywhere.
"""
import os
OUT = os.environ.get("STORE_OUT", os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "store", "listings"))
VERSION = "1.3.0"

FIELDS = ["name", "brief", "short", "intro",
          "h_book", "book1", "book2", "book3",
          "h_text", "text1", "text2", "text3",
          "h_tr", "tr1", "tr2", "tr3",
          "h_smart", "smart1", "smart2", "smart3",
          "h_more", "more",
          "h_pro", "pro_free", "pro_paid", "pro_price",
          "h_priv", "priv1", "priv2", "idnote", "new"]

L = {}
L["en-US"] = ["Nibras Scan: Book PDF & OCR", "Book scan, OCR & Word",
 "Book scanner, OCR to Word, searchable PDF, offline translate & smart folders",
 "Nibras Scan is a private document office for your phone: scan whole books, turn photos into editable Word files and searchable PDFs, translate on the device and keep everything sorted. No account, no ads. Your scans never leave your phone.",
 "BOOK MODE", "Photograph an open book: every two-page spread is split into two flat pages automatically", "Batch scan page after page, then save the whole book as one PDF", "Book scans are filed in the Books smart folder",
 "TEXT TO WORD & SEARCHABLE PDF", "OCR to editable text for Latin, Cyrillic and Arabic scripts", "Arabic OCR can keep diacritics (harakat) when they are clearly printed; results depend on print quality", "Export as Word (DOCX) with right-to-left text preserved, as TXT, or as a searchable PDF with an invisible text layer",
 "TRANSLATE ON THE DEVICE", "Translate scanned text between Azerbaijani, English, Turkish, Russian and Arabic, plus about 20 more languages", "Works offline after a one-time language pack download; your text is never sent to a server", "Save a bilingual PDF with original and translation side by side",
 "SMART FOLDERS & SEARCH", "Receipts, IDs, books and documents are sorted automatically on the device", "Full-text search inside every scan, not only in file names", "Private folders locked with a PIN or fingerprint",
 "MORE TOOLS", "Auto edge detection, crop and filters; merge, reorder, compress, watermark and password-protect PDFs; sign documents; QR and barcode scanner; receipt archive with monthly totals; ID card copy (front and back on one A4, numbers can be hidden).",
 "NIBRAS SCAN PRO (OPTIONAL)", "Free: scanning, OCR with copy and TXT, merge, sign, QR, receipts, folders, 3 translations a day, book scans up to 10 pages, up to 30 pages per document.", "Pro: unlimited book mode, Word and searchable PDF export, unlimited translation, smart folders, large batches.", "Monthly EUR 1.99 or yearly EUR 9.99 (price may vary by country). The subscription renews automatically; cancel any time in your store account settings.",
 "PRIVACY", "Everything runs on your device. The internet is used only to download optional translation language packs and to confirm a Pro subscription.", "The camera is used only to scan. Delete all data any time in Settings.", "ID copies are for personal use only and are not official documents.",
 "• Book mode: spreads split into pages, whole book in one PDF\n• OCR to Word (DOCX) and searchable PDF\n• On-device translation az/en/tr/ru ↔ ar\n• Smart folders and full-text search\n• Optional Pro subscription"]

L["az-AZ"] = ["Nibras Scan: Kitab PDF və OCR", "Kitab skan, OCR və Word",
 "Kitab skaneri, Word-ə OCR, axtarılan PDF, oflayn tərcümə və ağıllı qovluqlar",
 "Nibras Scan telefonunuz üçün məxfi sənəd ofisidir: bütöv kitabları skan edin, şəkilləri redaktə olunan Word faylına və axtarıla bilən PDF-ə çevirin, cihazda tərcümə edin və hər şeyi səliqəyə salın. Hesab yoxdur, reklam yoxdur. Skanlarınız telefondan çıxmır.",
 "KİTAB REJİMİ", "Açıq kitabı çəkin: iki səhifəlik hər yayılma avtomatik iki düz səhifəyə bölünür", "Səhifə-səhifə toplu skan edin, sonra bütün kitabı bir PDF kimi saxlayın", "Kitab skanları “Kitablar” ağıllı qovluğuna düşür",
 "MƏTN → WORD VƏ AXTARILAN PDF", "Latın, kiril və ərəb yazıları üçün redaktə olunan mətnə OCR", "Ərəb OCR aydın çap olunmuş hərəkələri (harakat) saxlaya bilər; nəticə çapın keyfiyyətindən asılıdır", "Word (DOCX) kimi ixrac (sağdan-sola mətn qorunur), TXT və ya görünməz mətn qatı olan axtarıla bilən PDF",
 "CİHAZDA TƏRCÜMƏ", "Skan edilmiş mətni azərbaycan, ingilis, türk, rus və ərəb dilləri arasında, üstəlik təxminən 20 başqa dildə tərcümə edin", "Dil paketi bir dəfə yükləndikdən sonra oflayn işləyir; mətniniz heç vaxt serverə göndərilmir", "Orijinal və tərcüməni yan-yana göstərən ikidilli PDF saxlayın",
 "AĞILLI QOVLUQLAR VƏ AXTARIŞ", "Qəbzlər, vəsiqələr, kitablar və sənədlər cihazda avtomatik çeşidlənir", "Yalnız fayl adlarında yox, hər skanın içində tam mətn axtarışı", "PIN və ya barmaq izi ilə kilidli məxfi qovluqlar",
 "DAHA ÇOX ALƏT", "Avtomatik künc tapma, kəsmə və filtrlər; PDF-ləri birləşdirmə, sıralama, sıxma, su nişanı və parol qoruması; imza; QR və ştrix-kod skaneri; aylıq cəmli qəbz arxivi; vəsiqə surəti (ön və arxa bir A4-də, nömrələri gizlətmək olar).",
 "NIBRAS SCAN PRO (İSTƏYƏ BAĞLI)", "Pulsuz: skan, kopyalama və TXT ilə OCR, birləşdirmə, imza, QR, qəbzlər, qovluqlar, gündə 3 tərcümə, 10 səhifəyə qədər kitab skanı, sənəd başına 30 səhifəyə qədər.", "Pro: limitsiz kitab rejimi, Word və axtarıla bilən PDF ixracı, limitsiz tərcümə, ağıllı qovluqlar, böyük toplular.", "Aylıq 1,99 EUR və ya illik 9,99 EUR (qiymət ölkəyə görə dəyişə bilər). Abunəlik avtomatik yenilənir; istənilən vaxt mağaza hesabı ayarlarında ləğv edin.",
 "MƏXFİLİK", "Hər şey cihazınızda işləyir. İnternet yalnız könüllü tərcümə dil paketlərini yükləmək və Pro abunəliyi təsdiqləmək üçün istifadə olunur.", "Kameradan yalnız skan üçün istifadə olunur. Bütün məlumatları istənilən vaxt Ayarlardan silin.", "Vəsiqə surətləri yalnız şəxsi istifadə üçündür və rəsmi sənəd deyil.",
 "• Kitab rejimi: yayılmalar səhifələrə bölünür, bütün kitab bir PDF-də\n• Word (DOCX) və axtarıla bilən PDF-ə OCR\n• Cihazda tərcümə az/en/tr/ru ↔ ar\n• Ağıllı qovluqlar və tam mətn axtarışı\n• İstəyə bağlı Pro abunəlik"]

L["tr-TR"] = ["Nibras Scan: Kitap PDF ve OCR", "Kitap tarama, OCR, Word",
 "Kitap tarayıcı, Word'e OCR, aranabilir PDF, çevrimdışı çeviri, akıllı klasörler",
 "Nibras Scan telefonunuz için özel bir belge ofisidir: tüm kitapları tarayın, fotoğrafları düzenlenebilir Word dosyalarına ve aranabilir PDF'lere dönüştürün, cihazda çevirin ve her şeyi düzenli tutun. Hesap yok, reklam yok. Taramalarınız telefonunuzdan çıkmaz.",
 "KİTAP MODU", "Açık bir kitabı çekin: iki sayfalık her açılım otomatik olarak iki düz sayfaya bölünür", "Sayfa sayfa toplu tarayın, sonra tüm kitabı tek PDF olarak kaydedin", "Kitap taramaları “Kitaplar” akıllı klasörüne girer",
 "METİN → WORD VE ARANABİLİR PDF", "Latin, Kiril ve Arap yazıları için düzenlenebilir metne OCR", "Arapça OCR, net basılmış harekeleri (harakat) koruyabilir; sonuç baskı kalitesine bağlıdır", "Word (DOCX) olarak (sağdan sola metin korunur), TXT olarak veya görünmez metin katmanlı aranabilir PDF olarak dışa aktarın",
 "CİHAZDA ÇEVİRİ", "Taranan metni Azerbaycanca, İngilizce, Türkçe, Rusça ve Arapça arasında, ayrıca yaklaşık 20 dilde çevirin", "Dil paketi bir kez indirildikten sonra çevrimdışı çalışır; metniniz hiçbir sunucuya gönderilmez", "Orijinal ve çeviriyi yan yana gösteren iki dilli PDF kaydedin",
 "AKILLI KLASÖRLER VE ARAMA", "Fişler, kimlikler, kitaplar ve belgeler cihazda otomatik sıralanır", "Yalnızca dosya adlarında değil, her taramanın içinde tam metin arama", "PIN veya parmak iziyle kilitli özel klasörler",
 "DAHA FAZLA ARAÇ", "Otomatik kenar algılama, kırpma ve filtreler; PDF birleştirme, sıralama, sıkıştırma, filigran ve parola koruması; imza; QR ve barkod tarayıcı; aylık toplamlı fiş arşivi; kimlik kopyası (ön ve arka tek A4'te, numaralar gizlenebilir).",
 "NIBRAS SCAN PRO (İSTEĞE BAĞLI)", "Ücretsiz: tarama, kopyalama ve TXT ile OCR, birleştirme, imza, QR, fişler, klasörler, günde 3 çeviri, 10 sayfaya kadar kitap taraması, belge başına 30 sayfaya kadar.", "Pro: sınırsız kitap modu, Word ve aranabilir PDF dışa aktarma, sınırsız çeviri, akıllı klasörler, büyük toplu taramalar.", "Aylık 1,99 EUR veya yıllık 9,99 EUR (fiyat ülkeye göre değişebilir). Abonelik otomatik yenilenir; istediğiniz zaman mağaza hesap ayarlarından iptal edin.",
 "GİZLİLİK", "Her şey cihazınızda çalışır. İnternet yalnızca isteğe bağlı çeviri dil paketlerini indirmek ve Pro aboneliğini doğrulamak için kullanılır.", "Kamera yalnızca tarama için kullanılır. Tüm verileri istediğiniz zaman Ayarlar'dan silin.", "Kimlik kopyaları yalnızca kişisel kullanım içindir ve resmî belge değildir.",
 "• Kitap modu: açılımlar sayfalara bölünür, tüm kitap tek PDF'de\n• Word (DOCX) ve aranabilir PDF'e OCR\n• Cihazda çeviri az/en/tr/ru ↔ ar\n• Akıllı klasörler ve tam metin arama\n• İsteğe bağlı Pro abonelik"]

L["ru-RU"] = ["Nibras Scan: книги в PDF, OCR", "Сканер книг, OCR, Word",
 "Сканер книг, OCR в Word, PDF с поиском, офлайн-перевод и умные папки",
 "Nibras Scan — частный документ-офис в телефоне: сканируйте целые книги, превращайте фото в редактируемые файлы Word и PDF с поиском, переводите на устройстве и держите всё в порядке. Без аккаунта и рекламы. Ваши сканы не покидают телефон.",
 "РЕЖИМ КНИГИ", "Снимайте раскрытую книгу: каждый разворот автоматически делится на две ровные страницы", "Пакетное сканирование страница за страницей, затем вся книга сохраняется одним PDF", "Сканы книг попадают в умную папку «Книги»",
 "ТЕКСТ В WORD И PDF С ПОИСКОМ", "OCR в редактируемый текст для латиницы, кириллицы и арабского письма", "Арабский OCR может сохранять огласовки (харакат), если они чётко напечатаны; результат зависит от качества печати", "Экспорт в Word (DOCX) с сохранением направления справа налево, в TXT или в PDF с невидимым текстовым слоем",
 "ПЕРЕВОД НА УСТРОЙСТВЕ", "Переводите отсканированный текст между азербайджанским, английским, турецким, русским и арабским, а также ещё примерно 20 языками", "Работает офлайн после однократной загрузки языкового пакета; текст никогда не отправляется на сервер", "Сохраняйте двуязычный PDF: оригинал и перевод рядом",
 "УМНЫЕ ПАПКИ И ПОИСК", "Чеки, удостоверения, книги и документы сортируются автоматически на устройстве", "Полнотекстовый поиск внутри каждого скана, а не только по именам файлов", "Частные папки с PIN-кодом или отпечатком пальца",
 "ЕЩЁ ИНСТРУМЕНТЫ", "Автоопределение краёв, обрезка и фильтры; объединение, сортировка, сжатие, водяной знак и пароль для PDF; подпись документов; сканер QR и штрихкодов; архив чеков с месячными итогами; копия удостоверения (лицо и оборот на одном A4, номера можно скрыть).",
 "NIBRAS SCAN PRO (ПО ЖЕЛАНИЮ)", "Бесплатно: сканирование, OCR с копированием и TXT, объединение, подпись, QR, чеки, папки, 3 перевода в день, сканы книг до 10 страниц, до 30 страниц в документе.", "Pro: книжный режим без ограничений, экспорт в Word и PDF с поиском, неограниченный перевод, умные папки, большие пакеты.", "1,99 EUR в месяц или 9,99 EUR в год (цена зависит от страны). Подписка продлевается автоматически; отменить можно в любой момент в настройках аккаунта магазина.",
 "КОНФИДЕНЦИАЛЬНОСТЬ", "Всё работает на вашем устройстве. Интернет нужен только для загрузки необязательных языковых пакетов перевода и подтверждения подписки Pro.", "Камера используется только для сканирования. Удалить все данные можно в любой момент в настройках.", "Копии удостоверений — только для личного использования и не являются официальными документами.",
 "• Режим книги: развороты делятся на страницы, вся книга в одном PDF\n• OCR в Word (DOCX) и PDF с поиском\n• Перевод на устройстве az/en/tr/ru ↔ ar\n• Умные папки и полнотекстовый поиск\n• Необязательная подписка Pro"]

L["ar"] = ["Nibras Scan: كتب PDF وOCR", "مسح الكتب وOCR وWord",
 "ماسح كتب، OCR إلى Word، PDF قابل للبحث، ترجمة دون إنترنت ومجلدات ذكية",
 "Nibras Scan مكتب مستندات خاص في هاتفك: امسح كتبًا كاملة، حوّل الصور إلى ملفات Word قابلة للتحرير وPDF قابل للبحث، ترجم على الجهاز ورتّب كل شيء. بلا حساب وبلا إعلانات. لا تغادر مسوحاتك هاتفك.",
 "وضع الكتاب", "صوّر كتابًا مفتوحًا: تُقسَّم كل صفحتين متقابلتين تلقائيًا إلى صفحتين مستويتين", "امسح دفعة واحدة صفحة بعد صفحة ثم احفظ الكتاب كاملًا في ملف PDF واحد", "تُحفظ مسوح الكتب في المجلد الذكي «الكتب»",
 "من النص إلى WORD وPDF قابل للبحث", "OCR إلى نص قابل للتحرير للخطوط اللاتينية والسيريلية والعربية", "يمكن لـ OCR العربي الاحتفاظ بالتشكيل (الحركات) عندما يكون مطبوعًا بوضوح؛ وتعتمد النتيجة على جودة الطباعة", "صدّر إلى Word (DOCX) مع الحفاظ على اتجاه النص من اليمين إلى اليسار، أو TXT، أو PDF قابل للبحث بطبقة نص غير مرئية",
 "الترجمة على الجهاز", "ترجم النص الممسوح بين الأذرية والإنجليزية والتركية والروسية والعربية، إضافة إلى نحو 20 لغة أخرى", "يعمل دون إنترنت بعد تنزيل حزمة اللغة مرة واحدة؛ ولا يُرسل نصك إلى أي خادم", "احفظ ملف PDF ثنائي اللغة يعرض الأصل والترجمة جنبًا إلى جنب",
 "مجلدات ذكية وبحث", "تُرتَّب الإيصالات والهويات والكتب والمستندات تلقائيًا على الجهاز", "بحث في النص الكامل داخل كل مسح، وليس في أسماء الملفات فقط", "مجلدات خاصة مقفلة برمز PIN أو ببصمة الإصبع",
 "أدوات أخرى", "اكتشاف تلقائي للحواف والقص والمرشحات؛ دمج ملفات PDF وإعادة ترتيبها وضغطها وإضافة علامة مائية وحمايتها بكلمة مرور؛ توقيع المستندات؛ ماسح QR والباركود؛ أرشيف إيصالات بمجاميع شهرية؛ نسخة من بطاقة الهوية (الوجه والظهر في ورقة A4 واحدة مع إمكانية إخفاء الأرقام).",
 "NIBRAS SCAN PRO (اختياري)", "مجانًا: المسح، وOCR مع النسخ وTXT، والدمج، والتوقيع، وQR، والإيصالات، والمجلدات، و3 ترجمات يوميًا، ومسح كتب حتى 10 صفحات، وحتى 30 صفحة لكل مستند.", "Pro: وضع كتاب بلا حدود، وتصدير Word وPDF قابل للبحث، وترجمة غير محدودة، ومجلدات ذكية، ودفعات كبيرة.", "1.99 يورو شهريًا أو 9.99 يورو سنويًا (قد يختلف السعر حسب البلد). يتجدد الاشتراك تلقائيًا؛ ويمكنك الإلغاء في أي وقت من إعدادات حساب المتجر.",
 "الخصوصية", "كل شيء يعمل على جهازك. يُستخدم الإنترنت فقط لتنزيل حزم لغات الترجمة الاختيارية وتأكيد اشتراك Pro.", "تُستخدم الكاميرا للمسح فقط. احذف جميع البيانات في أي وقت من الإعدادات.", "نسخ الهوية للاستخدام الشخصي فقط وليست وثائق رسمية.",
 "• وضع الكتاب: تقسيم الصفحات المتقابلة وكتاب كامل في PDF واحد\n• OCR إلى Word (DOCX) وPDF قابل للبحث\n• ترجمة على الجهاز az/en/tr/ru ↔ ar\n• مجلدات ذكية وبحث في النص الكامل\n• اشتراك Pro اختياري"]

L["zh-CN"] = ["Nibras Scan：书籍PDF与OCR", "书籍扫描、OCR、Word",
 "书籍扫描、OCR转Word、可搜索PDF、离线翻译与智能文件夹",
 "Nibras Scan 是手机上的私密文档办公室：扫描整本书，把照片变成可编辑的 Word 文件和可搜索的 PDF，在设备上翻译，并自动整理一切。无需账号，没有广告，扫描内容不会离开您的手机。",
 "书籍模式", "拍摄翻开的书：每个双页跨页会自动拆分为两张平整的单页", "逐页批量扫描，然后把整本书保存为一个 PDF", "书籍扫描会归入“书籍”智能文件夹",
 "文字转 WORD 与可搜索 PDF", "对拉丁、西里尔和阿拉伯文字进行 OCR，得到可编辑文字", "阿拉伯语 OCR 在符号（harakat）印刷清晰时可保留；效果取决于印刷质量", "导出为 Word (DOCX)（保留从右到左的文字方向）、TXT，或带隐形文字层的可搜索 PDF",
 "设备端翻译", "在阿塞拜疆语、英语、土耳其语、俄语和阿拉伯语之间翻译扫描文字，另支持约 20 种语言", "一次性下载语言包后可离线使用；您的文字绝不会发送到服务器", "保存原文与译文并排的双语 PDF",
 "智能文件夹与搜索", "收据、证件、书籍和文档在设备上自动分类", "对每份扫描内容进行全文搜索，而不只是文件名", "用 PIN 码或指纹锁定的私密文件夹",
 "更多工具", "自动边缘检测、裁剪与滤镜；PDF 合并、排序、压缩、水印和密码保护；文档签名；二维码与条形码扫描；带月度合计的收据归档；证件复印（正反面同在一张 A4 上，可隐藏号码）。",
 "NIBRAS SCAN PRO（可选）", "免费：扫描、带复制和 TXT 的 OCR、合并、签名、二维码、收据、文件夹、每天 3 次翻译、最多 10 页的书籍扫描、每个文档最多 30 页。", "Pro：不限量书籍模式、Word 与可搜索 PDF 导出、无限翻译、智能文件夹、大批量扫描。", "每月 1.99 欧元或每年 9.99 欧元（价格可能因国家/地区而异）。订阅自动续订，可随时在应用商店账户设置中取消。",
 "隐私", "一切都在您的设备上运行。联网仅用于下载可选的翻译语言包和确认 Pro 订阅。", "相机仅用于扫描。可随时在设置中删除所有数据。", "证件复印件仅供个人使用，不是官方文件。",
 "• 书籍模式：跨页自动拆分，整本书合成一个 PDF\n• OCR 转 Word (DOCX) 和可搜索 PDF\n• 设备端翻译 az/en/tr/ru ↔ ar\n• 智能文件夹与全文搜索\n• 可选 Pro 订阅"]

L["zh-TW"] = ["Nibras Scan：書籍PDF與OCR", "書籍掃描、OCR、Word",
 "書籍掃描、OCR轉Word、可搜尋PDF、離線翻譯與智慧資料夾",
 "Nibras Scan 是手機上的私密文件辦公室：掃描整本書，把照片變成可編輯的 Word 檔和可搜尋的 PDF，在裝置上翻譯，並自動整理一切。無需帳號，沒有廣告，掃描內容不會離開您的手機。",
 "書籍模式", "拍攝翻開的書：每個雙頁跨頁會自動拆成兩張平整的單頁", "逐頁批次掃描，然後把整本書儲存為一個 PDF", "書籍掃描會歸入「書籍」智慧資料夾",
 "文字轉 WORD 與可搜尋 PDF", "對拉丁、西里爾與阿拉伯文字進行 OCR，取得可編輯文字", "阿拉伯語 OCR 在符號（harakat）印刷清晰時可保留；效果取決於印刷品質", "匯出為 Word (DOCX)（保留由右至左的文字方向）、TXT，或帶隱形文字層的可搜尋 PDF",
 "裝置端翻譯", "在亞塞拜然語、英語、土耳其語、俄語與阿拉伯語之間翻譯掃描文字，另支援約 20 種語言", "一次性下載語言包後即可離線使用；您的文字絕不會傳送到伺服器", "儲存原文與譯文並排的雙語 PDF",
 "智慧資料夾與搜尋", "收據、證件、書籍與文件會在裝置上自動分類", "對每份掃描內容進行全文搜尋，而不只是檔名", "以 PIN 碼或指紋鎖定的私密資料夾",
 "更多工具", "自動邊緣偵測、裁切與濾鏡；PDF 合併、排序、壓縮、浮水印與密碼保護；文件簽名；QR 碼與條碼掃描；附每月合計的收據封存；證件影本（正反面同在一張 A4 上，可隱藏號碼）。",
 "NIBRAS SCAN PRO（選用）", "免費：掃描、含複製與 TXT 的 OCR、合併、簽名、QR 碼、收據、資料夾、每天 3 次翻譯、最多 10 頁的書籍掃描、每份文件最多 30 頁。", "Pro：不限量書籍模式、Word 與可搜尋 PDF 匯出、無限翻譯、智慧資料夾、大量批次掃描。", "每月 1.99 歐元或每年 9.99 歐元（價格可能因國家／地區而異）。訂閱會自動續訂，可隨時在應用程式商店帳戶設定中取消。",
 "隱私", "一切都在您的裝置上執行。網路僅用於下載選用的翻譯語言包與確認 Pro 訂閱。", "相機僅用於掃描。可隨時在設定中刪除所有資料。", "證件影本僅供個人使用，並非官方文件。",
 "• 書籍模式：跨頁自動拆分，整本書合成一個 PDF\n• OCR 轉 Word (DOCX) 與可搜尋 PDF\n• 裝置端翻譯 az/en/tr/ru ↔ ar\n• 智慧資料夾與全文搜尋\n• 選用 Pro 訂閱"]

L["de-DE"] = ["Nibras Scan: Buch-PDF & OCR", "Buchscan, OCR & Word",
 "Buchscanner, OCR zu Word, durchsuchbare PDF, Offline-Übersetzung, smarte Ordner",
 "Nibras Scan ist ein privates Dokumentenbüro für Ihr Handy: ganze Bücher scannen, Fotos in bearbeitbare Word-Dateien und durchsuchbare PDFs verwandeln, auf dem Gerät übersetzen und alles ordentlich sortieren. Kein Konto, keine Werbung. Ihre Scans verlassen nie Ihr Handy.",
 "BUCHMODUS", "Fotografieren Sie ein aufgeschlagenes Buch: jede Doppelseite wird automatisch in zwei gerade Seiten geteilt", "Seite für Seite im Stapel scannen und das ganze Buch als eine PDF speichern", "Buchscans landen im smarten Ordner „Bücher“",
 "TEXT ZU WORD & DURCHSUCHBARE PDF", "OCR zu bearbeitbarem Text für lateinische, kyrillische und arabische Schrift", "Arabische OCR kann Diakritika (Harakat) erhalten, wenn sie deutlich gedruckt sind; das Ergebnis hängt von der Druckqualität ab", "Export als Word (DOCX) mit erhaltener Rechts-nach-links-Schrift, als TXT oder als durchsuchbare PDF mit unsichtbarer Textebene",
 "ÜBERSETZEN AUF DEM GERÄT", "Gescannten Text zwischen Aserbaidschanisch, Englisch, Türkisch, Russisch und Arabisch übersetzen, dazu rund 20 weitere Sprachen", "Funktioniert offline nach einmaligem Download des Sprachpakets; Ihr Text wird nie an einen Server gesendet", "Zweisprachige PDF mit Original und Übersetzung nebeneinander speichern",
 "SMARTE ORDNER & SUCHE", "Belege, Ausweise, Bücher und Dokumente werden automatisch auf dem Gerät sortiert", "Volltextsuche in jedem Scan, nicht nur in Dateinamen", "Private Ordner, gesperrt mit PIN oder Fingerabdruck",
 "WEITERE WERKZEUGE", "Automatische Kantenerkennung, Zuschneiden und Filter; PDFs zusammenfügen, sortieren, komprimieren, mit Wasserzeichen und Passwort schützen; Dokumente signieren; QR- und Barcode-Scanner; Belegarchiv mit Monatssummen; Ausweiskopie (Vorder- und Rückseite auf einer A4-Seite, Nummern ausblendbar).",
 "NIBRAS SCAN PRO (OPTIONAL)", "Kostenlos: Scannen, OCR mit Kopieren und TXT, Zusammenfügen, Signieren, QR, Belege, Ordner, 3 Übersetzungen am Tag, Buchscans bis 10 Seiten, bis 30 Seiten pro Dokument.", "Pro: Buchmodus ohne Limit, Export als Word und durchsuchbare PDF, unbegrenzte Übersetzung, smarte Ordner, große Stapel.", "1,99 EUR pro Monat oder 9,99 EUR pro Jahr (Preis kann je nach Land variieren). Das Abo verlängert sich automatisch; jederzeit in den Konto-Einstellungen des Stores kündbar.",
 "DATENSCHUTZ", "Alles läuft auf Ihrem Gerät. Das Internet dient nur zum Herunterladen optionaler Übersetzungs-Sprachpakete und zur Bestätigung eines Pro-Abos.", "Die Kamera wird nur zum Scannen verwendet. Alle Daten lassen sich jederzeit in den Einstellungen löschen.", "Ausweiskopien sind nur für den persönlichen Gebrauch und keine amtlichen Dokumente.",
 "• Buchmodus: Doppelseiten werden geteilt, ganzes Buch in einer PDF\n• OCR zu Word (DOCX) und durchsuchbarer PDF\n• Übersetzung auf dem Gerät az/en/tr/ru ↔ ar\n• Smarte Ordner und Volltextsuche\n• Optionales Pro-Abo"]

L["fr-FR"] = ["Nibras Scan : livre PDF et OCR", "Scan de livres, OCR, Word",
 "Scanner de livres, OCR vers Word, PDF recherchable, traduction hors ligne",
 "Nibras Scan est un bureau de documents privé sur votre téléphone : numérisez des livres entiers, transformez des photos en fichiers Word modifiables et en PDF recherchables, traduisez sur l'appareil et gardez tout bien rangé. Sans compte ni publicité. Vos numérisations ne quittent jamais votre téléphone.",
 "MODE LIVRE", "Photographiez un livre ouvert : chaque double page est automatiquement séparée en deux pages bien droites", "Numérisez page après page par lots, puis enregistrez tout le livre dans un seul PDF", "Les livres numérisés sont classés dans le dossier intelligent « Livres »",
 "TEXTE VERS WORD ET PDF RECHERCHABLE", "OCR vers du texte modifiable pour les écritures latine, cyrillique et arabe", "L'OCR arabe peut conserver les diacritiques (harakat) lorsqu'ils sont bien imprimés ; le résultat dépend de la qualité d'impression", "Export en Word (DOCX) avec le texte de droite à gauche préservé, en TXT ou en PDF recherchable avec une couche de texte invisible",
 "TRADUCTION SUR L'APPAREIL", "Traduisez le texte numérisé entre azéri, anglais, turc, russe et arabe, et environ 20 autres langues", "Fonctionne hors ligne après un téléchargement unique du pack de langue ; votre texte n'est jamais envoyé à un serveur", "Enregistrez un PDF bilingue avec l'original et la traduction côte à côte",
 "DOSSIERS INTELLIGENTS ET RECHERCHE", "Reçus, pièces d'identité, livres et documents sont triés automatiquement sur l'appareil", "Recherche en texte intégral dans chaque numérisation, pas seulement dans les noms de fichiers", "Dossiers privés verrouillés par code PIN ou empreinte digitale",
 "PLUS D'OUTILS", "Détection automatique des bords, recadrage et filtres ; fusion, réorganisation, compression, filigrane et mot de passe pour les PDF ; signature de documents ; lecteur de QR codes et codes-barres ; archive de reçus avec totaux mensuels ; copie de pièce d'identité (recto et verso sur un seul A4, numéros masquables).",
 "NIBRAS SCAN PRO (OPTIONNEL)", "Gratuit : numérisation, OCR avec copie et TXT, fusion, signature, QR, reçus, dossiers, 3 traductions par jour, livres jusqu'à 10 pages, jusqu'à 30 pages par document.", "Pro : mode livre illimité, export Word et PDF recherchable, traduction illimitée, dossiers intelligents, gros lots.", "1,99 EUR par mois ou 9,99 EUR par an (le prix peut varier selon le pays). L'abonnement se renouvelle automatiquement ; résiliable à tout moment dans les réglages du compte de la boutique.",
 "CONFIDENTIALITÉ", "Tout fonctionne sur votre appareil. Internet sert uniquement à télécharger les packs de langues de traduction facultatifs et à confirmer un abonnement Pro.", "L'appareil photo sert uniquement à numériser. Supprimez toutes les données à tout moment dans les Réglages.", "Les copies de pièces d'identité sont à usage strictement personnel et ne sont pas des documents officiels.",
 "• Mode livre : doubles pages séparées, livre entier dans un PDF\n• OCR vers Word (DOCX) et PDF recherchable\n• Traduction sur l'appareil az/en/tr/ru ↔ ar\n• Dossiers intelligents et recherche en texte intégral\n• Abonnement Pro optionnel"]

L["es-ES"] = ["Nibras Scan: libros PDF y OCR", "Libros, OCR y Word",
 "Escáner de libros, OCR a Word, PDF con búsqueda, traducción sin conexión",
 "Nibras Scan es una oficina de documentos privada en tu móvil: escanea libros enteros, convierte fotos en archivos Word editables y PDF con búsqueda, traduce en el dispositivo y mantén todo ordenado. Sin cuenta ni anuncios. Tus escaneos nunca salen de tu teléfono.",
 "MODO LIBRO", "Fotografía un libro abierto: cada página doble se divide automáticamente en dos páginas planas", "Escanea por lotes página a página y guarda el libro entero en un solo PDF", "Los libros escaneados se guardan en la carpeta inteligente «Libros»",
 "TEXTO A WORD Y PDF CON BÚSQUEDA", "OCR a texto editable para escrituras latina, cirílica y árabe", "El OCR árabe puede conservar los signos diacríticos (harakat) cuando están bien impresos; el resultado depende de la calidad de impresión", "Exporta a Word (DOCX) conservando el texto de derecha a izquierda, a TXT o a PDF con búsqueda y capa de texto invisible",
 "TRADUCCIÓN EN EL DISPOSITIVO", "Traduce el texto escaneado entre azerí, inglés, turco, ruso y árabe, además de unos 20 idiomas más", "Funciona sin conexión tras descargar una vez el paquete de idioma; tu texto nunca se envía a un servidor", "Guarda un PDF bilingüe con el original y la traducción lado a lado",
 "CARPETAS INTELIGENTES Y BÚSQUEDA", "Recibos, documentos de identidad, libros y documentos se ordenan automáticamente en el dispositivo", "Búsqueda de texto completo dentro de cada escaneo, no solo en los nombres de archivo", "Carpetas privadas bloqueadas con PIN o huella dactilar",
 "MÁS HERRAMIENTAS", "Detección automática de bordes, recorte y filtros; unir, reordenar, comprimir, marca de agua y contraseña para PDF; firma de documentos; lector de QR y códigos de barras; archivo de recibos con totales mensuales; copia de documento de identidad (anverso y reverso en un A4, números ocultables).",
 "NIBRAS SCAN PRO (OPCIONAL)", "Gratis: escaneo, OCR con copiar y TXT, unir, firmar, QR, recibos, carpetas, 3 traducciones al día, libros de hasta 10 páginas, hasta 30 páginas por documento.", "Pro: modo libro ilimitado, exportación a Word y PDF con búsqueda, traducción ilimitada, carpetas inteligentes, lotes grandes.", "1,99 EUR al mes o 9,99 EUR al año (el precio puede variar según el país). La suscripción se renueva automáticamente; cancélala cuando quieras en los ajustes de tu cuenta de la tienda.",
 "PRIVACIDAD", "Todo funciona en tu dispositivo. Internet se usa solo para descargar paquetes de idioma de traducción opcionales y confirmar una suscripción Pro.", "La cámara se usa solo para escanear. Elimina todos los datos cuando quieras en Ajustes.", "Las copias de documentos de identidad son solo para uso personal y no son documentos oficiales.",
 "• Modo libro: páginas dobles divididas, libro entero en un PDF\n• OCR a Word (DOCX) y PDF con búsqueda\n• Traducción en el dispositivo az/en/tr/ru ↔ ar\n• Carpetas inteligentes y búsqueda de texto completo\n• Suscripción Pro opcional"]

L["pt-BR"] = ["Nibras Scan: livro PDF e OCR", "Livros, OCR e Word",
 "Scanner de livros, OCR para Word, PDF pesquisável, tradução offline",
 "O Nibras Scan é um escritório de documentos privado no seu celular: digitalize livros inteiros, transforme fotos em arquivos Word editáveis e PDFs pesquisáveis, traduza no dispositivo e mantenha tudo organizado. Sem conta, sem anúncios. Suas digitalizações nunca saem do celular.",
 "MODO LIVRO", "Fotografe um livro aberto: cada página dupla é dividida automaticamente em duas páginas planas", "Digitalize em lote página por página e salve o livro inteiro em um único PDF", "Os livros digitalizados vão para a pasta inteligente “Livros”",
 "TEXTO PARA WORD E PDF PESQUISÁVEL", "OCR para texto editável em escritas latina, cirílica e árabe", "O OCR árabe pode manter os diacríticos (harakat) quando estão bem impressos; o resultado depende da qualidade da impressão", "Exporte para Word (DOCX) mantendo o texto da direita para a esquerda, para TXT ou para PDF pesquisável com camada de texto invisível",
 "TRADUÇÃO NO DISPOSITIVO", "Traduza o texto digitalizado entre azerbaijano, inglês, turco, russo e árabe, além de cerca de 20 outros idiomas", "Funciona offline após baixar o pacote de idioma uma vez; seu texto nunca é enviado a um servidor", "Salve um PDF bilíngue com o original e a tradução lado a lado",
 "PASTAS INTELIGENTES E BUSCA", "Recibos, documentos de identidade, livros e documentos são organizados automaticamente no dispositivo", "Busca em texto completo dentro de cada digitalização, não só nos nomes dos arquivos", "Pastas privadas bloqueadas com PIN ou impressão digital",
 "MAIS FERRAMENTAS", "Detecção automática de bordas, recorte e filtros; mesclar, reordenar, comprimir, marca d'água e senha em PDFs; assinatura de documentos; leitor de QR e códigos de barras; arquivo de recibos com totais mensais; cópia de documento de identidade (frente e verso em um A4, números podem ser ocultados).",
 "NIBRAS SCAN PRO (OPCIONAL)", "Grátis: digitalização, OCR com copiar e TXT, mesclar, assinar, QR, recibos, pastas, 3 traduções por dia, livros de até 10 páginas, até 30 páginas por documento.", "Pro: modo livro ilimitado, exportação para Word e PDF pesquisável, tradução ilimitada, pastas inteligentes, lotes grandes.", "EUR 1,99 por mês ou EUR 9,99 por ano (o preço pode variar por país). A assinatura é renovada automaticamente; cancele quando quiser nas configurações da conta da loja.",
 "PRIVACIDADE", "Tudo funciona no seu dispositivo. A internet é usada apenas para baixar pacotes de idioma de tradução opcionais e confirmar uma assinatura Pro.", "A câmera é usada apenas para digitalizar. Exclua todos os dados quando quiser em Configurações.", "Cópias de documentos de identidade são apenas para uso pessoal e não são documentos oficiais.",
 "• Modo livro: páginas duplas divididas, livro inteiro em um PDF\n• OCR para Word (DOCX) e PDF pesquisável\n• Tradução no dispositivo az/en/tr/ru ↔ ar\n• Pastas inteligentes e busca em texto completo\n• Assinatura Pro opcional"]

L["it-IT"] = ["Nibras Scan: libri PDF e OCR", "Scanner libri, OCR, Word",
 "Scanner di libri, OCR in Word, PDF ricercabile, traduzione offline",
 "Nibras Scan è un ufficio documenti privato sul tuo telefono: scansiona libri interi, trasforma le foto in file Word modificabili e PDF ricercabili, traduci sul dispositivo e tieni tutto in ordine. Nessun account, nessuna pubblicità. Le tue scansioni non lasciano mai il telefono.",
 "MODALITÀ LIBRO", "Fotografa un libro aperto: ogni doppia pagina viene divisa automaticamente in due pagine piane", "Scansiona in batch pagina dopo pagina e salva l'intero libro in un unico PDF", "Le scansioni dei libri finiscono nella cartella intelligente «Libri»",
 "TESTO IN WORD E PDF RICERCABILE", "OCR in testo modificabile per scritture latina, cirillica e araba", "L'OCR arabo può mantenere i segni diacritici (harakat) quando sono stampati chiaramente; il risultato dipende dalla qualità di stampa", "Esporta in Word (DOCX) mantenendo il testo da destra a sinistra, in TXT o in PDF ricercabile con livello di testo invisibile",
 "TRADUZIONE SUL DISPOSITIVO", "Traduci il testo scansionato tra azero, inglese, turco, russo e arabo, più circa 20 altre lingue", "Funziona offline dopo un solo download del pacchetto lingua; il testo non viene mai inviato a un server", "Salva un PDF bilingue con originale e traduzione affiancati",
 "CARTELLE INTELLIGENTI E RICERCA", "Ricevute, documenti d'identità, libri e documenti vengono ordinati automaticamente sul dispositivo", "Ricerca full-text dentro ogni scansione, non solo nei nomi dei file", "Cartelle private bloccate con PIN o impronta digitale",
 "ALTRI STRUMENTI", "Rilevamento automatico dei bordi, ritaglio e filtri; unisci, riordina, comprimi, filigrana e password per i PDF; firma dei documenti; lettore di QR e codici a barre; archivio ricevute con totali mensili; copia del documento d'identità (fronte e retro su un A4, numeri nascondibili).",
 "NIBRAS SCAN PRO (OPZIONALE)", "Gratis: scansione, OCR con copia e TXT, unione, firma, QR, ricevute, cartelle, 3 traduzioni al giorno, libri fino a 10 pagine, fino a 30 pagine per documento.", "Pro: modalità libro illimitata, esportazione in Word e PDF ricercabile, traduzione illimitata, cartelle intelligenti, batch grandi.", "1,99 EUR al mese o 9,99 EUR all'anno (il prezzo può variare per paese). L'abbonamento si rinnova automaticamente; annullalo quando vuoi nelle impostazioni dell'account dello store.",
 "PRIVACY", "Tutto funziona sul tuo dispositivo. Internet serve solo per scaricare i pacchetti lingua di traduzione facoltativi e confermare un abbonamento Pro.", "La fotocamera serve solo per scansionare. Elimina tutti i dati quando vuoi dalle Impostazioni.", "Le copie dei documenti d'identità sono solo per uso personale e non sono documenti ufficiali.",
 "• Modalità libro: doppie pagine divise, libro intero in un PDF\n• OCR in Word (DOCX) e PDF ricercabile\n• Traduzione sul dispositivo az/en/tr/ru ↔ ar\n• Cartelle intelligenti e ricerca full-text\n• Abbonamento Pro opzionale"]

L["id"] = ["Nibras Scan: Buku PDF & OCR", "Pindai buku, OCR, Word",
 "Pemindai buku, OCR ke Word, PDF yang dapat dicari, terjemahan offline",
 "Nibras Scan adalah kantor dokumen pribadi di ponsel Anda: pindai seluruh buku, ubah foto menjadi file Word yang bisa diedit dan PDF yang bisa dicari, terjemahkan di perangkat, dan rapikan semuanya. Tanpa akun, tanpa iklan. Hasil pindai tidak pernah keluar dari ponsel Anda.",
 "MODE BUKU", "Foto buku yang terbuka: setiap halaman ganda otomatis dibagi menjadi dua halaman rata", "Pindai massal halaman demi halaman, lalu simpan seluruh buku sebagai satu PDF", "Hasil pindai buku masuk ke folder pintar “Buku”",
 "TEKS KE WORD & PDF YANG DAPAT DICARI", "OCR ke teks yang dapat diedit untuk aksara Latin, Sirilik, dan Arab", "OCR Arab dapat mempertahankan tanda baca (harakat) jika tercetak jelas; hasil tergantung kualitas cetakan", "Ekspor sebagai Word (DOCX) dengan teks kanan-ke-kiri tetap terjaga, sebagai TXT, atau PDF yang dapat dicari dengan lapisan teks tak terlihat",
 "TERJEMAHAN DI PERANGKAT", "Terjemahkan teks hasil pindai antara bahasa Azerbaijan, Inggris, Turki, Rusia, dan Arab, ditambah sekitar 20 bahasa lain", "Berfungsi offline setelah paket bahasa diunduh sekali; teks Anda tidak pernah dikirim ke server", "Simpan PDF dwibahasa dengan teks asli dan terjemahan berdampingan",
 "FOLDER PINTAR & PENCARIAN", "Struk, kartu identitas, buku, dan dokumen diurutkan otomatis di perangkat", "Pencarian teks lengkap di dalam setiap hasil pindai, bukan hanya nama file", "Folder pribadi yang dikunci dengan PIN atau sidik jari",
 "ALAT LAINNYA", "Deteksi tepi otomatis, pangkas, dan filter; gabung, urutkan ulang, kompres, watermark, dan kata sandi untuk PDF; tanda tangan dokumen; pemindai QR dan barcode; arsip struk dengan total bulanan; salinan kartu identitas (depan dan belakang dalam satu A4, nomor dapat disembunyikan).",
 "NIBRAS SCAN PRO (OPSIONAL)", "Gratis: pemindaian, OCR dengan salin dan TXT, gabung, tanda tangan, QR, struk, folder, 3 terjemahan per hari, pindai buku hingga 10 halaman, hingga 30 halaman per dokumen.", "Pro: mode buku tanpa batas, ekspor Word dan PDF yang dapat dicari, terjemahan tanpa batas, folder pintar, pemindaian massal besar.", "EUR 1,99 per bulan atau EUR 9,99 per tahun (harga dapat berbeda di tiap negara). Langganan diperpanjang otomatis; batalkan kapan saja di pengaturan akun toko.",
 "PRIVASI", "Semua berjalan di perangkat Anda. Internet hanya dipakai untuk mengunduh paket bahasa terjemahan opsional dan mengonfirmasi langganan Pro.", "Kamera hanya digunakan untuk memindai. Hapus semua data kapan saja di Pengaturan.", "Salinan kartu identitas hanya untuk penggunaan pribadi dan bukan dokumen resmi.",
 "• Mode buku: halaman ganda dibagi, seluruh buku dalam satu PDF\n• OCR ke Word (DOCX) dan PDF yang dapat dicari\n• Terjemahan di perangkat az/en/tr/ru ↔ ar\n• Folder pintar dan pencarian teks lengkap\n• Langganan Pro opsional"]

L["ms-MY"] = ["Nibras Scan: Buku PDF & OCR", "Imbas buku, OCR, Word",
 "Pengimbas buku, OCR ke Word, PDF boleh dicari, terjemahan luar talian",
 "Nibras Scan ialah pejabat dokumen peribadi di telefon anda: imbas buku penuh, tukar foto kepada fail Word yang boleh disunting dan PDF yang boleh dicari, terjemah pada peranti dan susun semuanya dengan kemas. Tiada akaun, tiada iklan. Imbasan anda tidak pernah keluar dari telefon.",
 "MOD BUKU", "Ambil gambar buku yang terbuka: setiap halaman berganda dipisahkan secara automatik kepada dua halaman rata", "Imbas kelompok halaman demi halaman, kemudian simpan seluruh buku sebagai satu PDF", "Imbasan buku disimpan dalam folder pintar “Buku”",
 "TEKS KE WORD & PDF BOLEH DICARI", "OCR kepada teks boleh suntingan untuk tulisan Latin, Cyrillic dan Arab", "OCR Arab boleh mengekalkan tanda baris (harakat) jika dicetak dengan jelas; hasil bergantung pada kualiti cetakan", "Eksport sebagai Word (DOCX) dengan teks kanan-ke-kiri dikekalkan, sebagai TXT atau PDF boleh dicari dengan lapisan teks tidak kelihatan",
 "TERJEMAHAN PADA PERANTI", "Terjemah teks imbasan antara bahasa Azerbaijan, Inggeris, Turki, Rusia dan Arab, serta kira-kira 20 bahasa lain", "Berfungsi luar talian selepas pek bahasa dimuat turun sekali; teks anda tidak pernah dihantar ke pelayan", "Simpan PDF dwibahasa dengan teks asal dan terjemahan bersebelahan",
 "FOLDER PINTAR & CARIAN", "Resit, kad pengenalan, buku dan dokumen disusun secara automatik pada peranti", "Carian teks penuh dalam setiap imbasan, bukan hanya nama fail", "Folder peribadi dikunci dengan PIN atau cap jari",
 "LEBIH BANYAK ALATAN", "Pengesanan tepi automatik, pangkas dan penapis; gabung, susun semula, mampat, tera air dan kata laluan untuk PDF; tandatangan dokumen; pengimbas QR dan kod bar; arkib resit dengan jumlah bulanan; salinan kad pengenalan (depan dan belakang pada satu A4, nombor boleh disembunyikan).",
 "NIBRAS SCAN PRO (PILIHAN)", "Percuma: pengimbasan, OCR dengan salin dan TXT, gabung, tandatangan, QR, resit, folder, 3 terjemahan sehari, imbasan buku sehingga 10 halaman, sehingga 30 halaman setiap dokumen.", "Pro: mod buku tanpa had, eksport Word dan PDF boleh dicari, terjemahan tanpa had, folder pintar, kelompok besar.", "EUR 1.99 sebulan atau EUR 9.99 setahun (harga mungkin berbeza mengikut negara). Langganan diperbaharui secara automatik; batalkan pada bila-bila masa dalam tetapan akaun kedai.",
 "PRIVASI", "Semuanya berjalan pada peranti anda. Internet hanya digunakan untuk memuat turun pek bahasa terjemahan pilihan dan mengesahkan langganan Pro.", "Kamera hanya digunakan untuk mengimbas. Padam semua data pada bila-bila masa dalam Tetapan.", "Salinan kad pengenalan hanya untuk kegunaan peribadi dan bukan dokumen rasmi.",
 "• Mod buku: halaman berganda dipisahkan, seluruh buku dalam satu PDF\n• OCR ke Word (DOCX) dan PDF boleh dicari\n• Terjemahan pada peranti az/en/tr/ru ↔ ar\n• Folder pintar dan carian teks penuh\n• Langganan Pro pilihan"]

L["hi-IN"] = ["Nibras Scan: बुक PDF और OCR", "बुक स्कैन, OCR, Word",
 "बुक स्कैनर, Word में OCR, खोजने योग्य PDF, ऑफ़लाइन अनुवाद, स्मार्ट फ़ोल्डर",
 "Nibras Scan आपके फ़ोन में एक निजी दस्तावेज़ ऑफ़िस है: पूरी किताबें स्कैन करें, फ़ोटो को संपादन योग्य Word फ़ाइल और खोजने योग्य PDF में बदलें, डिवाइस पर अनुवाद करें और सब कुछ व्यवस्थित रखें। कोई खाता नहीं, कोई विज्ञापन नहीं। आपके स्कैन फ़ोन से बाहर नहीं जाते।",
 "बुक मोड", "खुली किताब की फ़ोटो लें: हर दो-पन्नों का फैलाव अपने आप दो सीधे पन्नों में बँट जाता है", "पन्ना-दर-पन्ना बैच स्कैन करें, फिर पूरी किताब एक PDF में सहेजें", "किताबों के स्कैन “किताबें” स्मार्ट फ़ोल्डर में रखे जाते हैं",
 "टेक्स्ट से WORD और खोजने योग्य PDF", "लैटिन, सिरिलिक और अरबी लिपियों के लिए संपादन योग्य टेक्स्ट में OCR", "साफ़ छपे होने पर अरबी OCR हरकात (harakat) बनाए रख सकता है; नतीजा छपाई की गुणवत्ता पर निर्भर करता है", "दाएँ-से-बाएँ टेक्स्ट सुरक्षित रखते हुए Word (DOCX), TXT या अदृश्य टेक्स्ट परत वाले खोजने योग्य PDF के रूप में निर्यात करें",
 "डिवाइस पर अनुवाद", "स्कैन किए टेक्स्ट का अज़रबैजानी, अंग्रेज़ी, तुर्की, रूसी और अरबी के बीच, साथ ही लगभग 20 और भाषाओं में अनुवाद करें", "भाषा पैक एक बार डाउनलोड होने के बाद ऑफ़लाइन चलता है; आपका टेक्स्ट कभी किसी सर्वर पर नहीं भेजा जाता", "मूल और अनुवाद साथ-साथ दिखाने वाला द्विभाषी PDF सहेजें",
 "स्मार्ट फ़ोल्डर और खोज", "रसीदें, पहचान पत्र, किताबें और दस्तावेज़ डिवाइस पर अपने आप छाँटे जाते हैं", "हर स्कैन के अंदर पूर्ण-टेक्स्ट खोज, सिर्फ़ फ़ाइल नामों में नहीं", "PIN या फ़िंगरप्रिंट से लॉक किए गए निजी फ़ोल्डर",
 "और टूल", "स्वचालित किनारा पहचान, क्रॉप और फ़िल्टर; PDF जोड़ें, क्रम बदलें, कंप्रेस करें, वॉटरमार्क और पासवर्ड लगाएँ; दस्तावेज़ों पर हस्ताक्षर; QR और बारकोड स्कैनर; मासिक योग वाला रसीद संग्रह; पहचान पत्र की प्रति (आगे-पीछे एक A4 पर, नंबर छिपाए जा सकते हैं)।",
 "NIBRAS SCAN PRO (वैकल्पिक)", "मुफ़्त: स्कैनिंग, कॉपी और TXT के साथ OCR, जोड़ना, हस्ताक्षर, QR, रसीदें, फ़ोल्डर, रोज़ 3 अनुवाद, 10 पन्नों तक की किताब स्कैन, प्रति दस्तावेज़ 30 पन्नों तक।", "Pro: असीमित बुक मोड, Word और खोजने योग्य PDF निर्यात, असीमित अनुवाद, स्मार्ट फ़ोल्डर, बड़े बैच।", "1.99 EUR प्रति माह या 9.99 EUR प्रति वर्ष (देश के अनुसार कीमत बदल सकती है)। सदस्यता अपने आप नवीनीकृत होती है; स्टोर खाते की सेटिंग में कभी भी रद्द करें।",
 "गोपनीयता", "सब कुछ आपके डिवाइस पर चलता है। इंटरनेट का उपयोग केवल वैकल्पिक अनुवाद भाषा पैक डाउनलोड करने और Pro सदस्यता की पुष्टि के लिए होता है।", "कैमरा केवल स्कैन के लिए इस्तेमाल होता है। सेटिंग में कभी भी सारा डेटा हटाएँ।", "पहचान पत्र की प्रतियाँ केवल निजी उपयोग के लिए हैं और आधिकारिक दस्तावेज़ नहीं हैं।",
 "• बुक मोड: फैले पन्ने बँटते हैं, पूरी किताब एक PDF में\n• Word (DOCX) और खोजने योग्य PDF में OCR\n• डिवाइस पर अनुवाद az/en/tr/ru ↔ ar\n• स्मार्ट फ़ोल्डर और पूर्ण-टेक्स्ट खोज\n• वैकल्पिक Pro सदस्यता"]

L["ur"] = ["Nibras Scan: بک PDF اور OCR", "بک اسکین، OCR، Word",
 "بک اسکینر، Word میں OCR، قابلِ تلاش PDF، آف لائن ترجمہ اور اسمارٹ فولڈر",
 "Nibras Scan آپ کے فون میں ایک نجی دستاویزی دفتر ہے: پوری کتابیں اسکین کریں، تصاویر کو قابلِ ترمیم Word فائلوں اور قابلِ تلاش PDF میں بدلیں، ڈیوائس پر ترجمہ کریں اور سب کچھ ترتیب میں رکھیں۔ نہ اکاؤنٹ، نہ اشتہارات۔ آپ کے اسکین کبھی فون سے باہر نہیں جاتے۔",
 "بک موڈ", "کھلی کتاب کی تصویر لیں: دو صفحات کا ہر پھیلاؤ خود بخود دو سیدھے صفحات میں تقسیم ہو جاتا ہے", "صفحہ بہ صفحہ بیچ اسکین کریں، پھر پوری کتاب ایک PDF میں محفوظ کریں", "کتابوں کے اسکین “کتابیں” اسمارٹ فولڈر میں رکھے جاتے ہیں",
 "متن سے WORD اور قابلِ تلاش PDF", "لاطینی، سیریلک اور عربی رسم الخط کے لیے قابلِ ترمیم متن میں OCR", "واضح چھپے ہوں تو عربی OCR اعراب (harakat) برقرار رکھ سکتا ہے؛ نتیجہ چھپائی کے معیار پر منحصر ہے", "دائیں سے بائیں متن برقرار رکھتے ہوئے Word (DOCX)، TXT یا غیر مرئی متنی تہہ والے قابلِ تلاش PDF کے طور پر برآمد کریں",
 "ڈیوائس پر ترجمہ", "اسکین شدہ متن کا آذربائیجانی، انگریزی، ترکی، روسی اور عربی کے درمیان، نیز تقریباً 20 مزید زبانوں میں ترجمہ کریں", "زبان کا پیک ایک بار ڈاؤن لوڈ ہونے کے بعد آف لائن کام کرتا ہے؛ آپ کا متن کبھی کسی سرور کو نہیں بھیجا جاتا", "اصل اور ترجمہ ساتھ ساتھ دکھانے والا دو لسانی PDF محفوظ کریں",
 "اسمارٹ فولڈر اور تلاش", "رسیدیں، شناختی کارڈ، کتابیں اور دستاویزات ڈیوائس پر خود بخود ترتیب پاتی ہیں", "ہر اسکین کے اندر مکمل متن کی تلاش، صرف فائل کے ناموں میں نہیں", "PIN یا فنگر پرنٹ سے مقفل نجی فولڈر",
 "مزید ٹولز", "خودکار کنارہ شناسی، کراپ اور فلٹر؛ PDF جوڑیں، ترتیب بدلیں، کمپریس کریں، واٹر مارک اور پاس ورڈ لگائیں؛ دستاویزات پر دستخط؛ QR اور بار کوڈ اسکینر؛ ماہانہ مجموعوں والا رسید آرکائیو؛ شناختی کارڈ کی کاپی (آگے اور پیچھے ایک A4 پر، نمبر چھپائے جا سکتے ہیں)۔",
 "NIBRAS SCAN PRO (اختیاری)", "مفت: اسکیننگ، کاپی اور TXT کے ساتھ OCR، جوڑنا، دستخط، QR، رسیدیں، فولڈر، روزانہ 3 ترجمے، 10 صفحات تک کتاب اسکین، فی دستاویز 30 صفحات تک۔", "Pro: لامحدود بک موڈ، Word اور قابلِ تلاش PDF برآمد، لامحدود ترجمہ، اسمارٹ فولڈر، بڑے بیچ۔", "ماہانہ 1.99 یورو یا سالانہ 9.99 یورو (قیمت ملک کے لحاظ سے مختلف ہو سکتی ہے)۔ سبسکرپشن خود بخود تجدید ہوتی ہے؛ اسٹور اکاؤنٹ کی سیٹنگز میں کسی بھی وقت منسوخ کریں۔",
 "رازداری", "سب کچھ آپ کی ڈیوائس پر چلتا ہے۔ انٹرنیٹ صرف اختیاری ترجمے کے زبان پیک ڈاؤن لوڈ کرنے اور Pro سبسکرپشن کی تصدیق کے لیے استعمال ہوتا ہے۔", "کیمرا صرف اسکین کے لیے استعمال ہوتا ہے۔ سیٹنگز میں کسی بھی وقت تمام ڈیٹا حذف کریں۔", "شناختی کارڈ کی کاپیاں صرف ذاتی استعمال کے لیے ہیں اور سرکاری دستاویزات نہیں۔",
 "• بک موڈ: پھیلے صفحات تقسیم، پوری کتاب ایک PDF میں\n• Word (DOCX) اور قابلِ تلاش PDF میں OCR\n• ڈیوائس پر ترجمہ az/en/tr/ru ↔ ar\n• اسمارٹ فولڈر اور مکمل متن کی تلاش\n• اختیاری Pro سبسکرپشن"]

L["fa"] = ["Nibras Scan: کتاب PDF و OCR", "اسکن کتاب، OCR، Word",
 "اسکنر کتاب، OCR به Word، PDF قابل جستجو، ترجمه آفلاین و پوشه‌های هوشمند",
 "Nibras Scan یک دفتر اسناد خصوصی روی گوشی شماست: کل کتاب را اسکن کنید، عکس‌ها را به فایل Word قابل ویرایش و PDF قابل جستجو تبدیل کنید، روی دستگاه ترجمه کنید و همه چیز را مرتب نگه دارید. بدون حساب کاربری و بدون تبلیغات. اسکن‌های شما هرگز گوشی را ترک نمی‌کنند.",
 "حالت کتاب", "از کتاب باز عکس بگیرید: هر دو صفحهٔ روبه‌رو خودکار به دو صفحهٔ صاف تقسیم می‌شود", "صفحه‌به‌صفحه دسته‌ای اسکن کنید و سپس کل کتاب را در یک PDF ذخیره کنید", "اسکن کتاب‌ها در پوشهٔ هوشمند «کتاب‌ها» قرار می‌گیرد",
 "متن به WORD و PDF قابل جستجو", "OCR به متن قابل ویرایش برای خط‌های لاتین، سیریلیک و عربی", "OCR عربی می‌تواند اعراب (harakat) را در صورت چاپ واضح حفظ کند؛ نتیجه به کیفیت چاپ بستگی دارد", "خروجی Word (DOCX) با حفظ جهت راست‌به‌چپ، خروجی TXT یا PDF قابل جستجو با لایهٔ متن نامرئی",
 "ترجمه روی دستگاه", "متن اسکن‌شده را میان آذربایجانی، انگلیسی، ترکی، روسی و عربی و حدود ۲۰ زبان دیگر ترجمه کنید", "پس از یک بار دانلود بستهٔ زبان، آفلاین کار می‌کند؛ متن شما هرگز به سرور ارسال نمی‌شود", "یک PDF دوزبانه با متن اصلی و ترجمه در کنار هم ذخیره کنید",
 "پوشه‌های هوشمند و جستجو", "رسیدها، مدارک شناسایی، کتاب‌ها و اسناد به‌طور خودکار روی دستگاه دسته‌بندی می‌شوند", "جستجوی تمام‌متن در هر اسکن، نه فقط در نام فایل‌ها", "پوشه‌های خصوصی قفل‌شده با PIN یا اثر انگشت",
 "ابزارهای بیشتر", "تشخیص خودکار لبه، برش و فیلتر؛ ادغام، مرتب‌سازی، فشرده‌سازی، واترمارک و رمزگذاری PDF؛ امضای اسناد؛ اسکنر QR و بارکد؛ بایگانی رسید با جمع ماهانه؛ کپی مدرک شناسایی (روی و پشت در یک برگ A4، امکان پنهان‌کردن شماره‌ها).",
 "NIBRAS SCAN PRO (اختیاری)", "رایگان: اسکن، OCR با کپی و TXT، ادغام، امضا، QR، رسیدها، پوشه‌ها، ۳ ترجمه در روز، اسکن کتاب تا ۱۰ صفحه، تا ۳۰ صفحه در هر سند.", "Pro: حالت کتاب نامحدود، خروجی Word و PDF قابل جستجو، ترجمهٔ نامحدود، پوشه‌های هوشمند، دسته‌های بزرگ.", "ماهانه ۱٫۹۹ یورو یا سالانه ۹٫۹۹ یورو (قیمت بسته به کشور متفاوت است). اشتراک خودکار تمدید می‌شود؛ هر زمان در تنظیمات حساب فروشگاه لغو کنید.",
 "حریم خصوصی", "همه چیز روی دستگاه شما اجرا می‌شود. اینترنت فقط برای دانلود بسته‌های زبان اختیاری ترجمه و تأیید اشتراک Pro استفاده می‌شود.", "دوربین فقط برای اسکن استفاده می‌شود. هر زمان در تنظیمات همهٔ داده‌ها را حذف کنید.", "کپی مدارک شناسایی فقط برای استفادهٔ شخصی است و سند رسمی نیست.",
 "• حالت کتاب: صفحه‌های روبه‌رو تقسیم می‌شوند، کل کتاب در یک PDF\n• OCR به Word (DOCX) و PDF قابل جستجو\n• ترجمه روی دستگاه az/en/tr/ru ↔ ar\n• پوشه‌های هوشمند و جستجوی تمام‌متن\n• اشتراک اختیاری Pro"]

L["uk"] = ["Nibras Scan: книги в PDF, OCR", "Сканер книг, OCR, Word",
 "Сканер книг, OCR у Word, PDF з пошуком, офлайн-переклад і розумні теки",
 "Nibras Scan — приватний документ-офіс у телефоні: скануйте цілі книги, перетворюйте фото на редаговані файли Word і PDF із пошуком, перекладайте на пристрої та тримайте все впорядкованим. Без облікового запису й реклами. Ваші скани не залишають телефон.",
 "РЕЖИМ КНИГИ", "Фотографуйте розгорнуту книгу: кожен розворот автоматично ділиться на дві рівні сторінки", "Пакетне сканування сторінка за сторінкою, потім уся книга зберігається одним PDF", "Скани книг потрапляють до розумної теки «Книги»",
 "ТЕКСТ У WORD І PDF З ПОШУКОМ", "OCR у редагований текст для латинки, кирилиці та арабського письма", "Арабський OCR може зберігати огласовки (харакат), якщо їх чітко надруковано; результат залежить від якості друку", "Експорт у Word (DOCX) зі збереженням напрямку справа наліво, у TXT або в PDF з невидимим текстовим шаром",
 "ПЕРЕКЛАД НА ПРИСТРОЇ", "Перекладайте відсканований текст між азербайджанською, англійською, турецькою, російською та арабською, а також ще приблизно 20 мовами", "Працює офлайн після одноразового завантаження мовного пакета; текст ніколи не надсилається на сервер", "Зберігайте двомовний PDF: оригінал і переклад поруч",
 "РОЗУМНІ ТЕКИ ТА ПОШУК", "Чеки, посвідчення, книги й документи сортуються автоматично на пристрої", "Повнотекстовий пошук усередині кожного скана, а не лише за назвами файлів", "Приватні теки з PIN-кодом або відбитком пальця",
 "ЩЕ ІНСТРУМЕНТИ", "Автовизначення країв, обрізання та фільтри; об'єднання, сортування, стискання, водяний знак і пароль для PDF; підпис документів; сканер QR і штрихкодів; архів чеків із місячними підсумками; копія посвідчення (лицьова й зворотна сторони на одному A4, номери можна приховати).",
 "NIBRAS SCAN PRO (ЗА БАЖАННЯМ)", "Безкоштовно: сканування, OCR із копіюванням і TXT, об'єднання, підпис, QR, чеки, теки, 3 переклади на день, скани книг до 10 сторінок, до 30 сторінок у документі.", "Pro: режим книги без обмежень, експорт у Word і PDF з пошуком, необмежений переклад, розумні теки, великі пакети.", "1,99 EUR на місяць або 9,99 EUR на рік (ціна залежить від країни). Підписка поновлюється автоматично; скасувати можна будь-коли в налаштуваннях облікового запису магазину.",
 "КОНФІДЕНЦІЙНІСТЬ", "Усе працює на вашому пристрої. Інтернет потрібен лише для завантаження необов'язкових мовних пакетів перекладу та підтвердження підписки Pro.", "Камера використовується лише для сканування. Видалити всі дані можна будь-коли в налаштуваннях.", "Копії посвідчень — лише для особистого використання й не є офіційними документами.",
 "• Режим книги: розвороти діляться на сторінки, вся книга в одному PDF\n• OCR у Word (DOCX) і PDF з пошуком\n• Переклад на пристрої az/en/tr/ru ↔ ar\n• Розумні теки та повнотекстовий пошук\n• Необов'язкова підписка Pro"]

L["kk"] = ["Nibras Scan: кітап PDF, OCR", "Кітап скані, OCR, Word",
 "Кітап сканері, Word-қа OCR, іздеуге болатын PDF, офлайн аударма, ақылды қалталар",
 "Nibras Scan — телефоныңыздағы жеке құжат кеңсесі: тұтас кітаптарды сканерлеңіз, фотоларды өңделетін Word файлдарына және іздеуге болатын PDF-ке айналдырыңыз, құрылғыда аударыңыз және бәрін ретке келтіріңіз. Тіркелгі де, жарнама да жоқ. Сканерлеулер телефоннан шықпайды.",
 "КІТАП РЕЖИМІ", "Ашық кітапты суретке түсіріңіз: әр екі беттік жайылым автоматты түрде екі тегіс бетке бөлінеді", "Бетпе-бет пакеттік сканерлеп, содан кейін бүкіл кітапты бір PDF ретінде сақтаңыз", "Кітап сканерлері «Кітаптар» ақылды қалтасына түседі",
 "МӘТІН → WORD ЖӘНЕ ІЗДЕЛЕТІН PDF", "Латын, кирилл және араб жазулары үшін өңделетін мәтінге OCR", "Араб OCR анық басылған кезде харакаттарды (diacritics) сақтай алады; нәтиже баспа сапасына байланысты", "Оңнан солға мәтінді сақтай отырып, Word (DOCX), TXT немесе көрінбейтін мәтін қабаты бар іздеуге болатын PDF ретінде экспорттаңыз",
 "ҚҰРЫЛҒЫДА АУДАРУ", "Сканерленген мәтінді әзірбайжан, ағылшын, түрік, орыс және араб тілдері арасында, сондай-ақ шамамен 20 басқа тілде аударыңыз", "Тіл бумасы бір рет жүктелгеннен кейін офлайн жұмыс істейді; мәтініңіз серверге ешқашан жіберілмейді", "Түпнұсқа мен аударма қатар тұрған екі тілді PDF сақтаңыз",
 "АҚЫЛДЫ ҚАЛТАЛАР ЖӘНЕ ІЗДЕУ", "Чектер, жеке куәліктер, кітаптар және құжаттар құрылғыда автоматты түрде сұрыпталады", "Тек файл атауларында емес, әр сканердің ішінде толық мәтінмен іздеу", "PIN немесе саусақ ізімен құлыпталған жеке қалталар",
 "ТАҒЫ ҚҰРАЛДАР", "Автоматты жиек анықтау, қию және сүзгілер; PDF біріктіру, ретін өзгерту, сығу, су белгісі және құпиясөз; құжатқа қол қою; QR және штрихкод сканері; айлық қорытындылары бар чек мұрағаты; жеке куәлік көшірмесі (беті мен арты бір A4-те, нөмірлерді жасыруға болады).",
 "NIBRAS SCAN PRO (ҚАЛАУ БОЙЫНША)", "Тегін: сканерлеу, көшіру және TXT бар OCR, біріктіру, қол қою, QR, чектер, қалталар, күніне 3 аударма, 10 бетке дейін кітап сканері, құжатқа 30 бетке дейін.", "Pro: шектеусіз кітап режимі, Word және іздеуге болатын PDF экспорты, шектеусіз аударма, ақылды қалталар, үлкен пакеттер.", "Айына 1,99 EUR немесе жылына 9,99 EUR (баға елге қарай өзгеруі мүмкін). Жазылым автоматты түрде жаңартылады; дүкен тіркелгісінің параметрлерінде кез келген уақытта бас тартуға болады.",
 "ҚҰПИЯЛЫЛЫҚ", "Бәрі құрылғыңызда жұмыс істейді. Интернет тек міндетті емес аударма тіл бумаларын жүктеуге және Pro жазылымын растауға қолданылады.", "Камера тек сканерлеу үшін қолданылады. Барлық деректерді кез келген уақытта параметрлерден жоюға болады.", "Жеке куәлік көшірмелері тек жеке пайдалануға арналған және ресми құжат емес.",
 "• Кітап режимі: жайылымдар беттерге бөлінеді, бүкіл кітап бір PDF-те\n• Word (DOCX) және іздеуге болатын PDF-ке OCR\n• Құрылғыда аударма az/en/tr/ru ↔ ar\n• Ақылды қалталар және толық мәтінмен іздеу\n• Қалауыңыз бойынша Pro жазылымы"]

L["uz"] = ["Nibras Scan: kitob PDF va OCR", "Kitob skaneri, OCR, Word",
 "Kitob skaneri, Word'ga OCR, qidiruvli PDF, oflayn tarjima, aqlli jildlar",
 "Nibras Scan — telefoningizdagi shaxsiy hujjat ofisi: butun kitoblarni skanerlang, rasmlarni tahrirlanadigan Word fayllari va qidiruvli PDF'ga aylantiring, qurilmada tarjima qiling va hammasini tartibda saqlang. Akkaunt ham, reklama ham yo'q. Skanlaringiz telefondan chiqmaydi.",
 "KITOB REJIMI", "Ochiq kitobni suratga oling: har bir ikki sahifalik yoyilma avtomatik ravishda ikkita tekis sahifaga bo'linadi", "Sahifama-sahifa ommaviy skanerlang, so'ng butun kitobni bitta PDF sifatida saqlang", "Kitob skanlari «Kitoblar» aqlli jildiga tushadi",
 "MATN → WORD VA QIDIRUVLI PDF", "Lotin, kirill va arab yozuvlari uchun tahrirlanadigan matnga OCR", "Arab OCR aniq bosilgan bo'lsa harakatlarni (harakat) saqlay oladi; natija bosma sifatiga bog'liq", "O'ngdan chapga matnni saqlagan holda Word (DOCX), TXT yoki ko'rinmas matn qatlamli qidiruvli PDF sifatida eksport qiling",
 "QURILMADA TARJIMA", "Skanerlangan matnni ozarbayjon, ingliz, turk, rus va arab tillari o'rtasida, shuningdek yana taxminan 20 tilda tarjima qiling", "Til paketi bir marta yuklangandan so'ng oflayn ishlaydi; matningiz hech qachon serverga yuborilmaydi", "Asl matn va tarjima yonma-yon turgan ikki tilli PDF saqlang",
 "AQLLI JILDLAR VA QIDIRUV", "Cheklar, shaxsiy guvohnomalar, kitoblar va hujjatlar qurilmada avtomatik saralanadi", "Faqat fayl nomlarida emas, har bir skan ichida to'liq matn qidiruvi", "PIN yoki barmoq izi bilan qulflangan shaxsiy jildlar",
 "YANA VOSITALAR", "Avtomatik chegara aniqlash, qirqish va filtrlar; PDF'larni birlashtirish, tartiblash, siqish, suv belgisi va parol; hujjatga imzo; QR va shtrix-kod skaneri; oylik jamlanmali chek arxivi; shaxsiy guvohnoma nusxasi (old va orqa tomoni bitta A4'da, raqamlarni yashirish mumkin).",
 "NIBRAS SCAN PRO (IXTIYORIY)", "Bepul: skanerlash, nusxalash va TXT bilan OCR, birlashtirish, imzo, QR, cheklar, jildlar, kuniga 3 ta tarjima, 10 sahifagacha kitob skani, hujjatga 30 sahifagacha.", "Pro: cheksiz kitob rejimi, Word va qidiruvli PDF eksporti, cheksiz tarjima, aqlli jildlar, katta paketlar.", "Oyiga 1,99 EUR yoki yiliga 9,99 EUR (narx mamlakatga qarab farq qilishi mumkin). Obuna avtomatik yangilanadi; do'kon hisobi sozlamalarida istalgan vaqtda bekor qiling.",
 "MAXFIYLIK", "Hammasi qurilmangizda ishlaydi. Internet faqat ixtiyoriy tarjima til paketlarini yuklash va Pro obunasini tasdiqlash uchun ishlatiladi.", "Kamera faqat skanerlash uchun ishlatiladi. Barcha ma'lumotlarni istalgan vaqtda sozlamalardan o'chiring.", "Shaxsiy guvohnoma nusxalari faqat shaxsiy foydalanish uchun va rasmiy hujjat emas.",
 "• Kitob rejimi: yoyilmalar sahifalarga bo'linadi, butun kitob bitta PDF'da\n• Word (DOCX) va qidiruvli PDF'ga OCR\n• Qurilmada tarjima az/en/tr/ru ↔ ar\n• Aqlli jildlar va to'liq matn qidiruvi\n• Ixtiyoriy Pro obuna"]

L["ko-KR"] = ["Nibras Scan: 책 PDF·OCR", "책 스캔, OCR, Word",
 "책 스캐너, OCR→Word, 검색 가능한 PDF, 오프라인 번역, 스마트 폴더",
 "Nibras Scan은 휴대폰 속 개인 문서 사무실입니다. 책 한 권을 통째로 스캔하고, 사진을 편집 가능한 Word 파일과 검색 가능한 PDF로 바꾸고, 기기에서 번역하며 모든 것을 깔끔하게 정리하세요. 계정도 광고도 없습니다. 스캔 내용은 휴대폰 밖으로 나가지 않습니다.",
 "책 모드", "펼친 책을 촬영하세요. 두 쪽 펼침면이 자동으로 평평한 두 페이지로 나뉩니다", "페이지별로 일괄 스캔한 뒤 책 전체를 하나의 PDF로 저장하세요", "책 스캔은 ‘책’ 스마트 폴더에 정리됩니다",
 "텍스트 → WORD·검색 가능한 PDF", "라틴, 키릴, 아랍 문자를 편집 가능한 텍스트로 OCR", "아랍어 OCR은 모음 부호(harakat)가 선명하게 인쇄된 경우 유지할 수 있으며, 결과는 인쇄 품질에 따라 달라집니다", "오른쪽에서 왼쪽 텍스트 방향을 유지한 Word(DOCX), TXT 또는 보이지 않는 텍스트 레이어가 있는 검색 가능한 PDF로 내보내기",
 "기기 내 번역", "스캔한 텍스트를 아제르바이잔어, 영어, 터키어, 러시아어, 아랍어와 약 20개 언어 사이에서 번역합니다", "언어 팩을 한 번 내려받으면 오프라인으로 작동하며 텍스트는 서버로 전송되지 않습니다", "원문과 번역문을 나란히 보여 주는 이중 언어 PDF 저장",
 "스마트 폴더·검색", "영수증, 신분증, 책, 문서가 기기에서 자동으로 분류됩니다", "파일 이름뿐 아니라 모든 스캔 내용 안에서 전체 텍스트 검색", "PIN 또는 지문으로 잠그는 비공개 폴더",
 "더 많은 도구", "자동 가장자리 인식, 자르기, 필터, PDF 병합·순서 변경·압축·워터마크·비밀번호 설정, 문서 서명, QR·바코드 스캐너, 월별 합계가 있는 영수증 보관함, 신분증 사본(앞뒤를 A4 한 장에, 번호 가리기 가능).",
 "NIBRAS SCAN PRO (선택)", "무료: 스캔, 복사 및 TXT가 가능한 OCR, 병합, 서명, QR, 영수증, 폴더, 하루 번역 3회, 최대 10페이지 책 스캔, 문서당 최대 30페이지.", "Pro: 무제한 책 모드, Word 및 검색 가능한 PDF 내보내기, 무제한 번역, 스마트 폴더, 대용량 일괄 스캔.", "월 1.99유로 또는 연 9.99유로(국가별로 가격이 다를 수 있음). 구독은 자동 갱신되며 스토어 계정 설정에서 언제든 취소할 수 있습니다.",
 "개인정보 보호", "모든 처리는 기기에서 이루어집니다. 인터넷은 선택 사항인 번역 언어 팩을 내려받고 Pro 구독을 확인할 때만 사용됩니다.", "카메라는 스캔에만 사용됩니다. 설정에서 언제든 모든 데이터를 삭제할 수 있습니다.", "신분증 사본은 개인 용도로만 사용해야 하며 공식 문서가 아닙니다.",
 "• 책 모드: 펼침면 분할, 책 전체를 하나의 PDF로\n• Word(DOCX) 및 검색 가능한 PDF로 OCR\n• 기기 내 번역 az/en/tr/ru ↔ ar\n• 스마트 폴더와 전체 텍스트 검색\n• 선택형 Pro 구독"]

L["ja-JP"] = ["Nibras Scan：書籍PDFとOCR", "書籍スキャン・OCR・Word",
 "書籍スキャナー、OCRでWord化、検索可能PDF、オフライン翻訳、スマートフォルダ",
 "Nibras Scan はスマートフォンの中のプライベートな書類オフィスです。本を丸ごとスキャンし、写真を編集できる Word ファイルや検索できる PDF に変換し、端末内で翻訳して、すべてをきれいに整理できます。アカウント不要、広告なし。スキャンデータはスマートフォンの外に出ません。",
 "ブックモード", "開いた本を撮影すると、見開きが自動で平らな2ページに分割されます", "1ページずつバッチスキャンして、本全体を1つの PDF に保存できます", "本のスキャンはスマートフォルダ「本」に整理されます",
 "テキストから WORD・検索可能 PDF へ", "ラテン文字、キリル文字、アラビア文字を編集可能なテキストに OCR", "アラビア語 OCR は、母音記号（harakat）がはっきり印刷されていれば保持できます。結果は印刷品質によります", "右から左の文字方向を保ったまま Word（DOCX）、TXT、または見えないテキスト層付きの検索可能 PDF として書き出し",
 "端末内で翻訳", "スキャンしたテキストをアゼルバイジャン語・英語・トルコ語・ロシア語・アラビア語、さらに約20言語の間で翻訳", "言語パックを一度ダウンロードすればオフラインで動作し、テキストがサーバーに送信されることはありません", "原文と訳文を並べたバイリンガル PDF を保存",
 "スマートフォルダと検索", "レシート、身分証、本、書類が端末内で自動的に仕分けされます", "ファイル名だけでなく、すべてのスキャン内を全文検索", "PIN または指紋でロックするプライベートフォルダ",
 "その他のツール", "自動エッジ検出、トリミング、フィルタ。PDF の結合・並べ替え・圧縮・透かし・パスワード保護。書類への署名。QR・バーコードスキャナー。月間合計付きレシートアーカイブ。身分証のコピー（表裏を A4 1枚に、番号を隠せます）。",
 "NIBRAS SCAN PRO（任意）", "無料：スキャン、コピーと TXT 付き OCR、結合、署名、QR、レシート、フォルダ、1日3回の翻訳、10ページまでのブックスキャン、1文書30ページまで。", "Pro：無制限のブックモード、Word と検索可能 PDF の書き出し、無制限の翻訳、スマートフォルダ、大量バッチ。", "月額 1.99 ユーロ、または年額 9.99 ユーロ（価格は国により異なる場合があります）。サブスクリプションは自動更新され、ストアのアカウント設定でいつでも解約できます。",
 "プライバシー", "すべての処理は端末内で行われます。インターネットは、任意の翻訳言語パックのダウンロードと Pro サブスクリプションの確認にのみ使用します。", "カメラはスキャンにのみ使用します。設定からいつでもすべてのデータを削除できます。", "身分証のコピーは個人利用のみを目的としており、公式な書類ではありません。",
 "• ブックモード：見開きを分割、本全体を1つの PDF に\n• Word（DOCX）と検索可能 PDF への OCR\n• 端末内翻訳 az/en/tr/ru ↔ ar\n• スマートフォルダと全文検索\n• 任意の Pro サブスクリプション"]

def build(code):
    d = dict(zip(FIELDS, L[code]))
    full = "\n\n".join([
        d["intro"],
        d["h_book"] + "\n• " + d["book1"] + "\n• " + d["book2"] + "\n• " + d["book3"],
        d["h_text"] + "\n• " + d["text1"] + "\n• " + d["text2"] + "\n• " + d["text3"],
        d["h_tr"] + "\n• " + d["tr1"] + "\n• " + d["tr2"] + "\n• " + d["tr3"],
        d["h_smart"] + "\n• " + d["smart1"] + "\n• " + d["smart2"] + "\n• " + d["smart3"],
        d["h_more"] + "\n" + d["more"],
        d["h_pro"] + "\n• " + d["pro_free"] + "\n• " + d["pro_paid"] + "\n• " + d["pro_price"],
        d["h_priv"] + "\n• " + d["priv1"] + "\n• " + d["priv2"] + "\n• " + d["idnote"],
        "Nibras Code — nibrascode.com",
    ])
    d["full"] = full
    return d

def main():
    os.makedirs(OUT, exist_ok=True)
    bad = []
    for code in L:
        assert len(L[code]) == len(FIELDS), (code, len(L[code]), len(FIELDS))
        d = build(code)
        for k, lim in (("name", 30), ("short", 80), ("brief", 25), ("full", 4000), ("new", 500)):
            if len(d[k]) > lim: bad.append((code, k, len(d[k]), lim))
        with open(f"{OUT}/listing_{code}.txt", "w", encoding="utf-8") as f:
            f.write(f"Language: {code}  (Google Play)\n\n== App name ({len(d['name'])}/30) ==\n{d['name']}\n\n"
                    f"== Short description ({len(d['short'])}/80) ==\n{d['short']}\n\n"
                    f"== Full description ({len(d['full'])}/4000) ==\n{d['full']}\n\n"
                    f"== What's new in {VERSION} ({len(d['new'])}/500) ==\n{d['new']}\n")
        with open(f"{OUT}/appgallery_{code}.txt", "w", encoding="utf-8") as f:
            f.write(f"Language: {code}  (Huawei AppGallery)\n\n== App name ==\nNibras Scan\n\n"
                    f"== Brief introduction ({len(d['brief'])}/25) ==\n{d['brief']}\n\n"
                    f"== Introduction ({len(d['full'])}/8000) ==\n{d['full']}\n\n"
                    f"== New features ({VERSION}) ({len(d['new'])}/500) ==\n{d['new']}\n")
        print(code, len(d["name"]), len(d["brief"]), len(d["short"]), len(d["full"]), len(d["new"]))
    if bad:
        raise SystemExit("LIMIT EXCEEDED: " + repr(bad))
    print(len(L), "languages written to", os.path.abspath(OUT))

if __name__ == "__main__":
    main()

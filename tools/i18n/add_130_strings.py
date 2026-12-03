#!/usr/bin/env python3
"""Adds the 1.3.0 Pro / smart-folder / Word-export strings to every UI locale (hand-written translations).

Fully translated: az (default), en, tr, ru, ar, zh (CN/TW/HK), de, fr, es, pt, it, id. Every other locale gets the
English text (never the Azerbaijani default) until a translator reviews it. Run from repo root.
"""
import os, re
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "app", "src", "main", "res")
KEYS = ["paywall_title", "paywall_subtitle", "pro_feat_book", "pro_feat_export", "pro_feat_translate", "pro_feat_search",
        "pro_feat_batch", "paywall_monthly", "paywall_yearly", "paywall_best_value", "paywall_subscribe", "paywall_restore",
        "paywall_manage", "paywall_loading", "paywall_unavailable", "paywall_disclosure", "paywall_terms", "paywall_privacy",
        "paywall_active", "paywall_active_short", "paywall_card_desc", "paywall_restored", "paywall_nothing_to_restore",
        "paywall_purchase_failed", "pro_locked", "pro_limit_translate", "pro_limit_book", "pro_limit_batch", "mode_docx",
        "mode_docx_desc", "cat_smart_title", "cat_documents", "cat_ids", "cat_receipts", "cat_books", "export_docx", "pro_badge"]

EN = ["Nibras Scan Pro", "Unlock the full toolbox. Everything still runs on your device.",
 "Book mode without limits: a whole book in one PDF", "Export to Word (DOCX) and searchable PDF", "Unlimited on-device translation",
 "Smart folders for receipts, IDs, books and documents", "Large batch scans of more than %1$d pages", "Monthly", "Yearly", "Best value",
 "Subscribe", "Restore purchases", "Manage subscription", "Loading prices…", "Subscriptions are not available on this device right now.",
 "Payment is charged to your %1$s account when you confirm the purchase. The subscription renews automatically at the same price unless you cancel at least 24 hours before the current period ends. Manage or cancel it any time in your %1$s subscription settings. Scanning, OCR, QR, merge, sign and folders stay free.",
 "Terms of use", "Privacy policy", "Nibras Scan Pro is active. Thank you!", "Active", "Word export, smart folders, whole books",
 "Purchases restored", "No active subscription found", "The purchase did not complete. Please try again.",
 "%1$s is a Pro feature", "Free plan: %1$d translations per day. Go Pro for unlimited translation.",
 "Free plan: up to %1$d pages per book scan. Go Pro for whole books.", "Free plan: up to %1$d pages per document. Go Pro for large batches.",
 "Scan to Word", "Photo → editable text → DOCX", "Smart folders", "Documents", "IDs", "Receipts", "Books", "Export to Word (DOCX)", "PRO"]

AZ = ["Nibras Scan Pro", "Bütün alətləri aç. Hər şey yenə də cihazınızda işləyir.",
 "Limitsiz kitab rejimi: bütöv kitab bir PDF-də", "Word (DOCX) və axtarıla bilən PDF-ə ixrac", "Limitsiz cihazda tərcümə",
 "Qəbz, vəsiqə, kitab və sənədlər üçün ağıllı qovluqlar", "%1$d səhifədən çox böyük toplu skanlar", "Aylıq", "İllik", "Ən sərfəli",
 "Abunə ol", "Alışları bərpa et", "Abunəliyi idarə et", "Qiymətlər yüklənir…", "Abunəliklər bu cihazda hazırda əlçatan deyil.",
 "Alışı təsdiqlədikdə ödəniş %1$s hesabınızdan çıxılır. Cari dövr bitməzdən ən azı 24 saat əvvəl ləğv etməsəniz, abunəlik eyni qiymətlə avtomatik yenilənir. Onu istənilən vaxt %1$s abunəlik ayarlarında idarə edə və ya ləğv edə bilərsiniz. Skan, OCR, QR, birləşdirmə, imza və qovluqlar pulsuz qalır.",
 "İstifadə şərtləri", "Məxfilik siyasəti", "Nibras Scan Pro aktivdir. Təşəkkürlər!", "Aktiv", "Word ixracı, ağıllı qovluqlar, bütöv kitablar",
 "Alışlar bərpa edildi", "Aktiv abunəlik tapılmadı", "Alış tamamlanmadı. Yenidən cəhd edin.",
 "%1$s Pro funksiyasıdır", "Pulsuz plan: gündə %1$d tərcümə. Limitsiz tərcümə üçün Pro-ya keçin.",
 "Pulsuz plan: kitab skanı başına %1$d səhifəyə qədər. Bütöv kitablar üçün Pro-ya keçin.", "Pulsuz plan: sənəd başına %1$d səhifəyə qədər. Böyük toplular üçün Pro-ya keçin.",
 "Skan et → Word", "Şəkil → redaktə olunan mətn → DOCX", "Ağıllı qovluqlar", "Sənədlər", "Vəsiqələr", "Qəbzlər", "Kitablar", "Word-ə ixrac (DOCX)", "PRO"]

TR = ["Nibras Scan Pro", "Tüm araçların kilidini açın. Her şey yine cihazınızda çalışır.",
 "Sınırsız kitap modu: tüm kitap tek PDF'de", "Word (DOCX) ve aranabilir PDF olarak dışa aktar", "Sınırsız cihaz içi çeviri",
 "Fişler, kimlikler, kitaplar ve belgeler için akıllı klasörler", "%1$d sayfadan fazla büyük toplu taramalar", "Aylık", "Yıllık", "En avantajlı",
 "Abone ol", "Satın alımları geri yükle", "Aboneliği yönet", "Fiyatlar yükleniyor…", "Abonelikler şu anda bu cihazda kullanılamıyor.",
 "Satın alımı onayladığınızda ödeme %1$s hesabınızdan tahsil edilir. Mevcut dönem bitmeden en az 24 saat önce iptal etmezseniz abonelik aynı fiyatla otomatik yenilenir. Aboneliği istediğiniz zaman %1$s abonelik ayarlarından yönetebilir veya iptal edebilirsiniz. Tarama, OCR, QR, birleştirme, imza ve klasörler ücretsiz kalır.",
 "Kullanım koşulları", "Gizlilik politikası", "Nibras Scan Pro etkin. Teşekkürler!", "Etkin", "Word dışa aktarma, akıllı klasörler, tüm kitaplar",
 "Satın alımlar geri yüklendi", "Etkin abonelik bulunamadı", "Satın alma tamamlanamadı. Lütfen tekrar deneyin.",
 "%1$s bir Pro özelliğidir", "Ücretsiz plan: günde %1$d çeviri. Sınırsız çeviri için Pro'ya geçin.",
 "Ücretsiz plan: kitap taraması başına en fazla %1$d sayfa. Tüm kitaplar için Pro'ya geçin.", "Ücretsiz plan: belge başına en fazla %1$d sayfa. Büyük toplu işler için Pro'ya geçin.",
 "Tara → Word", "Fotoğraf → düzenlenebilir metin → DOCX", "Akıllı klasörler", "Belgeler", "Kimlikler", "Fişler", "Kitaplar", "Word'e aktar (DOCX)", "PRO"]

RU = ["Nibras Scan Pro", "Откройте все инструменты. Всё по-прежнему работает на вашем устройстве.",
 "Режим книги без ограничений: вся книга в одном PDF", "Экспорт в Word (DOCX) и PDF с поиском по тексту", "Неограниченный перевод на устройстве",
 "Умные папки для чеков, удостоверений, книг и документов", "Большие пакетные сканы более %1$d страниц", "В месяц", "В год", "Выгоднее всего",
 "Подписаться", "Восстановить покупки", "Управление подпиской", "Загрузка цен…", "Подписки сейчас недоступны на этом устройстве.",
 "Оплата списывается с вашего аккаунта %1$s при подтверждении покупки. Подписка продлевается автоматически по той же цене, если не отменить её минимум за 24 часа до конца текущего периода. Управлять подпиской или отменить её можно в любое время в настройках подписок %1$s. Сканирование, OCR, QR, объединение, подпись и папки остаются бесплатными.",
 "Условия использования", "Политика конфиденциальности", "Nibras Scan Pro активен. Спасибо!", "Активна", "Экспорт в Word, умные папки, целые книги",
 "Покупки восстановлены", "Активная подписка не найдена", "Покупка не завершена. Попробуйте ещё раз.",
 "«%1$s» — функция Pro", "Бесплатный план: %1$d перевода в день. Перейдите на Pro для неограниченного перевода.",
 "Бесплатный план: до %1$d страниц за один скан книги. Перейдите на Pro для целых книг.", "Бесплатный план: до %1$d страниц в документе. Перейдите на Pro для больших пакетов.",
 "Скан → Word", "Фото → редактируемый текст → DOCX", "Умные папки", "Документы", "Удостоверения", "Чеки", "Книги", "Экспорт в Word (DOCX)", "PRO"]

AR = ["Nibras Scan Pro", "افتح جميع الأدوات. كل شيء ما زال يعمل على جهازك.",
 "وضع الكتاب بلا حدود: كتاب كامل في ملف PDF واحد", "التصدير إلى Word (DOCX) وملف PDF قابل للبحث", "ترجمة غير محدودة على الجهاز",
 "مجلدات ذكية للإيصالات والهويات والكتب والمستندات", "مسح دفعي كبير لأكثر من %1$d صفحة", "شهري", "سنوي", "الأفضل قيمة",
 "اشترك", "استعادة المشتريات", "إدارة الاشتراك", "جارٍ تحميل الأسعار…", "الاشتراكات غير متاحة على هذا الجهاز حاليًا.",
 "يتم خصم المبلغ من حسابك في %1$s عند تأكيد الشراء. يتجدد الاشتراك تلقائيًا بالسعر نفسه ما لم تلغه قبل 24 ساعة على الأقل من نهاية الفترة الحالية. يمكنك إدارته أو إلغاؤه في أي وقت من إعدادات اشتراكات %1$s. يبقى المسح وOCR وQR والدمج والتوقيع والمجلدات مجانية.",
 "شروط الاستخدام", "سياسة الخصوصية", "Nibras Scan Pro مفعّل. شكرًا لك!", "مفعّل", "تصدير Word، مجلدات ذكية، كتب كاملة",
 "تمت استعادة المشتريات", "لم يتم العثور على اشتراك نشط", "لم تكتمل عملية الشراء. حاول مرة أخرى.",
 "%1$s ميزة ضمن Pro", "الخطة المجانية: %1$d ترجمات يوميًا. انتقل إلى Pro لترجمة غير محدودة.",
 "الخطة المجانية: حتى %1$d صفحة لكل مسح كتاب. انتقل إلى Pro للكتب الكاملة.", "الخطة المجانية: حتى %1$d صفحة لكل مستند. انتقل إلى Pro للدفعات الكبيرة.",
 "امسح إلى Word", "صورة ← نص قابل للتحرير ← DOCX", "مجلدات ذكية", "المستندات", "الهويات", "الإيصالات", "الكتب", "تصدير إلى Word (DOCX)", "PRO"]

ZH = ["Nibras Scan Pro", "解锁全部工具。所有处理仍在您的设备上完成。",
 "不限量的书籍模式：整本书合成一个 PDF", "导出为 Word (DOCX) 和可搜索 PDF", "不限次数的设备端翻译",
 "收据、证件、书籍和文档的智能文件夹", "超过 %1$d 页的大批量扫描", "按月", "按年", "最划算",
 "订阅", "恢复购买", "管理订阅", "正在加载价格…", "此设备目前无法使用订阅。",
 "确认购买时，费用将从您的 %1$s 账户扣除。除非您在当前订阅周期结束前至少 24 小时取消，否则订阅将以相同价格自动续订。您可以随时在 %1$s 的订阅设置中管理或取消。扫描、OCR、二维码、合并、签名和文件夹功能仍然免费。",
 "使用条款", "隐私政策", "Nibras Scan Pro 已激活。谢谢！", "已激活", "Word 导出、智能文件夹、整本书",
 "已恢复购买", "未找到有效订阅", "购买未完成，请重试。",
 "%1$s 是 Pro 功能", "免费版：每天 %1$d 次翻译。升级 Pro 可无限翻译。",
 "免费版：每次书籍扫描最多 %1$d 页。升级 Pro 可扫描整本书。", "免费版：每个文档最多 %1$d 页。升级 Pro 可进行大批量扫描。",
 "扫描转 Word", "照片 → 可编辑文字 → DOCX", "智能文件夹", "文档", "证件", "收据", "书籍", "导出为 Word (DOCX)", "PRO"]

ZHTW = ["Nibras Scan Pro", "解鎖全部工具。所有處理仍在您的裝置上完成。",
 "不限量的書籍模式：整本書合成一個 PDF", "匯出為 Word (DOCX) 和可搜尋 PDF", "不限次數的裝置端翻譯",
 "收據、證件、書籍和文件的智慧資料夾", "超過 %1$d 頁的大量批次掃描", "按月", "按年", "最划算",
 "訂閱", "還原購買", "管理訂閱", "正在載入價格…", "此裝置目前無法使用訂閱。",
 "確認購買時，費用將從您的 %1$s 帳戶扣款。除非您在目前訂閱週期結束前至少 24 小時取消，否則訂閱將以相同價格自動續訂。您可以隨時在 %1$s 的訂閱設定中管理或取消。掃描、OCR、QR 碼、合併、簽名和資料夾功能仍然免費。",
 "使用條款", "隱私權政策", "Nibras Scan Pro 已啟用。謝謝！", "已啟用", "Word 匯出、智慧資料夾、整本書",
 "已還原購買", "找不到有效的訂閱", "購買未完成，請再試一次。",
 "%1$s 是 Pro 功能", "免費版：每天 %1$d 次翻譯。升級 Pro 可無限翻譯。",
 "免費版：每次書籍掃描最多 %1$d 頁。升級 Pro 可掃描整本書。", "免費版：每份文件最多 %1$d 頁。升級 Pro 可進行大量批次掃描。",
 "掃描轉 Word", "照片 → 可編輯文字 → DOCX", "智慧資料夾", "文件", "證件", "收據", "書籍", "匯出為 Word (DOCX)", "PRO"]

DE = ["Nibras Scan Pro", "Schalten Sie alle Werkzeuge frei. Alles läuft weiterhin auf Ihrem Gerät.",
 "Buchmodus ohne Limit: ein ganzes Buch in einer PDF", "Export als Word (DOCX) und durchsuchbare PDF", "Unbegrenzte Übersetzung auf dem Gerät",
 "Intelligente Ordner für Belege, Ausweise, Bücher und Dokumente", "Große Stapelscans mit mehr als %1$d Seiten", "Monatlich", "Jährlich", "Bester Preis",
 "Abonnieren", "Käufe wiederherstellen", "Abo verwalten", "Preise werden geladen…", "Abos sind auf diesem Gerät derzeit nicht verfügbar.",
 "Die Zahlung wird bei Bestätigung des Kaufs Ihrem %1$s-Konto belastet. Das Abo verlängert sich automatisch zum gleichen Preis, sofern Sie nicht mindestens 24 Stunden vor Ablauf des aktuellen Zeitraums kündigen. Sie können es jederzeit in den %1$s-Abo-Einstellungen verwalten oder kündigen. Scannen, OCR, QR, Zusammenfügen, Signieren und Ordner bleiben kostenlos.",
 "Nutzungsbedingungen", "Datenschutzerklärung", "Nibras Scan Pro ist aktiv. Danke!", "Aktiv", "Word-Export, intelligente Ordner, ganze Bücher",
 "Käufe wiederhergestellt", "Kein aktives Abo gefunden", "Der Kauf wurde nicht abgeschlossen. Bitte erneut versuchen.",
 "%1$s ist eine Pro-Funktion", "Kostenloser Tarif: %1$d Übersetzungen pro Tag. Mit Pro unbegrenzt übersetzen.",
 "Kostenloser Tarif: bis zu %1$d Seiten pro Buchscan. Mit Pro ganze Bücher scannen.", "Kostenloser Tarif: bis zu %1$d Seiten pro Dokument. Mit Pro große Stapel scannen.",
 "Scannen → Word", "Foto → bearbeitbarer Text → DOCX", "Intelligente Ordner", "Dokumente", "Ausweise", "Belege", "Bücher", "Als Word exportieren (DOCX)", "PRO"]

FR = ["Nibras Scan Pro", "Débloquez tous les outils. Tout continue de fonctionner sur votre appareil.",
 "Mode livre sans limite : un livre entier dans un seul PDF", "Export vers Word (DOCX) et PDF recherchable", "Traduction illimitée sur l'appareil",
 "Dossiers intelligents pour reçus, pièces d'identité, livres et documents", "Numérisations par lots de plus de %1$d pages", "Mensuel", "Annuel", "Meilleur prix",
 "S'abonner", "Restaurer les achats", "Gérer l'abonnement", "Chargement des prix…", "Les abonnements ne sont pas disponibles sur cet appareil pour le moment.",
 "Le paiement est prélevé sur votre compte %1$s à la confirmation de l'achat. L'abonnement se renouvelle automatiquement au même prix, sauf annulation au moins 24 heures avant la fin de la période en cours. Vous pouvez le gérer ou l'annuler à tout moment dans les réglages d'abonnement de %1$s. La numérisation, l'OCR, les QR, la fusion, la signature et les dossiers restent gratuits.",
 "Conditions d'utilisation", "Politique de confidentialité", "Nibras Scan Pro est actif. Merci !", "Actif", "Export Word, dossiers intelligents, livres entiers",
 "Achats restaurés", "Aucun abonnement actif trouvé", "L'achat n'a pas abouti. Veuillez réessayer.",
 "%1$s est une fonction Pro", "Offre gratuite : %1$d traductions par jour. Passez à Pro pour traduire sans limite.",
 "Offre gratuite : jusqu'à %1$d pages par numérisation de livre. Passez à Pro pour les livres entiers.", "Offre gratuite : jusqu'à %1$d pages par document. Passez à Pro pour les gros lots.",
 "Scanner → Word", "Photo → texte modifiable → DOCX", "Dossiers intelligents", "Documents", "Pièces d'identité", "Reçus", "Livres", "Exporter vers Word (DOCX)", "PRO"]

ES = ["Nibras Scan Pro", "Desbloquea todas las herramientas. Todo sigue funcionando en tu dispositivo.",
 "Modo libro sin límites: un libro entero en un solo PDF", "Exportar a Word (DOCX) y PDF con búsqueda", "Traducción ilimitada en el dispositivo",
 "Carpetas inteligentes para recibos, documentos de identidad, libros y documentos", "Escaneos por lotes de más de %1$d páginas", "Mensual", "Anual", "Mejor precio",
 "Suscribirse", "Restaurar compras", "Gestionar suscripción", "Cargando precios…", "Las suscripciones no están disponibles en este dispositivo ahora mismo.",
 "El pago se cargará a tu cuenta de %1$s al confirmar la compra. La suscripción se renueva automáticamente al mismo precio salvo que la canceles al menos 24 horas antes de que termine el periodo actual. Puedes gestionarla o cancelarla en cualquier momento en los ajustes de suscripciones de %1$s. Escanear, OCR, QR, unir, firmar y carpetas siguen siendo gratis.",
 "Condiciones de uso", "Política de privacidad", "Nibras Scan Pro está activo. ¡Gracias!", "Activo", "Exportar a Word, carpetas inteligentes, libros enteros",
 "Compras restauradas", "No se encontró ninguna suscripción activa", "La compra no se completó. Inténtalo de nuevo.",
 "%1$s es una función Pro", "Plan gratuito: %1$d traducciones al día. Pasa a Pro para traducir sin límite.",
 "Plan gratuito: hasta %1$d páginas por escaneo de libro. Pasa a Pro para libros enteros.", "Plan gratuito: hasta %1$d páginas por documento. Pasa a Pro para lotes grandes.",
 "Escanear → Word", "Foto → texto editable → DOCX", "Carpetas inteligentes", "Documentos", "Identificaciones", "Recibos", "Libros", "Exportar a Word (DOCX)", "PRO"]

PT = ["Nibras Scan Pro", "Desbloqueie todas as ferramentas. Tudo continua funcionando no seu dispositivo.",
 "Modo livro sem limites: um livro inteiro em um único PDF", "Exportar para Word (DOCX) e PDF pesquisável", "Tradução ilimitada no dispositivo",
 "Pastas inteligentes para recibos, documentos de identidade, livros e documentos", "Digitalizações em lote com mais de %1$d páginas", "Mensal", "Anual", "Melhor preço",
 "Assinar", "Restaurar compras", "Gerenciar assinatura", "Carregando preços…", "As assinaturas não estão disponíveis neste dispositivo no momento.",
 "O pagamento é cobrado na sua conta %1$s ao confirmar a compra. A assinatura é renovada automaticamente pelo mesmo preço, a menos que você cancele pelo menos 24 horas antes do fim do período atual. Você pode gerenciá-la ou cancelá-la a qualquer momento nas configurações de assinaturas do %1$s. Digitalização, OCR, QR, mesclagem, assinatura e pastas continuam gratuitos.",
 "Termos de uso", "Política de privacidade", "O Nibras Scan Pro está ativo. Obrigado!", "Ativo", "Exportação para Word, pastas inteligentes, livros inteiros",
 "Compras restauradas", "Nenhuma assinatura ativa encontrada", "A compra não foi concluída. Tente novamente.",
 "%1$s é um recurso Pro", "Plano gratuito: %1$d traduções por dia. Assine o Pro para traduzir sem limite.",
 "Plano gratuito: até %1$d páginas por digitalização de livro. Assine o Pro para livros inteiros.", "Plano gratuito: até %1$d páginas por documento. Assine o Pro para lotes grandes.",
 "Digitalizar → Word", "Foto → texto editável → DOCX", "Pastas inteligentes", "Documentos", "Identidades", "Recibos", "Livros", "Exportar para Word (DOCX)", "PRO"]

IT = ["Nibras Scan Pro", "Sblocca tutti gli strumenti. Tutto continua a funzionare sul tuo dispositivo.",
 "Modalità libro senza limiti: un intero libro in un solo PDF", "Esporta in Word (DOCX) e PDF ricercabile", "Traduzione illimitata sul dispositivo",
 "Cartelle intelligenti per ricevute, documenti d'identità, libri e documenti", "Scansioni in batch di oltre %1$d pagine", "Mensile", "Annuale", "Miglior prezzo",
 "Abbonati", "Ripristina acquisti", "Gestisci abbonamento", "Caricamento prezzi…", "Gli abbonamenti al momento non sono disponibili su questo dispositivo.",
 "Il pagamento viene addebitato sul tuo account %1$s alla conferma dell'acquisto. L'abbonamento si rinnova automaticamente allo stesso prezzo, a meno che tu non lo annulli almeno 24 ore prima della fine del periodo in corso. Puoi gestirlo o annullarlo in qualsiasi momento nelle impostazioni degli abbonamenti di %1$s. Scansione, OCR, QR, unione, firma e cartelle restano gratuiti.",
 "Termini di utilizzo", "Informativa sulla privacy", "Nibras Scan Pro è attivo. Grazie!", "Attivo", "Esportazione Word, cartelle intelligenti, libri interi",
 "Acquisti ripristinati", "Nessun abbonamento attivo trovato", "L'acquisto non è stato completato. Riprova.",
 "%1$s è una funzione Pro", "Piano gratuito: %1$d traduzioni al giorno. Passa a Pro per traduzioni illimitate.",
 "Piano gratuito: fino a %1$d pagine per scansione di libro. Passa a Pro per libri interi.", "Piano gratuito: fino a %1$d pagine per documento. Passa a Pro per batch grandi.",
 "Scansiona → Word", "Foto → testo modificabile → DOCX", "Cartelle intelligenti", "Documenti", "Documenti d'identità", "Ricevute", "Libri", "Esporta in Word (DOCX)", "PRO"]

ID = ["Nibras Scan Pro", "Buka semua alat. Semuanya tetap berjalan di perangkat Anda.",
 "Mode buku tanpa batas: satu buku utuh dalam satu PDF", "Ekspor ke Word (DOCX) dan PDF yang dapat dicari", "Terjemahan tanpa batas di perangkat",
 "Folder pintar untuk struk, kartu identitas, buku, dan dokumen", "Pemindaian massal lebih dari %1$d halaman", "Bulanan", "Tahunan", "Paling hemat",
 "Berlangganan", "Pulihkan pembelian", "Kelola langganan", "Memuat harga…", "Langganan tidak tersedia di perangkat ini saat ini.",
 "Pembayaran ditagihkan ke akun %1$s Anda saat Anda mengonfirmasi pembelian. Langganan diperpanjang otomatis dengan harga yang sama kecuali Anda membatalkannya paling lambat 24 jam sebelum periode berjalan berakhir. Anda dapat mengelola atau membatalkannya kapan saja di pengaturan langganan %1$s. Pemindaian, OCR, QR, gabung, tanda tangan, dan folder tetap gratis.",
 "Ketentuan penggunaan", "Kebijakan privasi", "Nibras Scan Pro aktif. Terima kasih!", "Aktif", "Ekspor Word, folder pintar, buku utuh",
 "Pembelian dipulihkan", "Tidak ada langganan aktif", "Pembelian tidak selesai. Silakan coba lagi.",
 "%1$s adalah fitur Pro", "Paket gratis: %1$d terjemahan per hari. Beralih ke Pro untuk terjemahan tanpa batas.",
 "Paket gratis: hingga %1$d halaman per pemindaian buku. Beralih ke Pro untuk buku utuh.", "Paket gratis: hingga %1$d halaman per dokumen. Beralih ke Pro untuk pemindaian massal.",
 "Pindai ke Word", "Foto → teks yang dapat diedit → DOCX", "Folder pintar", "Dokumen", "Identitas", "Struk", "Buku", "Ekspor ke Word (DOCX)", "PRO"]

T = {"values": AZ, "values-en": EN, "values-en-rGB": EN, "values-tr": TR, "values-ru": RU, "values-ar": AR, "values-zh": ZH,
     "values-zh-rCN": ZH, "values-zh-rTW": ZHTW, "values-zh-rHK": ZHTW, "values-de": DE, "values-fr": FR, "values-es": ES,
     "values-b+es+419": ES, "values-pt": PT, "values-pt-rBR": PT, "values-pt-rPT": PT, "values-it": IT, "values-in": ID}

def esc(v):
    v = v.replace("\\", "\\\\").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    return v.replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n")

def apply(d, vals):
    assert len(vals) == len(KEYS), (d, len(vals), len(KEYS))
    path = os.path.join(RES, d, "strings.xml")
    s = open(path, encoding="utf-8").read()
    for k, v in zip(KEYS, vals):
        line = f'    <string name="{k}">{esc(v)}</string>'
        pat = re.compile(r'    <string name="%s"[^>]*>.*?</string>' % re.escape(k), re.S)
        s = pat.sub(lambda m: line, s, count=1) if pat.search(s) else s.replace("</resources>", line + "\n</resources>")
    open(path, "w", encoding="utf-8").write(s)

if __name__ == "__main__":
    dirs = sorted(d for d in os.listdir(RES) if d.startswith("values") and os.path.exists(os.path.join(RES, d, "strings.xml")))
    n = 0
    for d in dirs:
        apply(d, T.get(d, EN)); n += 1
    print("updated", n, "locales;", sum(1 for d in dirs if d not in T), "with English fallback")

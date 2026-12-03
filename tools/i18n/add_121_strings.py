#!/usr/bin/env python3
"""Adds/updates the 1.2.1 store-compliance strings in every UI locale (hand-written translations).

Keys: camera_rationale_title / _message / _continue, idcard_disclaimer, delete_all_confirm (updated),
setting_delete_data_desc (updated). Run from the repo root: python3 tools/i18n/add_121_strings.py
"""
import os, re
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "app", "src", "main", "res")
KEYS = ["camera_rationale_title", "camera_rationale_message", "camera_rationale_continue",
        "idcard_disclaimer", "delete_all_confirm", "setting_delete_data_desc"]

EN = (
 "Camera access",
 "Nibras Scan uses the camera only to photograph the documents, receipts, ID cards, book pages and QR codes you choose to scan. Photos stay on your device and are never uploaded.",
 "Continue",
 "For personal use only. A copy made with this app is not an official or certified document and is not issued by any authority. Copy only documents that belong to you and share them carefully.",
 "All documents, receipts, your saved signature, QR history, private-folder PIN and settings will be permanently deleted from this device. Continue?",
 "Removes documents, receipts, signature, QR history, PIN and settings",
)
T = {
"values": (
 "Kameraya icazə",
 "Nibras Scan kameradan yalnız skan etmək istədiyiniz sənəd, qəbz, vəsiqə, kitab səhifəsi və QR kodları çəkmək üçün istifadə edir. Şəkillər cihazınızda qalır və heç vaxt yüklənmir.",
 "Davam et",
 "Yalnız şəxsi istifadə üçündür. Bu tətbiqlə hazırlanan surət rəsmi və ya təsdiqlənmiş sənəd deyil, heç bir orqan tərəfindən verilməyib. Yalnız özünüzə aid sənədlərdən surət çıxarın və onları diqqətlə paylaşın.",
 "Bütün sənədlər, qəbzlər, saxlanmış imza, QR tarixçəsi, məxfi qovluq PIN-i və ayarlar bu cihazdan həmişəlik silinəcək. Davam edilsin?",
 "Sənədlər, qəbzlər, imza, QR tarixçəsi, PIN və ayarlar silinir"),
"values-en": EN, "values-en-rGB": EN,
"values-tr": (
 "Kamera erişimi",
 "Nibras Scan kamerayı yalnızca taramayı seçtiğiniz belgeleri, fişleri, kimlik kartlarını, kitap sayfalarını ve QR kodlarını fotoğraflamak için kullanır. Fotoğraflar cihazınızda kalır ve asla yüklenmez.",
 "Devam",
 "Yalnızca kişisel kullanım içindir. Bu uygulamayla hazırlanan kopya resmî veya onaylı bir belge değildir ve hiçbir kurum tarafından düzenlenmemiştir. Yalnızca size ait belgeleri kopyalayın ve dikkatle paylaşın.",
 "Tüm belgeler, fişler, kayıtlı imzanız, QR geçmişi, özel klasör PIN'i ve ayarlar bu cihazdan kalıcı olarak silinecek. Devam edilsin mi?",
 "Belgeleri, fişleri, imzayı, QR geçmişini, PIN'i ve ayarları siler"),
"values-ru": (
 "Доступ к камере",
 "Nibras Scan использует камеру только для съёмки документов, чеков, удостоверений, страниц книг и QR-кодов, которые вы решили отсканировать. Фотографии остаются на вашем устройстве и никогда не загружаются.",
 "Продолжить",
 "Только для личного использования. Копия, созданная в этом приложении, не является официальным или заверенным документом и не выдана никаким органом. Копируйте только свои документы и передавайте их осторожно.",
 "Все документы, чеки, сохранённая подпись, история QR, PIN-код частной папки и настройки будут безвозвратно удалены с этого устройства. Продолжить?",
 "Удаляет документы, чеки, подпись, историю QR, PIN-код и настройки"),
"values-ar": (
 "الوصول إلى الكاميرا",
 "يستخدم Nibras Scan الكاميرا فقط لتصوير المستندات والإيصالات وبطاقات الهوية وصفحات الكتب ورموز QR التي تختار مسحها. تبقى الصور على جهازك ولا يتم رفعها أبدًا.",
 "متابعة",
 "للاستخدام الشخصي فقط. النسخة التي ينشئها هذا التطبيق ليست وثيقة رسمية أو موثّقة ولم تصدرها أي جهة. انسخ فقط المستندات التي تخصّك وشاركها بحذر.",
 "سيتم حذف جميع المستندات والإيصالات والتوقيع المحفوظ وسجل QR ورمز PIN للمجلد الخاص والإعدادات نهائيًا من هذا الجهاز. هل تريد المتابعة؟",
 "يحذف المستندات والإيصالات والتوقيع وسجل QR ورمز PIN والإعدادات"),
"values-de": (
 "Kamerazugriff",
 "Nibras Scan verwendet die Kamera nur, um Dokumente, Belege, Ausweise, Buchseiten und QR-Codes zu fotografieren, die Sie scannen möchten. Die Fotos bleiben auf Ihrem Gerät und werden nie hochgeladen.",
 "Weiter",
 "Nur für den persönlichen Gebrauch. Eine mit dieser App erstellte Kopie ist kein amtliches oder beglaubigtes Dokument und wurde von keiner Behörde ausgestellt. Kopieren Sie nur Dokumente, die Ihnen gehören, und geben Sie sie sorgfältig weiter.",
 "Alle Dokumente, Belege, Ihre gespeicherte Unterschrift, der QR-Verlauf, die PIN des privaten Ordners und die Einstellungen werden von diesem Gerät dauerhaft gelöscht. Fortfahren?",
 "Löscht Dokumente, Belege, Unterschrift, QR-Verlauf, PIN und Einstellungen"),
"values-fr": (
 "Accès à l'appareil photo",
 "Nibras Scan utilise l'appareil photo uniquement pour photographier les documents, reçus, cartes d'identité, pages de livre et codes QR que vous choisissez de numériser. Les photos restent sur votre appareil et ne sont jamais envoyées.",
 "Continuer",
 "Pour un usage strictement personnel. Une copie réalisée avec cette application n'est pas un document officiel ou certifié et n'est délivrée par aucune autorité. Ne copiez que vos propres documents et partagez-les avec précaution.",
 "Tous les documents, reçus, votre signature enregistrée, l'historique QR, le code PIN du dossier privé et les réglages seront définitivement supprimés de cet appareil. Continuer ?",
 "Supprime documents, reçus, signature, historique QR, code PIN et réglages"),
"values-es": (
 "Acceso a la cámara",
 "Nibras Scan usa la cámara solo para fotografiar los documentos, recibos, documentos de identidad, páginas de libros y códigos QR que decidas escanear. Las fotos permanecen en tu dispositivo y nunca se suben.",
 "Continuar",
 "Solo para uso personal. Una copia hecha con esta app no es un documento oficial ni certificado y no la emite ninguna autoridad. Copia solo documentos que te pertenezcan y compártelos con cuidado.",
 "Todos los documentos, recibos, tu firma guardada, el historial de QR, el PIN de la carpeta privada y los ajustes se eliminarán de forma permanente de este dispositivo. ¿Continuar?",
 "Elimina documentos, recibos, firma, historial de QR, PIN y ajustes"),
"values-pt": (
 "Acesso à câmera",
 "O Nibras Scan usa a câmera apenas para fotografar os documentos, recibos, documentos de identidade, páginas de livros e códigos QR que você escolher digitalizar. As fotos ficam no seu dispositivo e nunca são enviadas.",
 "Continuar",
 "Apenas para uso pessoal. Uma cópia feita com este app não é um documento oficial ou autenticado e não é emitida por nenhuma autoridade. Copie apenas documentos que sejam seus e compartilhe-os com cuidado.",
 "Todos os documentos, recibos, sua assinatura salva, o histórico de QR, o PIN da pasta privada e as configurações serão excluídos permanentemente deste dispositivo. Continuar?",
 "Exclui documentos, recibos, assinatura, histórico de QR, PIN e configurações"),
"values-pt-rPT": (
 "Acesso à câmara",
 "O Nibras Scan utiliza a câmara apenas para fotografar os documentos, recibos, cartões de identificação, páginas de livros e códigos QR que escolher digitalizar. As fotografias ficam no seu dispositivo e nunca são enviadas.",
 "Continuar",
 "Apenas para uso pessoal. Uma cópia feita com esta app não é um documento oficial ou certificado e não é emitida por nenhuma autoridade. Copie apenas documentos que lhe pertençam e partilhe-os com cuidado.",
 "Todos os documentos, recibos, a assinatura guardada, o histórico de QR, o PIN da pasta privada e as definições serão eliminados definitivamente deste dispositivo. Continuar?",
 "Elimina documentos, recibos, assinatura, histórico de QR, PIN e definições"),
"values-it": (
 "Accesso alla fotocamera",
 "Nibras Scan usa la fotocamera solo per fotografare i documenti, le ricevute, i documenti d'identità, le pagine di libri e i codici QR che scegli di scansionare. Le foto restano sul tuo dispositivo e non vengono mai caricate.",
 "Continua",
 "Solo per uso personale. Una copia creata con questa app non è un documento ufficiale o certificato e non è rilasciata da alcuna autorità. Copia solo documenti che ti appartengono e condividili con attenzione.",
 "Tutti i documenti, le ricevute, la firma salvata, la cronologia QR, il PIN della cartella privata e le impostazioni verranno eliminati definitivamente da questo dispositivo. Continuare?",
 "Elimina documenti, ricevute, firma, cronologia QR, PIN e impostazioni"),
"values-in": (
 "Akses kamera",
 "Nibras Scan menggunakan kamera hanya untuk memotret dokumen, struk, kartu identitas, halaman buku, dan kode QR yang Anda pilih untuk dipindai. Foto tetap ada di perangkat Anda dan tidak pernah diunggah.",
 "Lanjutkan",
 "Hanya untuk penggunaan pribadi. Salinan yang dibuat dengan aplikasi ini bukan dokumen resmi atau tersertifikasi dan tidak diterbitkan oleh instansi mana pun. Salin hanya dokumen milik Anda dan bagikan dengan hati-hati.",
 "Semua dokumen, struk, tanda tangan tersimpan, riwayat QR, PIN folder pribadi, dan pengaturan akan dihapus permanen dari perangkat ini. Lanjutkan?",
 "Menghapus dokumen, struk, tanda tangan, riwayat QR, PIN, dan pengaturan"),
"values-ms": (
 "Akses kamera",
 "Nibras Scan menggunakan kamera hanya untuk memotret dokumen, resit, kad pengenalan, halaman buku dan kod QR yang anda pilih untuk diimbas. Foto kekal pada peranti anda dan tidak pernah dimuat naik.",
 "Teruskan",
 "Untuk kegunaan peribadi sahaja. Salinan yang dibuat dengan aplikasi ini bukan dokumen rasmi atau yang disahkan dan tidak dikeluarkan oleh mana-mana pihak berkuasa. Salin hanya dokumen milik anda dan kongsikan dengan berhati-hati.",
 "Semua dokumen, resit, tandatangan tersimpan, sejarah QR, PIN folder peribadi dan tetapan akan dipadam secara kekal daripada peranti ini. Teruskan?",
 "Memadam dokumen, resit, tandatangan, sejarah QR, PIN dan tetapan"),
"values-uk": (
 "Доступ до камери",
 "Nibras Scan використовує камеру лише для фотографування документів, чеків, посвідчень особи, сторінок книг і QR-кодів, які ви вирішили відсканувати. Фото залишаються на вашому пристрої й ніколи не завантажуються.",
 "Продовжити",
 "Лише для особистого користування. Копія, створена в цьому застосунку, не є офіційним або засвідченим документом і не видана жодним органом. Копіюйте лише власні документи та передавайте їх обережно.",
 "Усі документи, чеки, збережений підпис, історія QR, PIN-код приватної папки та налаштування буде остаточно видалено з цього пристрою. Продовжити?",
 "Видаляє документи, чеки, підпис, історію QR, PIN-код і налаштування"),
"values-kk": (
 "Камераға рұқсат",
 "Nibras Scan камераны тек сіз сканерлеуді таңдаған құжаттарды, чектерді, жеке куәліктерді, кітап беттерін және QR кодтарды суретке түсіру үшін ғана пайдаланады. Суреттер құрылғыңызда қалады және ешқашан жүктелмейді.",
 "Жалғастыру",
 "Тек жеке пайдалануға арналған. Осы қолданбамен жасалған көшірме ресми немесе расталған құжат емес және ешбір орган бермеген. Тек өзіңізге тиесілі құжаттардың көшірмесін жасаңыз және оларды абайлап бөлісіңіз.",
 "Барлық құжаттар, чектер, сақталған қол таңба, QR тарихы, жеке қалтаның PIN-коды және параметрлер осы құрылғыдан біржола жойылады. Жалғастыру керек пе?",
 "Құжаттарды, чектерді, қол таңбаны, QR тарихын, PIN-кодты және параметрлерді жояды"),
"values-uz": (
 "Kameraga ruxsat",
 "Nibras Scan kameradan faqat siz skanerlashni tanlagan hujjatlar, cheklar, shaxsiy guvohnomalar, kitob sahifalari va QR kodlarni suratga olish uchun foydalanadi. Suratlar qurilmangizda qoladi va hech qachon yuklanmaydi.",
 "Davom etish",
 "Faqat shaxsiy foydalanish uchun. Ushbu ilova bilan yaratilgan nusxa rasmiy yoki tasdiqlangan hujjat emas va hech qanday organ tomonidan berilmagan. Faqat o'zingizga tegishli hujjatlardan nusxa oling va ularni ehtiyotkorlik bilan ulashing.",
 "Barcha hujjatlar, cheklar, saqlangan imzo, QR tarixi, shaxsiy jild PIN-kodi va sozlamalar ushbu qurilmadan butunlay o'chiriladi. Davom etilsinmi?",
 "Hujjatlar, cheklar, imzo, QR tarixi, PIN-kod va sozlamalarni o'chiradi"),
"values-hi": (
 "कैमरा एक्सेस",
 "Nibras Scan कैमरे का उपयोग केवल उन दस्तावेज़ों, रसीदों, पहचान पत्रों, किताब के पन्नों और QR कोड की फ़ोटो लेने के लिए करता है जिन्हें आप स्कैन करना चुनते हैं। फ़ोटो आपके डिवाइस पर ही रहती हैं और कभी अपलोड नहीं की जातीं।",
 "जारी रखें",
 "केवल व्यक्तिगत उपयोग के लिए। इस ऐप से बनी प्रति कोई आधिकारिक या प्रमाणित दस्तावेज़ नहीं है और किसी प्राधिकरण द्वारा जारी नहीं की गई है। केवल अपने दस्तावेज़ों की प्रति बनाएँ और उन्हें सावधानी से साझा करें।",
 "सभी दस्तावेज़, रसीदें, सहेजा हुआ हस्ताक्षर, QR इतिहास, निजी फ़ोल्डर का PIN और सेटिंग इस डिवाइस से हमेशा के लिए हटा दिए जाएँगे। जारी रखें?",
 "दस्तावेज़, रसीदें, हस्ताक्षर, QR इतिहास, PIN और सेटिंग हटाता है"),
"values-ur": (
 "کیمرے تک رسائی",
 "Nibras Scan کیمرہ صرف ان دستاویزات، رسیدوں، شناختی کارڈز، کتاب کے صفحات اور QR کوڈز کی تصویر لینے کے لیے استعمال کرتا ہے جنہیں آپ اسکین کرنا چاہتے ہیں۔ تصاویر آپ کے آلے پر ہی رہتی ہیں اور کبھی اپ لوڈ نہیں کی جاتیں۔",
 "جاری رکھیں",
 "صرف ذاتی استعمال کے لیے۔ اس ایپ سے بنائی گئی کاپی کوئی سرکاری یا تصدیق شدہ دستاویز نہیں ہے اور کسی ادارے نے جاری نہیں کی۔ صرف اپنی دستاویزات کی کاپی بنائیں اور احتیاط سے شیئر کریں۔",
 "تمام دستاویزات، رسیدیں، محفوظ شدہ دستخط، QR ہسٹری، نجی فولڈر کا PIN اور سیٹنگز اس آلے سے ہمیشہ کے لیے حذف ہو جائیں گی۔ جاری رکھیں؟",
 "دستاویزات، رسیدیں، دستخط، QR ہسٹری، PIN اور سیٹنگز حذف کرتا ہے"),
"values-zh": (
 "相机权限",
 "Nibras Scan 仅使用相机拍摄您选择扫描的文档、收据、证件、书页和二维码。照片只保存在您的设备上，绝不会上传。",
 "继续",
 "仅供个人使用。使用本应用生成的副本不是官方或经认证的文件，也并非由任何机构签发。请仅复印属于您本人的证件，并谨慎分享。",
 "所有文档、收据、已保存的签名、二维码历史、私密文件夹 PIN 和设置将从此设备永久删除。继续？",
 "删除文档、收据、签名、二维码历史、PIN 和设置"),
"values-zh-rTW": (
 "相機權限",
 "Nibras Scan 僅使用相機拍攝您選擇掃描的文件、收據、證件、書頁和 QR 碼。照片只會保留在您的裝置上，絕不會上傳。",
 "繼續",
 "僅供個人使用。使用本應用程式產生的副本不是官方或經認證的文件，也並非由任何機關核發。請僅影印屬於您本人的證件，並謹慎分享。",
 "所有文件、收據、已儲存的簽名、QR 碼記錄、私人資料夾 PIN 和設定將從此裝置永久刪除。要繼續嗎？",
 "刪除文件、收據、簽名、QR 碼記錄、PIN 和設定"),
"values-ja": (
 "カメラへのアクセス",
 "Nibras Scan は、スキャンすることを選んだ書類、レシート、身分証、本のページ、QR コードを撮影するためだけにカメラを使用します。写真は端末内に保存され、アップロードされることはありません。",
 "続行",
 "個人利用のみを目的としています。このアプリで作成したコピーは公的・認証済みの書類ではなく、いかなる機関も発行したものではありません。ご自身の書類のみをコピーし、共有には十分ご注意ください。",
 "すべての書類、レシート、保存した署名、QR 履歴、プライベートフォルダーの PIN、設定がこの端末から完全に削除されます。続行しますか？",
 "書類、レシート、署名、QR 履歴、PIN、設定を削除します"),
"values-ko": (
 "카메라 접근",
 "Nibras Scan은 스캔하기로 선택한 문서, 영수증, 신분증, 책 페이지, QR 코드를 촬영하는 용도로만 카메라를 사용합니다. 사진은 기기에만 저장되며 업로드되지 않습니다.",
 "계속",
 "개인 용도로만 사용하세요. 이 앱으로 만든 사본은 공식 문서나 인증된 문서가 아니며 어떤 기관에서도 발급하지 않았습니다. 본인 소유의 문서만 복사하고 신중하게 공유하세요.",
 "모든 문서, 영수증, 저장된 서명, QR 기록, 비공개 폴더 PIN 및 설정이 이 기기에서 영구적으로 삭제됩니다. 계속하시겠습니까?",
 "문서, 영수증, 서명, QR 기록, PIN 및 설정을 삭제합니다"),
"values-pl": (
 "Dostęp do aparatu",
 "Nibras Scan używa aparatu wyłącznie do fotografowania dokumentów, paragonów, dowodów tożsamości, stron książek i kodów QR, które wybierzesz do zeskanowania. Zdjęcia zostają na Twoim urządzeniu i nigdy nie są przesyłane.",
 "Dalej",
 "Wyłącznie do użytku osobistego. Kopia wykonana w tej aplikacji nie jest dokumentem urzędowym ani poświadczonym i nie została wydana przez żaden organ. Kopiuj tylko własne dokumenty i udostępniaj je ostrożnie.",
 "Wszystkie dokumenty, paragony, zapisany podpis, historia QR, PIN folderu prywatnego i ustawienia zostaną trwale usunięte z tego urządzenia. Kontynuować?",
 "Usuwa dokumenty, paragony, podpis, historię QR, PIN i ustawienia"),
"values-nl": (
 "Cameratoegang",
 "Nibras Scan gebruikt de camera alleen om de documenten, bonnetjes, identiteitsbewijzen, boekpagina's en QR-codes te fotograferen die je wilt scannen. Foto's blijven op je apparaat en worden nooit geüpload.",
 "Doorgaan",
 "Alleen voor persoonlijk gebruik. Een kopie die met deze app is gemaakt, is geen officieel of gewaarmerkt document en is niet door een instantie afgegeven. Kopieer alleen documenten die van jou zijn en deel ze zorgvuldig.",
 "Alle documenten, bonnetjes, je opgeslagen handtekening, de QR-geschiedenis, de pincode van de privémap en de instellingen worden definitief van dit apparaat verwijderd. Doorgaan?",
 "Verwijdert documenten, bonnetjes, handtekening, QR-geschiedenis, pincode en instellingen"),
"values-ro": (
 "Acces la cameră",
 "Nibras Scan folosește camera doar pentru a fotografia documentele, bonurile, actele de identitate, paginile de carte și codurile QR pe care alegi să le scanezi. Fotografiile rămân pe dispozitivul tău și nu sunt încărcate niciodată.",
 "Continuă",
 "Doar pentru uz personal. O copie realizată cu această aplicație nu este un document oficial sau certificat și nu este emisă de nicio autoritate. Copiază doar documente care îți aparțin și distribuie-le cu atenție.",
 "Toate documentele, bonurile, semnătura salvată, istoricul QR, PIN-ul dosarului privat și setările vor fi șterse definitiv de pe acest dispozitiv. Continui?",
 "Șterge documentele, bonurile, semnătura, istoricul QR, PIN-ul și setările"),
"values-vi": (
 "Quyền truy cập máy ảnh",
 "Nibras Scan chỉ dùng máy ảnh để chụp tài liệu, hóa đơn, giấy tờ tùy thân, trang sách và mã QR mà bạn chọn quét. Ảnh được lưu trên thiết bị của bạn và không bao giờ được tải lên.",
 "Tiếp tục",
 "Chỉ dùng cho mục đích cá nhân. Bản sao tạo bằng ứng dụng này không phải là giấy tờ chính thức hay có chứng thực và không do cơ quan nào cấp. Chỉ sao chép giấy tờ của chính bạn và chia sẻ cẩn thận.",
 "Tất cả tài liệu, hóa đơn, chữ ký đã lưu, lịch sử QR, mã PIN thư mục riêng tư và cài đặt sẽ bị xóa vĩnh viễn khỏi thiết bị này. Tiếp tục?",
 "Xóa tài liệu, hóa đơn, chữ ký, lịch sử QR, mã PIN và cài đặt"),
"values-th": (
 "การเข้าถึงกล้อง",
 "Nibras Scan ใช้กล้องเพื่อถ่ายภาพเอกสาร ใบเสร็จ บัตรประจำตัว หน้าหนังสือ และคิวอาร์โค้ดที่คุณเลือกสแกนเท่านั้น รูปภาพจะอยู่ในอุปกรณ์ของคุณและจะไม่ถูกอัปโหลด",
 "ดำเนินการต่อ",
 "สำหรับใช้ส่วนตัวเท่านั้น สำเนาที่สร้างด้วยแอปนี้ไม่ใช่เอกสารทางการหรือเอกสารที่ได้รับการรับรอง และไม่ได้ออกโดยหน่วยงานใด โปรดทำสำเนาเฉพาะเอกสารของคุณเองและแชร์อย่างระมัดระวัง",
 "เอกสารทั้งหมด ใบเสร็จ ลายเซ็นที่บันทึกไว้ ประวัติ QR, PIN ของโฟลเดอร์ส่วนตัว และการตั้งค่า จะถูกลบออกจากอุปกรณ์นี้อย่างถาวร ดำเนินการต่อหรือไม่",
 "ลบเอกสาร ใบเสร็จ ลายเซ็น ประวัติ QR, PIN และการตั้งค่า"),
}
T["values-b+es+419"] = T["values-es"]
T["values-pt-rBR"] = T["values-pt"]
T["values-zh-rCN"] = T["values-zh"]
T["values-zh-rHK"] = T["values-zh-rTW"]

def esc(v):
    v = v.replace("\\", "\\\\").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    v = v.replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n")
    return v

def apply(d, vals):
    path = os.path.join(RES, d, "strings.xml")
    s = open(path, encoding="utf-8").read()
    for k, v in zip(KEYS, vals):
        line = f'    <string name="{k}">{esc(v)}</string>'
        pat = re.compile(r'    <string name="%s"[^>]*>.*?</string>' % re.escape(k), re.S)
        if pat.search(s):
            s = pat.sub(lambda m: line, s, count=1)
        else:
            s = s.replace("</resources>", line + "\n</resources>")
    open(path, "w", encoding="utf-8").write(s)

if __name__ == "__main__":
    for d, vals in T.items():
        apply(d, vals)
    print("updated", len(T), "locales")

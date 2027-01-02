package com.fxpulse.converter.ui.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.fxpulse.converter.ui.viewmodel.AppLanguage

/**
 * Every user-visible UI string in the app, in one place.
 * Currency / country names come from the currency catalog and stay in English.
 */
data class AppStrings(
    val lastRateUpdate: String,
    val notYet: String,
    val agoSeconds: String,
    val agoMinutes: String,
    val agoHours: String,
    val agoDays: String,
    val refreshLiveRates: String,
    val settings: String,
    val quickSet: String,
    val baseCurrency: String,
    val loadingRate: String,
    val unitRate: String,
    val refreshFailed: String,
    val refreshFailedSaved: String,
    val connectionError: String,
    val hint: String,
    val addNewCurrency: String,
    val clearSearch: String,
    val clearAmount: String,
    val removeCurrency: String,
    val dragToReorder: String,
    val selected: String,
    val addCurrency: String,
    val appearance: String,
    val darkTheme: String,
    val followingSystem: String,
    val fontSize: String,
    val fontSizeHint: String,
    val language: String,
    val currencyInfo: String,
    val currencyInfoHint: String,
    val infoNothing: String,
    val infoCountry: String,
    val infoCurrencyName: String,
    val infoCountryAndName: String,
    val about: String,
    val aboutDescription: String,
    val back: String
)

/** Strings for the currently selected language. */
val LocalStrings = staticCompositionLocalOf { Translations.english }

/** All translations, keyed by [AppLanguage]. */
object Translations {

    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.SPANISH -> spanish
        AppLanguage.FRENCH -> french
        AppLanguage.GERMAN -> german
        AppLanguage.ITALIAN -> italian
        AppLanguage.PORTUGUESE -> portuguese
        AppLanguage.DUTCH -> dutch
        AppLanguage.POLISH -> polish
        AppLanguage.RUSSIAN -> russian
        AppLanguage.UKRAINIAN -> ukrainian
        AppLanguage.TURKISH -> turkish
        AppLanguage.ARABIC -> arabic
        AppLanguage.HINDI -> hindi
        AppLanguage.CHINESE -> chinese
        AppLanguage.JAPANESE -> japanese
        AppLanguage.KOREAN -> korean
        AppLanguage.INDONESIAN -> indonesian
        AppLanguage.VIETNAMESE -> vietnamese
        AppLanguage.THAI -> thai
        AppLanguage.SWEDISH -> swedish
    }

    val english = AppStrings(
        lastRateUpdate = "Last FX rate update: %s", notYet = "not yet",
        agoSeconds = "%ds ago", agoMinutes = "%dmin ago", agoHours = "%dh ago", agoDays = "%dd ago",
        refreshLiveRates = "Refresh live rates", settings = "Settings",
        quickSet = "Quick set", baseCurrency = "Base currency",
        loadingRate = "Loading rate...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Refresh failed: %s",
        refreshFailedSaved = "Refresh failed: %s — showing last saved rates",
        connectionError = "Check internet connection",
        hint = "Tap to set base • drag to reorder", addNewCurrency = "Add new currency here",
        clearSearch = "Clear search", clearAmount = "Clear amount",
        removeCurrency = "Remove %s", dragToReorder = "Drag %s to reorder",
        selected = "Selected", addCurrency = "Add currency",
        appearance = "Appearance", darkTheme = "Dark theme", followingSystem = "Following system",
        fontSize = "Font size", fontSizeHint = "Scales all text in the app.",
        language = "Language", currencyInfo = "Currency info",
        currencyInfoHint = "What to show under each ISO code.",
        infoNothing = "Nothing", infoCountry = "Country",
        infoCurrencyName = "Currency name", infoCountryAndName = "Both country and currency name",
        about = "About",
        aboutDescription = "Free, open source currency converter. No ads, no trackers.",
        back = "Back"
    )

    private val spanish = AppStrings(
        lastRateUpdate = "Última actualización: %s", notYet = "aún no",
        agoSeconds = "hace %ds", agoMinutes = "hace %dmin", agoHours = "hace %dh", agoDays = "hace %dd",
        refreshLiveRates = "Actualizar tasas", settings = "Ajustes",
        quickSet = "Valores rápidos", baseCurrency = "Moneda base",
        loadingRate = "Cargando tasa...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Error al actualizar: %s",
        refreshFailedSaved = "Error al actualizar: %s — mostrando las últimas tasas guardadas",
        connectionError = "Comprueba la conexión a internet",
        hint = "Toca para fijar la base • arrastra para reordenar",
        addNewCurrency = "Añade una moneda aquí",
        clearSearch = "Borrar búsqueda", clearAmount = "Borrar cantidad",
        removeCurrency = "Quitar %s", dragToReorder = "Arrastra %s para reordenar",
        selected = "Seleccionada", addCurrency = "Añadir moneda",
        appearance = "Apariencia", darkTheme = "Tema oscuro", followingSystem = "Según el sistema",
        fontSize = "Tamaño de letra", fontSizeHint = "Escala todo el texto de la app.",
        language = "Idioma", currencyInfo = "Info de moneda",
        currencyInfoHint = "Qué mostrar bajo cada código ISO.",
        infoNothing = "Nada", infoCountry = "País",
        infoCurrencyName = "Nombre de la moneda",
        infoCountryAndName = "Ambos: país y nombre de la moneda",
        about = "Acerca de",
        aboutDescription = "Conversor de divisas gratuito y de código abierto. Sin anuncios ni rastreadores.",
        back = "Atrás"
    )

    private val french = AppStrings(
        lastRateUpdate = "Dernière mise à jour : %s", notYet = "pas encore",
        agoSeconds = "il y a %ds", agoMinutes = "il y a %dmin", agoHours = "il y a %dh", agoDays = "il y a %dj",
        refreshLiveRates = "Actualiser les taux", settings = "Paramètres",
        quickSet = "Valeurs rapides", baseCurrency = "Devise de base",
        loadingRate = "Chargement du taux...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Échec de l'actualisation : %s",
        refreshFailedSaved = "Échec de l'actualisation : %s — affichage des derniers taux enregistrés",
        connectionError = "Vérifiez la connexion Internet",
        hint = "Touchez pour définir la base • glissez pour réorganiser",
        addNewCurrency = "Ajoutez une devise ici",
        clearSearch = "Effacer la recherche", clearAmount = "Effacer le montant",
        removeCurrency = "Retirer %s", dragToReorder = "Glissez %s pour réorganiser",
        selected = "Sélectionnée", addCurrency = "Ajouter une devise",
        appearance = "Apparence", darkTheme = "Thème sombre", followingSystem = "Comme le système",
        fontSize = "Taille du texte", fontSizeHint = "Met à l'échelle tout le texte de l'app.",
        language = "Langue", currencyInfo = "Infos devise",
        currencyInfoHint = "À afficher sous chaque code ISO.",
        infoNothing = "Rien", infoCountry = "Pays",
        infoCurrencyName = "Nom de la devise",
        infoCountryAndName = "Les deux : pays et nom de la devise",
        about = "À propos",
        aboutDescription = "Convertisseur de devises gratuit et open source. Sans pub ni traqueurs.",
        back = "Retour"
    )

    private val german = AppStrings(
        lastRateUpdate = "Letzte Kursaktualisierung: %s", notYet = "noch nicht",
        agoSeconds = "vor %ds", agoMinutes = "vor %dmin", agoHours = "vor %dh", agoDays = "vor %dd",
        refreshLiveRates = "Kurse aktualisieren", settings = "Einstellungen",
        quickSet = "Schnellwerte", baseCurrency = "Basiswährung",
        loadingRate = "Kurs wird geladen...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Aktualisierung fehlgeschlagen: %s",
        refreshFailedSaved = "Aktualisierung fehlgeschlagen: %s — zeige zuletzt gespeicherte Kurse",
        connectionError = "Internetverbindung prüfen",
        hint = "Tippen: Basis setzen • Ziehen: sortieren",
        addNewCurrency = "Neue Währung hier hinzufügen",
                clearSearch = "Suche löschen", clearAmount = "Betrag löschen",
        removeCurrency = "%s entfernen", dragToReorder = "%s ziehen zum Sortieren",
        selected = "Ausgewählt", addCurrency = "Währung hinzufügen",
        appearance = "Darstellung", darkTheme = "Dunkles Design", followingSystem = "Wie System",
        fontSize = "Schriftgröße", fontSizeHint = "Skaliert den gesamten Text der App.",
        language = "Sprache", currencyInfo = "Währungsinfos",
        currencyInfoHint = "Was unter jedem ISO-Code steht.",
        infoNothing = "Nichts", infoCountry = "Land",
        infoCurrencyName = "Währungsname",
        infoCountryAndName = "Beides: Land und Währungsname",
        about = "Über",
        aboutDescription = "Kostenloser Open-Source-Währungsrechner. Keine Werbung, keine Tracker.",
        back = "Zurück"
    )

    private val italian = AppStrings(
        lastRateUpdate = "Ultimo aggiornamento tassi: %s", notYet = "non ancora",
        agoSeconds = "%ds fa", agoMinutes = "%dmin fa", agoHours = "%dh fa", agoDays = "%dg fa",
        refreshLiveRates = "Aggiorna tassi", settings = "Impostazioni",
        quickSet = "Valori rapidi", baseCurrency = "Valuta base",
        loadingRate = "Caricamento tasso...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Aggiornamento non riuscito: %s",
        refreshFailedSaved = "Aggiornamento non riuscito: %s — mostro gli ultimi tassi salvati",
        connectionError = "Controlla la connessione internet",
        hint = "Tocca per impostare la base • trascina per riordinare",
        addNewCurrency = "Aggiungi una valuta qui",
        clearSearch = "Cancella ricerca", clearAmount = "Cancella importo",
        removeCurrency = "Rimuovi %s", dragToReorder = "Trascina %s per riordinare",
        selected = "Selezionata", addCurrency = "Aggiungi valuta",
        appearance = "Aspetto", darkTheme = "Tema scuro", followingSystem = "Come il sistema",
        fontSize = "Dimensione testo", fontSizeHint = "Ridimensiona tutto il testo dell'app.",
        language = "Lingua", currencyInfo = "Info valuta",
        currencyInfoHint = "Cosa mostrare sotto ogni codice ISO.",
        infoNothing = "Nulla", infoCountry = "Paese",
        infoCurrencyName = "Nome della valuta",
        infoCountryAndName = "Entrambi: paese e nome della valuta",
        about = "Informazioni",
        aboutDescription = "Convertitore di valuta gratuito e open source. Niente pubblicità né tracker.",
        back = "Indietro"
    )

    private val portuguese = AppStrings(
        lastRateUpdate = "Última atualização das taxas: %s", notYet = "ainda não",
        agoSeconds = "há %ds", agoMinutes = "há %dmin", agoHours = "há %dh", agoDays = "há %dd",
        refreshLiveRates = "Atualizar taxas", settings = "Configurações",
        quickSet = "Valores rápidos", baseCurrency = "Moeda base",
        loadingRate = "Carregando taxa...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Falha na atualização: %s",
        refreshFailedSaved = "Falha na atualização: %s — exibindo as últimas taxas salvas",
        connectionError = "Verifique a conexão com a internet",
        hint = "Toque para definir a base • arraste para reordenar",
        addNewCurrency = "Adicione uma moeda aqui",
        clearSearch = "Limpar pesquisa", clearAmount = "Limpar valor",
        removeCurrency = "Remover %s", dragToReorder = "Arraste %s para reordenar",
        selected = "Selecionada", addCurrency = "Adicionar moeda",
        appearance = "Aparência", darkTheme = "Tema escuro", followingSystem = "Seguir o sistema",
        fontSize = "Tamanho da fonte", fontSizeHint = "Ajusta todo o texto do app.",
        language = "Idioma", currencyInfo = "Info da moeda",
        currencyInfoHint = "O que mostrar sob cada código ISO.",
        infoNothing = "Nada", infoCountry = "País",
        infoCurrencyName = "Nome da moeda",
        infoCountryAndName = "Ambos: país e nome da moeda",
        about = "Sobre",
        aboutDescription = "Conversor de moedas gratuito e de código aberto. Sem anúncios nem rastreadores.",
        back = "Voltar"
    )

    private val dutch = AppStrings(
        lastRateUpdate = "Laatste koersupdate: %s", notYet = "nog niet",
        agoSeconds = "%ds geleden", agoMinutes = "%dmin geleden", agoHours = "%dh geleden", agoDays = "%dd geleden",
        refreshLiveRates = "Koersen vernieuwen", settings = "Instellingen",
        quickSet = "Snelwaarden", baseCurrency = "Basisvaluta",
        loadingRate = "Koers laden...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Vernieuwen mislukt: %s",
        refreshFailedSaved = "Vernieuwen mislukt: %s — laatst opgeslagen koersen worden getoond",
        connectionError = "Controleer je internetverbinding",
        hint = "Tik om basis te kiezen • sleep om te sorteren",
        addNewCurrency = "Nieuwe valuta hier toevoegen",
        clearSearch = "Zoekopdracht wissen", clearAmount = "Bedrag wissen",
        removeCurrency = "%s verwijderen", dragToReorder = "Sleep %s om te sorteren",
        selected = "Geselecteerd", addCurrency = "Valuta toevoegen",
        appearance = "Weergave", darkTheme = "Donker thema", followingSystem = "Zoals systeem",
        fontSize = "Lettergrootte", fontSizeHint = "Schaalt alle tekst in de app.",
        language = "Taal", currencyInfo = "Valutainfo",
        currencyInfoHint = "Wat onder elke ISO-code staat.",
        infoNothing = "Niets", infoCountry = "Land",
        infoCurrencyName = "Valutanaam",
        infoCountryAndName = "Beide: land en valutanaam",
        about = "Over",
        aboutDescription = "Gratis opensource-valutacalculator. Geen advertenties, geen trackers.",
        back = "Terug"
    )

    private val polish = AppStrings(
        lastRateUpdate = "Ostatnia aktualizacja kursów: %s", notYet = "jeszcze nie",
        agoSeconds = "%ds temu", agoMinutes = "%dmin temu", agoHours = "%dh temu", agoDays = "%dd temu",
        refreshLiveRates = "Odśwież kursy", settings = "Ustawienia",
        quickSet = "Szybkie kwoty", baseCurrency = "Waluta bazowa",
        loadingRate = "Ładowanie kursu...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Nie udało się odświeżyć: %s",
        refreshFailedSaved = "Nie udało się odświeżyć: %s — pokazuję ostatnie zapisane kursy",
        connectionError = "Sprawdź połączenie z internetem",
        hint = "Dotknij, aby ustawić bazę • przeciągnij, aby zmienić kolejność",
        addNewCurrency = "Dodaj nową walutę tutaj",
        clearSearch = "Wyczyść wyszukiwanie", clearAmount = "Wyczyść kwotę",
        removeCurrency = "Usuń %s", dragToReorder = "Przeciągnij %s, aby zmienić kolejność",
        selected = "Wybrana", addCurrency = "Dodaj walutę",
        appearance = "Wygląd", darkTheme = "Ciemny motyw", followingSystem = "Jak w systemie",
        fontSize = "Rozmiar czcionki", fontSizeHint = "Skaluje cały tekst w aplikacji.",
        language = "Język", currencyInfo = "Informacje o walucie",
        currencyInfoHint = "Co pokazywać pod kodem ISO.",
        infoNothing = "Nic", infoCountry = "Kraj",
        infoCurrencyName = "Nazwa waluty",
        infoCountryAndName = "Oba: kraj i nazwa waluty",
        about = "O aplikacji",
        aboutDescription = "Darmowy konwerter walut o otwartym kodzie. Bez reklam i trackerów.",
        back = "Wstecz"
    )

    private val russian = AppStrings(
        lastRateUpdate = "Последнее обновление курсов: %s", notYet = "ещё нет",
        agoSeconds = "%d с назад", agoMinutes = "%d мин назад", agoHours = "%d ч назад", agoDays = "%d дн назад",
        refreshLiveRates = "Обновить курсы", settings = "Настройки",
        quickSet = "Быстрый набор", baseCurrency = "Базовая валюта",
        loadingRate = "Загрузка курса...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Ошибка обновления: %s",
        refreshFailedSaved = "Ошибка обновления: %s — показаны последние сохранённые курсы",
        connectionError = "Проверьте подключение к интернету",
        hint = "Нажмите, чтобы выбрать базу • перетащите для порядка",
        addNewCurrency = "Добавьте валюту здесь",
        clearSearch = "Очистить поиск", clearAmount = "Очистить сумму",
        removeCurrency = "Удалить %s", dragToReorder = "Перетащите %s для изменения порядка",
        selected = "Выбрана", addCurrency = "Добавить валюту",
        appearance = "Оформление", darkTheme = "Тёмная тема", followingSystem = "Как в системе",
        fontSize = "Размер текста", fontSizeHint = "Масштабирует весь текст приложения.",
        language = "Язык", currencyInfo = "Информация о валюте",
        currencyInfoHint = "Что показывать под кодом ISO.",
        infoNothing = "Ничего", infoCountry = "Страна",
        infoCurrencyName = "Название валюты",
        infoCountryAndName = "Оба: страна и название валюты",
        about = "О приложении",
        aboutDescription = "Бесплатный конвертер валют с открытым кодом. Без рекламы и трекинга.",
        back = "Назад"
    )

    private val ukrainian = AppStrings(
        lastRateUpdate = "Останнє оновлення курсів: %s", notYet = "ще немає",
        agoSeconds = "%d с тому", agoMinutes = "%d хв тому", agoHours = "%d год тому", agoDays = "%d дн тому",
        refreshLiveRates = "Оновити курси", settings = "Налаштування",
        quickSet = "Швидкий набір", baseCurrency = "Базова валюта",
        loadingRate = "Завантаження курсу...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Помилка оновлення: %s",
        refreshFailedSaved = "Помилка оновлення: %s — показані останні збережені курси",
        connectionError = "Перевірте підключення до інтернету",
        hint = "Торкніться, щоб обрати базу • перетягніть для порядку",
        addNewCurrency = "Додайте валюту тут",
        clearSearch = "Очистити пошук", clearAmount = "Очистити суму",
        removeCurrency = "Видалити %s", dragToReorder = "Перетягніть %s для зміни порядку",
        selected = "Обрана", addCurrency = "Додати валюту",
        appearance = "Оформлення", darkTheme = "Темна тема", followingSystem = "Як у системі",
        fontSize = "Розмір тексту", fontSizeHint = "Масштабує весь текст застосунку.",
        language = "Мова", currencyInfo = "Інформація про валюту",
        currencyInfoHint = "Що показувати під кодом ISO.",
        infoNothing = "Нічого", infoCountry = "Країна",
        infoCurrencyName = "Назва валюти",
        infoCountryAndName = "Обидва: країна й назва валюти",
        about = "Про застосунок",
        aboutDescription = "Безкоштовний конвертер валют із відкритим кодом. Без реклами й трекерів.",
        back = "Назад"
    )

    private val turkish = AppStrings(
        lastRateUpdate = "Son kur güncellemesi: %s", notYet = "henüz değil",
        agoSeconds = "%d sn önce", agoMinutes = "%d dk önce", agoHours = "%d sa önce", agoDays = "%d gün önce",
        refreshLiveRates = "Kurları yenile", settings = "Ayarlar",
        quickSet = "Hızlı değerler", baseCurrency = "Temel para birimi",
        loadingRate = "Kur yükleniyor...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Yenileme başarısız: %s",
        refreshFailedSaved = "Yenileme başarısız: %s — son kayıtlı kurlar gösteriliyor",
        connectionError = "İnternet bağlantınızı kontrol edin",
        hint = "Temeli seçmek için dokunun • sıralamak için sürükleyin",
        addNewCurrency = "Yeni para birimini buraya ekleyin",
        clearSearch = "Aramayı temizle", clearAmount = "Tutarı temizle",
        removeCurrency = "%s kaldır", dragToReorder = "Sıralamak için %s sürükleyin",
        selected = "Seçildi", addCurrency = "Para birimi ekle",
        appearance = "Görünüm", darkTheme = "Koyu tema", followingSystem = "Sistemle aynı",
        fontSize = "Yazı boyutu", fontSizeHint = "Uygulamadaki tüm metni ölçekler.",
        language = "Dil", currencyInfo = "Para birimi bilgisi",
        currencyInfoHint = "Her ISO kodunun altında ne gösterilsin.",
        infoNothing = "Hiçbiri", infoCountry = "Ülke",
        infoCurrencyName = "Para birimi adı",
        infoCountryAndName = "İkisi de: ülke ve para birimi adı",
        about = "Hakkında",
        aboutDescription = "Ücretsiz, açık kaynaklı döviz çevirici. Reklam ve izleyici yok.",
        back = "Geri"
    )

    private val arabic = AppStrings(
        lastRateUpdate = "آخر تحديث للأسعار: %s", notYet = "ليس بعد",
        agoSeconds = "منذ %d ث", agoMinutes = "منذ %d د", agoHours = "منذ %d س", agoDays = "منذ %d ي",
        refreshLiveRates = "تحديث الأسعار", settings = "الإعدادات",
        quickSet = "قيم سريعة", baseCurrency = "العملة الأساسية",
        loadingRate = "جارٍ تحميل السعر...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "فشل التحديث: %s",
        refreshFailedSaved = "فشل التحديث: %s — يتم عرض آخر الأسعار المحفوظة",
        connectionError = "تحقق من اتصال الإنترنت",
        hint = "اضغط لتعيين الأساس • اسحب لإعادة الترتيب",
        addNewCurrency = "أضف عملة جديدة هنا",
        clearSearch = "مسح البحث", clearAmount = "مسح المبلغ",
        removeCurrency = "إزالة %s", dragToReorder = "اسحب %s لإعادة الترتيب",
        selected = "محددة", addCurrency = "إضافة عملة",
        appearance = "المظهر", darkTheme = "الوضع الداكن", followingSystem = "حسب النظام",
        fontSize = "حجم الخط", fontSizeHint = "يغيّر حجم كل النصوص في التطبيق.",
        language = "اللغة", currencyInfo = "معلومات العملة",
        currencyInfoHint = "ما يُعرض تحت رمز ISO.",
        infoNothing = "لا شيء", infoCountry = "الدولة",
        infoCurrencyName = "اسم العملة",
        infoCountryAndName = "كلاهما: الدولة واسم العملة",
        about = "حول",
        aboutDescription = "محوّل عملات مجاني ومفتوح المصدر. بلا إعلانات ولا تتبّع.",
        back = "رجوع"
    )

    private val hindi = AppStrings(
        lastRateUpdate = "अंतिम दर अपडेट: %s", notYet = "अभी नहीं",
        agoSeconds = "%d सेकंड पहले", agoMinutes = "%d मिनट पहले", agoHours = "%d घंटे पहले", agoDays = "%d दिन पहले",
        refreshLiveRates = "दरें रीफ़्रेश करें", settings = "सेटिंग्स",
        quickSet = "त्वरित मान", baseCurrency = "आधार मुद्रा",
        loadingRate = "दर लोड हो रही है...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "रीफ़्रेश विफल: %s",
        refreshFailedSaved = "रीफ़्रेश विफल: %s — अंतिम सहेजी गई दरें दिखाई जा रही हैं",
        connectionError = "इंटरनेट कनेक्शन जांचें",
        hint = "आधार चुनने के लिए टैप करें • क्रम बदलने के लिए खींचें",
        addNewCurrency = "नई मुद्रा यहां जोड़ें",
        clearSearch = "खोज साफ़ करें", clearAmount = "राशि साफ़ करें",
        removeCurrency = "%s हटाएं", dragToReorder = "क्रम बदलने के लिए %s खींचें",
        selected = "चयनित", addCurrency = "मुद्रा जोड़ें",
        appearance = "दिखावट", darkTheme = "डार्क थीम", followingSystem = "सिस्टम के अनुसार",
        fontSize = "फ़ॉन्ट आकार", fontSizeHint = "ऐप के सभी टेक्स्ट का आकार बदलता है।",
        language = "भाषा", currencyInfo = "मुद्रा जानकारी",
        currencyInfoHint = "हर ISO कोड के नीचे क्या दिखाएं।",
        infoNothing = "कुछ नहीं", infoCountry = "देश",
        infoCurrencyName = "मुद्रा का नाम",
        infoCountryAndName = "दोनों: देश और मुद्रा का नाम",
        about = "ऐप के बारे में",
        aboutDescription = "मुफ़्त, ओपन-सोर्स मुद्रा कनवर्टर। कोई विज्ञापन या ट्रैकर नहीं।",
        back = "वापस"
    )

    private val chinese = AppStrings(
        lastRateUpdate = "上次汇率更新：%s", notYet = "尚未更新",
        agoSeconds = "%d 秒前", agoMinutes = "%d 分钟前", agoHours = "%d 小时前", agoDays = "%d 天前",
        refreshLiveRates = "刷新汇率", settings = "设置",
        quickSet = "快捷金额", baseCurrency = "基准货币",
        loadingRate = "正在加载汇率...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "刷新失败：%s",
        refreshFailedSaved = "刷新失败：%s — 正在显示上次保存的汇率",
        connectionError = "请检查网络连接",
        hint = "点按设为基准 • 拖动重新排序",
        addNewCurrency = "在此添加新货币",
        clearSearch = "清除搜索", clearAmount = "清除金额",
        removeCurrency = "移除 %s", dragToReorder = "拖动 %s 重新排序",
        selected = "已选中", addCurrency = "添加货币",
        appearance = "外观", darkTheme = "深色主题", followingSystem = "跟随系统",
        fontSize = "字体大小", fontSizeHint = "缩放应用内所有文字。",
        language = "语言", currencyInfo = "货币信息",
        currencyInfoHint = "在每个 ISO 代码下显示什么。",
        infoNothing = "不显示", infoCountry = "国家",
        infoCurrencyName = "货币名称",
        infoCountryAndName = "两者：国家和货币名称",
        about = "关于",
        aboutDescription = "免费开源的货币转换器。无广告，无跟踪。",
        back = "返回"
    )

    private val japanese = AppStrings(
        lastRateUpdate = "最終レート更新：%s", notYet = "まだありません",
        agoSeconds = "%d 秒前", agoMinutes = "%d 分前", agoHours = "%d 時間前", agoDays = "%d 日前",
        refreshLiveRates = "レートを更新", settings = "設定",
        quickSet = "クイック設定", baseCurrency = "基準通貨",
        loadingRate = "レートを読み込み中...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "更新に失敗しました：%s",
        refreshFailedSaved = "更新に失敗しました：%s — 最後に保存したレートを表示中",
        connectionError = "インターネット接続を確認してください",
        hint = "タップで基準を設定 • ドラッグで並べ替え",
        addNewCurrency = "ここに通貨を追加",
        clearSearch = "検索をクリア", clearAmount = "金額をクリア",
        removeCurrency = "%s を削除", dragToReorder = "%s をドラッグして並べ替え",
        selected = "選択済み", addCurrency = "通貨を追加",
        appearance = "外観", darkTheme = "ダークテーマ", followingSystem = "システムに従う",
        fontSize = "文字サイズ", fontSizeHint = "アプリ全体の文字を拡大・縮小します。",
        language = "言語", currencyInfo = "通貨情報",
        currencyInfoHint = "ISO コードの下に表示する内容。",
        infoNothing = "なし", infoCountry = "国名",
        infoCurrencyName = "通貨名",
        infoCountryAndName = "両方：国名と通貨名",
        about = "このアプリについて",
        aboutDescription = "無料のオープンソース通貨コンバーター。広告・トラッカーなし。",
        back = "戻る"
    )

    private val korean = AppStrings(
        lastRateUpdate = "마지막 환율 업데이트: %s", notYet = "아직 없음",
        agoSeconds = "%d초 전", agoMinutes = "%d분 전", agoHours = "%d시간 전", agoDays = "%d일 전",
        refreshLiveRates = "환율 새로고침", settings = "설정",
        quickSet = "빠른 금액", baseCurrency = "기준 통화",
        loadingRate = "환율 불러오는 중...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "새로고침 실패: %s",
        refreshFailedSaved = "새로고침 실패: %s — 마지막으로 저장된 환율 표시 중",
        connectionError = "인터넷 연결을 확인하세요",
        hint = "탭하여 기준 설정 • 드래그하여 순서 변경",
        addNewCurrency = "여기에 새 통화 추가",
        clearSearch = "검색 지우기", clearAmount = "금액 지우기",
        removeCurrency = "%s 제거", dragToReorder = "순서를 바꾸려면 %s 드래그",
        selected = "선택됨", addCurrency = "통화 추가",
        appearance = "화면", darkTheme = "다크 테마", followingSystem = "시스템 설정 따르기",
        fontSize = "글자 크기", fontSizeHint = "앱의 모든 텍스트 크기를 조정합니다.",
        language = "언어", currencyInfo = "통화 정보",
        currencyInfoHint = "각 ISO 코드 아래에 표시할 내용.",
        infoNothing = "없음", infoCountry = "국가",
        infoCurrencyName = "통화 이름",
        infoCountryAndName = "둘 다: 국가 및 통화 이름",
        about = "정보",
        aboutDescription = "무료 오픈 소스 통화 변환기. 광고와 추적 없음.",
        back = "뒤로"
    )

    private val indonesian = AppStrings(
        lastRateUpdate = "Pembaruan kurs terakhir: %s", notYet = "belum",
        agoSeconds = "%d dtk lalu", agoMinutes = "%d mnt lalu", agoHours = "%d jam lalu", agoDays = "%d hari lalu",
        refreshLiveRates = "Segarkan kurs", settings = "Pengaturan",
        quickSet = "Nilai cepat", baseCurrency = "Mata uang dasar",
        loadingRate = "Memuat kurs...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Gagal menyegarkan: %s",
        refreshFailedSaved = "Gagal menyegarkan: %s — menampilkan kurs terakhir yang tersimpan",
        connectionError = "Periksa koneksi internet",
        hint = "Ketuk untuk memilih dasar • seret untuk mengurutkan",
        addNewCurrency = "Tambahkan mata uang baru di sini",
        clearSearch = "Hapus pencarian", clearAmount = "Hapus jumlah",
        removeCurrency = "Hapus %s", dragToReorder = "Seret %s untuk mengubah urutan",
        selected = "Dipilih", addCurrency = "Tambah mata uang",
        appearance = "Tampilan", darkTheme = "Tema gelap", followingSystem = "Ikuti sistem",
        fontSize = "Ukuran huruf", fontSizeHint = "Mengubah skala semua teks di aplikasi.",
        language = "Bahasa", currencyInfo = "Info mata uang",
        currencyInfoHint = "Apa yang ditampilkan di bawah kode ISO.",
        infoNothing = "Tidak ada", infoCountry = "Negara",
        infoCurrencyName = "Nama mata uang",
        infoCountryAndName = "Keduanya: negara dan nama mata uang",
        about = "Tentang",
        aboutDescription = "Konverter mata uang gratis dan sumber terbuka. Tanpa iklan dan pelacak.",
        back = "Kembali"
    )

    private val vietnamese = AppStrings(
        lastRateUpdate = "Cập nhật tỷ giá lần cuối: %s", notYet = "chưa có",
        agoSeconds = "%d giây trước", agoMinutes = "%d phút trước", agoHours = "%d giờ trước", agoDays = "%d ngày trước",
        refreshLiveRates = "Làm mới tỷ giá", settings = "Cài đặt",
        quickSet = "Giá trị nhanh", baseCurrency = "Tiền tệ cơ sở",
        loadingRate = "Đang tải tỷ giá...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Làm mới thất bại: %s",
        refreshFailedSaved = "Làm mới thất bại: %s — đang hiển thị tỷ giá đã lưu gần nhất",
        connectionError = "Kiểm tra kết nối internet",
        hint = "Chạm để đặt cơ sở • kéo để sắp xếp lại",
        addNewCurrency = "Thêm tiền tệ mới tại đây",
        clearSearch = "Xóa tìm kiếm", clearAmount = "Xóa số tiền",
        removeCurrency = "Xóa %s", dragToReorder = "Kéo %s để sắp xếp lại",
        selected = "Đã chọn", addCurrency = "Thêm tiền tệ",
        appearance = "Giao diện", darkTheme = "Chủ đề tối", followingSystem = "Theo hệ thống",
        fontSize = "Cỡ chữ", fontSizeHint = "Điều chỉnh toàn bộ chữ trong ứng dụng.",
        language = "Ngôn ngữ", currencyInfo = "Thông tin tiền tệ",
        currencyInfoHint = "Hiển thị gì dưới mỗi mã ISO.",
        infoNothing = "Không có", infoCountry = "Quốc gia",
        infoCurrencyName = "Tên tiền tệ",
        infoCountryAndName = "Cả hai: quốc gia và tên tiền tệ",
        about = "Giới thiệu",
        aboutDescription = "Trình chuyển đổi tiền tệ miễn phí, mã nguồn mở. Không quảng cáo, không theo dõi.",
        back = "Quay lại"
    )

    private val thai = AppStrings(
        lastRateUpdate = "อัปเดตอัตราล่าสุด: %s", notYet = "ยังไม่มี",
        agoSeconds = "%d วินาทีที่แล้ว", agoMinutes = "%d นาทีที่แล้ว", agoHours = "%d ชั่วโมงที่แล้ว", agoDays = "%d วันที่แล้ว",
        refreshLiveRates = "รีเฟรชอัตรา", settings = "การตั้งค่า",
        quickSet = "ค่าเร็ว", baseCurrency = "สกุลเงินหลัก",
        loadingRate = "กำลังโหลดอัตรา...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "รีเฟรชไม่สำเร็จ: %s",
        refreshFailedSaved = "รีเฟรชไม่สำเร็จ: %s — กำลังแสดงอัตราที่บันทึกไว้ล่าสุด",
        connectionError = "ตรวจสอบการเชื่อมต่ออินเทอร์เน็ต",
        hint = "แตะเพื่อตั้งเป็นหลัก • ลากเพื่อจัดลำดับ",
        addNewCurrency = "เพิ่มสกุลเงินใหม่ที่นี่",
        clearSearch = "ล้างการค้นหา", clearAmount = "ล้างจำนวนเงิน",
        removeCurrency = "ลบ %s", dragToReorder = "ลาก %s เพื่อจัดลำดับ",
        selected = "เลือกแล้ว", addCurrency = "เพิ่มสกุลเงิน",
        appearance = "รูปลักษณ์", darkTheme = "ธีมมืด", followingSystem = "ตามระบบ",
        fontSize = "ขนาดตัวอักษร", fontSizeHint = "ปรับขนาดข้อความทั้งหมดในแอป",
        language = "ภาษา", currencyInfo = "ข้อมูลสกุลเงิน",
        currencyInfoHint = "สิ่งที่แสดงใต้รหัส ISO",
        infoNothing = "ไม่แสดง", infoCountry = "ประเทศ",
        infoCurrencyName = "ชื่อสกุลเงิน",
        infoCountryAndName = "ทั้งสอง: ประเทศและชื่อสกุลเงิน",
        about = "เกี่ยวกับ",
        aboutDescription = "ตัวแปลงสกุลเงินฟรีและโอเพนซอร์ส ไม่มีโฆษณา ไม่มีตัวติดตาม",
        back = "ย้อนกลับ"
    )

    private val swedish = AppStrings(
        lastRateUpdate = "Senaste kursuppdatering: %s", notYet = "inte än",
        agoSeconds = "för %ds sedan", agoMinutes = "för %dmin sedan", agoHours = "för %dh sedan", agoDays = "för %dd sedan",
            refreshLiveRates = "Uppdatera kurser", settings = "Inställningar",
        quickSet = "Snabbvärden", baseCurrency = "Basvaluta",
        loadingRate = "Laddar kurs...", unitRate = "1 %1\$s = %2\$s %3\$s",
        refreshFailed = "Uppdatering misslyckades: %s",
        refreshFailedSaved = "Uppdatering misslyckades: %s — visar senast sparade kurser",
        connectionError = "Kontrollera internetanslutningen",
        hint = "Tryck för att välja bas • dra för att sortera",
        addNewCurrency = "Lägg till ny valuta här",
        clearSearch = "Rensa sökning", clearAmount = "Rensa belopp",
        removeCurrency = "Ta bort %s", dragToReorder = "Dra %s för att sortera",
        selected = "Vald", addCurrency = "Lägg till valuta",
        appearance = "Utseende", darkTheme = "Mörkt tema", followingSystem = "Följ systemet",
        fontSize = "Textstorlek", fontSizeHint = "Skalar all text i appen.",
        language = "Språk", currencyInfo = "Valutainfo",
        currencyInfoHint = "Vad som visas under varje ISO-kod.",
        infoNothing = "Inget", infoCountry = "Land",
        infoCurrencyName = "Valutans namn",
        infoCountryAndName = "Båda: land och valutans namn",
        about = "Om",
        aboutDescription = "Gratis valutaomvandlare med öppen källkod. Inga annonser, inga spårare.",
        back = "Tillbaka"
    )
}

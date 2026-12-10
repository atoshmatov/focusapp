package uz.toshmatov.focus.core.localization

/**
 * Texts of the iOS Screen Time part of the "Himoya" screen. Kept out of [FocusStrings] on purpose: that data class
 * sits at the JVM limit of 255 constructor arguments.
 */
data class IosBlockingStrings(
    val permissionTitle: String,
    val permissionDesc: String,
    val deniedTitle: String,
    val deniedDesc: String,
    val permissionButton: String,
    val retryButton: String,
    val pickerTitle: String,
    val pickerDesc: String,
    val pickerButton: String,
    val pickerChangeButton: String,
    val nothingSelected: String,
    val appsLabel: String,
    val categoriesLabel: String
) {
    fun selectionSummary(apps: Int, categories: Int): String =
        if (apps == 0 && categories == 0) nothingSelected else "$apps $appsLabel · $categories $categoriesLabel"

    fun toNewAlphabet() = IosBlockingStrings(
        permissionTitle.toNewUzbekAlphabet(), permissionDesc.toNewUzbekAlphabet(),
        deniedTitle.toNewUzbekAlphabet(), deniedDesc.toNewUzbekAlphabet(),
        permissionButton.toNewUzbekAlphabet(), retryButton.toNewUzbekAlphabet(),
        pickerTitle.toNewUzbekAlphabet(), pickerDesc.toNewUzbekAlphabet(),
        pickerButton.toNewUzbekAlphabet(), pickerChangeButton.toNewUzbekAlphabet(),
        nothingSelected.toNewUzbekAlphabet(), appsLabel.toNewUzbekAlphabet(), categoriesLabel.toNewUzbekAlphabet()
    )
}

private val UzbekIosBlockingStrings = IosBlockingStrings(
    permissionTitle = "Screen Time ruxsati kerak",
    permissionDesc = "Fokus vaqtida ilovalarni bloklash uchun iOS Screen Time (Ekran vaqti) ruxsatini bering. " +
        "Ilova qaysi ilovalarni tanlaganingizni koʻrmaydi — buni faqat iOS biladi.",
    deniedTitle = "Screen Time ruxsati berilmadi",
    deniedDesc = "Ruxsat rad etildi yoki bu qurilmada/ilova versiyasida Screen Time mavjud emas. " +
        "Sozlamalar → Ekran vaqti boʻlimini tekshirib, qayta urinib koʻring.",
    permissionButton = "Ruxsat berish",
    retryButton = "Qayta urinish",
    pickerTitle = "Bloklanadigan ilovalar",
    pickerDesc = "Ilovalar va kategoriyalar iOS tizim oynasida tanlanadi. Fokus sessiyasi davomida ular qulflanadi.",
    pickerButton = "Ilovalarni tanlash",
    pickerChangeButton = "Tanlovni oʻzgartirish",
    nothingSelected = "Hali hech narsa tanlanmagan",
    appsLabel = "ta ilova",
    categoriesLabel = "ta kategoriya"
)

private val RussianIosBlockingStrings = IosBlockingStrings(
    permissionTitle = "Нужен доступ к Экранному времени",
    permissionDesc = "Чтобы блокировать приложения во время фокуса, разрешите доступ к Экранному времени iOS. " +
        "Приложение не видит, что вы выбрали, — это знает только iOS.",
    deniedTitle = "Доступ к Экранному времени не получен",
    deniedDesc = "Доступ отклонён или Экранное время недоступно на этом устройстве/в этой сборке. " +
        "Проверьте Настройки → Экранное время и попробуйте снова.",
    permissionButton = "Разрешить",
    retryButton = "Повторить",
    pickerTitle = "Блокируемые приложения",
    pickerDesc = "Приложения и категории выбираются в системном окне iOS. Во время фокус-сессии они будут закрыты.",
    pickerButton = "Выбрать приложения",
    pickerChangeButton = "Изменить выбор",
    nothingSelected = "Пока ничего не выбрано",
    appsLabel = "прилож.",
    categoriesLabel = "категор."
)

private val EnglishIosBlockingStrings = IosBlockingStrings(
    permissionTitle = "Screen Time access needed",
    permissionDesc = "To block apps during focus, allow iOS Screen Time access. " +
        "The app never sees which apps you pick — only iOS knows.",
    deniedTitle = "Screen Time access not granted",
    deniedDesc = "Access was declined, or Screen Time is not available on this device or build. " +
        "Check Settings → Screen Time and try again.",
    permissionButton = "Allow access",
    retryButton = "Try again",
    pickerTitle = "Apps to block",
    pickerDesc = "Apps and categories are chosen in the iOS system picker. They are locked during a focus session.",
    pickerButton = "Choose apps",
    pickerChangeButton = "Change selection",
    nothingSelected = "Nothing selected yet",
    appsLabel = "apps",
    categoriesLabel = "categories"
)

fun getIosBlockingStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): IosBlockingStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekIosBlockingStrings.toNewAlphabet() else UzbekIosBlockingStrings
        AppLanguage.RU -> RussianIosBlockingStrings
        AppLanguage.EN -> EnglishIosBlockingStrings
    }

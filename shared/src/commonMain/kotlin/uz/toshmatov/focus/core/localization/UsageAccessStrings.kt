package uz.toshmatov.focus.core.localization

/**
 * Prominent in-app disclosure shown before the Android "Usage access" settings screen opens (Google Play User Data
 * policy). Kept out of [FocusStrings] on purpose: that data class sits at the JVM limit of 255 constructor arguments.
 */
data class UsageAccessStrings(
    val title: String,
    val body: String,
    val cancel: String,
    val proceed: String
) {
    fun toNewAlphabet() = UsageAccessStrings(
        title.toNewUzbekAlphabet(), body.toNewUzbekAlphabet(),
        cancel.toNewUzbekAlphabet(), proceed.toNewUzbekAlphabet()
    )
}

private val UzbekUsageAccessStrings = UsageAccessStrings(
    title = "Foydalanish maʻlumotlariga ruxsat",
    body = "Himoya funksiyasi fokus sessiyasi davomida ekranda qaysi ilova ochiqligini aniqlashi kerak, shunda " +
        "siz tanlagan chalgʻituvchi ilova ochilsa, sizga fokusga qaytishni eslatadi.\n\n" +
        "• Faqat ekrandagi hozirgi ilova nomi oʻqiladi.\n" +
        "• Maʻlumot qurilmangizda qoladi, saqlanmaydi va hech qayerga yuborilmaydi.\n" +
        "• Bu ixtiyoriy: ruxsatsiz ham ilovaning qolgan qismi ishlaydi, ruxsatni istalgan payt sozlamalardan bekor qilishingiz mumkin.\n\n" +
        "Davom etsangiz, tizimning «Foydalanish maʻlumotlari» sozlamasi ochiladi.",
    cancel = "Bekor qilish",
    proceed = "Davom etish"
)

private val RussianUsageAccessStrings = UsageAccessStrings(
    title = "Доступ к данным об использовании",
    body = "Защите нужно знать, какое приложение открыто на экране во время фокус-сессии, " +
        "чтобы напомнить вернуться к работе, если вы открыли выбранное отвлекающее приложение.\n\n" +
        "• Читается только имя приложения на экране в данный момент.\n" +
        "• Данные остаются на устройстве, не сохраняются и никуда не отправляются.\n" +
        "• Это необязательно: без разрешения остальное приложение работает, доступ можно отозвать в любой момент в настройках.\n\n" +
        "При продолжении откроется системная настройка «Доступ к данным об использовании».",
    cancel = "Отмена",
    proceed = "Продолжить"
)

private val EnglishUsageAccessStrings = UsageAccessStrings(
    title = "Usage access permission",
    body = "The protection feature needs to know which app is on screen during a focus session, so it can remind " +
        "you to return to focus when you open a distracting app you chose.\n\n" +
        "• Only the name of the app currently on screen is read.\n" +
        "• This stays on your device. It is not stored and is never sent anywhere.\n" +
        "• It is optional: the rest of the app works without it, and you can revoke access in system settings at any time.\n\n" +
        "If you continue, Android's “Usage access” settings will open.",
    cancel = "Cancel",
    proceed = "Continue"
)

fun getUsageAccessStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): UsageAccessStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekUsageAccessStrings.toNewAlphabet() else UzbekUsageAccessStrings
        AppLanguage.RU -> RussianUsageAccessStrings
        AppLanguage.EN -> EnglishUsageAccessStrings
    }

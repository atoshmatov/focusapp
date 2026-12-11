package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.localization.EnglishStrings
import uz.toshmatov.focus.core.localization.FocusStrings
import uz.toshmatov.focus.core.localization.RussianStrings
import uz.toshmatov.focus.core.localization.UzbekNewAlphabetStrings
import uz.toshmatov.focus.core.localization.toNewUzbekAlphabet
import uz.toshmatov.focus.domain.model.BuildingType

/**
 * Texts of the mahalla map. Kept out of [FocusStrings] on purpose: that data class sits exactly at the
 * JVM limit of 255 constructor arguments, so one more field breaks it.
 * Placeholders: {n}, {a}, {b}, {name}, {min}.
 */
data class MahallaStrings(
    val mapHint: String,
    val nextPlot: String,
    val mapDescription: String,
    val zoomIn: String,
    val zoomOut: String,
    // Construction plan (catalog sheet).
    val planButton: String,
    val planTitle: String,
    val planSubtitle: String,
    val buildingsSection: String,
    val buildingsHint: String,
    /** One line per [BuildingType], in enum order. */
    val buildingBlurbs: List<String>,
    val previewAction: String,
    val builtCount: String,
    val orderSection: String,
    val orderInBlock: String,
    val orderBlocks: String,
    val orderRules: List<String>,
    val decorSection: String,
    val decorHint: String,
    /** One per [DecorKind], in enum order. */
    val decorNames: List<String>,
    /** Where the part goes, one per [DecorKind]. */
    val decorBlurbs: List<String>,
    val ruleEveryBuildings: String,
    val ruleFullBlock: String,
    val ruleStreak: String,
    val unlocked: String,
    val lockedBuildings: String,
    val lockedStreak: String,
    val nextBuildings: String,
    val streakProgress: String,
    val previewBanner: String,
    val previewWhere: String,
    val close: String,
    val plannedPlot: String
) {
    fun blurb(type: BuildingType): String = buildingBlurbs[type.ordinal]
    fun decorName(kind: DecorKind): String = decorNames[kind.ordinal]
    fun decorBlurb(kind: DecorKind): String = decorBlurbs[kind.ordinal]

    /** Same texts through [f] (used for the new Uzbek alphabet). */
    fun mapAll(f: (String) -> String): MahallaStrings = MahallaStrings(
        mapHint = f(mapHint), nextPlot = f(nextPlot), mapDescription = f(mapDescription),
        zoomIn = f(zoomIn), zoomOut = f(zoomOut),
        planButton = f(planButton), planTitle = f(planTitle), planSubtitle = f(planSubtitle),
        buildingsSection = f(buildingsSection), buildingsHint = f(buildingsHint),
        buildingBlurbs = buildingBlurbs.map(f), previewAction = f(previewAction), builtCount = f(builtCount),
        orderSection = f(orderSection), orderInBlock = f(orderInBlock), orderBlocks = f(orderBlocks),
        orderRules = orderRules.map(f), decorSection = f(decorSection), decorHint = f(decorHint),
        decorNames = decorNames.map(f), decorBlurbs = decorBlurbs.map(f),
        ruleEveryBuildings = f(ruleEveryBuildings), ruleFullBlock = f(ruleFullBlock), ruleStreak = f(ruleStreak),
        unlocked = f(unlocked), lockedBuildings = f(lockedBuildings), lockedStreak = f(lockedStreak),
        nextBuildings = f(nextBuildings), streakProgress = f(streakProgress),
        previewBanner = f(previewBanner), previewWhere = f(previewWhere), close = f(close),
        plannedPlot = f(plannedPlot)
    )
}

private val UzbekMahallaStrings = MahallaStrings(
    mapHint = "Xaritani suring, binoni bosing",
    nextPlot = "Keyingi bino shu yerda quriladi",
    mapDescription = "Mahalla xaritasi",
    zoomIn = "Xaritani kattalashtirish",
    zoomOut = "Xaritani kichraytirish",
    planButton = "Qurilish rejasi",
    planTitle = "Qurilish rejasi",
    planSubtitle = "Xaritadagi 1, 2, 3 raqamlari keyingi binolar oʻrnini koʻrsatadi",
    buildingsSection = "Binolar",
    buildingsHint = "Bino turi fokus sessiyasi davomiyligiga bogʻliq",
    buildingBlurbs = listOf(
        "Qisqa fokus: kichik hovli uy",
        "Klassik pomodoro: choyxona",
        "Uzoqroq sessiya: bozor rastasi",
        "Bir soatgacha: anor bogʻi",
        "Chuqur fokus: gumbaz va minora"
    ),
    previewAction = "Koʻrish",
    builtCount = "Qurilgan: {n}",
    orderSection = "Joylashtirish tartibi",
    orderInBlock = "Joriy kvartal",
    orderBlocks = "Kvartallar",
    orderRules = listOf(
        "Har bir fokus sessiyasi keyingi boʻsh uchastkaga bino quradi.",
        "Kvartalda 4 ta uchastka bor, ular chapdagi raqamlar tartibida toʻladi.",
        "Kvartal toʻlsa, atrofi devor bilan oʻraladi va yonida yangi kvartal ochiladi (spiral boʻylab).",
        "Daraxtlar odat bajarilgan kunlari koʻcha chetiga ekiladi. Hech narsa oʻz joyidan siljimaydi."
    ),
    decorSection = "Bezaklar va qismlar",
    decorHint = "Mahalla oʻsgan sari oʻzi ochiladi",
    decorNames = listOf(
        "Chiroq ustuni", "Devor va panjara", "Quduq", "Oʻrindiq",
        "Koʻprikcha", "Hovuz", "Gulzor", "Chinor"
    ),
    decorBlurbs = listOf(
        "Kvartal burchaklarida, koʻcha chetida",
        "Uylar bilan daraxtlar orasida: paxsa, gʻisht yoki sopol panjara",
        "Kvartal hovlisining oʻrtasida",
        "Uylar orasidagi ichki yoʻlakda",
        "Ariq ustida, darvoza roʻparasida",
        "Guzarda, chorrahaning oʻrtasida",
        "Ichki yoʻlak boʻylab",
        "Guzardagi ulkan daraxt"
    ),
    ruleEveryBuildings = "Har {n}-binoda bittadan",
    ruleFullBlock = "Har kvartal toʻlganda (4 bino)",
    ruleStreak = "Har {n} kunlik odat seriyasi uchun",
    unlocked = "Ochilgan: {n}",
    lockedBuildings = "Ochiladi: {n}-bino",
    lockedStreak = "Ochiladi: {n} kun ketma-ket",
    nextBuildings = "Keyingisi: {n}-bino",
    streakProgress = "Seriya: {a}/{b} kun",
    previewBanner = "Namuna: {name}",
    previewWhere = "1-uchastkada shunday koʻrinadi · {min}",
    close = "Yopish",
    plannedPlot = "Rejadagi {n}-uchastka"
)

private val UzbekNewMahallaStrings = UzbekMahallaStrings.mapAll(String::toNewUzbekAlphabet)

private val RussianMahallaStrings = MahallaStrings(
    mapHint = "Двигайте карту, нажмите на здание",
    nextPlot = "Здесь появится следующее здание",
    mapDescription = "Карта махалли",
    zoomIn = "Увеличить карту",
    zoomOut = "Уменьшить карту",
    planButton = "План застройки",
    planTitle = "План застройки",
    planSubtitle = "Цифры 1, 2, 3 на карте показывают места следующих зданий",
    buildingsSection = "Здания",
    buildingsHint = "Тип здания зависит от длительности фокус-сессии",
    buildingBlurbs = listOf(
        "Короткий фокус: маленький дом с двором",
        "Классический помодоро: чайхана",
        "Сессия подольше: базарный ряд",
        "До часа: гранатовый сад",
        "Глубокий фокус: купол и минарет"
    ),
    previewAction = "Показать",
    builtCount = "Построено: {n}",
    orderSection = "Порядок застройки",
    orderInBlock = "Текущий квартал",
    orderBlocks = "Кварталы",
    orderRules = listOf(
        "Каждая фокус-сессия строит здание на следующем свободном участке.",
        "В квартале 4 участка, они заполняются в порядке цифр слева.",
        "Заполненный квартал обносится стеной, рядом открывается новый (по спирали).",
        "Деревья сажаются у дороги в дни выполненных привычек. Ничто не сдвигается."
    ),
    decorSection = "Украшения и детали",
    decorHint = "Открываются сами по мере роста махалли",
    decorNames = listOf(
        "Фонарь", "Стена и решётка", "Колодец", "Скамейка",
        "Мостик", "Хауз", "Клумба", "Чинара"
    ),
    decorBlurbs = listOf(
        "На углах квартала, у дороги",
        "Между домами и деревьями: глина, кирпич или керамическая решётка",
        "В центре двора квартала",
        "На внутренней дорожке между домами",
        "Над арыком, напротив ворот",
        "На гузаре, посреди перекрёстка",
        "Вдоль внутренней дорожки",
        "Большое дерево на гузаре"
    ),
    ruleEveryBuildings = "По одному на каждое {n}-е здание",
    ruleFullBlock = "Когда квартал заполнен (4 здания)",
    ruleStreak = "За каждую серию привычек в {n} дней",
    unlocked = "Открыто: {n}",
    lockedBuildings = "Откроется: {n}-е здание",
    lockedStreak = "Откроется: {n} дней подряд",
    nextBuildings = "Следующий: {n}-е здание",
    streakProgress = "Серия: {a}/{b} дн.",
    previewBanner = "Образец: {name}",
    previewWhere = "Так будет на участке 1 · {min}",
    close = "Закрыть",
    plannedPlot = "Запланированный участок {n}"
)

private val EnglishMahallaStrings = MahallaStrings(
    mapHint = "Drag the map, tap a building",
    nextPlot = "Your next building rises here",
    mapDescription = "Mahalla map",
    zoomIn = "Zoom in",
    zoomOut = "Zoom out",
    planButton = "Building plan",
    planTitle = "Building plan",
    planSubtitle = "Numbers 1, 2, 3 on the map mark where your next buildings go",
    buildingsSection = "Buildings",
    buildingsHint = "The building type depends on how long the focus session is",
    buildingBlurbs = listOf(
        "Short focus: a small courtyard house",
        "Classic pomodoro: a teahouse",
        "Longer session: a market row",
        "Up to an hour: a pomegranate garden",
        "Deep focus: a dome and minaret"
    ),
    previewAction = "Preview",
    builtCount = "Built: {n}",
    orderSection = "Building order",
    orderInBlock = "Current block",
    orderBlocks = "Blocks",
    orderRules = listOf(
        "Every focus session builds on the next free plot.",
        "A block has 4 plots; they fill in the order of the numbers on the left.",
        "A full block gets a wall around it and a new block opens next to it (in a spiral).",
        "Trees are planted along the street on days you complete habits. Nothing ever moves."
    ),
    decorSection = "Decor and parts",
    decorHint = "They unlock on their own as your mahalla grows",
    decorNames = listOf(
        "Street lamp", "Wall and lattice", "Well", "Bench",
        "Footbridge", "Pond", "Flower bed", "Plane tree"
    ),
    decorBlurbs = listOf(
        "At block corners, by the street",
        "Between houses and trees: clay, brick or glazed lattice",
        "In the middle of the block's courtyard",
        "On the inner lane between houses",
        "Over the ariq, facing the gate",
        "On the guzar, in the middle of the crossroads",
        "Along the inner lane",
        "A grand tree on the guzar"
    ),
    ruleEveryBuildings = "One every {n} buildings",
    ruleFullBlock = "When a block is full (4 buildings)",
    ruleStreak = "For every {n}-day habit streak",
    unlocked = "Unlocked: {n}",
    lockedBuildings = "Unlocks at building {n}",
    lockedStreak = "Unlocks at {n} days in a row",
    nextBuildings = "Next at building {n}",
    streakProgress = "Streak: {a}/{b} days",
    previewBanner = "Preview: {name}",
    previewWhere = "How it would look on plot 1 · {min}",
    close = "Close",
    plannedPlot = "Planned plot {n}"
)

/** Picks the set matching the app strings currently provided (same language and alphabet). */
val FocusStrings.mahalla: MahallaStrings
    get() = when {
        this === RussianStrings -> RussianMahallaStrings
        this === EnglishStrings -> EnglishMahallaStrings
        this === UzbekNewAlphabetStrings -> UzbekNewMahallaStrings
        else -> UzbekMahallaStrings
    }

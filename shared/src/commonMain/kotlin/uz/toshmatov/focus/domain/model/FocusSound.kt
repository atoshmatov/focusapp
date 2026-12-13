package uz.toshmatov.focus.domain.model

/** Looping background sound played while a focus session runs. [id] is what [UserPreferences.focusSound] stores. */
enum class FocusSound(val id: String, val resourcePath: String?) {
    OFF("off", null),
    RAIN("rain", "files/sounds/rain.mp3"),
    WHITE_NOISE("white_noise", "files/sounds/white_noise.mp3"),
    FOREST("forest", "files/sounds/forest.mp3"),
    WAVES("waves", "files/sounds/waves.mp3");

    companion object {
        /** Unknown / corrupt ids fall back to [OFF]. */
        fun fromId(id: String?): FocusSound = entries.firstOrNull { it.id == id } ?: OFF
    }
}

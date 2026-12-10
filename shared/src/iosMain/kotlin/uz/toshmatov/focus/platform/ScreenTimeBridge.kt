package uz.toshmatov.focus.platform

/**
 * Implemented in Swift (iosApp/ScreenTimeBridgeImpl.swift): FamilyControls, FamilyActivityPicker and ManagedSettings
 * are Swift-only APIs, so Kotlin talks to them through this protocol. Registered once at app start with
 * [registerScreenTimeBridge]; until then (or in tests) the manager behaves as "Screen Time unavailable".
 *
 * Status codes: 0 = not determined, 1 = denied, 2 = approved, 3 = restricted/unavailable on this device or build.
 */
interface ScreenTimeBridge {
    fun authorizationStatus(): Int
    /** Shows Apple's Screen Time consent sheet; [onDone] runs on the main thread with the resulting status code. */
    fun requestAuthorization(onDone: (Int) -> Unit)
    /** Presents FamilyActivityPicker; the selection is saved on the Swift side. [onDone] runs after it closes. */
    fun presentPicker(onDone: () -> Unit)
    fun selectedAppCount(): Int
    fun selectedCategoryCount(): Int
    /** Applies the shield to the saved selection; false when not authorized or nothing is selected. */
    fun startShield(): Boolean
    fun stopShield()
    fun isShieldActive(): Boolean
}

internal var screenTimeBridge: ScreenTimeBridge? = null
    private set

/** Called from Swift (iOSApp.init) before the Compose UI is created. */
fun registerScreenTimeBridge(bridge: ScreenTimeBridge) {
    screenTimeBridge = bridge
}

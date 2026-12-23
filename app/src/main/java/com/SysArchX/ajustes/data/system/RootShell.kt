package com.SysArchX.ajustes.data.system

/**
 * Execução opcional de comandos privilegiados.
 *
 * Usa `su` quando disponível (root). Se não houver root, os chamadores caem
 * no Intent nativo do Android Settings. A mesma interface serve para Shizuku
 * (basta trocar o executor por um comando `rish`), sem dependência obrigatória.
 */
object RootShell {

    @Volatile
    private var checked = false

    @Volatile
    private var available = false

    fun isRootAvailable(): Boolean {
        if (checked) return available
        synchronized(this) {
            if (!checked) {
                available = try {
                    val process = ProcessBuilder("su", "-c", "id")
                        .redirectErrorStream(true)
                        .start()
                    val output = process.inputStream.bufferedReader().use { it.readText() }
                    process.waitFor() == 0 && output.contains("uid=0")
                } catch (_: Throwable) {
                    false
                }
                checked = true
            }
        }
        return available
    }

    /** Executa um comando como root. Retorna true se o processo terminou com código 0. */
    fun run(command: String): Boolean {
        if (!isRootAvailable()) return false
        return try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor() == 0
        } catch (_: Throwable) {
            false
        }
    }

    /** `settings put <namespace> <key> <value>` via root. */
    fun settingsPut(namespace: String, key: String, value: String): Boolean =
        run("settings put $namespace $key $value")

    fun setAirplaneMode(enabled: Boolean): Boolean = run(
        "settings put global airplane_mode_on ${if (enabled) 1 else 0}; " +
            "am broadcast -a android.intent.action.AIRPLANE_MODE --ez state $enabled"
    )
}

package ktorbuild

sealed class KtorSyncMode(internal val description: String) {
    object Full : KtorSyncMode("All targets")
    data class Light(val extraTargets: List<String> = emptyList()) : KtorSyncMode("Light")
}


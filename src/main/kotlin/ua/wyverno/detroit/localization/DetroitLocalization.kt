package ua.wyverno.detroit.localization

open class DetroitLocalization<out T : KeyLocalization>(
    private val localizationMap: Map<Int, Map<String, T>>
) : Iterable<T> {

    operator fun get(containerId: Int, key: String): T? {
        return localizationMap[containerId]?.get(key)
    }

    operator fun contains(containerId: Int): Boolean {
        return localizationMap.containsKey(containerId)
    }

    override fun iterator(): Iterator<T> {
        return localizationMap
            .values
            .asSequence()
            .flatMap { it.values }
            .iterator()
    }

    fun size(): Int = localizationMap.size
    fun isEmpty(): Boolean = localizationMap.isEmpty()
}
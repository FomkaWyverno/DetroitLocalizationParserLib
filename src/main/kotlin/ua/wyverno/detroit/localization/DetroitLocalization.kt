package ua.wyverno.detroit.localization

/**
 * Detroit localization
 *
 * @param K
 * @property localization
 * @constructor Create empty Detroit localization
 */
open class DetroitLocalization<out K: KeyLocalization>(
    private val localization: Map<String, K>
) : Iterable<K> {

    private val containers: Map<Int, Map<String, K>> by lazy {
        localization.values
            .groupBy { it.containerId }
            .mapValues { (_, items) -> items.associateBy { it.key } }
    }

    operator fun get(key: String): K? {
        return localization[key]
    }

    operator fun contains(key: String): Boolean {
        return localization.containsKey(key)
    }

    override fun iterator(): Iterator<K> {
        return localization.values.iterator()
    }

    fun containerIterator(): Iterator<Map.Entry<Int, Map<String, K>>> {
        return this.containers.iterator()
    }

    /**
     * Size
     * @return
     */
    fun size(): Int = localization.size

    /**
     * Is empty
     * @return
     */
    fun isEmpty(): Boolean = localization.isEmpty()
}
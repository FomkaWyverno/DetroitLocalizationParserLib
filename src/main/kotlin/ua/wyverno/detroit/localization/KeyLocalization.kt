package ua.wyverno.detroit.localization

open class KeyLocalization(
    val containerId: Int,
    val key: String,
    val text: String,
) {
    val qualifiedKey: String = "$containerId.$key"
}
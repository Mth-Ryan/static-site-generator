package com.mthryan.domain

class MarkdownMetadata(private val data: Map<String, List<String>>) {
    operator fun get(key: String): String? {
        data[key]?.let {
            if (it.isNotEmpty()) {
                return it.first()
            }
            return null
        }
        return null
    }

    fun getList(key: String): List<String> {
        return data[key] ?: emptyList()
    }
}

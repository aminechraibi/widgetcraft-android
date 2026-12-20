package com.example.data.serialization

import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetStyleConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class WidgetJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val styleAdapter = moshi.adapter(WidgetStyleConfig::class.java)
    private val blockListType = Types.newParameterizedType(List::class.java, WidgetBlock::class.java)
    private val blockListAdapter = moshi.adapter<List<WidgetBlock>>(blockListType)

    fun encodeStyle(style: WidgetStyleConfig): String = styleAdapter.toJson(style)

    fun decodeStyle(json: String): WidgetStyleConfig {
        return try {
            styleAdapter.fromJson(json) ?: WidgetStyleConfig()
        } catch (_: Exception) {
            WidgetStyleConfig()
        }
    }

    fun encodeBlocks(blocks: List<WidgetBlock>): String = blockListAdapter.toJson(blocks)

    fun decodeBlocks(json: String): List<WidgetBlock> {
        return try {
            blockListAdapter.fromJson(json).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }
}

package com.miyuyan.sysuer.browser.data

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.miyuyan.sysuer.api.StringJSONArrayConverter
import kotlinx.serialization.json.JsonArray

@Entity(tableName = "ua", indices = [Index(value = ["uaId"], unique = true)])
data class UserAgentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0,
                           val uaId: Int?,
                           val position: Int?,
                           val title: String?,
                           val ua: String?,
                           val description: String?,
                           @ColumnInfo(defaultValue = "CURRENT_TIMESTAMP",
                                       typeAffinity = ColumnInfo.TEXT) val time: String? = null)

@Entity(tableName = "js", indices = [Index(value = ["jsId"], unique = true)])
data class JavaScriptEntity(@PrimaryKey(autoGenerate = true) var id: Long = 0,
                            var position: Int? = 0,
                            var title: String?,
                            var namespace: String? = null,
                            val jsId: Int? = (title + namespace).hashCode(),
                            val version: String? = null,
                            var author: String? = null,
                            var description: String? = null,
                            val homepage: String? = null,
                            val icon: String? = null,
                            val updateURL: String? = null,
                            var downloadURL: String? = null,
                            val supportURL: String? = null,
                            var script: String?,
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            var matches: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val includes: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            var excludes: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val requires: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val resources: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val connects: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val grants: JsonArray = JsonArray(emptyList()),
                            @field:ColumnTypeConverters(StringJSONArrayConverter::class)
                            val antifeatures: JsonArray = JsonArray(emptyList()),
                            var runAt: String? = "document-idle",
                            val noframes: Boolean? = false,
                            var state: Int = 1,
                            var run: Int = 0,
                            @ColumnInfo(defaultValue = "CURRENT_TIMESTAMP",
                                        typeAffinity = ColumnInfo.TEXT) var time: String? = null)

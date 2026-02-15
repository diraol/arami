package br.eng.diraol.arami.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widget_slots")
data class WidgetSlotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val position: Int,
    val widgetIds: String,       // comma-separated widget IDs
    val activeIndex: Int = 0,
)

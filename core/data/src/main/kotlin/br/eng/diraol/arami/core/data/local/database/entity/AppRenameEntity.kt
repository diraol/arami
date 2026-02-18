package br.eng.diraol.arami.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_renames")
data class AppRenameEntity(
    @PrimaryKey
    val packageName: String,
    val customLabel: String,
)

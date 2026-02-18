package br.eng.diraol.arami.core.systemapi.search

import android.content.Context
import android.provider.ContactsContract
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class ContactResult(
    val id: Long,
    val name: String,
    val phoneNumber: String?,
    val lookupUri: String?,
)

@Singleton
class ContactSearchProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun searchContacts(query: String, limit: Int = 5): List<ContactResult> {
        if (query.isBlank() || query.length < 2) return emptyList()

        val results = mutableListOf<ContactResult>()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
        )
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("%$query%")
        val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC LIMIT $limit"

        runCatching {
            context.contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val lookupIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)

                while (cursor.moveToNext()) {
                    results.add(
                        ContactResult(
                            id = cursor.getLong(idIdx),
                            name = cursor.getString(nameIdx) ?: continue,
                            phoneNumber = cursor.getString(numberIdx),
                            lookupUri = cursor.getString(lookupIdx)?.let {
                                ContactsContract.Contacts.getLookupUri(
                                    cursor.getLong(idIdx), it
                                ).toString()
                            },
                        ),
                    )
                }
            }
        }

        return results
    }
}

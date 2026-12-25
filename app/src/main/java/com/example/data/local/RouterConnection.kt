package com.example.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "router_connections")
data class RouterConnection(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val host: String,
    val port: Int,
    val username: String,
    val password: String,
    val useSsl: Boolean = true,
    val lastConnected: Long = System.currentTimeMillis()
) {
    /**
     * Transient (not a column): true when the stored password could not be
     * decrypted (corrupt / lost Keystore key). [password] is then blank,
     * but that blank must never be persisted over the stored ciphertext —
     * only an explicitly typed new password (or deleting the saved router)
     * may replace it. UI should show this state instead of an empty field.
     */
    @Ignore
    var passwordDecryptFailed: Boolean = false

    /** Never render the password (plaintext before save, ciphertext
     *  after) into a log line or crash report via the data-class
     *  default toString. */
    override fun toString(): String =
        "RouterConnection(id=$id, name=$name, host=$host, port=$port, " +
            "username=$username, password=***, useSsl=$useSsl, " +
            "lastConnected=$lastConnected)"
}

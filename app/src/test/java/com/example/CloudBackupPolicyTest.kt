package com.example

import com.example.domain.cloud.CloudBackupPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudBackupPolicyTest {

    @Test
    fun `password is required with minimum length and confirmation`() {
        assertTrue(CloudBackupPolicy.passwordError("", "")!!.contains("إلزامية"))
        assertTrue(CloudBackupPolicy.passwordError("short", "short") != null)
        assertTrue(CloudBackupPolicy.passwordError("long-enough", "different") != null)
        assertEquals(null, CloudBackupPolicy.passwordError("long-enough", "long-enough"))
        // Repository guard mirrors the dialog.
        assertTrue(CloudBackupPolicy.uploadError("backup-1", "") != null)
        assertTrue(CloudBackupPolicy.uploadError("backup-1", "short") != null)
        assertEquals(null, CloudBackupPolicy.uploadError("backup-1", "long-enough"))
    }

    @Test
    fun `backup name validation`() {
        assertTrue(CloudBackupPolicy.nameError("") != null)
        assertTrue(CloudBackupPolicy.nameError("a/b") != null)
        assertTrue(CloudBackupPolicy.nameError("x".repeat(65)) != null)
        assertEquals(null, CloudBackupPolicy.nameError("backup-2026"))
    }

    @Test
    fun `description and labels are honest about encryption`() {
        assertTrue(CloudBackupPolicy.HONEST_DESCRIPTION.contains("دونها لا تكون النسخة محمية"))
        assertTrue(CloudBackupPolicy.HONEST_DESCRIPTION.contains("لا يحفظ التطبيق كلمة المرور"))
        assertTrue(CloudBackupPolicy.PASSWORD_WARNING.contains("تعذّر") ||
            CloudBackupPolicy.PASSWORD_WARNING.contains("لا يمكن استعادة"))
        assertTrue(CloudBackupPolicy.encryptionLabel(true).contains("مشفرة"))
        assertTrue(CloudBackupPolicy.encryptionLabel(false).contains("غير مشفرة"))
        assertTrue(CloudBackupPolicy.encryptionLabel(null).contains("غير معروفة"))
    }
}

package com.example.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import org.json.JSONObject

@Database(
    entities = [Design::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class DesignDatabase : RoomDatabase() {
    abstract fun designDao(): DesignDao
    
    companion object {
        @Volatile
        private var INSTANCE: DesignDatabase? = null
        
        /**
         * v1 → v2: adds the card "profile" (package name) element and the
         * barcode-type selector. Existing designs keep their layout; the new
         * element starts hidden with the same label the editor shows.
         */
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Default value is a legacy-CSV ElementStyle (readable by
                // Converters.toElementStyle) whose Base64 text field
                // '2KfZhNio2KfZgtip' decodes to the Arabic label "الباقة",
                // so the new column reads back as the editor's default.
                db.execSQL(
                    "ALTER TABLE `designs` ADD COLUMN `profile` TEXT NOT NULL DEFAULT " +
                        "'false,4.0,14.0,8.0,#000000,true,false,2KfZhNio2KfZgtip'"
                )
                db.execSQL("ALTER TABLE `designs` ADD COLUMN `barcodeType` TEXT NOT NULL DEFAULT 'barcode'")
            }
        }

        fun getInstance(context: Context): DesignDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DesignDatabase::class.java,
                    "design_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    /**
     * ElementStyle is stored as JSON. The old CSV form silently corrupted
     * any field containing a comma; legacy CSV rows are still read below
     * (text was Base64, so commas only appear in the raw-fallback case,
     * where rejoining the tail restores the original text).
     */
    private fun finiteOr(value: Float, fallback: Float): Float =
        if (value.isFinite()) value else fallback

    @TypeConverter
    fun fromElementStyle(style: ElementStyle): String = JSONObject()
        .put("show", style.show)
        // NaN/Infinity would make JSONObject.put throw and fail the
        // whole save with a raw error; sanitize at the boundary.
        .put("x", finiteOr(style.x, 4f).toDouble())
        .put("y", finiteOr(style.y, 6f).toDouble())
        .put("fontSize", finiteOr(style.fontSize, 10f).toDouble())
        .put("color", style.color)
        .put("bold", style.bold)
        .put("italic", style.italic)
        .put("text", style.text)
        .toString()

    @TypeConverter
    fun toElementStyle(data: String): ElementStyle {
        val trimmed = data.trim()
        if (trimmed.startsWith("{")) {
            return try {
                val o = JSONObject(trimmed)
                ElementStyle(
                    show = o.optBoolean("show", false),
                    x = finiteOr(o.optDouble("x", 4.0).toFloat(), 4f),
                    y = finiteOr(o.optDouble("y", 6.0).toFloat(), 6f),
                    fontSize = finiteOr(o.optDouble("fontSize", 10.0).toFloat(), 10f),
                    color = o.optString("color", "#000000"),
                    bold = o.optBoolean("bold", true),
                    italic = o.optBoolean("italic", false),
                    text = o.optString("text", ""),
                )
            } catch (_: Exception) {
                // Corrupt stored JSON must not silently become a clean
                // default that the next save writes over the original:
                // surface it as a visible broken element to re-set.
                ElementStyle(
                    show = true,
                    text = "⚠ بيانات عنصر تالفة — أعد ضبط هذا العنصر",
                )
            }
        }
        return try {
            val parts = data.split(",")
            val rawText = if (parts.size > 7) {
                val joined = parts.drop(7).joinToString(",")
                try {
                    String(
                        android.util.Base64.decode(joined, android.util.Base64.NO_WRAP),
                        Charsets.UTF_8,
                    )
                } catch (_: Exception) {
                    joined
                }
            } else ""
            ElementStyle(
                show = parts.getOrNull(0)?.toBoolean() ?: false,
                x = finiteOr(parts.getOrNull(1)?.toFloatOrNull() ?: 4f, 4f),
                y = finiteOr(parts.getOrNull(2)?.toFloatOrNull() ?: 6f, 6f),
                fontSize = finiteOr(parts.getOrNull(3)?.toFloatOrNull() ?: 10f, 10f),
                color = parts.getOrNull(4) ?: "#000000",
                bold = parts.getOrNull(5)?.toBoolean() ?: true,
                italic = parts.getOrNull(6)?.toBoolean() ?: false,
                text = rawText,
            )
        } catch (_: Exception) {
            ElementStyle()
        }
    }

    @TypeConverter
    fun fromCharset(charset: CardsCharset): String = charset.name
    
    @TypeConverter
    fun toCharset(data: String): CardsCharset = try {
        CardsCharset.valueOf(data)
    } catch (_: Exception) {
        CardsCharset.NUMBERS_ONLY
    }
    
    @TypeConverter
    fun fromBackgroundType(type: BackgroundType): String = type.name
    
    @TypeConverter
    fun toBackgroundType(data: String): BackgroundType = try {
        BackgroundType.valueOf(data)
    } catch (_: Exception) {
        BackgroundType.NONE
    }
}

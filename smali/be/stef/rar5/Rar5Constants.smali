.class public final Lbe/stef/rar5/Rar5Constants;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final AES_BLOCK_SIZE:I = 0x10

.field public static final ALIGN_TABLE_SIZE:I = 0x10

.field public static final ARC_EXTRA_LOCATOR:I = 0x1

.field public static final ARC_EXTRA_METADATA:I = 0x2

.field public static final ARC_FLAG_LOCKED:I = 0x10

.field public static final ARC_FLAG_RECOVERY:I = 0x8

.field public static final ARC_FLAG_SOLID:I = 0x4

.field public static final ARC_FLAG_VOLUME:I = 0x1

.field public static final ARC_FLAG_VOLUME_NUMBER:I = 0x2

.field public static final BLOCK_TYPE_ARC_ENCRYPT:I = 0x4

.field public static final BLOCK_TYPE_END_OF_ARC:I = 0x5

.field public static final BLOCK_TYPE_FILE:I = 0x2

.field public static final BLOCK_TYPE_MAIN_ARCHIVE:I = 0x1

.field public static final BLOCK_TYPE_SERVICE:I = 0x3

.field public static final CHECK_VALUE_SIZE:I = 0xc

.field public static final COMPRESS_METHOD_BEST:I = 0x5

.field public static final COMPRESS_METHOD_FAST:I = 0x2

.field public static final COMPRESS_METHOD_FASTEST:I = 0x1

.field public static final COMPRESS_METHOD_GOOD:I = 0x4

.field public static final COMPRESS_METHOD_NORMAL:I = 0x3

.field public static final COMPRESS_METHOD_STORE:I = 0x0

.field public static final CRYPTO_FLAG_PASSWORD_CHECK:I = 0x1

.field public static final CRYPTO_FLAG_USE_MAC:I = 0x2

.field public static final DICT_SIZE_BITS_MAX:I = 0x28

.field public static final DICT_SIZE_MAX:J = 0x10000000000L

.field public static final DIST_TABLE_SIZE_MAX:I = 0x50

.field public static final DIST_TABLE_SIZE_V6:I = 0x40

.field public static final END_FLAG_MORE_VOLS:I = 0x1

.field public static final EXTRA_DIST_SYMBOLS_V7:I = 0x10

.field public static final EXTRA_ID_CRYPTO:I = 0x1

.field public static final EXTRA_ID_HASH:I = 0x2

.field public static final EXTRA_ID_LINK:I = 0x5

.field public static final EXTRA_ID_SUBDATA:I = 0x7

.field public static final EXTRA_ID_TIME:I = 0x3

.field public static final EXTRA_ID_UNIX_OWNER:I = 0x6

.field public static final EXTRA_ID_VERSION:I = 0x4

.field public static final FILE_FLAG_CRC32:I = 0x4

.field public static final FILE_FLAG_IS_DIR:I = 0x1

.field public static final FILE_FLAG_UNIX_TIME:I = 0x2

.field public static final FILE_FLAG_UNKNOWN_SIZE:I = 0x8

.field public static final FILTER_AFTERPAD_SIZE:I = 0x40

.field public static final FILTER_ARM:I = 0x3

.field public static final FILTER_BLOCK_SIZE_MAX:I = 0x400000

.field public static final FILTER_DELTA:I = 0x0

.field public static final FILTER_E8:I = 0x1

.field public static final FILTER_E8E9:I = 0x2

.field public static final HASH_TYPE_BLAKE2SP:I = 0x0

.field public static final HEADER_FLAG_DATA:I = 0x2

.field public static final HEADER_FLAG_EXTRA:I = 0x1

.field public static final HEADER_FLAG_NEXT_VOL:I = 0x10

.field public static final HEADER_FLAG_PREV_VOL:I = 0x8

.field public static final LEN_PLUS_TABLE:[B

.field public static final LEN_TABLE_SIZE:I = 0x2c

.field public static final LINK_FLAG_TARGET_IS_DIR:I = 0x1

.field public static final LINK_TYPE_FILE_COPY:I = 0x5

.field public static final LINK_TYPE_HARD_LINK:I = 0x4

.field public static final LINK_TYPE_UNIX_SYMLINK:I = 0x1

.field public static final LINK_TYPE_WIN_JUNCTION:I = 0x3

.field public static final LINK_TYPE_WIN_SYMLINK:I = 0x2

.field public static final LOCATOR_FLAG_QUICK_OPEN:I = 0x1

.field public static final LOCATOR_FLAG_RECOVERY:I = 0x2

.field public static final MAIN_TABLE_SIZE:I = 0x132

.field public static final MAX_MATCH_LEN:I = 0x1004

.field public static final MAX_UNPACK_FILTERS:I = 0x2000

.field public static final METADATA_FLAG_ARC_NAME:I = 0x1

.field public static final METADATA_FLAG_CREATION_TIME:I = 0x2

.field public static final METADATA_FLAG_NANOSECOND:I = 0x8

.field public static final METADATA_FLAG_UNIX_TIME:I = 0x4

.field public static final METHOD_FLAG_RAR5_COMPAT:I = 0x100000

.field public static final METHOD_FLAG_SOLID:I = 0x40

.field public static final NUM_ALIGN_BITS:I = 0x4

.field public static final NUM_HUFFMAN_BITS:I = 0xf

.field public static final NUM_HUFFMAN_TABLE_BITS_ALIGN:I = 0x6

.field public static final NUM_HUFFMAN_TABLE_BITS_DIST:I = 0x7

.field public static final NUM_HUFFMAN_TABLE_BITS_LEN:I = 0x7

.field public static final NUM_HUFFMAN_TABLE_BITS_MAIN:I = 0xa

.field public static final NUM_REPS:I = 0x4

.field public static final RAR5_SIGNATURE:[B

.field public static final SALT_SIZE:I = 0x10

.field public static final SYMBOL_REP:I = 0x102

.field public static final TABLES_SIZES_SUM_MAX:I = 0x1be

.field public static final TIME_FLAG_ATIME:I = 0x8

.field public static final TIME_FLAG_CTIME:I = 0x4

.field public static final TIME_FLAG_MTIME:I = 0x2

.field public static final TIME_FLAG_UNIX_NS:I = 0x10

.field public static final TIME_FLAG_UNIX_TIME:I = 0x1

.field public static final WIN_SIZE_MIN:I = 0x40000


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    new-array v0, v0, [B

    .line 4
    .line 5
    fill-array-data v0, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v0, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 9
    .line 10
    const/16 v0, 0x28

    .line 11
    .line 12
    new-array v0, v0, [B

    .line 13
    .line 14
    fill-array-data v0, :array_1

    .line 15
    .line 16
    .line 17
    sput-object v0, Lbe/stef/rar5/Rar5Constants;->LEN_PLUS_TABLE:[B

    .line 18
    .line 19
    return-void

    .line 20
    nop

    .line 21
    :array_0
    .array-data 1
        0x52t
        0x61t
        0x72t
        0x21t
        0x1at
        0x7t
        0x1t
        0x0t
    .end array-data

    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    :array_1
    .array-data 1
        0x0t
        0x0t
        0x0t
        0x0t
        0x0t
        0x0t
        0x0t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x2t
        0x2t
        0x2t
        0x2t
        0x2t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
        0x3t
    .end array-data
    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    .line 60
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
    .line 5
    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    .line 60
.end method

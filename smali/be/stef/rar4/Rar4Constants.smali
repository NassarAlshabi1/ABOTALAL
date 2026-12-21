.class public Lbe/stef/rar4/Rar4Constants;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final ARC_FLAG_AUTH_INFO:I = 0x20

.field public static final ARC_FLAG_ENCRYPTED_HEADERS:I = 0x80

.field public static final ARC_FLAG_FIRST_VOLUME:I = 0x100

.field public static final ARC_FLAG_HAS_COMMENT:I = 0x2

.field public static final ARC_FLAG_LOCKED:I = 0x4

.field public static final ARC_FLAG_NEW_NAMING:I = 0x10

.field public static final ARC_FLAG_RECOVERY:I = 0x40

.field public static final ARC_FLAG_SOLID:I = 0x8

.field public static final ARC_FLAG_VOLUME:I = 0x1

.field public static final BLOCK_TYPE_ARCHIVE:I = 0x73

.field public static final BLOCK_TYPE_AUTH:I = 0x79

.field public static final BLOCK_TYPE_COMMENT:I = 0x75

.field public static final BLOCK_TYPE_END_OF_ARC:I = 0x7b

.field public static final BLOCK_TYPE_EXTRA_INFO:I = 0x76

.field public static final BLOCK_TYPE_FILE:I = 0x74

.field public static final BLOCK_TYPE_MARKER:I = 0x72

.field public static final BLOCK_TYPE_NEWSUBBLOCK:I = 0x7a

.field public static final BLOCK_TYPE_RECOVERY:I = 0x78

.field public static final BLOCK_TYPE_SUBBLOCK:I = 0x77

.field public static final COMPRESS_METHOD_BEST:I = 0x35

.field public static final COMPRESS_METHOD_FAST:I = 0x32

.field public static final COMPRESS_METHOD_FASTEST:I = 0x31

.field public static final COMPRESS_METHOD_GOOD:I = 0x34

.field public static final COMPRESS_METHOD_NORMAL:I = 0x33

.field public static final COMPRESS_METHOD_STORE:I = 0x30

.field public static final COMPRESS_VERSION_20:I = 0x14

.field public static final COMPRESS_VERSION_26:I = 0x1a

.field public static final COMPRESS_VERSION_29:I = 0x1d

.field public static final DICT_SIZES:[J

.field public static final FILE_FLAG_CONTINUED_FROM_PREV:I = 0x1

.field public static final FILE_FLAG_CONTINUED_TO_NEXT:I = 0x2

.field public static final FILE_FLAG_DICT_MASK:I = 0xe0

.field public static final FILE_FLAG_DICT_SHIFT:I = 0x5

.field public static final FILE_FLAG_ENCRYPTED:I = 0x4

.field public static final FILE_FLAG_EXT_TIME:I = 0x1000

.field public static final FILE_FLAG_HAS_COMMENT:I = 0x8

.field public static final FILE_FLAG_HIGH_SIZE:I = 0x100

.field public static final FILE_FLAG_LARGE_FILE:I = 0x8000

.field public static final FILE_FLAG_SALT:I = 0x400

.field public static final FILE_FLAG_SOLID:I = 0x10

.field public static final FILE_FLAG_UNICODE_NAME:I = 0x200

.field public static final FILE_FLAG_VERSION:I = 0x800

.field public static final FLAG_HAS_ADD_SIZE:I = 0x8000

.field public static final FLAG_SKIP_UNKNOWN:I = 0x4000

.field public static final OS_BEOS:I = 0x5

.field public static final OS_MACOS:I = 0x4

.field public static final OS_MSDOS:I = 0x0

.field public static final OS_OS2:I = 0x1

.field public static final OS_UNIX:I = 0x3

.field public static final OS_WIN32:I = 0x2

.field public static final RAR4_SIGNATURE:[B

.field public static final SIGNATURE_LENGTH:I = 0x7


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x7

    .line 2
    new-array v0, v0, [B

    .line 3
    .line 4
    fill-array-data v0, :array_0

    .line 5
    .line 6
    .line 7
    sput-object v0, Lbe/stef/rar4/Rar4Constants;->RAR4_SIGNATURE:[B

    .line 8
    .line 9
    const/16 v0, 0x8

    .line 10
    .line 11
    new-array v0, v0, [J

    .line 12
    .line 13
    fill-array-data v0, :array_1

    .line 14
    .line 15
    .line 16
    sput-object v0, Lbe/stef/rar4/Rar4Constants;->DICT_SIZES:[J

    .line 17
    .line 18
    return-void

    .line 19
    :array_0
    .array-data 1
        0x52t
        0x61t
        0x72t
        0x21t
        0x1at
        0x7t
        0x0t
    .end array-data

    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    :array_1
    .array-data 8
        0x10000
        0x20000
        0x40000
        0x80000
        0x100000
        0x200000
        0x400000
        0x400000
    .end array-data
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

.method private constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

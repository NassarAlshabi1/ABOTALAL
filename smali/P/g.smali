.class public final LP/g;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final A:[B

.field public static final B:[Ljava/lang/String;

.field public static final C:[I

.field public static final D:[B

.field public static final E:LP/d;

.field public static final F:[[LP/d;

.field public static final G:[LP/d;

.field public static final H:[Ljava/util/HashMap;

.field public static final I:[Ljava/util/HashMap;

.field public static final J:Ljava/util/Set;

.field public static final K:Ljava/util/HashMap;

.field public static final L:Ljava/nio/charset/Charset;

.field public static final M:[B

.field public static final N:[B

.field public static final l:Z

.field public static final m:[I

.field public static final n:[I

.field public static final o:[B

.field public static final p:[B

.field public static final q:[B

.field public static final r:[B

.field public static final s:[B

.field public static final t:[B

.field public static final u:[B

.field public static final v:[B

.field public static final w:[B

.field public static final x:[B

.field public static final y:[B

.field public static final z:[B


# instance fields
.field public final a:Ljava/io/FileDescriptor;

.field public b:I

.field public final c:[Ljava/util/HashMap;

.field public final d:Ljava/util/HashSet;

.field public e:Ljava/nio/ByteOrder;

.field public f:Z

.field public g:I

.field public h:I

.field public i:I

.field public j:I

.field public k:LP/c;


# direct methods
.method static constructor <clinit>()V
    .locals 127

    const/4 v0, 0x3

    .line 1
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    .line 2
    const-string v2, "ExifInterface"

    invoke-static {v2, v0}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    move-result v2

    sput-boolean v2, LP/g;->l:Z

    const/4 v2, 0x1

    .line 3
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    const/4 v4, 0x6

    .line 4
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    const/16 v6, 0x8

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v7

    const/4 v8, 0x4

    new-array v9, v8, [Ljava/lang/Integer;

    const/4 v10, 0x0

    aput-object v3, v9, v10

    aput-object v5, v9, v2

    const/4 v5, 0x2

    aput-object v1, v9, v5

    aput-object v7, v9, v0

    .line 5
    invoke-static {v9}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 6
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    const/4 v11, 0x7

    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v12

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    const/4 v14, 0x5

    .line 7
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v15

    move/from16 v16, v10

    new-array v10, v8, [Ljava/lang/Integer;

    aput-object v9, v10, v16

    aput-object v12, v10, v2

    aput-object v13, v10, v5

    aput-object v15, v10, v0

    .line 8
    invoke-static {v10}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 9
    filled-new-array {v6, v6, v6}, [I

    move-result-object v10

    sput-object v10, LP/g;->m:[I

    .line 10
    filled-new-array {v6}, [I

    move-result-object v10

    sput-object v10, LP/g;->n:[I

    .line 11
    new-array v10, v0, [B

    fill-array-data v10, :array_0

    sput-object v10, LP/g;->o:[B

    .line 12
    new-array v10, v8, [B

    fill-array-data v10, :array_1

    sput-object v10, LP/g;->p:[B

    .line 13
    new-array v10, v8, [B

    fill-array-data v10, :array_2

    sput-object v10, LP/g;->q:[B

    .line 14
    new-array v10, v8, [B

    fill-array-data v10, :array_3

    sput-object v10, LP/g;->r:[B

    .line 15
    new-array v10, v8, [B

    fill-array-data v10, :array_4

    sput-object v10, LP/g;->s:[B

    .line 16
    new-array v10, v8, [B

    fill-array-data v10, :array_5

    sput-object v10, LP/g;->t:[B

    .line 17
    new-array v10, v4, [B

    fill-array-data v10, :array_6

    sput-object v10, LP/g;->u:[B

    const/16 v10, 0xa

    .line 18
    new-array v13, v10, [B

    fill-array-data v13, :array_7

    sput-object v13, LP/g;->v:[B

    .line 19
    new-array v13, v6, [B

    fill-array-data v13, :array_8

    sput-object v13, LP/g;->w:[B

    .line 20
    const-string v13, "XML:com.adobe.xmp\u0000\u0000\u0000\u0000\u0000"

    move/from16 v17, v10

    sget-object v10, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v13, v10}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v10

    sput-object v10, LP/g;->x:[B

    .line 21
    new-array v10, v8, [B

    fill-array-data v10, :array_9

    sput-object v10, LP/g;->y:[B

    .line 22
    new-array v10, v8, [B

    fill-array-data v10, :array_a

    sput-object v10, LP/g;->z:[B

    .line 23
    new-array v10, v8, [B

    fill-array-data v10, :array_b

    sput-object v10, LP/g;->A:[B

    .line 24
    const-string v10, "VP8X"

    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v13

    invoke-virtual {v10, v13}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 25
    const-string v10, "VP8L"

    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v13

    invoke-virtual {v10, v13}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 26
    const-string v10, "VP8 "

    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v13

    invoke-virtual {v10, v13}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 27
    const-string v10, "ANIM"

    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v13

    invoke-virtual {v10, v13}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 28
    const-string v10, "ANMF"

    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v13

    invoke-virtual {v10, v13}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 29
    const-string v30, "DOUBLE"

    const-string v31, "IFD"

    const-string v18, ""

    const-string v19, "BYTE"

    const-string v20, "STRING"

    const-string v21, "USHORT"

    const-string v22, "ULONG"

    const-string v23, "URATIONAL"

    const-string v24, "SBYTE"

    const-string v25, "UNDEFINED"

    const-string v26, "SSHORT"

    const-string v27, "SLONG"

    const-string v28, "SRATIONAL"

    const-string v29, "SINGLE"

    filled-new-array/range {v18 .. v31}, [Ljava/lang/String;

    move-result-object v10

    sput-object v10, LP/g;->B:[Ljava/lang/String;

    const/16 v10, 0xe

    .line 30
    new-array v13, v10, [I

    fill-array-data v13, :array_c

    sput-object v13, LP/g;->C:[I

    .line 31
    new-array v13, v6, [B

    fill-array-data v13, :array_d

    sput-object v13, LP/g;->D:[B

    .line 32
    new-instance v13, LP/d;

    move/from16 v18, v10

    const-string v10, "NewSubfileType"

    move/from16 v19, v6

    const/16 v6, 0xfe

    invoke-direct {v13, v10, v6, v8}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    const-string v2, "SubfileType"

    const/16 v11, 0xff

    invoke-direct {v6, v2, v11, v8}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v11, LP/d;

    const/16 v4, 0x100

    const-string v14, "ImageWidth"

    invoke-direct {v11, v4, v0, v8, v14}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v14, LP/d;

    const/16 v4, 0x101

    const-string v5, "ImageLength"

    invoke-direct {v14, v4, v0, v8, v5}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v5, LP/d;

    const-string v4, "BitsPerSample"

    const/16 v8, 0x102

    invoke-direct {v5, v4, v8, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v8, LP/d;

    move-object/from16 v31, v5

    const-string v5, "Compression"

    move-object/from16 v32, v6

    const/16 v6, 0x103

    invoke-direct {v8, v5, v6, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    move-object/from16 v34, v8

    const-string v8, "PhotometricInterpretation"

    move-object/from16 v35, v11

    const/16 v11, 0x106

    invoke-direct {v6, v8, v11, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v11, LP/d;

    const-string v0, "ImageDescription"

    move-object/from16 v38, v6

    const/16 v6, 0x10e

    move-object/from16 v39, v13

    const/4 v13, 0x2

    invoke-direct {v11, v0, v6, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    move-object/from16 v41, v11

    const-string v11, "Make"

    move-object/from16 v42, v14

    const/16 v14, 0x10f

    invoke-direct {v6, v11, v14, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v14, LP/d;

    move-object/from16 v44, v6

    const/16 v6, 0x110

    move-object/from16 v45, v7

    const-string v7, "Model"

    invoke-direct {v14, v7, v6, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    const/16 v13, 0x111

    move-object/from16 v46, v14

    const-string v14, "StripOffsets"

    move-object/from16 v48, v1

    move-object/from16 v47, v12

    const/4 v1, 0x4

    const/4 v12, 0x3

    invoke-direct {v6, v13, v12, v1, v14}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v1, LP/d;

    const-string v13, "Orientation"

    move-object/from16 v49, v6

    const/16 v6, 0x112

    invoke-direct {v1, v13, v6, v12}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    const-string v13, "SamplesPerPixel"

    move-object/from16 v50, v1

    const/16 v1, 0x115

    invoke-direct {v6, v13, v1, v12}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v13, "RowsPerStrip"

    move-object/from16 v51, v6

    const/16 v6, 0x116

    move-object/from16 v52, v9

    const/4 v9, 0x4

    invoke-direct {v1, v6, v12, v9, v13}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v6, LP/d;

    const-string v13, "StripByteCounts"

    move-object/from16 v53, v1

    const/16 v1, 0x117

    invoke-direct {v6, v1, v12, v9, v13}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v1, LP/d;

    const-string v9, "XResolution"

    const/16 v12, 0x11a

    const/4 v13, 0x5

    invoke-direct {v1, v9, v12, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v12, "YResolution"

    move-object/from16 v54, v1

    const/16 v1, 0x11b

    invoke-direct {v9, v12, v1, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v12, "PlanarConfiguration"

    const/16 v13, 0x11c

    move-object/from16 v55, v6

    const/4 v6, 0x3

    invoke-direct {v1, v12, v13, v6}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v12, LP/d;

    const-string v13, "ResolutionUnit"

    move-object/from16 v56, v1

    const/16 v1, 0x128

    invoke-direct {v12, v13, v1, v6}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v13, "TransferFunction"

    move-object/from16 v57, v9

    const/16 v9, 0x12d

    invoke-direct {v1, v13, v9, v6}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    const-string v9, "Software"

    const/16 v13, 0x131

    move-object/from16 v58, v1

    const/4 v1, 0x2

    invoke-direct {v6, v9, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "DateTime"

    move-object/from16 v59, v6

    const/16 v6, 0x132

    invoke-direct {v9, v13, v6, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v6, LP/d;

    const-string v13, "Artist"

    move-object/from16 v60, v9

    const/16 v9, 0x13b

    invoke-direct {v6, v13, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "WhitePoint"

    const/16 v13, 0x13e

    move-object/from16 v61, v6

    const/4 v6, 0x5

    invoke-direct {v1, v9, v13, v6}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "PrimaryChromaticities"

    move-object/from16 v62, v1

    const/16 v1, 0x13f

    invoke-direct {v9, v13, v1, v6}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v6, "SubIFDPointer"

    const/16 v13, 0x14a

    move-object/from16 v63, v9

    const/4 v9, 0x4

    invoke-direct {v1, v6, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    move-object/from16 v64, v1

    const-string v1, "JPEGInterchangeFormat"

    move-object/from16 v65, v12

    const/16 v12, 0x201

    invoke-direct {v13, v1, v12, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v12, "JPEGInterchangeFormatLength"

    move-object/from16 v66, v13

    const/16 v13, 0x202

    invoke-direct {v1, v12, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v12, "YCbCrCoefficients"

    const/16 v13, 0x211

    move-object/from16 v67, v1

    const/4 v1, 0x5

    invoke-direct {v9, v12, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v12, "YCbCrSubSampling"

    const/16 v13, 0x212

    move-object/from16 v68, v9

    const/4 v9, 0x3

    invoke-direct {v1, v12, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v12, LP/d;

    const-string v13, "YCbCrPositioning"

    move-object/from16 v69, v1

    const/16 v1, 0x213

    invoke-direct {v12, v13, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "ReferenceBlackWhite"

    const/16 v13, 0x214

    move-object/from16 v70, v12

    const/4 v12, 0x5

    invoke-direct {v1, v9, v13, v12}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v12, "Copyright"

    const v13, 0x8298

    move-object/from16 v71, v1

    const/4 v1, 0x2

    invoke-direct {v9, v12, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v12, "ExifIFDPointer"

    const v13, 0x8769

    move-object/from16 v72, v9

    const/4 v9, 0x4

    invoke-direct {v1, v12, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    move-object/from16 v73, v1

    const-string v1, "GPSInfoIFDPointer"

    move-object/from16 v74, v3

    const v3, 0x8825

    invoke-direct {v13, v1, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    move-object/from16 v75, v13

    const-string v13, "SensorTopBorder"

    invoke-direct {v3, v13, v9, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    move-object/from16 v76, v3

    const-string v3, "SensorLeftBorder"

    move-object/from16 v77, v15

    const/4 v15, 0x5

    invoke-direct {v13, v3, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "SensorBottomBorder"

    move-object/from16 v78, v13

    const/4 v13, 0x6

    invoke-direct {v3, v15, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "SensorRightBorder"

    move-object/from16 v79, v3

    const/4 v3, 0x7

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "ISO"

    const/16 v3, 0x17

    move-object/from16 v80, v13

    const/4 v13, 0x3

    invoke-direct {v9, v15, v3, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "JpgFromRaw"

    move/from16 v81, v3

    const/16 v3, 0x2e

    move-object/from16 v82, v9

    const/4 v9, 0x7

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "Xmp"

    const/16 v15, 0x2bc

    move-object/from16 v83, v13

    const/4 v13, 0x1

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    const/16 v9, 0x2a

    new-array v9, v9, [LP/d;

    aput-object v39, v9, v16

    aput-object v32, v9, v13

    const/16 v27, 0x2

    aput-object v35, v9, v27

    const/16 v37, 0x3

    aput-object v42, v9, v37

    const/16 v29, 0x4

    aput-object v31, v9, v29

    const/16 v25, 0x5

    aput-object v34, v9, v25

    const/16 v24, 0x6

    aput-object v38, v9, v24

    const/16 v22, 0x7

    aput-object v41, v9, v22

    aput-object v44, v9, v19

    const/16 v13, 0x9

    aput-object v46, v9, v13

    aput-object v49, v9, v17

    const/16 v15, 0xb

    aput-object v50, v9, v15

    move/from16 v31, v15

    const/16 v15, 0xc

    aput-object v51, v9, v15

    move/from16 v32, v15

    const/16 v15, 0xd

    aput-object v53, v9, v15

    aput-object v55, v9, v18

    move/from16 v34, v15

    const/16 v15, 0xf

    aput-object v54, v9, v15

    move/from16 v35, v15

    const/16 v15, 0x10

    aput-object v57, v9, v15

    move/from16 v38, v15

    const/16 v15, 0x11

    aput-object v56, v9, v15

    move/from16 v39, v15

    const/16 v15, 0x12

    aput-object v65, v9, v15

    const/16 v41, 0x13

    aput-object v58, v9, v41

    const/16 v41, 0x14

    aput-object v59, v9, v41

    const/16 v41, 0x15

    aput-object v60, v9, v41

    const/16 v41, 0x16

    aput-object v61, v9, v41

    aput-object v62, v9, v81

    const/16 v41, 0x18

    aput-object v63, v9, v41

    const/16 v41, 0x19

    aput-object v64, v9, v41

    move/from16 v41, v15

    const/16 v15, 0x1a

    aput-object v66, v9, v15

    const/16 v42, 0x1b

    aput-object v67, v9, v42

    const/16 v42, 0x1c

    aput-object v68, v9, v42

    const/16 v42, 0x1d

    aput-object v69, v9, v42

    const/16 v42, 0x1e

    aput-object v70, v9, v42

    const/16 v42, 0x1f

    aput-object v71, v9, v42

    const/16 v42, 0x20

    aput-object v72, v9, v42

    const/16 v42, 0x21

    aput-object v73, v9, v42

    const/16 v42, 0x22

    aput-object v75, v9, v42

    const/16 v42, 0x23

    aput-object v76, v9, v42

    const/16 v42, 0x24

    aput-object v78, v9, v42

    const/16 v42, 0x25

    aput-object v79, v9, v42

    const/16 v42, 0x26

    aput-object v80, v9, v42

    const/16 v42, 0x27

    aput-object v82, v9, v42

    const/16 v42, 0x28

    aput-object v83, v9, v42

    const/16 v42, 0x29

    aput-object v3, v9, v42

    .line 33
    new-instance v3, LP/d;

    move/from16 v42, v15

    const-string v15, "ExposureTime"

    move/from16 v44, v13

    const v13, 0x829a

    move-object/from16 v46, v9

    const/4 v9, 0x5

    invoke-direct {v3, v15, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "FNumber"

    move-object/from16 v49, v3

    const v3, 0x829d

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "ExposureProgram"

    const v15, 0x8822

    move-object/from16 v50, v13

    const/4 v13, 0x3

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "SpectralSensitivity"

    const v13, 0x8824

    move-object/from16 v51, v3

    const/4 v3, 0x2

    invoke-direct {v9, v15, v13, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "PhotographicSensitivity"

    const v15, 0x8827

    move-object/from16 v53, v9

    const/4 v9, 0x3

    invoke-direct {v3, v13, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "OECF"

    const v9, 0x8828

    move-object/from16 v54, v3

    const/4 v3, 0x7

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "SensitivityType"

    const v15, 0x8830

    move-object/from16 v55, v13

    const/4 v13, 0x3

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "StandardOutputSensitivity"

    const v15, 0x8831

    move-object/from16 v56, v3

    const/4 v3, 0x4

    invoke-direct {v9, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "RecommendedExposureIndex"

    move-object/from16 v57, v9

    const v9, 0x8832

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "ISOSpeed"

    move-object/from16 v58, v13

    const v13, 0x8833

    invoke-direct {v9, v15, v13, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "ISOSpeedLatitudeyyy"

    move-object/from16 v59, v9

    const v9, 0x8834

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "ISOSpeedLatitudezzz"

    move-object/from16 v60, v13

    const v13, 0x8835

    invoke-direct {v9, v15, v13, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "ExifVersion"

    const v15, 0x9000

    move-object/from16 v61, v9

    const/4 v9, 0x2

    invoke-direct {v3, v13, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "DateTimeOriginal"

    move-object/from16 v62, v3

    const v3, 0x9003

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "DateTimeDigitized"

    move-object/from16 v63, v13

    const v13, 0x9004

    invoke-direct {v3, v15, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "OffsetTime"

    move-object/from16 v64, v3

    const v3, 0x9010

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "OffsetTimeOriginal"

    move-object/from16 v65, v13

    const v13, 0x9011

    invoke-direct {v3, v15, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "OffsetTimeDigitized"

    move-object/from16 v66, v3

    const v3, 0x9012

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "ComponentsConfiguration"

    const v15, 0x9101

    move-object/from16 v67, v13

    const/4 v13, 0x7

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "CompressedBitsPerPixel"

    const v15, 0x9102

    move-object/from16 v68, v3

    const/4 v3, 0x5

    invoke-direct {v9, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "ShutterSpeedValue"

    const v3, 0x9201

    move-object/from16 v69, v9

    move/from16 v9, v17

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "ApertureValue"

    const v9, 0x9202

    move-object/from16 v70, v13

    const/4 v13, 0x5

    invoke-direct {v3, v15, v9, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "BrightnessValue"

    const v15, 0x9203

    move-object/from16 v71, v3

    const/16 v3, 0xa

    invoke-direct {v9, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "ExposureBiasValue"

    move-object/from16 v72, v9

    const v9, 0x9204

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "MaxApertureValue"

    const v15, 0x9205

    move-object/from16 v73, v13

    const/4 v13, 0x5

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "SubjectDistance"

    move-object/from16 v75, v3

    const v3, 0x9206

    invoke-direct {v9, v15, v3, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "MeteringMode"

    const v15, 0x9207

    move-object/from16 v76, v9

    const/4 v9, 0x3

    invoke-direct {v3, v13, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "LightSource"

    move-object/from16 v78, v3

    const v3, 0x9208

    invoke-direct {v13, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "Flash"

    move-object/from16 v79, v13

    const v13, 0x9209

    invoke-direct {v3, v15, v13, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "FocalLength"

    const v9, 0x920a

    move-object/from16 v80, v3

    const/4 v3, 0x5

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "SubjectArea"

    const v15, 0x9214

    move-object/from16 v82, v13

    const/4 v13, 0x3

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "MakerNote"

    const v15, 0x927c

    move-object/from16 v83, v3

    const/4 v3, 0x7

    invoke-direct {v9, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "UserComment"

    move-object/from16 v84, v9

    const v9, 0x9286

    invoke-direct {v13, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "SubSecTime"

    const v15, 0x9290

    move-object/from16 v85, v13

    const/4 v13, 0x2

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "SubSecTimeOriginal"

    move-object/from16 v86, v3

    const v3, 0x9291

    invoke-direct {v9, v15, v3, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "SubSecTimeDigitized"

    move-object/from16 v87, v9

    const v9, 0x9292

    invoke-direct {v3, v15, v9, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v13, "FlashpixVersion"

    const v15, 0xa000

    move-object/from16 v88, v3

    const/4 v3, 0x7

    invoke-direct {v9, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "ColorSpace"

    const v15, 0xa001

    move-object/from16 v89, v9

    const/4 v9, 0x3

    invoke-direct {v3, v13, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "PixelXDimension"

    move-object/from16 v90, v3

    const v3, 0xa002

    move-object/from16 v91, v1

    const/4 v1, 0x4

    invoke-direct {v13, v3, v9, v1, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v3, LP/d;

    const-string v15, "PixelYDimension"

    move-object/from16 v92, v13

    const v13, 0xa003

    invoke-direct {v3, v13, v9, v1, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v9, LP/d;

    const-string v13, "RelatedSoundFile"

    const v15, 0xa004

    const/4 v1, 0x2

    invoke-direct {v9, v13, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v13, "InteroperabilityIFDPointer"

    const v15, 0xa005

    move-object/from16 v93, v3

    const/4 v3, 0x4

    invoke-direct {v1, v13, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "FlashEnergy"

    const v15, 0xa20b

    move-object/from16 v94, v1

    const/4 v1, 0x5

    invoke-direct {v3, v13, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "SpatialFrequencyResponse"

    const v1, 0xa20c

    move-object/from16 v95, v3

    const/4 v3, 0x7

    invoke-direct {v13, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "FocalPlaneXResolution"

    const v15, 0xa20e

    move-object/from16 v96, v9

    const/4 v9, 0x5

    invoke-direct {v1, v3, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "FocalPlaneYResolution"

    move-object/from16 v97, v1

    const v1, 0xa20f

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "FocalPlaneResolutionUnit"

    const v15, 0xa210

    move-object/from16 v98, v3

    const/4 v3, 0x3

    invoke-direct {v1, v9, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "SubjectLocation"

    move-object/from16 v99, v1

    const v1, 0xa214

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "ExposureIndex"

    const v3, 0xa215

    move-object/from16 v100, v9

    const/4 v9, 0x5

    invoke-direct {v1, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "SensingMethod"

    const v15, 0xa217

    move-object/from16 v101, v1

    const/4 v1, 0x3

    invoke-direct {v3, v9, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "FileSource"

    const v15, 0xa300

    move-object/from16 v102, v3

    const/4 v3, 0x7

    invoke-direct {v1, v9, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "SceneType"

    move-object/from16 v103, v1

    const v1, 0xa301

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "CFAPattern"

    move-object/from16 v104, v9

    const v9, 0xa302

    invoke-direct {v1, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "CustomRendered"

    const v15, 0xa401

    move-object/from16 v105, v1

    const/4 v1, 0x3

    invoke-direct {v3, v9, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "ExposureMode"

    move-object/from16 v106, v3

    const v3, 0xa402

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "WhiteBalance"

    move-object/from16 v107, v9

    const v9, 0xa403

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "DigitalZoomRatio"

    const v1, 0xa404

    move-object/from16 v108, v3

    const/4 v3, 0x5

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "FocalLengthIn35mmFilm"

    const v15, 0xa405

    move-object/from16 v109, v9

    const/4 v9, 0x3

    invoke-direct {v1, v3, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "SceneCaptureType"

    move-object/from16 v110, v1

    const v1, 0xa406

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "GainControl"

    move-object/from16 v111, v3

    const v3, 0xa407

    invoke-direct {v1, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "Contrast"

    move-object/from16 v112, v1

    const v1, 0xa408

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "Saturation"

    move-object/from16 v113, v3

    const v3, 0xa409

    invoke-direct {v1, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "Sharpness"

    move-object/from16 v114, v1

    const v1, 0xa40a

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "DeviceSettingDescription"

    const v9, 0xa40b

    move-object/from16 v115, v3

    const/4 v3, 0x7

    invoke-direct {v1, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "SubjectDistanceRange"

    const v15, 0xa40c

    move-object/from16 v116, v1

    const/4 v1, 0x3

    invoke-direct {v3, v9, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "ImageUniqueID"

    const v15, 0xa420

    move-object/from16 v117, v3

    const/4 v3, 0x2

    invoke-direct {v1, v9, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "CameraOwnerName"

    move-object/from16 v118, v1

    const v1, 0xa430

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "BodySerialNumber"

    move-object/from16 v119, v9

    const v9, 0xa431

    invoke-direct {v1, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "LensSpecification"

    const v3, 0xa432

    move-object/from16 v120, v1

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "LensMake"

    const v15, 0xa433

    move-object/from16 v121, v9

    const/4 v9, 0x2

    invoke-direct {v1, v3, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "LensModel"

    move-object/from16 v122, v1

    const v1, 0xa434

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "Gamma"

    const v15, 0xa500

    move-object/from16 v123, v3

    const/4 v3, 0x5

    invoke-direct {v1, v9, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "DNGVersion"

    const v15, 0xc612

    move-object/from16 v124, v1

    const/4 v1, 0x1

    invoke-direct {v3, v9, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "DefaultCropSize"

    move/from16 v21, v1

    const v1, 0xc620

    move-object/from16 v125, v3

    move-object/from16 v126, v13

    const/4 v3, 0x3

    const/4 v13, 0x4

    invoke-direct {v9, v1, v3, v13, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    const/16 v1, 0x4a

    new-array v1, v1, [LP/d;

    aput-object v49, v1, v16

    aput-object v50, v1, v21

    const/16 v27, 0x2

    aput-object v51, v1, v27

    aput-object v53, v1, v3

    aput-object v54, v1, v13

    const/16 v25, 0x5

    aput-object v55, v1, v25

    const/16 v24, 0x6

    aput-object v56, v1, v24

    const/16 v22, 0x7

    aput-object v57, v1, v22

    aput-object v58, v1, v19

    aput-object v59, v1, v44

    const/16 v17, 0xa

    aput-object v60, v1, v17

    aput-object v61, v1, v31

    aput-object v62, v1, v32

    aput-object v63, v1, v34

    aput-object v64, v1, v18

    aput-object v65, v1, v35

    aput-object v66, v1, v38

    aput-object v67, v1, v39

    aput-object v68, v1, v41

    const/16 v3, 0x13

    aput-object v69, v1, v3

    const/16 v3, 0x14

    aput-object v70, v1, v3

    const/16 v3, 0x15

    aput-object v71, v1, v3

    const/16 v3, 0x16

    aput-object v72, v1, v3

    aput-object v73, v1, v81

    const/16 v3, 0x18

    aput-object v75, v1, v3

    const/16 v3, 0x19

    aput-object v76, v1, v3

    aput-object v78, v1, v42

    const/16 v3, 0x1b

    aput-object v79, v1, v3

    const/16 v3, 0x1c

    aput-object v80, v1, v3

    const/16 v3, 0x1d

    aput-object v82, v1, v3

    const/16 v3, 0x1e

    aput-object v83, v1, v3

    const/16 v3, 0x1f

    aput-object v84, v1, v3

    const/16 v3, 0x20

    aput-object v85, v1, v3

    const/16 v3, 0x21

    aput-object v86, v1, v3

    const/16 v3, 0x22

    aput-object v87, v1, v3

    const/16 v3, 0x23

    aput-object v88, v1, v3

    const/16 v3, 0x24

    aput-object v89, v1, v3

    const/16 v3, 0x25

    aput-object v90, v1, v3

    const/16 v3, 0x26

    aput-object v92, v1, v3

    const/16 v3, 0x27

    aput-object v93, v1, v3

    const/16 v3, 0x28

    aput-object v96, v1, v3

    const/16 v3, 0x29

    aput-object v94, v1, v3

    const/16 v3, 0x2a

    aput-object v95, v1, v3

    const/16 v3, 0x2b

    aput-object v126, v1, v3

    const/16 v3, 0x2c

    aput-object v97, v1, v3

    const/16 v3, 0x2d

    aput-object v98, v1, v3

    const/16 v3, 0x2e

    aput-object v99, v1, v3

    const/16 v3, 0x2f

    aput-object v100, v1, v3

    const/16 v3, 0x30

    aput-object v101, v1, v3

    const/16 v3, 0x31

    aput-object v102, v1, v3

    const/16 v3, 0x32

    aput-object v103, v1, v3

    const/16 v3, 0x33

    aput-object v104, v1, v3

    const/16 v3, 0x34

    aput-object v105, v1, v3

    const/16 v3, 0x35

    aput-object v106, v1, v3

    const/16 v3, 0x36

    aput-object v107, v1, v3

    const/16 v3, 0x37

    aput-object v108, v1, v3

    const/16 v3, 0x38

    aput-object v109, v1, v3

    const/16 v3, 0x39

    aput-object v110, v1, v3

    const/16 v3, 0x3a

    aput-object v111, v1, v3

    const/16 v3, 0x3b

    aput-object v112, v1, v3

    const/16 v3, 0x3c

    aput-object v113, v1, v3

    const/16 v3, 0x3d

    aput-object v114, v1, v3

    const/16 v3, 0x3e

    aput-object v115, v1, v3

    const/16 v3, 0x3f

    aput-object v116, v1, v3

    const/16 v3, 0x40

    aput-object v117, v1, v3

    const/16 v3, 0x41

    aput-object v118, v1, v3

    const/16 v3, 0x42

    aput-object v119, v1, v3

    const/16 v3, 0x43

    aput-object v120, v1, v3

    const/16 v3, 0x44

    aput-object v121, v1, v3

    const/16 v3, 0x45

    aput-object v122, v1, v3

    const/16 v3, 0x46

    aput-object v123, v1, v3

    const/16 v3, 0x47

    aput-object v124, v1, v3

    const/16 v3, 0x48

    aput-object v125, v1, v3

    const/16 v3, 0x49

    aput-object v9, v1, v3

    .line 34
    new-instance v3, LP/d;

    const-string v9, "GPSVersionID"

    move/from16 v15, v16

    const/4 v13, 0x1

    invoke-direct {v3, v9, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSLatitudeRef"

    move-object/from16 v49, v1

    const/4 v1, 0x2

    invoke-direct {v9, v15, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "GPSLatitude"

    move-object/from16 v50, v3

    move-object/from16 v51, v9

    const/4 v3, 0x5

    const/16 v9, 0xa

    invoke-direct {v13, v1, v3, v9, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v15, LP/d;

    const-string v3, "GPSLongitudeRef"

    const/4 v9, 0x3

    invoke-direct {v15, v3, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "GPSLongitude"

    move-object/from16 v53, v13

    move-object/from16 v54, v15

    const/4 v9, 0x4

    const/4 v13, 0x5

    const/16 v15, 0xa

    invoke-direct {v1, v9, v13, v15, v3}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v3, LP/d;

    const-string v9, "GPSAltitudeRef"

    const/4 v15, 0x1

    invoke-direct {v3, v9, v13, v15}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSAltitude"

    move-object/from16 v55, v1

    const/4 v1, 0x6

    invoke-direct {v9, v15, v1, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "GPSTimeStamp"

    move-object/from16 v56, v3

    const/4 v3, 0x7

    invoke-direct {v1, v15, v3, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v13, "GPSSatellites"

    move-object/from16 v57, v1

    move/from16 v15, v19

    const/4 v1, 0x2

    invoke-direct {v3, v13, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v13, LP/d;

    const-string v15, "GPSStatus"

    move-object/from16 v58, v3

    move/from16 v3, v44

    invoke-direct {v13, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSMeasureMode"

    move-object/from16 v59, v9

    const/16 v9, 0xa

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSDOP"

    move-object/from16 v60, v3

    move/from16 v3, v31

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSSpeedRef"

    move-object/from16 v61, v9

    move/from16 v9, v32

    const/4 v1, 0x2

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSSpeed"

    move-object/from16 v62, v3

    move/from16 v3, v34

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSTrackRef"

    move-object/from16 v63, v9

    move/from16 v9, v18

    const/4 v1, 0x2

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSTrack"

    move-object/from16 v64, v3

    move/from16 v3, v35

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSImgDirectionRef"

    move-object/from16 v65, v9

    move/from16 v9, v38

    const/4 v1, 0x2

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSImgDirection"

    move-object/from16 v66, v3

    move/from16 v3, v39

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSMapDatum"

    move-object/from16 v67, v9

    move/from16 v9, v41

    const/4 v1, 0x2

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSDestLatitudeRef"

    move-object/from16 v68, v3

    const/16 v3, 0x13

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSDestLatitude"

    const/16 v1, 0x14

    move-object/from16 v69, v9

    const/4 v9, 0x5

    invoke-direct {v3, v15, v1, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "GPSDestLongitudeRef"

    const/16 v9, 0x15

    move-object/from16 v70, v3

    const/4 v3, 0x2

    invoke-direct {v1, v15, v9, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSDestLongitude"

    const/16 v3, 0x16

    move-object/from16 v71, v1

    const/4 v1, 0x5

    invoke-direct {v9, v15, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "GPSDestBearingRef"

    move-object/from16 v72, v9

    move/from16 v9, v81

    const/4 v1, 0x2

    invoke-direct {v3, v15, v9, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSDestBearing"

    const/16 v1, 0x18

    move-object/from16 v73, v3

    const/4 v3, 0x5

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "GPSDestDistanceRef"

    const/16 v3, 0x19

    move-object/from16 v75, v9

    const/4 v9, 0x2

    invoke-direct {v1, v15, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "GPSDestDistance"

    move-object/from16 v76, v1

    move/from16 v1, v42

    const/4 v15, 0x5

    invoke-direct {v3, v9, v1, v15}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v9, "GPSProcessingMethod"

    const/16 v15, 0x1b

    move-object/from16 v78, v3

    const/4 v3, 0x7

    invoke-direct {v1, v9, v15, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSAreaInformation"

    move-object/from16 v79, v1

    const/16 v1, 0x1c

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "GPSDateStamp"

    const/16 v15, 0x1d

    move-object/from16 v80, v9

    const/4 v9, 0x2

    invoke-direct {v1, v3, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v9, "GPSDifferential"

    const/16 v15, 0x1e

    move-object/from16 v82, v1

    const/4 v1, 0x3

    invoke-direct {v3, v9, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v9, LP/d;

    const-string v15, "GPSHPositioningError"

    move/from16 v37, v1

    const/16 v1, 0x1f

    move-object/from16 v83, v3

    const/4 v3, 0x5

    invoke-direct {v9, v15, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    const/16 v1, 0x20

    new-array v1, v1, [LP/d;

    const/16 v16, 0x0

    aput-object v50, v1, v16

    const/16 v21, 0x1

    aput-object v51, v1, v21

    const/16 v27, 0x2

    aput-object v53, v1, v27

    aput-object v54, v1, v37

    const/16 v29, 0x4

    aput-object v55, v1, v29

    aput-object v56, v1, v3

    const/16 v24, 0x6

    aput-object v59, v1, v24

    const/16 v22, 0x7

    aput-object v57, v1, v22

    const/16 v19, 0x8

    aput-object v58, v1, v19

    const/16 v44, 0x9

    aput-object v13, v1, v44

    const/16 v17, 0xa

    aput-object v60, v1, v17

    const/16 v31, 0xb

    aput-object v61, v1, v31

    const/16 v32, 0xc

    aput-object v62, v1, v32

    const/16 v34, 0xd

    aput-object v63, v1, v34

    const/16 v18, 0xe

    aput-object v64, v1, v18

    const/16 v35, 0xf

    aput-object v65, v1, v35

    const/16 v38, 0x10

    aput-object v66, v1, v38

    const/16 v39, 0x11

    aput-object v67, v1, v39

    const/16 v41, 0x12

    aput-object v68, v1, v41

    const/16 v3, 0x13

    aput-object v69, v1, v3

    const/16 v3, 0x14

    aput-object v70, v1, v3

    const/16 v3, 0x15

    aput-object v71, v1, v3

    const/16 v3, 0x16

    aput-object v72, v1, v3

    const/16 v81, 0x17

    aput-object v73, v1, v81

    const/16 v3, 0x18

    aput-object v75, v1, v3

    const/16 v3, 0x19

    aput-object v76, v1, v3

    const/16 v42, 0x1a

    aput-object v78, v1, v42

    const/16 v3, 0x1b

    aput-object v79, v1, v3

    const/16 v3, 0x1c

    aput-object v80, v1, v3

    const/16 v3, 0x1d

    aput-object v82, v1, v3

    const/16 v3, 0x1e

    aput-object v83, v1, v3

    const/16 v3, 0x1f

    aput-object v9, v1, v3

    .line 35
    new-instance v3, LP/d;

    const-string v9, "InteroperabilityIndex"

    const/4 v13, 0x1

    const/4 v15, 0x2

    invoke-direct {v3, v9, v13, v15}, LP/d;-><init>(Ljava/lang/String;II)V

    new-array v9, v13, [LP/d;

    const/16 v16, 0x0

    aput-object v3, v9, v16

    .line 36
    new-instance v3, LP/d;

    const/4 v13, 0x4

    const/16 v15, 0xfe

    invoke-direct {v3, v10, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v10, LP/d;

    const/16 v15, 0xff

    invoke-direct {v10, v2, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v15, "ThumbnailImageWidth"

    move-object/from16 v20, v1

    move-object/from16 v23, v3

    const/4 v1, 0x3

    const/16 v3, 0x100

    invoke-direct {v2, v3, v1, v13, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v3, LP/d;

    const-string v15, "ThumbnailImageLength"

    move-object/from16 v50, v2

    const/16 v2, 0x101

    invoke-direct {v3, v2, v1, v13, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v2, LP/d;

    const/16 v13, 0x102

    invoke-direct {v2, v4, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v4, LP/d;

    const/16 v13, 0x103

    invoke-direct {v4, v5, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v5, LP/d;

    const/16 v13, 0x106

    invoke-direct {v5, v8, v13, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v8, LP/d;

    const/4 v13, 0x2

    const/16 v15, 0x10e

    invoke-direct {v8, v0, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const/16 v15, 0x10f

    invoke-direct {v0, v11, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v11, LP/d;

    const/16 v15, 0x110

    invoke-direct {v11, v7, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v7, LP/d;

    const/4 v13, 0x4

    const/16 v15, 0x111

    invoke-direct {v7, v15, v1, v13, v14}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v13, LP/d;

    const-string v15, "ThumbnailOrientation"

    move-object/from16 v33, v0

    const/16 v0, 0x112

    invoke-direct {v13, v15, v0, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v15, "SamplesPerPixel"

    move-object/from16 v36, v2

    const/16 v2, 0x115

    invoke-direct {v0, v15, v2, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v15, "RowsPerStrip"

    move-object/from16 v40, v0

    const/16 v0, 0x116

    move-object/from16 v43, v3

    const/4 v3, 0x4

    invoke-direct {v2, v0, v1, v3, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v0, LP/d;

    const-string v15, "StripByteCounts"

    move-object/from16 v51, v2

    const/16 v2, 0x117

    invoke-direct {v0, v2, v1, v3, v15}, LP/d;-><init>(IIILjava/lang/String;)V

    new-instance v1, LP/d;

    const-string v2, "XResolution"

    const/16 v3, 0x11a

    const/4 v15, 0x5

    invoke-direct {v1, v2, v3, v15}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v3, "YResolution"

    move-object/from16 v53, v0

    const/16 v0, 0x11b

    invoke-direct {v2, v3, v0, v15}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v3, "PlanarConfiguration"

    const/16 v15, 0x11c

    move-object/from16 v54, v1

    const/4 v1, 0x3

    invoke-direct {v0, v3, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const-string v15, "ResolutionUnit"

    move-object/from16 v55, v0

    const/16 v0, 0x128

    invoke-direct {v3, v15, v0, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v15, "TransferFunction"

    move-object/from16 v56, v2

    const/16 v2, 0x12d

    invoke-direct {v0, v15, v2, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v2, "Software"

    const/16 v15, 0x131

    move-object/from16 v57, v0

    const/4 v0, 0x2

    invoke-direct {v1, v2, v15, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v15, "DateTime"

    move-object/from16 v58, v1

    const/16 v1, 0x132

    invoke-direct {v2, v15, v1, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v15, "Artist"

    move-object/from16 v59, v2

    const/16 v2, 0x13b

    invoke-direct {v1, v15, v2, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v2, "WhitePoint"

    const/16 v15, 0x13e

    move-object/from16 v60, v1

    const/4 v1, 0x5

    invoke-direct {v0, v2, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v15, "PrimaryChromaticities"

    move-object/from16 v61, v0

    const/16 v0, 0x13f

    invoke-direct {v2, v15, v0, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const/4 v1, 0x4

    const/16 v15, 0x14a

    invoke-direct {v0, v6, v15, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v15, LP/d;

    move-object/from16 v62, v0

    const-string v0, "JPEGInterchangeFormat"

    move-object/from16 v63, v2

    const/16 v2, 0x201

    invoke-direct {v15, v0, v2, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v2, "JPEGInterchangeFormatLength"

    move-object/from16 v64, v3

    const/16 v3, 0x202

    invoke-direct {v0, v2, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v2, "YCbCrCoefficients"

    const/16 v3, 0x211

    move-object/from16 v65, v0

    const/4 v0, 0x5

    invoke-direct {v1, v2, v3, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v2, "YCbCrSubSampling"

    const/16 v3, 0x212

    move-object/from16 v66, v1

    const/4 v1, 0x3

    invoke-direct {v0, v2, v3, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v3, "YCbCrPositioning"

    move-object/from16 v67, v0

    const/16 v0, 0x213

    invoke-direct {v2, v3, v0, v1}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v1, "ReferenceBlackWhite"

    const/16 v3, 0x214

    move-object/from16 v68, v2

    const/4 v2, 0x5

    invoke-direct {v0, v1, v3, v2}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v2, "Copyright"

    const v3, 0x8298

    move-object/from16 v69, v0

    const/4 v0, 0x2

    invoke-direct {v1, v2, v3, v0}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const v2, 0x8769

    const/4 v3, 0x4

    invoke-direct {v0, v12, v2, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    move-object/from16 v70, v0

    move-object/from16 v71, v1

    move-object/from16 v0, v91

    const v1, 0x8825

    invoke-direct {v2, v0, v1, v3}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v1, LP/d;

    const-string v3, "DNGVersion"

    move-object/from16 v72, v2

    const v2, 0xc612

    move-object/from16 v73, v4

    const/4 v4, 0x1

    invoke-direct {v1, v3, v2, v4}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v3, "DefaultCropSize"

    move/from16 v21, v4

    const v4, 0xc620

    move-object/from16 v75, v1

    move-object/from16 v76, v5

    const/4 v1, 0x3

    const/4 v5, 0x4

    invoke-direct {v2, v4, v1, v5, v3}, LP/d;-><init>(IIILjava/lang/String;)V

    const/16 v3, 0x25

    new-array v3, v3, [LP/d;

    const/16 v16, 0x0

    aput-object v23, v3, v16

    aput-object v10, v3, v21

    const/16 v27, 0x2

    aput-object v50, v3, v27

    aput-object v43, v3, v1

    aput-object v36, v3, v5

    const/16 v25, 0x5

    aput-object v73, v3, v25

    const/16 v24, 0x6

    aput-object v76, v3, v24

    const/16 v22, 0x7

    aput-object v8, v3, v22

    const/16 v19, 0x8

    aput-object v33, v3, v19

    const/16 v44, 0x9

    aput-object v11, v3, v44

    const/16 v17, 0xa

    aput-object v7, v3, v17

    const/16 v31, 0xb

    aput-object v13, v3, v31

    const/16 v32, 0xc

    aput-object v40, v3, v32

    const/16 v34, 0xd

    aput-object v51, v3, v34

    const/16 v18, 0xe

    aput-object v53, v3, v18

    const/16 v35, 0xf

    aput-object v54, v3, v35

    const/16 v38, 0x10

    aput-object v56, v3, v38

    const/16 v39, 0x11

    aput-object v55, v3, v39

    const/16 v41, 0x12

    aput-object v64, v3, v41

    const/16 v1, 0x13

    aput-object v57, v3, v1

    const/16 v1, 0x14

    aput-object v58, v3, v1

    const/16 v1, 0x15

    aput-object v59, v3, v1

    const/16 v1, 0x16

    aput-object v60, v3, v1

    const/16 v81, 0x17

    aput-object v61, v3, v81

    const/16 v1, 0x18

    aput-object v63, v3, v1

    const/16 v1, 0x19

    aput-object v62, v3, v1

    const/16 v42, 0x1a

    aput-object v15, v3, v42

    const/16 v1, 0x1b

    aput-object v65, v3, v1

    const/16 v1, 0x1c

    aput-object v66, v3, v1

    const/16 v1, 0x1d

    aput-object v67, v3, v1

    const/16 v1, 0x1e

    aput-object v68, v3, v1

    const/16 v1, 0x1f

    aput-object v69, v3, v1

    const/16 v1, 0x20

    aput-object v71, v3, v1

    const/16 v1, 0x21

    aput-object v70, v3, v1

    const/16 v1, 0x22

    aput-object v72, v3, v1

    const/16 v1, 0x23

    aput-object v75, v3, v1

    const/16 v1, 0x24

    aput-object v2, v3, v1

    .line 37
    new-instance v1, LP/d;

    const/4 v13, 0x3

    const/16 v15, 0x111

    invoke-direct {v1, v14, v15, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    sput-object v1, LP/g;->E:LP/d;

    .line 38
    new-instance v1, LP/d;

    const-string v2, "ThumbnailImage"

    const/16 v4, 0x100

    const/4 v13, 0x7

    invoke-direct {v1, v2, v4, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const-string v4, "CameraSettingsIFDPointer"

    const/16 v5, 0x2020

    const/4 v13, 0x4

    invoke-direct {v2, v4, v5, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v4, LP/d;

    const-string v5, "ImageProcessingIFDPointer"

    const/16 v7, 0x2040

    invoke-direct {v4, v5, v7, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    const/4 v5, 0x3

    new-array v7, v5, [LP/d;

    const/16 v16, 0x0

    aput-object v1, v7, v16

    const/4 v1, 0x1

    aput-object v2, v7, v1

    const/4 v15, 0x2

    aput-object v4, v7, v15

    .line 39
    new-instance v2, LP/d;

    const-string v4, "PreviewImageStart"

    const/16 v5, 0x101

    invoke-direct {v2, v4, v5, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v4, LP/d;

    const-string v5, "PreviewImageLength"

    const/16 v8, 0x102

    invoke-direct {v4, v5, v8, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-array v5, v15, [LP/d;

    aput-object v2, v5, v16

    aput-object v4, v5, v1

    .line 40
    new-instance v2, LP/d;

    const-string v4, "AspectFrame"

    const/16 v8, 0x1113

    const/4 v13, 0x3

    invoke-direct {v2, v4, v8, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-array v4, v1, [LP/d;

    aput-object v2, v4, v16

    .line 41
    new-instance v2, LP/d;

    const-string v8, "ColorSpace"

    const/16 v10, 0x37

    invoke-direct {v2, v8, v10, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-array v8, v1, [LP/d;

    aput-object v2, v8, v16

    const/16 v15, 0xa

    .line 42
    new-array v2, v15, [[LP/d;

    aput-object v46, v2, v16

    aput-object v49, v2, v1

    const/16 v27, 0x2

    aput-object v20, v2, v27

    aput-object v9, v2, v13

    const/4 v9, 0x4

    aput-object v3, v2, v9

    const/16 v25, 0x5

    aput-object v46, v2, v25

    const/16 v24, 0x6

    aput-object v7, v2, v24

    const/16 v22, 0x7

    aput-object v5, v2, v22

    const/16 v19, 0x8

    aput-object v4, v2, v19

    const/16 v44, 0x9

    aput-object v8, v2, v44

    sput-object v2, LP/g;->F:[[LP/d;

    .line 43
    new-instance v1, LP/d;

    const/16 v15, 0x14a

    invoke-direct {v1, v6, v15, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v2, LP/d;

    const v3, 0x8769

    invoke-direct {v2, v12, v3, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v3, LP/d;

    const v4, 0x8825

    invoke-direct {v3, v0, v4, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v0, LP/d;

    const-string v4, "InteroperabilityIFDPointer"

    const v5, 0xa005

    invoke-direct {v0, v4, v5, v9}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v4, LP/d;

    const-string v5, "CameraSettingsIFDPointer"

    const/16 v6, 0x2020

    const/4 v13, 0x1

    invoke-direct {v4, v5, v6, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    new-instance v5, LP/d;

    const-string v6, "ImageProcessingIFDPointer"

    const/16 v7, 0x2040

    invoke-direct {v5, v6, v7, v13}, LP/d;-><init>(Ljava/lang/String;II)V

    const/4 v6, 0x6

    new-array v6, v6, [LP/d;

    const/16 v16, 0x0

    aput-object v1, v6, v16

    aput-object v2, v6, v13

    const/16 v27, 0x2

    aput-object v3, v6, v27

    const/16 v37, 0x3

    aput-object v0, v6, v37

    const/16 v29, 0x4

    aput-object v4, v6, v29

    const/16 v25, 0x5

    aput-object v5, v6, v25

    sput-object v6, LP/g;->G:[LP/d;

    const/16 v9, 0xa

    .line 44
    new-array v0, v9, [Ljava/util/HashMap;

    sput-object v0, LP/g;->H:[Ljava/util/HashMap;

    .line 45
    new-array v0, v9, [Ljava/util/HashMap;

    sput-object v0, LP/g;->I:[Ljava/util/HashMap;

    .line 46
    new-instance v0, Ljava/util/HashSet;

    const-string v1, "ExposureTime"

    const-string v2, "SubjectDistance"

    const-string v3, "FNumber"

    const-string v4, "DigitalZoomRatio"

    filled-new-array {v3, v4, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    .line 47
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 48
    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    move-result-object v0

    sput-object v0, LP/g;->J:Ljava/util/Set;

    .line 49
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, LP/g;->K:Ljava/util/HashMap;

    .line 50
    const-string v0, "US-ASCII"

    invoke-static {v0}, Ljava/nio/charset/Charset;->forName(Ljava/lang/String;)Ljava/nio/charset/Charset;

    move-result-object v0

    sput-object v0, LP/g;->L:Ljava/nio/charset/Charset;

    .line 51
    const-string v1, "Exif\u0000\u0000"

    invoke-virtual {v1, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v1

    sput-object v1, LP/g;->M:[B

    .line 52
    const-string v1, "http://ns.adobe.com/xap/1.0/\u0000"

    .line 53
    invoke-virtual {v1, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v0

    sput-object v0, LP/g;->N:[B

    .line 54
    new-instance v0, Ljava/text/SimpleDateFormat;

    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    const-string v2, "yyyy:MM:dd HH:mm:ss"

    invoke-direct {v0, v2, v1}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 55
    const-string v2, "UTC"

    invoke-static {v2}, Ljava/util/TimeZone;->getTimeZone(Ljava/lang/String;)Ljava/util/TimeZone;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/text/DateFormat;->setTimeZone(Ljava/util/TimeZone;)V

    .line 56
    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v2, "yyyy-MM-dd HH:mm:ss"

    invoke-direct {v0, v2, v1}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 57
    const-string v1, "UTC"

    invoke-static {v1}, Ljava/util/TimeZone;->getTimeZone(Ljava/lang/String;)Ljava/util/TimeZone;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/text/DateFormat;->setTimeZone(Ljava/util/TimeZone;)V

    const/4 v15, 0x0

    .line 58
    :goto_0
    sget-object v0, LP/g;->F:[[LP/d;

    array-length v1, v0

    if-ge v15, v1, :cond_1

    .line 59
    sget-object v1, LP/g;->H:[Ljava/util/HashMap;

    new-instance v2, Ljava/util/HashMap;

    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    aput-object v2, v1, v15

    .line 60
    sget-object v1, LP/g;->I:[Ljava/util/HashMap;

    new-instance v2, Ljava/util/HashMap;

    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    aput-object v2, v1, v15

    .line 61
    aget-object v0, v0, v15

    array-length v1, v0

    const/4 v2, 0x0

    :goto_1
    if-ge v2, v1, :cond_0

    aget-object v3, v0, v2

    .line 62
    sget-object v4, LP/g;->H:[Ljava/util/HashMap;

    aget-object v4, v4, v15

    iget v5, v3, LP/d;->a:I

    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-virtual {v4, v5, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    sget-object v4, LP/g;->I:[Ljava/util/HashMap;

    aget-object v4, v4, v15

    iget-object v5, v3, LP/d;->b:Ljava/lang/String;

    invoke-virtual {v4, v5, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    add-int/lit8 v2, v2, 0x1

    goto :goto_1

    :cond_0
    add-int/lit8 v15, v15, 0x1

    goto :goto_0

    .line 64
    :cond_1
    sget-object v0, LP/g;->K:Ljava/util/HashMap;

    sget-object v1, LP/g;->G:[LP/d;

    const/16 v16, 0x0

    aget-object v2, v1, v16

    iget v2, v2, LP/d;->a:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v77

    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v21, 0x1

    .line 65
    aget-object v2, v1, v21

    iget v2, v2, LP/d;->a:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v74

    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v27, 0x2

    .line 66
    aget-object v2, v1, v27

    iget v2, v2, LP/d;->a:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v52

    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v37, 0x3

    .line 67
    aget-object v2, v1, v37

    iget v2, v2, LP/d;->a:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v48

    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v29, 0x4

    .line 68
    aget-object v2, v1, v29

    iget v2, v2, LP/d;->a:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v47

    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v25, 0x5

    .line 69
    aget-object v1, v1, v25

    iget v1, v1, LP/d;->a:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    move-object/from16 v2, v45

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    const-string v0, ".*[1-9].*"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 71
    const-string v0, "^(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 72
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 73
    const-string v0, "^(\\d{4}):(\\d{2}):(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 74
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 75
    const-string v0, "^(\\d{4})-(\\d{2})-(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 76
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    return-void

    nop

    :array_0
    .array-data 1
        -0x1t
        -0x28t
        -0x1t
    .end array-data

    :array_1
    .array-data 1
        0x66t
        0x74t
        0x79t
        0x70t
    .end array-data

    :array_2
    .array-data 1
        0x6dt
        0x69t
        0x66t
        0x31t
    .end array-data

    :array_3
    .array-data 1
        0x68t
        0x65t
        0x69t
        0x63t
    .end array-data

    :array_4
    .array-data 1
        0x61t
        0x76t
        0x69t
        0x66t
    .end array-data

    :array_5
    .array-data 1
        0x61t
        0x76t
        0x69t
        0x73t
    .end array-data

    :array_6
    .array-data 1
        0x4ft
        0x4ct
        0x59t
        0x4dt
        0x50t
        0x0t
    .end array-data

    nop

    :array_7
    .array-data 1
        0x4ft
        0x4ct
        0x59t
        0x4dt
        0x50t
        0x55t
        0x53t
        0x0t
        0x49t
        0x49t
    .end array-data

    nop

    :array_8
    .array-data 1
        -0x77t
        0x50t
        0x4et
        0x47t
        0xdt
        0xat
        0x1at
        0xat
    .end array-data

    :array_9
    .array-data 1
        0x52t
        0x49t
        0x46t
        0x46t
    .end array-data

    :array_a
    .array-data 1
        0x57t
        0x45t
        0x42t
        0x50t
    .end array-data

    :array_b
    .array-data 1
        0x45t
        0x58t
        0x49t
        0x46t
    .end array-data

    :array_c
    .array-data 4
        0x0
        0x1
        0x1
        0x2
        0x4
        0x8
        0x1
        0x1
        0x2
        0x4
        0x8
        0x4
        0x8
        0x1
    .end array-data

    :array_d
    .array-data 1
        0x41t
        0x53t
        0x43t
        0x49t
        0x49t
        0x0t
        0x0t
        0x0t
    .end array-data
.end method

.method public constructor <init>(Ljava/io/ByteArrayInputStream;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, LP/g;->F:[[LP/d;

    .line 5
    .line 6
    array-length v1, v0

    .line 7
    new-array v1, v1, [Ljava/util/HashMap;

    .line 8
    .line 9
    iput-object v1, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 10
    .line 11
    new-instance v1, Ljava/util/HashSet;

    .line 12
    .line 13
    array-length v2, v0

    .line 14
    invoke-direct {v1, v2}, Ljava/util/HashSet;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, LP/g;->d:Ljava/util/HashSet;

    .line 18
    .line 19
    sget-object v1, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 20
    .line 21
    iput-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    iput-object v1, p0, LP/g;->a:Ljava/io/FileDescriptor;

    .line 25
    .line 26
    sget-boolean v1, LP/g;->l:Z

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    move v3, v2

    .line 30
    :goto_0
    :try_start_0
    array-length v4, v0

    .line 31
    if-ge v3, v4, :cond_0

    .line 32
    .line 33
    iget-object v4, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 34
    .line 35
    new-instance v5, Ljava/util/HashMap;

    .line 36
    .line 37
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 38
    .line 39
    .line 40
    aput-object v5, v4, v3

    .line 41
    .line 42
    add-int/lit8 v3, v3, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :catchall_0
    move-exception p1

    .line 46
    goto/16 :goto_7

    .line 47
    .line 48
    :catch_0
    move-exception p1

    .line 49
    goto/16 :goto_6

    .line 50
    .line 51
    :catch_1
    move-exception p1

    .line 52
    goto/16 :goto_6

    .line 53
    .line 54
    :cond_0
    new-instance v0, Ljava/io/BufferedInputStream;

    .line 55
    .line 56
    const/16 v3, 0x1388

    .line 57
    .line 58
    invoke-direct {v0, p1, v3}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;I)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0, v0}, LP/g;->f(Ljava/io/BufferedInputStream;)I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    iput p1, p0, LP/g;->b:I

    .line 66
    .line 67
    const/16 v3, 0xe

    .line 68
    .line 69
    const/16 v4, 0xd

    .line 70
    .line 71
    const/16 v5, 0x9

    .line 72
    .line 73
    const/4 v6, 0x4

    .line 74
    if-eq p1, v6, :cond_6

    .line 75
    .line 76
    if-eq p1, v5, :cond_6

    .line 77
    .line 78
    if-eq p1, v4, :cond_6

    .line 79
    .line 80
    if-ne p1, v3, :cond_1

    .line 81
    .line 82
    goto :goto_3

    .line 83
    :cond_1
    new-instance p1, LP/f;

    .line 84
    .line 85
    invoke-direct {p1, v0}, LP/f;-><init>(Ljava/io/InputStream;)V

    .line 86
    .line 87
    .line 88
    iget v0, p0, LP/g;->b:I

    .line 89
    .line 90
    const/16 v2, 0xc

    .line 91
    .line 92
    if-eq v0, v2, :cond_5

    .line 93
    .line 94
    const/16 v2, 0xf

    .line 95
    .line 96
    if-ne v0, v2, :cond_2

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_2
    const/4 v2, 0x7

    .line 100
    if-ne v0, v2, :cond_3

    .line 101
    .line 102
    invoke-virtual {p0, p1}, LP/g;->g(LP/f;)V

    .line 103
    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_3
    const/16 v2, 0xa

    .line 107
    .line 108
    if-ne v0, v2, :cond_4

    .line 109
    .line 110
    invoke-virtual {p0, p1}, LP/g;->k(LP/f;)V

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_4
    invoke-virtual {p0, p1}, LP/g;->j(LP/f;)V

    .line 115
    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_5
    :goto_1
    invoke-virtual {p0, p1, v0}, LP/g;->d(LP/f;I)V

    .line 119
    .line 120
    .line 121
    :goto_2
    iget v0, p0, LP/g;->g:I

    .line 122
    .line 123
    int-to-long v2, v0

    .line 124
    invoke-virtual {p1, v2, v3}, LP/f;->b(J)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {p0, p1}, LP/g;->u(LP/b;)V

    .line 128
    .line 129
    .line 130
    goto :goto_4

    .line 131
    :cond_6
    :goto_3
    new-instance p1, LP/b;

    .line 132
    .line 133
    invoke-direct {p1, v0}, LP/b;-><init>(Ljava/io/InputStream;)V

    .line 134
    .line 135
    .line 136
    iget v0, p0, LP/g;->b:I

    .line 137
    .line 138
    if-ne v0, v6, :cond_7

    .line 139
    .line 140
    invoke-virtual {p0, p1, v2, v2}, LP/g;->e(LP/b;II)V

    .line 141
    .line 142
    .line 143
    goto :goto_4

    .line 144
    :cond_7
    if-ne v0, v4, :cond_8

    .line 145
    .line 146
    invoke-virtual {p0, p1}, LP/g;->h(LP/b;)V

    .line 147
    .line 148
    .line 149
    goto :goto_4

    .line 150
    :cond_8
    if-ne v0, v5, :cond_9

    .line 151
    .line 152
    invoke-virtual {p0, p1}, LP/g;->i(LP/b;)V

    .line 153
    .line 154
    .line 155
    goto :goto_4

    .line 156
    :cond_9
    if-ne v0, v3, :cond_a

    .line 157
    .line 158
    invoke-virtual {p0, p1}, LP/g;->l(LP/b;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 159
    .line 160
    .line 161
    :cond_a
    :goto_4
    invoke-virtual {p0}, LP/g;->a()V

    .line 162
    .line 163
    .line 164
    if-eqz v1, :cond_d

    .line 165
    .line 166
    :goto_5
    invoke-virtual {p0}, LP/g;->p()V

    .line 167
    .line 168
    .line 169
    goto :goto_9

    .line 170
    :goto_6
    if-eqz v1, :cond_c

    .line 171
    .line 172
    :try_start_1
    const-string v0, "ExifInterface"

    .line 173
    .line 174
    const-string v2, "Invalid image: ExifInterface got an unsupported image format file (ExifInterface supports JPEG and some RAW image formats only) or a corrupted JPEG file to ExifInterface."

    .line 175
    .line 176
    invoke-static {v0, v2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 177
    .line 178
    .line 179
    goto :goto_8

    .line 180
    :goto_7
    invoke-virtual {p0}, LP/g;->a()V

    .line 181
    .line 182
    .line 183
    if-eqz v1, :cond_b

    .line 184
    .line 185
    invoke-virtual {p0}, LP/g;->p()V

    .line 186
    .line 187
    .line 188
    :cond_b
    throw p1

    .line 189
    :cond_c
    :goto_8
    invoke-virtual {p0}, LP/g;->a()V

    .line 190
    .line 191
    .line 192
    if-eqz v1, :cond_d

    .line 193
    .line 194
    goto :goto_5

    .line 195
    :cond_d
    :goto_9
    return-void
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public static q(LP/b;)Ljava/nio/ByteOrder;
    .locals 3

    .line 1
    invoke-virtual {p0}, LP/b;->readShort()S

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/16 v0, 0x4949

    .line 6
    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/16 v0, 0x4d4d

    .line 10
    .line 11
    if-ne p0, v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 14
    .line 15
    return-object p0

    .line 16
    :cond_0
    new-instance v0, Ljava/io/IOException;

    .line 17
    .line 18
    new-instance v1, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    const-string v2, "Invalid byte order: "

    .line 21
    .line 22
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw v0

    .line 40
    :cond_1
    sget-object p0, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 41
    .line 42
    return-object p0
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method


# virtual methods
.method public final a()V
    .locals 8

    .line 1
    const-string v0, "DateTimeOriginal"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    iget-object v2, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    const-string v3, "DateTime"

    .line 13
    .line 14
    invoke-virtual {p0, v3}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    if-nez v4, :cond_0

    .line 19
    .line 20
    aget-object v4, v2, v1

    .line 21
    .line 22
    const-string v5, "\u0000"

    .line 23
    .line 24
    invoke-virtual {v0, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sget-object v5, LP/g;->L:Ljava/nio/charset/Charset;

    .line 29
    .line 30
    invoke-virtual {v0, v5}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    new-instance v5, LP/c;

    .line 35
    .line 36
    const/4 v6, 0x2

    .line 37
    array-length v7, v0

    .line 38
    invoke-direct {v5, v0, v6, v7}, LP/c;-><init>([BII)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v4, v3, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    :cond_0
    const-string v0, "ImageWidth"

    .line 45
    .line 46
    invoke-virtual {p0, v0}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    const-wide/16 v4, 0x0

    .line 51
    .line 52
    if-nez v3, :cond_1

    .line 53
    .line 54
    aget-object v3, v2, v1

    .line 55
    .line 56
    iget-object v6, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 57
    .line 58
    invoke-static {v4, v5, v6}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 59
    .line 60
    .line 61
    move-result-object v6

    .line 62
    invoke-virtual {v3, v0, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    :cond_1
    const-string v0, "ImageLength"

    .line 66
    .line 67
    invoke-virtual {p0, v0}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    if-nez v3, :cond_2

    .line 72
    .line 73
    aget-object v3, v2, v1

    .line 74
    .line 75
    iget-object v6, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 76
    .line 77
    invoke-static {v4, v5, v6}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    invoke-virtual {v3, v0, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    :cond_2
    const-string v0, "Orientation"

    .line 85
    .line 86
    invoke-virtual {p0, v0}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    if-nez v3, :cond_3

    .line 91
    .line 92
    aget-object v1, v2, v1

    .line 93
    .line 94
    iget-object v3, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 95
    .line 96
    invoke-static {v4, v5, v3}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    invoke-virtual {v1, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    :cond_3
    const-string v0, "LightSource"

    .line 104
    .line 105
    invoke-virtual {p0, v0}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    if-nez v1, :cond_4

    .line 110
    .line 111
    const/4 v1, 0x1

    .line 112
    aget-object v1, v2, v1

    .line 113
    .line 114
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 115
    .line 116
    invoke-static {v4, v5, v2}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    :cond_4
    return-void
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

.method public final b(Ljava/lang/String;)Ljava/lang/String;
    .locals 9

    .line 1
    invoke-virtual {p0, p1}, LP/g;->c(Ljava/lang/String;)LP/c;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    goto/16 :goto_1

    .line 9
    .line 10
    :cond_0
    iget v2, v0, LP/c;->a:I

    .line 11
    .line 12
    const-string v3, "GPSTimeStamp"

    .line 13
    .line 14
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_4

    .line 19
    .line 20
    const/4 p1, 0x5

    .line 21
    const-string v3, "ExifInterface"

    .line 22
    .line 23
    if-eq v2, p1, :cond_1

    .line 24
    .line 25
    const/16 p1, 0xa

    .line 26
    .line 27
    if-eq v2, p1, :cond_1

    .line 28
    .line 29
    new-instance p1, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    const-string v0, "GPS Timestamp format is not rational. format="

    .line 32
    .line 33
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-static {v3, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 44
    .line 45
    .line 46
    return-object v1

    .line 47
    :cond_1
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 48
    .line 49
    invoke-virtual {v0, p1}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, [LP/e;

    .line 54
    .line 55
    if-eqz p1, :cond_3

    .line 56
    .line 57
    array-length v0, p1

    .line 58
    const/4 v2, 0x3

    .line 59
    if-eq v0, v2, :cond_2

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    const/4 v0, 0x0

    .line 63
    aget-object v1, p1, v0

    .line 64
    .line 65
    iget-wide v3, v1, LP/e;->a:J

    .line 66
    .line 67
    long-to-float v3, v3

    .line 68
    iget-wide v4, v1, LP/e;->b:J

    .line 69
    .line 70
    long-to-float v1, v4

    .line 71
    div-float/2addr v3, v1

    .line 72
    float-to-int v1, v3

    .line 73
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    const/4 v3, 0x1

    .line 78
    aget-object v4, p1, v3

    .line 79
    .line 80
    iget-wide v5, v4, LP/e;->a:J

    .line 81
    .line 82
    long-to-float v5, v5

    .line 83
    iget-wide v6, v4, LP/e;->b:J

    .line 84
    .line 85
    long-to-float v4, v6

    .line 86
    div-float/2addr v5, v4

    .line 87
    float-to-int v4, v5

    .line 88
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    const/4 v5, 0x2

    .line 93
    aget-object p1, p1, v5

    .line 94
    .line 95
    iget-wide v6, p1, LP/e;->a:J

    .line 96
    .line 97
    long-to-float v6, v6

    .line 98
    iget-wide v7, p1, LP/e;->b:J

    .line 99
    .line 100
    long-to-float p1, v7

    .line 101
    div-float/2addr v6, p1

    .line 102
    float-to-int p1, v6

    .line 103
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    new-array v2, v2, [Ljava/lang/Object;

    .line 108
    .line 109
    aput-object v1, v2, v0

    .line 110
    .line 111
    aput-object v4, v2, v3

    .line 112
    .line 113
    aput-object p1, v2, v5

    .line 114
    .line 115
    const-string p1, "%02d:%02d:%02d"

    .line 116
    .line 117
    invoke-static {p1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    return-object p1

    .line 122
    :cond_3
    :goto_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 123
    .line 124
    const-string v2, "Invalid GPS Timestamp array. array="

    .line 125
    .line 126
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-static {p1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-static {v3, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 141
    .line 142
    .line 143
    return-object v1

    .line 144
    :cond_4
    sget-object v2, LP/g;->J:Ljava/util/Set;

    .line 145
    .line 146
    invoke-interface {v2, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    if-eqz p1, :cond_5

    .line 151
    .line 152
    :try_start_0
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 153
    .line 154
    invoke-virtual {v0, p1}, LP/c;->d(Ljava/nio/ByteOrder;)D

    .line 155
    .line 156
    .line 157
    move-result-wide v2

    .line 158
    invoke-static {v2, v3}, Ljava/lang/Double;->toString(D)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 162
    return-object p1

    .line 163
    :catch_0
    :goto_1
    return-object v1

    .line 164
    :cond_5
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 165
    .line 166
    invoke-virtual {v0, p1}, LP/c;->f(Ljava/nio/ByteOrder;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    return-object p1
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final c(Ljava/lang/String;)LP/c;
    .locals 3

    .line 1
    const-string v0, "ISOSpeedRatings"

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const-string p1, "PhotographicSensitivity"

    .line 10
    .line 11
    :cond_0
    const-string v0, "Xmp"

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    iget v1, p0, LP/g;->b:I

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    if-eq v1, v2, :cond_2

    .line 23
    .line 24
    const/16 v2, 0x9

    .line 25
    .line 26
    if-eq v1, v2, :cond_1

    .line 27
    .line 28
    const/16 v2, 0xf

    .line 29
    .line 30
    if-eq v1, v2, :cond_1

    .line 31
    .line 32
    const/16 v2, 0xc

    .line 33
    .line 34
    if-eq v1, v2, :cond_1

    .line 35
    .line 36
    const/16 v2, 0xd

    .line 37
    .line 38
    if-eq v1, v2, :cond_1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v1, p0, LP/g;->k:LP/c;

    .line 42
    .line 43
    if-eqz v1, :cond_2

    .line 44
    .line 45
    return-object v1

    .line 46
    :cond_2
    :goto_0
    const/4 v1, 0x0

    .line 47
    :goto_1
    sget-object v2, LP/g;->F:[[LP/d;

    .line 48
    .line 49
    array-length v2, v2

    .line 50
    if-ge v1, v2, :cond_4

    .line 51
    .line 52
    iget-object v2, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 53
    .line 54
    aget-object v2, v2, v1

    .line 55
    .line 56
    invoke-virtual {v2, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, LP/c;

    .line 61
    .line 62
    if-eqz v2, :cond_3

    .line 63
    .line 64
    return-object v2

    .line 65
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_4
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    if-eqz p1, :cond_5

    .line 73
    .line 74
    iget-object p1, p0, LP/g;->k:LP/c;

    .line 75
    .line 76
    if-eqz p1, :cond_5

    .line 77
    .line 78
    return-object p1

    .line 79
    :cond_5
    const/4 p1, 0x0

    .line 80
    return-object p1
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final d(LP/f;I)V
    .locals 10

    .line 1
    const-string v0, "yes"

    .line 2
    .line 3
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 4
    .line 5
    const/16 v2, 0x1c

    .line 6
    .line 7
    if-lt v1, v2, :cond_e

    .line 8
    .line 9
    const/16 v2, 0xf

    .line 10
    .line 11
    const/16 v3, 0x1f

    .line 12
    .line 13
    if-ne p2, v2, :cond_1

    .line 14
    .line 15
    if-lt v1, v3, :cond_0

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 19
    .line 20
    const-string p2, "Reading EXIF from AVIF files is supported from SDK 31 and above"

    .line 21
    .line 22
    invoke-direct {p1, p2}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw p1

    .line 26
    :cond_1
    :goto_0
    new-instance p2, Landroid/media/MediaMetadataRetriever;

    .line 27
    .line 28
    invoke-direct {p2}, Landroid/media/MediaMetadataRetriever;-><init>()V

    .line 29
    .line 30
    .line 31
    :try_start_0
    new-instance v1, LP/a;

    .line 32
    .line 33
    invoke-direct {v1, p1}, LP/a;-><init>(LP/f;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p2, v1}, Landroid/media/MediaMetadataRetriever;->setDataSource(Landroid/media/MediaDataSource;)V

    .line 37
    .line 38
    .line 39
    const/16 v1, 0x21

    .line 40
    .line 41
    invoke-virtual {p2, v1}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    const/16 v2, 0x22

    .line 46
    .line 47
    invoke-virtual {p2, v2}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    const/16 v4, 0x1a

    .line 52
    .line 53
    invoke-virtual {p2, v4}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    const/16 v5, 0x11

    .line 58
    .line 59
    invoke-virtual {p2, v5}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    if-eqz v4, :cond_2

    .line 68
    .line 69
    const/16 v0, 0x1d

    .line 70
    .line 71
    invoke-virtual {p2, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const/16 v4, 0x1e

    .line 76
    .line 77
    invoke-virtual {p2, v4}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    invoke-virtual {p2, v3}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    goto :goto_1

    .line 86
    :catchall_0
    move-exception v0

    .line 87
    move-object p1, v0

    .line 88
    goto/16 :goto_5

    .line 89
    .line 90
    :catch_0
    move-exception v0

    .line 91
    move-object p1, v0

    .line 92
    goto/16 :goto_4

    .line 93
    .line 94
    :cond_2
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eqz v0, :cond_3

    .line 99
    .line 100
    const/16 v0, 0x12

    .line 101
    .line 102
    invoke-virtual {p2, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    const/16 v3, 0x13

    .line 107
    .line 108
    invoke-virtual {p2, v3}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    const/16 v3, 0x18

    .line 113
    .line 114
    invoke-virtual {p2, v3}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v3
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 118
    goto :goto_1

    .line 119
    :cond_3
    const/4 v0, 0x0

    .line 120
    move-object v3, v0

    .line 121
    move-object v4, v3

    .line 122
    :goto_1
    iget-object v5, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 123
    .line 124
    const/4 v6, 0x0

    .line 125
    if-eqz v0, :cond_4

    .line 126
    .line 127
    :try_start_1
    aget-object v7, v5, v6

    .line 128
    .line 129
    const-string v8, "ImageWidth"

    .line 130
    .line 131
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    iget-object v9, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 136
    .line 137
    invoke-static {v0, v9}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-virtual {v7, v8, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    :cond_4
    if-eqz v4, :cond_5

    .line 145
    .line 146
    aget-object v0, v5, v6

    .line 147
    .line 148
    const-string v7, "ImageLength"

    .line 149
    .line 150
    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    iget-object v8, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 155
    .line 156
    invoke-static {v4, v8}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    invoke-virtual {v0, v7, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    :cond_5
    const/4 v0, 0x6

    .line 164
    if-eqz v3, :cond_9

    .line 165
    .line 166
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    const/16 v4, 0x5a

    .line 171
    .line 172
    if-eq v3, v4, :cond_8

    .line 173
    .line 174
    const/16 v4, 0xb4

    .line 175
    .line 176
    if-eq v3, v4, :cond_7

    .line 177
    .line 178
    const/16 v4, 0x10e

    .line 179
    .line 180
    if-eq v3, v4, :cond_6

    .line 181
    .line 182
    const/4 v3, 0x1

    .line 183
    goto :goto_2

    .line 184
    :cond_6
    const/16 v3, 0x8

    .line 185
    .line 186
    goto :goto_2

    .line 187
    :cond_7
    const/4 v3, 0x3

    .line 188
    goto :goto_2

    .line 189
    :cond_8
    move v3, v0

    .line 190
    :goto_2
    aget-object v4, v5, v6

    .line 191
    .line 192
    const-string v5, "Orientation"

    .line 193
    .line 194
    iget-object v7, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 195
    .line 196
    invoke-static {v3, v7}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 197
    .line 198
    .line 199
    move-result-object v3

    .line 200
    invoke-virtual {v4, v5, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    :cond_9
    if-eqz v1, :cond_c

    .line 204
    .line 205
    if-eqz v2, :cond_c

    .line 206
    .line 207
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 212
    .line 213
    .line 214
    move-result v2

    .line 215
    if-le v2, v0, :cond_b

    .line 216
    .line 217
    int-to-long v3, v1

    .line 218
    invoke-virtual {p1, v3, v4}, LP/f;->b(J)V

    .line 219
    .line 220
    .line 221
    new-array v3, v0, [B

    .line 222
    .line 223
    invoke-virtual {p1, v3}, LP/b;->readFully([B)V

    .line 224
    .line 225
    .line 226
    add-int/2addr v1, v0

    .line 227
    add-int/lit8 v2, v2, -0x6

    .line 228
    .line 229
    sget-object v0, LP/g;->M:[B

    .line 230
    .line 231
    invoke-static {v3, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    if-eqz v0, :cond_a

    .line 236
    .line 237
    new-array v0, v2, [B

    .line 238
    .line 239
    invoke-virtual {p1, v0}, LP/b;->readFully([B)V

    .line 240
    .line 241
    .line 242
    iput v1, p0, LP/g;->g:I

    .line 243
    .line 244
    invoke-virtual {p0, v0, v6}, LP/g;->r([BI)V

    .line 245
    .line 246
    .line 247
    goto :goto_3

    .line 248
    :cond_a
    new-instance p1, Ljava/io/IOException;

    .line 249
    .line 250
    const-string v0, "Invalid identifier"

    .line 251
    .line 252
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    throw p1

    .line 256
    :cond_b
    new-instance p1, Ljava/io/IOException;

    .line 257
    .line 258
    const-string v0, "Invalid exif length"

    .line 259
    .line 260
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    throw p1

    .line 264
    :cond_c
    :goto_3
    const/16 v0, 0x29

    .line 265
    .line 266
    invoke-virtual {p2, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    const/16 v1, 0x2a

    .line 271
    .line 272
    invoke-virtual {p2, v1}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    if-eqz v0, :cond_d

    .line 277
    .line 278
    if-eqz v1, :cond_d

    .line 279
    .line 280
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 281
    .line 282
    .line 283
    move-result v0

    .line 284
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 285
    .line 286
    .line 287
    move-result v7

    .line 288
    int-to-long v3, v0

    .line 289
    invoke-virtual {p1, v3, v4}, LP/f;->b(J)V

    .line 290
    .line 291
    .line 292
    new-array v5, v7, [B

    .line 293
    .line 294
    invoke-virtual {p1, v5}, LP/b;->readFully([B)V

    .line 295
    .line 296
    .line 297
    new-instance v2, LP/c;

    .line 298
    .line 299
    const/4 v6, 0x1

    .line 300
    invoke-direct/range {v2 .. v7}, LP/c;-><init>(J[BII)V

    .line 301
    .line 302
    .line 303
    iput-object v2, p0, LP/g;->k:LP/c;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 304
    .line 305
    :cond_d
    :try_start_2
    invoke-virtual {p2}, Landroid/media/MediaMetadataRetriever;->release()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 306
    .line 307
    .line 308
    :catch_1
    return-void

    .line 309
    :goto_4
    :try_start_3
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 310
    .line 311
    const-string v1, "Failed to read EXIF from HEIF file. Given stream is either malformed or unsupported."

    .line 312
    .line 313
    invoke-direct {v0, v1, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 314
    .line 315
    .line 316
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 317
    :goto_5
    :try_start_4
    invoke-virtual {p2}, Landroid/media/MediaMetadataRetriever;->release()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2

    .line 318
    .line 319
    .line 320
    :catch_2
    throw p1

    .line 321
    :cond_e
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 322
    .line 323
    const-string p2, "Reading EXIF from HEIC files is supported from SDK 28 and above"

    .line 324
    .line 325
    invoke-direct {p1, p2}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    throw p1
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
    .line 470
    .line 471
    .line 472
    .line 473
    .line 474
    .line 475
    .line 476
    .line 477
    .line 478
    .line 479
    .line 480
    .line 481
    .line 482
    .line 483
    .line 484
    .line 485
    .line 486
    .line 487
    .line 488
    .line 489
    .line 490
    .line 491
    .line 492
    .line 493
    .line 494
    .line 495
    .line 496
    .line 497
    .line 498
    .line 499
    .line 500
    .line 501
    .line 502
    .line 503
    .line 504
    .line 505
    .line 506
    .line 507
    .line 508
    .line 509
    .line 510
    .line 511
    .line 512
    .line 513
    .line 514
    .line 515
    .line 516
    .line 517
    .line 518
    .line 519
    .line 520
    .line 521
    .line 522
    .line 523
    .line 524
    .line 525
    .line 526
    .line 527
    .line 528
    .line 529
    .line 530
    .line 531
    .line 532
    .line 533
    .line 534
    .line 535
    .line 536
    .line 537
    .line 538
    .line 539
    .line 540
    .line 541
    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    .line 547
    .line 548
    .line 549
    .line 550
    .line 551
    .line 552
    .line 553
    .line 554
    .line 555
    .line 556
    .line 557
    .line 558
    .line 559
    .line 560
    .line 561
    .line 562
    .line 563
    .line 564
    .line 565
    .line 566
    .line 567
    .line 568
    .line 569
    .line 570
    .line 571
    .line 572
    .line 573
    .line 574
    .line 575
    .line 576
    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    .line 626
    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    .line 632
    .line 633
    .line 634
    .line 635
    .line 636
    .line 637
    .line 638
    .line 639
    .line 640
    .line 641
    .line 642
    .line 643
    .line 644
    .line 645
    .line 646
    .line 647
    .line 648
    .line 649
    .line 650
    .line 651
    .line 652
    .line 653
    .line 654
    .line 655
    .line 656
    .line 657
    .line 658
    .line 659
    .line 660
    .line 661
    .line 662
    .line 663
    .line 664
    .line 665
    .line 666
    .line 667
    .line 668
    .line 669
    .line 670
    .line 671
    .line 672
    .line 673
    .line 674
    .line 675
    .line 676
    .line 677
    .line 678
    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    .line 688
    .line 689
    .line 690
    .line 691
    .line 692
    .line 693
    .line 694
    .line 695
    .line 696
    .line 697
    .line 698
    .line 699
    .line 700
    .line 701
    .line 702
    .line 703
    .line 704
    .line 705
    .line 706
    .line 707
    .line 708
    .line 709
    .line 710
    .line 711
    .line 712
    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    .line 718
    .line 719
    .line 720
    .line 721
    .line 722
    .line 723
    .line 724
    .line 725
    .line 726
    .line 727
    .line 728
    .line 729
    .line 730
    .line 731
    .line 732
    .line 733
    .line 734
    .line 735
    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    .line 830
    .line 831
    .line 832
    .line 833
    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    .line 851
    .line 852
    .line 853
    .line 854
    .line 855
    .line 856
    .line 857
    .line 858
    .line 859
    .line 860
    .line 861
    .line 862
    .line 863
    .line 864
    .line 865
    .line 866
    .line 867
    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    .line 880
    .line 881
    .line 882
    .line 883
    .line 884
    .line 885
    .line 886
    .line 887
    .line 888
    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    .line 894
    .line 895
    .line 896
    .line 897
    .line 898
    .line 899
    .line 900
    .line 901
    .line 902
    .line 903
    .line 904
    .line 905
    .line 906
    .line 907
    .line 908
    .line 909
    .line 910
    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    .line 1041
    .line 1042
    .line 1043
    .line 1044
    .line 1045
    .line 1046
    .line 1047
    .line 1048
    .line 1049
    .line 1050
    .line 1051
    .line 1052
    .line 1053
    .line 1054
    .line 1055
    .line 1056
    .line 1057
    .line 1058
    .line 1059
    .line 1060
    .line 1061
    .line 1062
    .line 1063
    .line 1064
    .line 1065
    .line 1066
    .line 1067
    .line 1068
    .line 1069
    .line 1070
    .line 1071
    .line 1072
    .line 1073
    .line 1074
    .line 1075
    .line 1076
    .line 1077
    .line 1078
    .line 1079
    .line 1080
    .line 1081
    .line 1082
    .line 1083
    .line 1084
    .line 1085
    .line 1086
    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    .line 1092
    .line 1093
    .line 1094
    .line 1095
    .line 1096
    .line 1097
    .line 1098
    .line 1099
    .line 1100
    .line 1101
    .line 1102
    .line 1103
    .line 1104
    .line 1105
    .line 1106
    .line 1107
    .line 1108
    .line 1109
    .line 1110
    .line 1111
    .line 1112
    .line 1113
    .line 1114
    .line 1115
    .line 1116
    .line 1117
    .line 1118
    .line 1119
    .line 1120
    .line 1121
    .line 1122
    .line 1123
    .line 1124
    .line 1125
    .line 1126
    .line 1127
    .line 1128
    .line 1129
    .line 1130
    .line 1131
    .line 1132
    .line 1133
    .line 1134
    .line 1135
    .line 1136
    .line 1137
    .line 1138
    .line 1139
    .line 1140
    .line 1141
    .line 1142
    .line 1143
    .line 1144
    .line 1145
    .line 1146
    .line 1147
    .line 1148
    .line 1149
    .line 1150
    .line 1151
    .line 1152
    .line 1153
    .line 1154
    .line 1155
    .line 1156
    .line 1157
    .line 1158
    .line 1159
    .line 1160
    .line 1161
    .line 1162
    .line 1163
    .line 1164
    .line 1165
    .line 1166
    .line 1167
    .line 1168
.end method

.method public final e(LP/b;II)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    sget-boolean v3, LP/g;->l:Z

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    :cond_0
    sget-object v4, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 15
    .line 16
    iput-object v4, v1, LP/b;->c:Ljava/nio/ByteOrder;

    .line 17
    .line 18
    invoke-virtual {v1}, LP/b;->readByte()B

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    const-string v5, "Invalid marker: "

    .line 23
    .line 24
    const/4 v6, -0x1

    .line 25
    if-ne v4, v6, :cond_10

    .line 26
    .line 27
    invoke-virtual {v1}, LP/b;->readByte()B

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    const/16 v8, -0x28

    .line 32
    .line 33
    if-ne v7, v8, :cond_f

    .line 34
    .line 35
    const/4 v4, 0x2

    .line 36
    move v5, v4

    .line 37
    :goto_0
    invoke-virtual {v1}, LP/b;->readByte()B

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    if-ne v7, v6, :cond_e

    .line 42
    .line 43
    invoke-virtual {v1}, LP/b;->readByte()B

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    if-eqz v3, :cond_1

    .line 48
    .line 49
    and-int/lit16 v8, v7, 0xff

    .line 50
    .line 51
    invoke-static {v8}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    :cond_1
    const/16 v8, -0x27

    .line 55
    .line 56
    if-eq v7, v8, :cond_d

    .line 57
    .line 58
    const/16 v8, -0x26

    .line 59
    .line 60
    if-ne v7, v8, :cond_2

    .line 61
    .line 62
    goto/16 :goto_6

    .line 63
    .line 64
    :cond_2
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 65
    .line 66
    .line 67
    move-result v8

    .line 68
    add-int/lit8 v9, v8, -0x2

    .line 69
    .line 70
    const/4 v10, 0x4

    .line 71
    add-int/2addr v5, v10

    .line 72
    if-eqz v3, :cond_3

    .line 73
    .line 74
    and-int/lit16 v11, v7, 0xff

    .line 75
    .line 76
    invoke-static {v11}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    :cond_3
    const-string v11, "Invalid length"

    .line 80
    .line 81
    if-ltz v9, :cond_c

    .line 82
    .line 83
    const/16 v12, -0x1f

    .line 84
    .line 85
    const/4 v13, 0x0

    .line 86
    if-eq v7, v12, :cond_8

    .line 87
    .line 88
    const/4 v12, -0x2

    .line 89
    const/4 v14, 0x1

    .line 90
    iget-object v15, v0, LP/g;->c:[Ljava/util/HashMap;

    .line 91
    .line 92
    if-eq v7, v12, :cond_6

    .line 93
    .line 94
    packed-switch v7, :pswitch_data_0

    .line 95
    .line 96
    .line 97
    packed-switch v7, :pswitch_data_1

    .line 98
    .line 99
    .line 100
    packed-switch v7, :pswitch_data_2

    .line 101
    .line 102
    .line 103
    packed-switch v7, :pswitch_data_3

    .line 104
    .line 105
    .line 106
    goto/16 :goto_5

    .line 107
    .line 108
    :pswitch_0
    invoke-virtual {v1, v14}, LP/b;->a(I)V

    .line 109
    .line 110
    .line 111
    aget-object v7, v15, v2

    .line 112
    .line 113
    if-eq v2, v10, :cond_4

    .line 114
    .line 115
    const-string v9, "ImageLength"

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_4
    const-string v9, "ThumbnailImageLength"

    .line 119
    .line 120
    :goto_1
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 121
    .line 122
    .line 123
    move-result v12

    .line 124
    int-to-long v12, v12

    .line 125
    iget-object v14, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 126
    .line 127
    invoke-static {v12, v13, v14}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 128
    .line 129
    .line 130
    move-result-object v12

    .line 131
    invoke-virtual {v7, v9, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    aget-object v7, v15, v2

    .line 135
    .line 136
    if-eq v2, v10, :cond_5

    .line 137
    .line 138
    const-string v9, "ImageWidth"

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_5
    const-string v9, "ThumbnailImageWidth"

    .line 142
    .line 143
    :goto_2
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 144
    .line 145
    .line 146
    move-result v10

    .line 147
    int-to-long v12, v10

    .line 148
    iget-object v10, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 149
    .line 150
    invoke-static {v12, v13, v10}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 151
    .line 152
    .line 153
    move-result-object v10

    .line 154
    invoke-virtual {v7, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    add-int/lit8 v9, v8, -0x7

    .line 158
    .line 159
    goto/16 :goto_5

    .line 160
    .line 161
    :cond_6
    new-array v7, v9, [B

    .line 162
    .line 163
    invoke-virtual {v1, v7}, LP/b;->readFully([B)V

    .line 164
    .line 165
    .line 166
    const-string v8, "UserComment"

    .line 167
    .line 168
    invoke-virtual {v0, v8}, LP/g;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v9

    .line 172
    if-nez v9, :cond_7

    .line 173
    .line 174
    aget-object v9, v15, v14

    .line 175
    .line 176
    new-instance v10, Ljava/lang/String;

    .line 177
    .line 178
    sget-object v12, LP/g;->L:Ljava/nio/charset/Charset;

    .line 179
    .line 180
    invoke-direct {v10, v7, v12}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 181
    .line 182
    .line 183
    const-string v7, "\u0000"

    .line 184
    .line 185
    invoke-virtual {v10, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v7

    .line 189
    invoke-virtual {v7, v12}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 190
    .line 191
    .line 192
    move-result-object v7

    .line 193
    new-instance v10, LP/c;

    .line 194
    .line 195
    array-length v12, v7

    .line 196
    invoke-direct {v10, v7, v4, v12}, LP/c;-><init>([BII)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v9, v8, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    :cond_7
    :goto_3
    move v9, v13

    .line 203
    goto :goto_5

    .line 204
    :cond_8
    new-array v7, v9, [B

    .line 205
    .line 206
    invoke-virtual {v1, v7}, LP/b;->readFully([B)V

    .line 207
    .line 208
    .line 209
    add-int v8, v5, v9

    .line 210
    .line 211
    sget-object v10, LP/g;->M:[B

    .line 212
    .line 213
    invoke-static {v7, v10}, LE1/i;->O([B[B)Z

    .line 214
    .line 215
    .line 216
    move-result v12

    .line 217
    if-eqz v12, :cond_9

    .line 218
    .line 219
    array-length v12, v10

    .line 220
    invoke-static {v7, v12, v9}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 221
    .line 222
    .line 223
    move-result-object v7

    .line 224
    add-int v5, p2, v5

    .line 225
    .line 226
    array-length v9, v10

    .line 227
    add-int/2addr v5, v9

    .line 228
    iput v5, v0, LP/g;->g:I

    .line 229
    .line 230
    invoke-virtual {v0, v7, v2}, LP/g;->r([BI)V

    .line 231
    .line 232
    .line 233
    new-instance v5, LP/b;

    .line 234
    .line 235
    invoke-direct {v5, v7}, LP/b;-><init>([B)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v0, v5}, LP/g;->u(LP/b;)V

    .line 239
    .line 240
    .line 241
    goto :goto_4

    .line 242
    :cond_9
    sget-object v10, LP/g;->N:[B

    .line 243
    .line 244
    invoke-static {v7, v10}, LE1/i;->O([B[B)Z

    .line 245
    .line 246
    .line 247
    move-result v12

    .line 248
    if-eqz v12, :cond_a

    .line 249
    .line 250
    array-length v12, v10

    .line 251
    add-int/2addr v5, v12

    .line 252
    array-length v10, v10

    .line 253
    invoke-static {v7, v10, v9}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 254
    .line 255
    .line 256
    move-result-object v7

    .line 257
    new-instance v14, LP/c;

    .line 258
    .line 259
    array-length v9, v7

    .line 260
    int-to-long v4, v5

    .line 261
    const/16 v18, 0x1

    .line 262
    .line 263
    move-wide v15, v4

    .line 264
    move-object/from16 v17, v7

    .line 265
    .line 266
    move/from16 v19, v9

    .line 267
    .line 268
    invoke-direct/range {v14 .. v19}, LP/c;-><init>(J[BII)V

    .line 269
    .line 270
    .line 271
    iput-object v14, v0, LP/g;->k:LP/c;

    .line 272
    .line 273
    :cond_a
    :goto_4
    move v5, v8

    .line 274
    goto :goto_3

    .line 275
    :goto_5
    if-ltz v9, :cond_b

    .line 276
    .line 277
    invoke-virtual {v1, v9}, LP/b;->a(I)V

    .line 278
    .line 279
    .line 280
    add-int/2addr v5, v9

    .line 281
    const/4 v4, 0x2

    .line 282
    goto/16 :goto_0

    .line 283
    .line 284
    :cond_b
    new-instance v1, Ljava/io/IOException;

    .line 285
    .line 286
    invoke-direct {v1, v11}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    throw v1

    .line 290
    :cond_c
    new-instance v1, Ljava/io/IOException;

    .line 291
    .line 292
    invoke-direct {v1, v11}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    throw v1

    .line 296
    :cond_d
    :goto_6
    iget-object v2, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 297
    .line 298
    iput-object v2, v1, LP/b;->c:Ljava/nio/ByteOrder;

    .line 299
    .line 300
    return-void

    .line 301
    :cond_e
    new-instance v1, Ljava/io/IOException;

    .line 302
    .line 303
    new-instance v2, Ljava/lang/StringBuilder;

    .line 304
    .line 305
    const-string v3, "Invalid marker:"

    .line 306
    .line 307
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    and-int/lit16 v3, v7, 0xff

    .line 311
    .line 312
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v3

    .line 316
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 317
    .line 318
    .line 319
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v2

    .line 323
    invoke-direct {v1, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    throw v1

    .line 327
    :cond_f
    new-instance v1, Ljava/io/IOException;

    .line 328
    .line 329
    new-instance v2, Ljava/lang/StringBuilder;

    .line 330
    .line 331
    invoke-direct {v2, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    and-int/lit16 v3, v4, 0xff

    .line 335
    .line 336
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 341
    .line 342
    .line 343
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    invoke-direct {v1, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    throw v1

    .line 351
    :cond_10
    new-instance v1, Ljava/io/IOException;

    .line 352
    .line 353
    new-instance v2, Ljava/lang/StringBuilder;

    .line 354
    .line 355
    invoke-direct {v2, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    and-int/lit16 v3, v4, 0xff

    .line 359
    .line 360
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v3

    .line 364
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    invoke-direct {v1, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    throw v1

    .line 375
    :pswitch_data_0
    .packed-switch -0x40
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    :pswitch_data_1
    .packed-switch -0x3b
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    :pswitch_data_2
    .packed-switch -0x37
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    :pswitch_data_3
    .packed-switch -0x33
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
    .line 470
    .line 471
    .line 472
    .line 473
    .line 474
    .line 475
    .line 476
    .line 477
    .line 478
    .line 479
    .line 480
    .line 481
    .line 482
    .line 483
    .line 484
    .line 485
    .line 486
    .line 487
    .line 488
    .line 489
    .line 490
    .line 491
    .line 492
    .line 493
    .line 494
    .line 495
    .line 496
    .line 497
    .line 498
    .line 499
    .line 500
    .line 501
    .line 502
    .line 503
    .line 504
    .line 505
    .line 506
    .line 507
    .line 508
    .line 509
    .line 510
    .line 511
    .line 512
    .line 513
    .line 514
    .line 515
    .line 516
    .line 517
    .line 518
    .line 519
    .line 520
    .line 521
    .line 522
    .line 523
    .line 524
    .line 525
    .line 526
    .line 527
    .line 528
    .line 529
    .line 530
    .line 531
    .line 532
    .line 533
    .line 534
    .line 535
    .line 536
    .line 537
    .line 538
    .line 539
    .line 540
    .line 541
    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    .line 547
    .line 548
    .line 549
    .line 550
    .line 551
    .line 552
    .line 553
    .line 554
    .line 555
    .line 556
    .line 557
    .line 558
    .line 559
    .line 560
    .line 561
    .line 562
    .line 563
    .line 564
    .line 565
    .line 566
    .line 567
    .line 568
    .line 569
    .line 570
    .line 571
    .line 572
    .line 573
    .line 574
    .line 575
    .line 576
    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    .line 626
    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    .line 632
    .line 633
    .line 634
    .line 635
    .line 636
    .line 637
    .line 638
    .line 639
    .line 640
    .line 641
    .line 642
    .line 643
    .line 644
    .line 645
    .line 646
    .line 647
    .line 648
    .line 649
    .line 650
    .line 651
    .line 652
    .line 653
    .line 654
    .line 655
    .line 656
    .line 657
    .line 658
    .line 659
    .line 660
    .line 661
    .line 662
    .line 663
    .line 664
    .line 665
    .line 666
    .line 667
    .line 668
    .line 669
    .line 670
    .line 671
    .line 672
    .line 673
    .line 674
    .line 675
    .line 676
    .line 677
    .line 678
    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    .line 688
    .line 689
    .line 690
    .line 691
    .line 692
    .line 693
    .line 694
    .line 695
    .line 696
    .line 697
    .line 698
    .line 699
    .line 700
    .line 701
    .line 702
    .line 703
    .line 704
    .line 705
    .line 706
    .line 707
    .line 708
    .line 709
    .line 710
    .line 711
    .line 712
    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    .line 718
    .line 719
    .line 720
    .line 721
    .line 722
    .line 723
    .line 724
    .line 725
    .line 726
    .line 727
    .line 728
    .line 729
    .line 730
    .line 731
    .line 732
    .line 733
    .line 734
    .line 735
    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    .line 830
    .line 831
    .line 832
    .line 833
    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    .line 851
    .line 852
    .line 853
    .line 854
    .line 855
    .line 856
    .line 857
    .line 858
    .line 859
    .line 860
    .line 861
    .line 862
    .line 863
    .line 864
    .line 865
    .line 866
    .line 867
    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    .line 880
    .line 881
    .line 882
    .line 883
    .line 884
    .line 885
    .line 886
    .line 887
    .line 888
    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    .line 894
    .line 895
    .line 896
    .line 897
    .line 898
    .line 899
    .line 900
    .line 901
    .line 902
    .line 903
    .line 904
    .line 905
    .line 906
    .line 907
    .line 908
    .line 909
    .line 910
    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    .line 1041
    .line 1042
    .line 1043
    .line 1044
    .line 1045
    .line 1046
    .line 1047
    .line 1048
    .line 1049
    .line 1050
    .line 1051
    .line 1052
    .line 1053
    .line 1054
    .line 1055
    .line 1056
    .line 1057
    .line 1058
    .line 1059
    .line 1060
    .line 1061
    .line 1062
    .line 1063
    .line 1064
    .line 1065
    .line 1066
    .line 1067
    .line 1068
    .line 1069
    .line 1070
    .line 1071
    .line 1072
    .line 1073
    .line 1074
    .line 1075
    .line 1076
    .line 1077
    .line 1078
    .line 1079
    .line 1080
    .line 1081
    .line 1082
    .line 1083
    .line 1084
    .line 1085
    .line 1086
    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    .line 1092
    .line 1093
    .line 1094
    .line 1095
    .line 1096
    .line 1097
    .line 1098
    .line 1099
    .line 1100
    .line 1101
    .line 1102
    .line 1103
    .line 1104
    .line 1105
    .line 1106
    .line 1107
    .line 1108
    .line 1109
    .line 1110
    .line 1111
    .line 1112
    .line 1113
    .line 1114
    .line 1115
    .line 1116
    .line 1117
    .line 1118
    .line 1119
    .line 1120
    .line 1121
    .line 1122
    .line 1123
    .line 1124
    .line 1125
    .line 1126
    .line 1127
    .line 1128
    .line 1129
    .line 1130
    .line 1131
    .line 1132
    .line 1133
    .line 1134
    .line 1135
    .line 1136
    .line 1137
    .line 1138
    .line 1139
    .line 1140
    .line 1141
    .line 1142
    .line 1143
    .line 1144
    .line 1145
    .line 1146
    .line 1147
    .line 1148
    .line 1149
    .line 1150
    .line 1151
    .line 1152
    .line 1153
    .line 1154
    .line 1155
    .line 1156
    .line 1157
    .line 1158
    .line 1159
    .line 1160
    .line 1161
    .line 1162
    .line 1163
    .line 1164
    .line 1165
    .line 1166
    .line 1167
    .line 1168
    .line 1169
    .line 1170
    .line 1171
    .line 1172
    .line 1173
    .line 1174
    .line 1175
    .line 1176
    .line 1177
    .line 1178
    .line 1179
    .line 1180
    .line 1181
    .line 1182
    .line 1183
    .line 1184
    .line 1185
    .line 1186
    .line 1187
    .line 1188
    .line 1189
    .line 1190
    .line 1191
    .line 1192
    .line 1193
    .line 1194
    .line 1195
    .line 1196
    .line 1197
    .line 1198
    .line 1199
    .line 1200
    .line 1201
    .line 1202
    .line 1203
    .line 1204
    .line 1205
    .line 1206
    .line 1207
    .line 1208
    .line 1209
    .line 1210
    .line 1211
    .line 1212
    .line 1213
    .line 1214
    .line 1215
    .line 1216
    .line 1217
    .line 1218
    .line 1219
    .line 1220
    .line 1221
    .line 1222
    .line 1223
    .line 1224
    .line 1225
    .line 1226
    .line 1227
    .line 1228
    .line 1229
    .line 1230
    .line 1231
    .line 1232
    .line 1233
    .line 1234
    .line 1235
    .line 1236
    .line 1237
    .line 1238
    .line 1239
    .line 1240
    .line 1241
    .line 1242
    .line 1243
    .line 1244
    .line 1245
    .line 1246
    .line 1247
    .line 1248
    .line 1249
    .line 1250
    .line 1251
    .line 1252
    .line 1253
    .line 1254
    .line 1255
    .line 1256
    .line 1257
    .line 1258
    .line 1259
    .line 1260
    .line 1261
    .line 1262
    .line 1263
    .line 1264
    .line 1265
    .line 1266
    .line 1267
    .line 1268
    .line 1269
    .line 1270
    .line 1271
    .line 1272
    .line 1273
    .line 1274
    .line 1275
    .line 1276
    .line 1277
    .line 1278
    .line 1279
    .line 1280
    .line 1281
    .line 1282
    .line 1283
    .line 1284
    .line 1285
    .line 1286
    .line 1287
    .line 1288
    .line 1289
    .line 1290
    .line 1291
    .line 1292
    .line 1293
    .line 1294
    .line 1295
    .line 1296
    .line 1297
    .line 1298
    .line 1299
    .line 1300
    .line 1301
    .line 1302
    .line 1303
    .line 1304
    .line 1305
    .line 1306
    .line 1307
    .line 1308
    .line 1309
    .line 1310
    .line 1311
    .line 1312
    .line 1313
    .line 1314
    .line 1315
    .line 1316
    .line 1317
    .line 1318
    .line 1319
    .line 1320
    .line 1321
    .line 1322
    .line 1323
    .line 1324
    .line 1325
    .line 1326
    .line 1327
    .line 1328
    .line 1329
    .line 1330
    .line 1331
    .line 1332
    .line 1333
    .line 1334
    .line 1335
    .line 1336
    .line 1337
    .line 1338
    .line 1339
    .line 1340
    .line 1341
    .line 1342
    .line 1343
    .line 1344
    .line 1345
    .line 1346
    .line 1347
    .line 1348
    .line 1349
    .line 1350
    .line 1351
    .line 1352
    .line 1353
    .line 1354
    .line 1355
    .line 1356
    .line 1357
    .line 1358
    .line 1359
    .line 1360
    .line 1361
    .line 1362
    .line 1363
    .line 1364
    .line 1365
    .line 1366
    .line 1367
    .line 1368
    .line 1369
    .line 1370
    .line 1371
    .line 1372
    .line 1373
    .line 1374
    .line 1375
    .line 1376
    .line 1377
    .line 1378
    .line 1379
    .line 1380
    .line 1381
    .line 1382
    .line 1383
    .line 1384
    .line 1385
    .line 1386
    .line 1387
    .line 1388
    .line 1389
    .line 1390
    .line 1391
    .line 1392
    .line 1393
    .line 1394
    .line 1395
    .line 1396
    .line 1397
    .line 1398
    .line 1399
    .line 1400
    .line 1401
    .line 1402
    .line 1403
    .line 1404
    .line 1405
    .line 1406
    .line 1407
    .line 1408
    .line 1409
    .line 1410
    .line 1411
    .line 1412
    .line 1413
    .line 1414
    .line 1415
    .line 1416
    .line 1417
    .line 1418
    .line 1419
    .line 1420
    .line 1421
    .line 1422
    .line 1423
    .line 1424
    .line 1425
    .line 1426
    .line 1427
    .line 1428
    .line 1429
    .line 1430
    .line 1431
    .line 1432
    .line 1433
    .line 1434
    .line 1435
    .line 1436
    .line 1437
    .line 1438
    .line 1439
    .line 1440
    .line 1441
    .line 1442
    .line 1443
    .line 1444
    .line 1445
    .line 1446
    .line 1447
    .line 1448
    .line 1449
    .line 1450
    .line 1451
    .line 1452
    .line 1453
    .line 1454
    .line 1455
    .line 1456
    .line 1457
    .line 1458
    .line 1459
    .line 1460
    .line 1461
    .line 1462
    .line 1463
    .line 1464
    .line 1465
    .line 1466
    .line 1467
    .line 1468
    .line 1469
    .line 1470
    .line 1471
    .line 1472
    .line 1473
    .line 1474
    .line 1475
    .line 1476
    .line 1477
    .line 1478
    .line 1479
    .line 1480
    .line 1481
    .line 1482
    .line 1483
    .line 1484
    .line 1485
    .line 1486
    .line 1487
    .line 1488
    .line 1489
    .line 1490
    .line 1491
    .line 1492
    .line 1493
    .line 1494
    .line 1495
    .line 1496
    .line 1497
    .line 1498
    .line 1499
    .line 1500
    .line 1501
    .line 1502
    .line 1503
    .line 1504
    .line 1505
    .line 1506
    .line 1507
    .line 1508
    .line 1509
    .line 1510
    .line 1511
    .line 1512
    .line 1513
    .line 1514
    .line 1515
    .line 1516
    .line 1517
    .line 1518
    .line 1519
    .line 1520
    .line 1521
    .line 1522
    .line 1523
    .line 1524
    .line 1525
    .line 1526
    .line 1527
    .line 1528
    .line 1529
    .line 1530
    .line 1531
    .line 1532
    .line 1533
    .line 1534
    .line 1535
    .line 1536
    .line 1537
    .line 1538
    .line 1539
    .line 1540
    .line 1541
    .line 1542
    .line 1543
    .line 1544
    .line 1545
    .line 1546
    .line 1547
    .line 1548
    .line 1549
    .line 1550
    .line 1551
    .line 1552
    .line 1553
    .line 1554
    .line 1555
    .line 1556
    .line 1557
    .line 1558
    .line 1559
    .line 1560
    .line 1561
    .line 1562
    .line 1563
    .line 1564
    .line 1565
    .line 1566
    .line 1567
    .line 1568
    .line 1569
    .line 1570
    .line 1571
    .line 1572
    .line 1573
    .line 1574
    .line 1575
    .line 1576
    .line 1577
    .line 1578
    .line 1579
    .line 1580
    .line 1581
    .line 1582
    .line 1583
    .line 1584
    .line 1585
    .line 1586
    .line 1587
    .line 1588
    .line 1589
    .line 1590
    .line 1591
    .line 1592
    .line 1593
    .line 1594
    .line 1595
    .line 1596
    .line 1597
    .line 1598
    .line 1599
    .line 1600
    .line 1601
    .line 1602
    .line 1603
    .line 1604
    .line 1605
    .line 1606
    .line 1607
    .line 1608
    .line 1609
    .line 1610
    .line 1611
    .line 1612
    .line 1613
    .line 1614
    .line 1615
    .line 1616
    .line 1617
    .line 1618
    .line 1619
    .line 1620
    .line 1621
    .line 1622
    .line 1623
    .line 1624
    .line 1625
    .line 1626
    .line 1627
    .line 1628
    .line 1629
    .line 1630
    .line 1631
    .line 1632
    .line 1633
    .line 1634
    .line 1635
    .line 1636
    .line 1637
    .line 1638
    .line 1639
    .line 1640
    .line 1641
    .line 1642
    .line 1643
    .line 1644
    .line 1645
    .line 1646
    .line 1647
    .line 1648
    .line 1649
    .line 1650
    .line 1651
    .line 1652
    .line 1653
    .line 1654
    .line 1655
    .line 1656
    .line 1657
    .line 1658
    .line 1659
    .line 1660
    .line 1661
    .line 1662
    .line 1663
    .line 1664
    .line 1665
    .line 1666
    .line 1667
    .line 1668
    .line 1669
    .line 1670
    .line 1671
    .line 1672
    .line 1673
    .line 1674
    .line 1675
    .line 1676
    .line 1677
    .line 1678
    .line 1679
    .line 1680
    .line 1681
    .line 1682
    .line 1683
    .line 1684
    .line 1685
    .line 1686
    .line 1687
    .line 1688
    .line 1689
    .line 1690
    .line 1691
    .line 1692
    .line 1693
    .line 1694
    .line 1695
    .line 1696
    .line 1697
    .line 1698
    .line 1699
    .line 1700
    .line 1701
    .line 1702
    .line 1703
    .line 1704
    .line 1705
    .line 1706
    .line 1707
    .line 1708
    .line 1709
    .line 1710
    .line 1711
    .line 1712
    .line 1713
    .line 1714
    .line 1715
    .line 1716
    .line 1717
    .line 1718
    .line 1719
    .line 1720
    .line 1721
    .line 1722
    .line 1723
    .line 1724
    .line 1725
    .line 1726
    .line 1727
    .line 1728
    .line 1729
    .line 1730
    .line 1731
    .line 1732
    .line 1733
    .line 1734
    .line 1735
    .line 1736
    .line 1737
    .line 1738
    .line 1739
    .line 1740
    .line 1741
    .line 1742
.end method

.method public final f(Ljava/io/BufferedInputStream;)I
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    const/16 v2, 0x1388

    .line 6
    .line 7
    invoke-virtual {v0, v2}, Ljava/io/BufferedInputStream;->mark(I)V

    .line 8
    .line 9
    .line 10
    new-array v3, v2, [B

    .line 11
    .line 12
    invoke-virtual {v0, v3}, Ljava/io/InputStream;->read([B)I

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/io/BufferedInputStream;->reset()V

    .line 16
    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    :goto_0
    sget-object v5, LP/g;->o:[B

    .line 20
    .line 21
    array-length v6, v5

    .line 22
    const/4 v7, 0x4

    .line 23
    if-ge v4, v6, :cond_24

    .line 24
    .line 25
    aget-byte v6, v3, v4

    .line 26
    .line 27
    aget-byte v5, v5, v4

    .line 28
    .line 29
    if-eq v6, v5, :cond_23

    .line 30
    .line 31
    const-string v4, "FUJIFILMCCD-RAW"

    .line 32
    .line 33
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    invoke-virtual {v4, v5}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    const/4 v5, 0x0

    .line 42
    :goto_1
    array-length v6, v4

    .line 43
    if-ge v5, v6, :cond_22

    .line 44
    .line 45
    aget-byte v6, v3, v5

    .line 46
    .line 47
    aget-byte v8, v4, v5

    .line 48
    .line 49
    if-eq v6, v8, :cond_21

    .line 50
    .line 51
    :try_start_0
    new-instance v6, LP/b;

    .line 52
    .line 53
    invoke-direct {v6, v3}, LP/b;-><init>([B)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 54
    .line 55
    .line 56
    :try_start_1
    invoke-virtual {v6}, LP/b;->readInt()I

    .line 57
    .line 58
    .line 59
    move-result v8

    .line 60
    int-to-long v8, v8

    .line 61
    new-array v10, v7, [B

    .line 62
    .line 63
    invoke-virtual {v6, v10}, LP/b;->readFully([B)V

    .line 64
    .line 65
    .line 66
    sget-object v11, LP/g;->p:[B

    .line 67
    .line 68
    invoke-static {v10, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 69
    .line 70
    .line 71
    move-result v10
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 72
    if-nez v10, :cond_0

    .line 73
    .line 74
    :goto_2
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V

    .line 75
    .line 76
    .line 77
    const/4 v0, 0x0

    .line 78
    const/16 v16, 0x0

    .line 79
    .line 80
    goto/16 :goto_9

    .line 81
    .line 82
    :cond_0
    const-wide/16 v10, 0x1

    .line 83
    .line 84
    cmp-long v12, v8, v10

    .line 85
    .line 86
    const-wide/16 v13, 0x8

    .line 87
    .line 88
    if-nez v12, :cond_1

    .line 89
    .line 90
    :try_start_2
    invoke-virtual {v6}, LP/b;->readLong()J

    .line 91
    .line 92
    .line 93
    move-result-wide v8

    .line 94
    const-wide/16 v15, 0x10

    .line 95
    .line 96
    cmp-long v12, v8, v15

    .line 97
    .line 98
    if-gez v12, :cond_2

    .line 99
    .line 100
    goto :goto_2

    .line 101
    :catchall_0
    move-exception v0

    .line 102
    move-object v4, v6

    .line 103
    goto/16 :goto_7

    .line 104
    .line 105
    :catch_0
    const/16 v16, 0x0

    .line 106
    .line 107
    goto/16 :goto_8

    .line 108
    .line 109
    :cond_1
    move-wide v15, v13

    .line 110
    :cond_2
    int-to-long v4, v2

    .line 111
    cmp-long v2, v8, v4

    .line 112
    .line 113
    if-lez v2, :cond_3

    .line 114
    .line 115
    move-wide v8, v4

    .line 116
    :cond_3
    sub-long/2addr v8, v15

    .line 117
    cmp-long v2, v8, v13

    .line 118
    .line 119
    if-gez v2, :cond_4

    .line 120
    .line 121
    goto :goto_2

    .line 122
    :cond_4
    new-array v2, v7, [B

    .line 123
    .line 124
    const-wide/16 v4, 0x0

    .line 125
    .line 126
    const/4 v13, 0x0

    .line 127
    const/4 v14, 0x0

    .line 128
    const/4 v15, 0x0

    .line 129
    :goto_3
    const-wide/16 v16, 0x4

    .line 130
    .line 131
    div-long v16, v8, v16
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 132
    .line 133
    cmp-long v16, v4, v16

    .line 134
    .line 135
    if-gez v16, :cond_d

    .line 136
    .line 137
    :try_start_3
    invoke-virtual {v6, v2}, LP/b;->readFully([B)V
    :try_end_3
    .catch Ljava/io/EOFException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 138
    .line 139
    .line 140
    cmp-long v16, v4, v10

    .line 141
    .line 142
    if-nez v16, :cond_5

    .line 143
    .line 144
    const/16 v16, 0x0

    .line 145
    .line 146
    goto :goto_5

    .line 147
    :cond_5
    const/16 v16, 0x0

    .line 148
    .line 149
    :try_start_4
    sget-object v0, LP/g;->q:[B

    .line 150
    .line 151
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    if-eqz v0, :cond_6

    .line 156
    .line 157
    const/4 v13, 0x1

    .line 158
    goto :goto_4

    .line 159
    :cond_6
    sget-object v0, LP/g;->r:[B

    .line 160
    .line 161
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    if-eqz v0, :cond_7

    .line 166
    .line 167
    const/4 v14, 0x1

    .line 168
    goto :goto_4

    .line 169
    :cond_7
    sget-object v0, LP/g;->s:[B

    .line 170
    .line 171
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-nez v0, :cond_8

    .line 176
    .line 177
    sget-object v0, LP/g;->t:[B

    .line 178
    .line 179
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 180
    .line 181
    .line 182
    move-result v0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_3
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 183
    if-eqz v0, :cond_9

    .line 184
    .line 185
    :cond_8
    const/4 v15, 0x1

    .line 186
    :cond_9
    :goto_4
    if-eqz v13, :cond_b

    .line 187
    .line 188
    if-eqz v14, :cond_a

    .line 189
    .line 190
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V

    .line 191
    .line 192
    .line 193
    const/16 v0, 0xc

    .line 194
    .line 195
    goto :goto_9

    .line 196
    :cond_a
    if-eqz v15, :cond_b

    .line 197
    .line 198
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V

    .line 199
    .line 200
    .line 201
    const/16 v0, 0xf

    .line 202
    .line 203
    goto :goto_9

    .line 204
    :cond_b
    :goto_5
    add-long/2addr v4, v10

    .line 205
    goto :goto_3

    .line 206
    :catch_1
    const/16 v16, 0x0

    .line 207
    .line 208
    :goto_6
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V

    .line 209
    .line 210
    .line 211
    :cond_c
    move/from16 v0, v16

    .line 212
    .line 213
    goto :goto_9

    .line 214
    :cond_d
    const/16 v16, 0x0

    .line 215
    .line 216
    goto :goto_6

    .line 217
    :catchall_1
    move-exception v0

    .line 218
    const/4 v4, 0x0

    .line 219
    goto :goto_7

    .line 220
    :catch_2
    const/16 v16, 0x0

    .line 221
    .line 222
    const/4 v6, 0x0

    .line 223
    goto :goto_8

    .line 224
    :goto_7
    if-eqz v4, :cond_e

    .line 225
    .line 226
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 227
    .line 228
    .line 229
    :cond_e
    throw v0

    .line 230
    :catch_3
    :goto_8
    if-eqz v6, :cond_c

    .line 231
    .line 232
    goto :goto_6

    .line 233
    :goto_9
    if-eqz v0, :cond_f

    .line 234
    .line 235
    return v0

    .line 236
    :cond_f
    :try_start_5
    new-instance v2, LP/b;

    .line 237
    .line 238
    invoke-direct {v2, v3}, LP/b;-><init>([B)V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_4
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 239
    .line 240
    .line 241
    :try_start_6
    invoke-static {v2}, LP/g;->q(LP/b;)Ljava/nio/ByteOrder;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    iput-object v0, v1, LP/g;->e:Ljava/nio/ByteOrder;

    .line 246
    .line 247
    iput-object v0, v2, LP/b;->c:Ljava/nio/ByteOrder;

    .line 248
    .line 249
    invoke-virtual {v2}, LP/b;->readShort()S

    .line 250
    .line 251
    .line 252
    move-result v0
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_5
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 253
    const/16 v4, 0x4f52

    .line 254
    .line 255
    if-eq v0, v4, :cond_11

    .line 256
    .line 257
    const/16 v4, 0x5352

    .line 258
    .line 259
    if-ne v0, v4, :cond_10

    .line 260
    .line 261
    goto :goto_a

    .line 262
    :cond_10
    move/from16 v0, v16

    .line 263
    .line 264
    goto :goto_b

    .line 265
    :cond_11
    :goto_a
    const/4 v0, 0x1

    .line 266
    :goto_b
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V

    .line 267
    .line 268
    .line 269
    goto :goto_e

    .line 270
    :catchall_2
    move-exception v0

    .line 271
    move-object v4, v2

    .line 272
    goto :goto_c

    .line 273
    :catchall_3
    move-exception v0

    .line 274
    const/4 v4, 0x0

    .line 275
    goto :goto_c

    .line 276
    :catch_4
    const/4 v2, 0x0

    .line 277
    goto :goto_d

    .line 278
    :goto_c
    if-eqz v4, :cond_12

    .line 279
    .line 280
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 281
    .line 282
    .line 283
    :cond_12
    throw v0

    .line 284
    :catch_5
    :goto_d
    if-eqz v2, :cond_13

    .line 285
    .line 286
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V

    .line 287
    .line 288
    .line 289
    :cond_13
    move/from16 v0, v16

    .line 290
    .line 291
    :goto_e
    if-eqz v0, :cond_14

    .line 292
    .line 293
    const/4 v0, 0x7

    .line 294
    return v0

    .line 295
    :cond_14
    :try_start_7
    new-instance v2, LP/b;

    .line 296
    .line 297
    invoke-direct {v2, v3}, LP/b;-><init>([B)V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 298
    .line 299
    .line 300
    :try_start_8
    invoke-static {v2}, LP/g;->q(LP/b;)Ljava/nio/ByteOrder;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    iput-object v0, v1, LP/g;->e:Ljava/nio/ByteOrder;

    .line 305
    .line 306
    iput-object v0, v2, LP/b;->c:Ljava/nio/ByteOrder;

    .line 307
    .line 308
    invoke-virtual {v2}, LP/b;->readShort()S

    .line 309
    .line 310
    .line 311
    move-result v0
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_6
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 312
    const/16 v4, 0x55

    .line 313
    .line 314
    if-ne v0, v4, :cond_15

    .line 315
    .line 316
    const/4 v0, 0x1

    .line 317
    goto :goto_f

    .line 318
    :cond_15
    move/from16 v0, v16

    .line 319
    .line 320
    :goto_f
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V

    .line 321
    .line 322
    .line 323
    goto :goto_12

    .line 324
    :catchall_4
    move-exception v0

    .line 325
    move-object v4, v2

    .line 326
    goto :goto_10

    .line 327
    :catch_6
    move-object v4, v2

    .line 328
    goto :goto_11

    .line 329
    :catchall_5
    move-exception v0

    .line 330
    const/4 v4, 0x0

    .line 331
    goto :goto_10

    .line 332
    :catch_7
    const/4 v4, 0x0

    .line 333
    goto :goto_11

    .line 334
    :goto_10
    if-eqz v4, :cond_16

    .line 335
    .line 336
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 337
    .line 338
    .line 339
    :cond_16
    throw v0

    .line 340
    :goto_11
    if-eqz v4, :cond_17

    .line 341
    .line 342
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 343
    .line 344
    .line 345
    :cond_17
    move/from16 v0, v16

    .line 346
    .line 347
    :goto_12
    if-eqz v0, :cond_18

    .line 348
    .line 349
    const/16 v0, 0xa

    .line 350
    .line 351
    return v0

    .line 352
    :cond_18
    move/from16 v0, v16

    .line 353
    .line 354
    :goto_13
    sget-object v2, LP/g;->w:[B

    .line 355
    .line 356
    array-length v4, v2

    .line 357
    if-ge v0, v4, :cond_1a

    .line 358
    .line 359
    aget-byte v4, v3, v0

    .line 360
    .line 361
    aget-byte v2, v2, v0

    .line 362
    .line 363
    if-eq v4, v2, :cond_19

    .line 364
    .line 365
    move/from16 v0, v16

    .line 366
    .line 367
    goto :goto_14

    .line 368
    :cond_19
    add-int/lit8 v0, v0, 0x1

    .line 369
    .line 370
    goto :goto_13

    .line 371
    :cond_1a
    const/4 v0, 0x1

    .line 372
    :goto_14
    if-eqz v0, :cond_1b

    .line 373
    .line 374
    const/16 v0, 0xd

    .line 375
    .line 376
    return v0

    .line 377
    :cond_1b
    move/from16 v0, v16

    .line 378
    .line 379
    :goto_15
    sget-object v2, LP/g;->y:[B

    .line 380
    .line 381
    array-length v4, v2

    .line 382
    if-ge v0, v4, :cond_1d

    .line 383
    .line 384
    aget-byte v4, v3, v0

    .line 385
    .line 386
    aget-byte v2, v2, v0

    .line 387
    .line 388
    if-eq v4, v2, :cond_1c

    .line 389
    .line 390
    :goto_16
    move/from16 v5, v16

    .line 391
    .line 392
    goto :goto_18

    .line 393
    :cond_1c
    add-int/lit8 v0, v0, 0x1

    .line 394
    .line 395
    goto :goto_15

    .line 396
    :cond_1d
    move/from16 v0, v16

    .line 397
    .line 398
    :goto_17
    sget-object v4, LP/g;->z:[B

    .line 399
    .line 400
    array-length v5, v4

    .line 401
    if-ge v0, v5, :cond_1f

    .line 402
    .line 403
    array-length v5, v2

    .line 404
    add-int/2addr v5, v0

    .line 405
    add-int/2addr v5, v7

    .line 406
    aget-byte v5, v3, v5

    .line 407
    .line 408
    aget-byte v4, v4, v0

    .line 409
    .line 410
    if-eq v5, v4, :cond_1e

    .line 411
    .line 412
    goto :goto_16

    .line 413
    :cond_1e
    add-int/lit8 v0, v0, 0x1

    .line 414
    .line 415
    goto :goto_17

    .line 416
    :cond_1f
    const/4 v5, 0x1

    .line 417
    :goto_18
    if-eqz v5, :cond_20

    .line 418
    .line 419
    const/16 v0, 0xe

    .line 420
    .line 421
    return v0

    .line 422
    :cond_20
    return v16

    .line 423
    :cond_21
    const/16 v16, 0x0

    .line 424
    .line 425
    add-int/lit8 v5, v5, 0x1

    .line 426
    .line 427
    goto/16 :goto_1

    .line 428
    .line 429
    :cond_22
    const/16 v0, 0x9

    .line 430
    .line 431
    return v0

    .line 432
    :cond_23
    const/16 v16, 0x0

    .line 433
    .line 434
    add-int/lit8 v4, v4, 0x1

    .line 435
    .line 436
    goto/16 :goto_0

    .line 437
    .line 438
    :cond_24
    return v7
.end method

.method public final g(LP/f;)V
    .locals 6

    .line 1
    invoke-virtual {p0, p1}, LP/g;->j(LP/f;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    aget-object v1, p1, v0

    .line 8
    .line 9
    const-string v2, "MakerNote"

    .line 10
    .line 11
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, LP/c;

    .line 16
    .line 17
    if-eqz v1, :cond_6

    .line 18
    .line 19
    new-instance v2, LP/f;

    .line 20
    .line 21
    iget-object v1, v1, LP/c;->d:[B

    .line 22
    .line 23
    invoke-direct {v2, v1}, LP/f;-><init>([B)V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 27
    .line 28
    iput-object v1, v2, LP/b;->c:Ljava/nio/ByteOrder;

    .line 29
    .line 30
    sget-object v1, LP/g;->u:[B

    .line 31
    .line 32
    array-length v3, v1

    .line 33
    new-array v3, v3, [B

    .line 34
    .line 35
    invoke-virtual {v2, v3}, LP/b;->readFully([B)V

    .line 36
    .line 37
    .line 38
    const-wide/16 v4, 0x0

    .line 39
    .line 40
    invoke-virtual {v2, v4, v5}, LP/f;->b(J)V

    .line 41
    .line 42
    .line 43
    sget-object v4, LP/g;->v:[B

    .line 44
    .line 45
    array-length v5, v4

    .line 46
    new-array v5, v5, [B

    .line 47
    .line 48
    invoke-virtual {v2, v5}, LP/b;->readFully([B)V

    .line 49
    .line 50
    .line 51
    invoke-static {v3, v1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    const-wide/16 v3, 0x8

    .line 58
    .line 59
    invoke-virtual {v2, v3, v4}, LP/f;->b(J)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    invoke-static {v5, v4}, Ljava/util/Arrays;->equals([B[B)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_1

    .line 68
    .line 69
    const-wide/16 v3, 0xc

    .line 70
    .line 71
    invoke-virtual {v2, v3, v4}, LP/f;->b(J)V

    .line 72
    .line 73
    .line 74
    :cond_1
    :goto_0
    const/4 v1, 0x6

    .line 75
    invoke-virtual {p0, v2, v1}, LP/g;->s(LP/f;I)V

    .line 76
    .line 77
    .line 78
    const/4 v1, 0x7

    .line 79
    aget-object v2, p1, v1

    .line 80
    .line 81
    const-string v3, "PreviewImageStart"

    .line 82
    .line 83
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    check-cast v2, LP/c;

    .line 88
    .line 89
    aget-object v1, p1, v1

    .line 90
    .line 91
    const-string v3, "PreviewImageLength"

    .line 92
    .line 93
    invoke-virtual {v1, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    check-cast v1, LP/c;

    .line 98
    .line 99
    if-eqz v2, :cond_2

    .line 100
    .line 101
    if-eqz v1, :cond_2

    .line 102
    .line 103
    const/4 v3, 0x5

    .line 104
    aget-object v4, p1, v3

    .line 105
    .line 106
    const-string v5, "JPEGInterchangeFormat"

    .line 107
    .line 108
    invoke-virtual {v4, v5, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    aget-object v2, p1, v3

    .line 112
    .line 113
    const-string v3, "JPEGInterchangeFormatLength"

    .line 114
    .line 115
    invoke-virtual {v2, v3, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    :cond_2
    const/16 v1, 0x8

    .line 119
    .line 120
    aget-object v1, p1, v1

    .line 121
    .line 122
    const-string v2, "AspectFrame"

    .line 123
    .line 124
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    check-cast v1, LP/c;

    .line 129
    .line 130
    if-eqz v1, :cond_6

    .line 131
    .line 132
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 133
    .line 134
    invoke-virtual {v1, v2}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    check-cast v1, [I

    .line 139
    .line 140
    if-eqz v1, :cond_5

    .line 141
    .line 142
    array-length v2, v1

    .line 143
    const/4 v3, 0x4

    .line 144
    if-eq v2, v3, :cond_3

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :cond_3
    const/4 v2, 0x2

    .line 148
    aget v2, v1, v2

    .line 149
    .line 150
    const/4 v3, 0x0

    .line 151
    aget v4, v1, v3

    .line 152
    .line 153
    if-le v2, v4, :cond_6

    .line 154
    .line 155
    const/4 v5, 0x3

    .line 156
    aget v5, v1, v5

    .line 157
    .line 158
    aget v1, v1, v0

    .line 159
    .line 160
    if-le v5, v1, :cond_6

    .line 161
    .line 162
    sub-int/2addr v2, v4

    .line 163
    add-int/2addr v2, v0

    .line 164
    sub-int/2addr v5, v1

    .line 165
    add-int/2addr v5, v0

    .line 166
    if-ge v2, v5, :cond_4

    .line 167
    .line 168
    add-int/2addr v2, v5

    .line 169
    sub-int v5, v2, v5

    .line 170
    .line 171
    sub-int/2addr v2, v5

    .line 172
    :cond_4
    iget-object v0, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 173
    .line 174
    invoke-static {v2, v0}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 179
    .line 180
    invoke-static {v5, v1}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    aget-object v2, p1, v3

    .line 185
    .line 186
    const-string v4, "ImageWidth"

    .line 187
    .line 188
    invoke-virtual {v2, v4, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    aget-object p1, p1, v3

    .line 192
    .line 193
    const-string v0, "ImageLength"

    .line 194
    .line 195
    invoke-virtual {p1, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    return-void

    .line 199
    :cond_5
    :goto_1
    new-instance p1, Ljava/lang/StringBuilder;

    .line 200
    .line 201
    const-string v0, "Invalid aspect frame values. frame="

    .line 202
    .line 203
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    invoke-static {v1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 211
    .line 212
    .line 213
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    const-string v0, "ExifInterface"

    .line 218
    .line 219
    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 220
    .line 221
    .line 222
    :cond_6
    return-void
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final h(LP/b;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    sget-boolean v2, LP/g;->l:Z

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    :cond_0
    sget-object v2, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 13
    .line 14
    iput-object v2, v0, LP/b;->c:Ljava/nio/ByteOrder;

    .line 15
    .line 16
    iget v2, v0, LP/b;->b:I

    .line 17
    .line 18
    sget-object v3, LP/g;->w:[B

    .line 19
    .line 20
    array-length v3, v3

    .line 21
    invoke-virtual {v0, v3}, LP/b;->a(I)V

    .line 22
    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    move v4, v3

    .line 26
    move v5, v4

    .line 27
    :goto_0
    if-eqz v4, :cond_1

    .line 28
    .line 29
    if-nez v5, :cond_4

    .line 30
    .line 31
    :cond_1
    :try_start_0
    invoke-virtual {v0}, LP/b;->readInt()I

    .line 32
    .line 33
    .line 34
    move-result v6

    .line 35
    invoke-virtual {v0}, LP/b;->readInt()I

    .line 36
    .line 37
    .line 38
    move-result v7

    .line 39
    iget v8, v0, LP/b;->b:I

    .line 40
    .line 41
    add-int v9, v8, v6

    .line 42
    .line 43
    add-int/lit8 v9, v9, 0x4

    .line 44
    .line 45
    sub-int/2addr v8, v2

    .line 46
    const/16 v10, 0x10

    .line 47
    .line 48
    if-ne v8, v10, :cond_3

    .line 49
    .line 50
    const v10, 0x49484452

    .line 51
    .line 52
    .line 53
    if-ne v7, v10, :cond_2

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    new-instance v0, Ljava/io/IOException;

    .line 57
    .line 58
    const-string v2, "Encountered invalid PNG file--IHDR chunk should appear as the first chunk"

    .line 59
    .line 60
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw v0

    .line 64
    :catch_0
    move-exception v0

    .line 65
    goto/16 :goto_3

    .line 66
    .line 67
    :cond_3
    :goto_1
    const v10, 0x49454e44    # 808164.25f

    .line 68
    .line 69
    .line 70
    if-ne v7, v10, :cond_5

    .line 71
    .line 72
    :cond_4
    return-void

    .line 73
    :cond_5
    const v10, 0x65584966

    .line 74
    .line 75
    .line 76
    const/4 v11, 0x1

    .line 77
    if-ne v7, v10, :cond_7

    .line 78
    .line 79
    if-nez v4, :cond_7

    .line 80
    .line 81
    iput v8, v1, LP/g;->g:I

    .line 82
    .line 83
    new-array v4, v6, [B

    .line 84
    .line 85
    invoke-virtual {v0, v4}, LP/b;->readFully([B)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0}, LP/b;->readInt()I

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    new-instance v8, Ljava/util/zip/CRC32;

    .line 93
    .line 94
    invoke-direct {v8}, Ljava/util/zip/CRC32;-><init>()V

    .line 95
    .line 96
    .line 97
    ushr-int/lit8 v10, v7, 0x18

    .line 98
    .line 99
    invoke-virtual {v8, v10}, Ljava/util/zip/CRC32;->update(I)V

    .line 100
    .line 101
    .line 102
    ushr-int/lit8 v10, v7, 0x10

    .line 103
    .line 104
    invoke-virtual {v8, v10}, Ljava/util/zip/CRC32;->update(I)V

    .line 105
    .line 106
    .line 107
    ushr-int/lit8 v10, v7, 0x8

    .line 108
    .line 109
    invoke-virtual {v8, v10}, Ljava/util/zip/CRC32;->update(I)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v8, v7}, Ljava/util/zip/CRC32;->update(I)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v8, v4}, Ljava/util/zip/CRC32;->update([B)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v8}, Ljava/util/zip/CRC32;->getValue()J

    .line 119
    .line 120
    .line 121
    move-result-wide v12

    .line 122
    long-to-int v7, v12

    .line 123
    if-ne v7, v6, :cond_6

    .line 124
    .line 125
    invoke-virtual {v1, v4, v3}, LP/g;->r([BI)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v1}, LP/g;->x()V

    .line 129
    .line 130
    .line 131
    new-instance v6, LP/b;

    .line 132
    .line 133
    invoke-direct {v6, v4}, LP/b;-><init>([B)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v1, v6}, LP/g;->u(LP/b;)V

    .line 137
    .line 138
    .line 139
    move v4, v11

    .line 140
    goto :goto_2

    .line 141
    :cond_6
    new-instance v0, Ljava/io/IOException;

    .line 142
    .line 143
    new-instance v2, Ljava/lang/StringBuilder;

    .line 144
    .line 145
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 146
    .line 147
    .line 148
    const-string v3, "Encountered invalid CRC value for PNG-EXIF chunk.\n recorded CRC value: "

    .line 149
    .line 150
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    const-string v3, ", calculated CRC value: "

    .line 157
    .line 158
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-virtual {v8}, Ljava/util/zip/CRC32;->getValue()J

    .line 162
    .line 163
    .line 164
    move-result-wide v3

    .line 165
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    throw v0

    .line 176
    :cond_7
    const v8, 0x69545874

    .line 177
    .line 178
    .line 179
    if-ne v7, v8, :cond_8

    .line 180
    .line 181
    if-nez v5, :cond_8

    .line 182
    .line 183
    sget-object v7, LP/g;->x:[B

    .line 184
    .line 185
    array-length v8, v7

    .line 186
    if-lt v6, v8, :cond_8

    .line 187
    .line 188
    array-length v8, v7

    .line 189
    new-array v10, v8, [B

    .line 190
    .line 191
    invoke-virtual {v0, v10}, LP/b;->readFully([B)V

    .line 192
    .line 193
    .line 194
    invoke-static {v10, v7}, Ljava/util/Arrays;->equals([B[B)Z

    .line 195
    .line 196
    .line 197
    move-result v7

    .line 198
    if-eqz v7, :cond_8

    .line 199
    .line 200
    iget v5, v0, LP/b;->b:I

    .line 201
    .line 202
    sub-int/2addr v5, v2

    .line 203
    sub-int/2addr v6, v8

    .line 204
    new-array v15, v6, [B

    .line 205
    .line 206
    invoke-virtual {v0, v15}, LP/b;->readFully([B)V

    .line 207
    .line 208
    .line 209
    new-instance v12, LP/c;

    .line 210
    .line 211
    const/16 v16, 0x1

    .line 212
    .line 213
    int-to-long v13, v5

    .line 214
    move/from16 v17, v6

    .line 215
    .line 216
    invoke-direct/range {v12 .. v17}, LP/c;-><init>(J[BII)V

    .line 217
    .line 218
    .line 219
    iput-object v12, v1, LP/g;->k:LP/c;

    .line 220
    .line 221
    move v5, v11

    .line 222
    :cond_8
    :goto_2
    iget v6, v0, LP/b;->b:I

    .line 223
    .line 224
    sub-int/2addr v9, v6

    .line 225
    invoke-virtual {v0, v9}, LP/b;->a(I)V
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 226
    .line 227
    .line 228
    goto/16 :goto_0

    .line 229
    .line 230
    :goto_3
    new-instance v2, Ljava/io/IOException;

    .line 231
    .line 232
    const-string v3, "Encountered corrupt PNG file."

    .line 233
    .line 234
    invoke-direct {v2, v3, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 235
    .line 236
    .line 237
    throw v2
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final i(LP/b;)V
    .locals 6

    .line 1
    sget-boolean v0, LP/g;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    :cond_0
    const/16 v0, 0x54

    .line 9
    .line 10
    invoke-virtual {p1, v0}, LP/b;->a(I)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x4

    .line 14
    new-array v1, v0, [B

    .line 15
    .line 16
    new-array v2, v0, [B

    .line 17
    .line 18
    new-array v0, v0, [B

    .line 19
    .line 20
    invoke-virtual {p1, v1}, LP/b;->readFully([B)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, v2}, LP/b;->readFully([B)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, v0}, LP/b;->readFully([B)V

    .line 27
    .line 28
    .line 29
    invoke-static {v1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v1}, Ljava/nio/ByteBuffer;->getInt()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    invoke-static {v2}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->getInt()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-static {v0}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    new-array v2, v2, [B

    .line 54
    .line 55
    iget v3, p1, LP/b;->b:I

    .line 56
    .line 57
    sub-int v3, v1, v3

    .line 58
    .line 59
    invoke-virtual {p1, v3}, LP/b;->a(I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1, v2}, LP/b;->readFully([B)V

    .line 63
    .line 64
    .line 65
    new-instance v3, LP/b;

    .line 66
    .line 67
    invoke-direct {v3, v2}, LP/b;-><init>([B)V

    .line 68
    .line 69
    .line 70
    const/4 v2, 0x5

    .line 71
    invoke-virtual {p0, v3, v1, v2}, LP/g;->e(LP/b;II)V

    .line 72
    .line 73
    .line 74
    iget v1, p1, LP/b;->b:I

    .line 75
    .line 76
    sub-int/2addr v0, v1

    .line 77
    invoke-virtual {p1, v0}, LP/b;->a(I)V

    .line 78
    .line 79
    .line 80
    sget-object v0, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 81
    .line 82
    iput-object v0, p1, LP/b;->c:Ljava/nio/ByteOrder;

    .line 83
    .line 84
    invoke-virtual {p1}, LP/b;->readInt()I

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    const/4 v1, 0x0

    .line 89
    move v2, v1

    .line 90
    :goto_0
    if-ge v2, v0, :cond_2

    .line 91
    .line 92
    invoke-virtual {p1}, LP/b;->readUnsignedShort()I

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    invoke-virtual {p1}, LP/b;->readUnsignedShort()I

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    sget-object v5, LP/g;->E:LP/d;

    .line 101
    .line 102
    iget v5, v5, LP/d;->a:I

    .line 103
    .line 104
    if-ne v3, v5, :cond_1

    .line 105
    .line 106
    invoke-virtual {p1}, LP/b;->readShort()S

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    invoke-virtual {p1}, LP/b;->readShort()S

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 115
    .line 116
    invoke-static {v0, v2}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 121
    .line 122
    invoke-static {p1, v2}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iget-object v2, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 127
    .line 128
    aget-object v3, v2, v1

    .line 129
    .line 130
    const-string v4, "ImageLength"

    .line 131
    .line 132
    invoke-virtual {v3, v4, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    aget-object v0, v2, v1

    .line 136
    .line 137
    const-string v1, "ImageWidth"

    .line 138
    .line 139
    invoke-virtual {v0, v1, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    return-void

    .line 143
    :cond_1
    invoke-virtual {p1, v4}, LP/b;->a(I)V

    .line 144
    .line 145
    .line 146
    add-int/lit8 v2, v2, 0x1

    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_2
    return-void
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final j(LP/f;)V
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, LP/g;->o(LP/f;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, p1, v0}, LP/g;->s(LP/f;I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p1, v0}, LP/g;->w(LP/f;I)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x5

    .line 12
    invoke-virtual {p0, p1, v0}, LP/g;->w(LP/f;I)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x4

    .line 16
    invoke-virtual {p0, p1, v0}, LP/g;->w(LP/f;I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, LP/g;->x()V

    .line 20
    .line 21
    .line 22
    iget p1, p0, LP/g;->b:I

    .line 23
    .line 24
    const/16 v0, 0x8

    .line 25
    .line 26
    if-ne p1, v0, :cond_0

    .line 27
    .line 28
    iget-object p1, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 29
    .line 30
    const/4 v0, 0x1

    .line 31
    aget-object v1, p1, v0

    .line 32
    .line 33
    const-string v2, "MakerNote"

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, LP/c;

    .line 40
    .line 41
    if-eqz v1, :cond_0

    .line 42
    .line 43
    new-instance v2, LP/f;

    .line 44
    .line 45
    iget-object v1, v1, LP/c;->d:[B

    .line 46
    .line 47
    invoke-direct {v2, v1}, LP/f;-><init>([B)V

    .line 48
    .line 49
    .line 50
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 51
    .line 52
    iput-object v1, v2, LP/b;->c:Ljava/nio/ByteOrder;

    .line 53
    .line 54
    const/4 v1, 0x6

    .line 55
    invoke-virtual {v2, v1}, LP/b;->a(I)V

    .line 56
    .line 57
    .line 58
    const/16 v1, 0x9

    .line 59
    .line 60
    invoke-virtual {p0, v2, v1}, LP/g;->s(LP/f;I)V

    .line 61
    .line 62
    .line 63
    aget-object v1, p1, v1

    .line 64
    .line 65
    const-string v2, "ColorSpace"

    .line 66
    .line 67
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    check-cast v1, LP/c;

    .line 72
    .line 73
    if-eqz v1, :cond_0

    .line 74
    .line 75
    aget-object p1, p1, v0

    .line 76
    .line 77
    invoke-virtual {p1, v2, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    :cond_0
    return-void
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final k(LP/f;)V
    .locals 5

    .line 1
    sget-boolean v0, LP/g;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0, p1}, LP/g;->j(LP/f;)V

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    aget-object v1, p1, v0

    .line 15
    .line 16
    const-string v2, "JpgFromRaw"

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, LP/c;

    .line 23
    .line 24
    if-eqz v1, :cond_1

    .line 25
    .line 26
    new-instance v2, LP/b;

    .line 27
    .line 28
    iget-object v3, v1, LP/c;->d:[B

    .line 29
    .line 30
    invoke-direct {v2, v3}, LP/b;-><init>([B)V

    .line 31
    .line 32
    .line 33
    iget-wide v3, v1, LP/c;->c:J

    .line 34
    .line 35
    long-to-int v1, v3

    .line 36
    const/4 v3, 0x5

    .line 37
    invoke-virtual {p0, v2, v1, v3}, LP/g;->e(LP/b;II)V

    .line 38
    .line 39
    .line 40
    :cond_1
    aget-object v0, p1, v0

    .line 41
    .line 42
    const-string v1, "ISO"

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, LP/c;

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    aget-object v2, p1, v1

    .line 52
    .line 53
    const-string v3, "PhotographicSensitivity"

    .line 54
    .line 55
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    check-cast v2, LP/c;

    .line 60
    .line 61
    if-eqz v0, :cond_2

    .line 62
    .line 63
    if-nez v2, :cond_2

    .line 64
    .line 65
    aget-object p1, p1, v1

    .line 66
    .line 67
    invoke-virtual {p1, v3, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    :cond_2
    return-void
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final l(LP/b;)V
    .locals 5

    .line 1
    sget-boolean v0, LP/g;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    :cond_0
    sget-object v0, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 9
    .line 10
    iput-object v0, p1, LP/b;->c:Ljava/nio/ByteOrder;

    .line 11
    .line 12
    sget-object v0, LP/g;->y:[B

    .line 13
    .line 14
    array-length v0, v0

    .line 15
    invoke-virtual {p1, v0}, LP/b;->a(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1}, LP/b;->readInt()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    add-int/lit8 v0, v0, 0x8

    .line 23
    .line 24
    sget-object v1, LP/g;->z:[B

    .line 25
    .line 26
    array-length v2, v1

    .line 27
    invoke-virtual {p1, v2}, LP/b;->a(I)V

    .line 28
    .line 29
    .line 30
    array-length v1, v1

    .line 31
    add-int/lit8 v1, v1, 0x8

    .line 32
    .line 33
    :goto_0
    const/4 v2, 0x4

    .line 34
    :try_start_0
    new-array v2, v2, [B

    .line 35
    .line 36
    invoke-virtual {p1, v2}, LP/b;->readFully([B)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1}, LP/b;->readInt()I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    add-int/lit8 v1, v1, 0x8

    .line 44
    .line 45
    sget-object v4, LP/g;->A:[B

    .line 46
    .line 47
    invoke-static {v4, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-eqz v2, :cond_2

    .line 52
    .line 53
    new-array v0, v3, [B

    .line 54
    .line 55
    invoke-virtual {p1, v0}, LP/b;->readFully([B)V

    .line 56
    .line 57
    .line 58
    sget-object p1, LP/g;->M:[B

    .line 59
    .line 60
    invoke-static {v0, p1}, LE1/i;->O([B[B)Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-eqz v2, :cond_1

    .line 65
    .line 66
    array-length p1, p1

    .line 67
    invoke-static {v0, p1, v3}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    goto :goto_1

    .line 72
    :catch_0
    move-exception p1

    .line 73
    goto :goto_2

    .line 74
    :cond_1
    :goto_1
    iput v1, p0, LP/g;->g:I

    .line 75
    .line 76
    const/4 p1, 0x0

    .line 77
    invoke-virtual {p0, v0, p1}, LP/g;->r([BI)V

    .line 78
    .line 79
    .line 80
    new-instance p1, LP/b;

    .line 81
    .line 82
    invoke-direct {p1, v0}, LP/b;-><init>([B)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0, p1}, LP/g;->u(LP/b;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :cond_2
    rem-int/lit8 v2, v3, 0x2

    .line 90
    .line 91
    const/4 v4, 0x1

    .line 92
    if-ne v2, v4, :cond_3

    .line 93
    .line 94
    add-int/lit8 v3, v3, 0x1

    .line 95
    .line 96
    :cond_3
    add-int/2addr v1, v3

    .line 97
    if-ne v1, v0, :cond_4

    .line 98
    .line 99
    return-void

    .line 100
    :cond_4
    if-gt v1, v0, :cond_5

    .line 101
    .line 102
    invoke-virtual {p1, v3}, LP/b;->a(I)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_5
    new-instance p1, Ljava/io/IOException;

    .line 107
    .line 108
    const-string v0, "Encountered WebP file with invalid chunk size"

    .line 109
    .line 110
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p1
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 114
    :goto_2
    new-instance v0, Ljava/io/IOException;

    .line 115
    .line 116
    const-string v1, "Encountered corrupt WebP file."

    .line 117
    .line 118
    invoke-direct {v0, v1, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 119
    .line 120
    .line 121
    throw v0
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final m(LP/b;Ljava/util/HashMap;)V
    .locals 3

    .line 1
    const-string v0, "JPEGInterchangeFormat"

    .line 2
    .line 3
    invoke-virtual {p2, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, LP/c;

    .line 8
    .line 9
    const-string v1, "JPEGInterchangeFormatLength"

    .line 10
    .line 11
    invoke-virtual {p2, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, LP/c;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    if-eqz p2, :cond_1

    .line 20
    .line 21
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p2, v1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    iget v1, p0, LP/g;->b:I

    .line 34
    .line 35
    const/4 v2, 0x7

    .line 36
    if-ne v1, v2, :cond_0

    .line 37
    .line 38
    iget v1, p0, LP/g;->h:I

    .line 39
    .line 40
    add-int/2addr v0, v1

    .line 41
    :cond_0
    if-lez v0, :cond_1

    .line 42
    .line 43
    if-lez p2, :cond_1

    .line 44
    .line 45
    iget-object v1, p0, LP/g;->a:Ljava/io/FileDescriptor;

    .line 46
    .line 47
    if-nez v1, :cond_1

    .line 48
    .line 49
    new-array p2, p2, [B

    .line 50
    .line 51
    invoke-virtual {p1, v0}, LP/b;->a(I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, p2}, LP/b;->readFully([B)V

    .line 55
    .line 56
    .line 57
    :cond_1
    return-void
    .line 58
    .line 59
    .line 60
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
.end method

.method public final n(Ljava/util/HashMap;)Z
    .locals 2

    .line 1
    const-string v0, "ImageLength"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, LP/c;

    .line 8
    .line 9
    const-string v1, "ImageWidth"

    .line 10
    .line 11
    invoke-virtual {p1, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, LP/c;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p1, v1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    const/16 v1, 0x200

    .line 34
    .line 35
    if-gt v0, v1, :cond_0

    .line 36
    .line 37
    if-gt p1, v1, :cond_0

    .line 38
    .line 39
    const/4 p1, 0x1

    .line 40
    return p1

    .line 41
    :cond_0
    const/4 p1, 0x0

    .line 42
    return p1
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

.method public final o(LP/f;)V
    .locals 3

    .line 1
    invoke-static {p1}, LP/g;->q(LP/b;)Ljava/nio/ByteOrder;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 6
    .line 7
    iput-object v0, p1, LP/b;->c:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    invoke-virtual {p1}, LP/b;->readUnsignedShort()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget v1, p0, LP/g;->b:I

    .line 14
    .line 15
    const/4 v2, 0x7

    .line 16
    if-eq v1, v2, :cond_1

    .line 17
    .line 18
    const/16 v2, 0xa

    .line 19
    .line 20
    if-eq v1, v2, :cond_1

    .line 21
    .line 22
    const/16 v1, 0x2a

    .line 23
    .line 24
    if-ne v0, v1, :cond_0

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance p1, Ljava/io/IOException;

    .line 28
    .line 29
    new-instance v1, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    const-string v2, "Invalid start code: "

    .line 32
    .line 33
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p1

    .line 51
    :cond_1
    :goto_0
    invoke-virtual {p1}, LP/b;->readInt()I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    const/16 v1, 0x8

    .line 56
    .line 57
    if-lt v0, v1, :cond_3

    .line 58
    .line 59
    add-int/lit8 v0, v0, -0x8

    .line 60
    .line 61
    if-lez v0, :cond_2

    .line 62
    .line 63
    invoke-virtual {p1, v0}, LP/b;->a(I)V

    .line 64
    .line 65
    .line 66
    :cond_2
    return-void

    .line 67
    :cond_3
    new-instance p1, Ljava/io/IOException;

    .line 68
    .line 69
    const-string v1, "Invalid first Ifd offset: "

    .line 70
    .line 71
    invoke-static {v0, v1}, LC1/b;->d(ILjava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p1
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final p()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 3
    .line 4
    array-length v2, v1

    .line 5
    if-ge v0, v2, :cond_1

    .line 6
    .line 7
    aget-object v2, v1, v0

    .line 8
    .line 9
    invoke-virtual {v2}, Ljava/util/HashMap;->size()I

    .line 10
    .line 11
    .line 12
    aget-object v1, v1, v0

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Ljava/util/Map$Entry;

    .line 33
    .line 34
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    check-cast v3, LP/c;

    .line 39
    .line 40
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {v3}, LP/c;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 50
    .line 51
    invoke-virtual {v3, v2}, LP/c;->f(Ljava/nio/ByteOrder;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    return-void
    .line 59
    .line 60
.end method

.method public final r([BI)V
    .locals 1

    .line 1
    new-instance v0, LP/f;

    .line 2
    .line 3
    invoke-direct {v0, p1}, LP/f;-><init>([B)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, LP/g;->o(LP/f;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, v0, p2}, LP/g;->s(LP/f;I)V

    .line 10
    .line 11
    .line 12
    return-void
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
.end method

.method public final s(LP/f;I)V
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget v3, v1, LP/b;->b:I

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    iget-object v4, v0, LP/g;->d:Ljava/util/HashSet;

    .line 14
    .line 15
    invoke-virtual {v4, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    invoke-virtual {v1}, LP/b;->readShort()S

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-gtz v3, :cond_0

    .line 23
    .line 24
    goto/16 :goto_11

    .line 25
    .line 26
    :cond_0
    const/4 v6, 0x0

    .line 27
    :goto_0
    const/4 v7, 0x5

    .line 28
    sget-boolean v9, LP/g;->l:Z

    .line 29
    .line 30
    iget-object v12, v0, LP/g;->c:[Ljava/util/HashMap;

    .line 31
    .line 32
    if-ge v6, v3, :cond_25

    .line 33
    .line 34
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 35
    .line 36
    .line 37
    move-result v14

    .line 38
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 39
    .line 40
    .line 41
    move-result v15

    .line 42
    const/16 v22, 0x0

    .line 43
    .line 44
    invoke-virtual {v1}, LP/b;->readInt()I

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    const-wide/16 v16, 0x0

    .line 49
    .line 50
    iget v10, v1, LP/b;->b:I

    .line 51
    .line 52
    int-to-long v10, v10

    .line 53
    const-wide/16 v18, 0x4

    .line 54
    .line 55
    add-long v10, v10, v18

    .line 56
    .line 57
    sget-object v20, LP/g;->H:[Ljava/util/HashMap;

    .line 58
    .line 59
    const/16 v21, 0x1

    .line 60
    .line 61
    aget-object v8, v20, v2

    .line 62
    .line 63
    const/16 v20, 0x4

    .line 64
    .line 65
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object v13

    .line 69
    invoke-virtual {v8, v13}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v8

    .line 73
    check-cast v8, LP/d;

    .line 74
    .line 75
    const/16 v23, 0x2

    .line 76
    .line 77
    if-eqz v9, :cond_2

    .line 78
    .line 79
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v24

    .line 83
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 84
    .line 85
    .line 86
    move-result-object v25

    .line 87
    const/16 v26, 0x3

    .line 88
    .line 89
    if-eqz v8, :cond_1

    .line 90
    .line 91
    iget-object v13, v8, LP/d;->b:Ljava/lang/String;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    const/4 v13, 0x0

    .line 95
    :goto_1
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 96
    .line 97
    .line 98
    move-result-object v27

    .line 99
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object v28

    .line 103
    new-array v7, v7, [Ljava/lang/Object;

    .line 104
    .line 105
    aput-object v24, v7, v22

    .line 106
    .line 107
    aput-object v25, v7, v21

    .line 108
    .line 109
    aput-object v13, v7, v23

    .line 110
    .line 111
    aput-object v27, v7, v26

    .line 112
    .line 113
    aput-object v28, v7, v20

    .line 114
    .line 115
    const-string v13, "ifdType: %d, tagNumber: %d, tagName: %s, dataFormat: %d, numberOfComponents: %d"

    .line 116
    .line 117
    invoke-static {v13, v7}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_2
    const/16 v26, 0x3

    .line 122
    .line 123
    :goto_2
    if-nez v8, :cond_4

    .line 124
    .line 125
    :cond_3
    :goto_3
    move/from16 v28, v3

    .line 126
    .line 127
    move/from16 v29, v6

    .line 128
    .line 129
    goto/16 :goto_a

    .line 130
    .line 131
    :cond_4
    if-lez v15, :cond_3

    .line 132
    .line 133
    sget-object v7, LP/g;->C:[I

    .line 134
    .line 135
    array-length v13, v7

    .line 136
    if-lt v15, v13, :cond_5

    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_5
    iget v13, v8, LP/d;->c:I

    .line 140
    .line 141
    move/from16 v28, v3

    .line 142
    .line 143
    const/4 v3, 0x7

    .line 144
    if-eq v13, v3, :cond_7

    .line 145
    .line 146
    if-ne v15, v3, :cond_6

    .line 147
    .line 148
    goto :goto_4

    .line 149
    :cond_6
    if-eq v13, v15, :cond_7

    .line 150
    .line 151
    iget v3, v8, LP/d;->d:I

    .line 152
    .line 153
    if-ne v3, v15, :cond_8

    .line 154
    .line 155
    :cond_7
    :goto_4
    move/from16 v29, v6

    .line 156
    .line 157
    goto :goto_6

    .line 158
    :cond_8
    move/from16 v29, v6

    .line 159
    .line 160
    move/from16 v6, v20

    .line 161
    .line 162
    if-eq v13, v6, :cond_9

    .line 163
    .line 164
    if-ne v3, v6, :cond_a

    .line 165
    .line 166
    :cond_9
    move/from16 v6, v26

    .line 167
    .line 168
    goto :goto_5

    .line 169
    :cond_a
    const/16 v6, 0x9

    .line 170
    .line 171
    goto :goto_7

    .line 172
    :goto_5
    if-ne v15, v6, :cond_a

    .line 173
    .line 174
    :goto_6
    const/4 v3, 0x7

    .line 175
    goto :goto_8

    .line 176
    :goto_7
    if-eq v13, v6, :cond_b

    .line 177
    .line 178
    if-ne v3, v6, :cond_c

    .line 179
    .line 180
    :cond_b
    const/16 v6, 0x8

    .line 181
    .line 182
    if-ne v15, v6, :cond_c

    .line 183
    .line 184
    goto :goto_6

    .line 185
    :cond_c
    const/16 v6, 0xc

    .line 186
    .line 187
    if-eq v13, v6, :cond_d

    .line 188
    .line 189
    if-ne v3, v6, :cond_e

    .line 190
    .line 191
    :cond_d
    const/16 v3, 0xb

    .line 192
    .line 193
    if-ne v15, v3, :cond_e

    .line 194
    .line 195
    goto :goto_6

    .line 196
    :cond_e
    if-eqz v9, :cond_12

    .line 197
    .line 198
    sget-object v3, LP/g;->B:[Ljava/lang/String;

    .line 199
    .line 200
    aget-object v3, v3, v15

    .line 201
    .line 202
    goto :goto_a

    .line 203
    :goto_8
    if-ne v15, v3, :cond_f

    .line 204
    .line 205
    move v15, v13

    .line 206
    :cond_f
    move-object v3, v7

    .line 207
    int-to-long v6, v5

    .line 208
    aget v3, v3, v15

    .line 209
    .line 210
    move-wide/from16 v30, v6

    .line 211
    .line 212
    int-to-long v6, v3

    .line 213
    mul-long v6, v6, v30

    .line 214
    .line 215
    cmp-long v3, v6, v16

    .line 216
    .line 217
    if-ltz v3, :cond_11

    .line 218
    .line 219
    const-wide/32 v30, 0x7fffffff

    .line 220
    .line 221
    .line 222
    cmp-long v3, v6, v30

    .line 223
    .line 224
    if-lez v3, :cond_10

    .line 225
    .line 226
    goto :goto_9

    .line 227
    :cond_10
    move/from16 v3, v21

    .line 228
    .line 229
    goto :goto_b

    .line 230
    :cond_11
    :goto_9
    move/from16 v3, v22

    .line 231
    .line 232
    goto :goto_b

    .line 233
    :cond_12
    :goto_a
    move-wide/from16 v6, v16

    .line 234
    .line 235
    goto :goto_9

    .line 236
    :goto_b
    if-nez v3, :cond_13

    .line 237
    .line 238
    invoke-virtual {v1, v10, v11}, LP/f;->b(J)V

    .line 239
    .line 240
    .line 241
    goto/16 :goto_10

    .line 242
    .line 243
    :cond_13
    cmp-long v3, v6, v18

    .line 244
    .line 245
    const-string v13, "Compression"

    .line 246
    .line 247
    if-lez v3, :cond_16

    .line 248
    .line 249
    invoke-virtual {v1}, LP/b;->readInt()I

    .line 250
    .line 251
    .line 252
    move-result v3

    .line 253
    move/from16 v18, v9

    .line 254
    .line 255
    iget v9, v0, LP/g;->b:I

    .line 256
    .line 257
    move-object/from16 v30, v12

    .line 258
    .line 259
    const/4 v12, 0x7

    .line 260
    if-ne v9, v12, :cond_14

    .line 261
    .line 262
    const-string v9, "MakerNote"

    .line 263
    .line 264
    iget-object v12, v8, LP/d;->b:Ljava/lang/String;

    .line 265
    .line 266
    invoke-virtual {v9, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v9

    .line 270
    if-eqz v9, :cond_15

    .line 271
    .line 272
    iput v3, v0, LP/g;->h:I

    .line 273
    .line 274
    :cond_14
    move/from16 v19, v5

    .line 275
    .line 276
    move-wide/from16 v31, v6

    .line 277
    .line 278
    goto :goto_c

    .line 279
    :cond_15
    const/4 v9, 0x6

    .line 280
    if-ne v2, v9, :cond_14

    .line 281
    .line 282
    const-string v12, "ThumbnailImage"

    .line 283
    .line 284
    iget-object v9, v8, LP/d;->b:Ljava/lang/String;

    .line 285
    .line 286
    invoke-virtual {v12, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    move-result v9

    .line 290
    if-eqz v9, :cond_14

    .line 291
    .line 292
    iput v3, v0, LP/g;->i:I

    .line 293
    .line 294
    iput v5, v0, LP/g;->j:I

    .line 295
    .line 296
    iget-object v9, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 297
    .line 298
    const/4 v12, 0x6

    .line 299
    invoke-static {v12, v9}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 300
    .line 301
    .line 302
    move-result-object v9

    .line 303
    iget v12, v0, LP/g;->i:I

    .line 304
    .line 305
    move/from16 v19, v5

    .line 306
    .line 307
    move-wide/from16 v31, v6

    .line 308
    .line 309
    int-to-long v5, v12

    .line 310
    iget-object v7, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 311
    .line 312
    invoke-static {v5, v6, v7}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 313
    .line 314
    .line 315
    move-result-object v5

    .line 316
    iget v6, v0, LP/g;->j:I

    .line 317
    .line 318
    int-to-long v6, v6

    .line 319
    iget-object v12, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 320
    .line 321
    invoke-static {v6, v7, v12}, LP/c;->a(JLjava/nio/ByteOrder;)LP/c;

    .line 322
    .line 323
    .line 324
    move-result-object v6

    .line 325
    const/16 v20, 0x4

    .line 326
    .line 327
    aget-object v7, v30, v20

    .line 328
    .line 329
    invoke-virtual {v7, v13, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    aget-object v7, v30, v20

    .line 333
    .line 334
    const-string v9, "JPEGInterchangeFormat"

    .line 335
    .line 336
    invoke-virtual {v7, v9, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    aget-object v5, v30, v20

    .line 340
    .line 341
    const-string v7, "JPEGInterchangeFormatLength"

    .line 342
    .line 343
    invoke-virtual {v5, v7, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    :goto_c
    int-to-long v5, v3

    .line 347
    invoke-virtual {v1, v5, v6}, LP/f;->b(J)V

    .line 348
    .line 349
    .line 350
    goto :goto_d

    .line 351
    :cond_16
    move/from16 v19, v5

    .line 352
    .line 353
    move-wide/from16 v31, v6

    .line 354
    .line 355
    move/from16 v18, v9

    .line 356
    .line 357
    move-object/from16 v30, v12

    .line 358
    .line 359
    :goto_d
    sget-object v3, LP/g;->K:Ljava/util/HashMap;

    .line 360
    .line 361
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 362
    .line 363
    .line 364
    move-result-object v5

    .line 365
    invoke-virtual {v3, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    check-cast v3, Ljava/lang/Integer;

    .line 370
    .line 371
    if-eqz v3, :cond_1e

    .line 372
    .line 373
    const/4 v6, 0x3

    .line 374
    if-eq v15, v6, :cond_1a

    .line 375
    .line 376
    const/4 v6, 0x4

    .line 377
    if-eq v15, v6, :cond_19

    .line 378
    .line 379
    const/16 v6, 0x8

    .line 380
    .line 381
    if-eq v15, v6, :cond_18

    .line 382
    .line 383
    const/16 v6, 0x9

    .line 384
    .line 385
    if-eq v15, v6, :cond_17

    .line 386
    .line 387
    const/16 v5, 0xd

    .line 388
    .line 389
    if-eq v15, v5, :cond_17

    .line 390
    .line 391
    const-wide/16 v5, -0x1

    .line 392
    .line 393
    goto :goto_f

    .line 394
    :cond_17
    invoke-virtual {v1}, LP/b;->readInt()I

    .line 395
    .line 396
    .line 397
    move-result v5

    .line 398
    :goto_e
    int-to-long v5, v5

    .line 399
    goto :goto_f

    .line 400
    :cond_18
    invoke-virtual {v1}, LP/b;->readShort()S

    .line 401
    .line 402
    .line 403
    move-result v5

    .line 404
    goto :goto_e

    .line 405
    :cond_19
    invoke-virtual {v1}, LP/b;->readInt()I

    .line 406
    .line 407
    .line 408
    move-result v5

    .line 409
    int-to-long v5, v5

    .line 410
    const-wide v12, 0xffffffffL

    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    and-long/2addr v5, v12

    .line 416
    goto :goto_f

    .line 417
    :cond_1a
    invoke-virtual {v1}, LP/b;->readUnsignedShort()I

    .line 418
    .line 419
    .line 420
    move-result v5

    .line 421
    goto :goto_e

    .line 422
    :goto_f
    if-eqz v18, :cond_1b

    .line 423
    .line 424
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 425
    .line 426
    .line 427
    move-result-object v7

    .line 428
    iget-object v8, v8, LP/d;->b:Ljava/lang/String;

    .line 429
    .line 430
    move/from16 v9, v23

    .line 431
    .line 432
    new-array v9, v9, [Ljava/lang/Object;

    .line 433
    .line 434
    aput-object v7, v9, v22

    .line 435
    .line 436
    aput-object v8, v9, v21

    .line 437
    .line 438
    const-string v7, "Offset: %d, tagName: %s"

    .line 439
    .line 440
    invoke-static {v7, v9}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    :cond_1b
    cmp-long v7, v5, v16

    .line 444
    .line 445
    if-lez v7, :cond_1d

    .line 446
    .line 447
    iget v7, v1, LP/b;->e:I

    .line 448
    .line 449
    const/4 v8, -0x1

    .line 450
    if-eq v7, v8, :cond_1c

    .line 451
    .line 452
    int-to-long v7, v7

    .line 453
    cmp-long v7, v5, v7

    .line 454
    .line 455
    if-gez v7, :cond_1d

    .line 456
    .line 457
    :cond_1c
    long-to-int v7, v5

    .line 458
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 459
    .line 460
    .line 461
    move-result-object v7

    .line 462
    invoke-virtual {v4, v7}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 463
    .line 464
    .line 465
    move-result v7

    .line 466
    if-nez v7, :cond_1d

    .line 467
    .line 468
    invoke-virtual {v1, v5, v6}, LP/f;->b(J)V

    .line 469
    .line 470
    .line 471
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 472
    .line 473
    .line 474
    move-result v3

    .line 475
    invoke-virtual {v0, v1, v3}, LP/g;->s(LP/f;I)V

    .line 476
    .line 477
    .line 478
    :cond_1d
    invoke-virtual {v1, v10, v11}, LP/f;->b(J)V

    .line 479
    .line 480
    .line 481
    goto :goto_10

    .line 482
    :cond_1e
    iget v3, v1, LP/b;->b:I

    .line 483
    .line 484
    iget v5, v0, LP/g;->g:I

    .line 485
    .line 486
    add-int/2addr v3, v5

    .line 487
    move-wide/from16 v6, v31

    .line 488
    .line 489
    long-to-int v5, v6

    .line 490
    new-array v5, v5, [B

    .line 491
    .line 492
    invoke-virtual {v1, v5}, LP/b;->readFully([B)V

    .line 493
    .line 494
    .line 495
    new-instance v16, LP/c;

    .line 496
    .line 497
    int-to-long v6, v3

    .line 498
    move-wide/from16 v17, v6

    .line 499
    .line 500
    move/from16 v20, v15

    .line 501
    .line 502
    move/from16 v21, v19

    .line 503
    .line 504
    move-object/from16 v19, v5

    .line 505
    .line 506
    invoke-direct/range {v16 .. v21}, LP/c;-><init>(J[BII)V

    .line 507
    .line 508
    .line 509
    move-object/from16 v3, v16

    .line 510
    .line 511
    aget-object v5, v30, v2

    .line 512
    .line 513
    iget-object v6, v8, LP/d;->b:Ljava/lang/String;

    .line 514
    .line 515
    invoke-virtual {v5, v6, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    const-string v5, "DNGVersion"

    .line 519
    .line 520
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 521
    .line 522
    .line 523
    move-result v5

    .line 524
    if-eqz v5, :cond_1f

    .line 525
    .line 526
    const/4 v5, 0x3

    .line 527
    iput v5, v0, LP/g;->b:I

    .line 528
    .line 529
    :cond_1f
    const-string v5, "Make"

    .line 530
    .line 531
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 532
    .line 533
    .line 534
    move-result v5

    .line 535
    if-nez v5, :cond_20

    .line 536
    .line 537
    const-string v5, "Model"

    .line 538
    .line 539
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 540
    .line 541
    .line 542
    move-result v5

    .line 543
    if-eqz v5, :cond_21

    .line 544
    .line 545
    :cond_20
    iget-object v5, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 546
    .line 547
    invoke-virtual {v3, v5}, LP/c;->f(Ljava/nio/ByteOrder;)Ljava/lang/String;

    .line 548
    .line 549
    .line 550
    move-result-object v5

    .line 551
    const-string v7, "PENTAX"

    .line 552
    .line 553
    invoke-virtual {v5, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 554
    .line 555
    .line 556
    move-result v5

    .line 557
    if-nez v5, :cond_22

    .line 558
    .line 559
    :cond_21
    invoke-virtual {v13, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    if-eqz v5, :cond_23

    .line 564
    .line 565
    iget-object v5, v0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 566
    .line 567
    invoke-virtual {v3, v5}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 568
    .line 569
    .line 570
    move-result v3

    .line 571
    const v5, 0xffff

    .line 572
    .line 573
    .line 574
    if-ne v3, v5, :cond_23

    .line 575
    .line 576
    :cond_22
    const/16 v6, 0x8

    .line 577
    .line 578
    iput v6, v0, LP/g;->b:I

    .line 579
    .line 580
    :cond_23
    iget v3, v1, LP/b;->b:I

    .line 581
    .line 582
    int-to-long v5, v3

    .line 583
    cmp-long v3, v5, v10

    .line 584
    .line 585
    if-eqz v3, :cond_24

    .line 586
    .line 587
    invoke-virtual {v1, v10, v11}, LP/f;->b(J)V

    .line 588
    .line 589
    .line 590
    :cond_24
    :goto_10
    add-int/lit8 v6, v29, 0x1

    .line 591
    .line 592
    int-to-short v6, v6

    .line 593
    move/from16 v3, v28

    .line 594
    .line 595
    goto/16 :goto_0

    .line 596
    .line 597
    :cond_25
    move/from16 v18, v9

    .line 598
    .line 599
    move-object/from16 v30, v12

    .line 600
    .line 601
    const-wide/16 v16, 0x0

    .line 602
    .line 603
    const/16 v21, 0x1

    .line 604
    .line 605
    const/16 v22, 0x0

    .line 606
    .line 607
    invoke-virtual {v1}, LP/b;->readInt()I

    .line 608
    .line 609
    .line 610
    move-result v2

    .line 611
    if-eqz v18, :cond_26

    .line 612
    .line 613
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 614
    .line 615
    .line 616
    move-result-object v3

    .line 617
    move/from16 v5, v21

    .line 618
    .line 619
    new-array v5, v5, [Ljava/lang/Object;

    .line 620
    .line 621
    aput-object v3, v5, v22

    .line 622
    .line 623
    const-string v3, "nextIfdOffset: %d"

    .line 624
    .line 625
    invoke-static {v3, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 626
    .line 627
    .line 628
    :cond_26
    int-to-long v5, v2

    .line 629
    cmp-long v3, v5, v16

    .line 630
    .line 631
    if-lez v3, :cond_28

    .line 632
    .line 633
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 634
    .line 635
    .line 636
    move-result-object v2

    .line 637
    invoke-virtual {v4, v2}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 638
    .line 639
    .line 640
    move-result v2

    .line 641
    if-nez v2, :cond_28

    .line 642
    .line 643
    invoke-virtual {v1, v5, v6}, LP/f;->b(J)V

    .line 644
    .line 645
    .line 646
    const/4 v6, 0x4

    .line 647
    aget-object v2, v30, v6

    .line 648
    .line 649
    invoke-virtual {v2}, Ljava/util/HashMap;->isEmpty()Z

    .line 650
    .line 651
    .line 652
    move-result v2

    .line 653
    if-eqz v2, :cond_27

    .line 654
    .line 655
    invoke-virtual {v0, v1, v6}, LP/g;->s(LP/f;I)V

    .line 656
    .line 657
    .line 658
    return-void

    .line 659
    :cond_27
    aget-object v2, v30, v7

    .line 660
    .line 661
    invoke-virtual {v2}, Ljava/util/HashMap;->isEmpty()Z

    .line 662
    .line 663
    .line 664
    move-result v2

    .line 665
    if-eqz v2, :cond_28

    .line 666
    .line 667
    invoke-virtual {v0, v1, v7}, LP/g;->s(LP/f;I)V

    .line 668
    .line 669
    .line 670
    :cond_28
    :goto_11
    return-void
    .line 671
    .line 672
    .line 673
    .line 674
    .line 675
    .line 676
    .line 677
    .line 678
    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    .line 688
    .line 689
    .line 690
    .line 691
    .line 692
    .line 693
    .line 694
    .line 695
    .line 696
    .line 697
    .line 698
    .line 699
    .line 700
    .line 701
    .line 702
    .line 703
    .line 704
    .line 705
    .line 706
    .line 707
    .line 708
    .line 709
    .line 710
    .line 711
    .line 712
    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    .line 718
    .line 719
    .line 720
    .line 721
    .line 722
    .line 723
    .line 724
    .line 725
    .line 726
    .line 727
    .line 728
    .line 729
    .line 730
    .line 731
    .line 732
    .line 733
    .line 734
    .line 735
    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    .line 830
    .line 831
    .line 832
    .line 833
    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    .line 851
    .line 852
    .line 853
    .line 854
    .line 855
    .line 856
    .line 857
    .line 858
    .line 859
    .line 860
    .line 861
    .line 862
    .line 863
    .line 864
    .line 865
    .line 866
    .line 867
    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    .line 880
    .line 881
    .line 882
    .line 883
    .line 884
    .line 885
    .line 886
    .line 887
    .line 888
    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    .line 894
    .line 895
    .line 896
    .line 897
    .line 898
    .line 899
    .line 900
    .line 901
    .line 902
    .line 903
    .line 904
    .line 905
    .line 906
    .line 907
    .line 908
    .line 909
    .line 910
    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    .line 1041
    .line 1042
    .line 1043
    .line 1044
    .line 1045
    .line 1046
    .line 1047
    .line 1048
    .line 1049
    .line 1050
    .line 1051
    .line 1052
    .line 1053
    .line 1054
    .line 1055
    .line 1056
    .line 1057
    .line 1058
    .line 1059
    .line 1060
    .line 1061
    .line 1062
    .line 1063
    .line 1064
    .line 1065
    .line 1066
    .line 1067
    .line 1068
    .line 1069
    .line 1070
    .line 1071
    .line 1072
    .line 1073
    .line 1074
    .line 1075
    .line 1076
    .line 1077
    .line 1078
    .line 1079
    .line 1080
    .line 1081
    .line 1082
    .line 1083
    .line 1084
    .line 1085
    .line 1086
    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    .line 1092
    .line 1093
    .line 1094
    .line 1095
    .line 1096
    .line 1097
    .line 1098
    .line 1099
    .line 1100
    .line 1101
    .line 1102
    .line 1103
    .line 1104
    .line 1105
    .line 1106
    .line 1107
    .line 1108
    .line 1109
    .line 1110
    .line 1111
    .line 1112
    .line 1113
    .line 1114
    .line 1115
    .line 1116
    .line 1117
    .line 1118
    .line 1119
    .line 1120
    .line 1121
    .line 1122
    .line 1123
    .line 1124
    .line 1125
    .line 1126
    .line 1127
    .line 1128
    .line 1129
    .line 1130
    .line 1131
    .line 1132
    .line 1133
    .line 1134
    .line 1135
    .line 1136
    .line 1137
    .line 1138
    .line 1139
    .line 1140
    .line 1141
    .line 1142
    .line 1143
    .line 1144
    .line 1145
    .line 1146
    .line 1147
    .line 1148
    .line 1149
    .line 1150
    .line 1151
    .line 1152
    .line 1153
    .line 1154
    .line 1155
    .line 1156
    .line 1157
    .line 1158
    .line 1159
    .line 1160
    .line 1161
    .line 1162
    .line 1163
    .line 1164
    .line 1165
    .line 1166
    .line 1167
    .line 1168
.end method

.method public final t(ILjava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-object v0, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v1, v0, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    aget-object v1, v0, p1

    .line 12
    .line 13
    invoke-virtual {v1, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    aget-object v1, v0, p1

    .line 20
    .line 21
    invoke-virtual {v1, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, LP/c;

    .line 26
    .line 27
    invoke-virtual {v1, p3, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    aget-object p1, v0, p1

    .line 31
    .line 32
    invoke-virtual {p1, p2}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
.end method

.method public final u(LP/b;)V
    .locals 14

    .line 1
    iget-object v0, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    const-string v1, "Compression"

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, LP/c;

    .line 13
    .line 14
    if-eqz v1, :cond_f

    .line 15
    .line 16
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 17
    .line 18
    invoke-virtual {v1, v2}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    const/4 v2, 0x6

    .line 23
    const/4 v3, 0x1

    .line 24
    if-eq v1, v3, :cond_1

    .line 25
    .line 26
    if-eq v1, v2, :cond_0

    .line 27
    .line 28
    const/4 v4, 0x7

    .line 29
    if-eq v1, v4, :cond_1

    .line 30
    .line 31
    goto/16 :goto_5

    .line 32
    .line 33
    :cond_0
    invoke-virtual {p0, p1, v0}, LP/g;->m(LP/b;Ljava/util/HashMap;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    const-string v1, "BitsPerSample"

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, LP/c;

    .line 44
    .line 45
    if-eqz v1, :cond_e

    .line 46
    .line 47
    iget-object v4, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 48
    .line 49
    invoke-virtual {v1, v4}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    check-cast v1, [I

    .line 54
    .line 55
    sget-object v4, LP/g;->m:[I

    .line 56
    .line 57
    invoke-static {v4, v1}, Ljava/util/Arrays;->equals([I[I)Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-eqz v5, :cond_2

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    iget v5, p0, LP/g;->b:I

    .line 65
    .line 66
    const/4 v6, 0x3

    .line 67
    if-ne v5, v6, :cond_e

    .line 68
    .line 69
    const-string v5, "PhotometricInterpretation"

    .line 70
    .line 71
    invoke-virtual {v0, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    check-cast v5, LP/c;

    .line 76
    .line 77
    if-eqz v5, :cond_e

    .line 78
    .line 79
    iget-object v6, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 80
    .line 81
    invoke-virtual {v5, v6}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-ne v5, v3, :cond_3

    .line 86
    .line 87
    sget-object v6, LP/g;->n:[I

    .line 88
    .line 89
    invoke-static {v1, v6}, Ljava/util/Arrays;->equals([I[I)Z

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    if-nez v6, :cond_4

    .line 94
    .line 95
    :cond_3
    if-ne v5, v2, :cond_e

    .line 96
    .line 97
    invoke-static {v1, v4}, Ljava/util/Arrays;->equals([I[I)Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    if-eqz v1, :cond_e

    .line 102
    .line 103
    :cond_4
    :goto_0
    const-string v1, "StripOffsets"

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    check-cast v1, LP/c;

    .line 110
    .line 111
    const-string v2, "StripByteCounts"

    .line 112
    .line 113
    invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, LP/c;

    .line 118
    .line 119
    if-eqz v1, :cond_e

    .line 120
    .line 121
    if-eqz v0, :cond_e

    .line 122
    .line 123
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 124
    .line 125
    invoke-virtual {v1, v2}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    invoke-static {v1}, LE1/i;->i(Ljava/io/Serializable;)[J

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 134
    .line 135
    invoke-virtual {v0, v2}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-static {v0}, LE1/i;->i(Ljava/io/Serializable;)[J

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    const-string v2, "ExifInterface"

    .line 144
    .line 145
    if-eqz v1, :cond_d

    .line 146
    .line 147
    array-length v4, v1

    .line 148
    if-nez v4, :cond_5

    .line 149
    .line 150
    goto/16 :goto_4

    .line 151
    .line 152
    :cond_5
    if-eqz v0, :cond_c

    .line 153
    .line 154
    array-length v4, v0

    .line 155
    if-nez v4, :cond_6

    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_6
    array-length v4, v1

    .line 159
    array-length v5, v0

    .line 160
    if-eq v4, v5, :cond_7

    .line 161
    .line 162
    const-string p1, "stripOffsets and stripByteCounts should have same length."

    .line 163
    .line 164
    invoke-static {v2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 165
    .line 166
    .line 167
    goto :goto_5

    .line 168
    :cond_7
    array-length v2, v0

    .line 169
    const/4 v4, 0x0

    .line 170
    const-wide/16 v5, 0x0

    .line 171
    .line 172
    move v7, v4

    .line 173
    :goto_1
    if-ge v7, v2, :cond_8

    .line 174
    .line 175
    aget-wide v8, v0, v7

    .line 176
    .line 177
    add-long/2addr v5, v8

    .line 178
    add-int/lit8 v7, v7, 0x1

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_8
    long-to-int v2, v5

    .line 182
    new-array v2, v2, [B

    .line 183
    .line 184
    iput-boolean v3, p0, LP/g;->f:Z

    .line 185
    .line 186
    move v5, v4

    .line 187
    move v6, v5

    .line 188
    move v7, v6

    .line 189
    :goto_2
    array-length v8, v1

    .line 190
    if-ge v5, v8, :cond_b

    .line 191
    .line 192
    aget-wide v8, v1, v5

    .line 193
    .line 194
    long-to-int v8, v8

    .line 195
    aget-wide v9, v0, v5

    .line 196
    .line 197
    long-to-int v9, v9

    .line 198
    array-length v10, v1

    .line 199
    sub-int/2addr v10, v3

    .line 200
    if-ge v5, v10, :cond_9

    .line 201
    .line 202
    add-int v10, v8, v9

    .line 203
    .line 204
    int-to-long v10, v10

    .line 205
    add-int/lit8 v12, v5, 0x1

    .line 206
    .line 207
    aget-wide v12, v1, v12

    .line 208
    .line 209
    cmp-long v10, v10, v12

    .line 210
    .line 211
    if-eqz v10, :cond_9

    .line 212
    .line 213
    iput-boolean v4, p0, LP/g;->f:Z

    .line 214
    .line 215
    :cond_9
    sub-int/2addr v8, v6

    .line 216
    if-gez v8, :cond_a

    .line 217
    .line 218
    goto :goto_5

    .line 219
    :cond_a
    :try_start_0
    invoke-virtual {p1, v8}, LP/b;->a(I)V
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 220
    .line 221
    .line 222
    add-int/2addr v6, v8

    .line 223
    new-array v8, v9, [B

    .line 224
    .line 225
    :try_start_1
    invoke-virtual {p1, v8}, LP/b;->readFully([B)V
    :try_end_1
    .catch Ljava/io/EOFException; {:try_start_1 .. :try_end_1} :catch_0

    .line 226
    .line 227
    .line 228
    add-int/2addr v6, v9

    .line 229
    invoke-static {v8, v4, v2, v7, v9}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 230
    .line 231
    .line 232
    add-int/2addr v7, v9

    .line 233
    add-int/lit8 v5, v5, 0x1

    .line 234
    .line 235
    goto :goto_2

    .line 236
    :cond_b
    iget-boolean p1, p0, LP/g;->f:Z

    .line 237
    .line 238
    if-eqz p1, :cond_e

    .line 239
    .line 240
    aget-wide v0, v1, v4

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_c
    :goto_3
    const-string p1, "stripByteCounts should not be null or have zero length."

    .line 244
    .line 245
    invoke-static {v2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 246
    .line 247
    .line 248
    goto :goto_5

    .line 249
    :cond_d
    :goto_4
    const-string p1, "stripOffsets should not be null or have zero length."

    .line 250
    .line 251
    invoke-static {v2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 252
    .line 253
    .line 254
    :catch_0
    :cond_e
    :goto_5
    return-void

    .line 255
    :cond_f
    invoke-virtual {p0, p1, v0}, LP/g;->m(LP/b;Ljava/util/HashMap;)V

    .line 256
    .line 257
    .line 258
    return-void
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final v(II)V
    .locals 6

    .line 1
    iget-object v0, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v1, v0, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_3

    .line 10
    .line 11
    aget-object v1, v0, p2

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    aget-object v1, v0, p1

    .line 21
    .line 22
    const-string v2, "ImageLength"

    .line 23
    .line 24
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, LP/c;

    .line 29
    .line 30
    aget-object v3, v0, p1

    .line 31
    .line 32
    const-string v4, "ImageWidth"

    .line 33
    .line 34
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    check-cast v3, LP/c;

    .line 39
    .line 40
    aget-object v5, v0, p2

    .line 41
    .line 42
    invoke-virtual {v5, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    check-cast v2, LP/c;

    .line 47
    .line 48
    aget-object v5, v0, p2

    .line 49
    .line 50
    invoke-virtual {v5, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    check-cast v4, LP/c;

    .line 55
    .line 56
    if-eqz v1, :cond_3

    .line 57
    .line 58
    if-nez v3, :cond_1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    if-eqz v2, :cond_3

    .line 62
    .line 63
    if-nez v4, :cond_2

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    iget-object v5, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 67
    .line 68
    invoke-virtual {v1, v5}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    iget-object v5, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 73
    .line 74
    invoke-virtual {v3, v5}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    iget-object v5, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 79
    .line 80
    invoke-virtual {v2, v5}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    iget-object v5, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 85
    .line 86
    invoke-virtual {v4, v5}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 87
    .line 88
    .line 89
    move-result v4

    .line 90
    if-ge v1, v2, :cond_3

    .line 91
    .line 92
    if-ge v3, v4, :cond_3

    .line 93
    .line 94
    aget-object v1, v0, p1

    .line 95
    .line 96
    aget-object v2, v0, p2

    .line 97
    .line 98
    aput-object v2, v0, p1

    .line 99
    .line 100
    aput-object v1, v0, p2

    .line 101
    .line 102
    :cond_3
    :goto_0
    return-void
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
.end method

.method public final w(LP/f;I)V
    .locals 10

    .line 1
    iget-object v0, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v1, v0, p2

    .line 4
    .line 5
    const-string v2, "DefaultCropSize"

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, LP/c;

    .line 12
    .line 13
    aget-object v2, v0, p2

    .line 14
    .line 15
    const-string v3, "SensorTopBorder"

    .line 16
    .line 17
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, LP/c;

    .line 22
    .line 23
    aget-object v3, v0, p2

    .line 24
    .line 25
    const-string v4, "SensorLeftBorder"

    .line 26
    .line 27
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, LP/c;

    .line 32
    .line 33
    aget-object v4, v0, p2

    .line 34
    .line 35
    const-string v5, "SensorBottomBorder"

    .line 36
    .line 37
    invoke-virtual {v4, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, LP/c;

    .line 42
    .line 43
    aget-object v5, v0, p2

    .line 44
    .line 45
    const-string v6, "SensorRightBorder"

    .line 46
    .line 47
    invoke-virtual {v5, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    check-cast v5, LP/c;

    .line 52
    .line 53
    const-string v6, "ImageLength"

    .line 54
    .line 55
    const-string v7, "ImageWidth"

    .line 56
    .line 57
    if-eqz v1, :cond_5

    .line 58
    .line 59
    iget p1, v1, LP/c;->a:I

    .line 60
    .line 61
    const/4 v2, 0x5

    .line 62
    const-string v3, "Invalid crop size values. cropSize="

    .line 63
    .line 64
    const-string v4, "ExifInterface"

    .line 65
    .line 66
    const/4 v5, 0x1

    .line 67
    const/4 v8, 0x0

    .line 68
    const/4 v9, 0x2

    .line 69
    if-ne p1, v2, :cond_2

    .line 70
    .line 71
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 72
    .line 73
    invoke-virtual {v1, p1}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p1, [LP/e;

    .line 78
    .line 79
    if-eqz p1, :cond_1

    .line 80
    .line 81
    array-length v1, p1

    .line 82
    if-eq v1, v9, :cond_0

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_0
    aget-object v1, p1, v8

    .line 86
    .line 87
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 88
    .line 89
    invoke-static {v1, v2}, LP/c;->b(LP/e;Ljava/nio/ByteOrder;)LP/c;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    aget-object p1, p1, v5

    .line 94
    .line 95
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 96
    .line 97
    invoke-static {p1, v2}, LP/c;->b(LP/e;Ljava/nio/ByteOrder;)LP/c;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    goto :goto_1

    .line 102
    :cond_1
    :goto_0
    new-instance p2, Ljava/lang/StringBuilder;

    .line 103
    .line 104
    invoke-direct {p2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-static {p1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-static {v4, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :cond_2
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 123
    .line 124
    invoke-virtual {v1, p1}, LP/c;->g(Ljava/nio/ByteOrder;)Ljava/io/Serializable;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    check-cast p1, [I

    .line 129
    .line 130
    if-eqz p1, :cond_4

    .line 131
    .line 132
    array-length v1, p1

    .line 133
    if-eq v1, v9, :cond_3

    .line 134
    .line 135
    goto :goto_2

    .line 136
    :cond_3
    aget v1, p1, v8

    .line 137
    .line 138
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 139
    .line 140
    invoke-static {v1, v2}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    aget p1, p1, v5

    .line 145
    .line 146
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 147
    .line 148
    invoke-static {p1, v2}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    :goto_1
    aget-object v2, v0, p2

    .line 153
    .line 154
    invoke-virtual {v2, v7, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    aget-object p2, v0, p2

    .line 158
    .line 159
    invoke-virtual {p2, v6, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :cond_4
    :goto_2
    new-instance p2, Ljava/lang/StringBuilder;

    .line 164
    .line 165
    invoke-direct {p2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-static {p1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {v4, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :cond_5
    if-eqz v2, :cond_6

    .line 184
    .line 185
    if-eqz v3, :cond_6

    .line 186
    .line 187
    if-eqz v4, :cond_6

    .line 188
    .line 189
    if-eqz v5, :cond_6

    .line 190
    .line 191
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 192
    .line 193
    invoke-virtual {v2, p1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 198
    .line 199
    invoke-virtual {v4, v1}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 204
    .line 205
    invoke-virtual {v5, v2}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    iget-object v4, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 210
    .line 211
    invoke-virtual {v3, v4}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 212
    .line 213
    .line 214
    move-result v3

    .line 215
    if-le v1, p1, :cond_8

    .line 216
    .line 217
    if-le v2, v3, :cond_8

    .line 218
    .line 219
    sub-int/2addr v1, p1

    .line 220
    sub-int/2addr v2, v3

    .line 221
    iget-object p1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 222
    .line 223
    invoke-static {v1, p1}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 224
    .line 225
    .line 226
    move-result-object p1

    .line 227
    iget-object v1, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 228
    .line 229
    invoke-static {v2, v1}, LP/c;->c(ILjava/nio/ByteOrder;)LP/c;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    aget-object v2, v0, p2

    .line 234
    .line 235
    invoke-virtual {v2, v6, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    aget-object p1, v0, p2

    .line 239
    .line 240
    invoke-virtual {p1, v7, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    return-void

    .line 244
    :cond_6
    aget-object v1, v0, p2

    .line 245
    .line 246
    invoke-virtual {v1, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    check-cast v1, LP/c;

    .line 251
    .line 252
    aget-object v2, v0, p2

    .line 253
    .line 254
    invoke-virtual {v2, v7}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    check-cast v2, LP/c;

    .line 259
    .line 260
    if-eqz v1, :cond_7

    .line 261
    .line 262
    if-nez v2, :cond_8

    .line 263
    .line 264
    :cond_7
    aget-object v1, v0, p2

    .line 265
    .line 266
    const-string v2, "JPEGInterchangeFormat"

    .line 267
    .line 268
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    check-cast v1, LP/c;

    .line 273
    .line 274
    aget-object v0, v0, p2

    .line 275
    .line 276
    const-string v2, "JPEGInterchangeFormatLength"

    .line 277
    .line 278
    invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    check-cast v0, LP/c;

    .line 283
    .line 284
    if-eqz v1, :cond_8

    .line 285
    .line 286
    if-eqz v0, :cond_8

    .line 287
    .line 288
    iget-object v0, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 289
    .line 290
    invoke-virtual {v1, v0}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    iget-object v2, p0, LP/g;->e:Ljava/nio/ByteOrder;

    .line 295
    .line 296
    invoke-virtual {v1, v2}, LP/c;->e(Ljava/nio/ByteOrder;)I

    .line 297
    .line 298
    .line 299
    move-result v1

    .line 300
    int-to-long v2, v0

    .line 301
    invoke-virtual {p1, v2, v3}, LP/f;->b(J)V

    .line 302
    .line 303
    .line 304
    new-array v1, v1, [B

    .line 305
    .line 306
    invoke-virtual {p1, v1}, LP/b;->readFully([B)V

    .line 307
    .line 308
    .line 309
    new-instance p1, LP/b;

    .line 310
    .line 311
    invoke-direct {p1, v1}, LP/b;-><init>([B)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {p0, p1, v0, p2}, LP/g;->e(LP/b;II)V

    .line 315
    .line 316
    .line 317
    :cond_8
    return-void
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
    .line 470
    .line 471
    .line 472
    .line 473
    .line 474
    .line 475
    .line 476
    .line 477
    .line 478
    .line 479
    .line 480
    .line 481
    .line 482
    .line 483
    .line 484
    .line 485
    .line 486
    .line 487
    .line 488
    .line 489
    .line 490
    .line 491
    .line 492
    .line 493
    .line 494
    .line 495
    .line 496
    .line 497
    .line 498
    .line 499
    .line 500
    .line 501
    .line 502
    .line 503
    .line 504
    .line 505
    .line 506
    .line 507
    .line 508
    .line 509
    .line 510
    .line 511
    .line 512
    .line 513
    .line 514
    .line 515
    .line 516
    .line 517
    .line 518
    .line 519
    .line 520
    .line 521
    .line 522
    .line 523
    .line 524
    .line 525
    .line 526
    .line 527
    .line 528
    .line 529
    .line 530
    .line 531
    .line 532
    .line 533
    .line 534
    .line 535
    .line 536
    .line 537
    .line 538
    .line 539
    .line 540
    .line 541
    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    .line 547
    .line 548
    .line 549
    .line 550
    .line 551
    .line 552
    .line 553
    .line 554
    .line 555
    .line 556
    .line 557
    .line 558
    .line 559
    .line 560
    .line 561
    .line 562
    .line 563
    .line 564
    .line 565
    .line 566
    .line 567
    .line 568
    .line 569
    .line 570
    .line 571
    .line 572
    .line 573
    .line 574
    .line 575
    .line 576
    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    .line 626
    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    .line 632
    .line 633
    .line 634
    .line 635
    .line 636
    .line 637
    .line 638
    .line 639
    .line 640
    .line 641
    .line 642
    .line 643
    .line 644
    .line 645
    .line 646
    .line 647
    .line 648
    .line 649
    .line 650
    .line 651
    .line 652
    .line 653
    .line 654
    .line 655
    .line 656
    .line 657
    .line 658
    .line 659
    .line 660
    .line 661
    .line 662
    .line 663
    .line 664
    .line 665
    .line 666
    .line 667
    .line 668
    .line 669
    .line 670
    .line 671
    .line 672
    .line 673
    .line 674
    .line 675
    .line 676
    .line 677
    .line 678
    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    .line 688
    .line 689
    .line 690
    .line 691
    .line 692
    .line 693
    .line 694
    .line 695
    .line 696
    .line 697
    .line 698
    .line 699
    .line 700
    .line 701
    .line 702
    .line 703
    .line 704
    .line 705
    .line 706
    .line 707
    .line 708
    .line 709
    .line 710
    .line 711
    .line 712
    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    .line 718
    .line 719
    .line 720
    .line 721
    .line 722
    .line 723
    .line 724
    .line 725
    .line 726
    .line 727
    .line 728
    .line 729
    .line 730
    .line 731
    .line 732
    .line 733
    .line 734
    .line 735
    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    .line 830
    .line 831
    .line 832
    .line 833
    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    .line 851
    .line 852
    .line 853
    .line 854
    .line 855
    .line 856
    .line 857
    .line 858
    .line 859
    .line 860
    .line 861
    .line 862
    .line 863
    .line 864
    .line 865
    .line 866
    .line 867
    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    .line 880
    .line 881
    .line 882
    .line 883
    .line 884
    .line 885
    .line 886
    .line 887
    .line 888
    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    .line 894
    .line 895
    .line 896
    .line 897
    .line 898
    .line 899
    .line 900
    .line 901
    .line 902
    .line 903
    .line 904
    .line 905
    .line 906
    .line 907
    .line 908
    .line 909
    .line 910
    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    .line 1041
    .line 1042
    .line 1043
    .line 1044
    .line 1045
    .line 1046
    .line 1047
    .line 1048
    .line 1049
    .line 1050
    .line 1051
    .line 1052
    .line 1053
    .line 1054
    .line 1055
    .line 1056
    .line 1057
    .line 1058
    .line 1059
    .line 1060
    .line 1061
    .line 1062
    .line 1063
    .line 1064
    .line 1065
    .line 1066
    .line 1067
    .line 1068
    .line 1069
    .line 1070
    .line 1071
    .line 1072
    .line 1073
    .line 1074
    .line 1075
    .line 1076
    .line 1077
    .line 1078
    .line 1079
    .line 1080
    .line 1081
    .line 1082
    .line 1083
    .line 1084
    .line 1085
    .line 1086
    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    .line 1092
    .line 1093
    .line 1094
    .line 1095
    .line 1096
    .line 1097
    .line 1098
    .line 1099
    .line 1100
    .line 1101
    .line 1102
    .line 1103
    .line 1104
    .line 1105
    .line 1106
    .line 1107
    .line 1108
    .line 1109
    .line 1110
    .line 1111
    .line 1112
    .line 1113
    .line 1114
    .line 1115
    .line 1116
    .line 1117
    .line 1118
    .line 1119
    .line 1120
    .line 1121
    .line 1122
    .line 1123
    .line 1124
    .line 1125
    .line 1126
    .line 1127
    .line 1128
    .line 1129
    .line 1130
    .line 1131
    .line 1132
    .line 1133
    .line 1134
    .line 1135
    .line 1136
    .line 1137
    .line 1138
    .line 1139
    .line 1140
    .line 1141
    .line 1142
    .line 1143
    .line 1144
    .line 1145
    .line 1146
    .line 1147
    .line 1148
    .line 1149
    .line 1150
    .line 1151
    .line 1152
    .line 1153
    .line 1154
    .line 1155
    .line 1156
    .line 1157
    .line 1158
    .line 1159
    .line 1160
    .line 1161
    .line 1162
    .line 1163
    .line 1164
    .line 1165
    .line 1166
    .line 1167
    .line 1168
.end method

.method public final x()V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x5

    .line 3
    invoke-virtual {p0, v0, v1}, LP/g;->v(II)V

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x4

    .line 7
    invoke-virtual {p0, v0, v2}, LP/g;->v(II)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v1, v2}, LP/g;->v(II)V

    .line 11
    .line 12
    .line 13
    iget-object v3, p0, LP/g;->c:[Ljava/util/HashMap;

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    aget-object v5, v3, v4

    .line 17
    .line 18
    const-string v6, "PixelXDimension"

    .line 19
    .line 20
    invoke-virtual {v5, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, LP/c;

    .line 25
    .line 26
    aget-object v4, v3, v4

    .line 27
    .line 28
    const-string v6, "PixelYDimension"

    .line 29
    .line 30
    invoke-virtual {v4, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, LP/c;

    .line 35
    .line 36
    const-string v6, "ImageLength"

    .line 37
    .line 38
    const-string v7, "ImageWidth"

    .line 39
    .line 40
    if-eqz v5, :cond_0

    .line 41
    .line 42
    if-eqz v4, :cond_0

    .line 43
    .line 44
    aget-object v8, v3, v0

    .line 45
    .line 46
    invoke-virtual {v8, v7, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    aget-object v5, v3, v0

    .line 50
    .line 51
    invoke-virtual {v5, v6, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    :cond_0
    aget-object v4, v3, v2

    .line 55
    .line 56
    invoke-virtual {v4}, Ljava/util/HashMap;->isEmpty()Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-eqz v4, :cond_1

    .line 61
    .line 62
    aget-object v4, v3, v1

    .line 63
    .line 64
    invoke-virtual {p0, v4}, LP/g;->n(Ljava/util/HashMap;)Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    if-eqz v4, :cond_1

    .line 69
    .line 70
    aget-object v4, v3, v1

    .line 71
    .line 72
    aput-object v4, v3, v2

    .line 73
    .line 74
    new-instance v4, Ljava/util/HashMap;

    .line 75
    .line 76
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 77
    .line 78
    .line 79
    aput-object v4, v3, v1

    .line 80
    .line 81
    :cond_1
    aget-object v3, v3, v2

    .line 82
    .line 83
    invoke-virtual {p0, v3}, LP/g;->n(Ljava/util/HashMap;)Z

    .line 84
    .line 85
    .line 86
    const-string v3, "ThumbnailOrientation"

    .line 87
    .line 88
    const-string v4, "Orientation"

    .line 89
    .line 90
    invoke-virtual {p0, v0, v3, v4}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    const-string v5, "ThumbnailImageLength"

    .line 94
    .line 95
    invoke-virtual {p0, v0, v5, v6}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    const-string v8, "ThumbnailImageWidth"

    .line 99
    .line 100
    invoke-virtual {p0, v0, v8, v7}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0, v1, v3, v4}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p0, v1, v5, v6}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, v1, v8, v7}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0, v2, v4, v3}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, v2, v6, v5}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0, v2, v7, v8}, LP/g;->t(ILjava/lang/String;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    return-void
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

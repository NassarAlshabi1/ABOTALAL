.class public Lbe/stef/rar5/Rar5Reader;
.super Ljava/lang/Object;
.source "SourceFile"


# instance fields
.field private final blocks:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5Block;",
            ">;"
        }
    .end annotation
.end field

.field private encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

.field private final fileBlocks:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5FileBlock;",
            ">;"
        }
    .end annotation
.end field

.field private mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

.field private final password:Ljava/lang/String;

.field private final serviceBlocks:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5ServiceBlock;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    .line 3
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 4
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->password:Ljava/lang/String;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;)V
    .locals 1

    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    .line 8
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 9
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    .line 10
    iput-object p1, p0, Lbe/stef/rar5/Rar5Reader;->password:Ljava/lang/String;

    return-void
.end method

.method private readBlock(Ljava/io/RandomAccessFile;J)Lbe/stef/rar5/blocks/Rar5Block;
    .locals 18

    move-object/from16 v0, p1

    move-wide/from16 v1, p2

    const/4 v3, 0x0

    .line 22
    :try_start_0
    invoke-virtual/range {p1 .. p3}, Ljava/io/RandomAccessFile;->seek(J)V

    const/16 v4, 0x10

    .line 23
    new-array v4, v4, [B

    .line 24
    invoke-virtual {v0, v4}, Ljava/io/RandomAccessFile;->read([B)I

    move-result v5

    const/4 v6, 0x7

    if-ge v5, v6, :cond_0

    return-object v3

    :cond_0
    const/4 v6, 0x0

    .line 25
    invoke-static {v4, v6}, Lbe/stef/rar/util/Utils;->readUInt32LE([BI)J

    move-result-wide v7

    const/4 v9, 0x4

    .line 26
    invoke-static {v4, v9, v5}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    move-result-object v4

    if-nez v4, :cond_1

    return-object v3

    .line 27
    :cond_1
    iget-wide v10, v4, Lbe/stef/rar/util/VInt;->value:J

    .line 28
    iget v5, v4, Lbe/stef/rar/util/VInt;->length:I

    long-to-int v12, v10

    .line 29
    new-array v13, v12, [B

    const-wide/16 v14, 0x4

    add-long/2addr v14, v1

    move-wide/from16 v16, v10

    int-to-long v9, v5

    add-long/2addr v9, v14

    .line 30
    invoke-virtual {v0, v9, v10}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 31
    invoke-virtual {v0, v13}, Ljava/io/RandomAccessFile;->read([B)I

    move-result v0

    if-ge v0, v12, :cond_2

    return-object v3

    .line 32
    :cond_2
    iget v0, v4, Lbe/stef/rar/util/VInt;->length:I

    int-to-long v4, v0

    add-long/2addr v14, v4

    add-long v10, v14, v16

    .line 33
    invoke-static {v13, v6, v12}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    move-result-object v0

    if-nez v0, :cond_3

    return-object v3

    .line 34
    :cond_3
    iget-wide v4, v0, Lbe/stef/rar/util/VInt;->value:J

    long-to-int v0, v4

    const/4 v4, 0x1

    if-eq v0, v4, :cond_8

    const/4 v4, 0x2

    if-eq v0, v4, :cond_7

    const/4 v4, 0x3

    if-eq v0, v4, :cond_6

    const/4 v4, 0x4

    if-eq v0, v4, :cond_5

    const/4 v4, 0x5

    if-eq v0, v4, :cond_4

    return-object v3

    .line 35
    :cond_4
    new-instance v0, Lbe/stef/rar5/blocks/Rar5EndBlock;

    invoke-direct {v0}, Lbe/stef/rar5/blocks/Rar5EndBlock;-><init>()V

    goto :goto_0

    .line 36
    :cond_5
    new-instance v0, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    invoke-direct {v0}, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;-><init>()V

    goto :goto_0

    .line 37
    :cond_6
    new-instance v0, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    invoke-direct {v0}, Lbe/stef/rar5/blocks/Rar5ServiceBlock;-><init>()V

    goto :goto_0

    .line 38
    :cond_7
    new-instance v0, Lbe/stef/rar5/blocks/Rar5FileBlock;

    invoke-direct {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;-><init>()V

    goto :goto_0

    .line 39
    :cond_8
    new-instance v0, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    invoke-direct {v0}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;-><init>()V

    .line 40
    :goto_0
    invoke-virtual {v0, v13, v6, v12}, Lbe/stef/rar5/blocks/Rar5Block;->parseCommonHeader([BII)I

    move-result v4

    if-gez v4, :cond_9

    return-object v3

    .line 41
    :cond_9
    invoke-virtual {v0, v13, v4, v12}, Lbe/stef/rar5/blocks/Rar5Block;->parseSpecificData([BII)Z

    move-result v4

    if-nez v4, :cond_a

    return-object v3

    .line 42
    :cond_a
    invoke-virtual {v0, v1, v2}, Lbe/stef/rar5/blocks/Rar5Block;->setBlockStartPosition(J)V

    .line 43
    invoke-virtual {v0, v14, v15}, Lbe/stef/rar5/blocks/Rar5Block;->setHeaderDataStart(J)V

    .line 44
    invoke-virtual {v0, v10, v11}, Lbe/stef/rar5/blocks/Rar5Block;->setDataStart(J)V

    .line 45
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5Block;->getDataSize()J

    move-result-wide v1

    add-long/2addr v10, v1

    invoke-virtual {v0, v10, v11}, Lbe/stef/rar5/blocks/Rar5Block;->setDataEnd(J)V

    .line 46
    invoke-virtual {v0, v7, v8}, Lbe/stef/rar5/blocks/Rar5Block;->setCrc32(J)V

    move-wide/from16 v1, v16

    .line 47
    invoke-virtual {v0, v1, v2}, Lbe/stef/rar5/blocks/Rar5Block;->setHeaderSize(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object v0

    :catch_0
    return-object v3
.end method

.method private readBlock([BI)Lbe/stef/rar5/blocks/Rar5Block;
    .locals 13

    add-int/lit8 v0, p2, 0x4

    const/4 v1, 0x0

    .line 1
    :try_start_0
    array-length v2, p1

    if-le v0, v2, :cond_0

    return-object v1

    .line 2
    :cond_0
    invoke-static {p1, p2}, Lbe/stef/rar/util/Utils;->readUInt32LE([BI)J

    move-result-wide v2

    .line 3
    array-length v4, p1

    invoke-static {p1, v0, v4}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    move-result-object v4

    if-nez v4, :cond_1

    return-object v1

    .line 4
    :cond_1
    iget-wide v5, v4, Lbe/stef/rar/util/VInt;->value:J

    .line 5
    iget v4, v4, Lbe/stef/rar/util/VInt;->length:I

    add-int/2addr v0, v4

    int-to-long v7, v0

    add-long v9, v7, v5

    .line 6
    array-length v4, p1

    int-to-long v11, v4

    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v9

    long-to-int v4, v9

    .line 7
    invoke-static {p1, v0, v4}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    move-result-object v9

    if-nez v9, :cond_2

    return-object v1

    .line 8
    :cond_2
    iget-wide v9, v9, Lbe/stef/rar/util/VInt;->value:J

    long-to-int v9, v9

    const/4 v10, 0x1

    if-eq v9, v10, :cond_7

    const/4 v10, 0x2

    if-eq v9, v10, :cond_6

    const/4 v10, 0x3

    if-eq v9, v10, :cond_5

    const/4 v10, 0x4

    if-eq v9, v10, :cond_4

    const/4 v10, 0x5

    if-eq v9, v10, :cond_3

    return-object v1

    .line 9
    :cond_3
    new-instance v9, Lbe/stef/rar5/blocks/Rar5EndBlock;

    invoke-direct {v9}, Lbe/stef/rar5/blocks/Rar5EndBlock;-><init>()V

    goto :goto_0

    .line 10
    :cond_4
    new-instance v9, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    invoke-direct {v9}, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;-><init>()V

    goto :goto_0

    .line 11
    :cond_5
    new-instance v9, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    invoke-direct {v9}, Lbe/stef/rar5/blocks/Rar5ServiceBlock;-><init>()V

    goto :goto_0

    .line 12
    :cond_6
    new-instance v9, Lbe/stef/rar5/blocks/Rar5FileBlock;

    invoke-direct {v9}, Lbe/stef/rar5/blocks/Rar5FileBlock;-><init>()V

    goto :goto_0

    .line 13
    :cond_7
    new-instance v9, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    invoke-direct {v9}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;-><init>()V

    .line 14
    :goto_0
    invoke-virtual {v9, p1, v0, v4}, Lbe/stef/rar5/blocks/Rar5Block;->parseCommonHeader([BII)I

    move-result v0

    if-gez v0, :cond_8

    return-object v1

    .line 15
    :cond_8
    invoke-virtual {v9, p1, v0, v4}, Lbe/stef/rar5/blocks/Rar5Block;->parseSpecificData([BII)Z

    move-result p1

    if-nez p1, :cond_9

    return-object v1

    :cond_9
    int-to-long p1, p2

    .line 16
    invoke-virtual {v9, p1, p2}, Lbe/stef/rar5/blocks/Rar5Block;->setBlockStartPosition(J)V

    .line 17
    invoke-virtual {v9, v7, v8}, Lbe/stef/rar5/blocks/Rar5Block;->setHeaderDataStart(J)V

    int-to-long p1, v4

    .line 18
    invoke-virtual {v9, p1, p2}, Lbe/stef/rar5/blocks/Rar5Block;->setDataStart(J)V

    .line 19
    invoke-virtual {v9}, Lbe/stef/rar5/blocks/Rar5Block;->getDataSize()J

    move-result-wide v7

    add-long/2addr p1, v7

    invoke-virtual {v9, p1, p2}, Lbe/stef/rar5/blocks/Rar5Block;->setDataEnd(J)V

    .line 20
    invoke-virtual {v9, v2, v3}, Lbe/stef/rar5/blocks/Rar5Block;->setCrc32(J)V

    .line 21
    invoke-virtual {v9, v5, v6}, Lbe/stef/rar5/blocks/Rar5Block;->setHeaderSize(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object v9

    :catch_0
    return-object v1
.end method

.method public static verifySignature([B)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_3

    .line 3
    .line 4
    array-length v1, p0

    .line 5
    sget-object v2, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 6
    .line 7
    array-length v2, v2

    .line 8
    if-ge v1, v2, :cond_0

    .line 9
    .line 10
    goto :goto_1

    .line 11
    :cond_0
    move v1, v0

    .line 12
    :goto_0
    sget-object v2, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 13
    .line 14
    array-length v3, v2

    .line 15
    if-ge v1, v3, :cond_2

    .line 16
    .line 17
    aget-byte v3, p0, v1

    .line 18
    .line 19
    aget-byte v2, v2, v1

    .line 20
    .line 21
    if-eq v3, v2, :cond_1

    .line 22
    .line 23
    return v0

    .line 24
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    const/4 p0, 0x1

    .line 28
    return p0

    .line 29
    :cond_3
    :goto_1
    return v0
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
.end method


# virtual methods
.method public createDecryptingStream(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)Ljava/io/InputStream;
    .locals 1

    .line 1
    invoke-virtual {p1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCrypto()Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    return-object p2

    .line 8
    :cond_0
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->password:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {v0, p1}, Lbe/stef/rar5/crypto/Rar5Crypto;->deriveKeys(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)Lbe/stef/rar5/crypto/Rar5Crypto$DerivedKeys;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0}, Lbe/stef/rar5/crypto/Rar5Crypto$DerivedKeys;->getEncryptionKey()[B

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {p1}, Lbe/stef/rar5/extra/Rar5ExtraCrypto;->getInitVector()[B

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-static {p2, v0, p1}, Lbe/stef/rar5/crypto/Rar5Crypto;->createDecryptingStream(Ljava/io/InputStream;[B[B)Ljava/io/InputStream;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    return-object p1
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

.method public decryptFileData(Lbe/stef/rar5/blocks/Rar5FileBlock;[B)[B
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-virtual {p1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCrypto()Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    .line 3
    .line 4
    .line 5
    move-result-object p1

    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    return-object p2

    .line 9
    :cond_0
    array-length v1, p2

    .line 10
    rem-int/lit8 v1, v1, 0x10

    .line 11
    .line 12
    if-eqz v1, :cond_1

    .line 13
    .line 14
    return-object v0

    .line 15
    :cond_1
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->password:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {v1, p1}, Lbe/stef/rar5/crypto/Rar5Crypto;->deriveKeys(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)Lbe/stef/rar5/crypto/Rar5Crypto$DerivedKeys;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Lbe/stef/rar5/crypto/Rar5Crypto$DerivedKeys;->getEncryptionKey()[B

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {p1}, Lbe/stef/rar5/extra/Rar5ExtraCrypto;->getInitVector()[B

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-static {p2, v1, p1}, Lbe/stef/rar5/crypto/Rar5Crypto;->decryptFileData([B[B[B)[B

    .line 30
    .line 31
    .line 32
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    return-object p1

    .line 34
    :catch_0
    return-object v0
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

.method public getBlocks()Ljava/util/List;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5Block;",
            ">;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    .line 2
    .line 3
    return-object v0
    .line 4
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

.method public getEncryptionBlock()Lbe/stef/rar5/blocks/Rar5EncryptionBlock;
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 2
    .line 3
    return-object v0
    .line 4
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

.method public getFileBlocks()Ljava/util/List;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5FileBlock;",
            ">;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 2
    .line 3
    return-object v0
    .line 4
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

.method public getMainArchive()Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 2
    .line 3
    return-object v0
    .line 4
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

.method public getServiceBlocks()Ljava/util/List;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Lbe/stef/rar5/blocks/Rar5ServiceBlock;",
            ">;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    .line 2
    .line 3
    return-object v0
    .line 4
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

.method public hasEncryptedHeaders()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    return v0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    return v0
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

.method public printInfo()V
    .locals 9

    .line 1
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 2
    .line 3
    const-string v1, "=== RAR5 Archive ==="

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 9
    .line 10
    const-string v1, "  Solid: "

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 15
    .line 16
    const-string v2, "\nMain Archive:"

    .line 17
    .line 18
    invoke-virtual {v0, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 22
    .line 23
    new-instance v2, Ljava/lang/StringBuilder;

    .line 24
    .line 25
    const-string v3, "  Volume: "

    .line 26
    .line 27
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 31
    .line 32
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;->isVolume()Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-virtual {v0, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 47
    .line 48
    new-instance v2, Ljava/lang/StringBuilder;

    .line 49
    .line 50
    invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 54
    .line 55
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;->isSolid()Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-virtual {v0, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 70
    .line 71
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;->hasVolumeNumber()Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-eqz v0, :cond_0

    .line 76
    .line 77
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 78
    .line 79
    new-instance v2, Ljava/lang/StringBuilder;

    .line 80
    .line 81
    const-string v3, "  Volume#: "

    .line 82
    .line 83
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 87
    .line 88
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;->getVolumeNumber()J

    .line 89
    .line 90
    .line 91
    move-result-wide v3

    .line 92
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-virtual {v0, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    :cond_0
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 103
    .line 104
    new-instance v2, Ljava/lang/StringBuilder;

    .line 105
    .line 106
    const-string v3, "\nFiles: "

    .line 107
    .line 108
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 112
    .line 113
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 114
    .line 115
    .line 116
    move-result v3

    .line 117
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    invoke-virtual {v0, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    const/4 v0, 0x0

    .line 128
    move v2, v0

    .line 129
    :cond_1
    :goto_0
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 130
    .line 131
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 132
    .line 133
    .line 134
    move-result v3

    .line 135
    if-ge v2, v3, :cond_4

    .line 136
    .line 137
    iget-object v3, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    .line 138
    .line 139
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    check-cast v3, Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 144
    .line 145
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 146
    .line 147
    new-instance v5, Ljava/lang/StringBuilder;

    .line 148
    .line 149
    const-string v6, "\n["

    .line 150
    .line 151
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    add-int/lit8 v2, v2, 0x1

    .line 155
    .line 156
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    const-string v6, "] "

    .line 160
    .line 161
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v5

    .line 175
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 179
    .line 180
    new-instance v5, Ljava/lang/StringBuilder;

    .line 181
    .line 182
    const-string v6, "  Size: "

    .line 183
    .line 184
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    .line 188
    .line 189
    .line 190
    move-result-wide v6

    .line 191
    invoke-virtual {v5, v6, v7}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    const-string v6, " bytes"

    .line 195
    .line 196
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 197
    .line 198
    .line 199
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 207
    .line 208
    new-instance v5, Ljava/lang/StringBuilder;

    .line 209
    .line 210
    const-string v7, "  Compressed: "

    .line 211
    .line 212
    invoke-direct {v5, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5Block;->getDataSize()J

    .line 216
    .line 217
    .line 218
    move-result-wide v7

    .line 219
    invoke-virtual {v5, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 220
    .line 221
    .line 222
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v5

    .line 229
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 233
    .line 234
    new-instance v5, Ljava/lang/StringBuilder;

    .line 235
    .line 236
    const-string v6, "  Method: "

    .line 237
    .line 238
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCompressionMethod()I

    .line 242
    .line 243
    .line 244
    move-result v6

    .line 245
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v5

    .line 252
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 256
    .line 257
    new-instance v5, Ljava/lang/StringBuilder;

    .line 258
    .line 259
    const-string v6, "  V7: "

    .line 260
    .line 261
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isV7()Z

    .line 265
    .line 266
    .line 267
    move-result v6

    .line 268
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 269
    .line 270
    .line 271
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v5

    .line 275
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 279
    .line 280
    new-instance v5, Ljava/lang/StringBuilder;

    .line 281
    .line 282
    invoke-direct {v5, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 286
    .line 287
    .line 288
    move-result v6

    .line 289
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 290
    .line 291
    .line 292
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v5

    .line 296
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 300
    .line 301
    new-instance v5, Ljava/lang/StringBuilder;

    .line 302
    .line 303
    const-string v6, "  Directory: "

    .line 304
    .line 305
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isDirectory()Z

    .line 309
    .line 310
    .line 311
    move-result v6

    .line 312
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 313
    .line 314
    .line 315
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object v5

    .line 319
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 323
    .line 324
    new-instance v5, Ljava/lang/StringBuilder;

    .line 325
    .line 326
    const-string v6, "  Encrypted: "

    .line 327
    .line 328
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    .line 332
    .line 333
    .line 334
    move-result v6

    .line 335
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 336
    .line 337
    .line 338
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->hasCRC()Z

    .line 346
    .line 347
    .line 348
    move-result v4

    .line 349
    if-eqz v4, :cond_2

    .line 350
    .line 351
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 352
    .line 353
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCRC()J

    .line 354
    .line 355
    .line 356
    move-result-wide v5

    .line 357
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 358
    .line 359
    .line 360
    move-result-object v5

    .line 361
    const/4 v6, 0x1

    .line 362
    new-array v6, v6, [Ljava/lang/Object;

    .line 363
    .line 364
    aput-object v5, v6, v0

    .line 365
    .line 366
    const-string v5, "  CRC32: %08X%n"

    .line 367
    .line 368
    invoke-virtual {v4, v5, v6}, Ljava/io/PrintStream;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintStream;

    .line 369
    .line 370
    .line 371
    :cond_2
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getHash()Lbe/stef/rar5/extra/Rar5ExtraHash;

    .line 372
    .line 373
    .line 374
    move-result-object v4

    .line 375
    if-eqz v4, :cond_3

    .line 376
    .line 377
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 378
    .line 379
    new-instance v5, Ljava/lang/StringBuilder;

    .line 380
    .line 381
    const-string v6, "  Hash: "

    .line 382
    .line 383
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getHash()Lbe/stef/rar5/extra/Rar5ExtraHash;

    .line 387
    .line 388
    .line 389
    move-result-object v6

    .line 390
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 391
    .line 392
    .line 393
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 394
    .line 395
    .line 396
    move-result-object v5

    .line 397
    invoke-virtual {v4, v5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    :cond_3
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getLink()Lbe/stef/rar5/extra/Rar5ExtraLink;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    if-eqz v4, :cond_1

    .line 405
    .line 406
    sget-object v4, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 407
    .line 408
    new-instance v5, Ljava/lang/StringBuilder;

    .line 409
    .line 410
    const-string v6, "  Link: "

    .line 411
    .line 412
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v3}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getLink()Lbe/stef/rar5/extra/Rar5ExtraLink;

    .line 416
    .line 417
    .line 418
    move-result-object v3

    .line 419
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 420
    .line 421
    .line 422
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 423
    .line 424
    .line 425
    move-result-object v3

    .line 426
    invoke-virtual {v4, v3}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    goto/16 :goto_0

    .line 430
    .line 431
    :cond_4
    return-void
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

.method public read(Ljava/io/File;)Z
    .locals 2

    .line 1
    :try_start_0
    new-instance v0, Ljava/io/RandomAccessFile;

    const-string v1, "r"

    invoke-direct {v0, p1, v1}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    :try_start_1
    invoke-virtual {p0, v0}, Lbe/stef/rar5/Rar5Reader;->read(Ljava/io/RandomAccessFile;)Z

    move-result p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 3
    :try_start_2
    invoke-virtual {v0}, Ljava/io/RandomAccessFile;->close()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    return p1

    :catchall_0
    move-exception p1

    .line 4
    :try_start_3
    throw p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :catchall_1
    move-exception v1

    .line 5
    :try_start_4
    invoke-virtual {v0}, Ljava/io/RandomAccessFile;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    goto :goto_0

    :catchall_2
    move-exception v0

    :try_start_5
    invoke-virtual {p1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_0
    throw v1
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0

    :catch_0
    const/4 p1, 0x0

    return p1
.end method

.method public read(Ljava/io/RandomAccessFile;)Z
    .locals 7

    const/4 v0, 0x0

    .line 6
    :try_start_0
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 7
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 8
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    const/4 v1, 0x0

    .line 9
    iput-object v1, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 10
    iput-object v1, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 11
    sget-object v1, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    array-length v2, v1

    new-array v3, v2, [B

    const-wide/16 v4, 0x0

    .line 12
    invoke-virtual {p1, v4, v5}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 13
    invoke-virtual {p1, v3}, Ljava/io/RandomAccessFile;->read([B)I

    move-result v4

    if-ne v4, v2, :cond_8

    invoke-static {v3}, Lbe/stef/rar5/Rar5Reader;->verifySignature([B)Z

    move-result v2

    if-nez v2, :cond_0

    goto :goto_3

    .line 14
    :cond_0
    array-length v1, v1

    int-to-long v1, v1

    .line 15
    invoke-virtual {p1}, Ljava/io/RandomAccessFile;->length()J

    move-result-wide v3

    :goto_0
    const-wide/16 v5, 0x4

    add-long/2addr v5, v1

    cmp-long v5, v5, v3

    if-gez v5, :cond_7

    .line 16
    invoke-direct {p0, p1, v1, v2}, Lbe/stef/rar5/Rar5Reader;->readBlock(Ljava/io/RandomAccessFile;J)Lbe/stef/rar5/blocks/Rar5Block;

    move-result-object v1

    if-nez v1, :cond_1

    goto :goto_2

    .line 17
    :cond_1
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 18
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    if-eqz v2, :cond_2

    .line 19
    move-object v2, v1

    check-cast v2, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    iput-object v2, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    goto :goto_1

    .line 20
    :cond_2
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    if-eqz v2, :cond_3

    .line 21
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    move-object v5, v1

    check-cast v5, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 22
    :cond_3
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5FileBlock;

    if-eqz v2, :cond_4

    .line 23
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    move-object v5, v1

    check-cast v5, Lbe/stef/rar5/blocks/Rar5FileBlock;

    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 24
    :cond_4
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    if-eqz v2, :cond_5

    .line 25
    move-object v2, v1

    check-cast v2, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    iput-object v2, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 26
    :cond_5
    :goto_1
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5Block;->getDataEnd()J

    move-result-wide v5

    .line 27
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5Block;->getType()I

    move-result v1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 v2, 0x5

    if-ne v1, v2, :cond_6

    goto :goto_2

    :cond_6
    move-wide v1, v5

    goto :goto_0

    :cond_7
    :goto_2
    const/4 p1, 0x1

    return p1

    :catch_0
    :cond_8
    :goto_3
    return v0
.end method

.method public read([B)Z
    .locals 4

    const/4 v0, 0x0

    .line 28
    :try_start_0
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 29
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 30
    iget-object v1, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    const/4 v1, 0x0

    .line 31
    iput-object v1, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    .line 32
    iput-object v1, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 33
    invoke-static {p1}, Lbe/stef/rar5/Rar5Reader;->verifySignature([B)Z

    move-result v1

    if-nez v1, :cond_0

    return v0

    .line 34
    :cond_0
    sget-object v1, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    array-length v1, v1

    :goto_0
    add-int/lit8 v2, v1, 0x4

    .line 35
    array-length v3, p1

    if-ge v2, v3, :cond_7

    .line 36
    invoke-direct {p0, p1, v1}, Lbe/stef/rar5/Rar5Reader;->readBlock([BI)Lbe/stef/rar5/blocks/Rar5Block;

    move-result-object v1

    if-nez v1, :cond_1

    goto :goto_2

    .line 37
    :cond_1
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->blocks:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 38
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    if-eqz v2, :cond_2

    .line 39
    move-object v2, v1

    check-cast v2, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    iput-object v2, p0, Lbe/stef/rar5/Rar5Reader;->mainArchive:Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    goto :goto_1

    .line 40
    :cond_2
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    if-eqz v2, :cond_3

    .line 41
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->serviceBlocks:Ljava/util/List;

    move-object v3, v1

    check-cast v3, Lbe/stef/rar5/blocks/Rar5ServiceBlock;

    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 42
    :cond_3
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5FileBlock;

    if-eqz v2, :cond_4

    .line 43
    iget-object v2, p0, Lbe/stef/rar5/Rar5Reader;->fileBlocks:Ljava/util/List;

    move-object v3, v1

    check-cast v3, Lbe/stef/rar5/blocks/Rar5FileBlock;

    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 44
    :cond_4
    instance-of v2, v1, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    if-eqz v2, :cond_5

    .line 45
    move-object v2, v1

    check-cast v2, Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    iput-object v2, p0, Lbe/stef/rar5/Rar5Reader;->encryptionBlock:Lbe/stef/rar5/blocks/Rar5EncryptionBlock;

    .line 46
    :cond_5
    :goto_1
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5Block;->getDataEnd()J

    move-result-wide v2

    long-to-int v2, v2

    .line 47
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5Block;->getType()I

    move-result v1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 v3, 0x5

    if-ne v1, v3, :cond_6

    goto :goto_2

    :cond_6
    move v1, v2

    goto :goto_0

    :cond_7
    :goto_2
    const/4 p1, 0x1

    return p1

    :catch_0
    return v0
.end method

.class public Lbe/stef/rar4/Rar4HeaderParser;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field private static final MAX_HEADER_SIZE:I = 0xffff


# instance fields
.field private final blocks:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar4/blocks/Rar4Block;",
            ">;"
        }
    .end annotation
.end field

.field private final fileBlocks:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar4/blocks/Rar4FileBlock;",
            ">;"
        }
    .end annotation
.end field

.field private mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

.field private password:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->blocks:Ljava/util/List;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->fileBlocks:Ljava/util/List;

    .line 17
    .line 18
    return-void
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

.method private createBlock(I)Lbe/stef/rar4/blocks/Rar4Block;
    .locals 1

    .line 1
    const/16 v0, 0x73

    .line 2
    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    const/16 v0, 0x74

    .line 6
    .line 7
    if-eq p1, v0, :cond_1

    .line 8
    .line 9
    const/16 v0, 0x7b

    .line 10
    .line 11
    if-eq p1, v0, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    return-object p1

    .line 15
    :cond_0
    new-instance p1, Lbe/stef/rar4/blocks/Rar4EndBlock;

    .line 16
    .line 17
    invoke-direct {p1}, Lbe/stef/rar4/blocks/Rar4EndBlock;-><init>()V

    .line 18
    .line 19
    .line 20
    return-object p1

    .line 21
    :cond_1
    new-instance p1, Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 22
    .line 23
    invoke-direct {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;-><init>()V

    .line 24
    .line 25
    .line 26
    return-object p1

    .line 27
    :cond_2
    new-instance p1, Lbe/stef/rar4/blocks/Rar4MainBlock;

    .line 28
    .line 29
    invoke-direct {p1}, Lbe/stef/rar4/blocks/Rar4MainBlock;-><init>()V

    .line 30
    .line 31
    .line 32
    return-object p1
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

.method private readBlock(Ljava/io/RandomAccessFile;JJ)Lbe/stef/rar4/blocks/Rar4Block;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-wide/from16 v2, p2

    .line 6
    .line 7
    const-wide/16 v4, 0xb

    .line 8
    .line 9
    sub-long v6, p4, v2

    .line 10
    .line 11
    const/4 v8, 0x0

    .line 12
    :try_start_0
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 13
    .line 14
    .line 15
    move-result-wide v4

    .line 16
    long-to-int v4, v4

    .line 17
    const/4 v5, 0x7

    .line 18
    if-ge v4, v5, :cond_0

    .line 19
    .line 20
    return-object v8

    .line 21
    :cond_0
    new-array v4, v4, [B

    .line 22
    .line 23
    invoke-virtual/range {p1 .. p3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v4}, Ljava/io/RandomAccessFile;->read([B)I

    .line 27
    .line 28
    .line 29
    move-result v6

    .line 30
    if-ge v6, v5, :cond_1

    .line 31
    .line 32
    return-object v8

    .line 33
    :cond_1
    const/4 v6, 0x2

    .line 34
    aget-byte v6, v4, v6

    .line 35
    .line 36
    and-int/lit16 v6, v6, 0xff

    .line 37
    .line 38
    const/4 v7, 0x3

    .line 39
    aget-byte v7, v4, v7

    .line 40
    .line 41
    and-int/lit16 v7, v7, 0xff

    .line 42
    .line 43
    const/4 v9, 0x4

    .line 44
    aget-byte v9, v4, v9

    .line 45
    .line 46
    and-int/lit16 v9, v9, 0xff

    .line 47
    .line 48
    const/16 v10, 0x8

    .line 49
    .line 50
    shl-int/2addr v9, v10

    .line 51
    or-int/2addr v7, v9

    .line 52
    const/4 v9, 0x5

    .line 53
    aget-byte v9, v4, v9

    .line 54
    .line 55
    and-int/lit16 v9, v9, 0xff

    .line 56
    .line 57
    const/4 v11, 0x6

    .line 58
    aget-byte v4, v4, v11

    .line 59
    .line 60
    and-int/lit16 v4, v4, 0xff

    .line 61
    .line 62
    shl-int/2addr v4, v10

    .line 63
    or-int/2addr v4, v9

    .line 64
    if-lt v4, v5, :cond_8

    .line 65
    .line 66
    const v9, 0xffff

    .line 67
    .line 68
    .line 69
    if-le v4, v9, :cond_2

    .line 70
    .line 71
    goto/16 :goto_1

    .line 72
    .line 73
    :cond_2
    new-array v9, v4, [B

    .line 74
    .line 75
    invoke-virtual/range {p1 .. p3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1, v9}, Ljava/io/RandomAccessFile;->read([B)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-ge v1, v4, :cond_3

    .line 83
    .line 84
    return-object v8

    .line 85
    :cond_3
    const v11, 0x8000

    .line 86
    .line 87
    .line 88
    and-int/2addr v7, v11

    .line 89
    if-eqz v7, :cond_4

    .line 90
    .line 91
    const/16 v7, 0xb

    .line 92
    .line 93
    if-lt v4, v7, :cond_4

    .line 94
    .line 95
    aget-byte v5, v9, v5

    .line 96
    .line 97
    int-to-long v11, v5

    .line 98
    const-wide/16 v13, 0xff

    .line 99
    .line 100
    and-long/2addr v11, v13

    .line 101
    aget-byte v5, v9, v10

    .line 102
    .line 103
    move/from16 p4, v10

    .line 104
    .line 105
    move-wide v15, v11

    .line 106
    int-to-long v10, v5

    .line 107
    and-long/2addr v10, v13

    .line 108
    shl-long v10, v10, p4

    .line 109
    .line 110
    or-long/2addr v10, v15

    .line 111
    const/16 v5, 0x9

    .line 112
    .line 113
    aget-byte v5, v9, v5

    .line 114
    .line 115
    move-wide/from16 p4, v13

    .line 116
    .line 117
    int-to-long v13, v5

    .line 118
    and-long v13, v13, p4

    .line 119
    .line 120
    const/16 v5, 0x10

    .line 121
    .line 122
    shl-long v12, v13, v5

    .line 123
    .line 124
    or-long/2addr v10, v12

    .line 125
    const/16 v5, 0xa

    .line 126
    .line 127
    aget-byte v5, v9, v5

    .line 128
    .line 129
    int-to-long v12, v5

    .line 130
    and-long v12, v12, p4

    .line 131
    .line 132
    const/16 v5, 0x18

    .line 133
    .line 134
    shl-long/2addr v12, v5

    .line 135
    or-long/2addr v10, v12

    .line 136
    goto :goto_0

    .line 137
    :cond_4
    const-wide/16 v10, 0x0

    .line 138
    .line 139
    :goto_0
    invoke-direct {v0, v6}, Lbe/stef/rar4/Rar4HeaderParser;->createBlock(I)Lbe/stef/rar4/blocks/Rar4Block;

    .line 140
    .line 141
    .line 142
    move-result-object v5

    .line 143
    const/4 v6, 0x0

    .line 144
    if-nez v5, :cond_5

    .line 145
    .line 146
    new-instance v5, Lbe/stef/rar4/Rar4HeaderParser$1;

    .line 147
    .line 148
    invoke-direct {v5, v0}, Lbe/stef/rar4/Rar4HeaderParser$1;-><init>(Lbe/stef/rar4/Rar4HeaderParser;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v5, v9, v6, v1}, Lbe/stef/rar4/blocks/Rar4Block;->parseCommonHeader([BII)I

    .line 152
    .line 153
    .line 154
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setBlockStart(J)V

    .line 155
    .line 156
    .line 157
    int-to-long v6, v4

    .line 158
    add-long/2addr v2, v6

    .line 159
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataStart(J)V

    .line 160
    .line 161
    .line 162
    add-long/2addr v2, v10

    .line 163
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataEnd(J)V

    .line 164
    .line 165
    .line 166
    return-object v5

    .line 167
    :cond_5
    invoke-virtual {v5, v9, v6, v1}, Lbe/stef/rar4/blocks/Rar4Block;->parseCommonHeader([BII)I

    .line 168
    .line 169
    .line 170
    move-result v6

    .line 171
    if-gez v6, :cond_6

    .line 172
    .line 173
    return-object v8

    .line 174
    :cond_6
    invoke-virtual {v5, v9, v6, v1}, Lbe/stef/rar4/blocks/Rar4Block;->parseSpecificData([BII)Z

    .line 175
    .line 176
    .line 177
    move-result v1

    .line 178
    if-nez v1, :cond_7

    .line 179
    .line 180
    return-object v8

    .line 181
    :cond_7
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setBlockStart(J)V

    .line 182
    .line 183
    .line 184
    int-to-long v6, v4

    .line 185
    add-long/2addr v2, v6

    .line 186
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataStart(J)V

    .line 187
    .line 188
    .line 189
    add-long/2addr v2, v10

    .line 190
    invoke-virtual {v5, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataEnd(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 191
    .line 192
    .line 193
    return-object v5

    .line 194
    :catch_0
    :cond_8
    :goto_1
    return-object v8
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

.method private readEncryptedBlock(Ljava/io/RandomAccessFile;JJ)Lbe/stef/rar4/blocks/Rar4Block;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-wide/from16 v2, p2

    .line 6
    .line 7
    const-wide/16 v4, 0x8

    .line 8
    .line 9
    add-long/2addr v4, v2

    .line 10
    const-wide/16 v6, 0x18

    .line 11
    .line 12
    add-long/2addr v6, v2

    .line 13
    cmp-long v8, v6, p4

    .line 14
    .line 15
    const/4 v9, 0x0

    .line 16
    if-lez v8, :cond_0

    .line 17
    .line 18
    return-object v9

    .line 19
    :cond_0
    const/16 v8, 0x8

    .line 20
    .line 21
    :try_start_0
    new-array v10, v8, [B

    .line 22
    .line 23
    invoke-virtual/range {p1 .. p3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v10}, Ljava/io/RandomAccessFile;->read([B)I

    .line 27
    .line 28
    .line 29
    move-result v11

    .line 30
    if-eq v11, v8, :cond_1

    .line 31
    .line 32
    return-object v9

    .line 33
    :cond_1
    iget-object v11, v0, Lbe/stef/rar4/Rar4HeaderParser;->password:Ljava/lang/String;

    .line 34
    .line 35
    invoke-static {v11, v10}, Lbe/stef/rar4/crypto/Rar4Crypto;->buildDecipher(Ljava/lang/String;[B)Ljavax/crypto/Cipher;

    .line 36
    .line 37
    .line 38
    move-result-object v10

    .line 39
    const/16 v11, 0x10

    .line 40
    .line 41
    new-array v12, v11, [B

    .line 42
    .line 43
    invoke-virtual {v1, v4, v5}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1, v12}, Ljava/io/RandomAccessFile;->read([B)I

    .line 47
    .line 48
    .line 49
    move-result v13

    .line 50
    if-eq v13, v11, :cond_2

    .line 51
    .line 52
    return-object v9

    .line 53
    :cond_2
    invoke-virtual {v10, v12}, Ljavax/crypto/Cipher;->update([B)[B

    .line 54
    .line 55
    .line 56
    move-result-object v12

    .line 57
    const/4 v13, 0x2

    .line 58
    aget-byte v13, v12, v13

    .line 59
    .line 60
    and-int/lit16 v13, v13, 0xff

    .line 61
    .line 62
    const/4 v14, 0x3

    .line 63
    aget-byte v14, v12, v14

    .line 64
    .line 65
    and-int/lit16 v14, v14, 0xff

    .line 66
    .line 67
    const/4 v15, 0x4

    .line 68
    aget-byte v15, v12, v15

    .line 69
    .line 70
    and-int/lit16 v15, v15, 0xff

    .line 71
    .line 72
    shl-int/2addr v15, v8

    .line 73
    or-int/2addr v14, v15

    .line 74
    const/4 v15, 0x5

    .line 75
    aget-byte v15, v12, v15

    .line 76
    .line 77
    and-int/lit16 v15, v15, 0xff

    .line 78
    .line 79
    const/16 v16, 0x6

    .line 80
    .line 81
    move/from16 p4, v8

    .line 82
    .line 83
    aget-byte v8, v12, v16
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    .line 85
    and-int/lit16 v8, v8, 0xff

    .line 86
    .line 87
    shl-int/lit8 v8, v8, 0x8

    .line 88
    .line 89
    or-int/2addr v8, v15

    .line 90
    const/4 v15, 0x7

    .line 91
    move-object/from16 p5, v9

    .line 92
    .line 93
    if-lt v8, v15, :cond_a

    .line 94
    .line 95
    const v9, 0xffff

    .line 96
    .line 97
    .line 98
    if-le v8, v9, :cond_3

    .line 99
    .line 100
    goto/16 :goto_1

    .line 101
    .line 102
    :cond_3
    add-int/lit8 v9, v8, 0xf

    .line 103
    .line 104
    and-int/lit8 v9, v9, -0x10

    .line 105
    .line 106
    move/from16 v16, v15

    .line 107
    .line 108
    :try_start_1
    new-array v15, v9, [B

    .line 109
    .line 110
    move-wide/from16 v17, v4

    .line 111
    .line 112
    const/4 v4, 0x0

    .line 113
    invoke-static {v12, v4, v15, v4, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 114
    .line 115
    .line 116
    if-le v9, v11, :cond_5

    .line 117
    .line 118
    add-int/lit8 v5, v9, -0x10

    .line 119
    .line 120
    new-array v12, v5, [B

    .line 121
    .line 122
    invoke-virtual {v1, v6, v7}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v1, v12}, Ljava/io/RandomAccessFile;->read([B)I

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-eq v1, v5, :cond_4

    .line 130
    .line 131
    return-object p5

    .line 132
    :cond_4
    invoke-virtual {v10, v12}, Ljavax/crypto/Cipher;->update([B)[B

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    array-length v5, v1

    .line 137
    invoke-static {v1, v4, v15, v11, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 138
    .line 139
    .line 140
    :cond_5
    const v1, 0x8000

    .line 141
    .line 142
    .line 143
    and-int/2addr v1, v14

    .line 144
    if-eqz v1, :cond_6

    .line 145
    .line 146
    const/16 v1, 0xb

    .line 147
    .line 148
    if-lt v8, v1, :cond_6

    .line 149
    .line 150
    aget-byte v1, v15, v16

    .line 151
    .line 152
    int-to-long v5, v1

    .line 153
    const-wide/16 v19, 0xff

    .line 154
    .line 155
    and-long v5, v5, v19

    .line 156
    .line 157
    aget-byte v1, v15, p4

    .line 158
    .line 159
    move v7, v11

    .line 160
    int-to-long v11, v1

    .line 161
    and-long v11, v11, v19

    .line 162
    .line 163
    shl-long v10, v11, p4

    .line 164
    .line 165
    or-long/2addr v5, v10

    .line 166
    const/16 v1, 0x9

    .line 167
    .line 168
    aget-byte v1, v15, v1

    .line 169
    .line 170
    int-to-long v10, v1

    .line 171
    and-long v10, v10, v19

    .line 172
    .line 173
    shl-long/2addr v10, v7

    .line 174
    or-long/2addr v5, v10

    .line 175
    const/16 v1, 0xa

    .line 176
    .line 177
    aget-byte v1, v15, v1

    .line 178
    .line 179
    int-to-long v10, v1

    .line 180
    and-long v10, v10, v19

    .line 181
    .line 182
    const/16 v1, 0x18

    .line 183
    .line 184
    shl-long/2addr v10, v1

    .line 185
    or-long/2addr v5, v10

    .line 186
    goto :goto_0

    .line 187
    :cond_6
    const-wide/16 v5, 0x0

    .line 188
    .line 189
    :goto_0
    invoke-direct {v0, v13}, Lbe/stef/rar4/Rar4HeaderParser;->createBlock(I)Lbe/stef/rar4/blocks/Rar4Block;

    .line 190
    .line 191
    .line 192
    move-result-object v1

    .line 193
    if-nez v1, :cond_7

    .line 194
    .line 195
    new-instance v1, Lbe/stef/rar4/Rar4HeaderParser$2;

    .line 196
    .line 197
    invoke-direct {v1, v0}, Lbe/stef/rar4/Rar4HeaderParser$2;-><init>(Lbe/stef/rar4/Rar4HeaderParser;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, v15, v4, v8}, Lbe/stef/rar4/blocks/Rar4Block;->parseCommonHeader([BII)I

    .line 201
    .line 202
    .line 203
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setBlockStart(J)V

    .line 204
    .line 205
    .line 206
    int-to-long v2, v9

    .line 207
    add-long v2, v17, v2

    .line 208
    .line 209
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataStart(J)V

    .line 210
    .line 211
    .line 212
    add-long/2addr v2, v5

    .line 213
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataEnd(J)V

    .line 214
    .line 215
    .line 216
    return-object v1

    .line 217
    :cond_7
    invoke-virtual {v1, v15, v4, v8}, Lbe/stef/rar4/blocks/Rar4Block;->parseCommonHeader([BII)I

    .line 218
    .line 219
    .line 220
    move-result v4

    .line 221
    if-gez v4, :cond_8

    .line 222
    .line 223
    return-object p5

    .line 224
    :cond_8
    invoke-virtual {v1, v15, v4, v8}, Lbe/stef/rar4/blocks/Rar4Block;->parseSpecificData([BII)Z

    .line 225
    .line 226
    .line 227
    move-result v4

    .line 228
    if-nez v4, :cond_9

    .line 229
    .line 230
    return-object p5

    .line 231
    :cond_9
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setBlockStart(J)V

    .line 232
    .line 233
    .line 234
    int-to-long v2, v9

    .line 235
    add-long v2, v17, v2

    .line 236
    .line 237
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataStart(J)V

    .line 238
    .line 239
    .line 240
    add-long/2addr v2, v5

    .line 241
    invoke-virtual {v1, v2, v3}, Lbe/stef/rar4/blocks/Rar4Block;->setDataEnd(J)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 242
    .line 243
    .line 244
    return-object v1

    .line 245
    :cond_a
    :goto_1
    return-object p5

    .line 246
    :catch_0
    move-object/from16 p5, v9

    .line 247
    .line 248
    :catch_1
    return-object p5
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

.method public static verifySignature([B)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_3

    .line 3
    .line 4
    array-length v1, p0

    .line 5
    const/4 v2, 0x7

    .line 6
    if-ge v1, v2, :cond_0

    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    move v1, v0

    .line 10
    :goto_0
    if-ge v1, v2, :cond_2

    .line 11
    .line 12
    aget-byte v3, p0, v1

    .line 13
    .line 14
    sget-object v4, Lbe/stef/rar4/Rar4Constants;->RAR4_SIGNATURE:[B

    .line 15
    .line 16
    aget-byte v4, v4, v1

    .line 17
    .line 18
    if-eq v3, v4, :cond_1

    .line 19
    .line 20
    return v0

    .line 21
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_2
    const/4 p0, 0x1

    .line 25
    return p0

    .line 26
    :cond_3
    :goto_1
    return v0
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
.end method


# virtual methods
.method public getBlocks()Ljava/util/List;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Lbe/stef/rar4/blocks/Rar4Block;",
            ">;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->blocks:Ljava/util/List;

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
            "Lbe/stef/rar4/blocks/Rar4FileBlock;",
            ">;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->fileBlocks:Ljava/util/List;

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

.method public getMainBlock()Lbe/stef/rar4/blocks/Rar4MainBlock;
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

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
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4MainBlock;->hasEncryptedHeaders()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    return v0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    return v0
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

.method public isSolid()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4MainBlock;->isSolid()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    return v0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    return v0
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

.method public isVolume()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4MainBlock;->isVolume()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    return v0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    return v0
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

.method public parse(Ljava/io/File;)Z
    .locals 1

    const/4 v0, 0x0

    .line 1
    invoke-virtual {p0, p1, v0}, Lbe/stef/rar4/Rar4HeaderParser;->parse(Ljava/io/File;Ljava/lang/String;)Z

    move-result p1

    return p1
.end method

.method public parse(Ljava/io/File;Ljava/lang/String;)Z
    .locals 1

    .line 2
    iput-object p2, p0, Lbe/stef/rar4/Rar4HeaderParser;->password:Ljava/lang/String;

    .line 3
    :try_start_0
    new-instance p2, Ljava/io/RandomAccessFile;

    const-string v0, "r"

    invoke-direct {p2, p1, v0}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    :try_start_1
    invoke-virtual {p0, p2}, Lbe/stef/rar4/Rar4HeaderParser;->parse(Ljava/io/RandomAccessFile;)Z

    move-result p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 5
    :try_start_2
    invoke-virtual {p2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    return p1

    :catchall_0
    move-exception p1

    .line 6
    :try_start_3
    throw p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :catchall_1
    move-exception v0

    .line 7
    :try_start_4
    invoke-virtual {p2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    goto :goto_0

    :catchall_2
    move-exception p2

    :try_start_5
    invoke-virtual {p1, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_0
    throw v0
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0

    :catch_0
    const/4 p1, 0x0

    return p1
.end method

.method public parse(Ljava/io/RandomAccessFile;)Z
    .locals 11

    const/4 v0, 0x0

    .line 8
    :try_start_0
    iget-object v1, p0, Lbe/stef/rar4/Rar4HeaderParser;->blocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 9
    iget-object v1, p0, Lbe/stef/rar4/Rar4HeaderParser;->fileBlocks:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->clear()V

    const/4 v1, 0x0

    .line 10
    iput-object v1, p0, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

    const/4 v1, 0x7

    .line 11
    new-array v2, v1, [B

    const-wide/16 v3, 0x0

    .line 12
    invoke-virtual {p1, v3, v4}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 13
    invoke-virtual {p1, v2}, Ljava/io/RandomAccessFile;->read([B)I

    move-result v3

    if-ne v3, v1, :cond_0

    invoke-static {v2}, Lbe/stef/rar4/Rar4HeaderParser;->verifySignature([B)Z

    move-result v1

    if-nez v1, :cond_1

    :cond_0
    move-object v2, p0

    goto/16 :goto_5

    .line 14
    :cond_1
    invoke-virtual {p1}, Ljava/io/RandomAccessFile;->length()J

    move-result-wide v6

    const-wide/16 v8, 0x7

    move v1, v0

    move-wide v4, v8

    :goto_0
    add-long v2, v4, v8

    cmp-long v2, v2, v6

    const/4 v10, 0x1

    if-gtz v2, :cond_9

    if-eqz v1, :cond_2

    move-object v2, p0

    move-object v3, p1

    .line 15
    invoke-direct/range {v2 .. v7}, Lbe/stef/rar4/Rar4HeaderParser;->readEncryptedBlock(Ljava/io/RandomAccessFile;JJ)Lbe/stef/rar4/blocks/Rar4Block;

    move-result-object p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    move-object v2, p0

    goto :goto_1

    :catch_0
    move-object v2, p0

    goto :goto_5

    :cond_2
    move-object v2, p0

    move-object v3, p1

    .line 16
    :try_start_1
    invoke-direct/range {v2 .. v7}, Lbe/stef/rar4/Rar4HeaderParser;->readBlock(Ljava/io/RandomAccessFile;JJ)Lbe/stef/rar4/blocks/Rar4Block;

    move-result-object p1

    :goto_1
    if-nez p1, :cond_3

    goto :goto_4

    .line 17
    :cond_3
    iget-object v4, v2, Lbe/stef/rar4/Rar4HeaderParser;->blocks:Ljava/util/List;

    invoke-interface {v4, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 18
    instance-of v4, p1, Lbe/stef/rar4/blocks/Rar4MainBlock;

    if-eqz v4, :cond_6

    .line 19
    move-object v4, p1

    check-cast v4, Lbe/stef/rar4/blocks/Rar4MainBlock;

    iput-object v4, v2, Lbe/stef/rar4/Rar4HeaderParser;->mainBlock:Lbe/stef/rar4/blocks/Rar4MainBlock;

    .line 20
    invoke-virtual {v4}, Lbe/stef/rar4/blocks/Rar4MainBlock;->hasEncryptedHeaders()Z

    move-result v4

    if-eqz v4, :cond_7

    .line 21
    iget-object v1, v2, Lbe/stef/rar4/Rar4HeaderParser;->password:Ljava/lang/String;

    if-eqz v1, :cond_5

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_4

    goto :goto_2

    :cond_4
    move v1, v10

    goto :goto_3

    .line 22
    :cond_5
    :goto_2
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    const-string v1, "Password required: encrypted headers"

    invoke-virtual {p1, v1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    return v0

    .line 23
    :cond_6
    instance-of v4, p1, Lbe/stef/rar4/blocks/Rar4FileBlock;

    if-eqz v4, :cond_7

    .line 24
    iget-object v4, v2, Lbe/stef/rar4/Rar4HeaderParser;->fileBlocks:Ljava/util/List;

    move-object v5, p1

    check-cast v5, Lbe/stef/rar4/blocks/Rar4FileBlock;

    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    :cond_7
    :goto_3
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4Block;->getDataEnd()J

    move-result-wide v4

    .line 26
    instance-of p1, p1, Lbe/stef/rar4/blocks/Rar4EndBlock;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    if-eqz p1, :cond_8

    goto :goto_4

    :cond_8
    move-object p1, v3

    goto :goto_0

    :cond_9
    move-object v2, p0

    :goto_4
    return v10

    :catch_1
    :goto_5
    return v0
.end method

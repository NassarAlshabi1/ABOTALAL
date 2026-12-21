.class public Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final HUFFMAN_BUILD_MODE_FULL:I = 0x1

.field public static final HUFFMAN_BUILD_MODE_FULL_OR_EMPTY:I = 0x2

.field public static final HUFFMAN_BUILD_MODE_PARTIAL:I


# instance fields
.field private final alphabetSize:I

.field private codeLengths:[B

.field private final fastLookupBits:I

.field private isReady:Z

.field private lengthThresholds:[I

.field private final maxCodeLength:I

.field private symbolOffsets:[I

.field private symbols:[I


# direct methods
.method public constructor <init>(III)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    .line 5
    .line 6
    iput p2, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->alphabetSize:I

    .line 7
    .line 8
    iput p3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    .line 9
    .line 10
    add-int/lit8 v0, p1, 0x2

    .line 11
    .line 12
    sub-int/2addr v0, p3

    .line 13
    new-array v0, v0, [I

    .line 14
    .line 15
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    .line 16
    .line 17
    sub-int/2addr p1, p3

    .line 18
    new-array p1, p1, [I

    .line 19
    .line 20
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbolOffsets:[I

    .line 21
    .line 22
    const/4 p1, 0x1

    .line 23
    shl-int v0, p1, p3

    .line 24
    .line 25
    new-array v1, v0, [B

    .line 26
    .line 27
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->codeLengths:[B

    .line 28
    .line 29
    add-int/2addr v0, p2

    .line 30
    add-int/2addr p3, p1

    .line 31
    sub-int/2addr v0, p3

    .line 32
    new-array p1, v0, [I

    .line 33
    .line 34
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    .line 35
    .line 36
    const/4 p1, 0x0

    .line 37
    iput-boolean p1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->isReady:Z

    .line 38
    .line 39
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->reset()V

    .line 40
    .line 41
    .line 42
    return-void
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


# virtual methods
.method public build([BI)Z
    .locals 1

    const/4 v0, 0x0

    .line 1
    invoke-virtual {p0, p1, v0, p2}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BII)Z

    move-result p1

    return p1
.end method

.method public build([BII)Z
    .locals 11

    .line 2
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    const/4 v1, 0x1

    add-int/2addr v0, v1

    new-array v0, v0, [I

    const/4 v2, 0x0

    .line 3
    invoke-static {v0, v2}, Ljava/util/Arrays;->fill([II)V

    move v3, v2

    .line 4
    :goto_0
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->alphabetSize:I

    if-ge v3, v4, :cond_1

    add-int v4, p2, v3

    .line 5
    aget-byte v4, p1, v4

    and-int/lit16 v4, v4, 0xff

    .line 6
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    if-le v4, v5, :cond_0

    return v2

    .line 7
    :cond_0
    aget v5, v0, v4

    add-int/2addr v5, v1

    aput v5, v0, v4

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_1
    move v3, v1

    move v4, v2

    .line 8
    :goto_1
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    if-gt v3, v5, :cond_2

    shl-int/lit8 v4, v4, 0x1

    .line 9
    aget v5, v0, v3

    add-int/2addr v4, v5

    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    .line 10
    :cond_2
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    aput v4, v3, v2

    add-int/2addr v5, v1

    move v3, v4

    .line 11
    :goto_2
    iget v6, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    if-gt v5, v6, :cond_3

    shl-int/lit8 v4, v4, 0x1

    .line 12
    iget-object v7, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbolOffsets:[I

    iget v8, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    add-int/lit8 v9, v8, 0x1

    sub-int v9, v5, v9

    sub-int v10, v4, v3

    aput v10, v7, v9

    .line 13
    aget v7, v0, v5

    .line 14
    aput v3, v0, v5

    add-int/2addr v3, v7

    add-int/2addr v4, v7

    .line 15
    iget-object v7, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    sub-int v8, v5, v8

    sub-int/2addr v6, v5

    shl-int v6, v4, v6

    aput v6, v7, v8

    add-int/lit8 v5, v5, 0x1

    goto :goto_2

    .line 16
    :cond_3
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    add-int/lit8 v5, v6, 0x1

    iget v7, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    sub-int/2addr v5, v7

    shl-int v7, v1, v6

    aput v7, v3, v5

    if-nez p3, :cond_4

    shl-int p3, v1, v6

    if-le v4, p3, :cond_6

    return v2

    :cond_4
    if-eq p3, v1, :cond_5

    if-nez v4, :cond_5

    .line 17
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->isReady:Z

    return v1

    :cond_5
    shl-int p3, v1, v6

    if-eq v4, p3, :cond_6

    return v2

    :cond_6
    move p3, v1

    move v3, v2

    .line 18
    :goto_3
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    if-gt p3, v4, :cond_7

    .line 19
    aget v5, v0, p3

    sub-int v6, v4, p3

    shl-int/2addr v5, v6

    sub-int/2addr v4, p3

    shr-int v4, v3, v4

    .line 20
    aput v4, v0, p3

    .line 21
    iget-object v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->codeLengths:[B

    add-int/2addr v5, v3

    int-to-byte v6, p3

    invoke-static {v4, v3, v5, v6}, Ljava/util/Arrays;->fill([BIIB)V

    add-int/lit8 p3, p3, 0x1

    move v3, v5

    goto :goto_3

    .line 22
    :cond_7
    :goto_4
    iget p3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->alphabetSize:I

    if-ge v2, p3, :cond_b

    add-int p3, p2, v2

    .line 23
    aget-byte p3, p1, p3

    and-int/lit16 p3, p3, 0xff

    if-nez p3, :cond_8

    goto :goto_6

    .line 24
    :cond_8
    aget v3, v0, p3

    add-int/lit8 v4, v3, 0x1

    .line 25
    aput v4, v0, p3

    .line 26
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    if-gt p3, v4, :cond_9

    sub-int v5, v4, p3

    shl-int/2addr v3, v5

    sub-int/2addr v4, p3

    shl-int p3, v1, v4

    add-int/2addr p3, v3

    :goto_5
    if-ge v3, p3, :cond_a

    .line 27
    iget-object v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    aput v2, v4, v3

    add-int/lit8 v3, v3, 0x1

    goto :goto_5

    .line 28
    :cond_9
    iget-object p3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    aput v2, p3, v3

    :cond_a
    :goto_6
    add-int/lit8 v2, v2, 0x1

    goto :goto_4

    .line 29
    :cond_b
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->isReady:Z

    return v1
.end method

.method public decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I
    .locals 5

    .line 1
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getValueFast15()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    .line 6
    .line 7
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    .line 8
    .line 9
    sub-int/2addr v1, v2

    .line 10
    ushr-int v1, v0, v1

    .line 11
    .line 12
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    .line 13
    .line 14
    const/4 v4, 0x0

    .line 15
    aget v4, v3, v4

    .line 16
    .line 17
    if-ge v1, v4, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->codeLengths:[B

    .line 20
    .line 21
    aget-byte v0, v0, v1

    .line 22
    .line 23
    and-int/lit16 v0, v0, 0xff

    .line 24
    .line 25
    iget-object v2, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    .line 26
    .line 27
    aget v1, v2, v1

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->movePos(I)V

    .line 30
    .line 31
    .line 32
    return v1

    .line 33
    :cond_0
    const/4 v1, 0x1

    .line 34
    add-int/2addr v2, v1

    .line 35
    aget v3, v3, v1

    .line 36
    .line 37
    if-lt v0, v3, :cond_2

    .line 38
    .line 39
    :cond_1
    add-int/2addr v2, v1

    .line 40
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    .line 41
    .line 42
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    .line 43
    .line 44
    sub-int v4, v2, v4

    .line 45
    .line 46
    aget v3, v3, v4

    .line 47
    .line 48
    if-ge v0, v3, :cond_1

    .line 49
    .line 50
    :cond_2
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->maxCodeLength:I

    .line 51
    .line 52
    sub-int/2addr v3, v2

    .line 53
    ushr-int/2addr v0, v3

    .line 54
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbolOffsets:[I

    .line 55
    .line 56
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->fastLookupBits:I

    .line 57
    .line 58
    add-int/2addr v4, v1

    .line 59
    sub-int v1, v2, v4

    .line 60
    .line 61
    aget v1, v3, v1

    .line 62
    .line 63
    sub-int/2addr v0, v1

    .line 64
    invoke-virtual {p1, v2}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->movePos(I)V

    .line 65
    .line 66
    .line 67
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    .line 68
    .line 69
    aget p1, p1, v0

    .line 70
    .line 71
    return p1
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

.method public isReady()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->isReady:Z

    .line 2
    .line 3
    return v0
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

.method public reset()V
    .locals 2

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->lengthThresholds:[I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([II)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbolOffsets:[I

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([II)V

    .line 14
    .line 15
    .line 16
    :cond_1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->codeLengths:[B

    .line 17
    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([BB)V

    .line 21
    .line 22
    .line 23
    :cond_2
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->symbols:[I

    .line 24
    .line 25
    if-eqz v0, :cond_3

    .line 26
    .line 27
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([II)V

    .line 28
    .line 29
    .line 30
    :cond_3
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->isReady:Z

    .line 31
    .line 32
    return-void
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

.class public Lbe/stef/rar5/decompress/Rar5LZDecoder;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field private static final ERROR_FILTER_REQUIRED:I = 0x1

.field private static final SOLID_RECOVER_LIMIT:I = 0x100000

.field private static final SUCCESS:I = 0x0

.field private static final WRITE_STEP:I = 0x40000


# instance fields
.field private alignDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

.field private bitPosRes:I

.field private bufPosRes:I

.field private bufRes:[B

.field private curLimit:I

.field private dictSizeForCheck:J

.field private dictionarySize:J

.field private distDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

.field private filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

.field private filterEnd:J

.field private filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

.field private filters:[Lbe/stef/rar5/decompress/Rar5Filter;

.field private inputBuf:[B

.field private inputStream:Ljava/io/InputStream;

.field private isLastBlock:Z

.field private isSolid:Z

.field private isTableWasFilled:Z

.field private isUnpackedSizeDefined:Z

.field private isUnsupportedFilter:Z

.field private isUseAlignBits:Z

.field private isV7:Z

.field private isWriteError:Z

.field private lastLen:I

.field private lenDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

.field private lenPlusTable:[B

.field private lzEnd:J

.field private lzFileStart:J

.field private lzSize:J

.field private lzWritten:J

.field private mainDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

.field private mainProgressBar:Ljavax/swing/JProgressBar;

.field private nbFilters:I

.field private nbUnusedFilters:I

.field private outputStream:Ljava/io/OutputStream;

.field private progressPack:J

.field private progressUnpack:J

.field private repDistances:[J

.field private reusableBitStream:Lbe/stef/rar5/decompress/Rar5BitDecoder;

.field private unpackedSize:J

.field private wasInitialized:Z

.field private window:[B

.field private windowPos:I

.field private windowSize:I

.field private windowSizeAllocated:I

.field private writtenFileSize:J


# direct methods
.method public constructor <init>()V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isSolid:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isV7:Z

    .line 8
    .line 9
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->wasInitialized:Z

    .line 10
    .line 11
    const-wide/32 v1, 0x40000

    .line 12
    .line 13
    .line 14
    iput-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictionarySize:J

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 18
    .line 19
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 20
    .line 21
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 22
    .line 23
    const-wide/16 v2, 0x0

    .line 24
    .line 25
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictSizeForCheck:J

    .line 26
    .line 27
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 28
    .line 29
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 30
    .line 31
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 32
    .line 33
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 34
    .line 35
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSizeAllocated:I

    .line 36
    .line 37
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputBuf:[B

    .line 38
    .line 39
    const/4 v1, 0x4

    .line 40
    new-array v1, v1, [J

    .line 41
    .line 42
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 43
    .line 44
    const-wide v2, 0xffffffffL

    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    invoke-static {v1, v2, v3}, Ljava/util/Arrays;->fill([JJ)V

    .line 50
    .line 51
    .line 52
    new-instance v1, Lbe/stef/rar/util/ByteBuffer;

    .line 53
    .line 54
    invoke-direct {v1}, Lbe/stef/rar/util/ByteBuffer;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 58
    .line 59
    new-instance v1, Lbe/stef/rar/util/ByteBuffer;

    .line 60
    .line 61
    invoke-direct {v1}, Lbe/stef/rar/util/ByteBuffer;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 65
    .line 66
    new-instance v1, Lbe/stef/rar5/decompress/Rar5BitDecoder;

    .line 67
    .line 68
    invoke-direct {v1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;-><init>()V

    .line 69
    .line 70
    .line 71
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->reusableBitStream:Lbe/stef/rar5/decompress/Rar5BitDecoder;

    .line 72
    .line 73
    const/16 v1, 0x28

    .line 74
    .line 75
    new-array v2, v1, [B

    .line 76
    .line 77
    iput-object v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenPlusTable:[B

    .line 78
    .line 79
    sget-object v3, Lbe/stef/rar5/Rar5Constants;->LEN_PLUS_TABLE:[B

    .line 80
    .line 81
    invoke-static {v3, v0, v2, v0, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 82
    .line 83
    .line 84
    new-instance v1, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 85
    .line 86
    const/16 v2, 0x132

    .line 87
    .line 88
    const/16 v3, 0xa

    .line 89
    .line 90
    const/16 v4, 0xf

    .line 91
    .line 92
    invoke-direct {v1, v4, v2, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;-><init>(III)V

    .line 93
    .line 94
    .line 95
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 96
    .line 97
    new-instance v1, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 98
    .line 99
    const/16 v2, 0x50

    .line 100
    .line 101
    const/4 v3, 0x7

    .line 102
    invoke-direct {v1, v4, v2, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;-><init>(III)V

    .line 103
    .line 104
    .line 105
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->distDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 106
    .line 107
    new-instance v1, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 108
    .line 109
    const/16 v2, 0x2c

    .line 110
    .line 111
    invoke-direct {v1, v4, v2, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;-><init>(III)V

    .line 112
    .line 113
    .line 114
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 115
    .line 116
    new-instance v1, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 117
    .line 118
    const/16 v2, 0x10

    .line 119
    .line 120
    const/4 v3, 0x6

    .line 121
    invoke-direct {v1, v4, v2, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;-><init>(III)V

    .line 122
    .line 123
    .line 124
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->alignDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 125
    .line 126
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 127
    .line 128
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 129
    .line 130
    const/4 v1, 0x1

    .line 131
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->wasInitialized:Z

    .line 132
    .line 133
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 134
    .line 135
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbUnusedFilters:I

    .line 136
    .line 137
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 138
    .line 139
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isWriteError:Z

    .line 140
    .line 141
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUseAlignBits:Z

    .line 142
    .line 143
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isLastBlock:Z

    .line 144
    .line 145
    return-void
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

.method private applyFilter(Lbe/stef/rar5/decompress/Rar5Filter;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 6
    .line 7
    invoke-virtual {v2}, Lbe/stef/rar/util/ByteBuffer;->getBuffer()[B

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iget v3, v1, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 12
    .line 13
    iget v4, v1, Lbe/stef/rar5/decompress/Rar5Filter;->type:I

    .line 14
    .line 15
    const/4 v5, 0x0

    .line 16
    if-nez v4, :cond_3

    .line 17
    .line 18
    iget-object v4, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 19
    .line 20
    const/high16 v6, 0x400000

    .line 21
    .line 22
    invoke-virtual {v4, v3, v6}, Lbe/stef/rar/util/ByteBuffer;->allocAtLeastMax(II)Z

    .line 23
    .line 24
    .line 25
    iget-object v4, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 26
    .line 27
    invoke-virtual {v4}, Lbe/stef/rar/util/ByteBuffer;->isAllocated()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_2

    .line 32
    .line 33
    iget-object v4, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 34
    .line 35
    invoke-virtual {v4}, Lbe/stef/rar/util/ByteBuffer;->getBuffer()[B

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    iget v1, v1, Lbe/stef/rar5/decompress/Rar5Filter;->channels:I

    .line 40
    .line 41
    move v6, v5

    .line 42
    move v7, v6

    .line 43
    :cond_0
    move v9, v5

    .line 44
    move v8, v6

    .line 45
    :goto_0
    if-ge v8, v3, :cond_1

    .line 46
    .line 47
    add-int/lit8 v10, v7, 0x1

    .line 48
    .line 49
    aget-byte v7, v2, v7

    .line 50
    .line 51
    sub-int/2addr v9, v7

    .line 52
    int-to-byte v9, v9

    .line 53
    aput-byte v9, v4, v8

    .line 54
    .line 55
    add-int/2addr v8, v1

    .line 56
    move v7, v10

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 59
    .line 60
    if-ne v6, v1, :cond_0

    .line 61
    .line 62
    move-object v2, v4

    .line 63
    goto/16 :goto_4

    .line 64
    .line 65
    :cond_2
    new-instance v1, Ljava/lang/OutOfMemoryError;

    .line 66
    .line 67
    const-string v2, "Failed to allocate filter destination buffer"

    .line 68
    .line 69
    invoke-direct {v1, v2}, Ljava/lang/OutOfMemoryError;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    throw v1

    .line 73
    :cond_3
    const v6, 0xffffff

    .line 74
    .line 75
    .line 76
    const/4 v7, 0x3

    .line 77
    const/4 v8, 0x1

    .line 78
    if-ge v4, v7, :cond_8

    .line 79
    .line 80
    const/4 v4, 0x4

    .line 81
    if-le v3, v4, :cond_b

    .line 82
    .line 83
    iget-wide v9, v1, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 84
    .line 85
    iget-wide v11, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzFileStart:J

    .line 86
    .line 87
    sub-long/2addr v9, v11

    .line 88
    long-to-int v4, v9

    .line 89
    add-int/lit8 v7, v3, -0x4

    .line 90
    .line 91
    :goto_1
    if-ge v5, v7, :cond_b

    .line 92
    .line 93
    add-int/lit8 v9, v5, 0x1

    .line 94
    .line 95
    aget-byte v10, v2, v5

    .line 96
    .line 97
    const/16 v11, -0x18

    .line 98
    .line 99
    if-eq v10, v11, :cond_5

    .line 100
    .line 101
    iget v11, v1, Lbe/stef/rar5/decompress/Rar5Filter;->type:I

    .line 102
    .line 103
    if-eq v11, v8, :cond_4

    .line 104
    .line 105
    const/16 v11, -0x17

    .line 106
    .line 107
    if-eq v10, v11, :cond_5

    .line 108
    .line 109
    :cond_4
    move v5, v9

    .line 110
    goto :goto_1

    .line 111
    :cond_5
    add-int v10, v9, v4

    .line 112
    .line 113
    and-int/2addr v10, v6

    .line 114
    aget-byte v11, v2, v9

    .line 115
    .line 116
    and-int/lit16 v11, v11, 0xff

    .line 117
    .line 118
    add-int/lit8 v12, v5, 0x2

    .line 119
    .line 120
    aget-byte v13, v2, v12

    .line 121
    .line 122
    and-int/lit16 v13, v13, 0xff

    .line 123
    .line 124
    shl-int/lit8 v13, v13, 0x8

    .line 125
    .line 126
    or-int/2addr v11, v13

    .line 127
    add-int/lit8 v13, v5, 0x3

    .line 128
    .line 129
    aget-byte v14, v2, v13

    .line 130
    .line 131
    and-int/lit16 v14, v14, 0xff

    .line 132
    .line 133
    shl-int/lit8 v14, v14, 0x10

    .line 134
    .line 135
    or-int/2addr v11, v14

    .line 136
    add-int/lit8 v14, v5, 0x4

    .line 137
    .line 138
    aget-byte v15, v2, v14

    .line 139
    .line 140
    and-int/lit16 v15, v15, 0xff

    .line 141
    .line 142
    shl-int/lit8 v15, v15, 0x18

    .line 143
    .line 144
    or-int/2addr v11, v15

    .line 145
    const/high16 v15, -0x80000000

    .line 146
    .line 147
    move/from16 v16, v6

    .line 148
    .line 149
    xor-int v6, v11, v15

    .line 150
    .line 151
    move/from16 v17, v15

    .line 152
    .line 153
    const/high16 v15, -0x7f000000

    .line 154
    .line 155
    invoke-static {v6, v15}, Ljava/lang/Integer;->compare(II)I

    .line 156
    .line 157
    .line 158
    move-result v15

    .line 159
    if-gez v15, :cond_6

    .line 160
    .line 161
    sub-int/2addr v11, v10

    .line 162
    goto :goto_2

    .line 163
    :cond_6
    neg-int v10, v10

    .line 164
    xor-int v10, v10, v17

    .line 165
    .line 166
    invoke-static {v6, v10}, Ljava/lang/Integer;->compare(II)I

    .line 167
    .line 168
    .line 169
    move-result v6

    .line 170
    if-ltz v6, :cond_7

    .line 171
    .line 172
    const/high16 v6, 0x1000000

    .line 173
    .line 174
    add-int/2addr v11, v6

    .line 175
    :goto_2
    int-to-byte v6, v11

    .line 176
    aput-byte v6, v2, v9

    .line 177
    .line 178
    shr-int/lit8 v6, v11, 0x8

    .line 179
    .line 180
    int-to-byte v6, v6

    .line 181
    aput-byte v6, v2, v12

    .line 182
    .line 183
    shr-int/lit8 v6, v11, 0x10

    .line 184
    .line 185
    int-to-byte v6, v6

    .line 186
    aput-byte v6, v2, v13

    .line 187
    .line 188
    shr-int/lit8 v6, v11, 0x18

    .line 189
    .line 190
    int-to-byte v6, v6

    .line 191
    aput-byte v6, v2, v14

    .line 192
    .line 193
    :cond_7
    add-int/lit8 v5, v5, 0x5

    .line 194
    .line 195
    move/from16 v6, v16

    .line 196
    .line 197
    goto :goto_1

    .line 198
    :cond_8
    move/from16 v16, v6

    .line 199
    .line 200
    if-ne v4, v7, :cond_a

    .line 201
    .line 202
    iget-wide v6, v1, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 203
    .line 204
    iget-wide v8, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzFileStart:J

    .line 205
    .line 206
    sub-long/2addr v6, v8

    .line 207
    long-to-int v1, v6

    .line 208
    and-int/lit8 v3, v3, -0x4

    .line 209
    .line 210
    if-lez v3, :cond_b

    .line 211
    .line 212
    :goto_3
    if-ge v5, v3, :cond_b

    .line 213
    .line 214
    add-int/lit8 v4, v5, 0x3

    .line 215
    .line 216
    if-ge v4, v3, :cond_9

    .line 217
    .line 218
    aget-byte v6, v2, v4

    .line 219
    .line 220
    const/16 v7, -0x15

    .line 221
    .line 222
    if-ne v6, v7, :cond_9

    .line 223
    .line 224
    aget-byte v7, v2, v5

    .line 225
    .line 226
    and-int/lit16 v7, v7, 0xff

    .line 227
    .line 228
    add-int/lit8 v8, v5, 0x1

    .line 229
    .line 230
    aget-byte v9, v2, v8

    .line 231
    .line 232
    and-int/lit16 v9, v9, 0xff

    .line 233
    .line 234
    shl-int/lit8 v9, v9, 0x8

    .line 235
    .line 236
    or-int/2addr v7, v9

    .line 237
    add-int/lit8 v9, v5, 0x2

    .line 238
    .line 239
    aget-byte v10, v2, v9

    .line 240
    .line 241
    and-int/lit16 v10, v10, 0xff

    .line 242
    .line 243
    shl-int/lit8 v10, v10, 0x10

    .line 244
    .line 245
    or-int/2addr v7, v10

    .line 246
    and-int/lit16 v6, v6, 0xff

    .line 247
    .line 248
    shl-int/lit8 v6, v6, 0x18

    .line 249
    .line 250
    or-int/2addr v6, v7

    .line 251
    add-int v7, v1, v5

    .line 252
    .line 253
    shr-int/lit8 v7, v7, 0x2

    .line 254
    .line 255
    const/high16 v10, -0x1000000

    .line 256
    .line 257
    and-int/2addr v10, v6

    .line 258
    sub-int/2addr v6, v7

    .line 259
    and-int v6, v6, v16

    .line 260
    .line 261
    or-int/2addr v6, v10

    .line 262
    int-to-byte v7, v6

    .line 263
    aput-byte v7, v2, v5

    .line 264
    .line 265
    shr-int/lit8 v7, v6, 0x8

    .line 266
    .line 267
    int-to-byte v7, v7

    .line 268
    aput-byte v7, v2, v8

    .line 269
    .line 270
    shr-int/lit8 v7, v6, 0x10

    .line 271
    .line 272
    int-to-byte v7, v7

    .line 273
    aput-byte v7, v2, v9

    .line 274
    .line 275
    shr-int/lit8 v6, v6, 0x18

    .line 276
    .line 277
    int-to-byte v6, v6

    .line 278
    aput-byte v6, v2, v4

    .line 279
    .line 280
    :cond_9
    add-int/lit8 v5, v5, 0x4

    .line 281
    .line 282
    goto :goto_3

    .line 283
    :cond_a
    iput-boolean v8, v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 284
    .line 285
    invoke-static {v2, v5, v3, v5}, Ljava/util/Arrays;->fill([BIIB)V

    .line 286
    .line 287
    .line 288
    :cond_b
    :goto_4
    invoke-direct {v0, v2, v3}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeToOutput([BI)V

    .line 289
    .line 290
    .line 291
    return-void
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

.method private initFilters()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 3
    .line 4
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbUnusedFilters:I

    .line 5
    .line 6
    const-wide/16 v1, 0x0

    .line 7
    .line 8
    iput-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterEnd:J

    .line 9
    .line 10
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {v1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->reset()V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->distDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 18
    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-virtual {v1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->reset()V

    .line 22
    .line 23
    .line 24
    :cond_1
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 25
    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    invoke-virtual {v1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->reset()V

    .line 29
    .line 30
    .line 31
    :cond_2
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->alignDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 32
    .line 33
    if-eqz v1, :cond_3

    .line 34
    .line 35
    invoke-virtual {v1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->reset()V

    .line 36
    .line 37
    .line 38
    :cond_3
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 39
    .line 40
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUseAlignBits:Z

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
.end method

.method private processBlocks()Z
    .locals 12

    .line 1
    new-instance v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;

    .line 2
    .line 3
    invoke-direct {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputStream:Ljava/io/InputStream;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->setStream(Ljava/io/InputStream;)V

    .line 9
    .line 10
    .line 11
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 12
    .line 13
    iget-object v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 14
    .line 15
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 16
    .line 17
    sub-int/2addr v3, v1

    .line 18
    const/high16 v4, 0x40000

    .line 19
    .line 20
    if-le v3, v4, :cond_0

    .line 21
    .line 22
    move v3, v4

    .line 23
    :cond_0
    add-int/2addr v3, v1

    .line 24
    :goto_0
    const/4 v5, 0x0

    .line 25
    if-lt v1, v3, :cond_6

    .line 26
    .line 27
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 28
    .line 29
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeBufferedData()V

    .line 30
    .line 31
    .line 32
    iget-boolean v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    .line 33
    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    iget-wide v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 37
    .line 38
    iget-wide v8, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 39
    .line 40
    cmp-long v3, v6, v8

    .line 41
    .line 42
    if-ltz v3, :cond_1

    .line 43
    .line 44
    goto/16 :goto_1

    .line 45
    .line 46
    :cond_1
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 47
    .line 48
    iget v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 49
    .line 50
    sub-int v7, v6, v3

    .line 51
    .line 52
    if-nez v7, :cond_4

    .line 53
    .line 54
    iget-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 55
    .line 56
    int-to-long v9, v3

    .line 57
    add-long/2addr v7, v9

    .line 58
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 59
    .line 60
    sub-int/2addr v1, v3

    .line 61
    if-lez v1, :cond_2

    .line 62
    .line 63
    invoke-static {v2, v6, v2, v5, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 64
    .line 65
    .line 66
    :cond_2
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 67
    .line 68
    if-lt v3, v4, :cond_3

    .line 69
    .line 70
    move v3, v4

    .line 71
    goto :goto_0

    .line 72
    :cond_3
    sub-int v7, v3, v1

    .line 73
    .line 74
    :cond_4
    if-le v7, v4, :cond_5

    .line 75
    .line 76
    move v7, v4

    .line 77
    :cond_5
    add-int v3, v1, v7

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_6
    iget v6, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 81
    .line 82
    iget v7, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 83
    .line 84
    const/4 v8, 0x1

    .line 85
    if-lt v6, v7, :cond_10

    .line 86
    .line 87
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 88
    .line 89
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->inputEofError()Z

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    if-eqz v6, :cond_7

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_7
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSizeRound()J

    .line 100
    .line 101
    .line 102
    move-result-wide v6

    .line 103
    iget-wide v9, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 104
    .line 105
    cmp-long v11, v6, v9

    .line 106
    .line 107
    if-ltz v11, :cond_e

    .line 108
    .line 109
    cmp-long v6, v6, v9

    .line 110
    .line 111
    if-lez v6, :cond_8

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_8
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedBits7()I

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    iget v7, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 119
    .line 120
    if-lt v6, v7, :cond_e

    .line 121
    .line 122
    if-le v6, v7, :cond_9

    .line 123
    .line 124
    iput-boolean v8, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 125
    .line 126
    :cond_9
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->alignToByte()V

    .line 127
    .line 128
    .line 129
    iget-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isLastBlock:Z

    .line 130
    .line 131
    if-eqz v6, :cond_d

    .line 132
    .line 133
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->inputEofError()Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_a

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_a
    iget-boolean v1, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 141
    .line 142
    if-eqz v1, :cond_b

    .line 143
    .line 144
    return v5

    .line 145
    :cond_b
    iget-object v0, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->hres:Ljava/io/IOException;

    .line 146
    .line 147
    if-nez v0, :cond_c

    .line 148
    .line 149
    return v8

    .line 150
    :cond_c
    throw v0

    .line 151
    :cond_d
    invoke-direct {p0, v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->readHuffmanTables(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V

    .line 152
    .line 153
    .line 154
    goto/16 :goto_0

    .line 155
    .line 156
    :cond_e
    iget-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 157
    .line 158
    if-nez v6, :cond_10

    .line 159
    .line 160
    :goto_1
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 161
    .line 162
    iget-object v0, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->hres:Ljava/io/IOException;

    .line 163
    .line 164
    if-nez v0, :cond_f

    .line 165
    .line 166
    return v5

    .line 167
    :cond_f
    throw v0

    .line 168
    :cond_10
    iput v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->curLimit:I

    .line 169
    .line 170
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 171
    .line 172
    invoke-direct {p0, v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->processSymbols(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    iget-object v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bufRes:[B

    .line 177
    .line 178
    iput-object v5, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 179
    .line 180
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bufPosRes:I

    .line 181
    .line 182
    iput v5, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 183
    .line 184
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bitPosRes:I

    .line 185
    .line 186
    iput v5, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 187
    .line 188
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 189
    .line 190
    if-ne v1, v8, :cond_11

    .line 191
    .line 192
    invoke-direct {p0, v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->registerFilter(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V

    .line 193
    .line 194
    .line 195
    :cond_11
    move v1, v5

    .line 196
    goto/16 :goto_0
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

.method private processFile()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isWriteError:Z

    .line 5
    .line 6
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isLastBlock:Z

    .line 7
    .line 8
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->initFilters()V

    .line 9
    .line 10
    .line 11
    const-wide/16 v0, 0x0

    .line 12
    .line 13
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterEnd:J

    .line 14
    .line 15
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 16
    .line 17
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 18
    .line 19
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 20
    .line 21
    int-to-long v2, v2

    .line 22
    add-long/2addr v0, v2

    .line 23
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzFileStart:J

    .line 24
    .line 25
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 26
    .line 27
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->processBlocks()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    iget-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isWriteError:Z

    .line 32
    .line 33
    if-nez v1, :cond_0

    .line 34
    .line 35
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeBufferedData()V

    .line 36
    .line 37
    .line 38
    :cond_0
    if-eqz v0, :cond_2

    .line 39
    .line 40
    iget-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    .line 41
    .line 42
    if-eqz v0, :cond_2

    .line 43
    .line 44
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 45
    .line 46
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 47
    .line 48
    cmp-long v0, v0, v2

    .line 49
    .line 50
    if-nez v0, :cond_1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    new-instance v0, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 54
    .line 55
    new-instance v1, Ljava/lang/StringBuilder;

    .line 56
    .line 57
    const-string v2, "Output size mismatch: expected "

    .line 58
    .line 59
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 63
    .line 64
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    const-string v2, ", got "

    .line 68
    .line 69
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 73
    .line 74
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-direct {v0, v1}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :cond_2
    :goto_0
    return-void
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

.method private processSymbols(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->reusableBitStream:Lbe/stef/rar5/decompress/Rar5BitDecoder;

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    invoke-virtual {v0, v2}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->copyFrom(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V

    .line 8
    .line 9
    .line 10
    iget-object v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aget-wide v4, v2, v3

    .line 14
    .line 15
    iget-object v7, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 16
    .line 17
    iget v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 18
    .line 19
    iget v12, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->curLimit:I

    .line 20
    .line 21
    move v8, v2

    .line 22
    :goto_0
    iget-boolean v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    .line 23
    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    iget-wide v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 27
    .line 28
    int-to-long v13, v8

    .line 29
    add-long/2addr v9, v13

    .line 30
    iget v6, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 31
    .line 32
    int-to-long v13, v6

    .line 33
    sub-long/2addr v9, v13

    .line 34
    iget-wide v13, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 35
    .line 36
    cmp-long v6, v9, v13

    .line 37
    .line 38
    if-ltz v6, :cond_0

    .line 39
    .line 40
    :goto_1
    move/from16 p1, v3

    .line 41
    .line 42
    move-wide v15, v4

    .line 43
    goto :goto_2

    .line 44
    :cond_0
    if-lt v8, v12, :cond_1

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    iget-wide v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 48
    .line 49
    int-to-long v13, v8

    .line 50
    add-long/2addr v9, v13

    .line 51
    move/from16 p1, v3

    .line 52
    .line 53
    move-wide v15, v4

    .line 54
    if-eqz v2, :cond_2

    .line 55
    .line 56
    iget-wide v3, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 57
    .line 58
    iget v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 59
    .line 60
    int-to-long v5, v2

    .line 61
    add-long/2addr v3, v5

    .line 62
    cmp-long v2, v9, v3

    .line 63
    .line 64
    if-ltz v2, :cond_2

    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_2
    iget v2, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 68
    .line 69
    iget v3, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 70
    .line 71
    if-lt v2, v3, :cond_8

    .line 72
    .line 73
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->inputEofError()Z

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-eqz v2, :cond_3

    .line 78
    .line 79
    goto :goto_2

    .line 80
    :cond_3
    iget v2, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 81
    .line 82
    iget v3, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 83
    .line 84
    if-lt v2, v3, :cond_4

    .line 85
    .line 86
    iget-boolean v2, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 87
    .line 88
    if-nez v2, :cond_4

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_4
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSizeRound()J

    .line 92
    .line 93
    .line 94
    move-result-wide v2

    .line 95
    iget-wide v4, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 96
    .line 97
    cmp-long v6, v2, v4

    .line 98
    .line 99
    if-ltz v6, :cond_6

    .line 100
    .line 101
    cmp-long v2, v2, v4

    .line 102
    .line 103
    if-gtz v2, :cond_5

    .line 104
    .line 105
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedBits7()I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    iget v3, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 110
    .line 111
    if-lt v2, v3, :cond_6

    .line 112
    .line 113
    :cond_5
    :goto_2
    move/from16 v6, p1

    .line 114
    .line 115
    goto/16 :goto_5

    .line 116
    .line 117
    :cond_6
    iget-boolean v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 118
    .line 119
    if-eqz v2, :cond_7

    .line 120
    .line 121
    goto :goto_3

    .line 122
    :cond_7
    new-instance v0, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 123
    .line 124
    const-string v2, "Huffman table not filled"

    .line 125
    .line 126
    invoke-direct {v0, v2}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw v0

    .line 130
    :cond_8
    :goto_3
    :try_start_0
    iget-object v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 131
    .line 132
    invoke-virtual {v2, v0}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 133
    .line 134
    .line 135
    move-result v2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_3

    .line 136
    const/16 v3, 0x106

    .line 137
    .line 138
    const/16 v4, 0x102

    .line 139
    .line 140
    const/16 v5, 0x100

    .line 141
    .line 142
    const/4 v6, 0x1

    .line 143
    if-ge v2, v5, :cond_9

    .line 144
    .line 145
    goto :goto_4

    .line 146
    :cond_9
    if-lt v2, v4, :cond_a

    .line 147
    .line 148
    if-ge v2, v3, :cond_a

    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_a
    if-le v2, v3, :cond_b

    .line 152
    .line 153
    goto :goto_4

    .line 154
    :cond_b
    if-ne v2, v5, :cond_c

    .line 155
    .line 156
    goto :goto_5

    .line 157
    :cond_c
    :goto_4
    if-ge v2, v5, :cond_d

    .line 158
    .line 159
    add-int/lit8 v3, v8, 0x1

    .line 160
    .line 161
    int-to-byte v2, v2

    .line 162
    aput-byte v2, v7, v8

    .line 163
    .line 164
    move v8, v3

    .line 165
    move-wide v4, v15

    .line 166
    move/from16 v3, p1

    .line 167
    .line 168
    goto/16 :goto_0

    .line 169
    .line 170
    :cond_d
    const/16 v9, 0x8

    .line 171
    .line 172
    const/4 v10, 0x2

    .line 173
    if-ge v2, v3, :cond_14

    .line 174
    .line 175
    if-lt v2, v4, :cond_11

    .line 176
    .line 177
    if-eq v2, v4, :cond_e

    .line 178
    .line 179
    iget-object v3, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 180
    .line 181
    aget-wide v4, v3, v6

    .line 182
    .line 183
    aput-wide v15, v3, v6

    .line 184
    .line 185
    const/16 v6, 0x104

    .line 186
    .line 187
    if-lt v2, v6, :cond_f

    .line 188
    .line 189
    add-int/lit16 v2, v2, -0x102

    .line 190
    .line 191
    aget-wide v15, v3, v2

    .line 192
    .line 193
    aget-wide v17, v3, v10

    .line 194
    .line 195
    aput-wide v17, v3, v2

    .line 196
    .line 197
    aput-wide v4, v3, v10

    .line 198
    .line 199
    :cond_e
    move-wide v4, v15

    .line 200
    :cond_f
    :try_start_1
    iget-object v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 201
    .line 202
    invoke-virtual {v2, v0}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 203
    .line 204
    .line 205
    move-result v2
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 206
    if-lt v2, v9, :cond_10

    .line 207
    .line 208
    invoke-static {v0, v2}, Lbe/stef/rar5/decompress/Rar5Utils;->slotToLen(Lbe/stef/rar5/decompress/Rar5BitDecoder;I)I

    .line 209
    .line 210
    .line 211
    move-result v2

    .line 212
    :cond_10
    add-int/2addr v2, v10

    .line 213
    iput v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 214
    .line 215
    goto/16 :goto_a

    .line 216
    .line 217
    :catch_0
    move-exception v0

    .line 218
    new-instance v2, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 219
    .line 220
    const-string v3, "Length decoding error"

    .line 221
    .line 222
    invoke-direct {v2, v3, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 223
    .line 224
    .line 225
    throw v2

    .line 226
    :cond_11
    if-eq v2, v5, :cond_13

    .line 227
    .line 228
    iget v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 229
    .line 230
    if-nez v2, :cond_12

    .line 231
    .line 232
    move/from16 v3, p1

    .line 233
    .line 234
    move-wide v4, v15

    .line 235
    goto/16 :goto_0

    .line 236
    .line 237
    :cond_12
    move-wide v4, v15

    .line 238
    goto/16 :goto_a

    .line 239
    .line 240
    :cond_13
    :goto_5
    iget-object v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 241
    .line 242
    aput-wide v15, v2, p1

    .line 243
    .line 244
    iput v8, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 245
    .line 246
    iget-object v2, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 247
    .line 248
    iput-object v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bufRes:[B

    .line 249
    .line 250
    iget v2, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 251
    .line 252
    iput v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bufPosRes:I

    .line 253
    .line 254
    iget v0, v0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 255
    .line 256
    iput v0, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->bitPosRes:I

    .line 257
    .line 258
    return v6

    .line 259
    :cond_14
    iget-object v3, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 260
    .line 261
    const/4 v4, 0x3

    .line 262
    aget-wide v17, v3, v10

    .line 263
    .line 264
    aput-wide v17, v3, v4

    .line 265
    .line 266
    aget-wide v4, v3, v6

    .line 267
    .line 268
    aput-wide v4, v3, v10

    .line 269
    .line 270
    aput-wide v15, v3, v6

    .line 271
    .line 272
    add-int/lit16 v2, v2, -0x106

    .line 273
    .line 274
    if-lt v2, v9, :cond_15

    .line 275
    .line 276
    invoke-static {v0, v2}, Lbe/stef/rar5/decompress/Rar5Utils;->slotToLen(Lbe/stef/rar5/decompress/Rar5BitDecoder;I)I

    .line 277
    .line 278
    .line 279
    move-result v2

    .line 280
    :cond_15
    add-int/2addr v2, v10

    .line 281
    iput v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 282
    .line 283
    :try_start_2
    iget-object v3, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->distDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 284
    .line 285
    invoke-virtual {v3, v0}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 286
    .line 287
    .line 288
    move-result v3
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2

    .line 289
    int-to-long v3, v3

    .line 290
    const-wide/16 v15, 0x4

    .line 291
    .line 292
    cmp-long v5, v3, v15

    .line 293
    .line 294
    if-ltz v5, :cond_19

    .line 295
    .line 296
    long-to-int v3, v3

    .line 297
    add-int/lit8 v4, v3, -0x2

    .line 298
    .line 299
    shr-int/2addr v4, v6

    .line 300
    and-int/2addr v3, v6

    .line 301
    or-int/2addr v3, v10

    .line 302
    shl-int/2addr v3, v4

    .line 303
    int-to-long v5, v3

    .line 304
    const/4 v3, 0x4

    .line 305
    if-ge v4, v3, :cond_16

    .line 306
    .line 307
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getValueInHigh32bits()I

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    invoke-virtual {v0, v4, v3}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBitsBig25(II)I

    .line 312
    .line 313
    .line 314
    move-result v3

    .line 315
    int-to-long v3, v3

    .line 316
    add-long/2addr v3, v5

    .line 317
    goto :goto_9

    .line 318
    :cond_16
    iget-object v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenPlusTable:[B

    .line 319
    .line 320
    aget-byte v9, v9, v4

    .line 321
    .line 322
    and-int/lit16 v9, v9, 0xff

    .line 323
    .line 324
    add-int/2addr v2, v9

    .line 325
    iget-boolean v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUseAlignBits:Z

    .line 326
    .line 327
    if-eqz v9, :cond_17

    .line 328
    .line 329
    add-int/lit8 v9, v4, -0x4

    .line 330
    .line 331
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getValueInHigh32bits()I

    .line 332
    .line 333
    .line 334
    move-result v10

    .line 335
    invoke-virtual {v0, v9, v10}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBitsBig(II)I

    .line 336
    .line 337
    .line 338
    move-result v9

    .line 339
    :try_start_3
    iget-object v10, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->alignDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 340
    .line 341
    invoke-virtual {v10, v0}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 342
    .line 343
    .line 344
    move-result v10
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 345
    shl-int/lit8 v3, v9, 0x4

    .line 346
    .line 347
    move v9, v2

    .line 348
    int-to-long v2, v3

    .line 349
    add-long/2addr v5, v2

    .line 350
    int-to-long v2, v10

    .line 351
    :goto_6
    add-long/2addr v5, v2

    .line 352
    goto :goto_7

    .line 353
    :catch_1
    move-exception v0

    .line 354
    new-instance v2, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 355
    .line 356
    const-string v3, "Align bits decoding error"

    .line 357
    .line 358
    invoke-direct {v2, v3, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 359
    .line 360
    .line 361
    throw v2

    .line 362
    :cond_17
    move v9, v2

    .line 363
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getValueInHigh32bits()I

    .line 364
    .line 365
    .line 366
    move-result v2

    .line 367
    invoke-virtual {v0, v4, v2}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBitsBig(II)I

    .line 368
    .line 369
    .line 370
    move-result v2

    .line 371
    int-to-long v2, v2

    .line 372
    goto :goto_6

    .line 373
    :goto_7
    const/16 v2, 0x1e

    .line 374
    .line 375
    if-lt v4, v2, :cond_18

    .line 376
    .line 377
    const-wide v3, 0xfffffffeL

    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    :goto_8
    move v2, v9

    .line 383
    goto :goto_9

    .line 384
    :cond_18
    move-wide v3, v5

    .line 385
    goto :goto_8

    .line 386
    :cond_19
    :goto_9
    const-wide/16 v5, 0x1

    .line 387
    .line 388
    add-long/2addr v3, v5

    .line 389
    move-wide v4, v3

    .line 390
    :goto_a
    iput v2, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 391
    .line 392
    add-int v11, v8, v2

    .line 393
    .line 394
    iget-wide v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictSizeForCheck:J

    .line 395
    .line 396
    cmp-long v3, v4, v9

    .line 397
    .line 398
    if-gtz v3, :cond_1d

    .line 399
    .line 400
    cmp-long v3, v4, v13

    .line 401
    .line 402
    if-lez v3, :cond_1c

    .line 403
    .line 404
    iget-wide v9, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 405
    .line 406
    const-wide/16 v15, 0x0

    .line 407
    .line 408
    cmp-long v3, v9, v15

    .line 409
    .line 410
    if-eqz v3, :cond_1b

    .line 411
    .line 412
    sub-long v9, v4, v13

    .line 413
    .line 414
    long-to-int v3, v9

    .line 415
    iget v6, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 416
    .line 417
    add-int/2addr v6, v8

    .line 418
    move v9, v6

    .line 419
    long-to-int v6, v4

    .line 420
    sub-int/2addr v9, v6

    .line 421
    if-ge v3, v2, :cond_1a

    .line 422
    .line 423
    invoke-static {v7, v9, v7, v8, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 424
    .line 425
    .line 426
    add-int/2addr v8, v3

    .line 427
    sub-int/2addr v2, v3

    .line 428
    add-int v11, v2, v8

    .line 429
    .line 430
    const/4 v10, 0x0

    .line 431
    move-object v9, v7

    .line 432
    invoke-static/range {v6 .. v11}, Lbe/stef/rar5/decompress/Rar5Utils;->copyMatch(I[BI[BII)V

    .line 433
    .line 434
    .line 435
    :goto_b
    move/from16 v3, p1

    .line 436
    .line 437
    move v8, v11

    .line 438
    goto/16 :goto_0

    .line 439
    .line 440
    :cond_1a
    :goto_c
    move v10, v9

    .line 441
    goto :goto_d

    .line 442
    :cond_1b
    new-instance v0, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 443
    .line 444
    const-string v2, "Invalid distance reference at start of archive"

    .line 445
    .line 446
    invoke-direct {v0, v2}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    throw v0

    .line 450
    :cond_1c
    long-to-int v2, v4

    .line 451
    sub-int v9, v8, v2

    .line 452
    .line 453
    goto :goto_c

    .line 454
    :goto_d
    long-to-int v6, v4

    .line 455
    move-object v9, v7

    .line 456
    invoke-static/range {v6 .. v11}, Lbe/stef/rar5/decompress/Rar5Utils;->copyMatch(I[BI[BII)V

    .line 457
    .line 458
    .line 459
    goto :goto_b

    .line 460
    :cond_1d
    new-instance v0, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 461
    .line 462
    new-instance v2, Ljava/lang/StringBuilder;

    .line 463
    .line 464
    const-string v3, "Invalid distance: "

    .line 465
    .line 466
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {v2, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 470
    .line 471
    .line 472
    const-string v3, " exceeds dictionary size: "

    .line 473
    .line 474
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 475
    .line 476
    .line 477
    iget-wide v3, v1, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictSizeForCheck:J

    .line 478
    .line 479
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 480
    .line 481
    .line 482
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    invoke-direct {v0, v2}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    throw v0

    .line 490
    :catch_2
    move-exception v0

    .line 491
    new-instance v2, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 492
    .line 493
    const-string v3, "Distance decoding error"

    .line 494
    .line 495
    invoke-direct {v2, v3, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 496
    .line 497
    .line 498
    throw v2

    .line 499
    :catch_3
    move-exception v0

    .line 500
    new-instance v2, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 501
    .line 502
    const-string v3, "Main symbol decoding error"

    .line 503
    .line 504
    invoke-direct {v2, v3, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 505
    .line 506
    .line 507
    throw v2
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
.end method

.method private readHuffmanTables(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V
    .locals 13

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainProgressBar:Ljavax/swing/JProgressBar;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSize()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressPack:J

    .line 10
    .line 11
    sub-long v2, v0, v2

    .line 12
    .line 13
    const-wide/32 v4, 0x1000000

    .line 14
    .line 15
    .line 16
    cmp-long v2, v2, v4

    .line 17
    .line 18
    if-gez v2, :cond_0

    .line 19
    .line 20
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 21
    .line 22
    iget-wide v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressUnpack:J

    .line 23
    .line 24
    sub-long/2addr v2, v4

    .line 25
    const-wide/32 v4, 0x4000000

    .line 26
    .line 27
    .line 28
    cmp-long v2, v2, v4

    .line 29
    .line 30
    if-ltz v2, :cond_1

    .line 31
    .line 32
    :cond_0
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressPack:J

    .line 33
    .line 34
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 35
    .line 36
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressUnpack:J

    .line 37
    .line 38
    :cond_1
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readByteInAligned()B

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    and-int/lit16 v1, v0, 0xff

    .line 46
    .line 47
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readByteInAligned()B

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    and-int/lit16 v2, v2, 0xff

    .line 52
    .line 53
    xor-int/2addr v2, v1

    .line 54
    const/4 v3, 0x3

    .line 55
    shr-int/2addr v1, v3

    .line 56
    and-int/2addr v1, v3

    .line 57
    if-ge v1, v3, :cond_23

    .line 58
    .line 59
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readByteInAligned()B

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    and-int/lit16 v3, v3, 0xff

    .line 64
    .line 65
    xor-int/2addr v2, v3

    .line 66
    const/16 v4, 0x10

    .line 67
    .line 68
    const/4 v5, 0x1

    .line 69
    if-eqz v1, :cond_2

    .line 70
    .line 71
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readByteInAligned()B

    .line 72
    .line 73
    .line 74
    move-result v6

    .line 75
    and-int/lit16 v6, v6, 0xff

    .line 76
    .line 77
    xor-int/2addr v2, v6

    .line 78
    shl-int/lit8 v6, v6, 0x8

    .line 79
    .line 80
    add-int/2addr v3, v6

    .line 81
    if-le v1, v5, :cond_2

    .line 82
    .line 83
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readByteInAligned()B

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    and-int/lit16 v1, v1, 0xff

    .line 88
    .line 89
    xor-int/2addr v2, v1

    .line 90
    shl-int/2addr v1, v4

    .line 91
    add-int/2addr v3, v1

    .line 92
    :cond_2
    const/16 v1, 0x5a

    .line 93
    .line 94
    if-ne v2, v1, :cond_22

    .line 95
    .line 96
    and-int/lit8 v1, v0, 0x7

    .line 97
    .line 98
    add-int/2addr v1, v5

    .line 99
    shr-int/lit8 v2, v1, 0x3

    .line 100
    .line 101
    add-int/2addr v3, v2

    .line 102
    const/4 v2, 0x0

    .line 103
    if-nez v3, :cond_3

    .line 104
    .line 105
    iput-boolean v5, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 106
    .line 107
    move v1, v2

    .line 108
    move v3, v5

    .line 109
    :cond_3
    add-int/lit8 v3, v3, -0x1

    .line 110
    .line 111
    and-int/lit8 v1, v1, 0x7

    .line 112
    .line 113
    iput v1, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 114
    .line 115
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSizeRound()J

    .line 116
    .line 117
    .line 118
    move-result-wide v6

    .line 119
    int-to-long v8, v3

    .line 120
    add-long/2addr v6, v8

    .line 121
    iput-wide v6, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 122
    .line 123
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->setCheckForBlock()V

    .line 124
    .line 125
    .line 126
    and-int/lit8 v6, v0, 0x40

    .line 127
    .line 128
    if-eqz v6, :cond_4

    .line 129
    .line 130
    move v6, v5

    .line 131
    goto :goto_0

    .line 132
    :cond_4
    move v6, v2

    .line 133
    :goto_0
    iput-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isLastBlock:Z

    .line 134
    .line 135
    and-int/lit16 v0, v0, 0x80

    .line 136
    .line 137
    if-nez v0, :cond_7

    .line 138
    .line 139
    iget-boolean p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 140
    .line 141
    if-nez p1, :cond_6

    .line 142
    .line 143
    add-int/2addr v3, v1

    .line 144
    if-nez v3, :cond_5

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :cond_5
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 148
    .line 149
    const-string v0, "Invalid empty block"

    .line 150
    .line 151
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p1

    .line 155
    :cond_6
    :goto_1
    return-void

    .line 156
    :cond_7
    iput-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 157
    .line 158
    new-instance v0, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 159
    .line 160
    const/4 v1, 0x6

    .line 161
    const/16 v3, 0xf

    .line 162
    .line 163
    const/16 v6, 0x14

    .line 164
    .line 165
    invoke-direct {v0, v3, v6, v1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;-><init>(III)V

    .line 166
    .line 167
    .line 168
    const/16 v1, 0x1be

    .line 169
    .line 170
    new-array v7, v1, [B

    .line 171
    .line 172
    new-array v8, v6, [B

    .line 173
    .line 174
    move v9, v2

    .line 175
    :cond_8
    iget v10, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 176
    .line 177
    iget v11, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 178
    .line 179
    if-lt v10, v11, :cond_a

    .line 180
    .line 181
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare()V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->isBlockOverRead()Z

    .line 185
    .line 186
    .line 187
    move-result v10

    .line 188
    if-nez v10, :cond_9

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_9
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 192
    .line 193
    const-string v0, "Block overread while reading level table"

    .line 194
    .line 195
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    throw p1

    .line 199
    :cond_a
    :goto_2
    const/4 v10, 0x4

    .line 200
    invoke-virtual {p1, v10}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBits9Fix(I)I

    .line 201
    .line 202
    .line 203
    move-result v11

    .line 204
    if-ne v11, v3, :cond_c

    .line 205
    .line 206
    invoke-virtual {p1, v10}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBits9Fix(I)I

    .line 207
    .line 208
    .line 209
    move-result v12

    .line 210
    if-eqz v12, :cond_c

    .line 211
    .line 212
    add-int/lit8 v12, v12, 0x2

    .line 213
    .line 214
    add-int/2addr v12, v9

    .line 215
    if-le v12, v6, :cond_b

    .line 216
    .line 217
    move v12, v6

    .line 218
    :cond_b
    :goto_3
    if-ge v9, v12, :cond_d

    .line 219
    .line 220
    add-int/lit8 v11, v9, 0x1

    .line 221
    .line 222
    aput-byte v2, v8, v9

    .line 223
    .line 224
    move v9, v11

    .line 225
    goto :goto_3

    .line 226
    :cond_c
    add-int/lit8 v12, v9, 0x1

    .line 227
    .line 228
    int-to-byte v11, v11

    .line 229
    aput-byte v11, v8, v9

    .line 230
    .line 231
    move v9, v12

    .line 232
    :cond_d
    if-lt v9, v6, :cond_8

    .line 233
    .line 234
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->isBlockOverRead()Z

    .line 235
    .line 236
    .line 237
    move-result v3

    .line 238
    if-nez v3, :cond_21

    .line 239
    .line 240
    const/4 v3, 0x2

    .line 241
    invoke-virtual {v0, v8, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BI)Z

    .line 242
    .line 243
    .line 244
    move-result v6

    .line 245
    if-eqz v6, :cond_20

    .line 246
    .line 247
    iget-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isV7:Z

    .line 248
    .line 249
    if-eqz v6, :cond_e

    .line 250
    .line 251
    goto :goto_4

    .line 252
    :cond_e
    const/16 v1, 0x1ae

    .line 253
    .line 254
    :goto_4
    move v6, v2

    .line 255
    :cond_f
    iget v8, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 256
    .line 257
    iget v9, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 258
    .line 259
    if-lt v8, v9, :cond_11

    .line 260
    .line 261
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare()V

    .line 262
    .line 263
    .line 264
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->isBlockOverRead()Z

    .line 265
    .line 266
    .line 267
    move-result v8

    .line 268
    if-nez v8, :cond_10

    .line 269
    .line 270
    goto :goto_5

    .line 271
    :cond_10
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 272
    .line 273
    const-string v0, "Block overread while reading main table"

    .line 274
    .line 275
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw p1

    .line 279
    :cond_11
    :goto_5
    invoke-virtual {v0, p1}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->decode(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 280
    .line 281
    .line 282
    move-result v8

    .line 283
    if-ge v8, v4, :cond_12

    .line 284
    .line 285
    add-int/lit8 v9, v6, 0x1

    .line 286
    .line 287
    int-to-byte v8, v8

    .line 288
    aput-byte v8, v7, v6

    .line 289
    .line 290
    move v6, v9

    .line 291
    goto :goto_7

    .line 292
    :cond_12
    add-int/lit8 v9, v8, -0x10

    .line 293
    .line 294
    and-int/2addr v9, v5

    .line 295
    mul-int/2addr v9, v10

    .line 296
    add-int/lit8 v11, v9, 0x3

    .line 297
    .line 298
    invoke-virtual {p1, v11}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBits9(I)I

    .line 299
    .line 300
    .line 301
    move-result v12

    .line 302
    add-int/2addr v12, v11

    .line 303
    add-int/2addr v12, v9

    .line 304
    add-int/2addr v12, v6

    .line 305
    if-le v12, v1, :cond_13

    .line 306
    .line 307
    move v12, v1

    .line 308
    :cond_13
    const/16 v9, 0x12

    .line 309
    .line 310
    if-ge v8, v9, :cond_15

    .line 311
    .line 312
    if-eqz v6, :cond_14

    .line 313
    .line 314
    add-int/lit8 v8, v6, -0x1

    .line 315
    .line 316
    aget-byte v8, v7, v8

    .line 317
    .line 318
    and-int/lit16 v8, v8, 0xff

    .line 319
    .line 320
    goto :goto_6

    .line 321
    :cond_14
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 322
    .line 323
    const-string v0, "Invalid repeat symbol at table start"

    .line 324
    .line 325
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    throw p1

    .line 329
    :cond_15
    move v8, v2

    .line 330
    :goto_6
    if-ge v6, v12, :cond_16

    .line 331
    .line 332
    add-int/lit8 v9, v6, 0x1

    .line 333
    .line 334
    int-to-byte v11, v8

    .line 335
    aput-byte v11, v7, v6

    .line 336
    .line 337
    move v6, v9

    .line 338
    goto :goto_6

    .line 339
    :cond_16
    :goto_7
    if-lt v6, v1, :cond_f

    .line 340
    .line 341
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->isBlockOverRead()Z

    .line 342
    .line 343
    .line 344
    move-result v0

    .line 345
    if-nez v0, :cond_1f

    .line 346
    .line 347
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->inputEofError()Z

    .line 348
    .line 349
    .line 350
    move-result p1

    .line 351
    if-nez p1, :cond_1e

    .line 352
    .line 353
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 354
    .line 355
    invoke-virtual {p1, v7, v2, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BII)Z

    .line 356
    .line 357
    .line 358
    move-result p1

    .line 359
    if-eqz p1, :cond_1d

    .line 360
    .line 361
    iget-boolean p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isV7:Z

    .line 362
    .line 363
    const/16 v0, 0x182

    .line 364
    .line 365
    if-nez p1, :cond_17

    .line 366
    .line 367
    const/16 p1, 0x3c

    .line 368
    .line 369
    const/16 v1, 0x172

    .line 370
    .line 371
    invoke-static {v7, v1, v7, v0, p1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 372
    .line 373
    .line 374
    invoke-static {v7, v1, v0, v2}, Ljava/util/Arrays;->fill([BIIB)V

    .line 375
    .line 376
    .line 377
    :cond_17
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->distDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 378
    .line 379
    const/16 v1, 0x132

    .line 380
    .line 381
    invoke-virtual {p1, v7, v1, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BII)Z

    .line 382
    .line 383
    .line 384
    move-result p1

    .line 385
    if-eqz p1, :cond_1c

    .line 386
    .line 387
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lenDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 388
    .line 389
    const/16 v1, 0x192

    .line 390
    .line 391
    invoke-virtual {p1, v7, v1, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BII)Z

    .line 392
    .line 393
    .line 394
    move-result p1

    .line 395
    if-eqz p1, :cond_1b

    .line 396
    .line 397
    iput-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUseAlignBits:Z

    .line 398
    .line 399
    :goto_8
    if-ge v2, v4, :cond_1a

    .line 400
    .line 401
    add-int/lit16 p1, v2, 0x182

    .line 402
    .line 403
    aget-byte p1, v7, p1

    .line 404
    .line 405
    if-eq p1, v10, :cond_19

    .line 406
    .line 407
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->alignDecoder:Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;

    .line 408
    .line 409
    invoke-virtual {p1, v7, v0, v3}, Lbe/stef/rar5/decompress/Rar5HuffmanDecoder;->build([BII)Z

    .line 410
    .line 411
    .line 412
    move-result p1

    .line 413
    if-eqz p1, :cond_18

    .line 414
    .line 415
    iput-boolean v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUseAlignBits:Z

    .line 416
    .line 417
    goto :goto_9

    .line 418
    :cond_18
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 419
    .line 420
    const-string v0, "Failed to build align Huffman decoder"

    .line 421
    .line 422
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    throw p1

    .line 426
    :cond_19
    add-int/lit8 v2, v2, 0x1

    .line 427
    .line 428
    goto :goto_8

    .line 429
    :cond_1a
    :goto_9
    iput-boolean v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 430
    .line 431
    return-void

    .line 432
    :cond_1b
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 433
    .line 434
    const-string v0, "Failed to build length Huffman decoder"

    .line 435
    .line 436
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    throw p1

    .line 440
    :cond_1c
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 441
    .line 442
    const-string v0, "Failed to build distance Huffman decoder"

    .line 443
    .line 444
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 445
    .line 446
    .line 447
    throw p1

    .line 448
    :cond_1d
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 449
    .line 450
    const-string v0, "Failed to build main Huffman decoder"

    .line 451
    .line 452
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 453
    .line 454
    .line 455
    throw p1

    .line 456
    :cond_1e
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 457
    .line 458
    const-string v0, "Unexpected end of input while reading tables"

    .line 459
    .line 460
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 461
    .line 462
    .line 463
    throw p1

    .line 464
    :cond_1f
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 465
    .line 466
    const-string v0, "Block overread after main table"

    .line 467
    .line 468
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw p1

    .line 472
    :cond_20
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 473
    .line 474
    const-string v0, "Failed to build level Huffman decoder"

    .line 475
    .line 476
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    throw p1

    .line 480
    :cond_21
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 481
    .line 482
    const-string v0, "Block overread after level table"

    .line 483
    .line 484
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 485
    .line 486
    .line 487
    throw p1

    .line 488
    :cond_22
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 489
    .line 490
    const-string v0, "Block header checksum mismatch"

    .line 491
    .line 492
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    throw p1

    .line 496
    :cond_23
    new-instance p1, Lbe/stef/rar/exceptions/RarCorruptedDataException;

    .line 497
    .line 498
    const-string v0, "Invalid block header flags"

    .line 499
    .line 500
    invoke-direct {p1, v0}, Lbe/stef/rar/exceptions/RarCorruptedDataException;-><init>(Ljava/lang/String;)V

    .line 501
    .line 502
    .line 503
    throw p1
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
.end method

.method private registerFilter(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->removeUnusedFilters()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    const/16 v2, 0x2000

    .line 8
    .line 9
    if-lt v0, v2, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeBufferedData()V

    .line 12
    .line 13
    .line 14
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->removeUnusedFilters()V

    .line 15
    .line 16
    .line 17
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 18
    .line 19
    if-lt v0, v2, :cond_0

    .line 20
    .line 21
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 22
    .line 23
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->initFilters()V

    .line 24
    .line 25
    .line 26
    :cond_0
    invoke-virtual {p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare()V

    .line 27
    .line 28
    .line 29
    new-instance v0, Lbe/stef/rar5/decompress/Rar5Filter;

    .line 30
    .line 31
    invoke-direct {v0}, Lbe/stef/rar5/decompress/Rar5Filter;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-static {p1}, Lbe/stef/rar5/decompress/Rar5Utils;->readUInt32(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    int-to-long v3, v3

    .line 39
    iput-wide v3, v0, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 40
    .line 41
    invoke-static {p1}, Lbe/stef/rar5/decompress/Rar5Utils;->readUInt32(Lbe/stef/rar5/decompress/Rar5BitDecoder;)I

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    iput v3, v0, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 46
    .line 47
    const/high16 v4, 0x400000

    .line 48
    .line 49
    const/4 v5, 0x0

    .line 50
    if-le v3, v4, :cond_1

    .line 51
    .line 52
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 53
    .line 54
    iput v5, v0, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 55
    .line 56
    :cond_1
    const/4 v3, 0x3

    .line 57
    invoke-virtual {p1, v3}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBits9Fix(I)I

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    iput v3, v0, Lbe/stef/rar5/decompress/Rar5Filter;->type:I

    .line 62
    .line 63
    iput v5, v0, Lbe/stef/rar5/decompress/Rar5Filter;->channels:I

    .line 64
    .line 65
    if-nez v3, :cond_2

    .line 66
    .line 67
    const/4 v3, 0x5

    .line 68
    invoke-virtual {p1, v3}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->readBits9Fix(I)I

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    add-int/2addr p1, v1

    .line 73
    iput p1, v0, Lbe/stef/rar5/decompress/Rar5Filter;->channels:I

    .line 74
    .line 75
    :cond_2
    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 76
    .line 77
    iget p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 78
    .line 79
    int-to-long v5, p1

    .line 80
    add-long/2addr v3, v5

    .line 81
    iget-wide v5, v0, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 82
    .line 83
    add-long/2addr v3, v5

    .line 84
    iput-wide v3, v0, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 85
    .line 86
    iget-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterEnd:J

    .line 87
    .line 88
    cmp-long p1, v3, v5

    .line 89
    .line 90
    if-gez p1, :cond_3

    .line 91
    .line 92
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 93
    .line 94
    return-void

    .line 95
    :cond_3
    iget p1, v0, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 96
    .line 97
    int-to-long v5, p1

    .line 98
    add-long/2addr v3, v5

    .line 99
    iput-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterEnd:J

    .line 100
    .line 101
    if-eqz p1, :cond_5

    .line 102
    .line 103
    iget-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 104
    .line 105
    if-nez p1, :cond_4

    .line 106
    .line 107
    new-array p1, v2, [Lbe/stef/rar5/decompress/Rar5Filter;

    .line 108
    .line 109
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 110
    .line 111
    :cond_4
    iget p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 112
    .line 113
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 114
    .line 115
    array-length v2, v1

    .line 116
    if-ge p1, v2, :cond_5

    .line 117
    .line 118
    add-int/lit8 v2, p1, 0x1

    .line 119
    .line 120
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 121
    .line 122
    aput-object v0, v1, p1

    .line 123
    .line 124
    :cond_5
    return-void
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

.method private removeUnusedFilters()V
    .locals 4

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbUnusedFilters:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 6
    .line 7
    sub-int/2addr v1, v0

    .line 8
    const/4 v2, 0x0

    .line 9
    if-lez v1, :cond_0

    .line 10
    .line 11
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 12
    .line 13
    invoke-static {v3, v0, v3, v2, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 17
    .line 18
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbUnusedFilters:I

    .line 19
    .line 20
    :cond_1
    return-void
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

.method private writeBufferedData()V
    .locals 12

    .line 1
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->removeUnusedFilters()V

    .line 2
    .line 3
    .line 4
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 5
    .line 6
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 7
    .line 8
    int-to-long v3, v2

    .line 9
    add-long/2addr v0, v3

    .line 10
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    if-le v2, v3, :cond_0

    .line 14
    .line 15
    sub-int/2addr v2, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v2, v4

    .line 18
    :goto_0
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 19
    .line 20
    const-wide/16 v5, 0x0

    .line 21
    .line 22
    if-ge v4, v3, :cond_6

    .line 23
    .line 24
    iget-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 25
    .line 26
    sub-long v9, v0, v7

    .line 27
    .line 28
    cmp-long v3, v9, v5

    .line 29
    .line 30
    if-nez v3, :cond_1

    .line 31
    .line 32
    goto :goto_2

    .line 33
    :cond_1
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 34
    .line 35
    aget-object v3, v3, v4

    .line 36
    .line 37
    iget-wide v5, v3, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 38
    .line 39
    cmp-long v11, v5, v7

    .line 40
    .line 41
    if-lez v11, :cond_2

    .line 42
    .line 43
    sub-long/2addr v5, v7

    .line 44
    invoke-static {v9, v10, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 45
    .line 46
    .line 47
    move-result-wide v5

    .line 48
    long-to-int v3, v5

    .line 49
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 50
    .line 51
    long-to-int v6, v9

    .line 52
    sub-int/2addr v5, v6

    .line 53
    iget-object v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 54
    .line 55
    invoke-direct {p0, v6, v5, v3}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeToOutput([BII)V

    .line 56
    .line 57
    .line 58
    iget-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 59
    .line 60
    int-to-long v7, v3

    .line 61
    add-long/2addr v5, v7

    .line 62
    iput-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    iget v11, v3, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 66
    .line 67
    sub-long/2addr v7, v5

    .line 68
    long-to-int v5, v7

    .line 69
    if-nez v5, :cond_4

    .line 70
    .line 71
    iget-object v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 72
    .line 73
    add-int/lit8 v7, v11, 0x40

    .line 74
    .line 75
    const v8, 0x400040

    .line 76
    .line 77
    .line 78
    invoke-virtual {v6, v7, v8}, Lbe/stef/rar/util/ByteBuffer;->allocAtLeastMax(II)Z

    .line 79
    .line 80
    .line 81
    iget-object v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 82
    .line 83
    invoke-virtual {v6}, Lbe/stef/rar/util/ByteBuffer;->isAllocated()Z

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    if-eqz v6, :cond_3

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_3
    new-instance v0, Ljava/lang/OutOfMemoryError;

    .line 91
    .line 92
    const-string v1, "Failed to allocate filter source buffer"

    .line 93
    .line 94
    invoke-direct {v0, v1}, Ljava/lang/OutOfMemoryError;-><init>(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    throw v0

    .line 98
    :cond_4
    :goto_1
    sub-int v6, v11, v5

    .line 99
    .line 100
    int-to-long v6, v6

    .line 101
    invoke-static {v9, v10, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 102
    .line 103
    .line 104
    move-result-wide v6

    .line 105
    long-to-int v6, v6

    .line 106
    iget-object v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 107
    .line 108
    invoke-virtual {v7}, Lbe/stef/rar/util/ByteBuffer;->getBuffer()[B

    .line 109
    .line 110
    .line 111
    move-result-object v7

    .line 112
    iget v8, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 113
    .line 114
    long-to-int v9, v9

    .line 115
    sub-int/2addr v8, v9

    .line 116
    iget-object v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 117
    .line 118
    invoke-static {v9, v8, v7, v5, v6}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 119
    .line 120
    .line 121
    iget-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 122
    .line 123
    int-to-long v9, v6

    .line 124
    add-long/2addr v7, v9

    .line 125
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 126
    .line 127
    add-int/2addr v5, v6

    .line 128
    if-eq v5, v11, :cond_5

    .line 129
    .line 130
    goto :goto_3

    .line 131
    :cond_5
    add-int/lit8 v4, v4, 0x1

    .line 132
    .line 133
    iput v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbUnusedFilters:I

    .line 134
    .line 135
    invoke-direct {p0, v3}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->applyFilter(Lbe/stef/rar5/decompress/Rar5Filter;)V

    .line 136
    .line 137
    .line 138
    goto :goto_0

    .line 139
    :cond_6
    :goto_2
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->removeUnusedFilters()V

    .line 140
    .line 141
    .line 142
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->nbFilters:I

    .line 143
    .line 144
    if-lez v3, :cond_7

    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_7
    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 148
    .line 149
    iget v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 150
    .line 151
    int-to-long v7, v7

    .line 152
    add-long/2addr v3, v7

    .line 153
    invoke-static {v3, v4, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 154
    .line 155
    .line 156
    move-result-wide v3

    .line 157
    iget-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 158
    .line 159
    sub-long/2addr v3, v7

    .line 160
    cmp-long v5, v3, v5

    .line 161
    .line 162
    if-lez v5, :cond_8

    .line 163
    .line 164
    iget-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 165
    .line 166
    sub-long/2addr v7, v5

    .line 167
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 168
    .line 169
    int-to-long v9, v5

    .line 170
    rem-long/2addr v7, v9

    .line 171
    int-to-long v9, v5

    .line 172
    add-long/2addr v7, v9

    .line 173
    int-to-long v5, v5

    .line 174
    rem-long/2addr v7, v5

    .line 175
    long-to-int v5, v7

    .line 176
    iget-object v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 177
    .line 178
    long-to-int v7, v3

    .line 179
    invoke-direct {p0, v6, v5, v7}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeToOutput([BII)V

    .line 180
    .line 181
    .line 182
    iget-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 183
    .line 184
    add-long/2addr v5, v3

    .line 185
    iput-wide v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 186
    .line 187
    :cond_8
    if-lez v2, :cond_9

    .line 188
    .line 189
    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 190
    .line 191
    cmp-long v0, v3, v0

    .line 192
    .line 193
    if-gez v0, :cond_9

    .line 194
    .line 195
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 196
    .line 197
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 198
    .line 199
    invoke-direct {p0, v0, v1, v2}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writeToOutput([BII)V

    .line 200
    .line 201
    .line 202
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 203
    .line 204
    int-to-long v2, v2

    .line 205
    add-long/2addr v0, v2

    .line 206
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzWritten:J

    .line 207
    .line 208
    :cond_9
    :goto_3
    return-void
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

.method private writeToOutput([BI)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    if-eqz v0, :cond_0

    iget-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    cmp-long v1, v1, v3

    if-gez v1, :cond_2

    :cond_0
    if-eqz v0, :cond_1

    .line 2
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    sub-long/2addr v0, v2

    int-to-long v2, p2

    cmp-long v2, v2, v0

    if-lez v2, :cond_1

    long-to-int v0, v0

    goto :goto_0

    :cond_1
    move v0, p2

    .line 3
    :goto_0
    :try_start_0
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->outputStream:Ljava/io/OutputStream;

    const/4 v2, 0x0

    invoke-virtual {v1, p1, v2, v0}, Ljava/io/OutputStream;->write([BII)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    :cond_2
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    int-to-long p1, p2

    add-long/2addr v0, p1

    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    return-void

    :catch_0
    move-exception p1

    const/4 p2, 0x1

    .line 5
    iput-boolean p2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isWriteError:Z

    .line 6
    throw p1
.end method

.method private writeToOutput([BII)V
    .locals 5

    .line 7
    iget-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    if-eqz v0, :cond_0

    iget-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    cmp-long v1, v1, v3

    if-gez v1, :cond_2

    :cond_0
    if-eqz v0, :cond_1

    .line 8
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    sub-long/2addr v0, v2

    int-to-long v2, p3

    cmp-long v2, v2, v0

    if-lez v2, :cond_1

    long-to-int v0, v0

    goto :goto_0

    :cond_1
    move v0, p3

    .line 9
    :goto_0
    :try_start_0
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->outputStream:Ljava/io/OutputStream;

    invoke-virtual {v1, p1, p2, v0}, Ljava/io/OutputStream;->write([BII)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    :cond_2
    iget-wide p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    int-to-long v0, p3

    add-long/2addr p1, v0

    iput-wide p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    return-void

    :catch_0
    move-exception p1

    const/4 p2, 0x1

    .line 11
    iput-boolean p2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isWriteError:Z

    .line 12
    throw p1
.end method


# virtual methods
.method public decode(Ljava/io/InputStream;Ljava/io/OutputStream;Ljava/lang/Long;Ljava/lang/Long;Ljavax/swing/JProgressBar;)V
    .locals 14

    .line 1
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 2
    .line 3
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 4
    .line 5
    int-to-long v3, v2

    .line 6
    add-long/2addr v3, v0

    .line 7
    iget-object v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 8
    .line 9
    const/4 v6, 0x1

    .line 10
    const-wide/16 v7, 0x0

    .line 11
    .line 12
    const/4 v9, 0x0

    .line 13
    if-eqz v5, :cond_4

    .line 14
    .line 15
    iget-boolean v10, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isSolid:Z

    .line 16
    .line 17
    if-eqz v10, :cond_4

    .line 18
    .line 19
    iget-boolean v10, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->wasInitialized:Z

    .line 20
    .line 21
    if-eqz v10, :cond_4

    .line 22
    .line 23
    iget-wide v10, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 24
    .line 25
    cmp-long v12, v3, v10

    .line 26
    .line 27
    if-gez v12, :cond_0

    .line 28
    .line 29
    const-wide/32 v12, 0x100000

    .line 30
    .line 31
    .line 32
    add-long/2addr v12, v3

    .line 33
    cmp-long v10, v12, v10

    .line 34
    .line 35
    if-gez v10, :cond_0

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget v10, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 39
    .line 40
    if-lt v2, v10, :cond_1

    .line 41
    .line 42
    sub-int/2addr v2, v10

    .line 43
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 44
    .line 45
    int-to-long v11, v10

    .line 46
    add-long/2addr v0, v11

    .line 47
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 48
    .line 49
    invoke-static {v5, v10, v5, v9, v2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 50
    .line 51
    .line 52
    :cond_1
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 53
    .line 54
    cmp-long v2, v3, v0

    .line 55
    .line 56
    if-gez v2, :cond_5

    .line 57
    .line 58
    sub-long/2addr v0, v3

    .line 59
    int-to-long v2, v10

    .line 60
    cmp-long v4, v0, v2

    .line 61
    .line 62
    if-ltz v4, :cond_2

    .line 63
    .line 64
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 65
    .line 66
    invoke-static {v0, v9, v10, v9}, Ljava/util/Arrays;->fill([BIIB)V

    .line 67
    .line 68
    .line 69
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 70
    .line 71
    iput v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_2
    iget v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 75
    .line 76
    sub-int/2addr v10, v4

    .line 77
    int-to-long v11, v10

    .line 78
    cmp-long v5, v11, v0

    .line 79
    .line 80
    if-gtz v5, :cond_3

    .line 81
    .line 82
    sub-long/2addr v0, v11

    .line 83
    iget-object v5, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 84
    .line 85
    add-int/2addr v10, v4

    .line 86
    invoke-static {v5, v4, v10, v9}, Ljava/util/Arrays;->fill([BIIB)V

    .line 87
    .line 88
    .line 89
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 90
    .line 91
    iput v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 92
    .line 93
    :cond_3
    iget-object v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 94
    .line 95
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 96
    .line 97
    long-to-int v0, v0

    .line 98
    add-int v1, v3, v0

    .line 99
    .line 100
    invoke-static {v2, v3, v1, v9}, Ljava/util/Arrays;->fill([BIIB)V

    .line 101
    .line 102
    .line 103
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 104
    .line 105
    add-int/2addr v1, v0

    .line 106
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_4
    :goto_0
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 110
    .line 111
    iput v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 112
    .line 113
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 114
    .line 115
    const-wide v1, 0xffffffffL

    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    invoke-static {v0, v1, v2}, Ljava/util/Arrays;->fill([JJ)V

    .line 121
    .line 122
    .line 123
    iput v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 124
    .line 125
    iput-boolean v9, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 126
    .line 127
    iput-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->wasInitialized:Z

    .line 128
    .line 129
    :cond_5
    :goto_1
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 130
    .line 131
    const-wide v2, 0x10000000000L

    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    cmp-long v0, v0, v2

    .line 137
    .line 138
    if-ltz v0, :cond_6

    .line 139
    .line 140
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 141
    .line 142
    :cond_6
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 143
    .line 144
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 145
    .line 146
    int-to-long v2, v2

    .line 147
    add-long/2addr v0, v2

    .line 148
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 149
    .line 150
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictionarySize:J

    .line 151
    .line 152
    const-wide/32 v2, 0x40000

    .line 153
    .line 154
    .line 155
    cmp-long v4, v0, v2

    .line 156
    .line 157
    if-gez v4, :cond_7

    .line 158
    .line 159
    move-wide v0, v2

    .line 160
    :cond_7
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 161
    .line 162
    if-eqz p4, :cond_8

    .line 163
    .line 164
    goto :goto_2

    .line 165
    :cond_8
    move v6, v9

    .line 166
    :goto_2
    iput-boolean v6, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnpackedSizeDefined:Z

    .line 167
    .line 168
    if-eqz v6, :cond_9

    .line 169
    .line 170
    invoke-virtual/range {p4 .. p4}, Ljava/lang/Long;->longValue()J

    .line 171
    .line 172
    .line 173
    move-result-wide v2

    .line 174
    iput-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 175
    .line 176
    :cond_9
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->unpackedSize:J

    .line 177
    .line 178
    cmp-long v4, v2, v7

    .line 179
    .line 180
    if-ltz v4, :cond_a

    .line 181
    .line 182
    iget-wide v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 183
    .line 184
    add-long/2addr v4, v2

    .line 185
    iput-wide v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 186
    .line 187
    goto :goto_3

    .line 188
    :cond_a
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 189
    .line 190
    :goto_3
    iget-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isSolid:Z

    .line 191
    .line 192
    if-eqz v2, :cond_c

    .line 193
    .line 194
    iget-object v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 195
    .line 196
    if-eqz v2, :cond_c

    .line 197
    .line 198
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictSizeForCheck:J

    .line 199
    .line 200
    cmp-long v0, v0, v2

    .line 201
    .line 202
    if-gtz v0, :cond_b

    .line 203
    .line 204
    goto :goto_4

    .line 205
    :cond_b
    new-instance p1, Ljava/lang/OutOfMemoryError;

    .line 206
    .line 207
    const-string v0, "Solid archive requires larger dictionary than allocated"

    .line 208
    .line 209
    invoke-direct {p1, v0}, Ljava/lang/OutOfMemoryError;-><init>(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    throw p1

    .line 213
    :cond_c
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictSizeForCheck:J

    .line 214
    .line 215
    long-to-int v0, v0

    .line 216
    const v1, 0x40080

    .line 217
    .line 218
    .line 219
    add-int/2addr v1, v0

    .line 220
    const/high16 v2, -0x40000

    .line 221
    .line 222
    and-int/2addr v1, v2

    .line 223
    if-lt v1, v0, :cond_12

    .line 224
    .line 225
    add-int/lit16 v2, v1, 0x1044

    .line 226
    .line 227
    if-lt v2, v1, :cond_11

    .line 228
    .line 229
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 230
    .line 231
    if-eqz v1, :cond_d

    .line 232
    .line 233
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSizeAllocated:I

    .line 234
    .line 235
    if-le v2, v1, :cond_e

    .line 236
    .line 237
    :cond_d
    new-array v1, v2, [B

    .line 238
    .line 239
    iput-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 240
    .line 241
    invoke-static {v1, v9}, Ljava/util/Arrays;->fill([BB)V

    .line 242
    .line 243
    .line 244
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSizeAllocated:I

    .line 245
    .line 246
    :cond_e
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSize:I

    .line 247
    .line 248
    :goto_4
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputBuf:[B

    .line 249
    .line 250
    if-nez v0, :cond_f

    .line 251
    .line 252
    const v0, 0x100010

    .line 253
    .line 254
    .line 255
    new-array v0, v0, [B

    .line 256
    .line 257
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputBuf:[B

    .line 258
    .line 259
    :cond_f
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputStream:Ljava/io/InputStream;

    .line 260
    .line 261
    move-object/from16 p1, p2

    .line 262
    .line 263
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->outputStream:Ljava/io/OutputStream;

    .line 264
    .line 265
    move-object/from16 p1, p5

    .line 266
    .line 267
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->mainProgressBar:Ljavax/swing/JProgressBar;

    .line 268
    .line 269
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressPack:J

    .line 270
    .line 271
    iput-wide v7, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->progressUnpack:J

    .line 272
    .line 273
    invoke-direct {p0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->processFile()V

    .line 274
    .line 275
    .line 276
    iget-boolean p1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isUnsupportedFilter:Z

    .line 277
    .line 278
    if-nez p1, :cond_10

    .line 279
    .line 280
    return-void

    .line 281
    :cond_10
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 282
    .line 283
    const-string v0, "Unsupported RAR5 filter type"

    .line 284
    .line 285
    invoke-direct {p1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    throw p1

    .line 289
    :cond_11
    new-instance p1, Ljava/lang/OutOfMemoryError;

    .line 290
    .line 291
    const-string v0, "Allocation size overflow"

    .line 292
    .line 293
    invoke-direct {p1, v0}, Ljava/lang/OutOfMemoryError;-><init>(Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    throw p1

    .line 297
    :cond_12
    new-instance p1, Ljava/lang/OutOfMemoryError;

    .line 298
    .line 299
    const-string v0, "Window size overflow"

    .line 300
    .line 301
    invoke-direct {p1, v0}, Ljava/lang/OutOfMemoryError;-><init>(Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    throw p1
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
.end method

.method public releaseResources()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->window:[B

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowSizeAllocated:I

    .line 6
    .line 7
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->inputBuf:[B

    .line 8
    .line 9
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filters:[Lbe/stef/rar5/decompress/Rar5Filter;

    .line 10
    .line 11
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterSourceBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 12
    .line 13
    invoke-virtual {v0}, Lbe/stef/rar/util/ByteBuffer;->free()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->filterDestBuffer:Lbe/stef/rar/util/ByteBuffer;

    .line 17
    .line 18
    invoke-virtual {v0}, Lbe/stef/rar/util/ByteBuffer;->free()V

    .line 19
    .line 20
    .line 21
    return-void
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
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->windowPos:I

    .line 3
    .line 4
    const-wide/16 v1, 0x0

    .line 5
    .line 6
    iput-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzSize:J

    .line 7
    .line 8
    iput-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lzEnd:J

    .line 9
    .line 10
    iput-wide v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->writtenFileSize:J

    .line 11
    .line 12
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->repDistances:[J

    .line 13
    .line 14
    const-wide v2, 0xffffffffL

    .line 15
    .line 16
    .line 17
    .line 18
    .line 19
    invoke-static {v1, v2, v3}, Ljava/util/Arrays;->fill([JJ)V

    .line 20
    .line 21
    .line 22
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->lastLen:I

    .line 23
    .line 24
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isTableWasFilled:Z

    .line 25
    .line 26
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->wasInitialized:Z

    .line 27
    .line 28
    return-void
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

.method public setDecoderProperties([B)V
    .locals 7

    .line 1
    if-eqz p1, :cond_3

    .line 2
    .line 3
    array-length v0, p1

    .line 4
    const/4 v1, 0x2

    .line 5
    if-ne v0, v1, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    aget-byte v2, p1, v0

    .line 9
    .line 10
    and-int/lit16 v2, v2, 0xff

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    aget-byte p1, p1, v3

    .line 14
    .line 15
    and-int/lit16 v4, p1, 0xff

    .line 16
    .line 17
    shr-int/lit8 v4, v4, 0x3

    .line 18
    .line 19
    add-int/lit8 v5, v4, 0x1f

    .line 20
    .line 21
    shr-int/lit8 v5, v5, 0x5

    .line 22
    .line 23
    add-int/2addr v5, v2

    .line 24
    const/16 v6, 0xe

    .line 25
    .line 26
    if-gt v5, v6, :cond_2

    .line 27
    .line 28
    add-int/lit8 v4, v4, 0x20

    .line 29
    .line 30
    int-to-long v4, v4

    .line 31
    add-int/lit8 v2, v2, 0xc

    .line 32
    .line 33
    shl-long/2addr v4, v2

    .line 34
    iput-wide v4, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->dictionarySize:J

    .line 35
    .line 36
    and-int/lit8 v2, p1, 0x1

    .line 37
    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    move v2, v3

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move v2, v0

    .line 43
    :goto_0
    iput-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isSolid:Z

    .line 44
    .line 45
    and-int/2addr p1, v1

    .line 46
    if-eqz p1, :cond_1

    .line 47
    .line 48
    move v0, v3

    .line 49
    :cond_1
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5LZDecoder;->isV7:Z

    .line 50
    .line 51
    return-void

    .line 52
    :cond_2
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 53
    .line 54
    const-string v0, "Dictionary size too large (max 4GB)"

    .line 55
    .line 56
    invoke-direct {p1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p1

    .line 60
    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 61
    .line 62
    const-string v0, "Decoder properties must be exactly 2 bytes"

    .line 63
    .line 64
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw p1
    .line 68
.end method

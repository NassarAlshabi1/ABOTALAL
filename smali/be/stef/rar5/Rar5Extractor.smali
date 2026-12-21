.class public Lbe/stef/rar5/Rar5Extractor;
.super Ljava/lang/Object;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbe/stef/rar5/Rar5Extractor$LogicalFile5;
    }
.end annotation


# static fields
.field public static isEncryptedArchive:Z = false

.field public static maxCompressionRatio:J = 0x3e8L

.field public static pathBuilder:Lbe/stef/rar/util/SafePathBuilder; = null

.field private static sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder; = null

.field public static showProgress:Z = true


# direct methods
.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;
    .locals 10

    .line 1
    new-instance v0, Lbe/stef/rar/ExtractionError;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    .line 8
    .line 9
    .line 10
    move-result-wide v2

    .line 11
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCompressionMethod()I

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isV7()Z

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 20
    .line 21
    .line 22
    move-result v6

    .line 23
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    move-object v8, p1

    .line 28
    move-object v9, p2

    .line 29
    invoke-direct/range {v0 .. v9}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;JIZZZLjava/lang/String;Ljava/lang/Exception;)V

    .line 30
    .line 31
    .line 32
    return-object v0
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

.method private static buildLogicalFiles(Ljava/util/List;Ljava/lang/String;ZLjava/util/List;)Ljava/util/List;
    .locals 16
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/io/File;",
            ">;",
            "Ljava/lang/String;",
            "Z",
            "Ljava/util/List<",
            "Ljava/io/File;",
            ">;)",
            "Ljava/util/List<",
            "Lbe/stef/rar5/Rar5Extractor$LogicalFile5;",
            ">;"
        }
    .end annotation

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    new-instance v1, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-interface/range {p0 .. p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    const/4 v3, 0x0

    .line 13
    move-object v4, v3

    .line 14
    :catch_0
    :cond_0
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v5

    .line 18
    if-eqz v5, :cond_4

    .line 19
    .line 20
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, Ljava/io/File;

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    :try_start_0
    const-string v6, "unrar5j_mv_"

    .line 29
    .line 30
    const-string v7, ".rar"

    .line 31
    .line 32
    invoke-static {v6, v7}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 33
    .line 34
    .line 35
    move-result-object v6

    .line 36
    invoke-virtual {v6}, Ljava/io/File;->deleteOnExit()V

    .line 37
    .line 38
    .line 39
    new-instance v7, Lbe/stef/rar5/Rar5HeaderDecryptor;

    .line 40
    .line 41
    invoke-direct {v7, v0}, Lbe/stef/rar5/Rar5HeaderDecryptor;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    invoke-virtual {v6}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v8

    .line 52
    invoke-virtual {v7, v5, v8}, Lbe/stef/rar5/Rar5HeaderDecryptor;->decryptToFile(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1

    .line 53
    .line 54
    .line 55
    move-object/from16 v7, p3

    .line 56
    .line 57
    :try_start_1
    invoke-interface {v7, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 58
    .line 59
    .line 60
    move-object v9, v6

    .line 61
    goto :goto_1

    .line 62
    :catch_1
    move-object/from16 v7, p3

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_1
    move-object/from16 v7, p3

    .line 66
    .line 67
    move-object v9, v5

    .line 68
    :goto_1
    new-instance v5, Lbe/stef/rar5/Rar5Reader;

    .line 69
    .line 70
    invoke-direct {v5, v0}, Lbe/stef/rar5/Rar5Reader;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v5, v9}, Lbe/stef/rar5/Rar5Reader;->read(Ljava/io/File;)Z

    .line 74
    .line 75
    .line 76
    move-result v6

    .line 77
    if-nez v6, :cond_2

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    invoke-virtual {v5}, Lbe/stef/rar5/Rar5Reader;->getFileBlocks()Ljava/util/List;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v8

    .line 92
    if-eqz v8, :cond_0

    .line 93
    .line 94
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    move-object v14, v8

    .line 99
    check-cast v14, Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 100
    .line 101
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5Block;->getDataEnd()J

    .line 102
    .line 103
    .line 104
    move-result-wide v10

    .line 105
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5Block;->getDataStart()J

    .line 106
    .line 107
    .line 108
    move-result-wide v12

    .line 109
    sub-long v12, v10, v12

    .line 110
    .line 111
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5Block;->isPreviousVolume()Z

    .line 112
    .line 113
    .line 114
    move-result v8

    .line 115
    if-eqz v8, :cond_3

    .line 116
    .line 117
    if-eqz v4, :cond_3

    .line 118
    .line 119
    iget-object v15, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->segments:Ljava/util/List;

    .line 120
    .line 121
    new-instance v8, Lbe/stef/rar5/Rar5MultiVolumeInputStream$Segment;

    .line 122
    .line 123
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5Block;->getDataStart()J

    .line 124
    .line 125
    .line 126
    move-result-wide v10

    .line 127
    invoke-direct/range {v8 .. v13}, Lbe/stef/rar5/Rar5MultiVolumeInputStream$Segment;-><init>(Ljava/io/File;JJ)V

    .line 128
    .line 129
    .line 130
    invoke-interface {v15, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCRC()J

    .line 134
    .line 135
    .line 136
    move-result-wide v10

    .line 137
    iput-wide v10, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->crc:J

    .line 138
    .line 139
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5FileBlock;->hasCRC()Z

    .line 140
    .line 141
    .line 142
    move-result v8

    .line 143
    iput-boolean v8, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->hasCrc:Z

    .line 144
    .line 145
    goto :goto_2

    .line 146
    :cond_3
    new-instance v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;

    .line 147
    .line 148
    invoke-direct {v4, v3}, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;-><init>(Lbe/stef/rar5/Rar5Extractor$1;)V

    .line 149
    .line 150
    .line 151
    iput-object v14, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->head:Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 152
    .line 153
    iput-object v5, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->reader:Lbe/stef/rar5/Rar5Reader;

    .line 154
    .line 155
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    .line 156
    .line 157
    .line 158
    move-result-wide v10

    .line 159
    iput-wide v10, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->unpackedSize:J

    .line 160
    .line 161
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCRC()J

    .line 162
    .line 163
    .line 164
    move-result-wide v10

    .line 165
    iput-wide v10, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->crc:J

    .line 166
    .line 167
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5FileBlock;->hasCRC()Z

    .line 168
    .line 169
    .line 170
    move-result v8

    .line 171
    iput-boolean v8, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->hasCrc:Z

    .line 172
    .line 173
    iget-object v15, v4, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->segments:Ljava/util/List;

    .line 174
    .line 175
    new-instance v8, Lbe/stef/rar5/Rar5MultiVolumeInputStream$Segment;

    .line 176
    .line 177
    invoke-virtual {v14}, Lbe/stef/rar5/blocks/Rar5Block;->getDataStart()J

    .line 178
    .line 179
    .line 180
    move-result-wide v10

    .line 181
    invoke-direct/range {v8 .. v13}, Lbe/stef/rar5/Rar5MultiVolumeInputStream$Segment;-><init>(Ljava/io/File;JJ)V

    .line 182
    .line 183
    .line 184
    invoke-interface {v15, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_4
    return-object v1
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
.end method

.method private static calculateFileCRC(Ljava/io/File;)J
    .locals 4

    .line 1
    new-instance v0, Ljava/util/zip/CRC32;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/zip/CRC32;-><init>()V

    .line 4
    .line 5
    .line 6
    const/16 v1, 0x2000

    .line 7
    .line 8
    new-array v1, v1, [B

    .line 9
    .line 10
    new-instance v2, Ljava/io/FileInputStream;

    .line 11
    .line 12
    invoke-direct {v2, p0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 13
    .line 14
    .line 15
    :goto_0
    :try_start_0
    invoke-virtual {v2, v1}, Ljava/io/FileInputStream;->read([B)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    const/4 v3, -0x1

    .line 20
    if-eq p0, v3, :cond_0

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-virtual {v0, v1, v3, p0}, Ljava/util/zip/CRC32;->update([BII)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_1

    .line 29
    :cond_0
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/util/zip/CRC32;->getValue()J

    .line 33
    .line 34
    .line 35
    move-result-wide v0

    .line 36
    return-wide v0

    .line 37
    :goto_1
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 38
    :catchall_1
    move-exception v0

    .line 39
    :try_start_2
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :catchall_2
    move-exception v1

    .line 44
    invoke-virtual {p0, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    :goto_2
    throw v0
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

.method private static decompressToFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;Ljava/io/File;)Z
    .locals 13

    .line 1
    const/4 v1, 0x0

    .line 2
    const/4 v2, 0x0

    .line 3
    :try_start_0
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCompressionMethod()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    .line 8
    .line 9
    .line 10
    move-result-wide v3

    .line 11
    const/4 v5, 0x1

    .line 12
    if-nez v0, :cond_3

    .line 13
    .line 14
    new-instance v6, Ljava/io/FileOutputStream;

    .line 15
    .line 16
    invoke-direct {v6, p2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Lbe/stef/rar/exceptions/RarCorruptedDataException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    :try_start_1
    new-instance p2, Ljava/io/BufferedOutputStream;

    .line 20
    .line 21
    const/high16 v0, 0x10000

    .line 22
    .line 23
    invoke-direct {p2, v6, v0}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 24
    .line 25
    .line 26
    :try_start_2
    sget-boolean v0, Lbe/stef/rar5/Rar5Extractor;->showProgress:Z

    .line 27
    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    new-instance v0, Lbe/stef/rar/util/ProgressOutputStream;

    .line 31
    .line 32
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {v0, p2, v3, v4, p0}, Lbe/stef/rar/util/ProgressOutputStream;-><init>(Ljava/io/OutputStream;JLjava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    move-object p0, v0

    .line 42
    goto :goto_2

    .line 43
    :cond_0
    move-object v0, p2

    .line 44
    :goto_0
    const/16 p0, 0x2000

    .line 45
    .line 46
    new-array p0, p0, [B

    .line 47
    .line 48
    :goto_1
    invoke-virtual {p1, p0}, Ljava/io/InputStream;->read([B)I

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    const/4 v4, -0x1

    .line 53
    if-eq v3, v4, :cond_1

    .line 54
    .line 55
    invoke-virtual {v0, p0, v1, v3}, Ljava/io/OutputStream;->write([BII)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_1
    instance-of p0, v0, Lbe/stef/rar/util/ProgressOutputStream;

    .line 60
    .line 61
    if-eqz p0, :cond_2

    .line 62
    .line 63
    check-cast v0, Lbe/stef/rar/util/ProgressOutputStream;

    .line 64
    .line 65
    invoke-virtual {v0}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 66
    .line 67
    .line 68
    :cond_2
    :try_start_3
    invoke-virtual {p2}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 69
    .line 70
    .line 71
    :try_start_4
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_4
    .catch Lbe/stef/rar/exceptions/RarCorruptedDataException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 72
    .line 73
    .line 74
    return v5

    .line 75
    :catch_0
    move-exception v0

    .line 76
    move-object p0, v0

    .line 77
    goto/16 :goto_9

    .line 78
    .line 79
    :catch_1
    move-exception v0

    .line 80
    move-object p0, v0

    .line 81
    goto/16 :goto_a

    .line 82
    .line 83
    :catch_2
    move-exception v0

    .line 84
    move-object p0, v0

    .line 85
    goto/16 :goto_b

    .line 86
    .line 87
    :catch_3
    move-exception v0

    .line 88
    move-object p0, v0

    .line 89
    goto/16 :goto_c

    .line 90
    .line 91
    :catchall_1
    move-exception v0

    .line 92
    move-object p0, v0

    .line 93
    goto :goto_4

    .line 94
    :goto_2
    :try_start_5
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 95
    :catchall_2
    move-exception v0

    .line 96
    move-object p1, v0

    .line 97
    :try_start_6
    invoke-virtual {p2}, Ljava/io/OutputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 98
    .line 99
    .line 100
    goto :goto_3

    .line 101
    :catchall_3
    move-exception v0

    .line 102
    move-object p2, v0

    .line 103
    :try_start_7
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 104
    .line 105
    .line 106
    :goto_3
    throw p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 107
    :goto_4
    :try_start_8
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 108
    :catchall_4
    move-exception v0

    .line 109
    move-object p1, v0

    .line 110
    :try_start_9
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 111
    .line 112
    .line 113
    goto :goto_5

    .line 114
    :catchall_5
    move-exception v0

    .line 115
    move-object p2, v0

    .line 116
    :try_start_a
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    :goto_5
    throw p1

    .line 120
    :cond_3
    sget-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 121
    .line 122
    if-nez v0, :cond_4

    .line 123
    .line 124
    new-instance v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 125
    .line 126
    invoke-direct {v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;-><init>()V

    .line 127
    .line 128
    .line 129
    sput-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 130
    .line 131
    :cond_4
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-nez v0, :cond_5

    .line 136
    .line 137
    sget-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 138
    .line 139
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->reset()V

    .line 140
    .line 141
    .line 142
    :cond_5
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getWindowSize()J

    .line 143
    .line 144
    .line 145
    move-result-wide v6

    .line 146
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isV7()Z

    .line 151
    .line 152
    .line 153
    move-result v8

    .line 154
    invoke-static {v6, v7, v0, v8}, Lbe/stef/rar5/decompress/Rar5PropertyEncoder;->encodeWindowSize(JZZ)[B

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    sget-object v6, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 159
    .line 160
    invoke-virtual {v6, v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->setDecoderProperties([B)V

    .line 161
    .line 162
    .line 163
    new-instance v6, Ljava/io/FileOutputStream;

    .line 164
    .line 165
    invoke-direct {v6, p2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_a
    .catch Lbe/stef/rar/exceptions/RarCorruptedDataException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_0

    .line 166
    .line 167
    .line 168
    :try_start_b
    sget-boolean p2, Lbe/stef/rar5/Rar5Extractor;->showProgress:Z

    .line 169
    .line 170
    if-eqz p2, :cond_6

    .line 171
    .line 172
    new-instance p2, Lbe/stef/rar/util/ProgressOutputStream;

    .line 173
    .line 174
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-direct {p2, v6, v3, v4, p0}, Lbe/stef/rar/util/ProgressOutputStream;-><init>(Ljava/io/OutputStream;JLjava/lang/String;)V

    .line 179
    .line 180
    .line 181
    move-object v9, p2

    .line 182
    goto :goto_6

    .line 183
    :catchall_6
    move-exception v0

    .line 184
    move-object p0, v0

    .line 185
    goto :goto_7

    .line 186
    :cond_6
    move-object v9, v6

    .line 187
    :goto_6
    instance-of p0, v9, Lbe/stef/rar/util/ProgressOutputStream;

    .line 188
    .line 189
    if-eqz p0, :cond_7

    .line 190
    .line 191
    move-object p0, v9

    .line 192
    check-cast p0, Lbe/stef/rar/util/ProgressOutputStream;

    .line 193
    .line 194
    move-object v2, p0

    .line 195
    :cond_7
    sget-object v7, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 196
    .line 197
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 198
    .line 199
    .line 200
    move-result-object v11

    .line 201
    const/4 v12, 0x0

    .line 202
    const/4 v10, 0x0

    .line 203
    move-object v8, p1

    .line 204
    invoke-virtual/range {v7 .. v12}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->decode(Ljava/io/InputStream;Ljava/io/OutputStream;Ljava/lang/Long;Ljava/lang/Long;Ljavax/swing/JProgressBar;)V

    .line 205
    .line 206
    .line 207
    if-eqz v2, :cond_8

    .line 208
    .line 209
    invoke-virtual {v2}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    .line 210
    .line 211
    .line 212
    :cond_8
    :try_start_c
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_c
    .catch Lbe/stef/rar/exceptions/RarCorruptedDataException; {:try_start_c .. :try_end_c} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_c .. :try_end_c} :catch_2
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_0

    .line 213
    .line 214
    .line 215
    return v5

    .line 216
    :goto_7
    :try_start_d
    throw p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 217
    :catchall_7
    move-exception v0

    .line 218
    move-object p1, v0

    .line 219
    :try_start_e
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_8

    .line 220
    .line 221
    .line 222
    goto :goto_8

    .line 223
    :catchall_8
    move-exception v0

    .line 224
    move-object p2, v0

    .line 225
    :try_start_f
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 226
    .line 227
    .line 228
    :goto_8
    throw p1
    :try_end_f
    .catch Lbe/stef/rar/exceptions/RarCorruptedDataException; {:try_start_f .. :try_end_f} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_f .. :try_end_f} :catch_2
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_1
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_0

    .line 229
    :goto_9
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 230
    .line 231
    new-instance p2, Ljava/lang/StringBuilder;

    .line 232
    .line 233
    const-string v0, "Error: "

    .line 234
    .line 235
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 243
    .line 244
    .line 245
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    if-eqz v2, :cond_9

    .line 253
    .line 254
    invoke-virtual {v2}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V

    .line 255
    .line 256
    .line 257
    :cond_9
    return v1

    .line 258
    :goto_a
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 259
    .line 260
    new-instance p2, Ljava/lang/StringBuilder;

    .line 261
    .line 262
    const-string v0, "I/O error: "

    .line 263
    .line 264
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 272
    .line 273
    .line 274
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    if-eqz v2, :cond_a

    .line 282
    .line 283
    invoke-virtual {v2}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V

    .line 284
    .line 285
    .line 286
    :cond_a
    return v1

    .line 287
    :goto_b
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 288
    .line 289
    new-instance p2, Ljava/lang/StringBuilder;

    .line 290
    .line 291
    const-string v0, "Unsupported feature: "

    .line 292
    .line 293
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 301
    .line 302
    .line 303
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    if-eqz v2, :cond_b

    .line 311
    .line 312
    invoke-virtual {v2}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V

    .line 313
    .line 314
    .line 315
    :cond_b
    return v1

    .line 316
    :goto_c
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 317
    .line 318
    new-instance p2, Ljava/lang/StringBuilder;

    .line 319
    .line 320
    const-string v0, "Corrupted data: "

    .line 321
    .line 322
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 330
    .line 331
    .line 332
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    if-eqz v2, :cond_c

    .line 340
    .line 341
    invoke-virtual {v2}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V

    .line 342
    .line 343
    .line 344
    :cond_c
    return v1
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

.method private static decompressToNull(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)V
    .locals 10

    .line 1
    :try_start_0
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCompressionMethod()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    const/16 v0, 0x2000

    .line 12
    .line 13
    new-array v0, v0, [B

    .line 14
    .line 15
    :goto_0
    invoke-virtual {p1, v0}, Ljava/io/InputStream;->read([B)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const/4 v2, -0x1

    .line 20
    if-eq v1, v2, :cond_0

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-void

    .line 24
    :cond_1
    sget-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 25
    .line 26
    if-nez v0, :cond_2

    .line 27
    .line 28
    new-instance v0, Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 29
    .line 30
    invoke-direct {v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;-><init>()V

    .line 31
    .line 32
    .line 33
    sput-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 34
    .line 35
    :cond_2
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-nez v0, :cond_3

    .line 40
    .line 41
    sget-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 42
    .line 43
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->reset()V

    .line 44
    .line 45
    .line 46
    :cond_3
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getWindowSize()J

    .line 47
    .line 48
    .line 49
    move-result-wide v3

    .line 50
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isV7()Z

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    invoke-static {v3, v4, v0, v5}, Lbe/stef/rar5/decompress/Rar5PropertyEncoder;->encodeWindowSize(JZZ)[B

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sget-object v3, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 63
    .line 64
    invoke-virtual {v3, v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->setDecoderProperties([B)V

    .line 65
    .line 66
    .line 67
    new-instance v6, Lbe/stef/rar/util/NullOutputStream;

    .line 68
    .line 69
    invoke-direct {v6}, Lbe/stef/rar/util/NullOutputStream;-><init>()V

    .line 70
    .line 71
    .line 72
    sget-object v4, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 73
    .line 74
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 75
    .line 76
    .line 77
    move-result-object v8

    .line 78
    const/4 v9, 0x0

    .line 79
    const/4 v7, 0x0

    .line 80
    move-object v5, p1

    .line 81
    invoke-virtual/range {v4 .. v9}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->decode(Ljava/io/InputStream;Ljava/io/OutputStream;Ljava/lang/Long;Ljava/lang/Long;Ljavax/swing/JProgressBar;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :catch_0
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 86
    .line 87
    new-instance v0, Ljava/lang/StringBuilder;

    .line 88
    .line 89
    const-string v1, "Warning: failed to decode skipped solid file: "

    .line 90
    .line 91
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    return-void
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

.method private static discoverVolumes(Ljava/io/File;)Ljava/util/List;
    .locals 14
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/io/File;",
            ")",
            "Ljava/util/List<",
            "Ljava/io/File;",
            ">;"
        }
    .end annotation

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "(?i)(.*[^0-9])([0-9]+)(\\.rar)$"

    .line 7
    .line 8
    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {p0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-virtual {v1, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    return-object v0

    .line 30
    :cond_0
    const/4 v2, 0x1

    .line 31
    invoke-virtual {v1, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    const/4 v4, 0x2

    .line 36
    invoke-virtual {v1, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    invoke-virtual {v1, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    const/4 v6, 0x3

    .line 53
    invoke-virtual {v1, v6}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    invoke-virtual {p0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_0
    const/4 v6, 0x0

    .line 62
    const-string v7, "d"

    .line 63
    .line 64
    const-string v8, "%0"

    .line 65
    .line 66
    if-lez v4, :cond_2

    .line 67
    .line 68
    new-instance v9, Ljava/io/File;

    .line 69
    .line 70
    new-instance v10, Ljava/lang/StringBuilder;

    .line 71
    .line 72
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-static {v5, v8, v7}, LC1/b;->e(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v11

    .line 82
    add-int/lit8 v12, v4, -0x1

    .line 83
    .line 84
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object v12

    .line 88
    new-array v13, v2, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object v12, v13, v6

    .line 91
    .line 92
    invoke-static {v11, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v11

    .line 96
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v10, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v10

    .line 106
    invoke-direct {v9, p0, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 110
    .line 111
    .line 112
    move-result v9

    .line 113
    if-nez v9, :cond_1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_1
    add-int/lit8 v4, v4, -0x1

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_2
    :goto_1
    new-instance v9, Ljava/io/File;

    .line 120
    .line 121
    new-instance v10, Ljava/lang/StringBuilder;

    .line 122
    .line 123
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    invoke-static {v5, v8, v7}, LC1/b;->e(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v11

    .line 133
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 134
    .line 135
    .line 136
    move-result-object v12

    .line 137
    new-array v13, v2, [Ljava/lang/Object;

    .line 138
    .line 139
    aput-object v12, v13, v6

    .line 140
    .line 141
    invoke-static {v11, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v11

    .line 145
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    invoke-virtual {v10, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v10

    .line 155
    invoke-direct {v9, p0, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 159
    .line 160
    .line 161
    move-result v10

    .line 162
    if-nez v10, :cond_3

    .line 163
    .line 164
    return-object v0

    .line 165
    :cond_3
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    add-int/lit8 v4, v4, 0x1

    .line 169
    .line 170
    goto :goto_1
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

.method public static extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;
    .locals 1

    const/4 v0, 0x0

    .line 1
    invoke-static {p0, p1, p2, v0}, Lbe/stef/rar5/Rar5Extractor;->extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;

    move-result-object p0

    return-object p0
.end method

.method public static declared-synchronized extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;
    .locals 16

    move-object/from16 v0, p0

    move-object/from16 v5, p2

    const-string v1, "Archive ["

    const-class v8, Lbe/stef/rar5/Rar5Extractor;

    monitor-enter v8

    .line 2
    :try_start_0
    new-instance v6, Lbe/stef/rar/ExtractionResult;

    invoke-direct {v6}, Lbe/stef/rar/ExtractionResult;-><init>()V

    const/4 v9, 0x0

    .line 3
    sput-boolean v9, Lbe/stef/rar5/Rar5Extractor;->isEncryptedArchive:Z

    .line 4
    iput-object v0, v6, Lbe/stef/rar/ExtractionResult;->archiveName:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    const/4 v10, 0x0

    const/4 v11, 0x1

    .line 5
    :try_start_1
    new-instance v2, Ljava/io/File;

    invoke-direct {v2, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 6
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v3

    if-nez v3, :cond_0

    .line 7
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "] not found !"

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 8
    monitor-exit v8

    return-object v6

    :catchall_0
    move-exception v0

    goto/16 :goto_f

    :catch_0
    move-exception v0

    move-object v2, v10

    goto/16 :goto_d

    .line 9
    :cond_0
    :try_start_2
    new-instance v1, Ljava/io/File;

    move-object/from16 v4, p1

    invoke-direct {v1, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 10
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v3

    if-nez v3, :cond_1

    .line 11
    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    .line 12
    :cond_1
    new-instance v3, Lbe/stef/rar/util/SafePathBuilder;

    invoke-direct {v3, v1}, Lbe/stef/rar/util/SafePathBuilder;-><init>(Ljava/io/File;)V

    sput-object v3, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 13
    invoke-static {v0}, Lbe/stef/rar5/Rar5Extractor;->isEncrypted(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_6

    .line 14
    sput-boolean v11, Lbe/stef/rar5/Rar5Extractor;->isEncryptedArchive:Z

    if-eqz v5, :cond_5

    .line 15
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_2

    goto :goto_1

    .line 16
    :cond_2
    invoke-static {v0}, Lbe/stef/rar5/Rar5Extractor;->readArchiveEncryptionInfo(Ljava/lang/String;)Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    move-result-object v1

    if-eqz v1, :cond_4

    .line 17
    invoke-virtual {v1}, Lbe/stef/rar5/extra/Rar5ExtraCrypto;->hasPasswordCheck()Z

    move-result v2
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    if-eqz v2, :cond_4

    .line 18
    :try_start_3
    invoke-static {v5, v1}, Lbe/stef/rar5/crypto/Rar5Crypto;->verifyPassword(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)Z

    move-result v1

    if-eqz v1, :cond_3

    move v2, v11

    goto :goto_0

    :cond_3
    const/4 v2, 0x2

    .line 19
    :goto_0
    iput v2, v6, Lbe/stef/rar/ExtractionResult;->passwordStatus:I

    if-nez v1, :cond_4

    .line 20
    sget-object v1, Ljava/lang/System;->out:Ljava/io/PrintStream;

    const-string v2, "ERROR: Wrong password for encrypted archive!"

    invoke-virtual {v1, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 21
    monitor-exit v8

    return-object v6

    .line 22
    :catch_1
    :cond_4
    :try_start_4
    const-string v1, "unrar5j_dec_"

    const-string v2, ".rar"

    invoke-static {v1, v2}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    move-result-object v2
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 23
    :try_start_5
    invoke-virtual {v2}, Ljava/io/File;->deleteOnExit()V

    .line 24
    new-instance v1, Lbe/stef/rar5/Rar5HeaderDecryptor;

    invoke-direct {v1, v5}, Lbe/stef/rar5/Rar5HeaderDecryptor;-><init>(Ljava/lang/String;)V

    .line 25
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v0, v3}, Lbe/stef/rar5/Rar5HeaderDecryptor;->decryptToFile(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_2
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    move-object v12, v2

    goto :goto_2

    :catchall_1
    move-exception v0

    move-object v10, v2

    goto/16 :goto_f

    :catch_2
    move-exception v0

    goto/16 :goto_d

    .line 26
    :cond_5
    :goto_1
    monitor-exit v8

    return-object v6

    :cond_6
    move-object v12, v10

    .line 27
    :goto_2
    :try_start_6
    new-instance v3, Lbe/stef/rar5/Rar5Reader;

    invoke-direct {v3, v5}, Lbe/stef/rar5/Rar5Reader;-><init>(Ljava/lang/String;)V

    .line 28
    invoke-virtual {v3, v2}, Lbe/stef/rar5/Rar5Reader;->read(Ljava/io/File;)Z

    move-result v1
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    if-nez v1, :cond_8

    if-eqz v12, :cond_7

    .line 29
    :try_start_7
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    move-result v0

    if-eqz v0, :cond_7

    .line 30
    invoke-virtual {v12}, Ljava/io/File;->delete()Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    goto :goto_3

    :catchall_2
    move-exception v0

    goto/16 :goto_10

    .line 31
    :cond_7
    :goto_3
    monitor-exit v8

    return-object v6

    .line 32
    :cond_8
    :try_start_8
    invoke-virtual {v3}, Lbe/stef/rar5/Rar5Reader;->getMainArchive()Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;

    move-result-object v1

    if-eqz v1, :cond_a

    .line 33
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5MainArchiveBlock;->isVolume()Z

    move-result v1

    if-eqz v1, :cond_a

    .line 34
    new-instance v1, Ljava/io/File;

    invoke-direct {v1, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    sget-boolean v5, Lbe/stef/rar5/Rar5Extractor;->isEncryptedArchive:Z
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_4
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object v0, v1

    move-object v1, v4

    move-object v4, v6

    :try_start_9
    invoke-static/range {v0 .. v5}, Lbe/stef/rar5/Rar5Extractor;->extractMultiVolume(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;Z)Lbe/stef/rar/ExtractionResult;

    move-result-object v0
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_3
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    if-eqz v12, :cond_9

    .line 35
    :try_start_a
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    move-result v1

    if-eqz v1, :cond_9

    .line 36
    invoke-virtual {v12}, Ljava/io/File;->delete()Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 37
    :cond_9
    monitor-exit v8

    return-object v0

    :catchall_3
    move-exception v0

    move-object v10, v12

    goto/16 :goto_f

    :catch_3
    move-exception v0

    move-object v6, v4

    :goto_4
    move-object v2, v12

    goto/16 :goto_d

    :catch_4
    move-exception v0

    goto :goto_4

    :cond_a
    move-object/from16 v13, p3

    .line 38
    :try_start_b
    invoke-virtual {v3}, Lbe/stef/rar5/Rar5Reader;->getFileBlocks()Ljava/util/List;

    move-result-object v0

    .line 39
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v1

    iput v1, v6, Lbe/stef/rar/ExtractionResult;->totalFiles:I

    .line 40
    new-instance v1, Ljava/io/RandomAccessFile;

    const-string v4, "r"

    invoke-direct {v1, v2, v4}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_4
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 41
    :try_start_c
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v14

    :goto_5
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_f

    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    move-object v2, v0

    check-cast v2, Lbe/stef/rar5/blocks/Rar5FileBlock;
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    if-eqz v13, :cond_c

    .line 42
    :try_start_d
    invoke-virtual {v2}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v13, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_b

    goto :goto_7

    :cond_b
    move v0, v9

    goto :goto_8

    :catchall_4
    move-exception v0

    move-object v2, v1

    :goto_6
    move-object v1, v0

    goto/16 :goto_b

    :catch_5
    move-exception v0

    move-object v15, v2

    move-object v2, v1

    move-object v1, v15

    goto :goto_a

    :cond_c
    :goto_7
    move v0, v11

    .line 43
    :goto_8
    invoke-virtual {v2}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    move-result v4
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_5
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    if-eqz v4, :cond_d

    if-nez v0, :cond_d

    const/4 v7, 0x0

    move-object v4, v2

    move-object v2, v1

    move-object v1, v4

    move-object/from16 v4, p1

    move-object/from16 v5, p2

    .line 44
    :try_start_e
    invoke-static/range {v1 .. v7}, Lbe/stef/rar5/Rar5Extractor;->extractFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/RandomAccessFile;Lbe/stef/rar5/Rar5Reader;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;Z)V

    :goto_9
    move-object v1, v2

    goto :goto_5

    :catchall_5
    move-exception v0

    goto :goto_6

    :catch_6
    move-exception v0

    goto :goto_a

    :cond_d
    move-object v15, v2

    move-object v2, v1

    move-object v1, v15

    if-nez v0, :cond_e

    goto :goto_9

    :cond_e
    move-object/from16 v4, p1

    move-object/from16 v5, p2

    .line 45
    invoke-static/range {v1 .. v6}, Lbe/stef/rar5/Rar5Extractor;->extractFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/RandomAccessFile;Lbe/stef/rar5/Rar5Reader;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;)V

    .line 46
    iget-object v0, v6, Lbe/stef/rar/ExtractionResult;->unpackedFiles:Ljava/util/ArrayList;

    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_6
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    goto :goto_9

    .line 47
    :goto_a
    :try_start_f
    iget-object v4, v6, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v5, "Exception during extraction"

    invoke-static {v1, v5, v0}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 48
    iget v0, v6, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v11

    iput v0, v6, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 49
    iget-object v0, v6, Lbe/stef/rar/ExtractionResult;->failedFiles:Ljava/util/ArrayList;

    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    goto :goto_9

    :cond_f
    move-object v2, v1

    .line 50
    :try_start_10
    invoke-virtual {v2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_10
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_4
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    if-eqz v12, :cond_10

    .line 51
    :try_start_11
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    move-result v0

    if-eqz v0, :cond_10

    .line 52
    invoke-virtual {v12}, Ljava/io/File;->delete()Z
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_2

    goto :goto_e

    .line 53
    :goto_b
    :try_start_12
    throw v1
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    :catchall_6
    move-exception v0

    move-object v3, v0

    .line 54
    :try_start_13
    invoke-virtual {v2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_7

    goto :goto_c

    :catchall_7
    move-exception v0

    :try_start_14
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_c
    throw v3
    :try_end_14
    .catch Ljava/lang/Exception; {:try_start_14 .. :try_end_14} :catch_4
    .catchall {:try_start_14 .. :try_end_14} :catchall_3

    .line 55
    :goto_d
    :try_start_15
    sget-object v1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "Fatal extraction error: "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 56
    iget-object v1, v6, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    new-instance v3, Lbe/stef/rar/ExtractionError;

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "Fatal error: "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-direct {v3, v10, v4, v0}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Exception;)V

    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 57
    iget v0, v6, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v11

    iput v0, v6, Lbe/stef/rar/ExtractionResult;->errorCount:I
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_1

    if-eqz v2, :cond_10

    .line 58
    :try_start_16
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v0

    if-eqz v0, :cond_10

    .line 59
    invoke-virtual {v2}, Ljava/io/File;->delete()Z
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_2

    .line 60
    :cond_10
    :goto_e
    monitor-exit v8

    return-object v6

    :goto_f
    if-eqz v10, :cond_11

    .line 61
    :try_start_17
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    move-result v1

    if-eqz v1, :cond_11

    .line 62
    invoke-virtual {v10}, Ljava/io/File;->delete()Z

    .line 63
    :cond_11
    throw v0

    :goto_10
    monitor-exit v8
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_2

    throw v0
.end method

.method private static extractFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/RandomAccessFile;Lbe/stef/rar5/Rar5Reader;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;)V
    .locals 7

    const/4 v6, 0x1

    move-object v0, p0

    move-object v1, p1

    move-object v2, p2

    move-object v3, p3

    move-object v4, p4

    move-object v5, p5

    .line 1
    invoke-static/range {v0 .. v6}, Lbe/stef/rar5/Rar5Extractor;->extractFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/RandomAccessFile;Lbe/stef/rar5/Rar5Reader;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;Z)V

    return-void
.end method

.method private static extractFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/RandomAccessFile;Lbe/stef/rar5/Rar5Reader;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;Z)V
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p4

    move-object/from16 v3, p5

    .line 2
    const-string v4, "BLAKE2sp mismatch for: "

    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isDirectory()Z

    move-result v5

    const/4 v6, 0x1

    if-eqz v5, :cond_1

    if-eqz p6, :cond_0

    .line 3
    sget-object v1, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Lbe/stef/rar/util/SafePathBuilder;->buildSafeDirPath(Ljava/lang/String;)Ljava/io/File;

    move-result-object v0

    .line 4
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 5
    :cond_0
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    return-void

    .line 6
    :cond_1
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5Block;->getDataStart()J

    move-result-wide v7

    .line 7
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5Block;->getDataEnd()J

    move-result-wide v9

    sub-long v11, v9, v7

    const-wide/16 v13, 0x0

    cmp-long v5, v11, v13

    if-nez v5, :cond_3

    if-eqz p6, :cond_2

    .line 8
    sget-object v1, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    move-result-object v0

    .line 9
    invoke-virtual {v0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v1

    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    .line 10
    invoke-virtual {v0}, Ljava/io/File;->createNewFile()Z

    .line 11
    :cond_2
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    return-void

    :cond_3
    cmp-long v15, v7, v9

    move-wide/from16 v16, v13

    const/4 v13, 0x0

    if-gez v15, :cond_13

    .line 12
    invoke-virtual {v1}, Ljava/io/RandomAccessFile;->length()J

    move-result-wide v14

    cmp-long v14, v9, v14

    if-lez v14, :cond_4

    goto/16 :goto_4

    .line 13
    :cond_4
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getUnpackedSize()J

    move-result-wide v9

    .line 14
    sget-wide v14, Lbe/stef/rar5/Rar5Extractor;->maxCompressionRatio:J

    cmp-long v16, v14, v16

    if-lez v16, :cond_5

    if-lez v5, :cond_5

    div-long/2addr v9, v11

    cmp-long v5, v9, v14

    if-lez v5, :cond_5

    .line 15
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v4, "Compression ratio "

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v9, v10}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v4, ":1 exceeds maximum allowed "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    sget-wide v4, Lbe/stef/rar5/Rar5Extractor;->maxCompressionRatio:J

    invoke-virtual {v2, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v4, ":1"

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 16
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    return-void

    .line 17
    :cond_5
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    move-result v5

    const/4 v9, 0x2

    if-eqz v5, :cond_a

    if-eqz v2, :cond_9

    .line 18
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    if-eqz v5, :cond_6

    goto :goto_0

    .line 19
    :cond_6
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCrypto()Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    move-result-object v5

    if-eqz v5, :cond_8

    .line 20
    invoke-virtual {v5}, Lbe/stef/rar5/extra/Rar5ExtraCrypto;->hasPasswordCheck()Z

    move-result v10

    if-eqz v10, :cond_8

    .line 21
    :try_start_0
    invoke-static {v2, v5}, Lbe/stef/rar5/crypto/Rar5Crypto;->verifyPassword(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)Z

    move-result v5

    if-nez v5, :cond_7

    .line 22
    iget-object v5, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v10, "Wrong password"

    invoke-static {v0, v10, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v10

    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 23
    iget v5, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v5, v6

    iput v5, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 24
    iput v9, v3, Lbe/stef/rar/ExtractionResult;->passwordStatus:I

    return-void

    .line 25
    :cond_7
    iput v6, v3, Lbe/stef/rar/ExtractionResult;->passwordStatus:I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    :catch_0
    :cond_8
    invoke-virtual {v1, v7, v8}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 27
    new-instance v5, Lbe/stef/rar/util/BoundedInputStream;

    invoke-direct {v5, v1, v11, v12}, Lbe/stef/rar/util/BoundedInputStream;-><init>(Ljava/io/RandomAccessFile;J)V

    move-object/from16 v1, p2

    .line 28
    invoke-virtual {v1, v0, v5}, Lbe/stef/rar5/Rar5Reader;->createDecryptingStream(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)Ljava/io/InputStream;

    move-result-object v1

    if-nez v1, :cond_b

    .line 29
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v2, "Decryption setup failed"

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 30
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    return-void

    .line 31
    :cond_9
    :goto_0
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v2, "File is encrypted but no password provided"

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 32
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    return-void

    .line 33
    :cond_a
    invoke-virtual {v1, v7, v8}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 34
    new-instance v5, Lbe/stef/rar/util/BoundedInputStream;

    invoke-direct {v5, v1, v11, v12}, Lbe/stef/rar/util/BoundedInputStream;-><init>(Ljava/io/RandomAccessFile;J)V

    move-object v1, v5

    :cond_b
    if-eqz p6, :cond_12

    .line 35
    sget-object v5, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v5, v7}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    move-result-object v5

    .line 36
    invoke-virtual {v5}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v7

    invoke-virtual {v7}, Ljava/io/File;->mkdirs()Z

    .line 37
    invoke-static {v0, v1, v5}, Lbe/stef/rar5/Rar5Extractor;->decompressToFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;Ljava/io/File;)Z

    move-result v1

    if-nez v1, :cond_c

    .line 38
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v2, "Decompression failed"

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 39
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    return-void

    .line 40
    :cond_c
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->hasCRC()Z

    move-result v1

    if-eqz v1, :cond_10

    .line 41
    invoke-static {v5}, Lbe/stef/rar5/Rar5Extractor;->calculateFileCRC(Ljava/io/File;)J

    move-result-wide v7

    .line 42
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCRC()J

    move-result-wide v10

    .line 43
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    move-result v1

    const/4 v12, 0x0

    if-eqz v1, :cond_d

    sget-boolean v1, Lbe/stef/rar5/Rar5Extractor;->isEncryptedArchive:Z

    if-nez v1, :cond_d

    .line 44
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCrypto()Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    move-result-object v1

    .line 45
    invoke-static {v2, v1}, Lbe/stef/rar5/crypto/Rar5Crypto;->deriveCrcHashKeyN16_Standard(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)[B

    move-result-object v1

    .line 46
    invoke-static {v7, v8, v10, v11, v1}, Lbe/stef/rar5/crypto/Rar5Crypto;->verifyCrcWithHMAC(JJ[B)Z

    move-result v1

    goto :goto_1

    :cond_d
    cmp-long v1, v7, v10

    if-nez v1, :cond_e

    move v1, v6

    goto :goto_1

    :cond_e
    move v1, v12

    :goto_1
    if-eqz v1, :cond_f

    goto :goto_2

    .line 47
    :cond_f
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v1

    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    new-array v3, v9, [Ljava/lang/Object;

    aput-object v1, v3, v12

    aput-object v2, v3, v6

    const-string v1, "CRC mismatch. Calculated: 0x%08X; expected: 0x%08X%n"

    invoke-virtual {v0, v1, v3}, Ljava/io/PrintStream;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintStream;

    .line 48
    invoke-virtual {v5}, Ljava/io/File;->delete()Z

    .line 49
    new-instance v0, Lbe/stef/rar/exceptions/RarDecryptException;

    const-string v1, "CRC mismatch - file may be corrupted."

    invoke-direct {v0, v1}, Lbe/stef/rar/exceptions/RarDecryptException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 50
    :cond_10
    :goto_2
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getHash()Lbe/stef/rar5/extra/Rar5ExtraHash;

    move-result-object v1

    if-eqz v1, :cond_11

    .line 51
    invoke-virtual {v1}, Lbe/stef/rar5/extra/Rar5ExtraHash;->isBlake2sp()Z

    move-result v2

    if-eqz v2, :cond_11

    .line 52
    :try_start_1
    invoke-virtual {v1}, Lbe/stef/rar5/extra/Rar5ExtraHash;->getHash()[B

    move-result-object v1

    invoke-static {v5, v1}, Lbe/stef/rar/util/Blake2sp;->verify(Ljava/io/File;[B)Z

    move-result v1

    if-nez v1, :cond_11

    .line 53
    sget-object v1, Ljava/lang/System;->out:Ljava/io/PrintStream;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 54
    invoke-virtual {v5}, Ljava/io/File;->delete()Z

    .line 55
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    const-string v2, "BLAKE2sp mismatch - file may be corrupted."

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 56
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_3

    :catch_1
    move-exception v0

    .line 57
    sget-object v1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v4, "Warning: BLAKE2sp verification failed: "

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 58
    :cond_11
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    goto :goto_3

    .line 59
    :cond_12
    invoke-static {v0, v1}, Lbe/stef/rar5/Rar5Extractor;->decompressToNull(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)V

    :goto_3
    return-void

    .line 60
    :cond_13
    :goto_4
    iget-object v1, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v4, "Invalid data position: "

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v4, "-"

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v9, v10}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2, v13}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    move-result-object v0

    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 61
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    add-int/2addr v0, v6

    iput v0, v3, Lbe/stef/rar/ExtractionResult;->errorCount:I

    return-void
.end method

.method private static extractMultiVolume(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;Z)Lbe/stef/rar/ExtractionResult;
    .locals 10

    .line 1
    invoke-static {p0}, Lbe/stef/rar5/Rar5Extractor;->discoverVolumes(Ljava/io/File;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance p1, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    sget-object v0, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 11
    .line 12
    new-instance v1, Ljava/lang/StringBuilder;

    .line 13
    .line 14
    const-string v2, "Multi-volume archive: "

    .line 15
    .line 16
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    const-string v2, " volume(s) found"

    .line 27
    .line 28
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    if-eqz p5, :cond_0

    .line 32
    .line 33
    const-string v2, " (encrypted headers)"

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const-string v2, ""

    .line 37
    .line 38
    :goto_0
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v0, v1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-static {p0, p2, p5, p1}, Lbe/stef/rar5/Rar5Extractor;->buildLogicalFiles(Ljava/util/List;Ljava/lang/String;ZLjava/util/List;)Ljava/util/List;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result p5

    .line 56
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->totalFiles:I

    .line 57
    .line 58
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :cond_1
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result p5

    .line 66
    const/4 v0, 0x0

    .line 67
    if-eqz p5, :cond_e

    .line 68
    .line 69
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p5

    .line 73
    check-cast p5, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;

    .line 74
    .line 75
    iget-object v1, p5, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->head:Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 76
    .line 77
    const/4 v2, 0x1

    .line 78
    if-eqz p3, :cond_3

    .line 79
    .line 80
    :try_start_0
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    invoke-virtual {p3, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-eqz v3, :cond_2

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_2
    move v3, v0

    .line 92
    goto :goto_3

    .line 93
    :catch_0
    move-exception p5

    .line 94
    goto/16 :goto_5

    .line 95
    .line 96
    :cond_3
    :goto_2
    move v3, v2

    .line 97
    :goto_3
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isDirectory()Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-eqz v4, :cond_4

    .line 102
    .line 103
    if-eqz v3, :cond_1

    .line 104
    .line 105
    sget-object p5, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 106
    .line 107
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {p5, v0}, Lbe/stef/rar/util/SafePathBuilder;->buildSafeDirPath(Ljava/lang/String;)Ljava/io/File;

    .line 112
    .line 113
    .line 114
    move-result-object p5

    .line 115
    invoke-virtual {p5}, Ljava/io/File;->mkdirs()Z

    .line 116
    .line 117
    .line 118
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 119
    .line 120
    add-int/2addr p5, v2

    .line 121
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_4
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isSolid()Z

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    if-eqz v4, :cond_5

    .line 129
    .line 130
    if-nez v3, :cond_5

    .line 131
    .line 132
    invoke-static {p5, p2}, Lbe/stef/rar5/Rar5Extractor;->openLogicalInput(Lbe/stef/rar5/Rar5Extractor$LogicalFile5;Ljava/lang/String;)Ljava/io/InputStream;

    .line 133
    .line 134
    .line 135
    move-result-object p5

    .line 136
    invoke-static {v1, p5}, Lbe/stef/rar5/Rar5Extractor;->decompressToNull(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_5
    if-nez v3, :cond_6

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_6
    sget-object v3, Lbe/stef/rar5/Rar5Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 144
    .line 145
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    invoke-virtual {v3, v4}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    const/4 v4, 0x0

    .line 154
    if-nez v3, :cond_7

    .line 155
    .line 156
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 157
    .line 158
    const-string v0, "Unsafe path"

    .line 159
    .line 160
    invoke-static {v1, v0, v4}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    invoke-interface {p5, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 168
    .line 169
    add-int/2addr p5, v2

    .line 170
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 171
    .line 172
    goto :goto_1

    .line 173
    :cond_7
    invoke-virtual {v3}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 174
    .line 175
    .line 176
    move-result-object v5

    .line 177
    invoke-virtual {v5}, Ljava/io/File;->mkdirs()Z

    .line 178
    .line 179
    .line 180
    iget-wide v5, p5, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->unpackedSize:J

    .line 181
    .line 182
    const-wide/16 v7, 0x0

    .line 183
    .line 184
    cmp-long v5, v5, v7

    .line 185
    .line 186
    if-nez v5, :cond_8

    .line 187
    .line 188
    invoke-virtual {v3}, Ljava/io/File;->createNewFile()Z

    .line 189
    .line 190
    .line 191
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 192
    .line 193
    add-int/2addr p5, v2

    .line 194
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 195
    .line 196
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->unpackedFiles:Ljava/util/ArrayList;

    .line 197
    .line 198
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    invoke-virtual {p5, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    goto/16 :goto_1

    .line 206
    .line 207
    :cond_8
    invoke-static {p5, p2}, Lbe/stef/rar5/Rar5Extractor;->openLogicalInput(Lbe/stef/rar5/Rar5Extractor$LogicalFile5;Ljava/lang/String;)Ljava/io/InputStream;

    .line 208
    .line 209
    .line 210
    move-result-object v5

    .line 211
    invoke-static {v1, v5, v3}, Lbe/stef/rar5/Rar5Extractor;->decompressToFile(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;Ljava/io/File;)Z

    .line 212
    .line 213
    .line 214
    move-result v5

    .line 215
    if-nez v5, :cond_9

    .line 216
    .line 217
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 218
    .line 219
    const-string v0, "Decompression failed"

    .line 220
    .line 221
    invoke-static {v1, v0, v4}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    invoke-interface {p5, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 229
    .line 230
    add-int/2addr p5, v2

    .line 231
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 232
    .line 233
    goto/16 :goto_1

    .line 234
    .line 235
    :cond_9
    iget-boolean v5, p5, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->hasCrc:Z

    .line 236
    .line 237
    if-eqz v5, :cond_c

    .line 238
    .line 239
    invoke-static {v3}, Lbe/stef/rar5/Rar5Extractor;->calculateFileCRC(Ljava/io/File;)J

    .line 240
    .line 241
    .line 242
    move-result-wide v5

    .line 243
    iget-wide v7, p5, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->crc:J

    .line 244
    .line 245
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    .line 246
    .line 247
    .line 248
    move-result p5

    .line 249
    if-eqz p5, :cond_a

    .line 250
    .line 251
    sget-boolean p5, Lbe/stef/rar5/Rar5Extractor;->isEncryptedArchive:Z

    .line 252
    .line 253
    if-nez p5, :cond_a

    .line 254
    .line 255
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getCrypto()Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    .line 256
    .line 257
    .line 258
    move-result-object p5

    .line 259
    invoke-static {p2, p5}, Lbe/stef/rar5/crypto/Rar5Crypto;->deriveCrcHashKeyN16_Standard(Ljava/lang/String;Lbe/stef/rar5/extra/Rar5ExtraCrypto;)[B

    .line 260
    .line 261
    .line 262
    move-result-object p5

    .line 263
    invoke-static {v5, v6, v7, v8, p5}, Lbe/stef/rar5/crypto/Rar5Crypto;->verifyCrcWithHMAC(JJ[B)Z

    .line 264
    .line 265
    .line 266
    move-result p5

    .line 267
    goto :goto_4

    .line 268
    :cond_a
    cmp-long p5, v5, v7

    .line 269
    .line 270
    if-nez p5, :cond_b

    .line 271
    .line 272
    move p5, v2

    .line 273
    goto :goto_4

    .line 274
    :cond_b
    move p5, v0

    .line 275
    :goto_4
    if-nez p5, :cond_c

    .line 276
    .line 277
    sget-object p5, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 278
    .line 279
    const-string v9, "CRC mismatch. Calculated: 0x%08X; expected: 0x%08X%n"

    .line 280
    .line 281
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 282
    .line 283
    .line 284
    move-result-object v5

    .line 285
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 286
    .line 287
    .line 288
    move-result-object v6

    .line 289
    const/4 v7, 0x2

    .line 290
    new-array v7, v7, [Ljava/lang/Object;

    .line 291
    .line 292
    aput-object v5, v7, v0

    .line 293
    .line 294
    aput-object v6, v7, v2

    .line 295
    .line 296
    invoke-virtual {p5, v9, v7}, Ljava/io/PrintStream;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintStream;

    .line 297
    .line 298
    .line 299
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 300
    .line 301
    .line 302
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 303
    .line 304
    const-string v0, "CRC mismatch - file may be corrupted."

    .line 305
    .line 306
    invoke-static {v1, v0, v4}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    invoke-interface {p5, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 314
    .line 315
    add-int/2addr p5, v2

    .line 316
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 317
    .line 318
    goto/16 :goto_1

    .line 319
    .line 320
    :cond_c
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getHash()Lbe/stef/rar5/extra/Rar5ExtraHash;

    .line 321
    .line 322
    .line 323
    move-result-object p5

    .line 324
    if-eqz p5, :cond_d

    .line 325
    .line 326
    invoke-virtual {p5}, Lbe/stef/rar5/extra/Rar5ExtraHash;->isBlake2sp()Z

    .line 327
    .line 328
    .line 329
    move-result v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 330
    if-eqz v0, :cond_d

    .line 331
    .line 332
    :try_start_1
    invoke-virtual {p5}, Lbe/stef/rar5/extra/Rar5ExtraHash;->getHash()[B

    .line 333
    .line 334
    .line 335
    move-result-object p5

    .line 336
    invoke-static {v3, p5}, Lbe/stef/rar/util/Blake2sp;->verify(Ljava/io/File;[B)Z

    .line 337
    .line 338
    .line 339
    move-result p5

    .line 340
    if-nez p5, :cond_d

    .line 341
    .line 342
    sget-object p5, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 343
    .line 344
    new-instance v0, Ljava/lang/StringBuilder;

    .line 345
    .line 346
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 347
    .line 348
    .line 349
    const-string v5, "BLAKE2sp mismatch for: "

    .line 350
    .line 351
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 352
    .line 353
    .line 354
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v5

    .line 358
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 359
    .line 360
    .line 361
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    invoke-virtual {p5, v0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 369
    .line 370
    .line 371
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 372
    .line 373
    const-string v0, "BLAKE2sp mismatch - file may be corrupted."

    .line 374
    .line 375
    invoke-static {v1, v0, v4}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    invoke-interface {p5, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 380
    .line 381
    .line 382
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 383
    .line 384
    add-int/2addr p5, v2

    .line 385
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 386
    .line 387
    goto/16 :goto_1

    .line 388
    .line 389
    :catch_1
    move-exception p5

    .line 390
    :try_start_2
    sget-object v0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 391
    .line 392
    new-instance v3, Ljava/lang/StringBuilder;

    .line 393
    .line 394
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 395
    .line 396
    .line 397
    const-string v4, "Warning: BLAKE2sp verification failed: "

    .line 398
    .line 399
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 400
    .line 401
    .line 402
    invoke-virtual {p5}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object p5

    .line 406
    invoke-virtual {v3, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 407
    .line 408
    .line 409
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 410
    .line 411
    .line 412
    move-result-object p5

    .line 413
    invoke-virtual {v0, p5}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    :cond_d
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 417
    .line 418
    add-int/2addr p5, v2

    .line 419
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 420
    .line 421
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->unpackedFiles:Ljava/util/ArrayList;

    .line 422
    .line 423
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    invoke-virtual {p5, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 428
    .line 429
    .line 430
    goto/16 :goto_1

    .line 431
    .line 432
    :goto_5
    iget-object v0, p4, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 433
    .line 434
    const-string v3, "Exception during extraction"

    .line 435
    .line 436
    invoke-static {v1, v3, p5}, Lbe/stef/rar5/Rar5Extractor;->buildError(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/lang/String;Ljava/lang/Exception;)Lbe/stef/rar/ExtractionError;

    .line 437
    .line 438
    .line 439
    move-result-object p5

    .line 440
    invoke-interface {v0, p5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 441
    .line 442
    .line 443
    iget p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 444
    .line 445
    add-int/2addr p5, v2

    .line 446
    iput p5, p4, Lbe/stef/rar/ExtractionResult;->errorCount:I

    .line 447
    .line 448
    iget-object p5, p4, Lbe/stef/rar/ExtractionResult;->failedFiles:Ljava/util/ArrayList;

    .line 449
    .line 450
    invoke-virtual {v1}, Lbe/stef/rar5/blocks/Rar5FileBlock;->getFileName()Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    invoke-virtual {p5, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 455
    .line 456
    .line 457
    goto/16 :goto_1

    .line 458
    .line 459
    :cond_e
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 460
    .line 461
    .line 462
    move-result p0

    .line 463
    :catch_2
    :goto_6
    if-ge v0, p0, :cond_f

    .line 464
    .line 465
    invoke-virtual {p1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    move-result-object p2

    .line 469
    add-int/lit8 v0, v0, 0x1

    .line 470
    .line 471
    check-cast p2, Ljava/io/File;

    .line 472
    .line 473
    :try_start_3
    invoke-virtual {p2}, Ljava/io/File;->delete()Z
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2

    .line 474
    .line 475
    .line 476
    goto :goto_6

    .line 477
    :cond_f
    return-object p4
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
.end method

.method public static isEncrypted(Ljava/lang/String;)Z
    .locals 5

    .line 1
    const/16 v0, 0x1f4

    .line 2
    .line 3
    invoke-static {p0, v0}, Lbe/stef/rar5/Rar5Extractor;->readFileHeader(Ljava/lang/String;I)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p0, :cond_4

    .line 9
    .line 10
    array-length v1, p0

    .line 11
    sget-object v2, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 12
    .line 13
    array-length v2, v2

    .line 14
    add-int/lit8 v2, v2, 0xa

    .line 15
    .line 16
    if-ge v1, v2, :cond_0

    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    move v1, v0

    .line 20
    :goto_0
    sget-object v2, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 21
    .line 22
    array-length v3, v2

    .line 23
    if-ge v1, v3, :cond_2

    .line 24
    .line 25
    aget-byte v3, p0, v1

    .line 26
    .line 27
    aget-byte v2, v2, v1

    .line 28
    .line 29
    if-eq v3, v2, :cond_1

    .line 30
    .line 31
    return v0

    .line 32
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    :try_start_0
    array-length v1, v2

    .line 36
    add-int/lit8 v1, v1, 0x4

    .line 37
    .line 38
    array-length v2, p0

    .line 39
    invoke-static {p0, v1, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    if-nez v2, :cond_3

    .line 44
    .line 45
    return v0

    .line 46
    :cond_3
    iget v2, v2, Lbe/stef/rar/util/VInt;->length:I

    .line 47
    .line 48
    add-int/2addr v1, v2

    .line 49
    array-length v2, p0

    .line 50
    invoke-static {p0, v1, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    if-eqz p0, :cond_4

    .line 55
    .line 56
    iget-wide v1, p0, Lbe/stef/rar/util/VInt;->value:J
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 57
    .line 58
    const-wide/16 v3, 0x4

    .line 59
    .line 60
    cmp-long p0, v1, v3

    .line 61
    .line 62
    if-nez p0, :cond_4

    .line 63
    .line 64
    const/4 p0, 0x1

    .line 65
    return p0

    .line 66
    :catch_0
    :cond_4
    :goto_1
    return v0
    .line 67
    .line 68
.end method

.method private static openLogicalInput(Lbe/stef/rar5/Rar5Extractor$LogicalFile5;Ljava/lang/String;)Ljava/io/InputStream;
    .locals 1

    .line 1
    new-instance p1, Lbe/stef/rar5/Rar5MultiVolumeInputStream;

    .line 2
    .line 3
    iget-object v0, p0, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->segments:Ljava/util/List;

    .line 4
    .line 5
    invoke-direct {p1, v0}, Lbe/stef/rar5/Rar5MultiVolumeInputStream;-><init>(Ljava/util/List;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->head:Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 9
    .line 10
    invoke-virtual {v0}, Lbe/stef/rar5/blocks/Rar5FileBlock;->isEncrypted()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->reader:Lbe/stef/rar5/Rar5Reader;

    .line 17
    .line 18
    iget-object p0, p0, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->head:Lbe/stef/rar5/blocks/Rar5FileBlock;

    .line 19
    .line 20
    invoke-virtual {v0, p0, p1}, Lbe/stef/rar5/Rar5Reader;->createDecryptingStream(Lbe/stef/rar5/blocks/Rar5FileBlock;Ljava/io/InputStream;)Ljava/io/InputStream;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    return-object p0

    .line 27
    :cond_0
    new-instance p0, Lbe/stef/rar/exceptions/RarDecryptException;

    .line 28
    .line 29
    const-string p1, "Decryption setup failed"

    .line 30
    .line 31
    invoke-direct {p0, p1}, Lbe/stef/rar/exceptions/RarDecryptException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw p0

    .line 35
    :cond_1
    return-object p1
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

.method private static readArchiveEncryptionInfo(Ljava/lang/String;)Lbe/stef/rar5/extra/Rar5ExtraCrypto;
    .locals 13

    .line 1
    const/16 v0, 0xc8

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    :try_start_0
    invoke-static {p0, v0}, Lbe/stef/rar5/Rar5Extractor;->readFileHeader(Ljava/lang/String;I)[B

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    if-eqz p0, :cond_8

    .line 9
    .line 10
    array-length v0, p0

    .line 11
    sget-object v2, Lbe/stef/rar5/Rar5Constants;->RAR5_SIGNATURE:[B

    .line 12
    .line 13
    array-length v3, v2

    .line 14
    add-int/lit8 v3, v3, 0x14

    .line 15
    .line 16
    if-ge v0, v3, :cond_0

    .line 17
    .line 18
    goto/16 :goto_1

    .line 19
    .line 20
    :cond_0
    array-length v0, v2

    .line 21
    add-int/lit8 v0, v0, 0x4

    .line 22
    .line 23
    array-length v2, p0

    .line 24
    invoke-static {p0, v0, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    if-nez v2, :cond_1

    .line 29
    .line 30
    return-object v1

    .line 31
    :cond_1
    iget v2, v2, Lbe/stef/rar/util/VInt;->length:I

    .line 32
    .line 33
    add-int/2addr v0, v2

    .line 34
    array-length v2, p0

    .line 35
    invoke-static {p0, v0, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    if-eqz v2, :cond_8

    .line 40
    .line 41
    iget-wide v3, v2, Lbe/stef/rar/util/VInt;->value:J

    .line 42
    .line 43
    const-wide/16 v5, 0x4

    .line 44
    .line 45
    cmp-long v3, v3, v5

    .line 46
    .line 47
    if-eqz v3, :cond_2

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    iget v2, v2, Lbe/stef/rar/util/VInt;->length:I

    .line 51
    .line 52
    add-int/2addr v0, v2

    .line 53
    array-length v2, p0

    .line 54
    invoke-static {p0, v0, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    if-nez v2, :cond_3

    .line 59
    .line 60
    return-object v1

    .line 61
    :cond_3
    iget v2, v2, Lbe/stef/rar/util/VInt;->length:I

    .line 62
    .line 63
    add-int/2addr v0, v2

    .line 64
    array-length v2, p0

    .line 65
    invoke-static {p0, v0, v2}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    if-nez v2, :cond_4

    .line 70
    .line 71
    return-object v1

    .line 72
    :cond_4
    iget v3, v2, Lbe/stef/rar/util/VInt;->length:I

    .line 73
    .line 74
    add-int/2addr v0, v3

    .line 75
    array-length v3, p0

    .line 76
    invoke-static {p0, v0, v3}, Lbe/stef/rar/util/VIntReader;->read([BII)Lbe/stef/rar/util/VInt;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    if-nez v3, :cond_5

    .line 81
    .line 82
    return-object v1

    .line 83
    :cond_5
    iget v4, v3, Lbe/stef/rar/util/VInt;->length:I

    .line 84
    .line 85
    add-int/2addr v0, v4

    .line 86
    aget-byte v4, p0, v0

    .line 87
    .line 88
    and-int/lit16 v9, v4, 0xff

    .line 89
    .line 90
    add-int/lit8 v4, v0, 0x1

    .line 91
    .line 92
    add-int/lit8 v5, v0, 0x11

    .line 93
    .line 94
    array-length v6, p0

    .line 95
    if-le v5, v6, :cond_6

    .line 96
    .line 97
    return-object v1

    .line 98
    :cond_6
    invoke-static {p0, v4, v5}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 99
    .line 100
    .line 101
    move-result-object v10

    .line 102
    iget-wide v6, v3, Lbe/stef/rar/util/VInt;->value:J

    .line 103
    .line 104
    const-wide/16 v11, 0x1

    .line 105
    .line 106
    and-long/2addr v6, v11

    .line 107
    const-wide/16 v11, 0x0

    .line 108
    .line 109
    cmp-long v4, v6, v11

    .line 110
    .line 111
    if-eqz v4, :cond_7

    .line 112
    .line 113
    add-int/lit8 v0, v0, 0x1d

    .line 114
    .line 115
    array-length v4, p0

    .line 116
    if-gt v0, v4, :cond_7

    .line 117
    .line 118
    invoke-static {p0, v5, v0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    move-object v11, p0

    .line 123
    goto :goto_0

    .line 124
    :cond_7
    move-object v11, v1

    .line 125
    :goto_0
    iget-wide v5, v2, Lbe/stef/rar/util/VInt;->value:J

    .line 126
    .line 127
    iget-wide v7, v3, Lbe/stef/rar/util/VInt;->value:J

    .line 128
    .line 129
    invoke-static/range {v5 .. v11}, Lbe/stef/rar5/extra/Rar5ExtraCrypto;->createForArchiveEncryption(JJI[B[B)Lbe/stef/rar5/extra/Rar5ExtraCrypto;

    .line 130
    .line 131
    .line 132
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 133
    return-object p0

    .line 134
    :catch_0
    :cond_8
    :goto_1
    return-object v1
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

.method private static readFileHeader(Ljava/lang/String;I)[B
    .locals 2

    .line 1
    new-instance v0, Ljava/io/FileInputStream;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-array p0, p1, [B

    .line 7
    .line 8
    invoke-virtual {v0, p0}, Ljava/io/FileInputStream;->read([B)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-ge v1, p1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, v1}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 15
    .line 16
    .line 17
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    invoke-virtual {v0}, Ljava/io/FileInputStream;->close()V

    .line 19
    .line 20
    .line 21
    return-object p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {v0}, Ljava/io/FileInputStream;->close()V

    .line 25
    .line 26
    .line 27
    return-object p0

    .line 28
    :goto_0
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 29
    :catchall_1
    move-exception p1

    .line 30
    :try_start_2
    invoke-virtual {v0}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :catchall_2
    move-exception v0

    .line 35
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    :goto_1
    throw p1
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

.method public static resetDecoder()V
    .locals 1

    .line 1
    sget-object v0, Lbe/stef/rar5/Rar5Extractor;->sharedDecoder:Lbe/stef/rar5/decompress/Rar5LZDecoder;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lbe/stef/rar5/decompress/Rar5LZDecoder;->reset()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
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

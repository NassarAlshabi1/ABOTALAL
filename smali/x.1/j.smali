.class public final Lx/j;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final k:Lx/j;


# instance fields
.field public final a:F

.field public final b:F

.field public final c:F

.field public final d:F

.field public final e:F

.field public final f:F

.field public final g:[F

.field public final h:F

.field public final i:F

.field public final j:F


# direct methods
.method static constructor <clinit>()V
    .locals 24

    .line 1
    invoke-static {}, Lx/b;->k()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    float-to-double v0, v0

    .line 6
    const-wide v2, 0x404fd4bbab8b494cL    # 63.66197723675813

    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    mul-double/2addr v0, v2

    .line 12
    const-wide/high16 v2, 0x4059000000000000L    # 100.0

    .line 13
    .line 14
    div-double/2addr v0, v2

    .line 15
    double-to-float v0, v0

    .line 16
    sget-object v1, Lx/b;->c:[F

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    aget v5, v1, v4

    .line 20
    .line 21
    sget-object v6, Lx/b;->a:[[F

    .line 22
    .line 23
    aget-object v7, v6, v4

    .line 24
    .line 25
    aget v8, v7, v4

    .line 26
    .line 27
    mul-float/2addr v8, v5

    .line 28
    const/4 v9, 0x1

    .line 29
    aget v10, v1, v9

    .line 30
    .line 31
    aget v11, v7, v9

    .line 32
    .line 33
    mul-float/2addr v11, v10

    .line 34
    add-float/2addr v11, v8

    .line 35
    const/4 v8, 0x2

    .line 36
    aget v12, v1, v8

    .line 37
    .line 38
    aget v7, v7, v8

    .line 39
    .line 40
    mul-float/2addr v7, v12

    .line 41
    add-float/2addr v7, v11

    .line 42
    aget-object v11, v6, v9

    .line 43
    .line 44
    aget v13, v11, v4

    .line 45
    .line 46
    mul-float/2addr v13, v5

    .line 47
    aget v14, v11, v9

    .line 48
    .line 49
    mul-float/2addr v14, v10

    .line 50
    add-float/2addr v14, v13

    .line 51
    aget v11, v11, v8

    .line 52
    .line 53
    mul-float/2addr v11, v12

    .line 54
    add-float/2addr v11, v14

    .line 55
    aget-object v6, v6, v8

    .line 56
    .line 57
    aget v13, v6, v4

    .line 58
    .line 59
    mul-float/2addr v5, v13

    .line 60
    aget v13, v6, v9

    .line 61
    .line 62
    mul-float/2addr v10, v13

    .line 63
    add-float/2addr v10, v5

    .line 64
    aget v5, v6, v8

    .line 65
    .line 66
    mul-float/2addr v12, v5

    .line 67
    add-float/2addr v12, v10

    .line 68
    const/high16 v5, 0x3f800000    # 1.0f

    .line 69
    .line 70
    float-to-double v13, v5

    .line 71
    const-wide v15, 0x3feccccccccccccdL    # 0.9

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    cmpl-double v6, v13, v15

    .line 77
    .line 78
    if-ltz v6, :cond_0

    .line 79
    .line 80
    const v6, 0x3f30a3d7

    .line 81
    .line 82
    .line 83
    :goto_0
    move/from16 v18, v6

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_0
    const v6, 0x3f27ae14

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :goto_1
    neg-float v6, v0

    .line 91
    const/high16 v10, 0x42280000    # 42.0f

    .line 92
    .line 93
    sub-float/2addr v6, v10

    .line 94
    const/high16 v10, 0x42b80000    # 92.0f

    .line 95
    .line 96
    div-float/2addr v6, v10

    .line 97
    float-to-double v13, v6

    .line 98
    invoke-static {v13, v14}, Ljava/lang/Math;->exp(D)D

    .line 99
    .line 100
    .line 101
    move-result-wide v13

    .line 102
    double-to-float v6, v13

    .line 103
    const v10, 0x3e8e38e4

    .line 104
    .line 105
    .line 106
    mul-float/2addr v6, v10

    .line 107
    const/high16 v10, 0x3f800000    # 1.0f

    .line 108
    .line 109
    sub-float v6, v10, v6

    .line 110
    .line 111
    mul-float/2addr v6, v5

    .line 112
    float-to-double v13, v6

    .line 113
    const-wide/high16 v15, 0x3ff0000000000000L    # 1.0

    .line 114
    .line 115
    cmpl-double v15, v13, v15

    .line 116
    .line 117
    if-lez v15, :cond_1

    .line 118
    .line 119
    move v6, v10

    .line 120
    goto :goto_2

    .line 121
    :cond_1
    const-wide/16 v15, 0x0

    .line 122
    .line 123
    cmpg-double v13, v13, v15

    .line 124
    .line 125
    if-gez v13, :cond_2

    .line 126
    .line 127
    const/4 v6, 0x0

    .line 128
    :cond_2
    :goto_2
    const/high16 v13, 0x42c80000    # 100.0f

    .line 129
    .line 130
    div-float v14, v13, v7

    .line 131
    .line 132
    mul-float/2addr v14, v6

    .line 133
    add-float/2addr v14, v10

    .line 134
    sub-float/2addr v14, v6

    .line 135
    div-float v15, v13, v11

    .line 136
    .line 137
    mul-float/2addr v15, v6

    .line 138
    add-float/2addr v15, v10

    .line 139
    sub-float/2addr v15, v6

    .line 140
    div-float/2addr v13, v12

    .line 141
    mul-float/2addr v13, v6

    .line 142
    add-float/2addr v13, v10

    .line 143
    sub-float/2addr v13, v6

    .line 144
    const/4 v6, 0x3

    .line 145
    move-wide/from16 v16, v2

    .line 146
    .line 147
    new-array v2, v6, [F

    .line 148
    .line 149
    aput v14, v2, v4

    .line 150
    .line 151
    aput v15, v2, v9

    .line 152
    .line 153
    aput v13, v2, v8

    .line 154
    .line 155
    const/high16 v3, 0x40a00000    # 5.0f

    .line 156
    .line 157
    mul-float/2addr v3, v0

    .line 158
    add-float/2addr v3, v10

    .line 159
    div-float v3, v10, v3

    .line 160
    .line 161
    mul-float v13, v3, v3

    .line 162
    .line 163
    mul-float/2addr v13, v3

    .line 164
    mul-float/2addr v13, v3

    .line 165
    sub-float/2addr v10, v13

    .line 166
    mul-float/2addr v13, v0

    .line 167
    const v3, 0x3dcccccd

    .line 168
    .line 169
    .line 170
    mul-float/2addr v3, v10

    .line 171
    mul-float/2addr v3, v10

    .line 172
    const-wide/high16 v14, 0x4014000000000000L    # 5.0

    .line 173
    .line 174
    move v10, v4

    .line 175
    float-to-double v4, v0

    .line 176
    mul-double/2addr v4, v14

    .line 177
    invoke-static {v4, v5}, Ljava/lang/Math;->cbrt(D)D

    .line 178
    .line 179
    .line 180
    move-result-wide v4

    .line 181
    double-to-float v0, v4

    .line 182
    mul-float/2addr v3, v0

    .line 183
    add-float/2addr v3, v13

    .line 184
    invoke-static {}, Lx/b;->k()F

    .line 185
    .line 186
    .line 187
    move-result v0

    .line 188
    aget v1, v1, v9

    .line 189
    .line 190
    div-float v14, v0, v1

    .line 191
    .line 192
    float-to-double v0, v14

    .line 193
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 194
    .line 195
    .line 196
    move-result-wide v4

    .line 197
    double-to-float v4, v4

    .line 198
    const v5, 0x3fbd70a4

    .line 199
    .line 200
    .line 201
    add-float v23, v4, v5

    .line 202
    .line 203
    const-wide v4, 0x3fc999999999999aL    # 0.2

    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    invoke-static {v0, v1, v4, v5}, Ljava/lang/Math;->pow(DD)D

    .line 209
    .line 210
    .line 211
    move-result-wide v0

    .line 212
    double-to-float v0, v0

    .line 213
    const v1, 0x3f39999a

    .line 214
    .line 215
    .line 216
    div-float/2addr v1, v0

    .line 217
    aget v0, v2, v10

    .line 218
    .line 219
    mul-float/2addr v0, v3

    .line 220
    mul-float/2addr v0, v7

    .line 221
    float-to-double v4, v0

    .line 222
    div-double v4, v4, v16

    .line 223
    .line 224
    move v7, v8

    .line 225
    move v0, v9

    .line 226
    const-wide v8, 0x3fdae147ae147ae1L    # 0.42

    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->pow(DD)D

    .line 232
    .line 233
    .line 234
    move-result-wide v4

    .line 235
    double-to-float v4, v4

    .line 236
    aget v5, v2, v0

    .line 237
    .line 238
    mul-float/2addr v5, v3

    .line 239
    mul-float/2addr v5, v11

    .line 240
    move v13, v0

    .line 241
    move v11, v1

    .line 242
    float-to-double v0, v5

    .line 243
    div-double v0, v0, v16

    .line 244
    .line 245
    invoke-static {v0, v1, v8, v9}, Ljava/lang/Math;->pow(DD)D

    .line 246
    .line 247
    .line 248
    move-result-wide v0

    .line 249
    double-to-float v0, v0

    .line 250
    aget v1, v2, v7

    .line 251
    .line 252
    mul-float/2addr v1, v3

    .line 253
    mul-float/2addr v1, v12

    .line 254
    move v5, v10

    .line 255
    move v12, v11

    .line 256
    float-to-double v10, v1

    .line 257
    div-double v10, v10, v16

    .line 258
    .line 259
    invoke-static {v10, v11, v8, v9}, Ljava/lang/Math;->pow(DD)D

    .line 260
    .line 261
    .line 262
    move-result-wide v8

    .line 263
    double-to-float v1, v8

    .line 264
    new-array v8, v6, [F

    .line 265
    .line 266
    aput v4, v8, v5

    .line 267
    .line 268
    aput v0, v8, v13

    .line 269
    .line 270
    aput v1, v8, v7

    .line 271
    .line 272
    aget v0, v8, v5

    .line 273
    .line 274
    const/high16 v1, 0x43c80000    # 400.0f

    .line 275
    .line 276
    mul-float v4, v0, v1

    .line 277
    .line 278
    const v9, 0x41d90a3d

    .line 279
    .line 280
    .line 281
    add-float/2addr v0, v9

    .line 282
    div-float/2addr v4, v0

    .line 283
    aget v0, v8, v13

    .line 284
    .line 285
    mul-float v10, v0, v1

    .line 286
    .line 287
    add-float/2addr v0, v9

    .line 288
    div-float/2addr v10, v0

    .line 289
    aget v0, v8, v7

    .line 290
    .line 291
    mul-float/2addr v1, v0

    .line 292
    add-float/2addr v0, v9

    .line 293
    div-float/2addr v1, v0

    .line 294
    new-array v0, v6, [F

    .line 295
    .line 296
    aput v4, v0, v5

    .line 297
    .line 298
    aput v10, v0, v13

    .line 299
    .line 300
    aput v1, v0, v7

    .line 301
    .line 302
    const/high16 v1, 0x40000000    # 2.0f

    .line 303
    .line 304
    aget v4, v0, v5

    .line 305
    .line 306
    mul-float/2addr v4, v1

    .line 307
    aget v1, v0, v13

    .line 308
    .line 309
    add-float/2addr v4, v1

    .line 310
    const v1, 0x3d4ccccd

    .line 311
    .line 312
    .line 313
    aget v0, v0, v7

    .line 314
    .line 315
    mul-float/2addr v0, v1

    .line 316
    add-float/2addr v0, v4

    .line 317
    mul-float v15, v0, v12

    .line 318
    .line 319
    new-instance v13, Lx/j;

    .line 320
    .line 321
    float-to-double v0, v3

    .line 322
    const-wide/high16 v4, 0x3fd0000000000000L    # 0.25

    .line 323
    .line 324
    invoke-static {v0, v1, v4, v5}, Ljava/lang/Math;->pow(DD)D

    .line 325
    .line 326
    .line 327
    move-result-wide v0

    .line 328
    double-to-float v0, v0

    .line 329
    move/from16 v17, v12

    .line 330
    .line 331
    move/from16 v22, v0

    .line 332
    .line 333
    move-object/from16 v20, v2

    .line 334
    .line 335
    move/from16 v21, v3

    .line 336
    .line 337
    move/from16 v16, v12

    .line 338
    .line 339
    const/high16 v19, 0x3f800000    # 1.0f

    .line 340
    .line 341
    invoke-direct/range {v13 .. v23}, Lx/j;-><init>(FFFFFF[FFFF)V

    .line 342
    .line 343
    .line 344
    sput-object v13, Lx/j;->k:Lx/j;

    .line 345
    .line 346
    return-void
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

.method public constructor <init>(FFFFFF[FFFF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lx/j;->f:F

    .line 5
    .line 6
    iput p2, p0, Lx/j;->a:F

    .line 7
    .line 8
    iput p3, p0, Lx/j;->b:F

    .line 9
    .line 10
    iput p4, p0, Lx/j;->c:F

    .line 11
    .line 12
    iput p5, p0, Lx/j;->d:F

    .line 13
    .line 14
    iput p6, p0, Lx/j;->e:F

    .line 15
    .line 16
    iput-object p7, p0, Lx/j;->g:[F

    .line 17
    .line 18
    iput p8, p0, Lx/j;->h:F

    .line 19
    .line 20
    iput p9, p0, Lx/j;->i:F

    .line 21
    .line 22
    iput p10, p0, Lx/j;->j:F

    .line 23
    .line 24
    return-void
.end method

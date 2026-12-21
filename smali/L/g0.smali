.class public final LL/g0;
.super LW0/i;
.source "SourceFile"

# interfaces
.implements LV0/l;


# instance fields
.field public final synthetic b:LL/M;

.field public final synthetic c:LL/m;


# direct methods
.method public constructor <init>(LL/M;LL/m;)V
    .locals 0

    .line 1
    iput-object p1, p0, LL/g0;->b:LL/M;

    .line 2
    .line 3
    iput-object p2, p0, LL/g0;->c:LL/m;

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    invoke-direct {p0, p1}, LW0/i;-><init>(I)V

    .line 7
    .line 8
    .line 9
    return-void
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


# virtual methods
.method public final c(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Ljava/lang/Throwable;

    .line 6
    .line 7
    iget-object v2, v0, LL/g0;->b:LL/M;

    .line 8
    .line 9
    invoke-virtual {v2, v1}, LL/M;->c(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, LL/g0;->c:LL/m;

    .line 13
    .line 14
    iget-object v2, v2, LL/m;->c:Ljava/lang/Object;

    .line 15
    .line 16
    move-object v3, v2

    .line 17
    check-cast v3, Lh1/c;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v3, v1, v2}, Lh1/c;->g(Ljava/lang/Throwable;Z)Z

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    sget-object v9, Lh1/c;->c:Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;

    .line 27
    .line 28
    invoke-virtual {v9, v3}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->get(Ljava/lang/Object;)J

    .line 29
    .line 30
    .line 31
    move-result-wide v4

    .line 32
    sget-object v10, Lh1/c;->b:Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;

    .line 33
    .line 34
    invoke-virtual {v10, v3}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->get(Ljava/lang/Object;)J

    .line 35
    .line 36
    .line 37
    move-result-wide v6

    .line 38
    const/4 v11, 0x1

    .line 39
    invoke-virtual {v3, v6, v7, v11}, Lh1/c;->r(JZ)Z

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    if-eqz v8, :cond_1

    .line 44
    .line 45
    invoke-virtual {v3}, Lh1/c;->m()Ljava/lang/Throwable;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    new-instance v5, Lh1/h;

    .line 50
    .line 51
    invoke-direct {v5, v4}, Lh1/h;-><init>(Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    goto/16 :goto_4

    .line 55
    .line 56
    :cond_1
    const-wide v13, 0xfffffffffffffffL

    .line 57
    .line 58
    .line 59
    .line 60
    .line 61
    and-long/2addr v6, v13

    .line 62
    cmp-long v4, v4, v6

    .line 63
    .line 64
    sget-object v13, Lh1/j;->a:Lh1/i;

    .line 65
    .line 66
    if-ltz v4, :cond_2

    .line 67
    .line 68
    :goto_0
    move-object v5, v13

    .line 69
    goto/16 :goto_4

    .line 70
    .line 71
    :cond_2
    sget-object v8, Lh1/e;->k:LB0/a;

    .line 72
    .line 73
    sget-object v4, Lh1/c;->g:Ljava/util/concurrent/atomic/AtomicReferenceFieldUpdater;

    .line 74
    .line 75
    invoke-virtual {v4, v3}, Ljava/util/concurrent/atomic/AtomicReferenceFieldUpdater;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    check-cast v4, Lh1/k;

    .line 80
    .line 81
    :goto_1
    invoke-virtual {v10, v3}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->get(Ljava/lang/Object;)J

    .line 82
    .line 83
    .line 84
    move-result-wide v5

    .line 85
    invoke-virtual {v3, v5, v6, v11}, Lh1/c;->r(JZ)Z

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    if-eqz v5, :cond_3

    .line 90
    .line 91
    invoke-virtual {v3}, Lh1/c;->m()Ljava/lang/Throwable;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    new-instance v5, Lh1/h;

    .line 96
    .line 97
    invoke-direct {v5, v4}, Lh1/h;-><init>(Ljava/lang/Throwable;)V

    .line 98
    .line 99
    .line 100
    goto :goto_4

    .line 101
    :cond_3
    invoke-virtual {v9, v3}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->getAndIncrement(Ljava/lang/Object;)J

    .line 102
    .line 103
    .line 104
    move-result-wide v6

    .line 105
    sget v5, Lh1/e;->b:I

    .line 106
    .line 107
    int-to-long v14, v5

    .line 108
    div-long v11, v6, v14

    .line 109
    .line 110
    rem-long v14, v6, v14

    .line 111
    .line 112
    long-to-int v5, v14

    .line 113
    iget-wide v14, v4, Lk1/t;->c:J

    .line 114
    .line 115
    cmp-long v14, v14, v11

    .line 116
    .line 117
    if-eqz v14, :cond_6

    .line 118
    .line 119
    invoke-virtual {v3, v11, v12, v4}, Lh1/c;->l(JLh1/k;)Lh1/k;

    .line 120
    .line 121
    .line 122
    move-result-object v11

    .line 123
    if-nez v11, :cond_5

    .line 124
    .line 125
    :cond_4
    :goto_2
    const/4 v11, 0x1

    .line 126
    goto :goto_1

    .line 127
    :cond_5
    move-object v4, v11

    .line 128
    :cond_6
    invoke-virtual/range {v3 .. v8}, Lh1/c;->A(Lh1/k;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v11

    .line 132
    sget-object v12, Lh1/e;->m:LB0/a;

    .line 133
    .line 134
    if-ne v11, v12, :cond_9

    .line 135
    .line 136
    instance-of v9, v8, Lf1/p0;

    .line 137
    .line 138
    if-eqz v9, :cond_7

    .line 139
    .line 140
    check-cast v8, Lf1/p0;

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_7
    const/4 v8, 0x0

    .line 144
    :goto_3
    if-eqz v8, :cond_8

    .line 145
    .line 146
    invoke-interface {v8, v4, v5}, Lf1/p0;->a(Lk1/t;I)V

    .line 147
    .line 148
    .line 149
    :cond_8
    invoke-virtual {v3, v6, v7}, Lh1/c;->C(J)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v4}, Lk1/t;->h()V

    .line 153
    .line 154
    .line 155
    goto :goto_0

    .line 156
    :cond_9
    sget-object v5, Lh1/e;->o:LB0/a;

    .line 157
    .line 158
    if-ne v11, v5, :cond_a

    .line 159
    .line 160
    invoke-virtual {v3}, Lh1/c;->p()J

    .line 161
    .line 162
    .line 163
    move-result-wide v11

    .line 164
    cmp-long v5, v6, v11

    .line 165
    .line 166
    if-gez v5, :cond_4

    .line 167
    .line 168
    invoke-virtual {v4}, Lk1/d;->a()V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_a
    sget-object v5, Lh1/e;->n:LB0/a;

    .line 173
    .line 174
    if-eq v11, v5, :cond_e

    .line 175
    .line 176
    invoke-virtual {v4}, Lk1/d;->a()V

    .line 177
    .line 178
    .line 179
    move-object v5, v11

    .line 180
    :goto_4
    instance-of v4, v5, Lh1/i;

    .line 181
    .line 182
    if-nez v4, :cond_b

    .line 183
    .line 184
    goto :goto_5

    .line 185
    :cond_b
    const/4 v5, 0x0

    .line 186
    :goto_5
    if-eqz v5, :cond_d

    .line 187
    .line 188
    check-cast v5, LL/d0;

    .line 189
    .line 190
    iget-object v4, v5, LL/d0;->b:Lf1/l;

    .line 191
    .line 192
    if-nez v1, :cond_c

    .line 193
    .line 194
    new-instance v5, Ljava/util/concurrent/CancellationException;

    .line 195
    .line 196
    const-string v6, "DataStore scope was cancelled before updateData could complete"

    .line 197
    .line 198
    invoke-direct {v5, v6}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    goto :goto_6

    .line 202
    :cond_c
    move-object v5, v1

    .line 203
    :goto_6
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 204
    .line 205
    .line 206
    new-instance v6, Lf1/n;

    .line 207
    .line 208
    invoke-direct {v6, v5, v2}, Lf1/n;-><init>(Ljava/lang/Throwable;Z)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v4, v6}, Lf1/d0;->H(Ljava/lang/Object;)Z

    .line 212
    .line 213
    .line 214
    sget-object v4, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    .line 215
    .line 216
    sget-object v12, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    .line 217
    .line 218
    goto :goto_7

    .line 219
    :cond_d
    const/4 v12, 0x0

    .line 220
    :goto_7
    if-nez v12, :cond_0

    .line 221
    .line 222
    sget-object v1, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    .line 223
    .line 224
    return-object v1

    .line 225
    :cond_e
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 226
    .line 227
    const-string v2, "unexpected"

    .line 228
    .line 229
    invoke-direct {v1, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    throw v1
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

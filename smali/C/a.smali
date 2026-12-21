.class public final LC/a;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:I

.field public b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;)V
    .locals 0

    .line 1
    iput p2, p0, LC/a;->a:I

    iput-object p1, p0, LC/a;->b:Ljava/lang/Object;

    iput-object p3, p0, LC/a;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;IZ)V
    .locals 0

    .line 2
    iput p3, p0, LC/a;->a:I

    iput-object p1, p0, LC/a;->c:Ljava/lang/Object;

    iput-object p2, p0, LC/a;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private final a()V
    .locals 3

    .line 1
    iget-object v0, p0, LC/a;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lx0/g;

    .line 4
    .line 5
    iget-object v0, v0, Lx0/g;->e:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Lx0/g;

    .line 11
    .line 12
    iget-object v1, v1, Lx0/g;->f:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v1, Lx0/b;

    .line 15
    .line 16
    iget-object v2, p0, LC/a;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v2, Lx0/d;

    .line 19
    .line 20
    invoke-virtual {v2}, Lx0/d;->c()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-interface {v1, v2}, Lx0/b;->a(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    monitor-exit v0

    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception v1

    .line 30
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    throw v1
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


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, LC/a;->a:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, LC/a;->c:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lx0/g;

    .line 9
    .line 10
    :try_start_0
    iget-object v1, v0, Lx0/g;->e:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v1, Lcom/google/android/play/core/integrity/bd;

    .line 13
    .line 14
    iget-object v2, p0, LC/a;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v2, Lx0/d;

    .line 17
    .line 18
    invoke-virtual {v2}, Lx0/d;->c()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-virtual {v1, v2}, Lcom/google/android/play/core/integrity/bd;->then(Ljava/lang/Object;)Lx0/d;

    .line 23
    .line 24
    .line 25
    move-result-object v1
    :try_end_0
    .catch Lx0/c; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    new-instance v1, Ljava/lang/NullPointerException;

    .line 29
    .line 30
    const-string v2, "Continuation returned null"

    .line 31
    .line 32
    invoke-direct {v1, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lx0/g;->b(Ljava/lang/Exception;)V

    .line 36
    .line 37
    .line 38
    goto :goto_2

    .line 39
    :cond_0
    sget-object v2, Lx0/f;->b:Lx0/i;

    .line 40
    .line 41
    invoke-virtual {v1, v2, v0}, Lx0/d;->a(Ljava/util/concurrent/Executor;Lx0/b;)Lx0/j;

    .line 42
    .line 43
    .line 44
    check-cast v1, Lx0/j;

    .line 45
    .line 46
    iget-object v3, v1, Lx0/j;->b:Lx0/h;

    .line 47
    .line 48
    new-instance v4, Lx0/g;

    .line 49
    .line 50
    invoke-direct {v4, v2, v0}, Lx0/g;-><init>(Ljava/util/concurrent/Executor;Lx0/a;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v3, v4}, Lx0/h;->a(Lx0/g;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1}, Lx0/j;->h()V

    .line 57
    .line 58
    .line 59
    new-instance v4, Lx0/g;

    .line 60
    .line 61
    invoke-direct {v4, v2, v0}, Lx0/g;-><init>(Ljava/util/concurrent/Executor;Lx0/g;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v3, v4}, Lx0/h;->a(Lx0/g;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1}, Lx0/j;->h()V

    .line 68
    .line 69
    .line 70
    goto :goto_2

    .line 71
    :catch_0
    move-exception v1

    .line 72
    goto :goto_0

    .line 73
    :catch_1
    move-exception v1

    .line 74
    goto :goto_1

    .line 75
    :goto_0
    invoke-virtual {v0, v1}, Lx0/g;->b(Ljava/lang/Exception;)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :catch_2
    invoke-virtual {v0}, Lx0/g;->c()V

    .line 80
    .line 81
    .line 82
    goto :goto_2

    .line 83
    :goto_1
    invoke-virtual {v1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    instance-of v2, v2, Ljava/lang/Exception;

    .line 88
    .line 89
    if-eqz v2, :cond_1

    .line 90
    .line 91
    invoke-virtual {v1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Ljava/lang/Exception;

    .line 96
    .line 97
    invoke-virtual {v0, v1}, Lx0/g;->b(Ljava/lang/Exception;)V

    .line 98
    .line 99
    .line 100
    goto :goto_2

    .line 101
    :cond_1
    invoke-virtual {v0, v1}, Lx0/g;->b(Ljava/lang/Exception;)V

    .line 102
    .line 103
    .line 104
    :goto_2
    return-void

    .line 105
    :pswitch_0
    invoke-direct {p0}, LC/a;->a()V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_1
    iget-object v0, p0, LC/a;->c:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v0, Lx0/g;

    .line 112
    .line 113
    iget-object v0, v0, Lx0/g;->e:Ljava/lang/Object;

    .line 114
    .line 115
    monitor-enter v0

    .line 116
    :try_start_1
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast v1, Lx0/g;

    .line 119
    .line 120
    iget-object v1, v1, Lx0/g;->f:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v1, Lx0/a;

    .line 123
    .line 124
    iget-object v2, p0, LC/a;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v2, Lx0/d;

    .line 127
    .line 128
    invoke-virtual {v2}, Lx0/d;->b()Ljava/lang/Exception;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    if-eqz v2, :cond_2

    .line 133
    .line 134
    invoke-interface {v1, v2}, Lx0/a;->b(Ljava/lang/Exception;)V

    .line 135
    .line 136
    .line 137
    monitor-exit v0

    .line 138
    return-void

    .line 139
    :catchall_0
    move-exception v1

    .line 140
    goto :goto_3

    .line 141
    :cond_2
    new-instance v1, Ljava/lang/NullPointerException;

    .line 142
    .line 143
    const-string v2, "null reference"

    .line 144
    .line 145
    invoke-direct {v1, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    throw v1

    .line 149
    :goto_3
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 150
    throw v1

    .line 151
    :pswitch_2
    iget-object v0, p0, LC/a;->b:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast v0, Ljava/lang/ref/WeakReference;

    .line 154
    .line 155
    invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Lm/t;

    .line 160
    .line 161
    if-nez v0, :cond_3

    .line 162
    .line 163
    goto :goto_4

    .line 164
    :cond_3
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast v1, Landroid/graphics/Typeface;

    .line 167
    .line 168
    iget-boolean v2, v0, Lm/t;->m:Z

    .line 169
    .line 170
    if-eqz v2, :cond_4

    .line 171
    .line 172
    iget-object v2, v0, Lm/t;->a:Landroid/widget/TextView;

    .line 173
    .line 174
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    .line 175
    .line 176
    .line 177
    iput-object v1, v0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 178
    .line 179
    :cond_4
    :goto_4
    return-void

    .line 180
    :pswitch_3
    iget-object v0, p0, LC/a;->b:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast v0, Lm/e;

    .line 183
    .line 184
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v1, Lm/h;

    .line 187
    .line 188
    iget-object v2, v1, Lm/h;->g:Landroidx/appcompat/widget/ActionMenuView;

    .line 189
    .line 190
    if-eqz v2, :cond_7

    .line 191
    .line 192
    invoke-virtual {v2}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    if-eqz v2, :cond_7

    .line 197
    .line 198
    invoke-virtual {v0}, Ll/n;->b()Z

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    if-eqz v2, :cond_5

    .line 203
    .line 204
    goto :goto_5

    .line 205
    :cond_5
    iget-object v2, v0, Ll/n;->e:Landroid/view/View;

    .line 206
    .line 207
    if-nez v2, :cond_6

    .line 208
    .line 209
    goto :goto_6

    .line 210
    :cond_6
    const/4 v2, 0x0

    .line 211
    invoke-virtual {v0, v2, v2, v2, v2}, Ll/n;->d(IIZZ)V

    .line 212
    .line 213
    .line 214
    :goto_5
    iput-object v0, v1, Lm/h;->t:Lm/e;

    .line 215
    .line 216
    :cond_7
    :goto_6
    const/4 v0, 0x0

    .line 217
    iput-object v0, v1, Lm/h;->v:LC/a;

    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_4
    iget-object v0, p0, LC/a;->c:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast v0, Lk1/i;

    .line 223
    .line 224
    iget-object v1, v0, Lk1/i;->c:Lf1/s;

    .line 225
    .line 226
    const/4 v2, 0x0

    .line 227
    :cond_8
    :try_start_2
    iget-object v3, p0, LC/a;->b:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast v3, Ljava/lang/Runnable;

    .line 230
    .line 231
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 232
    .line 233
    .line 234
    goto :goto_7

    .line 235
    :catchall_1
    move-exception v3

    .line 236
    sget-object v4, LM0/i;->a:LM0/i;

    .line 237
    .line 238
    invoke-static {v4, v3}, Lf1/w;->e(LM0/h;Ljava/lang/Throwable;)V

    .line 239
    .line 240
    .line 241
    :goto_7
    invoke-virtual {v0}, Lk1/i;->h()Ljava/lang/Runnable;

    .line 242
    .line 243
    .line 244
    move-result-object v3

    .line 245
    if-nez v3, :cond_9

    .line 246
    .line 247
    goto :goto_8

    .line 248
    :cond_9
    iput-object v3, p0, LC/a;->b:Ljava/lang/Object;

    .line 249
    .line 250
    add-int/lit8 v2, v2, 0x1

    .line 251
    .line 252
    const/16 v3, 0x10

    .line 253
    .line 254
    if-lt v2, v3, :cond_8

    .line 255
    .line 256
    invoke-virtual {v1}, Lf1/s;->e()Z

    .line 257
    .line 258
    .line 259
    move-result v3

    .line 260
    if-eqz v3, :cond_8

    .line 261
    .line 262
    invoke-virtual {v1, v0, p0}, Lf1/s;->c(LM0/h;Ljava/lang/Runnable;)V

    .line 263
    .line 264
    .line 265
    :goto_8
    return-void

    .line 266
    :pswitch_5
    iget-object v0, p0, LC/a;->b:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast v0, LC/j;

    .line 269
    .line 270
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 271
    .line 272
    invoke-virtual {v0, v1}, LC/j;->accept(Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :pswitch_6
    iget-object v0, p0, LC/a;->b:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast v0, LB0/a;

    .line 279
    .line 280
    iget-object v1, p0, LC/a;->c:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast v1, Landroid/graphics/Typeface;

    .line 283
    .line 284
    iget-object v0, v0, LB0/a;->b:Ljava/lang/Object;

    .line 285
    .line 286
    check-cast v0, Lm/s;

    .line 287
    .line 288
    if-eqz v0, :cond_a

    .line 289
    .line 290
    invoke-virtual {v0, v1}, Lm/s;->b(Landroid/graphics/Typeface;)V

    .line 291
    .line 292
    .line 293
    :cond_a
    return-void

    .line 294
    nop

    .line 295
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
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

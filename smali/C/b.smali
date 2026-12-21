.class public final LC/b;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(LB0/a;I)V
    .locals 0

    const/4 p2, 0x0

    iput p2, p0, LC/b;->a:I

    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, LC/b;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, LC/b;->a:I

    iput-object p1, p0, LC/b;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lx0/g;Lx0/d;)V
    .locals 0

    const/16 p2, 0x9

    iput p2, p0, LC/b;->a:I

    .line 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, LC/b;->b:Ljava/lang/Object;

    return-void
.end method

.method private final a()V
    .locals 2

    .line 1
    iget-object v0, p0, LC/b;->b:Ljava/lang/Object;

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
    iget-object v1, p0, LC/b;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Lx0/g;

    .line 11
    .line 12
    iget-object v1, v1, Lx0/g;->f:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v1, Lx0/g;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-virtual {v1}, Lx0/g;->c()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catchall_0
    move-exception v1

    .line 23
    goto :goto_1

    .line 24
    :cond_0
    :goto_0
    monitor-exit v0

    .line 25
    return-void

    .line 26
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw v1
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


# virtual methods
.method public final run()V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, LC/b;->a:I

    .line 4
    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Lx0/g;

    .line 16
    .line 17
    iget-object v2, v0, Lx0/g;->e:Ljava/lang/Object;

    .line 18
    .line 19
    monitor-enter v2

    .line 20
    :try_start_0
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lx0/g;

    .line 23
    .line 24
    iget-object v0, v0, Lx0/g;->f:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, LC/c;

    .line 27
    .line 28
    invoke-virtual {v0}, LC/c;->e()V

    .line 29
    .line 30
    .line 31
    monitor-exit v2

    .line 32
    return-void

    .line 33
    :catchall_0
    move-exception v0

    .line 34
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    throw v0

    .line 36
    :pswitch_0
    invoke-direct {v1}, LC/b;->a()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v0, Landroidx/appcompat/widget/Toolbar;

    .line 43
    .line 44
    iget-object v0, v0, Landroidx/appcompat/widget/Toolbar;->a:Landroidx/appcompat/widget/ActionMenuView;

    .line 45
    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    iget-object v0, v0, Landroidx/appcompat/widget/ActionMenuView;->u:Lm/h;

    .line 49
    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    invoke-virtual {v0}, Lm/h;->k()Z

    .line 53
    .line 54
    .line 55
    :cond_0
    return-void

    .line 56
    :pswitch_2
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Lm/A;

    .line 59
    .line 60
    iput-object v4, v0, Lm/A;->o:LC/b;

    .line 61
    .line 62
    invoke-virtual {v0}, Lm/A;->drawableStateChanged()V

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :pswitch_3
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v0, Lh/e;

    .line 69
    .line 70
    invoke-virtual {v0, v6}, Lh/e;->a(Z)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :pswitch_4
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v0, Landroidx/recyclerview/widget/StaggeredGridLayoutManager;

    .line 80
    .line 81
    invoke-virtual {v0}, Landroidx/recyclerview/widget/StaggeredGridLayoutManager;->J()Z

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :pswitch_5
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v0, Landroidx/recyclerview/widget/RecyclerView;

    .line 88
    .line 89
    iget-object v0, v0, Landroidx/recyclerview/widget/RecyclerView;->F:LY/t;

    .line 90
    .line 91
    if-eqz v0, :cond_e

    .line 92
    .line 93
    check-cast v0, LY/c;

    .line 94
    .line 95
    iget-object v6, v0, LY/c;->e:Ljava/util/ArrayList;

    .line 96
    .line 97
    iget-object v7, v0, LY/c;->i:Ljava/util/ArrayList;

    .line 98
    .line 99
    iget-object v8, v0, LY/c;->k:Ljava/util/ArrayList;

    .line 100
    .line 101
    iget-object v9, v0, LY/c;->j:Ljava/util/ArrayList;

    .line 102
    .line 103
    invoke-virtual {v6}, Ljava/util/ArrayList;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result v10

    .line 107
    iget-object v11, v0, LY/c;->g:Ljava/util/ArrayList;

    .line 108
    .line 109
    invoke-virtual {v11}, Ljava/util/ArrayList;->isEmpty()Z

    .line 110
    .line 111
    .line 112
    move-result v12

    .line 113
    iget-object v13, v0, LY/c;->h:Ljava/util/ArrayList;

    .line 114
    .line 115
    invoke-virtual {v13}, Ljava/util/ArrayList;->isEmpty()Z

    .line 116
    .line 117
    .line 118
    move-result v14

    .line 119
    iget-object v15, v0, LY/c;->f:Ljava/util/ArrayList;

    .line 120
    .line 121
    invoke-virtual {v15}, Ljava/util/ArrayList;->isEmpty()Z

    .line 122
    .line 123
    .line 124
    move-result v16

    .line 125
    if-eqz v10, :cond_1

    .line 126
    .line 127
    if-eqz v12, :cond_1

    .line 128
    .line 129
    if-eqz v16, :cond_1

    .line 130
    .line 131
    if-eqz v14, :cond_1

    .line 132
    .line 133
    goto/16 :goto_4

    .line 134
    .line 135
    :cond_1
    invoke-virtual {v6}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 136
    .line 137
    .line 138
    move-result-object v17

    .line 139
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    .line 140
    .line 141
    .line 142
    move-result v18

    .line 143
    if-nez v18, :cond_d

    .line 144
    .line 145
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 146
    .line 147
    .line 148
    if-nez v12, :cond_4

    .line 149
    .line 150
    new-instance v6, Ljava/util/ArrayList;

    .line 151
    .line 152
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v6, v11}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 156
    .line 157
    .line 158
    invoke-virtual {v9, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    invoke-virtual {v11}, Ljava/util/ArrayList;->clear()V

    .line 162
    .line 163
    .line 164
    if-eqz v10, :cond_3

    .line 165
    .line 166
    invoke-virtual {v6}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 167
    .line 168
    .line 169
    move-result-object v11

    .line 170
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 171
    .line 172
    .line 173
    move-result v17

    .line 174
    if-nez v17, :cond_2

    .line 175
    .line 176
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v9, v6}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    goto :goto_0

    .line 183
    :cond_2
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    invoke-static {v0}, LC1/b;->o(Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    throw v4

    .line 191
    :cond_3
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    invoke-static {v0}, LC1/b;->o(Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    throw v4

    .line 199
    :cond_4
    :goto_0
    if-nez v14, :cond_7

    .line 200
    .line 201
    new-instance v6, Ljava/util/ArrayList;

    .line 202
    .line 203
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v6, v13}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 207
    .line 208
    .line 209
    invoke-virtual {v8, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    invoke-virtual {v13}, Ljava/util/ArrayList;->clear()V

    .line 213
    .line 214
    .line 215
    if-eqz v10, :cond_6

    .line 216
    .line 217
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 218
    .line 219
    .line 220
    move-result v9

    .line 221
    if-gtz v9, :cond_5

    .line 222
    .line 223
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v8, v6}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    goto :goto_1

    .line 230
    :cond_5
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    invoke-static {v0}, LC1/b;->o(Ljava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    throw v4

    .line 238
    :cond_6
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    invoke-static {v0}, LC1/b;->o(Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    throw v4

    .line 246
    :cond_7
    :goto_1
    if-nez v16, :cond_e

    .line 247
    .line 248
    new-instance v4, Ljava/util/ArrayList;

    .line 249
    .line 250
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v4, v15}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 254
    .line 255
    .line 256
    invoke-virtual {v7, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 257
    .line 258
    .line 259
    invoke-virtual {v15}, Ljava/util/ArrayList;->clear()V

    .line 260
    .line 261
    .line 262
    if-eqz v10, :cond_a

    .line 263
    .line 264
    if-eqz v12, :cond_a

    .line 265
    .line 266
    if-nez v14, :cond_8

    .line 267
    .line 268
    goto :goto_2

    .line 269
    :cond_8
    invoke-virtual {v4}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 274
    .line 275
    .line 276
    move-result v2

    .line 277
    if-nez v2, :cond_9

    .line 278
    .line 279
    invoke-virtual {v4}, Ljava/util/ArrayList;->clear()V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v7, v4}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    goto :goto_4

    .line 286
    :cond_9
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 291
    .line 292
    .line 293
    new-instance v0, Ljava/lang/ClassCastException;

    .line 294
    .line 295
    invoke-direct {v0}, Ljava/lang/ClassCastException;-><init>()V

    .line 296
    .line 297
    .line 298
    throw v0

    .line 299
    :cond_a
    :goto_2
    if-nez v12, :cond_b

    .line 300
    .line 301
    iget-wide v6, v0, LY/t;->c:J

    .line 302
    .line 303
    goto :goto_3

    .line 304
    :cond_b
    move-wide v6, v2

    .line 305
    :goto_3
    if-nez v14, :cond_c

    .line 306
    .line 307
    iget-wide v2, v0, LY/t;->d:J

    .line 308
    .line 309
    :cond_c
    invoke-static {v6, v7, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 310
    .line 311
    .line 312
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 317
    .line 318
    .line 319
    new-instance v0, Ljava/lang/ClassCastException;

    .line 320
    .line 321
    invoke-direct {v0}, Ljava/lang/ClassCastException;-><init>()V

    .line 322
    .line 323
    .line 324
    throw v0

    .line 325
    :cond_d
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 330
    .line 331
    .line 332
    new-instance v0, Ljava/lang/ClassCastException;

    .line 333
    .line 334
    invoke-direct {v0}, Ljava/lang/ClassCastException;-><init>()V

    .line 335
    .line 336
    .line 337
    throw v0

    .line 338
    :cond_e
    :goto_4
    return-void

    .line 339
    :pswitch_6
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 340
    .line 341
    check-cast v0, LY/g;

    .line 342
    .line 343
    iget-object v2, v0, LY/g;->u:Landroid/animation/ValueAnimator;

    .line 344
    .line 345
    iget v3, v0, LY/g;->v:I

    .line 346
    .line 347
    const/4 v4, 0x2

    .line 348
    if-eq v3, v6, :cond_f

    .line 349
    .line 350
    if-eq v3, v4, :cond_10

    .line 351
    .line 352
    goto :goto_5

    .line 353
    :cond_f
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 354
    .line 355
    .line 356
    :cond_10
    const/4 v3, 0x3

    .line 357
    iput v3, v0, LY/g;->v:I

    .line 358
    .line 359
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    check-cast v0, Ljava/lang/Float;

    .line 364
    .line 365
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 366
    .line 367
    .line 368
    move-result v0

    .line 369
    new-array v3, v4, [F

    .line 370
    .line 371
    aput v0, v3, v5

    .line 372
    .line 373
    const/4 v0, 0x0

    .line 374
    aput v0, v3, v6

    .line 375
    .line 376
    invoke-virtual {v2, v3}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 377
    .line 378
    .line 379
    const/16 v0, 0x1f4

    .line 380
    .line 381
    int-to-long v3, v0

    .line 382
    invoke-virtual {v2, v3, v4}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 383
    .line 384
    .line 385
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->start()V

    .line 386
    .line 387
    .line 388
    :goto_5
    return-void

    .line 389
    :pswitch_7
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast v0, LI/e;

    .line 392
    .line 393
    iget-object v4, v0, LI/e;->c:Lm/A;

    .line 394
    .line 395
    iget-object v6, v0, LI/e;->a:LI/a;

    .line 396
    .line 397
    iget-boolean v7, v0, LI/e;->q:Z

    .line 398
    .line 399
    if-nez v7, :cond_11

    .line 400
    .line 401
    goto/16 :goto_7

    .line 402
    .line 403
    :cond_11
    iget-boolean v7, v0, LI/e;->o:Z

    .line 404
    .line 405
    if-eqz v7, :cond_12

    .line 406
    .line 407
    iput-boolean v5, v0, LI/e;->o:Z

    .line 408
    .line 409
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 410
    .line 411
    .line 412
    move-result-wide v7

    .line 413
    iput-wide v7, v6, LI/a;->e:J

    .line 414
    .line 415
    const-wide/16 v9, -0x1

    .line 416
    .line 417
    iput-wide v9, v6, LI/a;->g:J

    .line 418
    .line 419
    iput-wide v7, v6, LI/a;->f:J

    .line 420
    .line 421
    const/high16 v7, 0x3f000000    # 0.5f

    .line 422
    .line 423
    iput v7, v6, LI/a;->h:F

    .line 424
    .line 425
    :cond_12
    iget-wide v7, v6, LI/a;->g:J

    .line 426
    .line 427
    cmp-long v7, v7, v2

    .line 428
    .line 429
    if-lez v7, :cond_13

    .line 430
    .line 431
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 432
    .line 433
    .line 434
    move-result-wide v7

    .line 435
    iget-wide v9, v6, LI/a;->g:J

    .line 436
    .line 437
    iget v11, v6, LI/a;->i:I

    .line 438
    .line 439
    int-to-long v11, v11

    .line 440
    add-long/2addr v9, v11

    .line 441
    cmp-long v7, v7, v9

    .line 442
    .line 443
    if-lez v7, :cond_13

    .line 444
    .line 445
    goto :goto_6

    .line 446
    :cond_13
    invoke-virtual {v0}, LI/e;->e()Z

    .line 447
    .line 448
    .line 449
    move-result v7

    .line 450
    if-nez v7, :cond_14

    .line 451
    .line 452
    :goto_6
    iput-boolean v5, v0, LI/e;->q:Z

    .line 453
    .line 454
    goto :goto_7

    .line 455
    :cond_14
    iget-boolean v7, v0, LI/e;->p:Z

    .line 456
    .line 457
    if-eqz v7, :cond_15

    .line 458
    .line 459
    iput-boolean v5, v0, LI/e;->p:Z

    .line 460
    .line 461
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 462
    .line 463
    .line 464
    move-result-wide v8

    .line 465
    const/4 v14, 0x0

    .line 466
    const/4 v15, 0x0

    .line 467
    const/4 v12, 0x3

    .line 468
    const/4 v13, 0x0

    .line 469
    move-wide v10, v8

    .line 470
    invoke-static/range {v8 .. v15}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;

    .line 471
    .line 472
    .line 473
    move-result-object v5

    .line 474
    invoke-virtual {v4, v5}, Lm/A;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 475
    .line 476
    .line 477
    invoke-virtual {v5}, Landroid/view/MotionEvent;->recycle()V

    .line 478
    .line 479
    .line 480
    :cond_15
    iget-wide v7, v6, LI/a;->f:J

    .line 481
    .line 482
    cmp-long v2, v7, v2

    .line 483
    .line 484
    if-eqz v2, :cond_16

    .line 485
    .line 486
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 487
    .line 488
    .line 489
    move-result-wide v2

    .line 490
    invoke-virtual {v6, v2, v3}, LI/a;->a(J)F

    .line 491
    .line 492
    .line 493
    move-result v5

    .line 494
    const/high16 v7, -0x3f800000    # -4.0f

    .line 495
    .line 496
    mul-float/2addr v7, v5

    .line 497
    mul-float/2addr v7, v5

    .line 498
    const/high16 v8, 0x40800000    # 4.0f

    .line 499
    .line 500
    mul-float/2addr v5, v8

    .line 501
    add-float/2addr v5, v7

    .line 502
    iget-wide v7, v6, LI/a;->f:J

    .line 503
    .line 504
    sub-long v7, v2, v7

    .line 505
    .line 506
    iput-wide v2, v6, LI/a;->f:J

    .line 507
    .line 508
    long-to-float v2, v7

    .line 509
    mul-float/2addr v2, v5

    .line 510
    iget v3, v6, LI/a;->d:F

    .line 511
    .line 512
    mul-float/2addr v2, v3

    .line 513
    float-to-int v2, v2

    .line 514
    iget-object v0, v0, LI/e;->s:Lm/A;

    .line 515
    .line 516
    invoke-virtual {v0, v2}, Landroid/widget/AbsListView;->scrollListBy(I)V

    .line 517
    .line 518
    .line 519
    sget-object v0, LF/H;->a:Ljava/lang/reflect/Field;

    .line 520
    .line 521
    invoke-virtual {v4, v1}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 522
    .line 523
    .line 524
    :goto_7
    return-void

    .line 525
    :cond_16
    new-instance v0, Ljava/lang/RuntimeException;

    .line 526
    .line 527
    const-string v2, "Cannot compute scroll delta before calling start()"

    .line 528
    .line 529
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    throw v0

    .line 533
    :pswitch_8
    iget-object v0, v1, LC/b;->b:Ljava/lang/Object;

    .line 534
    .line 535
    check-cast v0, LB0/a;

    .line 536
    .line 537
    iget-object v0, v0, LB0/a;->b:Ljava/lang/Object;

    .line 538
    .line 539
    return-void

    .line 540
    nop

    .line 541
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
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
.end method

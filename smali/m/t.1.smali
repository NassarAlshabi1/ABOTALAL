.class public final Lm/t;
.super Ljava/lang/Object;
.source "SourceFile"


# instance fields
.field public final a:Landroid/widget/TextView;

.field public b:Lm/i0;

.field public c:Lm/i0;

.field public d:Lm/i0;

.field public e:Lm/i0;

.field public f:Lm/i0;

.field public g:Lm/i0;

.field public h:Lm/i0;

.field public final i:Lm/v;

.field public j:I

.field public k:I

.field public l:Landroid/graphics/Typeface;

.field public m:Z


# direct methods
.method public constructor <init>(Landroid/widget/TextView;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lm/t;->j:I

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lm/t;->k:I

    .line 9
    .line 10
    iput-object p1, p0, Lm/t;->a:Landroid/widget/TextView;

    .line 11
    .line 12
    new-instance v0, Lm/v;

    .line 13
    .line 14
    invoke-direct {v0, p1}, Lm/v;-><init>(Landroid/widget/TextView;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lm/t;->i:Lm/v;

    .line 18
    .line 19
    return-void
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
.end method

.method public static c(Landroid/content/Context;Lm/o;I)Lm/i0;
    .locals 1

    .line 1
    monitor-enter p1

    .line 2
    :try_start_0
    iget-object v0, p1, Lm/o;->a:Lm/P;

    .line 3
    .line 4
    invoke-virtual {v0, p0, p2}, Lm/P;->i(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    .line 7
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p1

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    new-instance p1, Lm/i0;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    const/4 p2, 0x1

    .line 17
    iput-boolean p2, p1, Lm/i0;->d:Z

    .line 18
    .line 19
    iput-object p0, p1, Lm/i0;->a:Landroid/content/res/ColorStateList;

    .line 20
    .line 21
    return-object p1

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    return-object p0

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 26
    throw p0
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
.method public final a(Landroid/graphics/drawable/Drawable;Lm/i0;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lm/t;->a:Landroid/widget/TextView;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/view/View;->getDrawableState()[I

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p1, p2, v0}, Lm/o;->c(Landroid/graphics/drawable/Drawable;Lm/i0;[I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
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

.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Lm/t;->b:Lm/i0;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    iget-object v3, p0, Lm/t;->a:Landroid/widget/TextView;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lm/t;->c:Lm/i0;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lm/t;->d:Lm/i0;

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lm/t;->e:Lm/i0;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    :cond_0
    invoke-virtual {v3}, Landroid/widget/TextView;->getCompoundDrawables()[Landroid/graphics/drawable/Drawable;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    aget-object v4, v0, v2

    .line 26
    .line 27
    iget-object v5, p0, Lm/t;->b:Lm/i0;

    .line 28
    .line 29
    invoke-virtual {p0, v4, v5}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 30
    .line 31
    .line 32
    const/4 v4, 0x1

    .line 33
    aget-object v4, v0, v4

    .line 34
    .line 35
    iget-object v5, p0, Lm/t;->c:Lm/i0;

    .line 36
    .line 37
    invoke-virtual {p0, v4, v5}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 38
    .line 39
    .line 40
    aget-object v4, v0, v1

    .line 41
    .line 42
    iget-object v5, p0, Lm/t;->d:Lm/i0;

    .line 43
    .line 44
    invoke-virtual {p0, v4, v5}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 45
    .line 46
    .line 47
    const/4 v4, 0x3

    .line 48
    aget-object v0, v0, v4

    .line 49
    .line 50
    iget-object v4, p0, Lm/t;->e:Lm/i0;

    .line 51
    .line 52
    invoke-virtual {p0, v0, v4}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    iget-object v0, p0, Lm/t;->f:Lm/i0;

    .line 56
    .line 57
    if-nez v0, :cond_3

    .line 58
    .line 59
    iget-object v0, p0, Lm/t;->g:Lm/i0;

    .line 60
    .line 61
    if-eqz v0, :cond_2

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    return-void

    .line 65
    :cond_3
    :goto_0
    invoke-virtual {v3}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    aget-object v2, v0, v2

    .line 70
    .line 71
    iget-object v3, p0, Lm/t;->f:Lm/i0;

    .line 72
    .line 73
    invoke-virtual {p0, v2, v3}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 74
    .line 75
    .line 76
    aget-object v0, v0, v1

    .line 77
    .line 78
    iget-object v1, p0, Lm/t;->g:Lm/i0;

    .line 79
    .line 80
    invoke-virtual {p0, v0, v1}, Lm/t;->a(Landroid/graphics/drawable/Drawable;Lm/i0;)V

    .line 81
    .line 82
    .line 83
    return-void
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

.method public final d(Landroid/util/AttributeSet;I)V
    .locals 29

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    sget-object v3, Lf/a;->g:[I

    .line 8
    .line 9
    sget-object v4, Lf/a;->s:[I

    .line 10
    .line 11
    iget-object v5, v1, Lm/t;->i:Lm/v;

    .line 12
    .line 13
    iget-object v6, v1, Lm/t;->a:Landroid/widget/TextView;

    .line 14
    .line 15
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v7

    .line 19
    sget-object v8, Lm/o;->b:Landroid/graphics/PorterDuff$Mode;

    .line 20
    .line 21
    const-class v8, Lm/o;

    .line 22
    .line 23
    monitor-enter v8

    .line 24
    :try_start_0
    sget-object v9, Lm/o;->c:Lm/o;

    .line 25
    .line 26
    if-nez v9, :cond_0

    .line 27
    .line 28
    invoke-static {}, Lm/o;->b()V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :catchall_0
    move-exception v0

    .line 33
    goto/16 :goto_2b

    .line 34
    .line 35
    :cond_0
    :goto_0
    sget-object v9, Lm/o;->c:Lm/o;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    monitor-exit v8

    .line 38
    sget-object v8, Lf/a;->f:[I

    .line 39
    .line 40
    invoke-static {v7, v0, v8, v2}, LS/d;->h(Landroid/content/Context;Landroid/util/AttributeSet;[II)LS/d;

    .line 41
    .line 42
    .line 43
    move-result-object v8

    .line 44
    iget-object v10, v8, LS/d;->c:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v10, Landroid/content/res/TypedArray;

    .line 47
    .line 48
    const/4 v11, 0x0

    .line 49
    const/4 v12, -0x1

    .line 50
    invoke-virtual {v10, v11, v12}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 51
    .line 52
    .line 53
    move-result v13

    .line 54
    const/4 v14, 0x3

    .line 55
    invoke-virtual {v10, v14}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 56
    .line 57
    .line 58
    move-result v15

    .line 59
    if-eqz v15, :cond_1

    .line 60
    .line 61
    invoke-virtual {v10, v14, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 62
    .line 63
    .line 64
    move-result v15

    .line 65
    invoke-static {v7, v9, v15}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 66
    .line 67
    .line 68
    move-result-object v15

    .line 69
    iput-object v15, v1, Lm/t;->b:Lm/i0;

    .line 70
    .line 71
    :cond_1
    const/4 v15, 0x1

    .line 72
    invoke-virtual {v10, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 73
    .line 74
    .line 75
    move-result v16

    .line 76
    if-eqz v16, :cond_2

    .line 77
    .line 78
    invoke-virtual {v10, v15, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 79
    .line 80
    .line 81
    move-result v14

    .line 82
    invoke-static {v7, v9, v14}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 83
    .line 84
    .line 85
    move-result-object v14

    .line 86
    iput-object v14, v1, Lm/t;->c:Lm/i0;

    .line 87
    .line 88
    :cond_2
    const/4 v14, 0x4

    .line 89
    invoke-virtual {v10, v14}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 90
    .line 91
    .line 92
    move-result v17

    .line 93
    if-eqz v17, :cond_3

    .line 94
    .line 95
    invoke-virtual {v10, v14, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 96
    .line 97
    .line 98
    move-result v15

    .line 99
    invoke-static {v7, v9, v15}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 100
    .line 101
    .line 102
    move-result-object v15

    .line 103
    iput-object v15, v1, Lm/t;->d:Lm/i0;

    .line 104
    .line 105
    :cond_3
    const/4 v15, 0x2

    .line 106
    invoke-virtual {v10, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 107
    .line 108
    .line 109
    move-result v18

    .line 110
    if-eqz v18, :cond_4

    .line 111
    .line 112
    invoke-virtual {v10, v15, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 113
    .line 114
    .line 115
    move-result v14

    .line 116
    invoke-static {v7, v9, v14}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 117
    .line 118
    .line 119
    move-result-object v14

    .line 120
    iput-object v14, v1, Lm/t;->e:Lm/i0;

    .line 121
    .line 122
    :cond_4
    sget v14, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 123
    .line 124
    const/4 v15, 0x5

    .line 125
    invoke-virtual {v10, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 126
    .line 127
    .line 128
    move-result v20

    .line 129
    if-eqz v20, :cond_5

    .line 130
    .line 131
    invoke-virtual {v10, v15, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 132
    .line 133
    .line 134
    move-result v12

    .line 135
    invoke-static {v7, v9, v12}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 136
    .line 137
    .line 138
    move-result-object v12

    .line 139
    iput-object v12, v1, Lm/t;->f:Lm/i0;

    .line 140
    .line 141
    :cond_5
    const/4 v12, 0x6

    .line 142
    invoke-virtual {v10, v12}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 143
    .line 144
    .line 145
    move-result v21

    .line 146
    if-eqz v21, :cond_6

    .line 147
    .line 148
    invoke-virtual {v10, v12, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 149
    .line 150
    .line 151
    move-result v10

    .line 152
    invoke-static {v7, v9, v10}, Lm/t;->c(Landroid/content/Context;Lm/o;I)Lm/i0;

    .line 153
    .line 154
    .line 155
    move-result-object v10

    .line 156
    iput-object v10, v1, Lm/t;->g:Lm/i0;

    .line 157
    .line 158
    :cond_6
    invoke-virtual {v8}, LS/d;->j()V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v6}, Landroid/widget/TextView;->getTransformationMethod()Landroid/text/method/TransformationMethod;

    .line 162
    .line 163
    .line 164
    move-result-object v8

    .line 165
    instance-of v8, v8, Landroid/text/method/PasswordTransformationMethod;

    .line 166
    .line 167
    const/16 v12, 0xf

    .line 168
    .line 169
    const/16 v15, 0xe

    .line 170
    .line 171
    const/4 v10, -0x1

    .line 172
    if-eq v13, v10, :cond_a

    .line 173
    .line 174
    new-instance v10, LS/d;

    .line 175
    .line 176
    invoke-virtual {v7, v13, v4}, Landroid/content/Context;->obtainStyledAttributes(I[I)Landroid/content/res/TypedArray;

    .line 177
    .line 178
    .line 179
    move-result-object v13

    .line 180
    invoke-direct {v10, v7, v13}, LS/d;-><init>(Landroid/content/Context;Landroid/content/res/TypedArray;)V

    .line 181
    .line 182
    .line 183
    if-nez v8, :cond_7

    .line 184
    .line 185
    invoke-virtual {v13, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 186
    .line 187
    .line 188
    move-result v25

    .line 189
    if-eqz v25, :cond_7

    .line 190
    .line 191
    invoke-virtual {v13, v15, v11}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 192
    .line 193
    .line 194
    move-result v25

    .line 195
    move/from16 v26, v25

    .line 196
    .line 197
    const/16 v25, 0x1

    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_7
    move/from16 v25, v11

    .line 201
    .line 202
    move/from16 v26, v25

    .line 203
    .line 204
    :goto_1
    invoke-virtual {v1, v7, v10}, Lm/t;->f(Landroid/content/Context;LS/d;)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v13, v12}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 208
    .line 209
    .line 210
    move-result v27

    .line 211
    if-eqz v27, :cond_8

    .line 212
    .line 213
    invoke-virtual {v13, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v27

    .line 217
    :goto_2
    const/16 v12, 0x1a

    .line 218
    .line 219
    goto :goto_3

    .line 220
    :cond_8
    const/16 v27, 0x0

    .line 221
    .line 222
    goto :goto_2

    .line 223
    :goto_3
    if-lt v14, v12, :cond_9

    .line 224
    .line 225
    const/16 v12, 0xd

    .line 226
    .line 227
    invoke-virtual {v13, v12}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 228
    .line 229
    .line 230
    move-result v23

    .line 231
    if-eqz v23, :cond_9

    .line 232
    .line 233
    invoke-virtual {v13, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v13

    .line 237
    goto :goto_4

    .line 238
    :cond_9
    const/4 v13, 0x0

    .line 239
    :goto_4
    invoke-virtual {v10}, LS/d;->j()V

    .line 240
    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_a
    move/from16 v25, v11

    .line 244
    .line 245
    move/from16 v26, v25

    .line 246
    .line 247
    const/4 v13, 0x0

    .line 248
    const/16 v27, 0x0

    .line 249
    .line 250
    :goto_5
    new-instance v10, LS/d;

    .line 251
    .line 252
    invoke-virtual {v7, v0, v4, v2, v11}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 253
    .line 254
    .line 255
    move-result-object v4

    .line 256
    invoke-direct {v10, v7, v4}, LS/d;-><init>(Landroid/content/Context;Landroid/content/res/TypedArray;)V

    .line 257
    .line 258
    .line 259
    if-nez v8, :cond_b

    .line 260
    .line 261
    invoke-virtual {v4, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 262
    .line 263
    .line 264
    move-result v12

    .line 265
    if-eqz v12, :cond_b

    .line 266
    .line 267
    invoke-virtual {v4, v15, v11}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 268
    .line 269
    .line 270
    move-result v26

    .line 271
    const/16 v25, 0x1

    .line 272
    .line 273
    :cond_b
    move/from16 v12, v26

    .line 274
    .line 275
    const/16 v15, 0xf

    .line 276
    .line 277
    invoke-virtual {v4, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 278
    .line 279
    .line 280
    move-result v28

    .line 281
    if-eqz v28, :cond_c

    .line 282
    .line 283
    invoke-virtual {v4, v15}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v27

    .line 287
    :cond_c
    move-object/from16 v15, v27

    .line 288
    .line 289
    const/16 v11, 0x1a

    .line 290
    .line 291
    if-lt v14, v11, :cond_d

    .line 292
    .line 293
    const/16 v11, 0xd

    .line 294
    .line 295
    invoke-virtual {v4, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 296
    .line 297
    .line 298
    move-result v23

    .line 299
    if-eqz v23, :cond_d

    .line 300
    .line 301
    invoke-virtual {v4, v11}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object v13

    .line 305
    :cond_d
    const/16 v11, 0x1c

    .line 306
    .line 307
    if-lt v14, v11, :cond_e

    .line 308
    .line 309
    const/4 v11, 0x0

    .line 310
    invoke-virtual {v4, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 311
    .line 312
    .line 313
    move-result v24

    .line 314
    if-eqz v24, :cond_e

    .line 315
    .line 316
    move/from16 v27, v8

    .line 317
    .line 318
    const/4 v8, -0x1

    .line 319
    invoke-virtual {v4, v11, v8}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 320
    .line 321
    .line 322
    move-result v4

    .line 323
    if-nez v4, :cond_f

    .line 324
    .line 325
    const/4 v4, 0x0

    .line 326
    invoke-virtual {v6, v11, v4}, Landroid/widget/TextView;->setTextSize(IF)V

    .line 327
    .line 328
    .line 329
    goto :goto_6

    .line 330
    :cond_e
    move/from16 v27, v8

    .line 331
    .line 332
    :cond_f
    :goto_6
    invoke-virtual {v1, v7, v10}, Lm/t;->f(Landroid/content/Context;LS/d;)V

    .line 333
    .line 334
    .line 335
    invoke-virtual {v10}, LS/d;->j()V

    .line 336
    .line 337
    .line 338
    if-nez v27, :cond_10

    .line 339
    .line 340
    if-eqz v25, :cond_10

    .line 341
    .line 342
    iget-object v4, v1, Lm/t;->a:Landroid/widget/TextView;

    .line 343
    .line 344
    invoke-virtual {v4, v12}, Landroid/widget/TextView;->setAllCaps(Z)V

    .line 345
    .line 346
    .line 347
    :cond_10
    iget-object v4, v1, Lm/t;->l:Landroid/graphics/Typeface;

    .line 348
    .line 349
    if-eqz v4, :cond_12

    .line 350
    .line 351
    iget v8, v1, Lm/t;->k:I

    .line 352
    .line 353
    const/4 v10, -0x1

    .line 354
    if-ne v8, v10, :cond_11

    .line 355
    .line 356
    iget v8, v1, Lm/t;->j:I

    .line 357
    .line 358
    invoke-virtual {v6, v4, v8}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    .line 359
    .line 360
    .line 361
    goto :goto_7

    .line 362
    :cond_11
    invoke-virtual {v6, v4}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    .line 363
    .line 364
    .line 365
    :cond_12
    :goto_7
    if-eqz v13, :cond_13

    .line 366
    .line 367
    invoke-static {v6, v13}, Lio/flutter/plugin/editing/a;->z(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    :cond_13
    const/16 v4, 0x18

    .line 371
    .line 372
    if-eqz v15, :cond_14

    .line 373
    .line 374
    if-lt v14, v4, :cond_15

    .line 375
    .line 376
    invoke-static {v15}, LB0/b;->g(Ljava/lang/String;)Landroid/os/LocaleList;

    .line 377
    .line 378
    .line 379
    move-result-object v8

    .line 380
    invoke-static {v6, v8}, LB0/b;->w(Landroid/widget/TextView;Landroid/os/LocaleList;)V

    .line 381
    .line 382
    .line 383
    :cond_14
    const/4 v11, 0x0

    .line 384
    goto :goto_8

    .line 385
    :cond_15
    const/16 v8, 0x2c

    .line 386
    .line 387
    invoke-virtual {v15, v8}, Ljava/lang/String;->indexOf(I)I

    .line 388
    .line 389
    .line 390
    move-result v8

    .line 391
    const/4 v11, 0x0

    .line 392
    invoke-virtual {v15, v11, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 393
    .line 394
    .line 395
    move-result-object v8

    .line 396
    invoke-static {v8}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 397
    .line 398
    .line 399
    move-result-object v8

    .line 400
    invoke-virtual {v6, v8}, Landroid/widget/TextView;->setTextLocale(Ljava/util/Locale;)V

    .line 401
    .line 402
    .line 403
    :goto_8
    iget-object v8, v5, Lm/v;->j:Landroid/content/Context;

    .line 404
    .line 405
    invoke-virtual {v8, v0, v3, v2, v11}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 406
    .line 407
    .line 408
    move-result-object v2

    .line 409
    const/4 v10, 0x5

    .line 410
    invoke-virtual {v2, v10}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 411
    .line 412
    .line 413
    move-result v12

    .line 414
    if-eqz v12, :cond_16

    .line 415
    .line 416
    invoke-virtual {v2, v10, v11}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 417
    .line 418
    .line 419
    move-result v10

    .line 420
    iput v10, v5, Lm/v;->a:I

    .line 421
    .line 422
    :cond_16
    const/4 v10, 0x4

    .line 423
    invoke-virtual {v2, v10}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 424
    .line 425
    .line 426
    move-result v11

    .line 427
    const/high16 v12, -0x40800000    # -1.0f

    .line 428
    .line 429
    if-eqz v11, :cond_17

    .line 430
    .line 431
    invoke-virtual {v2, v10, v12}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 432
    .line 433
    .line 434
    move-result v10

    .line 435
    :goto_9
    const/4 v11, 0x2

    .line 436
    goto :goto_a

    .line 437
    :cond_17
    move v10, v12

    .line 438
    goto :goto_9

    .line 439
    :goto_a
    invoke-virtual {v2, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 440
    .line 441
    .line 442
    move-result v13

    .line 443
    if-eqz v13, :cond_18

    .line 444
    .line 445
    invoke-virtual {v2, v11, v12}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 446
    .line 447
    .line 448
    move-result v13

    .line 449
    :goto_b
    const/4 v11, 0x1

    .line 450
    goto :goto_c

    .line 451
    :cond_18
    move v13, v12

    .line 452
    goto :goto_b

    .line 453
    :goto_c
    invoke-virtual {v2, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 454
    .line 455
    .line 456
    move-result v14

    .line 457
    if-eqz v14, :cond_19

    .line 458
    .line 459
    invoke-virtual {v2, v11, v12}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 460
    .line 461
    .line 462
    move-result v14

    .line 463
    :goto_d
    const/4 v11, 0x3

    .line 464
    goto :goto_e

    .line 465
    :cond_19
    move v14, v12

    .line 466
    goto :goto_d

    .line 467
    :goto_e
    invoke-virtual {v2, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 468
    .line 469
    .line 470
    move-result v15

    .line 471
    move/from16 p2, v12

    .line 472
    .line 473
    if-eqz v15, :cond_1c

    .line 474
    .line 475
    const/4 v15, 0x0

    .line 476
    invoke-virtual {v2, v11, v15}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 477
    .line 478
    .line 479
    move-result v12

    .line 480
    if-lez v12, :cond_1c

    .line 481
    .line 482
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->getResources()Landroid/content/res/Resources;

    .line 483
    .line 484
    .line 485
    move-result-object v11

    .line 486
    invoke-virtual {v11, v12}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 487
    .line 488
    .line 489
    move-result-object v11

    .line 490
    invoke-virtual {v11}, Landroid/content/res/TypedArray;->length()I

    .line 491
    .line 492
    .line 493
    move-result v12

    .line 494
    new-array v15, v12, [I

    .line 495
    .line 496
    if-lez v12, :cond_1b

    .line 497
    .line 498
    const/4 v4, 0x0

    .line 499
    :goto_f
    if-ge v4, v12, :cond_1a

    .line 500
    .line 501
    const/4 v1, -0x1

    .line 502
    invoke-virtual {v11, v4, v1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 503
    .line 504
    .line 505
    move-result v22

    .line 506
    aput v22, v15, v4

    .line 507
    .line 508
    add-int/lit8 v4, v4, 0x1

    .line 509
    .line 510
    move-object/from16 v1, p0

    .line 511
    .line 512
    goto :goto_f

    .line 513
    :cond_1a
    invoke-static {v15}, Lm/v;->b([I)[I

    .line 514
    .line 515
    .line 516
    move-result-object v1

    .line 517
    iput-object v1, v5, Lm/v;->f:[I

    .line 518
    .line 519
    invoke-virtual {v5}, Lm/v;->h()Z

    .line 520
    .line 521
    .line 522
    :cond_1b
    invoke-virtual {v11}, Landroid/content/res/TypedArray;->recycle()V

    .line 523
    .line 524
    .line 525
    :cond_1c
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 526
    .line 527
    .line 528
    iget v1, v5, Lm/v;->a:I

    .line 529
    .line 530
    const/high16 v2, 0x3f800000    # 1.0f

    .line 531
    .line 532
    const/4 v11, 0x1

    .line 533
    if-ne v1, v11, :cond_21

    .line 534
    .line 535
    iget-boolean v1, v5, Lm/v;->g:Z

    .line 536
    .line 537
    if-nez v1, :cond_20

    .line 538
    .line 539
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 540
    .line 541
    .line 542
    move-result-object v1

    .line 543
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 544
    .line 545
    .line 546
    move-result-object v1

    .line 547
    cmpl-float v4, v13, p2

    .line 548
    .line 549
    if-nez v4, :cond_1d

    .line 550
    .line 551
    const/high16 v4, 0x41400000    # 12.0f

    .line 552
    .line 553
    const/4 v11, 0x2

    .line 554
    invoke-static {v11, v4, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 555
    .line 556
    .line 557
    move-result v13

    .line 558
    goto :goto_10

    .line 559
    :cond_1d
    const/4 v11, 0x2

    .line 560
    :goto_10
    cmpl-float v4, v14, p2

    .line 561
    .line 562
    if-nez v4, :cond_1e

    .line 563
    .line 564
    const/high16 v4, 0x42e00000    # 112.0f

    .line 565
    .line 566
    invoke-static {v11, v4, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 567
    .line 568
    .line 569
    move-result v14

    .line 570
    :cond_1e
    cmpl-float v1, v10, p2

    .line 571
    .line 572
    if-nez v1, :cond_1f

    .line 573
    .line 574
    move v10, v2

    .line 575
    :cond_1f
    invoke-virtual {v5, v13, v14, v10}, Lm/v;->i(FFF)V

    .line 576
    .line 577
    .line 578
    :cond_20
    invoke-virtual {v5}, Lm/v;->g()Z

    .line 579
    .line 580
    .line 581
    :cond_21
    sget-boolean v1, LI/b;->h:Z

    .line 582
    .line 583
    if-eqz v1, :cond_23

    .line 584
    .line 585
    iget v1, v5, Lm/v;->a:I

    .line 586
    .line 587
    if-eqz v1, :cond_23

    .line 588
    .line 589
    iget-object v1, v5, Lm/v;->f:[I

    .line 590
    .line 591
    array-length v4, v1

    .line 592
    if-lez v4, :cond_23

    .line 593
    .line 594
    invoke-static {v6}, Lio/flutter/plugin/editing/a;->a(Landroid/widget/TextView;)I

    .line 595
    .line 596
    .line 597
    move-result v4

    .line 598
    int-to-float v4, v4

    .line 599
    cmpl-float v4, v4, p2

    .line 600
    .line 601
    if-eqz v4, :cond_22

    .line 602
    .line 603
    iget v1, v5, Lm/v;->d:F

    .line 604
    .line 605
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 606
    .line 607
    .line 608
    move-result v1

    .line 609
    iget v4, v5, Lm/v;->e:F

    .line 610
    .line 611
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 612
    .line 613
    .line 614
    move-result v4

    .line 615
    iget v5, v5, Lm/v;->c:F

    .line 616
    .line 617
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 618
    .line 619
    .line 620
    move-result v5

    .line 621
    invoke-static {v6, v1, v4, v5}, Lio/flutter/plugin/editing/a;->y(Landroid/widget/TextView;III)V

    .line 622
    .line 623
    .line 624
    goto :goto_11

    .line 625
    :cond_22
    invoke-static {v6, v1}, Lio/flutter/plugin/editing/a;->A(Landroid/widget/TextView;[I)V

    .line 626
    .line 627
    .line 628
    :cond_23
    :goto_11
    invoke-virtual {v7, v0, v3}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 629
    .line 630
    .line 631
    move-result-object v0

    .line 632
    const/16 v1, 0x8

    .line 633
    .line 634
    const/4 v10, -0x1

    .line 635
    invoke-virtual {v0, v1, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 636
    .line 637
    .line 638
    move-result v1

    .line 639
    if-eq v1, v10, :cond_24

    .line 640
    .line 641
    invoke-virtual {v9, v7, v1}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 642
    .line 643
    .line 644
    move-result-object v1

    .line 645
    :goto_12
    const/16 v11, 0xd

    .line 646
    .line 647
    goto :goto_13

    .line 648
    :cond_24
    const/4 v1, 0x0

    .line 649
    goto :goto_12

    .line 650
    :goto_13
    invoke-virtual {v0, v11, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 651
    .line 652
    .line 653
    move-result v3

    .line 654
    if-eq v3, v10, :cond_25

    .line 655
    .line 656
    invoke-virtual {v9, v7, v3}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 657
    .line 658
    .line 659
    move-result-object v3

    .line 660
    goto :goto_14

    .line 661
    :cond_25
    const/4 v3, 0x0

    .line 662
    :goto_14
    const/16 v4, 0x9

    .line 663
    .line 664
    invoke-virtual {v0, v4, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 665
    .line 666
    .line 667
    move-result v4

    .line 668
    if-eq v4, v10, :cond_26

    .line 669
    .line 670
    invoke-virtual {v9, v7, v4}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 671
    .line 672
    .line 673
    move-result-object v4

    .line 674
    :goto_15
    const/4 v5, 0x6

    .line 675
    goto :goto_16

    .line 676
    :cond_26
    const/4 v4, 0x0

    .line 677
    goto :goto_15

    .line 678
    :goto_16
    invoke-virtual {v0, v5, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 679
    .line 680
    .line 681
    move-result v5

    .line 682
    if-eq v5, v10, :cond_27

    .line 683
    .line 684
    invoke-virtual {v9, v7, v5}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 685
    .line 686
    .line 687
    move-result-object v5

    .line 688
    goto :goto_17

    .line 689
    :cond_27
    const/4 v5, 0x0

    .line 690
    :goto_17
    const/16 v8, 0xa

    .line 691
    .line 692
    invoke-virtual {v0, v8, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 693
    .line 694
    .line 695
    move-result v8

    .line 696
    if-eq v8, v10, :cond_28

    .line 697
    .line 698
    invoke-virtual {v9, v7, v8}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 699
    .line 700
    .line 701
    move-result-object v8

    .line 702
    goto :goto_18

    .line 703
    :cond_28
    const/4 v8, 0x0

    .line 704
    :goto_18
    const/4 v11, 0x7

    .line 705
    invoke-virtual {v0, v11, v10}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 706
    .line 707
    .line 708
    move-result v11

    .line 709
    if-eq v11, v10, :cond_29

    .line 710
    .line 711
    invoke-virtual {v9, v7, v11}, Lm/o;->a(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 712
    .line 713
    .line 714
    move-result-object v9

    .line 715
    goto :goto_19

    .line 716
    :cond_29
    const/4 v9, 0x0

    .line 717
    :goto_19
    if-nez v8, :cond_34

    .line 718
    .line 719
    if-eqz v9, :cond_2a

    .line 720
    .line 721
    goto :goto_22

    .line 722
    :cond_2a
    if-nez v1, :cond_2b

    .line 723
    .line 724
    if-nez v3, :cond_2b

    .line 725
    .line 726
    if-nez v4, :cond_2b

    .line 727
    .line 728
    if-eqz v5, :cond_39

    .line 729
    .line 730
    :cond_2b
    invoke-virtual {v6}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 731
    .line 732
    .line 733
    move-result-object v8

    .line 734
    const/16 v24, 0x0

    .line 735
    .line 736
    aget-object v9, v8, v24

    .line 737
    .line 738
    if-nez v9, :cond_31

    .line 739
    .line 740
    const/16 v19, 0x2

    .line 741
    .line 742
    aget-object v10, v8, v19

    .line 743
    .line 744
    if-eqz v10, :cond_2c

    .line 745
    .line 746
    goto :goto_1e

    .line 747
    :cond_2c
    invoke-virtual {v6}, Landroid/widget/TextView;->getCompoundDrawables()[Landroid/graphics/drawable/Drawable;

    .line 748
    .line 749
    .line 750
    move-result-object v8

    .line 751
    if-eqz v1, :cond_2d

    .line 752
    .line 753
    goto :goto_1a

    .line 754
    :cond_2d
    aget-object v1, v8, v24

    .line 755
    .line 756
    :goto_1a
    if-eqz v3, :cond_2e

    .line 757
    .line 758
    goto :goto_1b

    .line 759
    :cond_2e
    const/16 v17, 0x1

    .line 760
    .line 761
    aget-object v3, v8, v17

    .line 762
    .line 763
    :goto_1b
    if-eqz v4, :cond_2f

    .line 764
    .line 765
    goto :goto_1c

    .line 766
    :cond_2f
    const/16 v19, 0x2

    .line 767
    .line 768
    aget-object v4, v8, v19

    .line 769
    .line 770
    :goto_1c
    if-eqz v5, :cond_30

    .line 771
    .line 772
    goto :goto_1d

    .line 773
    :cond_30
    const/16 v16, 0x3

    .line 774
    .line 775
    aget-object v5, v8, v16

    .line 776
    .line 777
    :goto_1d
    invoke-virtual {v6, v1, v3, v4, v5}, Landroid/widget/TextView;->setCompoundDrawablesWithIntrinsicBounds(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 778
    .line 779
    .line 780
    goto :goto_27

    .line 781
    :cond_31
    :goto_1e
    if-eqz v3, :cond_32

    .line 782
    .line 783
    :goto_1f
    const/16 v19, 0x2

    .line 784
    .line 785
    goto :goto_20

    .line 786
    :cond_32
    const/16 v17, 0x1

    .line 787
    .line 788
    aget-object v3, v8, v17

    .line 789
    .line 790
    goto :goto_1f

    .line 791
    :goto_20
    aget-object v1, v8, v19

    .line 792
    .line 793
    if-eqz v5, :cond_33

    .line 794
    .line 795
    goto :goto_21

    .line 796
    :cond_33
    const/16 v16, 0x3

    .line 797
    .line 798
    aget-object v5, v8, v16

    .line 799
    .line 800
    :goto_21
    invoke-virtual {v6, v9, v3, v1, v5}, Landroid/widget/TextView;->setCompoundDrawablesRelativeWithIntrinsicBounds(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 801
    .line 802
    .line 803
    goto :goto_27

    .line 804
    :cond_34
    :goto_22
    invoke-virtual {v6}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 805
    .line 806
    .line 807
    move-result-object v1

    .line 808
    if-eqz v8, :cond_35

    .line 809
    .line 810
    goto :goto_23

    .line 811
    :cond_35
    const/16 v24, 0x0

    .line 812
    .line 813
    aget-object v8, v1, v24

    .line 814
    .line 815
    :goto_23
    if-eqz v3, :cond_36

    .line 816
    .line 817
    goto :goto_24

    .line 818
    :cond_36
    const/16 v17, 0x1

    .line 819
    .line 820
    aget-object v3, v1, v17

    .line 821
    .line 822
    :goto_24
    if-eqz v9, :cond_37

    .line 823
    .line 824
    goto :goto_25

    .line 825
    :cond_37
    const/16 v19, 0x2

    .line 826
    .line 827
    aget-object v9, v1, v19

    .line 828
    .line 829
    :goto_25
    if-eqz v5, :cond_38

    .line 830
    .line 831
    goto :goto_26

    .line 832
    :cond_38
    const/16 v16, 0x3

    .line 833
    .line 834
    aget-object v5, v1, v16

    .line 835
    .line 836
    :goto_26
    invoke-virtual {v6, v8, v3, v9, v5}, Landroid/widget/TextView;->setCompoundDrawablesRelativeWithIntrinsicBounds(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 837
    .line 838
    .line 839
    :cond_39
    :goto_27
    const/16 v1, 0xb

    .line 840
    .line 841
    invoke-virtual {v0, v1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 842
    .line 843
    .line 844
    move-result v3

    .line 845
    if-eqz v3, :cond_3c

    .line 846
    .line 847
    invoke-virtual {v0, v1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 848
    .line 849
    .line 850
    move-result v3

    .line 851
    if-eqz v3, :cond_3a

    .line 852
    .line 853
    const/4 v11, 0x0

    .line 854
    invoke-virtual {v0, v1, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 855
    .line 856
    .line 857
    move-result v3

    .line 858
    if-eqz v3, :cond_3a

    .line 859
    .line 860
    sget-object v4, Lg/a;->a:Ljava/lang/Object;

    .line 861
    .line 862
    invoke-virtual {v7, v3}, Landroid/content/Context;->getColorStateList(I)Landroid/content/res/ColorStateList;

    .line 863
    .line 864
    .line 865
    move-result-object v3

    .line 866
    if-eqz v3, :cond_3a

    .line 867
    .line 868
    goto :goto_28

    .line 869
    :cond_3a
    invoke-virtual {v0, v1}, Landroid/content/res/TypedArray;->getColorStateList(I)Landroid/content/res/ColorStateList;

    .line 870
    .line 871
    .line 872
    move-result-object v3

    .line 873
    :goto_28
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 874
    .line 875
    const/16 v4, 0x18

    .line 876
    .line 877
    if-lt v1, v4, :cond_3b

    .line 878
    .line 879
    invoke-virtual {v6, v3}, Landroid/widget/TextView;->setCompoundDrawableTintList(Landroid/content/res/ColorStateList;)V

    .line 880
    .line 881
    .line 882
    goto :goto_29

    .line 883
    :cond_3b
    instance-of v1, v6, LI/l;

    .line 884
    .line 885
    if-eqz v1, :cond_3c

    .line 886
    .line 887
    move-object v1, v6

    .line 888
    check-cast v1, LI/l;

    .line 889
    .line 890
    invoke-interface {v1, v3}, LI/l;->setSupportCompoundDrawablesTintList(Landroid/content/res/ColorStateList;)V

    .line 891
    .line 892
    .line 893
    :cond_3c
    :goto_29
    const/16 v1, 0xc

    .line 894
    .line 895
    invoke-virtual {v0, v1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 896
    .line 897
    .line 898
    move-result v3

    .line 899
    if-eqz v3, :cond_3e

    .line 900
    .line 901
    const/4 v10, -0x1

    .line 902
    invoke-virtual {v0, v1, v10}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 903
    .line 904
    .line 905
    move-result v1

    .line 906
    const/4 v3, 0x0

    .line 907
    invoke-static {v1, v3}, Lm/y;->c(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuff$Mode;

    .line 908
    .line 909
    .line 910
    move-result-object v1

    .line 911
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 912
    .line 913
    const/16 v4, 0x18

    .line 914
    .line 915
    if-lt v3, v4, :cond_3d

    .line 916
    .line 917
    invoke-virtual {v6, v1}, Landroid/widget/TextView;->setCompoundDrawableTintMode(Landroid/graphics/PorterDuff$Mode;)V

    .line 918
    .line 919
    .line 920
    goto :goto_2a

    .line 921
    :cond_3d
    instance-of v3, v6, LI/l;

    .line 922
    .line 923
    if-eqz v3, :cond_3e

    .line 924
    .line 925
    move-object v3, v6

    .line 926
    check-cast v3, LI/l;

    .line 927
    .line 928
    invoke-interface {v3, v1}, LI/l;->setSupportCompoundDrawablesTintMode(Landroid/graphics/PorterDuff$Mode;)V

    .line 929
    .line 930
    .line 931
    :cond_3e
    :goto_2a
    const/16 v1, 0xe

    .line 932
    .line 933
    const/4 v10, -0x1

    .line 934
    invoke-virtual {v0, v1, v10}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 935
    .line 936
    .line 937
    move-result v1

    .line 938
    const/16 v3, 0x11

    .line 939
    .line 940
    invoke-virtual {v0, v3, v10}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 941
    .line 942
    .line 943
    move-result v3

    .line 944
    const/16 v4, 0x12

    .line 945
    .line 946
    invoke-virtual {v0, v4, v10}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 947
    .line 948
    .line 949
    move-result v4

    .line 950
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 951
    .line 952
    .line 953
    if-eq v1, v10, :cond_3f

    .line 954
    .line 955
    invoke-static {v6, v1}, La/a;->L(Landroid/widget/TextView;I)V

    .line 956
    .line 957
    .line 958
    :cond_3f
    if-eq v3, v10, :cond_40

    .line 959
    .line 960
    invoke-static {v6, v3}, La/a;->M(Landroid/widget/TextView;I)V

    .line 961
    .line 962
    .line 963
    :cond_40
    if-eq v4, v10, :cond_42

    .line 964
    .line 965
    if-ltz v4, :cond_41

    .line 966
    .line 967
    invoke-virtual {v6}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 968
    .line 969
    .line 970
    move-result-object v0

    .line 971
    const/4 v3, 0x0

    .line 972
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->getFontMetricsInt(Landroid/graphics/Paint$FontMetricsInt;)I

    .line 973
    .line 974
    .line 975
    move-result v0

    .line 976
    if-eq v4, v0, :cond_42

    .line 977
    .line 978
    sub-int/2addr v4, v0

    .line 979
    int-to-float v0, v4

    .line 980
    invoke-virtual {v6, v0, v2}, Landroid/widget/TextView;->setLineSpacing(FF)V

    .line 981
    .line 982
    .line 983
    return-void

    .line 984
    :cond_41
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 985
    .line 986
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 987
    .line 988
    .line 989
    throw v0

    .line 990
    :cond_42
    return-void

    .line 991
    :goto_2b
    :try_start_1
    monitor-exit v8
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 992
    throw v0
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

.method public final e(Landroid/content/Context;I)V
    .locals 5

    .line 1
    new-instance v0, LS/d;

    .line 2
    .line 3
    sget-object v1, Lf/a;->s:[I

    .line 4
    .line 5
    invoke-virtual {p1, p2, v1}, Landroid/content/Context;->obtainStyledAttributes(I[I)Landroid/content/res/TypedArray;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-direct {v0, p1, p2}, LS/d;-><init>(Landroid/content/Context;Landroid/content/res/TypedArray;)V

    .line 10
    .line 11
    .line 12
    const/16 v1, 0xe

    .line 13
    .line 14
    invoke-virtual {p2, v1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    iget-object v3, p0, Lm/t;->a:Landroid/widget/TextView;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {p2, v1, v4}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setAllCaps(Z)V

    .line 28
    .line 29
    .line 30
    :cond_0
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 31
    .line 32
    invoke-virtual {p2, v4}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    const/4 v2, -0x1

    .line 39
    invoke-virtual {p2, v4, v2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    invoke-virtual {v3, v4, v2}, Landroid/widget/TextView;->setTextSize(IF)V

    .line 47
    .line 48
    .line 49
    :cond_1
    invoke-virtual {p0, p1, v0}, Lm/t;->f(Landroid/content/Context;LS/d;)V

    .line 50
    .line 51
    .line 52
    const/16 p1, 0x1a

    .line 53
    .line 54
    if-lt v1, p1, :cond_2

    .line 55
    .line 56
    const/16 p1, 0xd

    .line 57
    .line 58
    invoke-virtual {p2, p1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_2

    .line 63
    .line 64
    invoke-virtual {p2, p1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    if-eqz p1, :cond_2

    .line 69
    .line 70
    invoke-static {v3, p1}, Lio/flutter/plugin/editing/a;->z(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_2
    invoke-virtual {v0}, LS/d;->j()V

    .line 74
    .line 75
    .line 76
    iget-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 77
    .line 78
    if-eqz p1, :cond_3

    .line 79
    .line 80
    iget p2, p0, Lm/t;->j:I

    .line 81
    .line 82
    invoke-virtual {v3, p1, p2}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    .line 83
    .line 84
    .line 85
    :cond_3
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
.end method

.method public final f(Landroid/content/Context;LS/d;)V
    .locals 10

    .line 1
    iget v0, p0, Lm/t;->j:I

    .line 2
    .line 3
    iget-object v1, p2, LS/d;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Landroid/content/res/TypedArray;

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    invoke-virtual {v1, v2, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iput v0, p0, Lm/t;->j:I

    .line 13
    .line 14
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 15
    .line 16
    const/4 v3, -0x1

    .line 17
    const/16 v4, 0x1c

    .line 18
    .line 19
    if-lt v0, v4, :cond_0

    .line 20
    .line 21
    const/16 v5, 0xb

    .line 22
    .line 23
    invoke-virtual {v1, v5, v3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    iput v5, p0, Lm/t;->k:I

    .line 28
    .line 29
    if-eq v5, v3, :cond_0

    .line 30
    .line 31
    iget v5, p0, Lm/t;->j:I

    .line 32
    .line 33
    and-int/2addr v5, v2

    .line 34
    iput v5, p0, Lm/t;->j:I

    .line 35
    .line 36
    :cond_0
    const/16 v5, 0xa

    .line 37
    .line 38
    invoke-virtual {v1, v5}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 39
    .line 40
    .line 41
    move-result v6

    .line 42
    const/16 v7, 0xc

    .line 43
    .line 44
    const/4 v8, 0x0

    .line 45
    const/4 v9, 0x1

    .line 46
    if-nez v6, :cond_5

    .line 47
    .line 48
    invoke-virtual {v1, v7}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    if-eqz v6, :cond_1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-virtual {v1, v9}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-eqz p1, :cond_e

    .line 60
    .line 61
    iput-boolean v8, p0, Lm/t;->m:Z

    .line 62
    .line 63
    invoke-virtual {v1, v9, v9}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    if-eq p1, v9, :cond_4

    .line 68
    .line 69
    if-eq p1, v2, :cond_3

    .line 70
    .line 71
    const/4 p2, 0x3

    .line 72
    if-eq p1, p2, :cond_2

    .line 73
    .line 74
    goto/16 :goto_4

    .line 75
    .line 76
    :cond_2
    sget-object p1, Landroid/graphics/Typeface;->MONOSPACE:Landroid/graphics/Typeface;

    .line 77
    .line 78
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 79
    .line 80
    return-void

    .line 81
    :cond_3
    sget-object p1, Landroid/graphics/Typeface;->SERIF:Landroid/graphics/Typeface;

    .line 82
    .line 83
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 84
    .line 85
    return-void

    .line 86
    :cond_4
    sget-object p1, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;

    .line 87
    .line 88
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 89
    .line 90
    return-void

    .line 91
    :cond_5
    :goto_0
    const/4 v6, 0x0

    .line 92
    iput-object v6, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 93
    .line 94
    invoke-virtual {v1, v7}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    if-eqz v6, :cond_6

    .line 99
    .line 100
    move v5, v7

    .line 101
    :cond_6
    iget v6, p0, Lm/t;->k:I

    .line 102
    .line 103
    iget v7, p0, Lm/t;->j:I

    .line 104
    .line 105
    invoke-virtual {p1}, Landroid/content/Context;->isRestricted()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    if-nez p1, :cond_b

    .line 110
    .line 111
    new-instance p1, Lm/s;

    .line 112
    .line 113
    invoke-direct {p1, p0, v6, v7}, Lm/s;-><init>(Lm/t;II)V

    .line 114
    .line 115
    .line 116
    :try_start_0
    iget v6, p0, Lm/t;->j:I

    .line 117
    .line 118
    invoke-virtual {p2, v5, v6, p1}, LS/d;->d(IILm/s;)Landroid/graphics/Typeface;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    if-eqz p1, :cond_9

    .line 123
    .line 124
    if-lt v0, v4, :cond_8

    .line 125
    .line 126
    iget p2, p0, Lm/t;->k:I

    .line 127
    .line 128
    if-eq p2, v3, :cond_8

    .line 129
    .line 130
    invoke-static {p1, v8}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    iget p2, p0, Lm/t;->k:I

    .line 135
    .line 136
    iget v0, p0, Lm/t;->j:I

    .line 137
    .line 138
    and-int/2addr v0, v2

    .line 139
    if-eqz v0, :cond_7

    .line 140
    .line 141
    move v0, v9

    .line 142
    goto :goto_1

    .line 143
    :cond_7
    move v0, v8

    .line 144
    :goto_1
    invoke-static {p1, p2, v0}, Lio/flutter/plugin/platform/a;->f(Landroid/graphics/Typeface;IZ)Landroid/graphics/Typeface;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_8
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 152
    .line 153
    :cond_9
    :goto_2
    iget-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 154
    .line 155
    if-nez p1, :cond_a

    .line 156
    .line 157
    move p1, v9

    .line 158
    goto :goto_3

    .line 159
    :cond_a
    move p1, v8

    .line 160
    :goto_3
    iput-boolean p1, p0, Lm/t;->m:Z
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 161
    .line 162
    :catch_0
    :cond_b
    iget-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 163
    .line 164
    if-nez p1, :cond_e

    .line 165
    .line 166
    invoke-virtual {v1, v5}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    if-eqz p1, :cond_e

    .line 171
    .line 172
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 173
    .line 174
    if-lt p2, v4, :cond_d

    .line 175
    .line 176
    iget p2, p0, Lm/t;->k:I

    .line 177
    .line 178
    if-eq p2, v3, :cond_d

    .line 179
    .line 180
    invoke-static {p1, v8}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    iget p2, p0, Lm/t;->k:I

    .line 185
    .line 186
    iget v0, p0, Lm/t;->j:I

    .line 187
    .line 188
    and-int/2addr v0, v2

    .line 189
    if-eqz v0, :cond_c

    .line 190
    .line 191
    move v8, v9

    .line 192
    :cond_c
    invoke-static {p1, p2, v8}, Lio/flutter/plugin/platform/a;->f(Landroid/graphics/Typeface;IZ)Landroid/graphics/Typeface;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 197
    .line 198
    goto :goto_4

    .line 199
    :cond_d
    iget p2, p0, Lm/t;->j:I

    .line 200
    .line 201
    invoke-static {p1, p2}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    iput-object p1, p0, Lm/t;->l:Landroid/graphics/Typeface;

    .line 206
    .line 207
    :cond_e
    :goto_4
    return-void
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

.class public final Lcom/alqursan/mkcards/MkCardsOperationService;
.super Landroid/app/Service;
.source "SourceFile"


# annotations
.annotation build Landroidx/annotation/Keep;
.end annotation


# static fields
.field private static final ACTION_APP_VISIBILITY:Ljava/lang/String; = "com.alqursan.mkcards.operation.APP_VISIBILITY"

.field private static final ACTION_BEGIN:Ljava/lang/String; = "com.alqursan.mkcards.operation.BEGIN"

.field private static final ACTION_BEGIN_REQUIRED:Ljava/lang/String; = "com.alqursan.mkcards.operation.BEGIN_REQUIRED"

.field private static final ACTION_END:Ljava/lang/String; = "com.alqursan.mkcards.operation.END"

.field private static final CHANNEL_ID:Ljava/lang/String; = "mkcards_long_operations"

.field private static final COMPLETION_CHANNEL_ID:Ljava/lang/String; = "mkcards_operation_results_v2"

.field private static final COMPLETION_NOTIFICATION_ID:I = 0xbca

.field public static final Companion:Lr0/u;

.field private static final EXTRA_APP_VISIBLE:Ljava/lang/String; = "app_visible"

.field private static final EXTRA_LABEL:Ljava/lang/String; = "operation_label"

.field private static final EXTRA_NOTIFY_COMPLETION:Ljava/lang/String; = "notify_completion"

.field private static final EXTRA_TOKEN:Ljava/lang/String; = "operation_token"

.field private static final NOTIFICATION_ID:I = 0xbc9

.field private static final WAKE_LOCK_TIMEOUT_MS:J = 0x1b7740L

.field private static final pendingTokens:Ljava/util/LinkedHashSet;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashSet<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private static final requiredCallbacks:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "LV0/l;",
            ">;"
        }
    .end annotation
.end field


# instance fields
.field private final activeTokens:Ljava/util/LinkedHashSet;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashSet<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private currentlyForeground:Z

.field private latestLabel:Ljava/lang/String;

.field private notifyCompletionWhenIdle:Z

.field private final requiredForegroundTokens:Ljava/util/LinkedHashSet;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashSet<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private wakeLock:Landroid/os/PowerManager$WakeLock;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lr0/u;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->Companion:Lr0/u;

    .line 7
    .line 8
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->pendingTokens:Ljava/util/LinkedHashSet;

    .line 14
    .line 15
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredCallbacks:Ljava/util/Map;

    .line 21
    .line 22
    return-void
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

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/app/Service;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 17
    .line 18
    const-string v0, ""

    .line 19
    .line 20
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 21
    .line 22
    return-void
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

.method public static final synthetic access$getPendingTokens$cp()Ljava/util/LinkedHashSet;
    .locals 1

    .line 1
    sget-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->pendingTokens:Ljava/util/LinkedHashSet;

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

.method public static final synthetic access$getRequiredCallbacks$cp()Ljava/util/Map;
    .locals 1

    .line 1
    sget-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredCallbacks:Ljava/util/Map;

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

.method private final acquireWakeLock()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/os/PowerManager$WakeLock;->isHeld()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-ne v0, v1, :cond_0

    .line 11
    .line 12
    return-void

    .line 13
    :cond_0
    const-string v0, "power"

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const-string v2, "null cannot be cast to non-null type android.os.PowerManager"

    .line 20
    .line 21
    invoke-static {v0, v2}, LW0/h;->c(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    check-cast v0, Landroid/os/PowerManager;

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    new-instance v3, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string v2, ":long-operation"

    .line 39
    .line 40
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-virtual {v0, v1, v2}, Landroid/os/PowerManager;->newWakeLock(ILjava/lang/String;)Landroid/os/PowerManager$WakeLock;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/4 v1, 0x0

    .line 52
    invoke-virtual {v0, v1}, Landroid/os/PowerManager$WakeLock;->setReferenceCounted(Z)V

    .line 53
    .line 54
    .line 55
    const-wide/32 v1, 0x1b7740

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v1, v2}, Landroid/os/PowerManager$WakeLock;->acquire(J)V

    .line 59
    .line 60
    .line 61
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 62
    .line 63
    return-void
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

.method private final buildNotification(Ljava/lang/String;Z)Landroid/app/Notification;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    new-instance v2, Landroid/content/Intent;

    .line 6
    .line 7
    const-class v3, Lcom/alqursan/mkcards/MainActivity;

    .line 8
    .line 9
    invoke-direct {v2, v0, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 10
    .line 11
    .line 12
    const/high16 v3, 0x24000000

    .line 13
    .line 14
    invoke-virtual {v2, v3}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 15
    .line 16
    .line 17
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    const/high16 v5, 0xc000000

    .line 21
    .line 22
    invoke-static {v0, v4, v2, v5}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    iget v5, v5, Landroid/content/pm/ApplicationInfo;->icon:I

    .line 31
    .line 32
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v6

    .line 36
    if-eqz v5, :cond_0

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const/4 v6, 0x0

    .line 40
    :goto_0
    if-eqz v6, :cond_1

    .line 41
    .line 42
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    const v5, 0x1080081

    .line 48
    .line 49
    .line 50
    :goto_1
    invoke-static/range {p1 .. p1}, Le1/f;->l0(Ljava/lang/CharSequence;)Z

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    if-eqz v6, :cond_2

    .line 55
    .line 56
    const-string v6, "\u0639\u0645\u0644\u064a\u0629 MKCards"

    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_2
    move-object/from16 v6, p1

    .line 60
    .line 61
    :goto_2
    new-instance v8, Lv/f;

    .line 62
    .line 63
    if-eqz v1, :cond_3

    .line 64
    .line 65
    const-string v9, "mkcards_operation_results_v2"

    .line 66
    .line 67
    goto :goto_3

    .line 68
    :cond_3
    const-string v9, "mkcards_long_operations"

    .line 69
    .line 70
    :goto_3
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v10, Ljava/util/ArrayList;

    .line 74
    .line 75
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 76
    .line 77
    .line 78
    new-instance v11, Ljava/util/ArrayList;

    .line 79
    .line 80
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 81
    .line 82
    .line 83
    new-instance v12, Ljava/util/ArrayList;

    .line 84
    .line 85
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 86
    .line 87
    .line 88
    iput v4, v8, Lv/f;->h:I

    .line 89
    .line 90
    new-instance v13, Landroid/app/Notification;

    .line 91
    .line 92
    invoke-direct {v13}, Landroid/app/Notification;-><init>()V

    .line 93
    .line 94
    .line 95
    iput-object v13, v8, Lv/f;->j:Landroid/app/Notification;

    .line 96
    .line 97
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 98
    .line 99
    .line 100
    move-result-wide v14

    .line 101
    iput-wide v14, v13, Landroid/app/Notification;->when:J

    .line 102
    .line 103
    const/4 v14, -0x1

    .line 104
    iput v14, v13, Landroid/app/Notification;->audioStreamType:I

    .line 105
    .line 106
    iput v4, v8, Lv/f;->d:I

    .line 107
    .line 108
    new-instance v15, Ljava/util/ArrayList;

    .line 109
    .line 110
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 111
    .line 112
    .line 113
    const/4 v14, 0x1

    .line 114
    iput-boolean v14, v8, Lv/f;->i:Z

    .line 115
    .line 116
    iput v5, v13, Landroid/app/Notification;->icon:I

    .line 117
    .line 118
    if-eqz v1, :cond_4

    .line 119
    .line 120
    const-string v5, "\u0627\u0646\u062a\u0647\u062a: "

    .line 121
    .line 122
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    goto :goto_4

    .line 127
    :cond_4
    const-string v5, "MKCards \u064a\u0639\u0645\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    .line 128
    .line 129
    :goto_4
    const/16 v7, 0x1400

    .line 130
    .line 131
    if-nez v5, :cond_5

    .line 132
    .line 133
    goto :goto_5

    .line 134
    :cond_5
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 135
    .line 136
    .line 137
    move-result v14

    .line 138
    if-le v14, v7, :cond_6

    .line 139
    .line 140
    invoke-virtual {v5, v4, v7}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    :cond_6
    :goto_5
    iput-object v5, v8, Lv/f;->a:Ljava/lang/CharSequence;

    .line 145
    .line 146
    if-eqz v1, :cond_7

    .line 147
    .line 148
    const-string v5, "\u0627\u0636\u063a\u0637 \u0644\u0644\u0639\u0648\u062f\u0629 \u0625\u0644\u0649 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    .line 149
    .line 150
    goto :goto_6

    .line 151
    :cond_7
    move-object v5, v6

    .line 152
    :goto_6
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 153
    .line 154
    .line 155
    move-result v14

    .line 156
    if-le v14, v7, :cond_8

    .line 157
    .line 158
    invoke-virtual {v5, v4, v7}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 159
    .line 160
    .line 161
    move-result-object v5

    .line 162
    :cond_8
    iput-object v5, v8, Lv/f;->b:Ljava/lang/CharSequence;

    .line 163
    .line 164
    iput-object v2, v8, Lv/f;->c:Landroid/app/PendingIntent;

    .line 165
    .line 166
    xor-int/lit8 v2, v1, 0x1

    .line 167
    .line 168
    const/4 v5, 0x2

    .line 169
    invoke-virtual {v8, v5, v2}, Lv/f;->a(IZ)V

    .line 170
    .line 171
    .line 172
    const/16 v2, 0x10

    .line 173
    .line 174
    invoke-virtual {v8, v2, v1}, Lv/f;->a(IZ)V

    .line 175
    .line 176
    .line 177
    const/16 v14, 0x8

    .line 178
    .line 179
    move/from16 v18, v2

    .line 180
    .line 181
    const/4 v2, 0x1

    .line 182
    invoke-virtual {v8, v14, v2}, Lv/f;->a(IZ)V

    .line 183
    .line 184
    .line 185
    if-eqz v1, :cond_9

    .line 186
    .line 187
    const-string v17, "status"

    .line 188
    .line 189
    :goto_7
    move/from16 v19, v5

    .line 190
    .line 191
    move-object/from16 v5, v17

    .line 192
    .line 193
    goto :goto_8

    .line 194
    :cond_9
    const-string v17, "progress"

    .line 195
    .line 196
    goto :goto_7

    .line 197
    :goto_8
    iput-object v5, v8, Lv/f;->f:Ljava/lang/String;

    .line 198
    .line 199
    if-eqz v1, :cond_a

    .line 200
    .line 201
    move v5, v2

    .line 202
    goto :goto_9

    .line 203
    :cond_a
    const/4 v5, -0x1

    .line 204
    :goto_9
    iput v5, v8, Lv/f;->d:I

    .line 205
    .line 206
    iput v2, v8, Lv/f;->h:I

    .line 207
    .line 208
    if-eqz v1, :cond_d

    .line 209
    .line 210
    new-instance v1, LC/c;

    .line 211
    .line 212
    const/4 v2, 0x7

    .line 213
    invoke-direct {v1, v2}, LC/c;-><init>(I)V

    .line 214
    .line 215
    .line 216
    const-string v2, "\u0627\u0646\u062a\u0647\u062a \u0627\u0644\u0639\u0645\u0644\u064a\u0629: "

    .line 217
    .line 218
    invoke-virtual {v2, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    if-nez v2, :cond_b

    .line 223
    .line 224
    goto :goto_a

    .line 225
    :cond_b
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    if-le v5, v7, :cond_c

    .line 230
    .line 231
    invoke-virtual {v2, v4, v7}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    :cond_c
    :goto_a
    iput-object v2, v1, LC/c;->c:Ljava/lang/Object;

    .line 236
    .line 237
    invoke-virtual {v8, v1}, Lv/f;->b(LC/c;)V

    .line 238
    .line 239
    .line 240
    const/4 v1, 0x3

    .line 241
    iput v1, v13, Landroid/app/Notification;->defaults:I

    .line 242
    .line 243
    :cond_d
    new-instance v1, Ljava/util/ArrayList;

    .line 244
    .line 245
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 246
    .line 247
    .line 248
    new-instance v1, Landroid/os/Bundle;

    .line 249
    .line 250
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 251
    .line 252
    .line 253
    const/16 v2, 0x1a

    .line 254
    .line 255
    if-lt v3, v2, :cond_e

    .line 256
    .line 257
    invoke-static {v0, v9}, LF/m;->a(Lcom/alqursan/mkcards/MkCardsOperationService;Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 258
    .line 259
    .line 260
    move-result-object v5

    .line 261
    goto :goto_b

    .line 262
    :cond_e
    new-instance v5, Landroid/app/Notification$Builder;

    .line 263
    .line 264
    invoke-direct {v5, v0}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;)V

    .line 265
    .line 266
    .line 267
    :goto_b
    iget-wide v6, v13, Landroid/app/Notification;->when:J

    .line 268
    .line 269
    invoke-virtual {v5, v6, v7}, Landroid/app/Notification$Builder;->setWhen(J)Landroid/app/Notification$Builder;

    .line 270
    .line 271
    .line 272
    move-result-object v6

    .line 273
    iget v7, v13, Landroid/app/Notification;->icon:I

    .line 274
    .line 275
    move/from16 p1, v14

    .line 276
    .line 277
    iget v14, v13, Landroid/app/Notification;->iconLevel:I

    .line 278
    .line 279
    invoke-virtual {v6, v7, v14}, Landroid/app/Notification$Builder;->setSmallIcon(II)Landroid/app/Notification$Builder;

    .line 280
    .line 281
    .line 282
    move-result-object v6

    .line 283
    iget-object v7, v13, Landroid/app/Notification;->contentView:Landroid/widget/RemoteViews;

    .line 284
    .line 285
    invoke-virtual {v6, v7}, Landroid/app/Notification$Builder;->setContent(Landroid/widget/RemoteViews;)Landroid/app/Notification$Builder;

    .line 286
    .line 287
    .line 288
    move-result-object v6

    .line 289
    iget-object v7, v13, Landroid/app/Notification;->tickerText:Ljava/lang/CharSequence;

    .line 290
    .line 291
    const/4 v14, 0x0

    .line 292
    invoke-virtual {v6, v7, v14}, Landroid/app/Notification$Builder;->setTicker(Ljava/lang/CharSequence;Landroid/widget/RemoteViews;)Landroid/app/Notification$Builder;

    .line 293
    .line 294
    .line 295
    move-result-object v6

    .line 296
    iget-object v7, v13, Landroid/app/Notification;->vibrate:[J

    .line 297
    .line 298
    invoke-virtual {v6, v7}, Landroid/app/Notification$Builder;->setVibrate([J)Landroid/app/Notification$Builder;

    .line 299
    .line 300
    .line 301
    move-result-object v6

    .line 302
    iget v7, v13, Landroid/app/Notification;->ledARGB:I

    .line 303
    .line 304
    iget v14, v13, Landroid/app/Notification;->ledOnMS:I

    .line 305
    .line 306
    iget v2, v13, Landroid/app/Notification;->ledOffMS:I

    .line 307
    .line 308
    invoke-virtual {v6, v7, v14, v2}, Landroid/app/Notification$Builder;->setLights(III)Landroid/app/Notification$Builder;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    iget v6, v13, Landroid/app/Notification;->flags:I

    .line 313
    .line 314
    and-int/lit8 v6, v6, 0x2

    .line 315
    .line 316
    if-eqz v6, :cond_f

    .line 317
    .line 318
    const/4 v6, 0x1

    .line 319
    goto :goto_c

    .line 320
    :cond_f
    move v6, v4

    .line 321
    :goto_c
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setOngoing(Z)Landroid/app/Notification$Builder;

    .line 322
    .line 323
    .line 324
    move-result-object v2

    .line 325
    iget v6, v13, Landroid/app/Notification;->flags:I

    .line 326
    .line 327
    and-int/lit8 v6, v6, 0x8

    .line 328
    .line 329
    if-eqz v6, :cond_10

    .line 330
    .line 331
    const/4 v6, 0x1

    .line 332
    goto :goto_d

    .line 333
    :cond_10
    move v6, v4

    .line 334
    :goto_d
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    iget v6, v13, Landroid/app/Notification;->flags:I

    .line 339
    .line 340
    and-int/lit8 v6, v6, 0x10

    .line 341
    .line 342
    if-eqz v6, :cond_11

    .line 343
    .line 344
    const/4 v6, 0x1

    .line 345
    goto :goto_e

    .line 346
    :cond_11
    move v6, v4

    .line 347
    :goto_e
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    .line 348
    .line 349
    .line 350
    move-result-object v2

    .line 351
    iget v6, v13, Landroid/app/Notification;->defaults:I

    .line 352
    .line 353
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setDefaults(I)Landroid/app/Notification$Builder;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    iget-object v6, v8, Lv/f;->a:Ljava/lang/CharSequence;

    .line 358
    .line 359
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 360
    .line 361
    .line 362
    move-result-object v2

    .line 363
    iget-object v6, v8, Lv/f;->b:Ljava/lang/CharSequence;

    .line 364
    .line 365
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 366
    .line 367
    .line 368
    move-result-object v2

    .line 369
    const/4 v14, 0x0

    .line 370
    invoke-virtual {v2, v14}, Landroid/app/Notification$Builder;->setContentInfo(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 371
    .line 372
    .line 373
    move-result-object v2

    .line 374
    iget-object v6, v8, Lv/f;->c:Landroid/app/PendingIntent;

    .line 375
    .line 376
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    iget-object v6, v13, Landroid/app/Notification;->deleteIntent:Landroid/app/PendingIntent;

    .line 381
    .line 382
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setDeleteIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    iget v6, v13, Landroid/app/Notification;->flags:I

    .line 387
    .line 388
    and-int/lit16 v6, v6, 0x80

    .line 389
    .line 390
    if-eqz v6, :cond_12

    .line 391
    .line 392
    const/4 v6, 0x1

    .line 393
    goto :goto_f

    .line 394
    :cond_12
    move v6, v4

    .line 395
    :goto_f
    invoke-virtual {v2, v14, v6}, Landroid/app/Notification$Builder;->setFullScreenIntent(Landroid/app/PendingIntent;Z)Landroid/app/Notification$Builder;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setNumber(I)Landroid/app/Notification$Builder;

    .line 400
    .line 401
    .line 402
    move-result-object v2

    .line 403
    invoke-virtual {v2, v4, v4, v4}, Landroid/app/Notification$Builder;->setProgress(IIZ)Landroid/app/Notification$Builder;

    .line 404
    .line 405
    .line 406
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setLargeIcon(Landroid/graphics/drawable/Icon;)Landroid/app/Notification$Builder;

    .line 407
    .line 408
    .line 409
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setSubText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setUsesChronometer(Z)Landroid/app/Notification$Builder;

    .line 414
    .line 415
    .line 416
    move-result-object v2

    .line 417
    iget v6, v8, Lv/f;->d:I

    .line 418
    .line 419
    invoke-virtual {v2, v6}, Landroid/app/Notification$Builder;->setPriority(I)Landroid/app/Notification$Builder;

    .line 420
    .line 421
    .line 422
    invoke-virtual {v10}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 427
    .line 428
    .line 429
    move-result v6

    .line 430
    if-nez v6, :cond_29

    .line 431
    .line 432
    iget-object v2, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 433
    .line 434
    if-eqz v2, :cond_13

    .line 435
    .line 436
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 437
    .line 438
    .line 439
    :cond_13
    const/4 v2, 0x1

    .line 440
    invoke-virtual {v5, v2}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    .line 441
    .line 442
    .line 443
    invoke-virtual {v5, v4}, Landroid/app/Notification$Builder;->setLocalOnly(Z)Landroid/app/Notification$Builder;

    .line 444
    .line 445
    .line 446
    const/4 v14, 0x0

    .line 447
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setGroup(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 448
    .line 449
    .line 450
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setSortKey(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 451
    .line 452
    .line 453
    invoke-virtual {v5, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;

    .line 454
    .line 455
    .line 456
    iget-object v2, v8, Lv/f;->f:Ljava/lang/String;

    .line 457
    .line 458
    invoke-virtual {v5, v2}, Landroid/app/Notification$Builder;->setCategory(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 459
    .line 460
    .line 461
    invoke-virtual {v5, v4}, Landroid/app/Notification$Builder;->setColor(I)Landroid/app/Notification$Builder;

    .line 462
    .line 463
    .line 464
    iget v2, v8, Lv/f;->h:I

    .line 465
    .line 466
    invoke-virtual {v5, v2}, Landroid/app/Notification$Builder;->setVisibility(I)Landroid/app/Notification$Builder;

    .line 467
    .line 468
    .line 469
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setPublicVersion(Landroid/app/Notification;)Landroid/app/Notification$Builder;

    .line 470
    .line 471
    .line 472
    iget-object v2, v13, Landroid/app/Notification;->sound:Landroid/net/Uri;

    .line 473
    .line 474
    iget-object v6, v13, Landroid/app/Notification;->audioAttributes:Landroid/media/AudioAttributes;

    .line 475
    .line 476
    invoke-virtual {v5, v2, v6}, Landroid/app/Notification$Builder;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)Landroid/app/Notification$Builder;

    .line 477
    .line 478
    .line 479
    const/16 v2, 0x1c

    .line 480
    .line 481
    if-ge v3, v2, :cond_16

    .line 482
    .line 483
    new-instance v3, Ljava/util/ArrayList;

    .line 484
    .line 485
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 486
    .line 487
    .line 488
    move-result v6

    .line 489
    invoke-direct {v3, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 490
    .line 491
    .line 492
    invoke-virtual {v11}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 493
    .line 494
    .line 495
    move-result-object v6

    .line 496
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 497
    .line 498
    .line 499
    move-result v7

    .line 500
    if-nez v7, :cond_15

    .line 501
    .line 502
    new-instance v6, Lr/f;

    .line 503
    .line 504
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 505
    .line 506
    .line 507
    move-result v7

    .line 508
    invoke-virtual {v15}, Ljava/util/ArrayList;->size()I

    .line 509
    .line 510
    .line 511
    move-result v10

    .line 512
    add-int/2addr v10, v7

    .line 513
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 514
    .line 515
    .line 516
    sget-object v7, Ls/a;->a:[I

    .line 517
    .line 518
    iput-object v7, v6, Lr/f;->a:[I

    .line 519
    .line 520
    sget-object v7, Ls/a;->b:[Ljava/lang/Object;

    .line 521
    .line 522
    iput-object v7, v6, Lr/f;->b:[Ljava/lang/Object;

    .line 523
    .line 524
    if-lez v10, :cond_14

    .line 525
    .line 526
    new-array v7, v10, [I

    .line 527
    .line 528
    iput-object v7, v6, Lr/f;->a:[I

    .line 529
    .line 530
    new-array v7, v10, [Ljava/lang/Object;

    .line 531
    .line 532
    iput-object v7, v6, Lr/f;->b:[Ljava/lang/Object;

    .line 533
    .line 534
    :cond_14
    invoke-virtual {v6, v3}, Lr/f;->addAll(Ljava/util/Collection;)Z

    .line 535
    .line 536
    .line 537
    invoke-virtual {v6, v15}, Lr/f;->addAll(Ljava/util/Collection;)Z

    .line 538
    .line 539
    .line 540
    new-instance v15, Ljava/util/ArrayList;

    .line 541
    .line 542
    invoke-direct {v15, v6}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 543
    .line 544
    .line 545
    goto :goto_10

    .line 546
    :cond_15
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    move-result-object v1

    .line 550
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 551
    .line 552
    .line 553
    new-instance v1, Ljava/lang/ClassCastException;

    .line 554
    .line 555
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 556
    .line 557
    .line 558
    throw v1

    .line 559
    :cond_16
    :goto_10
    invoke-interface {v15}, Ljava/util/List;->isEmpty()Z

    .line 560
    .line 561
    .line 562
    move-result v3

    .line 563
    if-nez v3, :cond_17

    .line 564
    .line 565
    invoke-virtual {v15}, Ljava/util/ArrayList;->size()I

    .line 566
    .line 567
    .line 568
    move-result v3

    .line 569
    move v6, v4

    .line 570
    :goto_11
    if-ge v6, v3, :cond_17

    .line 571
    .line 572
    invoke-virtual {v15, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    move-result-object v7

    .line 576
    add-int/lit8 v6, v6, 0x1

    .line 577
    .line 578
    check-cast v7, Ljava/lang/String;

    .line 579
    .line 580
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->addPerson(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 581
    .line 582
    .line 583
    goto :goto_11

    .line 584
    :cond_17
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 585
    .line 586
    .line 587
    move-result v3

    .line 588
    if-lez v3, :cond_1d

    .line 589
    .line 590
    iget-object v3, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 591
    .line 592
    if-nez v3, :cond_18

    .line 593
    .line 594
    new-instance v3, Landroid/os/Bundle;

    .line 595
    .line 596
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 597
    .line 598
    .line 599
    iput-object v3, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 600
    .line 601
    :cond_18
    iget-object v3, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 602
    .line 603
    const-string v6, "android.car.EXTENSIONS"

    .line 604
    .line 605
    invoke-virtual {v3, v6}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 606
    .line 607
    .line 608
    move-result-object v3

    .line 609
    if-nez v3, :cond_19

    .line 610
    .line 611
    new-instance v3, Landroid/os/Bundle;

    .line 612
    .line 613
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 614
    .line 615
    .line 616
    :cond_19
    new-instance v7, Landroid/os/Bundle;

    .line 617
    .line 618
    invoke-direct {v7, v3}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 619
    .line 620
    .line 621
    new-instance v10, Landroid/os/Bundle;

    .line 622
    .line 623
    invoke-direct {v10}, Landroid/os/Bundle;-><init>()V

    .line 624
    .line 625
    .line 626
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 627
    .line 628
    .line 629
    move-result v13

    .line 630
    if-gtz v13, :cond_1b

    .line 631
    .line 632
    const-string v12, "invisible_actions"

    .line 633
    .line 634
    invoke-virtual {v3, v12, v10}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 635
    .line 636
    .line 637
    invoke-virtual {v7, v12, v10}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 638
    .line 639
    .line 640
    iget-object v10, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 641
    .line 642
    if-nez v10, :cond_1a

    .line 643
    .line 644
    new-instance v10, Landroid/os/Bundle;

    .line 645
    .line 646
    invoke-direct {v10}, Landroid/os/Bundle;-><init>()V

    .line 647
    .line 648
    .line 649
    iput-object v10, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 650
    .line 651
    :cond_1a
    iget-object v10, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 652
    .line 653
    invoke-virtual {v10, v6, v3}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 654
    .line 655
    .line 656
    invoke-virtual {v1, v6, v7}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 657
    .line 658
    .line 659
    goto :goto_12

    .line 660
    :cond_1b
    invoke-static {v4}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 661
    .line 662
    .line 663
    invoke-virtual {v12, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    if-nez v1, :cond_1c

    .line 668
    .line 669
    new-instance v1, Landroid/os/Bundle;

    .line 670
    .line 671
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 672
    .line 673
    .line 674
    const/16 v16, 0x0

    .line 675
    .line 676
    throw v16

    .line 677
    :cond_1c
    new-instance v1, Ljava/lang/ClassCastException;

    .line 678
    .line 679
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 680
    .line 681
    .line 682
    throw v1

    .line 683
    :cond_1d
    :goto_12
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 684
    .line 685
    const/16 v6, 0x18

    .line 686
    .line 687
    if-lt v3, v6, :cond_1e

    .line 688
    .line 689
    iget-object v7, v8, Lv/f;->g:Landroid/os/Bundle;

    .line 690
    .line 691
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setExtras(Landroid/os/Bundle;)Landroid/app/Notification$Builder;

    .line 692
    .line 693
    .line 694
    invoke-static {v5}, LI/j;->d(Landroid/app/Notification$Builder;)V

    .line 695
    .line 696
    .line 697
    :cond_1e
    const/16 v7, 0x1a

    .line 698
    .line 699
    if-lt v3, v7, :cond_1f

    .line 700
    .line 701
    invoke-static {v5}, LF/m;->h(Landroid/app/Notification$Builder;)V

    .line 702
    .line 703
    .line 704
    invoke-static {v5}, LF/m;->n(Landroid/app/Notification$Builder;)V

    .line 705
    .line 706
    .line 707
    invoke-static {v5}, LF/m;->o(Landroid/app/Notification$Builder;)V

    .line 708
    .line 709
    .line 710
    invoke-static {v5}, LF/m;->p(Landroid/app/Notification$Builder;)V

    .line 711
    .line 712
    .line 713
    invoke-static {v5}, LF/m;->j(Landroid/app/Notification$Builder;)V

    .line 714
    .line 715
    .line 716
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 717
    .line 718
    .line 719
    move-result v7

    .line 720
    if-nez v7, :cond_1f

    .line 721
    .line 722
    const/4 v14, 0x0

    .line 723
    invoke-virtual {v5, v14}, Landroid/app/Notification$Builder;->setSound(Landroid/net/Uri;)Landroid/app/Notification$Builder;

    .line 724
    .line 725
    .line 726
    move-result-object v7

    .line 727
    invoke-virtual {v7, v4}, Landroid/app/Notification$Builder;->setDefaults(I)Landroid/app/Notification$Builder;

    .line 728
    .line 729
    .line 730
    move-result-object v7

    .line 731
    invoke-virtual {v7, v4, v4, v4}, Landroid/app/Notification$Builder;->setLights(III)Landroid/app/Notification$Builder;

    .line 732
    .line 733
    .line 734
    move-result-object v4

    .line 735
    invoke-virtual {v4, v14}, Landroid/app/Notification$Builder;->setVibrate([J)Landroid/app/Notification$Builder;

    .line 736
    .line 737
    .line 738
    :cond_1f
    if-lt v3, v2, :cond_21

    .line 739
    .line 740
    invoke-virtual {v11}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 741
    .line 742
    .line 743
    move-result-object v2

    .line 744
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 745
    .line 746
    .line 747
    move-result v4

    .line 748
    if-nez v4, :cond_20

    .line 749
    .line 750
    goto :goto_13

    .line 751
    :cond_20
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 752
    .line 753
    .line 754
    move-result-object v1

    .line 755
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 756
    .line 757
    .line 758
    new-instance v1, Ljava/lang/ClassCastException;

    .line 759
    .line 760
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 761
    .line 762
    .line 763
    throw v1

    .line 764
    :cond_21
    :goto_13
    const/16 v2, 0x1d

    .line 765
    .line 766
    if-lt v3, v2, :cond_22

    .line 767
    .line 768
    iget-boolean v2, v8, Lv/f;->i:Z

    .line 769
    .line 770
    invoke-static {v5, v2}, Lv/b;->b(Landroid/app/Notification$Builder;Z)V

    .line 771
    .line 772
    .line 773
    invoke-static {v5}, Lv/b;->c(Landroid/app/Notification$Builder;)V

    .line 774
    .line 775
    .line 776
    :cond_22
    const/16 v2, 0x24

    .line 777
    .line 778
    if-lt v3, v2, :cond_23

    .line 779
    .line 780
    invoke-static {v5}, LG/e;->f(Landroid/app/Notification$Builder;)V

    .line 781
    .line 782
    .line 783
    :cond_23
    iget-object v2, v8, Lv/f;->e:LC/c;

    .line 784
    .line 785
    if-eqz v2, :cond_24

    .line 786
    .line 787
    new-instance v4, Landroid/app/Notification$BigTextStyle;

    .line 788
    .line 789
    invoke-direct {v4, v5}, Landroid/app/Notification$BigTextStyle;-><init>(Landroid/app/Notification$Builder;)V

    .line 790
    .line 791
    .line 792
    const/4 v14, 0x0

    .line 793
    invoke-virtual {v4, v14}, Landroid/app/Notification$BigTextStyle;->setBigContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    .line 794
    .line 795
    .line 796
    move-result-object v4

    .line 797
    iget-object v7, v2, LC/c;->c:Ljava/lang/Object;

    .line 798
    .line 799
    check-cast v7, Ljava/lang/CharSequence;

    .line 800
    .line 801
    invoke-virtual {v4, v7}, Landroid/app/Notification$BigTextStyle;->bigText(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    .line 802
    .line 803
    .line 804
    :cond_24
    const/16 v7, 0x1a

    .line 805
    .line 806
    if-lt v3, v7, :cond_25

    .line 807
    .line 808
    invoke-virtual {v5}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    .line 809
    .line 810
    .line 811
    move-result-object v1

    .line 812
    goto :goto_14

    .line 813
    :cond_25
    if-lt v3, v6, :cond_26

    .line 814
    .line 815
    invoke-virtual {v5}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    .line 816
    .line 817
    .line 818
    move-result-object v1

    .line 819
    goto :goto_14

    .line 820
    :cond_26
    invoke-virtual {v5, v1}, Landroid/app/Notification$Builder;->setExtras(Landroid/os/Bundle;)Landroid/app/Notification$Builder;

    .line 821
    .line 822
    .line 823
    invoke-virtual {v5}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    .line 824
    .line 825
    .line 826
    move-result-object v1

    .line 827
    :goto_14
    if-eqz v2, :cond_27

    .line 828
    .line 829
    iget-object v3, v8, Lv/f;->e:LC/c;

    .line 830
    .line 831
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 832
    .line 833
    .line 834
    :cond_27
    if-eqz v2, :cond_28

    .line 835
    .line 836
    iget-object v2, v1, Landroid/app/Notification;->extras:Landroid/os/Bundle;

    .line 837
    .line 838
    if-eqz v2, :cond_28

    .line 839
    .line 840
    const-string v3, "androidx.core.app.NotificationCompat$BigTextStyle"

    .line 841
    .line 842
    const-string v4, "androidx.core.app.extra.COMPAT_TEMPLATE"

    .line 843
    .line 844
    invoke-virtual {v2, v4, v3}, Landroid/os/BaseBundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 845
    .line 846
    .line 847
    :cond_28
    const-string v2, "build(...)"

    .line 848
    .line 849
    invoke-static {v1, v2}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 850
    .line 851
    .line 852
    return-object v1

    .line 853
    :cond_29
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 854
    .line 855
    .line 856
    move-result-object v1

    .line 857
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 858
    .line 859
    .line 860
    new-instance v1, Ljava/lang/ClassCastException;

    .line 861
    .line 862
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 863
    .line 864
    .line 865
    throw v1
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

.method public static synthetic buildNotification$default(Lcom/alqursan/mkcards/MkCardsOperationService;Ljava/lang/String;ZILjava/lang/Object;)Landroid/app/Notification;
    .locals 0

    .line 1
    and-int/lit8 p3, p3, 0x2

    .line 2
    .line 3
    if-eqz p3, :cond_0

    .line 4
    .line 5
    const/4 p2, 0x0

    .line 6
    :cond_0
    invoke-direct {p0, p1, p2}, Lcom/alqursan/mkcards/MkCardsOperationService;->buildNotification(Ljava/lang/String;Z)Landroid/app/Notification;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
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

.method private final createNotificationChannel()V
    .locals 5

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1a

    .line 4
    .line 5
    if-ge v0, v1, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    const-string v0, "notification"

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "null cannot be cast to non-null type android.app.NotificationManager"

    .line 15
    .line 16
    invoke-static {v0, v1}, LW0/h;->c(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    check-cast v0, Landroid/app/NotificationManager;

    .line 20
    .line 21
    invoke-static {}, Lorg/apache/tika/pipes/async/a;->l()V

    .line 22
    .line 23
    .line 24
    invoke-static {}, Lr0/s;->a()Landroid/app/NotificationChannel;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-static {v1}, Lorg/apache/tika/pipes/async/a;->m(Landroid/app/NotificationChannel;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1}, Lorg/apache/tika/pipes/async/a;->z(Landroid/app/NotificationChannel;)V

    .line 32
    .line 33
    .line 34
    invoke-static {v0, v1}, Lorg/apache/tika/pipes/async/a;->n(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V

    .line 35
    .line 36
    .line 37
    invoke-static {}, Lorg/apache/tika/pipes/async/a;->l()V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lr0/s;->g()Landroid/app/NotificationChannel;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    invoke-static {v1}, Lorg/apache/tika/pipes/async/a;->C(Landroid/app/NotificationChannel;)V

    .line 45
    .line 46
    .line 47
    invoke-static {v1}, Lr0/s;->e(Landroid/app/NotificationChannel;)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1}, Lr0/s;->i(Landroid/app/NotificationChannel;)V

    .line 51
    .line 52
    .line 53
    const/4 v2, 0x2

    .line 54
    invoke-static {v2}, Landroid/media/RingtoneManager;->getDefaultUri(I)Landroid/net/Uri;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    new-instance v3, Landroid/media/AudioAttributes$Builder;

    .line 59
    .line 60
    invoke-direct {v3}, Landroid/media/AudioAttributes$Builder;-><init>()V

    .line 61
    .line 62
    .line 63
    const/16 v4, 0xa

    .line 64
    .line 65
    invoke-virtual {v3, v4}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    const/4 v4, 0x4

    .line 70
    invoke-virtual {v3, v4}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-virtual {v3}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    invoke-static {v1, v2, v3}, Lr0/s;->f(Landroid/app/NotificationChannel;Landroid/net/Uri;Landroid/media/AudioAttributes;)V

    .line 79
    .line 80
    .line 81
    invoke-static {v0, v1}, Lorg/apache/tika/pipes/async/a;->n(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V

    .line 82
    .line 83
    .line 84
    return-void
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

.method private final enterForegroundMode()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    invoke-static {p0, v0, v3, v1, v2}, Lcom/alqursan/mkcards/MkCardsOperationService;->buildNotification$default(Lcom/alqursan/mkcards/MkCardsOperationService;Ljava/lang/String;ZILjava/lang/Object;)Landroid/app/Notification;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const/16 v1, 0xbc9

    .line 11
    .line 12
    invoke-virtual {p0, v1, v0}, Landroid/app/Service;->startForeground(ILandroid/app/Notification;)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    iput-boolean v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 17
    .line 18
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->acquireWakeLock()V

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

.method private final leaveForegroundMode()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->releaseWakeLock()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v1, 0x18

    .line 12
    .line 13
    if-lt v0, v1, :cond_1

    .line 14
    .line 15
    invoke-static {p0}, Lorg/apache/tika/pipes/c;->g(Lcom/alqursan/mkcards/MkCardsOperationService;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const/4 v0, 0x1

    .line 20
    invoke-virtual {p0, v0}, Landroid/app/Service;->stopForeground(Z)V

    .line 21
    .line 22
    .line 23
    :goto_0
    const/4 v0, 0x0

    .line 24
    iput-boolean v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 25
    .line 26
    return-void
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

.method private final releaseWakeLock()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object v1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 3
    .line 4
    if-eqz v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {v1}, Landroid/os/PowerManager$WakeLock;->isHeld()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x1

    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v1}, Landroid/os/PowerManager$WakeLock;->release()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :catchall_0
    move-exception v1

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    :goto_0
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 24
    .line 25
    return-void

    .line 26
    :goto_1
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 27
    .line 28
    throw v1

    .line 29
    :catch_0
    iput-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->wakeLock:Landroid/os/PowerManager$WakeLock;

    .line 30
    .line 31
    return-void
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

.method private final showCompletionNotification(Ljava/lang/String;)V
    .locals 2

    .line 1
    :try_start_0
    const-string v0, "notification"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "null cannot be cast to non-null type android.app.NotificationManager"

    .line 8
    .line 9
    invoke-static {v0, v1}, LW0/h;->c(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Landroid/app/NotificationManager;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-direct {p0, p1, v1}, Lcom/alqursan/mkcards/MkCardsOperationService;->buildNotification(Ljava/lang/String;Z)Landroid/app/Notification;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const/16 v1, 0xbca

    .line 20
    .line 21
    invoke-virtual {v0, v1, p1}, Landroid/app/NotificationManager;->notify(ILandroid/app/Notification;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 22
    .line 23
    .line 24
    :catch_0
    return-void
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

.method private final stopWhenIdle()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->leaveForegroundMode()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/app/Service;->stopSelf()V

    .line 5
    .line 6
    .line 7
    return-void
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


# virtual methods
.method public onBind(Landroid/content/Intent;)Landroid/os/IBinder;
    .locals 0

    const/4 p1, 0x0

    return-object p1
.end method

.method public onCreate()V
    .locals 0

    .line 1
    invoke-super {p0}, Landroid/app/Service;->onCreate()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->createNotificationChannel()V

    .line 5
    .line 6
    .line 7
    return-void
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

.method public onDestroy()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-static {v0}, LL0/i;->h0(Ljava/lang/Iterable;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const/4 v2, 0x0

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/String;

    .line 23
    .line 24
    sget-object v3, Lcom/alqursan/mkcards/MkCardsOperationService;->Companion:Lr0/u;

    .line 25
    .line 26
    invoke-virtual {v3, v1}, Lr0/u;->g(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v3, v1, v2}, Lr0/u;->a(Ljava/lang/String;Z)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/util/AbstractCollection;->clear()V

    .line 36
    .line 37
    .line 38
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->releaseWakeLock()V

    .line 39
    .line 40
    .line 41
    iput-boolean v2, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 42
    .line 43
    invoke-super {p0}, Landroid/app/Service;->onDestroy()V

    .line 44
    .line 45
    .line 46
    return-void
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

.method public onStartCommand(Landroid/content/Intent;II)I
    .locals 8

    .line 1
    const-string p2, "operation_label"

    .line 2
    .line 3
    const-string p3, ""

    .line 4
    .line 5
    sget-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->Companion:Lr0/u;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const-string v2, "operation_token"

    .line 11
    .line 12
    invoke-virtual {p1, v2}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move-object v2, v1

    .line 18
    :goto_0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 19
    .line 20
    .line 21
    invoke-static {v2}, Lr0/u;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :cond_1
    const/4 v3, 0x2

    .line 32
    if-eqz v1, :cond_1e

    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    const/16 v5, 0x78

    .line 39
    .line 40
    const/4 v6, 0x1

    .line 41
    const/4 v7, 0x0

    .line 42
    sparse-switch v4, :sswitch_data_0

    .line 43
    .line 44
    .line 45
    goto/16 :goto_9

    .line 46
    .line 47
    :sswitch_0
    const-string v0, "com.alqursan.mkcards.operation.BEGIN"

    .line 48
    .line 49
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-nez v0, :cond_2

    .line 54
    .line 55
    goto/16 :goto_9

    .line 56
    .line 57
    :cond_2
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-nez v0, :cond_3

    .line 62
    .line 63
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 64
    .line 65
    .line 66
    return v3

    .line 67
    :cond_3
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 68
    .line 69
    invoke-virtual {v0}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    iget-object v1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 74
    .line 75
    invoke-virtual {v1, v2}, Ljava/util/AbstractCollection;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    invoke-virtual {p1, p2}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    if-nez p2, :cond_4

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_4
    move-object p3, p2

    .line 86
    :goto_1
    invoke-static {p3}, Le1/f;->y0(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p2

    .line 94
    invoke-static {v5, p2}, Le1/f;->x0(ILjava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    if-nez v0, :cond_5

    .line 99
    .line 100
    iget-object p3, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 101
    .line 102
    invoke-static {p3}, Le1/f;->l0(Ljava/lang/CharSequence;)Z

    .line 103
    .line 104
    .line 105
    move-result p3

    .line 106
    if-eqz p3, :cond_6

    .line 107
    .line 108
    :cond_5
    iput-object p2, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 109
    .line 110
    :cond_6
    iget-boolean p2, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->notifyCompletionWhenIdle:Z

    .line 111
    .line 112
    if-nez p2, :cond_8

    .line 113
    .line 114
    const-string p2, "notify_completion"

    .line 115
    .line 116
    invoke-virtual {p1, p2, v7}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    if-eqz p1, :cond_7

    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_7
    move v6, v7

    .line 124
    :cond_8
    :goto_2
    iput-boolean v6, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->notifyCompletionWhenIdle:Z

    .line 125
    .line 126
    sget-object p1, Lcom/alqursan/mkcards/MainActivity;->Companion:Lr0/n;

    .line 127
    .line 128
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 129
    .line 130
    .line 131
    invoke-static {}, Lcom/alqursan/mkcards/MainActivity;->access$getVisibleToUser$cp()Z

    .line 132
    .line 133
    .line 134
    move-result p1

    .line 135
    if-eqz p1, :cond_9

    .line 136
    .line 137
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 138
    .line 139
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 140
    .line 141
    .line 142
    move-result p1

    .line 143
    if-eqz p1, :cond_9

    .line 144
    .line 145
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->leaveForegroundMode()V

    .line 146
    .line 147
    .line 148
    return v3

    .line 149
    :cond_9
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 150
    .line 151
    .line 152
    return v3

    .line 153
    :sswitch_1
    const-string p2, "com.alqursan.mkcards.operation.APP_VISIBILITY"

    .line 154
    .line 155
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result p2

    .line 159
    if-nez p2, :cond_a

    .line 160
    .line 161
    goto/16 :goto_9

    .line 162
    .line 163
    :cond_a
    const-string p2, "app_visible"

    .line 164
    .line 165
    invoke-virtual {p1, p2, v7}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    if-eqz p1, :cond_b

    .line 170
    .line 171
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 172
    .line 173
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 174
    .line 175
    .line 176
    move-result p1

    .line 177
    if-eqz p1, :cond_b

    .line 178
    .line 179
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->leaveForegroundMode()V

    .line 180
    .line 181
    .line 182
    return v3

    .line 183
    :cond_b
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 184
    .line 185
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 186
    .line 187
    .line 188
    move-result p1

    .line 189
    if-nez p1, :cond_c

    .line 190
    .line 191
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 192
    .line 193
    .line 194
    return v3

    .line 195
    :cond_c
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 196
    .line 197
    .line 198
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 199
    .line 200
    .line 201
    return v3

    .line 202
    :sswitch_2
    const-string p1, "com.alqursan.mkcards.operation.END"

    .line 203
    .line 204
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result p1

    .line 208
    if-nez p1, :cond_d

    .line 209
    .line 210
    goto/16 :goto_9

    .line 211
    .line 212
    :cond_d
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 213
    .line 214
    invoke-virtual {p1, v2}, Ljava/util/AbstractCollection;->remove(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    invoke-virtual {v0, v2, v7}, Lr0/u;->a(Ljava/lang/String;Z)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 221
    .line 222
    .line 223
    move-result p1

    .line 224
    if-lez p1, :cond_e

    .line 225
    .line 226
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 227
    .line 228
    invoke-virtual {p1, v2}, Ljava/util/AbstractCollection;->remove(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    move-result p1

    .line 232
    if-eqz p1, :cond_e

    .line 233
    .line 234
    goto :goto_3

    .line 235
    :cond_e
    move v6, v7

    .line 236
    :goto_3
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 237
    .line 238
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 239
    .line 240
    .line 241
    move-result p1

    .line 242
    if-eqz p1, :cond_11

    .line 243
    .line 244
    sget-object p1, Lcom/alqursan/mkcards/MainActivity;->Companion:Lr0/n;

    .line 245
    .line 246
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 247
    .line 248
    .line 249
    invoke-static {}, Lcom/alqursan/mkcards/MainActivity;->access$getVisibleToUser$cp()Z

    .line 250
    .line 251
    .line 252
    move-result p1

    .line 253
    if-nez p1, :cond_f

    .line 254
    .line 255
    iget-boolean p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 256
    .line 257
    if-nez p1, :cond_f

    .line 258
    .line 259
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 260
    .line 261
    .line 262
    :cond_f
    if-eqz v6, :cond_10

    .line 263
    .line 264
    iget-boolean p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->notifyCompletionWhenIdle:Z

    .line 265
    .line 266
    if-eqz p1, :cond_10

    .line 267
    .line 268
    invoke-static {}, Lcom/alqursan/mkcards/MainActivity;->access$getVisibleToUser$cp()Z

    .line 269
    .line 270
    .line 271
    move-result p1

    .line 272
    if-nez p1, :cond_10

    .line 273
    .line 274
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 275
    .line 276
    invoke-direct {p0, p1}, Lcom/alqursan/mkcards/MkCardsOperationService;->showCompletionNotification(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    :cond_10
    iput-boolean v7, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->notifyCompletionWhenIdle:Z

    .line 280
    .line 281
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 282
    .line 283
    .line 284
    iput-object p3, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 285
    .line 286
    return v3

    .line 287
    :cond_11
    sget-object p1, Lcom/alqursan/mkcards/MainActivity;->Companion:Lr0/n;

    .line 288
    .line 289
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 290
    .line 291
    .line 292
    invoke-static {}, Lcom/alqursan/mkcards/MainActivity;->access$getVisibleToUser$cp()Z

    .line 293
    .line 294
    .line 295
    move-result p1

    .line 296
    if-eqz p1, :cond_13

    .line 297
    .line 298
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 299
    .line 300
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 301
    .line 302
    .line 303
    move-result p1

    .line 304
    if-nez p1, :cond_12

    .line 305
    .line 306
    goto :goto_4

    .line 307
    :cond_12
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->leaveForegroundMode()V

    .line 308
    .line 309
    .line 310
    return v3

    .line 311
    :cond_13
    :goto_4
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 312
    .line 313
    .line 314
    return v3

    .line 315
    :sswitch_3
    const-string v4, "com.alqursan.mkcards.operation.BEGIN_REQUIRED"

    .line 316
    .line 317
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v1

    .line 321
    if-nez v1, :cond_14

    .line 322
    .line 323
    goto/16 :goto_9

    .line 324
    .line 325
    :cond_14
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 326
    .line 327
    .line 328
    move-result v1

    .line 329
    if-nez v1, :cond_15

    .line 330
    .line 331
    goto :goto_5

    .line 332
    :cond_15
    monitor-enter v0

    .line 333
    :try_start_0
    invoke-static {}, Lcom/alqursan/mkcards/MkCardsOperationService;->access$getPendingTokens$cp()Ljava/util/LinkedHashSet;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    invoke-virtual {v1, v2}, Ljava/util/AbstractCollection;->contains(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 341
    monitor-exit v0

    .line 342
    if-nez v1, :cond_18

    .line 343
    .line 344
    :goto_5
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 345
    .line 346
    .line 347
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 348
    .line 349
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 350
    .line 351
    .line 352
    move-result p1

    .line 353
    if-eqz p1, :cond_16

    .line 354
    .line 355
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 356
    .line 357
    .line 358
    goto :goto_6

    .line 359
    :cond_16
    sget-object p1, Lcom/alqursan/mkcards/MainActivity;->Companion:Lr0/n;

    .line 360
    .line 361
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 362
    .line 363
    .line 364
    invoke-static {}, Lcom/alqursan/mkcards/MainActivity;->access$getVisibleToUser$cp()Z

    .line 365
    .line 366
    .line 367
    move-result p1

    .line 368
    if-eqz p1, :cond_17

    .line 369
    .line 370
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 371
    .line 372
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 373
    .line 374
    .line 375
    move-result p1

    .line 376
    if-eqz p1, :cond_17

    .line 377
    .line 378
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->leaveForegroundMode()V

    .line 379
    .line 380
    .line 381
    :cond_17
    :goto_6
    invoke-virtual {v0, v2, v7}, Lr0/u;->a(Ljava/lang/String;Z)V

    .line 382
    .line 383
    .line 384
    return v3

    .line 385
    :cond_18
    iget-object v1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 386
    .line 387
    invoke-virtual {v1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 388
    .line 389
    .line 390
    move-result v1

    .line 391
    iget-object v4, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 392
    .line 393
    invoke-virtual {v4, v2}, Ljava/util/AbstractCollection;->add(Ljava/lang/Object;)Z

    .line 394
    .line 395
    .line 396
    iget-object v4, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 397
    .line 398
    invoke-virtual {v4, v2}, Ljava/util/AbstractCollection;->add(Ljava/lang/Object;)Z

    .line 399
    .line 400
    .line 401
    if-nez v1, :cond_19

    .line 402
    .line 403
    iget-object v1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 404
    .line 405
    invoke-static {v1}, Le1/f;->l0(Ljava/lang/CharSequence;)Z

    .line 406
    .line 407
    .line 408
    move-result v1

    .line 409
    if-eqz v1, :cond_1b

    .line 410
    .line 411
    :cond_19
    invoke-virtual {p1, p2}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    if-nez p1, :cond_1a

    .line 416
    .line 417
    goto :goto_7

    .line 418
    :cond_1a
    move-object p3, p1

    .line 419
    :goto_7
    invoke-static {p3}, Le1/f;->y0(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 420
    .line 421
    .line 422
    move-result-object p1

    .line 423
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object p1

    .line 427
    invoke-static {v5, p1}, Le1/f;->x0(ILjava/lang/String;)Ljava/lang/String;

    .line 428
    .line 429
    .line 430
    move-result-object p1

    .line 431
    iput-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->latestLabel:Ljava/lang/String;

    .line 432
    .line 433
    :cond_1b
    :try_start_1
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->enterForegroundMode()V

    .line 434
    .line 435
    .line 436
    iget-boolean p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->currentlyForeground:Z

    .line 437
    .line 438
    if-eqz p1, :cond_1c

    .line 439
    .line 440
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 441
    .line 442
    invoke-virtual {p1, v2}, Ljava/util/AbstractCollection;->contains(Ljava/lang/Object;)Z

    .line 443
    .line 444
    .line 445
    move-result p1

    .line 446
    if-eqz p1, :cond_1c

    .line 447
    .line 448
    goto :goto_8

    .line 449
    :cond_1c
    move v6, v7

    .line 450
    :goto_8
    invoke-virtual {v0, v2, v6}, Lr0/u;->a(Ljava/lang/String;Z)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 451
    .line 452
    .line 453
    return v3

    .line 454
    :catch_0
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 455
    .line 456
    invoke-virtual {p1, v2}, Ljava/util/AbstractCollection;->remove(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 460
    .line 461
    invoke-virtual {p1, v2}, Ljava/util/AbstractCollection;->remove(Ljava/lang/Object;)Z

    .line 462
    .line 463
    .line 464
    sget-object p1, Lcom/alqursan/mkcards/MkCardsOperationService;->Companion:Lr0/u;

    .line 465
    .line 466
    invoke-virtual {p1, v2}, Lr0/u;->g(Ljava/lang/String;)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {p1, v2, v7}, Lr0/u;->a(Ljava/lang/String;Z)V

    .line 470
    .line 471
    .line 472
    iget-object p1, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 473
    .line 474
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->isEmpty()Z

    .line 475
    .line 476
    .line 477
    move-result p1

    .line 478
    if-eqz p1, :cond_1d

    .line 479
    .line 480
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 481
    .line 482
    .line 483
    :cond_1d
    return v3

    .line 484
    :catchall_0
    move-exception p1

    .line 485
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 486
    throw p1

    .line 487
    :cond_1e
    :goto_9
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 488
    .line 489
    .line 490
    return v3

    .line 491
    :sswitch_data_0
    .sparse-switch
        -0x23d37357 -> :sswitch_3
        0x1170db27 -> :sswitch_2
        0x5079c224 -> :sswitch_1
        0x787863f5 -> :sswitch_0
    .end sparse-switch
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

.method public onTaskRemoved(Landroid/content/Intent;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->activeTokens:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/AbstractCollection;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/alqursan/mkcards/MkCardsOperationService;->requiredForegroundTokens:Ljava/util/LinkedHashSet;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/AbstractCollection;->clear()V

    .line 9
    .line 10
    .line 11
    sget-object v0, Lcom/alqursan/mkcards/MkCardsOperationService;->Companion:Lr0/u;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    invoke-static {}, Lcom/alqursan/mkcards/MkCardsOperationService;->access$getPendingTokens$cp()Ljava/util/LinkedHashSet;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v1}, Ljava/util/AbstractCollection;->clear()V

    .line 19
    .line 20
    .line 21
    invoke-static {}, Lcom/alqursan/mkcards/MkCardsOperationService;->access$getRequiredCallbacks$cp()Ljava/util/Map;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-static {v1}, LL0/i;->h0(Ljava/lang/Iterable;)Ljava/util/List;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-static {}, Lcom/alqursan/mkcards/MkCardsOperationService;->access$getRequiredCallbacks$cp()Ljava/util/Map;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {v2}, Ljava/util/Map;->clear()V

    .line 38
    .line 39
    .line 40
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-eqz v2, :cond_0

    .line 49
    .line 50
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    check-cast v2, LV0/l;

    .line 55
    .line 56
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 57
    .line 58
    invoke-interface {v2, v3}, LV0/l;->c(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :catchall_0
    move-exception p1

    .line 63
    goto :goto_1

    .line 64
    :cond_0
    monitor-exit v0

    .line 65
    invoke-direct {p0}, Lcom/alqursan/mkcards/MkCardsOperationService;->stopWhenIdle()V

    .line 66
    .line 67
    .line 68
    invoke-super {p0, p1}, Landroid/app/Service;->onTaskRemoved(Landroid/content/Intent;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 73
    throw p1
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

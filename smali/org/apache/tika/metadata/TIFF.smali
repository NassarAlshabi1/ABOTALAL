.class public interface abstract Lorg/apache/tika/metadata/TIFF;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final BITS_PER_SAMPLE:Lorg/apache/tika/metadata/Property;

.field public static final EQUIPMENT_MAKE:Lorg/apache/tika/metadata/Property;

.field public static final EQUIPMENT_MODEL:Lorg/apache/tika/metadata/Property;

.field public static final EXIF_PAGE_COUNT:Lorg/apache/tika/metadata/Property;

.field public static final EXPOSURE_TIME:Lorg/apache/tika/metadata/Property;

.field public static final FLASH_FIRED:Lorg/apache/tika/metadata/Property;

.field public static final FOCAL_LENGTH:Lorg/apache/tika/metadata/Property;

.field public static final F_NUMBER:Lorg/apache/tika/metadata/Property;

.field public static final IMAGE_LENGTH:Lorg/apache/tika/metadata/Property;

.field public static final IMAGE_WIDTH:Lorg/apache/tika/metadata/Property;

.field public static final ISO_SPEED_RATINGS:Lorg/apache/tika/metadata/Property;

.field public static final ORIENTATION:Lorg/apache/tika/metadata/Property;

.field public static final ORIGINAL_DATE:Lorg/apache/tika/metadata/Property;

.field public static final RESOLUTION_HORIZONTAL:Lorg/apache/tika/metadata/Property;

.field public static final RESOLUTION_UNIT:Lorg/apache/tika/metadata/Property;

.field public static final RESOLUTION_VERTICAL:Lorg/apache/tika/metadata/Property;

.field public static final SAMPLES_PER_PIXEL:Lorg/apache/tika/metadata/Property;

.field public static final SOFTWARE:Lorg/apache/tika/metadata/Property;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "tiff:BitsPerSample"

    .line 2
    .line 3
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalIntegerSequence(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->BITS_PER_SAMPLE:Lorg/apache/tika/metadata/Property;

    .line 8
    .line 9
    const-string v0, "tiff:ImageLength"

    .line 10
    .line 11
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalInteger(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->IMAGE_LENGTH:Lorg/apache/tika/metadata/Property;

    .line 16
    .line 17
    const-string v0, "tiff:ImageWidth"

    .line 18
    .line 19
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalInteger(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->IMAGE_WIDTH:Lorg/apache/tika/metadata/Property;

    .line 24
    .line 25
    const-string v0, "tiff:SamplesPerPixel"

    .line 26
    .line 27
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalInteger(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->SAMPLES_PER_PIXEL:Lorg/apache/tika/metadata/Property;

    .line 32
    .line 33
    const-string v0, "exif:Flash"

    .line 34
    .line 35
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalBoolean(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->FLASH_FIRED:Lorg/apache/tika/metadata/Property;

    .line 40
    .line 41
    const-string v0, "exif:ExposureTime"

    .line 42
    .line 43
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalRational(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->EXPOSURE_TIME:Lorg/apache/tika/metadata/Property;

    .line 48
    .line 49
    const-string v0, "exif:FNumber"

    .line 50
    .line 51
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalRational(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->F_NUMBER:Lorg/apache/tika/metadata/Property;

    .line 56
    .line 57
    const-string v0, "exif:FocalLength"

    .line 58
    .line 59
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalRational(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->FOCAL_LENGTH:Lorg/apache/tika/metadata/Property;

    .line 64
    .line 65
    const-string v0, "exif:IsoSpeedRatings"

    .line 66
    .line 67
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalIntegerSequence(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->ISO_SPEED_RATINGS:Lorg/apache/tika/metadata/Property;

    .line 72
    .line 73
    const-string v0, "tiff:Make"

    .line 74
    .line 75
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalText(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->EQUIPMENT_MAKE:Lorg/apache/tika/metadata/Property;

    .line 80
    .line 81
    const-string v0, "tiff:Model"

    .line 82
    .line 83
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalText(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->EQUIPMENT_MODEL:Lorg/apache/tika/metadata/Property;

    .line 88
    .line 89
    const-string v0, "tiff:Software"

    .line 90
    .line 91
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalText(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->SOFTWARE:Lorg/apache/tika/metadata/Property;

    .line 96
    .line 97
    const-string v7, "7"

    .line 98
    .line 99
    const-string v8, "8"

    .line 100
    .line 101
    const-string v1, "1"

    .line 102
    .line 103
    const-string v2, "2"

    .line 104
    .line 105
    const-string v3, "3"

    .line 106
    .line 107
    const-string v4, "4"

    .line 108
    .line 109
    const-string v5, "5"

    .line 110
    .line 111
    const-string v6, "6"

    .line 112
    .line 113
    filled-new-array/range {v1 .. v8}, [Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    const-string v1, "tiff:Orientation"

    .line 118
    .line 119
    invoke-static {v1, v0}, Lorg/apache/tika/metadata/Property;->internalClosedChoise(Ljava/lang/String;[Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->ORIENTATION:Lorg/apache/tika/metadata/Property;

    .line 124
    .line 125
    const-string v0, "tiff:XResolution"

    .line 126
    .line 127
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalRational(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->RESOLUTION_HORIZONTAL:Lorg/apache/tika/metadata/Property;

    .line 132
    .line 133
    const-string v0, "tiff:YResolution"

    .line 134
    .line 135
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalRational(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->RESOLUTION_VERTICAL:Lorg/apache/tika/metadata/Property;

    .line 140
    .line 141
    const-string v0, "Inch"

    .line 142
    .line 143
    const-string v1, "cm"

    .line 144
    .line 145
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    const-string v1, "tiff:ResolutionUnit"

    .line 150
    .line 151
    invoke-static {v1, v0}, Lorg/apache/tika/metadata/Property;->internalClosedChoise(Ljava/lang/String;[Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->RESOLUTION_UNIT:Lorg/apache/tika/metadata/Property;

    .line 156
    .line 157
    const-string v0, "exif:DateTimeOriginal"

    .line 158
    .line 159
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->internalDate(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->ORIGINAL_DATE:Lorg/apache/tika/metadata/Property;

    .line 164
    .line 165
    const-string v0, "exif:PageCount"

    .line 166
    .line 167
    invoke-static {v0}, Lorg/apache/tika/metadata/Property;->externalInteger(Ljava/lang/String;)Lorg/apache/tika/metadata/Property;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    sput-object v0, Lorg/apache/tika/metadata/TIFF;->EXIF_PAGE_COUNT:Lorg/apache/tika/metadata/Property;

    .line 172
    .line 173
    return-void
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

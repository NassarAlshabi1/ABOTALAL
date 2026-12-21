.class final Lbe/stef/rar/util/Blake2sp$Blake2s;
.super Ljava/lang/Object;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbe/stef/rar/util/Blake2sp;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Blake2s"
.end annotation


# instance fields
.field final buf:[B

.field buflen:I

.field final h:[I

.field lastNode:Z

.field final t:[J


# direct methods
.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/16 v0, 0x8

    .line 2
    new-array v0, v0, [I

    iput-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->h:[I

    const/4 v0, 0x2

    .line 3
    new-array v0, v0, [J

    iput-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->t:[J

    const/16 v0, 0x40

    .line 4
    new-array v0, v0, [B

    iput-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 6
    iput-boolean v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->lastNode:Z

    return-void
.end method

.method public synthetic constructor <init>(Lbe/stef/rar/util/Blake2sp$1;)V
    .locals 0

    .line 7
    invoke-direct {p0}, Lbe/stef/rar/util/Blake2sp$Blake2s;-><init>()V

    return-void
.end method


# virtual methods
.method public finalize([BI)V
    .locals 5

    .line 1
    iget v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 2
    .line 3
    int-to-long v0, v0

    .line 4
    invoke-virtual {p0, v0, v1}, Lbe/stef/rar/util/Blake2sp$Blake2s;->incrementCounter(J)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    .line 8
    .line 9
    iget v1, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 10
    .line 11
    const/16 v2, 0x40

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-static {v0, v1, v2, v3}, Ljava/util/Arrays;->fill([BIIB)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    invoke-static {p0, v0, v3, v1}, Lbe/stef/rar/util/Blake2sp;->access$000(Lbe/stef/rar/util/Blake2sp$Blake2s;[BIZ)V

    .line 21
    .line 22
    .line 23
    :goto_0
    const/16 v0, 0x8

    .line 24
    .line 25
    if-ge v3, v0, :cond_0

    .line 26
    .line 27
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->h:[I

    .line 28
    .line 29
    aget v0, v0, v3

    .line 30
    .line 31
    mul-int/lit8 v1, v3, 0x4

    .line 32
    .line 33
    add-int/2addr v1, p2

    .line 34
    int-to-byte v2, v0

    .line 35
    aput-byte v2, p1, v1

    .line 36
    .line 37
    add-int/lit8 v2, v1, 0x1

    .line 38
    .line 39
    ushr-int/lit8 v4, v0, 0x8

    .line 40
    .line 41
    int-to-byte v4, v4

    .line 42
    aput-byte v4, p1, v2

    .line 43
    .line 44
    add-int/lit8 v2, v1, 0x2

    .line 45
    .line 46
    ushr-int/lit8 v4, v0, 0x10

    .line 47
    .line 48
    int-to-byte v4, v4

    .line 49
    aput-byte v4, p1, v2

    .line 50
    .line 51
    add-int/lit8 v1, v1, 0x3

    .line 52
    .line 53
    ushr-int/lit8 v0, v0, 0x18

    .line 54
    .line 55
    int-to-byte v0, v0

    .line 56
    aput-byte v0, p1, v1

    .line 57
    .line 58
    add-int/lit8 v3, v3, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    return-void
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

.method public incrementCounter(J)V
    .locals 5

    .line 1
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->t:[J

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-wide v2, v0, v1

    .line 5
    .line 6
    add-long/2addr v2, p1

    .line 7
    aput-wide v2, v0, v1

    .line 8
    .line 9
    cmp-long p1, v2, p1

    .line 10
    .line 11
    if-gez p1, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    aget-wide v1, v0, p1

    .line 15
    .line 16
    const-wide/16 v3, 0x1

    .line 17
    .line 18
    add-long/2addr v1, v3

    .line 19
    aput-wide v1, v0, p1

    .line 20
    .line 21
    :cond_0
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

.method public update([BII)V
    .locals 5

    .line 1
    if-gtz p3, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    iget v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 5
    .line 6
    rsub-int/lit8 v1, v0, 0x40

    .line 7
    .line 8
    if-le p3, v1, :cond_1

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    iput v2, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 12
    .line 13
    iget-object v3, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    .line 14
    .line 15
    invoke-static {p1, p2, v3, v0, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 16
    .line 17
    .line 18
    const-wide/16 v3, 0x40

    .line 19
    .line 20
    invoke-virtual {p0, v3, v4}, Lbe/stef/rar/util/Blake2sp$Blake2s;->incrementCounter(J)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    .line 24
    .line 25
    invoke-static {p0, v0, v2, v2}, Lbe/stef/rar/util/Blake2sp;->access$000(Lbe/stef/rar/util/Blake2sp$Blake2s;[BIZ)V

    .line 26
    .line 27
    .line 28
    add-int/2addr p2, v1

    .line 29
    sub-int/2addr p3, v1

    .line 30
    :goto_0
    const/16 v0, 0x40

    .line 31
    .line 32
    if-le p3, v0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0, v3, v4}, Lbe/stef/rar/util/Blake2sp$Blake2s;->incrementCounter(J)V

    .line 35
    .line 36
    .line 37
    invoke-static {p0, p1, p2, v2}, Lbe/stef/rar/util/Blake2sp;->access$000(Lbe/stef/rar/util/Blake2sp$Blake2s;[BIZ)V

    .line 38
    .line 39
    .line 40
    add-int/lit8 p2, p2, 0x40

    .line 41
    .line 42
    add-int/lit8 p3, p3, -0x40

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    iget-object v0, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buf:[B

    .line 46
    .line 47
    iget v1, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 48
    .line 49
    invoke-static {p1, p2, v0, v1, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 50
    .line 51
    .line 52
    iget p1, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 53
    .line 54
    add-int/2addr p1, p3

    .line 55
    iput p1, p0, Lbe/stef/rar/util/Blake2sp$Blake2s;->buflen:I

    .line 56
    .line 57
    return-void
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

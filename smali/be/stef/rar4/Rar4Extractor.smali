.class public Lbe/stef/rar4/Rar4Extractor;
.super Ljava/lang/Object;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbe/stef/rar4/Rar4Extractor$LogicalFile;
    }
.end annotation


# static fields
.field public static maxCompressionRatio:J = 0x3e8L

.field public static pathBuilder:Lbe/stef/rar/util/SafePathBuilder; = null

.field private static final registry:Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;

.field public static showProgress:Z = true


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;

    .line 2
    .line 3
    invoke-direct {v0}, Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lbe/stef/rar4/Rar4Extractor;->registry:Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;

    .line 7
    .line 8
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

.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static buildLogicalFiles(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;
    .locals 12
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/io/File;",
            ">;",
            "Ljava/lang/String;",
            ")",
            "Ljava/util/List<",
            "Lbe/stef/rar4/Rar4Extractor$LogicalFile;",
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
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const/4 v1, 0x0

    .line 11
    move-object v2, v1

    .line 12
    :cond_0
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    if-eqz v3, :cond_3

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    move-object v5, v3

    .line 23
    check-cast v5, Ljava/io/File;

    .line 24
    .line 25
    new-instance v3, Lbe/stef/rar4/Rar4HeaderParser;

    .line 26
    .line 27
    invoke-direct {v3}, Lbe/stef/rar4/Rar4HeaderParser;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v3, v5, p1}, Lbe/stef/rar4/Rar4HeaderParser;->parse(Ljava/io/File;Ljava/lang/String;)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-nez v4, :cond_1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    invoke-virtual {v3}, Lbe/stef/rar4/Rar4HeaderParser;->getFileBlocks()Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-eqz v4, :cond_0

    .line 50
    .line 51
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    move-object v10, v4

    .line 56
    check-cast v10, Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 57
    .line 58
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isContinuedFromPrev()Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-eqz v4, :cond_2

    .line 63
    .line 64
    if-eqz v2, :cond_2

    .line 65
    .line 66
    iget-object v11, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->segments:Ljava/util/List;

    .line 67
    .line 68
    new-instance v4, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;

    .line 69
    .line 70
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4Block;->getDataStart()J

    .line 71
    .line 72
    .line 73
    move-result-wide v6

    .line 74
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 75
    .line 76
    .line 77
    move-result-wide v8

    .line 78
    invoke-direct/range {v4 .. v9}, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;-><init>(Ljava/io/File;JJ)V

    .line 79
    .line 80
    .line 81
    invoke-interface {v11, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getCrc32()J

    .line 85
    .line 86
    .line 87
    move-result-wide v6

    .line 88
    iput-wide v6, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->crc:J

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_2
    new-instance v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;

    .line 92
    .line 93
    invoke-direct {v2, v1}, Lbe/stef/rar4/Rar4Extractor$LogicalFile;-><init>(Lbe/stef/rar4/Rar4Extractor$1;)V

    .line 94
    .line 95
    .line 96
    iput-object v10, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->head:Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 97
    .line 98
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getUnpackedSize()J

    .line 99
    .line 100
    .line 101
    move-result-wide v6

    .line 102
    iput-wide v6, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->unpackedSize:J

    .line 103
    .line 104
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getCrc32()J

    .line 105
    .line 106
    .line 107
    move-result-wide v6

    .line 108
    iput-wide v6, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->crc:J

    .line 109
    .line 110
    iget-object v11, v2, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->segments:Ljava/util/List;

    .line 111
    .line 112
    new-instance v4, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;

    .line 113
    .line 114
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4Block;->getDataStart()J

    .line 115
    .line 116
    .line 117
    move-result-wide v6

    .line 118
    invoke-virtual {v10}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 119
    .line 120
    .line 121
    move-result-wide v8

    .line 122
    invoke-direct/range {v4 .. v9}, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;-><init>(Ljava/io/File;JJ)V

    .line 123
    .line 124
    .line 125
    invoke-interface {v11, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_3
    return-object v0
    .line 133
    .line 134
    .line 135
.end method

.method private static createDirectory(Lbe/stef/rar4/blocks/Rar4FileBlock;Ljava/io/File;)V
    .locals 2

    .line 1
    :try_start_0
    invoke-virtual {p0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isDirectory()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Ljava/io/File;

    .line 8
    .line 9
    new-instance v0, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 12
    .line 13
    .line 14
    sget-object v1, Lbe/stef/rar4/Rar4Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 15
    .line 16
    invoke-virtual {v1}, Lbe/stef/rar/util/SafePathBuilder;->getBaseDir()Ljava/io/File;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    sget-object v1, Ljava/io/File;->separator:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-direct {p1, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-eqz p1, :cond_0

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    sget-object p1, Lbe/stef/rar4/Rar4Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 50
    .line 51
    invoke-virtual {p0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {p1, v0}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    if-eqz p1, :cond_1

    .line 60
    .line 61
    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_1

    .line 66
    .line 67
    invoke-virtual {p1}, Ljava/io/File;->mkdirs()Z
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 68
    .line 69
    .line 70
    :cond_1
    :goto_0
    return-void

    .line 71
    :catch_0
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 72
    .line 73
    new-instance v0, Ljava/lang/StringBuilder;

    .line 74
    .line 75
    const-string v1, "Failed to create directory: "

    .line 76
    .line 77
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    return-void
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

.method private static discoverVolumes(Ljava/io/File;)Ljava/util/List;
    .locals 12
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
    new-instance v6, Ljava/io/File;

    .line 62
    .line 63
    new-instance v7, Ljava/lang/StringBuilder;

    .line 64
    .line 65
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string v8, "%0"

    .line 72
    .line 73
    const-string v9, "d"

    .line 74
    .line 75
    invoke-static {v5, v8, v9}, LC1/b;->e(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    new-array v10, v2, [Ljava/lang/Object;

    .line 84
    .line 85
    const/4 v11, 0x0

    .line 86
    aput-object v9, v10, v11

    .line 87
    .line 88
    invoke-static {v8, v10}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v8

    .line 92
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    invoke-direct {v6, p0, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 106
    .line 107
    .line 108
    move-result v7

    .line 109
    if-nez v7, :cond_1

    .line 110
    .line 111
    return-object v0

    .line 112
    :cond_1
    invoke-virtual {v0, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    add-int/lit8 v4, v4, 0x1

    .line 116
    .line 117
    goto :goto_0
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

.method public static extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;
    .locals 1

    const/4 v0, 0x0

    .line 1
    invoke-static {p0, p1, p2, v0}, Lbe/stef/rar4/Rar4Extractor;->extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;

    move-result-object p0

    return-object p0
.end method

.method public static declared-synchronized extract(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lbe/stef/rar/ExtractionResult;
    .locals 8

    const-string v0, "Failed to parse RAR4 archive: "

    const-string v1, "Archive ["

    const-class v2, Lbe/stef/rar4/Rar4Extractor;

    monitor-enter v2

    .line 2
    :try_start_0
    new-instance v3, Lbe/stef/rar/ExtractionResult;

    invoke-direct {v3}, Lbe/stef/rar/ExtractionResult;-><init>()V

    .line 3
    iput-object p0, v3, Lbe/stef/rar/ExtractionResult;->archiveName:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    :try_start_1
    new-instance v4, Ljava/io/File;

    invoke-direct {v4, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 5
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    move-result v5

    if-nez v5, :cond_0

    .line 6
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p2, "] not found!"

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    monitor-exit v2

    return-object v3

    :catchall_0
    move-exception p0

    goto/16 :goto_7

    :catch_0
    move-exception p0

    goto/16 :goto_5

    .line 8
    :cond_0
    :try_start_2
    new-instance v1, Ljava/io/File;

    invoke-direct {v1, p1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 9
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result p1

    if-nez p1, :cond_1

    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    .line 10
    :cond_1
    new-instance p1, Lbe/stef/rar/util/SafePathBuilder;

    invoke-direct {p1, v1}, Lbe/stef/rar/util/SafePathBuilder;-><init>(Ljava/io/File;)V

    sput-object p1, Lbe/stef/rar4/Rar4Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 11
    new-instance p1, Lbe/stef/rar4/Rar4HeaderParser;

    invoke-direct {p1}, Lbe/stef/rar4/Rar4HeaderParser;-><init>()V

    .line 12
    invoke-virtual {p1, v4, p2}, Lbe/stef/rar4/Rar4HeaderParser;->parse(Ljava/io/File;Ljava/lang/String;)Z

    move-result v5

    if-nez v5, :cond_2

    .line 13
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 14
    monitor-exit v2

    return-object v3

    .line 15
    :cond_2
    :try_start_3
    invoke-virtual {p1}, Lbe/stef/rar4/Rar4HeaderParser;->isVolume()Z

    move-result p0

    if-eqz p0, :cond_3

    .line 16
    invoke-static {v4, v1, p2, p3, v3}, Lbe/stef/rar4/Rar4Extractor;->extractMultiVolume(Ljava/io/File;Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;)Lbe/stef/rar/ExtractionResult;

    move-result-object p0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    monitor-exit v2

    return-object p0

    .line 17
    :cond_3
    :try_start_4
    invoke-virtual {p1}, Lbe/stef/rar4/Rar4HeaderParser;->isSolid()Z

    .line 18
    invoke-virtual {p1}, Lbe/stef/rar4/Rar4HeaderParser;->getFileBlocks()Ljava/util/List;

    move-result-object p0

    .line 19
    invoke-interface {p0}, Ljava/util/List;->size()I

    move-result p1

    iput p1, v3, Lbe/stef/rar/ExtractionResult;->totalFiles:I

    .line 20
    new-instance p1, Ljava/io/RandomAccessFile;

    const-string v0, "r"

    invoke-direct {p1, v4, v0}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 21
    :try_start_5
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_4
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbe/stef/rar4/blocks/Rar4FileBlock;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    if-eqz p3, :cond_5

    .line 22
    :try_start_6
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {p3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_4

    goto :goto_1

    :catchall_1
    move-exception p0

    goto :goto_3

    :catch_1
    move-exception v4

    goto :goto_2

    .line 23
    :cond_5
    :goto_1
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isDirectory()Z

    move-result v4

    if-eqz v4, :cond_6

    .line 24
    invoke-static {v0, v1}, Lbe/stef/rar4/Rar4Extractor;->createDirectory(Lbe/stef/rar4/blocks/Rar4FileBlock;Ljava/io/File;)V

    .line 25
    iget v4, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    add-int/lit8 v4, v4, 0x1

    iput v4, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    goto :goto_0

    .line 26
    :cond_6
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    move-result-wide v4

    const-wide/16 v6, 0x0

    cmp-long v4, v4, v6

    if-nez v4, :cond_7

    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getUnpackedSize()J

    move-result-wide v4

    cmp-long v4, v4, v6

    if-nez v4, :cond_7

    goto :goto_0

    .line 27
    :cond_7
    invoke-static {p1, v0, v1, p2}, Lbe/stef/rar4/Rar4Extractor;->extractFile(Ljava/io/RandomAccessFile;Lbe/stef/rar4/blocks/Rar4FileBlock;Ljava/io/File;Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_8

    .line 28
    iget v4, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    add-int/lit8 v4, v4, 0x1

    iput v4, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    goto :goto_0

    .line 29
    :cond_8
    iget-object v4, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    new-instance v5, Lbe/stef/rar/ExtractionError;

    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v6

    const-string v7, "Extraction failed"

    invoke-direct {v5, v6, v7}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    goto :goto_0

    .line 30
    :goto_2
    :try_start_7
    iget-object v5, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    new-instance v6, Lbe/stef/rar/ExtractionError;

    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v4}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object v4

    invoke-direct {v6, v0, v4}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    goto :goto_0

    .line 31
    :cond_9
    :try_start_8
    invoke-virtual {p1}, Ljava/io/RandomAccessFile;->close()V
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    goto :goto_6

    .line 32
    :goto_3
    :try_start_9
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    :catchall_2
    move-exception p2

    .line 33
    :try_start_a
    invoke-virtual {p1}, Ljava/io/RandomAccessFile;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    goto :goto_4

    :catchall_3
    move-exception p1

    :try_start_b
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_4
    throw p2
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_0
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 34
    :goto_5
    :try_start_c
    sget-object p1, Ljava/lang/System;->err:Ljava/io/PrintStream;

    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "Extraction error: "

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_0

    .line 35
    :goto_6
    monitor-exit v2

    return-object v3

    :goto_7
    :try_start_d
    monitor-exit v2
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    throw p0
.end method

.method private static extractFile(Ljava/io/RandomAccessFile;Lbe/stef/rar4/blocks/Rar4FileBlock;Ljava/io/File;Ljava/lang/String;)Z
    .locals 12

    .line 1
    const-string p2, " : "

    .line 2
    .line 3
    const-string v0, "Decompress error for "

    .line 4
    .line 5
    const-string v1, "Password required for: "

    .line 6
    .line 7
    const-string v2, "Decryption init failed for "

    .line 8
    .line 9
    const-string v3, "Encrypted file without salt: "

    .line 10
    .line 11
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getCompressionMethod()I

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getRequiredVersion()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 20
    .line 21
    .line 22
    move-result-wide v6

    .line 23
    const-wide/16 v8, 0x0

    .line 24
    .line 25
    cmp-long v6, v6, v8

    .line 26
    .line 27
    const/4 v7, 0x0

    .line 28
    if-lez v6, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getUnpackedSize()J

    .line 31
    .line 32
    .line 33
    move-result-wide v10

    .line 34
    cmp-long v6, v10, v8

    .line 35
    .line 36
    if-lez v6, :cond_0

    .line 37
    .line 38
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getUnpackedSize()J

    .line 39
    .line 40
    .line 41
    move-result-wide v8

    .line 42
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 43
    .line 44
    .line 45
    move-result-wide v10

    .line 46
    div-long/2addr v8, v10

    .line 47
    sget-wide v10, Lbe/stef/rar4/Rar4Extractor;->maxCompressionRatio:J

    .line 48
    .line 49
    cmp-long v6, v8, v10

    .line 50
    .line 51
    if-lez v6, :cond_0

    .line 52
    .line 53
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 54
    .line 55
    new-instance p2, Ljava/lang/StringBuilder;

    .line 56
    .line 57
    const-string p3, "Suspicious compression ratio for: "

    .line 58
    .line 59
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    return v7

    .line 77
    :cond_0
    sget-object v6, Lbe/stef/rar4/Rar4Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 78
    .line 79
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    invoke-virtual {v6, v8}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    if-nez v6, :cond_1

    .line 88
    .line 89
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 90
    .line 91
    new-instance p2, Ljava/lang/StringBuilder;

    .line 92
    .line 93
    const-string p3, "Unsafe path rejected: "

    .line 94
    .line 95
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    return v7

    .line 113
    :cond_1
    invoke-virtual {v6}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 114
    .line 115
    .line 116
    move-result-object v8

    .line 117
    if-eqz v8, :cond_2

    .line 118
    .line 119
    invoke-virtual {v6}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    invoke-virtual {v8}, Ljava/io/File;->mkdirs()Z

    .line 124
    .line 125
    .line 126
    :cond_2
    :try_start_0
    sget-object v8, Lbe/stef/rar4/Rar4Extractor;->registry:Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;

    .line 127
    .line 128
    invoke-virtual {v8, v4, v5}, Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;->resolve(II)Lbe/stef/rar4/decompress/Rar4Decompressor;

    .line 129
    .line 130
    .line 131
    move-result-object v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_3

    .line 132
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isSolid()Z

    .line 133
    .line 134
    .line 135
    move-result v5

    .line 136
    invoke-interface {v4, v5}, Lbe/stef/rar4/decompress/Rar4Decompressor;->resetState(Z)V

    .line 137
    .line 138
    .line 139
    new-instance v5, Ljava/util/zip/CRC32;

    .line 140
    .line 141
    invoke-direct {v5}, Ljava/util/zip/CRC32;-><init>()V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4Block;->getDataStart()J

    .line 145
    .line 146
    .line 147
    move-result-wide v8

    .line 148
    invoke-virtual {p0, v8, v9}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 149
    .line 150
    .line 151
    const/4 v8, 0x0

    .line 152
    :try_start_1
    new-instance v9, Ljava/io/BufferedOutputStream;

    .line 153
    .line 154
    new-instance v10, Ljava/io/FileOutputStream;

    .line 155
    .line 156
    invoke-direct {v10, v6}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 157
    .line 158
    .line 159
    invoke-direct {v9, v10}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 160
    .line 161
    .line 162
    :try_start_2
    new-instance v6, Lbe/stef/rar/util/BoundedInputStream;

    .line 163
    .line 164
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 165
    .line 166
    .line 167
    move-result-wide v10

    .line 168
    invoke-direct {v6, p0, v10, v11}, Lbe/stef/rar/util/BoundedInputStream;-><init>(Ljava/io/RandomAccessFile;J)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isEncrypted()Z

    .line 172
    .line 173
    .line 174
    move-result v10

    .line 175
    if-eqz v10, :cond_6

    .line 176
    .line 177
    if-eqz p3, :cond_5

    .line 178
    .line 179
    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    .line 180
    .line 181
    .line 182
    move-result v10

    .line 183
    if-eqz v10, :cond_3

    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_3
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getSalt()[B

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    if-nez v1, :cond_4

    .line 191
    .line 192
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 193
    .line 194
    new-instance p2, Ljava/lang/StringBuilder;

    .line 195
    .line 196
    invoke-direct {p2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 211
    .line 212
    .line 213
    :goto_0
    :try_start_3
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 214
    .line 215
    .line 216
    return v7

    .line 217
    :catch_0
    move-exception p0

    .line 218
    goto/16 :goto_6

    .line 219
    .line 220
    :catchall_0
    move-exception p0

    .line 221
    goto/16 :goto_4

    .line 222
    .line 223
    :cond_4
    :try_start_4
    invoke-static {p3, v1}, Lbe/stef/rar4/crypto/Rar4Crypto;->buildDecipher(Ljava/lang/String;[B)Ljavax/crypto/Cipher;

    .line 224
    .line 225
    .line 226
    move-result-object p3

    .line 227
    new-instance v1, Lbe/stef/rar4/crypto/Rar4DecryptInputStream;

    .line 228
    .line 229
    invoke-direct {v1, v6, p3}, Lbe/stef/rar4/crypto/Rar4DecryptInputStream;-><init>(Ljava/io/InputStream;Ljavax/crypto/Cipher;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 230
    .line 231
    .line 232
    move-object v6, v1

    .line 233
    goto :goto_2

    .line 234
    :catch_1
    move-exception p0

    .line 235
    :try_start_5
    sget-object p2, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 236
    .line 237
    new-instance p3, Ljava/lang/StringBuilder;

    .line 238
    .line 239
    invoke-direct {p3, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 247
    .line 248
    .line 249
    const-string p1, ": "

    .line 250
    .line 251
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 259
    .line 260
    .line 261
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    invoke-virtual {p2, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 266
    .line 267
    .line 268
    :try_start_6
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 269
    .line 270
    .line 271
    return v7

    .line 272
    :cond_5
    :goto_1
    :try_start_7
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 273
    .line 274
    new-instance p2, Ljava/lang/StringBuilder;

    .line 275
    .line 276
    invoke-direct {p2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    goto :goto_0

    .line 294
    :cond_6
    :goto_2
    sget-boolean p3, Lbe/stef/rar4/Rar4Extractor;->showProgress:Z

    .line 295
    .line 296
    if-eqz p3, :cond_7

    .line 297
    .line 298
    new-instance p3, Lbe/stef/rar/util/ProgressOutputStream;

    .line 299
    .line 300
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getUnpackedSize()J

    .line 301
    .line 302
    .line 303
    move-result-wide v1

    .line 304
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v3

    .line 308
    invoke-direct {p3, v9, v1, v2, v3}, Lbe/stef/rar/util/ProgressOutputStream;-><init>(Ljava/io/OutputStream;JLjava/lang/String;)V

    .line 309
    .line 310
    .line 311
    goto :goto_3

    .line 312
    :cond_7
    move-object p3, v9

    .line 313
    :goto_3
    instance-of v1, p3, Lbe/stef/rar/util/ProgressOutputStream;

    .line 314
    .line 315
    if-eqz v1, :cond_8

    .line 316
    .line 317
    move-object v1, p3

    .line 318
    check-cast v1, Lbe/stef/rar/util/ProgressOutputStream;

    .line 319
    .line 320
    move-object v8, v1

    .line 321
    :cond_8
    new-instance v1, Lbe/stef/rar/util/CrcOutputStream;

    .line 322
    .line 323
    invoke-direct {v1, p3, v5}, Lbe/stef/rar/util/CrcOutputStream;-><init>(Ljava/io/OutputStream;Ljava/util/zip/CRC32;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 324
    .line 325
    .line 326
    :try_start_8
    invoke-interface {v4, v6, v1, p1}, Lbe/stef/rar4/decompress/Rar4Decompressor;->decompress(Ljava/io/InputStream;Ljava/io/OutputStream;Lbe/stef/rar4/blocks/Rar4FileBlock;)V
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 327
    .line 328
    .line 329
    :try_start_9
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4Block;->getDataStart()J

    .line 330
    .line 331
    .line 332
    move-result-wide p2

    .line 333
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getPackedSize()J

    .line 334
    .line 335
    .line 336
    move-result-wide v0

    .line 337
    add-long/2addr p2, v0

    .line 338
    invoke-virtual {p0, p2, p3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 339
    .line 340
    .line 341
    if-eqz v8, :cond_9

    .line 342
    .line 343
    invoke-virtual {v8}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 344
    .line 345
    .line 346
    :cond_9
    :try_start_a
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_0

    .line 347
    .line 348
    .line 349
    invoke-virtual {v5}, Ljava/util/zip/CRC32;->getValue()J

    .line 350
    .line 351
    .line 352
    move-result-wide p2

    .line 353
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getCrc32()J

    .line 354
    .line 355
    .line 356
    move-result-wide v0

    .line 357
    cmp-long p0, p2, v0

    .line 358
    .line 359
    const/4 v2, 0x1

    .line 360
    if-eqz p0, :cond_a

    .line 361
    .line 362
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 363
    .line 364
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 373
    .line 374
    .line 375
    move-result-object p2

    .line 376
    const/4 p3, 0x3

    .line 377
    new-array p3, p3, [Ljava/lang/Object;

    .line 378
    .line 379
    aput-object p1, p3, v7

    .line 380
    .line 381
    aput-object v0, p3, v2

    .line 382
    .line 383
    const/4 p1, 0x2

    .line 384
    aput-object p2, p3, p1

    .line 385
    .line 386
    const-string p1, "CRC32 mismatch for %s : expected %08X, got %08X%n"

    .line 387
    .line 388
    invoke-virtual {p0, p1, p3}, Ljava/io/PrintStream;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintStream;

    .line 389
    .line 390
    .line 391
    return v7

    .line 392
    :cond_a
    return v2

    .line 393
    :catch_2
    move-exception p0

    .line 394
    :try_start_b
    sget-object p3, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 395
    .line 396
    new-instance v1, Ljava/lang/StringBuilder;

    .line 397
    .line 398
    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object p1

    .line 405
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 406
    .line 407
    .line 408
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 409
    .line 410
    .line 411
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    invoke-virtual {p1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 416
    .line 417
    .line 418
    move-result-object p1

    .line 419
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 420
    .line 421
    .line 422
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 423
    .line 424
    .line 425
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 430
    .line 431
    .line 432
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    invoke-virtual {p3, p0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    if-eqz v8, :cond_b

    .line 440
    .line 441
    invoke-virtual {v8}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 442
    .line 443
    .line 444
    :cond_b
    :try_start_c
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_0

    .line 445
    .line 446
    .line 447
    return v7

    .line 448
    :goto_4
    :try_start_d
    throw p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 449
    :catchall_1
    move-exception p1

    .line 450
    :try_start_e
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 451
    .line 452
    .line 453
    goto :goto_5

    .line 454
    :catchall_2
    move-exception p2

    .line 455
    :try_start_f
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 456
    .line 457
    .line 458
    :goto_5
    throw p1
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_0

    .line 459
    :goto_6
    if-eqz v8, :cond_c

    .line 460
    .line 461
    invoke-virtual {v8}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V

    .line 462
    .line 463
    .line 464
    :cond_c
    throw p0

    .line 465
    :catch_3
    sget-object p0, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 466
    .line 467
    new-instance p2, Ljava/lang/StringBuilder;

    .line 468
    .line 469
    const-string p3, "Compression method 0x"

    .line 470
    .line 471
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 472
    .line 473
    .line 474
    invoke-static {v4}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object p3

    .line 478
    invoke-virtual {p3}, Ljava/lang/String;->toUpperCase()Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object p3

    .line 482
    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 483
    .line 484
    .line 485
    const-string p3, " not yet supported: "

    .line 486
    .line 487
    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 488
    .line 489
    .line 490
    invoke-virtual {p1}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object p1

    .line 494
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 495
    .line 496
    .line 497
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 498
    .line 499
    .line 500
    move-result-object p1

    .line 501
    invoke-virtual {p0, p1}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    return v7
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

.method private static extractMultiVolume(Ljava/io/File;Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Lbe/stef/rar/ExtractionResult;)Lbe/stef/rar/ExtractionResult;
    .locals 16

    .line 1
    move-object/from16 v1, p2

    .line 2
    .line 3
    move-object/from16 v2, p3

    .line 4
    .line 5
    move-object/from16 v3, p4

    .line 6
    .line 7
    invoke-static/range {p0 .. p0}, Lbe/stef/rar4/Rar4Extractor;->discoverVolumes(Ljava/io/File;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0, v1}, Lbe/stef/rar4/Rar4Extractor;->buildLogicalFiles(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    iput v4, v3, Lbe/stef/rar/ExtractionResult;->totalFiles:I

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_9

    .line 30
    .line 31
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    move-object v5, v0

    .line 36
    check-cast v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;

    .line 37
    .line 38
    :try_start_0
    iget-object v0, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->head:Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 39
    .line 40
    if-eqz v2, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    invoke-virtual {v2, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v6

    .line 50
    if-nez v6, :cond_0

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :catch_0
    move-exception v0

    .line 54
    move-object/from16 v6, p1

    .line 55
    .line 56
    goto/16 :goto_4

    .line 57
    .line 58
    :cond_0
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isDirectory()Z

    .line 59
    .line 60
    .line 61
    move-result v6
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 62
    const/4 v7, 0x1

    .line 63
    if-eqz v6, :cond_1

    .line 64
    .line 65
    move-object/from16 v6, p1

    .line 66
    .line 67
    :try_start_1
    invoke-static {v0, v6}, Lbe/stef/rar4/Rar4Extractor;->createDirectory(Lbe/stef/rar4/blocks/Rar4FileBlock;Ljava/io/File;)V

    .line 68
    .line 69
    .line 70
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 71
    .line 72
    add-int/2addr v0, v7

    .line 73
    iput v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :catch_1
    move-exception v0

    .line 77
    goto/16 :goto_4

    .line 78
    .line 79
    :cond_1
    move-object/from16 v6, p1

    .line 80
    .line 81
    iget-wide v8, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->unpackedSize:J

    .line 82
    .line 83
    const-wide/16 v10, 0x0

    .line 84
    .line 85
    cmp-long v8, v8, v10

    .line 86
    .line 87
    if-nez v8, :cond_2

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_2
    sget-object v8, Lbe/stef/rar4/Rar4Extractor;->pathBuilder:Lbe/stef/rar/util/SafePathBuilder;

    .line 91
    .line 92
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v9

    .line 96
    invoke-virtual {v8, v9}, Lbe/stef/rar/util/SafePathBuilder;->buildSafePath(Ljava/lang/String;)Ljava/io/File;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    if-nez v8, :cond_3

    .line 101
    .line 102
    iget-object v7, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 103
    .line 104
    new-instance v8, Lbe/stef/rar/ExtractionError;

    .line 105
    .line 106
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    const-string v9, "Unsafe path"

    .line 111
    .line 112
    invoke-direct {v8, v0, v9}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_3
    invoke-virtual {v8}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    if-eqz v9, :cond_4

    .line 124
    .line 125
    invoke-virtual {v8}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    invoke-virtual {v9}, Ljava/io/File;->mkdirs()Z

    .line 130
    .line 131
    .line 132
    :cond_4
    sget-object v9, Lbe/stef/rar4/Rar4Extractor;->registry:Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;

    .line 133
    .line 134
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getCompressionMethod()I

    .line 135
    .line 136
    .line 137
    move-result v10

    .line 138
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getRequiredVersion()I

    .line 139
    .line 140
    .line 141
    move-result v11

    .line 142
    invoke-virtual {v9, v10, v11}, Lbe/stef/rar4/decompress/Rar4DecompressorRegistry;->resolve(II)Lbe/stef/rar4/decompress/Rar4Decompressor;

    .line 143
    .line 144
    .line 145
    move-result-object v9

    .line 146
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isSolid()Z

    .line 147
    .line 148
    .line 149
    move-result v10

    .line 150
    invoke-interface {v9, v10}, Lbe/stef/rar4/decompress/Rar4Decompressor;->resetState(Z)V

    .line 151
    .line 152
    .line 153
    new-instance v10, Ljava/util/zip/CRC32;

    .line 154
    .line 155
    invoke-direct {v10}, Ljava/util/zip/CRC32;-><init>()V

    .line 156
    .line 157
    .line 158
    new-instance v11, Ljava/io/BufferedOutputStream;

    .line 159
    .line 160
    new-instance v12, Ljava/io/FileOutputStream;

    .line 161
    .line 162
    invoke-direct {v12, v8}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 163
    .line 164
    .line 165
    invoke-direct {v11, v12}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 166
    .line 167
    .line 168
    :try_start_2
    sget-boolean v8, Lbe/stef/rar4/Rar4Extractor;->showProgress:Z

    .line 169
    .line 170
    if-eqz v8, :cond_5

    .line 171
    .line 172
    new-instance v8, Lbe/stef/rar/util/ProgressOutputStream;

    .line 173
    .line 174
    iget-wide v12, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->unpackedSize:J

    .line 175
    .line 176
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v14

    .line 180
    invoke-direct {v8, v11, v12, v13, v14}, Lbe/stef/rar/util/ProgressOutputStream;-><init>(Ljava/io/OutputStream;JLjava/lang/String;)V

    .line 181
    .line 182
    .line 183
    goto :goto_1

    .line 184
    :catchall_0
    move-exception v0

    .line 185
    move-object v7, v0

    .line 186
    goto/16 :goto_2

    .line 187
    .line 188
    :cond_5
    move-object v8, v11

    .line 189
    :goto_1
    new-instance v12, Lbe/stef/rar/util/CrcOutputStream;

    .line 190
    .line 191
    invoke-direct {v12, v8, v10}, Lbe/stef/rar/util/CrcOutputStream;-><init>(Ljava/io/OutputStream;Ljava/util/zip/CRC32;)V

    .line 192
    .line 193
    .line 194
    new-instance v13, Lbe/stef/rar4/Rar4MultiVolumeInputStream;

    .line 195
    .line 196
    iget-object v14, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->segments:Ljava/util/List;

    .line 197
    .line 198
    invoke-direct {v13, v14}, Lbe/stef/rar4/Rar4MultiVolumeInputStream;-><init>(Ljava/util/List;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isEncrypted()Z

    .line 202
    .line 203
    .line 204
    move-result v14

    .line 205
    if-eqz v14, :cond_6

    .line 206
    .line 207
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getSalt()[B

    .line 208
    .line 209
    .line 210
    move-result-object v14

    .line 211
    invoke-static {v1, v14}, Lbe/stef/rar4/crypto/Rar4Crypto;->buildDecipher(Ljava/lang/String;[B)Ljavax/crypto/Cipher;

    .line 212
    .line 213
    .line 214
    move-result-object v14

    .line 215
    new-instance v15, Lbe/stef/rar4/crypto/Rar4DecryptInputStream;

    .line 216
    .line 217
    invoke-direct {v15, v13, v14}, Lbe/stef/rar4/crypto/Rar4DecryptInputStream;-><init>(Ljava/io/InputStream;Ljavax/crypto/Cipher;)V

    .line 218
    .line 219
    .line 220
    move-object v13, v15

    .line 221
    :cond_6
    invoke-interface {v9, v13, v12, v0}, Lbe/stef/rar4/decompress/Rar4Decompressor;->decompress(Ljava/io/InputStream;Ljava/io/OutputStream;Lbe/stef/rar4/blocks/Rar4FileBlock;)V

    .line 222
    .line 223
    .line 224
    instance-of v9, v8, Lbe/stef/rar/util/ProgressOutputStream;

    .line 225
    .line 226
    if-eqz v9, :cond_7

    .line 227
    .line 228
    check-cast v8, Lbe/stef/rar/util/ProgressOutputStream;

    .line 229
    .line 230
    invoke-virtual {v8}, Lbe/stef/rar/util/ProgressOutputStream;->finish()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 231
    .line 232
    .line 233
    :cond_7
    :try_start_3
    invoke-virtual {v11}, Ljava/io/OutputStream;->close()V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v10}, Ljava/util/zip/CRC32;->getValue()J

    .line 237
    .line 238
    .line 239
    move-result-wide v8

    .line 240
    iget-wide v11, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->crc:J

    .line 241
    .line 242
    const-wide v13, 0xffffffffL

    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    and-long/2addr v11, v13

    .line 248
    cmp-long v8, v8, v11

    .line 249
    .line 250
    if-eqz v8, :cond_8

    .line 251
    .line 252
    sget-object v8, Ljava/lang/System;->err:Ljava/io/PrintStream;

    .line 253
    .line 254
    const-string v9, "CRC32 mismatch for %s : expected %08X, got %08X%n"

    .line 255
    .line 256
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v11

    .line 260
    iget-wide v12, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->crc:J

    .line 261
    .line 262
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 263
    .line 264
    .line 265
    move-result-object v12

    .line 266
    invoke-virtual {v10}, Ljava/util/zip/CRC32;->getValue()J

    .line 267
    .line 268
    .line 269
    move-result-wide v13

    .line 270
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 271
    .line 272
    .line 273
    move-result-object v10

    .line 274
    const/4 v13, 0x3

    .line 275
    new-array v13, v13, [Ljava/lang/Object;

    .line 276
    .line 277
    const/4 v14, 0x0

    .line 278
    aput-object v11, v13, v14

    .line 279
    .line 280
    aput-object v12, v13, v7

    .line 281
    .line 282
    const/4 v7, 0x2

    .line 283
    aput-object v10, v13, v7

    .line 284
    .line 285
    invoke-virtual {v8, v9, v13}, Ljava/io/PrintStream;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintStream;

    .line 286
    .line 287
    .line 288
    iget-object v7, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 289
    .line 290
    new-instance v8, Lbe/stef/rar/ExtractionError;

    .line 291
    .line 292
    invoke-virtual {v0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    const-string v9, "CRC mismatch"

    .line 297
    .line 298
    invoke-direct {v8, v0, v9}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 302
    .line 303
    .line 304
    goto/16 :goto_0

    .line 305
    .line 306
    :cond_8
    iget v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I

    .line 307
    .line 308
    add-int/2addr v0, v7

    .line 309
    iput v0, v3, Lbe/stef/rar/ExtractionResult;->successCount:I
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 310
    .line 311
    goto/16 :goto_0

    .line 312
    .line 313
    :goto_2
    :try_start_4
    throw v7
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 314
    :catchall_1
    move-exception v0

    .line 315
    move-object v8, v0

    .line 316
    :try_start_5
    invoke-virtual {v11}, Ljava/io/OutputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 317
    .line 318
    .line 319
    goto :goto_3

    .line 320
    :catchall_2
    move-exception v0

    .line 321
    :try_start_6
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 322
    .line 323
    .line 324
    :goto_3
    throw v8
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1

    .line 325
    :goto_4
    iget-object v7, v3, Lbe/stef/rar/ExtractionResult;->errors:Ljava/util/List;

    .line 326
    .line 327
    new-instance v8, Lbe/stef/rar/ExtractionError;

    .line 328
    .line 329
    iget-object v5, v5, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->head:Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 330
    .line 331
    invoke-virtual {v5}, Lbe/stef/rar4/blocks/Rar4FileBlock;->getFileName()Ljava/lang/String;

    .line 332
    .line 333
    .line 334
    move-result-object v5

    .line 335
    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    invoke-direct {v8, v5, v0}, Lbe/stef/rar/ExtractionError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    goto/16 :goto_0

    .line 346
    .line 347
    :cond_9
    return-object v3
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

.method public static isEncrypted(Ljava/lang/String;)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    new-instance v1, Lbe/stef/rar4/Rar4HeaderParser;

    .line 3
    .line 4
    invoke-direct {v1}, Lbe/stef/rar4/Rar4HeaderParser;-><init>()V

    .line 5
    .line 6
    .line 7
    new-instance v2, Ljava/io/File;

    .line 8
    .line 9
    invoke-direct {v2, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1, v2}, Lbe/stef/rar4/Rar4HeaderParser;->parse(Ljava/io/File;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    return v0

    .line 19
    :cond_0
    invoke-virtual {v1}, Lbe/stef/rar4/Rar4HeaderParser;->hasEncryptedHeaders()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    const/4 v2, 0x1

    .line 24
    if-eqz p0, :cond_1

    .line 25
    .line 26
    return v2

    .line 27
    :cond_1
    invoke-virtual {v1}, Lbe/stef/rar4/Rar4HeaderParser;->getFileBlocks()Ljava/util/List;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_2

    .line 36
    .line 37
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lbe/stef/rar4/blocks/Rar4FileBlock;

    .line 42
    .line 43
    invoke-virtual {p0}, Lbe/stef/rar4/blocks/Rar4FileBlock;->isEncrypted()Z

    .line 44
    .line 45
    .line 46
    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 47
    if-eqz p0, :cond_2

    .line 48
    .line 49
    return v2

    .line 50
    :catch_0
    :cond_2
    return v0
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

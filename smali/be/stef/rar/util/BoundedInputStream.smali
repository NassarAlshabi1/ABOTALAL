.class public Lbe/stef/rar/util/BoundedInputStream;
.super Ljava/io/InputStream;
.source "SourceFile"


# instance fields
.field private final end:J

.field private final file:Ljava/io/RandomAccessFile;

.field private pos:J


# direct methods
.method public constructor <init>(Ljava/io/RandomAccessFile;J)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbe/stef/rar/util/BoundedInputStream;->file:Ljava/io/RandomAccessFile;

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/io/RandomAccessFile;->getFilePointer()J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    iput-wide v0, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    .line 11
    .line 12
    add-long/2addr v0, p2

    .line 13
    iput-wide v0, p0, Lbe/stef/rar/util/BoundedInputStream;->end:J

    .line 14
    .line 15
    return-void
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
.method public available()I
    .locals 4

    .line 1
    iget-wide v0, p0, Lbe/stef/rar/util/BoundedInputStream;->end:J

    .line 2
    .line 3
    iget-wide v2, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    .line 4
    .line 5
    sub-long/2addr v0, v2

    .line 6
    const-wide/16 v2, 0x0

    .line 7
    .line 8
    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 9
    .line 10
    .line 11
    move-result-wide v0

    .line 12
    long-to-int v0, v0

    .line 13
    return v0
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

.method public read()I
    .locals 5

    .line 1
    iget-wide v0, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    iget-wide v2, p0, Lbe/stef/rar/util/BoundedInputStream;->end:J

    cmp-long v2, v0, v2

    const/4 v3, -0x1

    if-ltz v2, :cond_0

    return v3

    .line 2
    :cond_0
    iget-object v2, p0, Lbe/stef/rar/util/BoundedInputStream;->file:Ljava/io/RandomAccessFile;

    invoke-virtual {v2, v0, v1}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 3
    iget-object v0, p0, Lbe/stef/rar/util/BoundedInputStream;->file:Ljava/io/RandomAccessFile;

    invoke-virtual {v0}, Ljava/io/RandomAccessFile;->read()I

    move-result v0

    if-eq v0, v3, :cond_1

    .line 4
    iget-wide v1, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    const-wide/16 v3, 0x1

    add-long/2addr v1, v3

    iput-wide v1, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    :cond_1
    return v0
.end method

.method public read([BII)I
    .locals 8

    .line 5
    iget-wide v0, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    iget-wide v2, p0, Lbe/stef/rar/util/BoundedInputStream;->end:J

    cmp-long v4, v0, v2

    const/4 v5, -0x1

    if-ltz v4, :cond_0

    return v5

    :cond_0
    sub-long/2addr v2, v0

    int-to-long v6, p3

    cmp-long v4, v6, v2

    if-lez v4, :cond_1

    long-to-int p3, v2

    .line 6
    :cond_1
    iget-object v2, p0, Lbe/stef/rar/util/BoundedInputStream;->file:Ljava/io/RandomAccessFile;

    invoke-virtual {v2, v0, v1}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 7
    iget-object v0, p0, Lbe/stef/rar/util/BoundedInputStream;->file:Ljava/io/RandomAccessFile;

    invoke-virtual {v0, p1, p2, p3}, Ljava/io/RandomAccessFile;->read([BII)I

    move-result p1

    if-eq p1, v5, :cond_2

    .line 8
    iget-wide p2, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    int-to-long v0, p1

    add-long/2addr p2, v0

    iput-wide p2, p0, Lbe/stef/rar/util/BoundedInputStream;->pos:J

    :cond_2
    return p1
.end method

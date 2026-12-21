.class public Lbe/stef/rar4/Rar4MultiVolumeInputStream;
.super Ljava/io/InputStream;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;
    }
.end annotation


# instance fields
.field private idx:I

.field private raf:Ljava/io/RandomAccessFile;

.field private remaining:J

.field private final segments:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;",
            ">;)V"
        }
    .end annotation

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->segments:Ljava/util/List;

    .line 5
    .line 6
    invoke-direct {p0}, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->openCurrent()V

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
.end method

.method private openCurrent()V
    .locals 4

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/io/RandomAccessFile;->close()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    .line 10
    .line 11
    :cond_0
    iget v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    .line 12
    .line 13
    iget-object v1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->segments:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-lt v0, v1, :cond_1

    .line 20
    .line 21
    return-void

    .line 22
    :cond_1
    iget-object v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->segments:Ljava/util/List;

    .line 23
    .line 24
    iget v1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    .line 25
    .line 26
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;

    .line 31
    .line 32
    new-instance v1, Ljava/io/RandomAccessFile;

    .line 33
    .line 34
    iget-object v2, v0, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;->volume:Ljava/io/File;

    .line 35
    .line 36
    const-string v3, "r"

    .line 37
    .line 38
    invoke-direct {v1, v2, v3}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iput-object v1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    .line 42
    .line 43
    iget-wide v2, v0, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;->dataStart:J

    .line 44
    .line 45
    invoke-virtual {v1, v2, v3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 46
    .line 47
    .line 48
    iget-wide v0, v0, Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;->size:J

    .line 49
    .line 50
    iput-wide v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->remaining:J

    .line 51
    .line 52
    return-void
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
.method public close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/io/RandomAccessFile;->close()V

    .line 6
    .line 7
    .line 8
    :cond_0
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

.method public read()I
    .locals 4

    const/4 v0, 0x1

    .line 1
    new-array v1, v0, [B

    const/4 v2, 0x0

    .line 2
    invoke-virtual {p0, v1, v2, v0}, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->read([BII)I

    move-result v0

    const/4 v3, -0x1

    if-ne v0, v3, :cond_0

    return v3

    .line 3
    :cond_0
    aget-byte v0, v1, v2

    and-int/lit16 v0, v0, 0xff

    return v0
.end method

.method public read([BII)I
    .locals 7

    const/4 v0, 0x0

    :goto_0
    const/4 v1, -0x1

    if-ge v0, p3, :cond_3

    .line 4
    :goto_1
    iget-object v2, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    if-eqz v2, :cond_0

    iget-wide v3, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->remaining:J

    const-wide/16 v5, 0x0

    cmp-long v3, v3, v5

    if-nez v3, :cond_0

    iget v2, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    add-int/lit8 v2, v2, 0x1

    iput v2, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    invoke-direct {p0}, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->openCurrent()V

    goto :goto_1

    :cond_0
    if-nez v2, :cond_1

    goto :goto_2

    :cond_1
    sub-int v2, p3, v0

    int-to-long v2, v2

    .line 5
    iget-wide v4, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->remaining:J

    invoke-static {v2, v3, v4, v5}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v2

    long-to-int v2, v2

    .line 6
    iget-object v3, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->raf:Ljava/io/RandomAccessFile;

    add-int v4, p2, v0

    invoke-virtual {v3, p1, v4, v2}, Ljava/io/RandomAccessFile;->read([BII)I

    move-result v2

    if-ne v2, v1, :cond_2

    .line 7
    iget v1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->idx:I

    invoke-direct {p0}, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->openCurrent()V

    goto :goto_0

    .line 8
    :cond_2
    iget-wide v3, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->remaining:J

    int-to-long v5, v2

    sub-long/2addr v3, v5

    iput-wide v3, p0, Lbe/stef/rar4/Rar4MultiVolumeInputStream;->remaining:J

    add-int/2addr v0, v2

    goto :goto_0

    :cond_3
    :goto_2
    if-nez v0, :cond_4

    return v1

    :cond_4
    return v0
.end method

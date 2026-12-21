.class public Lbe/stef/rar5/decompress/Rar5BitDecoder;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final BUFFER_SIZE:I = 0x100010

.field public static final INPUT_BUFSIZE:I = 0x100000

.field public static final LOOK_AHEAD_SIZE:I = 0x10


# instance fields
.field public bitPos:I

.field public blockEnd:J

.field public blockEndBits7:I

.field public buf:[B

.field public bufBase:I

.field public bufCheckBlockPos:I

.field public bufCheckPos:I

.field public bufLim:I

.field public bufPos:I

.field public hres:Ljava/io/IOException;

.field private inputBuffer:[B

.field public minorError:Z

.field public processedSize:J

.field public stream:Ljava/io/InputStream;

.field public wasFinished:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x100010

    .line 5
    .line 6
    .line 7
    new-array v0, v0, [B

    .line 8
    .line 9
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->inputBuffer:[B

    .line 10
    .line 11
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 12
    .line 13
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->init()V

    .line 14
    .line 15
    .line 16
    return-void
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
.method public alignToByte()V
    .locals 3

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 6
    .line 7
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 8
    .line 9
    aget-byte v1, v1, v2

    .line 10
    .line 11
    and-int/lit16 v1, v1, 0xff

    .line 12
    .line 13
    shl-int v0, v1, v0

    .line 14
    .line 15
    and-int/lit16 v0, v0, 0xff

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iput-boolean v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 21
    .line 22
    :cond_0
    add-int/2addr v2, v1

    .line 23
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 27
    .line 28
    :cond_1
    return-void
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

.method public copyFrom(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 4
    .line 5
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 6
    .line 7
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 8
    .line 9
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 10
    .line 11
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 12
    .line 13
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 14
    .line 15
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 16
    .line 17
    iget-boolean v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 18
    .line 19
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 20
    .line 21
    iget-boolean v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 22
    .line 23
    iput-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 24
    .line 25
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 26
    .line 27
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 28
    .line 29
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 30
    .line 31
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 32
    .line 33
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 34
    .line 35
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 36
    .line 37
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufBase:I

    .line 38
    .line 39
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufBase:I

    .line 40
    .line 41
    iget-wide v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 42
    .line 43
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 44
    .line 45
    iget-wide v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 46
    .line 47
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 48
    .line 49
    iget-object p1, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->stream:Ljava/io/InputStream;

    .line 50
    .line 51
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->stream:Ljava/io/InputStream;

    .line 52
    .line 53
    return-void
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

.method public extraBitsWereRead()Z
    .locals 2

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 4
    .line 5
    if-lt v0, v1, :cond_1

    .line 6
    .line 7
    if-gt v0, v1, :cond_0

    .line 8
    .line 9
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    :cond_0
    const/4 v0, 0x1

    .line 14
    return v0

    .line 15
    :cond_1
    const/4 v0, 0x0

    .line 16
    return v0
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

.method public getProcessedBits7()I
    .locals 1

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 2
    .line 3
    return v0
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

.method public getProcessedSize()J
    .locals 4

    .line 1
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 2
    .line 3
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    int-to-long v2, v2

    .line 6
    add-long/2addr v0, v2

    .line 7
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 8
    .line 9
    add-int/lit8 v2, v2, 0x7

    .line 10
    .line 11
    shr-int/lit8 v2, v2, 0x3

    .line 12
    .line 13
    int-to-long v2, v2

    .line 14
    add-long/2addr v0, v2

    .line 15
    return-wide v0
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

.method public getProcessedSizeRound()J
    .locals 4

    .line 1
    iget-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 2
    .line 3
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    int-to-long v2, v2

    .line 6
    add-long/2addr v0, v2

    .line 7
    return-wide v0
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

.method public getValue(I)I
    .locals 4

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    aget-byte v2, v0, v1

    .line 6
    .line 7
    and-int/lit16 v2, v2, 0xff

    .line 8
    .line 9
    shl-int/lit8 v2, v2, 0x10

    .line 10
    .line 11
    add-int/lit8 v3, v1, 0x1

    .line 12
    .line 13
    aget-byte v3, v0, v3

    .line 14
    .line 15
    and-int/lit16 v3, v3, 0xff

    .line 16
    .line 17
    shl-int/lit8 v3, v3, 0x8

    .line 18
    .line 19
    or-int/2addr v2, v3

    .line 20
    add-int/lit8 v1, v1, 0x2

    .line 21
    .line 22
    aget-byte v0, v0, v1

    .line 23
    .line 24
    and-int/lit16 v0, v0, 0xff

    .line 25
    .line 26
    or-int/2addr v0, v2

    .line 27
    rsub-int/lit8 v1, p1, 0x18

    .line 28
    .line 29
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 30
    .line 31
    sub-int/2addr v1, v2

    .line 32
    shr-int/2addr v0, v1

    .line 33
    const/4 v1, 0x1

    .line 34
    shl-int p1, v1, p1

    .line 35
    .line 36
    sub-int/2addr p1, v1

    .line 37
    and-int/2addr p1, v0

    .line 38
    return p1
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

.method public getValueFast15()I
    .locals 4

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    aget-byte v2, v0, v1

    .line 6
    .line 7
    and-int/lit16 v2, v2, 0xff

    .line 8
    .line 9
    shl-int/lit8 v2, v2, 0x10

    .line 10
    .line 11
    add-int/lit8 v3, v1, 0x1

    .line 12
    .line 13
    aget-byte v3, v0, v3

    .line 14
    .line 15
    and-int/lit16 v3, v3, 0xff

    .line 16
    .line 17
    shl-int/lit8 v3, v3, 0x8

    .line 18
    .line 19
    or-int/2addr v2, v3

    .line 20
    add-int/lit8 v1, v1, 0x2

    .line 21
    .line 22
    aget-byte v0, v0, v1

    .line 23
    .line 24
    and-int/lit16 v0, v0, 0xff

    .line 25
    .line 26
    or-int/2addr v0, v2

    .line 27
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 28
    .line 29
    rsub-int/lit8 v1, v1, 0x9

    .line 30
    .line 31
    ushr-int/2addr v0, v1

    .line 32
    and-int/lit16 v0, v0, 0x7fff

    .line 33
    .line 34
    return v0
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

.method public getValueInHigh32bits()I
    .locals 4

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    aget-byte v2, v0, v1

    .line 6
    .line 7
    and-int/lit16 v2, v2, 0xff

    .line 8
    .line 9
    shl-int/lit8 v2, v2, 0x10

    .line 10
    .line 11
    add-int/lit8 v3, v1, 0x1

    .line 12
    .line 13
    aget-byte v3, v0, v3

    .line 14
    .line 15
    and-int/lit16 v3, v3, 0xff

    .line 16
    .line 17
    shl-int/lit8 v3, v3, 0x8

    .line 18
    .line 19
    or-int/2addr v2, v3

    .line 20
    add-int/lit8 v1, v1, 0x2

    .line 21
    .line 22
    aget-byte v0, v0, v1

    .line 23
    .line 24
    and-int/lit16 v0, v0, 0xff

    .line 25
    .line 26
    or-int/2addr v0, v2

    .line 27
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 28
    .line 29
    add-int/lit8 v1, v1, 0x8

    .line 30
    .line 31
    shl-int/2addr v0, v1

    .line 32
    return v0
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

.method public init()V
    .locals 3

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 7
    .line 8
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 9
    .line 10
    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 11
    .line 12
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 13
    .line 14
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 15
    .line 16
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 17
    .line 18
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 19
    .line 20
    iput-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 21
    .line 22
    iput-boolean v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->minorError:Z

    .line 23
    .line 24
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufBase:I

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

.method public inputEofError()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->extraBitsWereRead()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    return v0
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

.method public isBlockOverRead()Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSizeRound()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 6
    .line 7
    cmp-long v4, v0, v2

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    if-gez v4, :cond_0

    .line 11
    .line 12
    return v5

    .line 13
    :cond_0
    cmp-long v0, v0, v2

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    if-lez v0, :cond_1

    .line 17
    .line 18
    return v1

    .line 19
    :cond_1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 20
    .line 21
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEndBits7:I

    .line 22
    .line 23
    if-le v0, v2, :cond_2

    .line 24
    .line 25
    return v1

    .line 26
    :cond_2
    return v5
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

.method public movePos(I)V
    .locals 2

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 2
    .line 3
    add-int/2addr p1, v0

    .line 4
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 5
    .line 6
    ushr-int/lit8 v1, p1, 0x3

    .line 7
    .line 8
    add-int/2addr v0, v1

    .line 9
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 10
    .line 11
    and-int/lit8 p1, p1, 0x7

    .line 12
    .line 13
    iput p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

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
.end method

.method public prepare()V
    .locals 2

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->prepare2()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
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

.method public prepare2()V
    .locals 8

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 4
    .line 5
    if-le v0, v1, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    sub-int/2addr v1, v0

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    iget-object v3, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 13
    .line 14
    invoke-static {v3, v0, v3, v2, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 15
    .line 16
    .line 17
    :cond_1
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 18
    .line 19
    iget-wide v3, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 20
    .line 21
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 22
    .line 23
    int-to-long v5, v0

    .line 24
    add-long/2addr v3, v5

    .line 25
    iput-wide v3, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->processedSize:J

    .line 26
    .line 27
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 28
    .line 29
    iget-boolean v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 30
    .line 31
    const/4 v2, -0x1

    .line 32
    const v3, 0x100010

    .line 33
    .line 34
    .line 35
    const/16 v4, 0x10

    .line 36
    .line 37
    if-nez v0, :cond_4

    .line 38
    .line 39
    :goto_0
    if-gt v1, v4, :cond_4

    .line 40
    .line 41
    sub-int v0, v3, v1

    .line 42
    .line 43
    const/4 v5, 0x1

    .line 44
    :try_start_0
    iget-object v6, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->stream:Ljava/io/InputStream;

    .line 45
    .line 46
    iget-object v7, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 47
    .line 48
    invoke-virtual {v6, v7, v1, v0}, Ljava/io/InputStream;->read([BII)I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eq v0, v2, :cond_3

    .line 53
    .line 54
    if-nez v0, :cond_2

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_2
    add-int/2addr v0, v1

    .line 58
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 59
    .line 60
    move v1, v0

    .line 61
    goto :goto_0

    .line 62
    :catch_0
    move-exception v0

    .line 63
    goto :goto_2

    .line 64
    :cond_3
    :goto_1
    iput-boolean v5, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    .line 66
    goto :goto_3

    .line 67
    :goto_2
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->hres:Ljava/io/IOException;

    .line 68
    .line 69
    iput-boolean v5, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->wasFinished:Z

    .line 70
    .line 71
    :cond_4
    :goto_3
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 72
    .line 73
    iget v5, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 74
    .line 75
    add-int/lit8 v6, v5, 0x10

    .line 76
    .line 77
    invoke-static {v6, v3}, Ljava/lang/Math;->min(II)I

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    invoke-static {v0, v5, v3, v2}, Ljava/util/Arrays;->fill([BIIB)V

    .line 82
    .line 83
    .line 84
    if-ge v1, v4, :cond_5

    .line 85
    .line 86
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 87
    .line 88
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 89
    .line 90
    goto :goto_4

    .line 91
    :cond_5
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufLim:I

    .line 92
    .line 93
    sub-int/2addr v0, v4

    .line 94
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 95
    .line 96
    :goto_4
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->setCheckForBlock()V

    .line 97
    .line 98
    .line 99
    return-void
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

.method public readBits9(I)I
    .locals 4

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    aget-byte v2, v0, v1

    .line 6
    .line 7
    and-int/lit16 v2, v2, 0xff

    .line 8
    .line 9
    shl-int/lit8 v2, v2, 0x8

    .line 10
    .line 11
    add-int/lit8 v3, v1, 0x1

    .line 12
    .line 13
    aget-byte v0, v0, v3

    .line 14
    .line 15
    and-int/lit16 v0, v0, 0xff

    .line 16
    .line 17
    or-int/2addr v0, v2

    .line 18
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 19
    .line 20
    const v3, 0xffff

    .line 21
    .line 22
    .line 23
    shr-int/2addr v3, v2

    .line 24
    and-int/2addr v0, v3

    .line 25
    add-int/2addr p1, v2

    .line 26
    rsub-int/lit8 v2, p1, 0x10

    .line 27
    .line 28
    shr-int/2addr v0, v2

    .line 29
    shr-int/lit8 v2, p1, 0x3

    .line 30
    .line 31
    add-int/2addr v1, v2

    .line 32
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 33
    .line 34
    and-int/lit8 p1, p1, 0x7

    .line 35
    .line 36
    iput p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 37
    .line 38
    return v0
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

.method public readBits9Fix(I)I
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    shl-int v1, v0, p1

    .line 3
    .line 4
    sub-int/2addr v1, v0

    .line 5
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 6
    .line 7
    iget v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 8
    .line 9
    aget-byte v3, v0, v2

    .line 10
    .line 11
    and-int/lit16 v3, v3, 0xff

    .line 12
    .line 13
    shl-int/lit8 v3, v3, 0x8

    .line 14
    .line 15
    add-int/lit8 v4, v2, 0x1

    .line 16
    .line 17
    aget-byte v0, v0, v4

    .line 18
    .line 19
    and-int/lit16 v0, v0, 0xff

    .line 20
    .line 21
    or-int/2addr v0, v3

    .line 22
    iget v3, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 23
    .line 24
    add-int/2addr p1, v3

    .line 25
    rsub-int/lit8 v3, p1, 0x10

    .line 26
    .line 27
    shr-int/2addr v0, v3

    .line 28
    shr-int/lit8 v3, p1, 0x3

    .line 29
    .line 30
    add-int/2addr v2, v3

    .line 31
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 32
    .line 33
    and-int/lit8 p1, p1, 0x7

    .line 34
    .line 35
    iput p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 36
    .line 37
    and-int p1, v0, v1

    .line 38
    .line 39
    return p1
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

.method public readBitsBig(II)I
    .locals 4

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    return p1

    .line 5
    :cond_0
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 6
    .line 7
    add-int/lit8 v1, v0, 0x3

    .line 8
    .line 9
    iget-object v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 10
    .line 11
    array-length v3, v2

    .line 12
    if-ge v1, v3, :cond_1

    .line 13
    .line 14
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 15
    .line 16
    if-lez v1, :cond_1

    .line 17
    .line 18
    add-int/lit8 v0, v0, 0x3

    .line 19
    .line 20
    aget-byte v0, v2, v0

    .line 21
    .line 22
    and-int/lit16 v0, v0, 0xff

    .line 23
    .line 24
    shl-int/2addr v0, v1

    .line 25
    or-int/2addr p2, v0

    .line 26
    :cond_1
    rsub-int/lit8 v0, p1, 0x20

    .line 27
    .line 28
    ushr-int/2addr p2, v0

    .line 29
    invoke-virtual {p0, p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->movePos(I)V

    .line 30
    .line 31
    .line 32
    return p2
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

.method public readBitsBig25(II)I
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    return p1

    .line 5
    :cond_0
    const/4 v0, 0x1

    .line 6
    shl-int v1, v0, p1

    .line 7
    .line 8
    sub-int/2addr v1, v0

    .line 9
    rsub-int/lit8 v0, p1, 0x20

    .line 10
    .line 11
    ushr-int/2addr p2, v0

    .line 12
    and-int/2addr p2, v1

    .line 13
    invoke-virtual {p0, p1}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->movePos(I)V

    .line 14
    .line 15
    .line 16
    return p2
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

.method public readByteInAligned()B
    .locals 3

    .line 1
    iget-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 4
    .line 5
    add-int/lit8 v2, v1, 0x1

    .line 6
    .line 7
    iput v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 8
    .line 9
    aget-byte v0, v0, v1

    .line 10
    .line 11
    return v0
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

.method public restoreFrom(Lbe/stef/rar5/decompress/Rar5BitDecoder;)V
    .locals 1

    .line 1
    iget-object v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 2
    .line 3
    iput-object v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->buf:[B

    .line 4
    .line 5
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 6
    .line 7
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 8
    .line 9
    iget p1, p1, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 10
    .line 11
    iput p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bitPos:I

    .line 12
    .line 13
    return-void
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

.method public setCheckForBlock()V
    .locals 6

    .line 1
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 2
    .line 3
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 4
    .line 5
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 6
    .line 7
    if-le v0, v1, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Lbe/stef/rar5/decompress/Rar5BitDecoder;->getProcessedSizeRound()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    iget-wide v2, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->blockEnd:J

    .line 14
    .line 15
    cmp-long v4, v2, v0

    .line 16
    .line 17
    if-gez v4, :cond_0

    .line 18
    .line 19
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 20
    .line 21
    iput v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    sub-long/2addr v2, v0

    .line 25
    iget v0, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckPos:I

    .line 26
    .line 27
    iget v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufPos:I

    .line 28
    .line 29
    sub-int/2addr v0, v1

    .line 30
    int-to-long v4, v0

    .line 31
    cmp-long v0, v4, v2

    .line 32
    .line 33
    if-lez v0, :cond_1

    .line 34
    .line 35
    long-to-int v0, v2

    .line 36
    add-int/2addr v1, v0

    .line 37
    iput v1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->bufCheckBlockPos:I

    .line 38
    .line 39
    :cond_1
    return-void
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

.method public setStream(Ljava/io/InputStream;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbe/stef/rar5/decompress/Rar5BitDecoder;->stream:Ljava/io/InputStream;

    .line 2
    .line 3
    return-void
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

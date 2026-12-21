.class public Lbe/stef/rar5/decompress/Rar5Filter;
.super Ljava/lang/Object;
.source "SourceFile"


# instance fields
.field public channels:I

.field public size:I

.field public startPos:J

.field public type:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lbe/stef/rar5/decompress/Rar5Filter;)V
    .locals 2

    .line 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 3
    iget-wide v0, p1, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    iput-wide v0, p0, Lbe/stef/rar5/decompress/Rar5Filter;->startPos:J

    .line 4
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    iput v0, p0, Lbe/stef/rar5/decompress/Rar5Filter;->size:I

    .line 5
    iget v0, p1, Lbe/stef/rar5/decompress/Rar5Filter;->type:I

    iput v0, p0, Lbe/stef/rar5/decompress/Rar5Filter;->type:I

    .line 6
    iget p1, p1, Lbe/stef/rar5/decompress/Rar5Filter;->channels:I

    iput p1, p0, Lbe/stef/rar5/decompress/Rar5Filter;->channels:I

    return-void
.end method

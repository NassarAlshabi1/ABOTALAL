.class Lbe/stef/rar5/Rar5Extractor$LogicalFile5;
.super Ljava/lang/Object;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbe/stef/rar5/Rar5Extractor;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x9
    name = "LogicalFile5"
.end annotation


# instance fields
.field crc:J

.field hasCrc:Z

.field head:Lbe/stef/rar5/blocks/Rar5FileBlock;

.field reader:Lbe/stef/rar5/Rar5Reader;

.field final segments:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar5/Rar5MultiVolumeInputStream$Segment;",
            ">;"
        }
    .end annotation
.end field

.field unpackedSize:J


# direct methods
.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;->segments:Ljava/util/List;

    return-void
.end method

.method public synthetic constructor <init>(Lbe/stef/rar5/Rar5Extractor$1;)V
    .locals 0

    .line 3
    invoke-direct {p0}, Lbe/stef/rar5/Rar5Extractor$LogicalFile5;-><init>()V

    return-void
.end method

.class Lbe/stef/rar4/Rar4Extractor$LogicalFile;
.super Ljava/lang/Object;
.source "SourceFile"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbe/stef/rar4/Rar4Extractor;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x9
    name = "LogicalFile"
.end annotation


# instance fields
.field crc:J

.field head:Lbe/stef/rar4/blocks/Rar4FileBlock;

.field final segments:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbe/stef/rar4/Rar4MultiVolumeInputStream$Segment;",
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

    iput-object v0, p0, Lbe/stef/rar4/Rar4Extractor$LogicalFile;->segments:Ljava/util/List;

    return-void
.end method

.method public synthetic constructor <init>(Lbe/stef/rar4/Rar4Extractor$1;)V
    .locals 0

    .line 3
    invoke-direct {p0}, Lbe/stef/rar4/Rar4Extractor$LogicalFile;-><init>()V

    return-void
.end method

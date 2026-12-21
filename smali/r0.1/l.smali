.class public final synthetic Lr0/l;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements LV0/l;


# instance fields
.field public final synthetic a:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic b:J


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/l;->a:Lcom/alqursan/mkcards/MainActivity;

    iput-wide p2, p0, Lr0/l;->b:J

    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-wide v0, p0, Lr0/l;->b:J

    check-cast p1, Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;

    iget-object v2, p0, Lr0/l;->a:Lcom/alqursan/mkcards/MainActivity;

    invoke-static {v2, v0, v1, p1}, Lcom/alqursan/mkcards/MainActivity;->d(Lcom/alqursan/mkcards/MainActivity;JLcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;)Lkotlin/Unit;

    move-result-object p1

    return-object p1
.end method

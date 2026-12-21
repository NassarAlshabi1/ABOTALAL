.class public final synthetic Lr0/d;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements LV0/l;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic c:Ljava/lang/Long;

.field public final synthetic d:Lio/flutter/plugin/common/MethodChannel$Result;

.field public final synthetic e:Ljava/lang/Comparable;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/lang/Comparable;Ljava/lang/Object;Lio/flutter/plugin/common/MethodChannel$Result;I)V
    .locals 0

    .line 1
    iput p6, p0, Lr0/d;->a:I

    iput-object p1, p0, Lr0/d;->b:Lcom/alqursan/mkcards/MainActivity;

    iput-object p2, p0, Lr0/d;->c:Ljava/lang/Long;

    iput-object p3, p0, Lr0/d;->e:Ljava/lang/Comparable;

    iput-object p4, p0, Lr0/d;->f:Ljava/lang/Object;

    iput-object p5, p0, Lr0/d;->d:Lio/flutter/plugin/common/MethodChannel$Result;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lr0/d;->a:I

    packed-switch v0, :pswitch_data_0

    iget-object v0, p0, Lr0/d;->e:Ljava/lang/Comparable;

    move-object v3, v0

    check-cast v3, Ljava/util/concurrent/ScheduledFuture;

    iget-object v0, p0, Lr0/d;->f:Ljava/lang/Object;

    move-object v4, v0

    check-cast v4, Ljava/lang/Long;

    iget-object v5, p0, Lr0/d;->d:Lio/flutter/plugin/common/MethodChannel$Result;

    move-object v6, p1

    check-cast v6, Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;

    iget-object v1, p0, Lr0/d;->b:Lcom/alqursan/mkcards/MainActivity;

    iget-object v2, p0, Lr0/d;->c:Ljava/lang/Long;

    invoke-static/range {v1 .. v6}, Lcom/alqursan/mkcards/MainActivity;->y(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/util/concurrent/ScheduledFuture;Ljava/lang/Long;Lio/flutter/plugin/common/MethodChannel$Result;Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;)Lkotlin/Unit;

    move-result-object p1

    return-object p1

    :pswitch_0
    iget-object v0, p0, Lr0/d;->e:Ljava/lang/Comparable;

    move-object v3, v0

    check-cast v3, Ljava/lang/String;

    iget-object v0, p0, Lr0/d;->f:Ljava/lang/Object;

    move-object v4, v0

    check-cast v4, Ljava/util/Map;

    iget-object v5, p0, Lr0/d;->d:Lio/flutter/plugin/common/MethodChannel$Result;

    move-object v6, p1

    check-cast v6, Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;

    iget-object v1, p0, Lr0/d;->b:Lcom/alqursan/mkcards/MainActivity;

    iget-object v2, p0, Lr0/d;->c:Ljava/lang/Long;

    invoke-static/range {v1 .. v6}, Lcom/alqursan/mkcards/MainActivity;->u(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/lang/String;Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;)Lkotlin/Unit;

    move-result-object p1

    return-object p1

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
.end method

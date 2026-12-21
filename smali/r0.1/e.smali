.class public final synthetic Lr0/e;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Lx0/a;


# instance fields
.field public final synthetic c:I

.field public final synthetic d:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic e:Ljava/util/Map;

.field public final synthetic f:Lio/flutter/plugin/common/MethodChannel$Result;

.field public final synthetic g:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Object;Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;I)V
    .locals 0

    .line 1
    iput p5, p0, Lr0/e;->c:I

    iput-object p1, p0, Lr0/e;->d:Lcom/alqursan/mkcards/MainActivity;

    iput-object p2, p0, Lr0/e;->g:Ljava/lang/Object;

    iput-object p3, p0, Lr0/e;->e:Ljava/util/Map;

    iput-object p4, p0, Lr0/e;->f:Lio/flutter/plugin/common/MethodChannel$Result;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Exception;)V
    .locals 4

    .line 1
    iget v0, p0, Lr0/e;->c:I

    packed-switch v0, :pswitch_data_0

    iget-object v0, p0, Lr0/e;->g:Ljava/lang/Object;

    check-cast v0, Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;

    iget-object v1, p0, Lr0/e;->e:Ljava/util/Map;

    iget-object v2, p0, Lr0/e;->f:Lio/flutter/plugin/common/MethodChannel$Result;

    iget-object v3, p0, Lr0/e;->d:Lcom/alqursan/mkcards/MainActivity;

    invoke-static {v3, v0, v1, v2, p1}, Lcom/alqursan/mkcards/MainActivity;->D(Lcom/alqursan/mkcards/MainActivity;Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityTokenProvider;Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;Ljava/lang/Exception;)V

    return-void

    :pswitch_0
    iget-object v0, p0, Lr0/e;->g:Ljava/lang/Object;

    check-cast v0, Ljava/lang/Long;

    iget-object v1, p0, Lr0/e;->e:Ljava/util/Map;

    iget-object v2, p0, Lr0/e;->f:Lio/flutter/plugin/common/MethodChannel$Result;

    iget-object v3, p0, Lr0/e;->d:Lcom/alqursan/mkcards/MainActivity;

    invoke-static {v3, v0, v1, v2, p1}, Lcom/alqursan/mkcards/MainActivity;->L(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;Ljava/lang/Exception;)V

    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
.end method

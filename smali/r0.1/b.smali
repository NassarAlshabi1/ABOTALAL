.class public final synthetic Lr0/b;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements LV0/a;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic c:Lio/flutter/plugin/common/MethodChannel$Result;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;Lio/flutter/plugin/common/MethodChannel$Result;I)V
    .locals 0

    .line 1
    iput p3, p0, Lr0/b;->a:I

    iput-object p1, p0, Lr0/b;->b:Lcom/alqursan/mkcards/MainActivity;

    iput-object p2, p0, Lr0/b;->c:Lio/flutter/plugin/common/MethodChannel$Result;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lr0/b;->a:I

    packed-switch v0, :pswitch_data_0

    iget-object v0, p0, Lr0/b;->b:Lcom/alqursan/mkcards/MainActivity;

    iget-object v1, p0, Lr0/b;->c:Lio/flutter/plugin/common/MethodChannel$Result;

    invoke-static {v0, v1}, Lcom/alqursan/mkcards/MainActivity;->j(Lcom/alqursan/mkcards/MainActivity;Lio/flutter/plugin/common/MethodChannel$Result;)Lkotlin/Unit;

    move-result-object v0

    return-object v0

    :pswitch_0
    iget-object v0, p0, Lr0/b;->b:Lcom/alqursan/mkcards/MainActivity;

    iget-object v1, p0, Lr0/b;->c:Lio/flutter/plugin/common/MethodChannel$Result;

    invoke-static {v0, v1}, Lcom/alqursan/mkcards/MainActivity;->B(Lcom/alqursan/mkcards/MainActivity;Lio/flutter/plugin/common/MethodChannel$Result;)Lkotlin/Unit;

    move-result-object v0

    return-object v0

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
.end method

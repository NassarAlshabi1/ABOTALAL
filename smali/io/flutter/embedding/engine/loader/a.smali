.class public final synthetic Lio/flutter/embedding/engine/loader/a;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:[Ljava/lang/String;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p6, p0, Lio/flutter/embedding/engine/loader/a;->a:I

    iput-object p1, p0, Lio/flutter/embedding/engine/loader/a;->b:Ljava/lang/Object;

    iput-object p2, p0, Lio/flutter/embedding/engine/loader/a;->c:Ljava/lang/Object;

    iput-object p3, p0, Lio/flutter/embedding/engine/loader/a;->d:[Ljava/lang/String;

    iput-object p4, p0, Lio/flutter/embedding/engine/loader/a;->e:Ljava/lang/Object;

    iput-object p5, p0, Lio/flutter/embedding/engine/loader/a;->f:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lio/flutter/embedding/engine/loader/a;->a:I

    packed-switch v0, :pswitch_data_0

    iget-object v0, p0, Lio/flutter/embedding/engine/loader/a;->b:Ljava/lang/Object;

    check-cast v0, Lcom/alqursan/mkcards/MainActivity;

    iget-object v1, p0, Lio/flutter/embedding/engine/loader/a;->c:Ljava/lang/Object;

    check-cast v1, Ljava/security/Signature;

    iget-object v2, p0, Lio/flutter/embedding/engine/loader/a;->e:Ljava/lang/Object;

    check-cast v2, Ljava/util/concurrent/CountDownLatch;

    iget-object v3, p0, Lio/flutter/embedding/engine/loader/a;->f:Ljava/lang/Object;

    check-cast v3, [B

    iget-object v4, p0, Lio/flutter/embedding/engine/loader/a;->d:[Ljava/lang/String;

    invoke-static {v0, v1, v4, v2, v3}, Lcom/alqursan/mkcards/MainActivity;->c(Lcom/alqursan/mkcards/MainActivity;Ljava/security/Signature;[Ljava/lang/String;Ljava/util/concurrent/CountDownLatch;[B)V

    return-void

    :pswitch_0
    iget-object v0, p0, Lio/flutter/embedding/engine/loader/a;->b:Ljava/lang/Object;

    check-cast v0, Lio/flutter/embedding/engine/loader/FlutterLoader;

    iget-object v1, p0, Lio/flutter/embedding/engine/loader/a;->c:Ljava/lang/Object;

    check-cast v1, Landroid/content/Context;

    iget-object v2, p0, Lio/flutter/embedding/engine/loader/a;->e:Ljava/lang/Object;

    check-cast v2, Landroid/os/Handler;

    iget-object v3, p0, Lio/flutter/embedding/engine/loader/a;->f:Ljava/lang/Object;

    check-cast v3, Ljava/lang/Runnable;

    iget-object v4, p0, Lio/flutter/embedding/engine/loader/a;->d:[Ljava/lang/String;

    invoke-static {v0, v1, v4, v2, v3}, Lio/flutter/embedding/engine/loader/FlutterLoader;->a(Lio/flutter/embedding/engine/loader/FlutterLoader;Landroid/content/Context;[Ljava/lang/String;Landroid/os/Handler;Ljava/lang/Runnable;)V

    return-void

    :pswitch_1
    iget-object v0, p0, Lio/flutter/embedding/engine/loader/a;->b:Ljava/lang/Object;

    check-cast v0, Lio/flutter/embedding/engine/loader/FlutterLoader;

    iget-object v1, p0, Lio/flutter/embedding/engine/loader/a;->c:Ljava/lang/Object;

    check-cast v1, Landroid/content/Context;

    iget-object v2, p0, Lio/flutter/embedding/engine/loader/a;->e:Ljava/lang/Object;

    check-cast v2, Landroid/os/Handler;

    iget-object v3, p0, Lio/flutter/embedding/engine/loader/a;->f:Ljava/lang/Object;

    check-cast v3, Ljava/lang/Runnable;

    iget-object v4, p0, Lio/flutter/embedding/engine/loader/a;->d:[Ljava/lang/String;

    invoke-static {v0, v1, v4, v2, v3}, Lio/flutter/embedding/engine/loader/FlutterLoader;->b(Lio/flutter/embedding/engine/loader/FlutterLoader;Landroid/content/Context;[Ljava/lang/String;Landroid/os/Handler;Ljava/lang/Runnable;)V

    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

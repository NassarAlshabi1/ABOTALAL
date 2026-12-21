.class public final synthetic Lr0/h;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Lx0/a;


# instance fields
.field public final synthetic c:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic d:Ljava/lang/Long;

.field public final synthetic e:Ljava/util/concurrent/ScheduledFuture;

.field public final synthetic f:Ljava/lang/Long;

.field public final synthetic g:Lio/flutter/plugin/common/MethodChannel$Result;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/util/concurrent/ScheduledFuture;Ljava/lang/Long;Lio/flutter/plugin/common/MethodChannel$Result;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/h;->c:Lcom/alqursan/mkcards/MainActivity;

    iput-object p2, p0, Lr0/h;->d:Ljava/lang/Long;

    iput-object p3, p0, Lr0/h;->e:Ljava/util/concurrent/ScheduledFuture;

    iput-object p4, p0, Lr0/h;->f:Ljava/lang/Long;

    iput-object p5, p0, Lr0/h;->g:Lio/flutter/plugin/common/MethodChannel$Result;

    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Exception;)V
    .locals 6

    .line 1
    iget-object v3, p0, Lr0/h;->f:Ljava/lang/Long;

    iget-object v4, p0, Lr0/h;->g:Lio/flutter/plugin/common/MethodChannel$Result;

    iget-object v0, p0, Lr0/h;->c:Lcom/alqursan/mkcards/MainActivity;

    iget-object v1, p0, Lr0/h;->d:Ljava/lang/Long;

    iget-object v2, p0, Lr0/h;->e:Ljava/util/concurrent/ScheduledFuture;

    move-object v5, p1

    invoke-static/range {v0 .. v5}, Lcom/alqursan/mkcards/MainActivity;->x(Lcom/alqursan/mkcards/MainActivity;Ljava/lang/Long;Ljava/util/concurrent/ScheduledFuture;Ljava/lang/Long;Lio/flutter/plugin/common/MethodChannel$Result;Ljava/lang/Exception;)V

    return-void
.end method

.class public final synthetic Lr0/k;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements LV0/l;


# instance fields
.field public final synthetic a:Ljava/util/Map;

.field public final synthetic b:Lio/flutter/plugin/common/MethodChannel$Result;


# direct methods
.method public synthetic constructor <init>(Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/k;->a:Ljava/util/Map;

    iput-object p2, p0, Lr0/k;->b:Lio/flutter/plugin/common/MethodChannel$Result;

    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lr0/k;->b:Lio/flutter/plugin/common/MethodChannel$Result;

    check-cast p1, Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityToken;

    iget-object v1, p0, Lr0/k;->a:Ljava/util/Map;

    invoke-static {v1, v0, p1}, Lcom/alqursan/mkcards/MainActivity;->s(Ljava/util/Map;Lio/flutter/plugin/common/MethodChannel$Result;Lcom/google/android/play/core/integrity/StandardIntegrityManager$StandardIntegrityToken;)Lkotlin/Unit;

    move-result-object p1

    return-object p1
.end method

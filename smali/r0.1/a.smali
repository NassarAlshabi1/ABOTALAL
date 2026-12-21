.class public final synthetic Lr0/a;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic b:Z

.field public final synthetic c:Ljava/util/List;

.field public final synthetic d:LV0/a;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;ZLjava/util/List;LV0/a;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/a;->a:Lcom/alqursan/mkcards/MainActivity;

    iput-boolean p2, p0, Lr0/a;->b:Z

    iput-object p3, p0, Lr0/a;->c:Ljava/util/List;

    iput-object p4, p0, Lr0/a;->d:LV0/a;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget-object v0, p0, Lr0/a;->c:Ljava/util/List;

    iget-object v1, p0, Lr0/a;->d:LV0/a;

    iget-object v2, p0, Lr0/a;->a:Lcom/alqursan/mkcards/MainActivity;

    iget-boolean v3, p0, Lr0/a;->b:Z

    invoke-static {v2, v3, v0, v1}, Lcom/alqursan/mkcards/MainActivity;->A(Lcom/alqursan/mkcards/MainActivity;ZLjava/util/List;LV0/a;)V

    return-void
.end method

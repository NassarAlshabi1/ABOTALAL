.class public final synthetic Lr0/m;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Lx0/a;


# instance fields
.field public final synthetic c:Lcom/alqursan/mkcards/MainActivity;

.field public final synthetic d:J


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/m;->c:Lcom/alqursan/mkcards/MainActivity;

    iput-wide p2, p0, Lr0/m;->d:J

    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Exception;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lr0/m;->c:Lcom/alqursan/mkcards/MainActivity;

    iget-wide v1, p0, Lr0/m;->d:J

    invoke-static {v0, v1, v2, p1}, Lcom/alqursan/mkcards/MainActivity;->i(Lcom/alqursan/mkcards/MainActivity;JLjava/lang/Exception;)V

    return-void
.end method

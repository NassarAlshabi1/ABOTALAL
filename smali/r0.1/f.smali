.class public final synthetic Lr0/f;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;)V
    .locals 0

    .line 1
    iput p2, p0, Lr0/f;->a:I

    iput-object p1, p0, Lr0/f;->b:Ljava/lang/Object;

    iput-object p3, p0, Lr0/f;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 2

    .line 1
    iget v0, p0, Lr0/f;->a:I

    packed-switch v0, :pswitch_data_0

    iget-object v0, p0, Lr0/f;->b:Ljava/lang/Object;

    check-cast v0, Lcom/alqursan/mkcards/MainActivity;

    iget-object v1, p0, Lr0/f;->c:Ljava/lang/Object;

    check-cast v1, Ljava/util/List;

    invoke-static {v0, v1, p1, p2}, Lcom/alqursan/mkcards/MainActivity;->K(Lcom/alqursan/mkcards/MainActivity;Ljava/util/List;Landroid/content/DialogInterface;I)V

    return-void

    :pswitch_0
    iget-object v0, p0, Lr0/f;->b:Ljava/lang/Object;

    check-cast v0, [Ljava/lang/String;

    iget-object v1, p0, Lr0/f;->c:Ljava/lang/Object;

    check-cast v1, Ljava/util/concurrent/CountDownLatch;

    invoke-static {v0, v1, p1, p2}, Lcom/alqursan/mkcards/MainActivity;->M([Ljava/lang/String;Ljava/util/concurrent/CountDownLatch;Landroid/content/DialogInterface;I)V

    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
.end method

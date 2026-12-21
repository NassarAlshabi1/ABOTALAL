.class public final synthetic Lr0/j;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Landroid/content/DialogInterface$OnDismissListener;


# instance fields
.field public final synthetic a:Lcom/alqursan/mkcards/MainActivity;


# direct methods
.method public synthetic constructor <init>(Lcom/alqursan/mkcards/MainActivity;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lr0/j;->a:Lcom/alqursan/mkcards/MainActivity;

    return-void
.end method


# virtual methods
.method public final onDismiss(Landroid/content/DialogInterface;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lr0/j;->a:Lcom/alqursan/mkcards/MainActivity;

    invoke-static {v0, p1}, Lcom/alqursan/mkcards/MainActivity;->F(Lcom/alqursan/mkcards/MainActivity;Landroid/content/DialogInterface;)V

    return-void
.end method

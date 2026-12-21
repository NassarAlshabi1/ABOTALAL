.class public final synthetic Lio/flutter/embedding/android/f;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Lio/flutter/embedding/android/KeyEmbedderResponder;

.field public final synthetic c:Lio/flutter/embedding/android/KeyboardMap$KeyPair;

.field public final synthetic d:J

.field public final synthetic e:Landroid/view/KeyEvent;


# direct methods
.method public synthetic constructor <init>(Lio/flutter/embedding/android/KeyEmbedderResponder;Lio/flutter/embedding/android/KeyboardMap$KeyPair;JLandroid/view/KeyEvent;I)V
    .locals 0

    .line 1
    iput p6, p0, Lio/flutter/embedding/android/f;->a:I

    iput-object p1, p0, Lio/flutter/embedding/android/f;->b:Lio/flutter/embedding/android/KeyEmbedderResponder;

    iput-object p2, p0, Lio/flutter/embedding/android/f;->c:Lio/flutter/embedding/android/KeyboardMap$KeyPair;

    iput-wide p3, p0, Lio/flutter/embedding/android/f;->d:J

    iput-object p5, p0, Lio/flutter/embedding/android/f;->e:Landroid/view/KeyEvent;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lio/flutter/embedding/android/f;->a:I

    packed-switch v0, :pswitch_data_0

    iget-wide v0, p0, Lio/flutter/embedding/android/f;->d:J

    iget-object v2, p0, Lio/flutter/embedding/android/f;->e:Landroid/view/KeyEvent;

    iget-object v3, p0, Lio/flutter/embedding/android/f;->b:Lio/flutter/embedding/android/KeyEmbedderResponder;

    iget-object v4, p0, Lio/flutter/embedding/android/f;->c:Lio/flutter/embedding/android/KeyboardMap$KeyPair;

    invoke-static {v3, v4, v0, v1, v2}, Lio/flutter/embedding/android/KeyEmbedderResponder;->a(Lio/flutter/embedding/android/KeyEmbedderResponder;Lio/flutter/embedding/android/KeyboardMap$KeyPair;JLandroid/view/KeyEvent;)V

    return-void

    :pswitch_0
    iget-wide v0, p0, Lio/flutter/embedding/android/f;->d:J

    iget-object v2, p0, Lio/flutter/embedding/android/f;->e:Landroid/view/KeyEvent;

    iget-object v3, p0, Lio/flutter/embedding/android/f;->b:Lio/flutter/embedding/android/KeyEmbedderResponder;

    iget-object v4, p0, Lio/flutter/embedding/android/f;->c:Lio/flutter/embedding/android/KeyboardMap$KeyPair;

    invoke-static {v3, v4, v0, v1, v2}, Lio/flutter/embedding/android/KeyEmbedderResponder;->b(Lio/flutter/embedding/android/KeyEmbedderResponder;Lio/flutter/embedding/android/KeyboardMap$KeyPair;JLandroid/view/KeyEvent;)V

    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
.end method

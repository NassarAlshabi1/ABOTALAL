.class public final synthetic LF/j;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Landroidx/lifecycle/r;


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;)V
    .locals 0

    .line 1
    iput p2, p0, LF/j;->a:I

    iput-object p1, p0, LF/j;->b:Ljava/lang/Object;

    iput-object p3, p0, LF/j;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final d(Landroidx/lifecycle/t;Landroidx/lifecycle/m;)V
    .locals 2

    .line 1
    iget p1, p0, LF/j;->a:I

    .line 2
    .line 3
    packed-switch p1, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, LF/j;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p1, Lb/E;

    .line 9
    .line 10
    iget-object v0, p0, LF/j;->c:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lb/n;

    .line 13
    .line 14
    const-string v1, "$dispatcher"

    .line 15
    .line 16
    invoke-static {p1, v1}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    sget-object v1, Landroidx/lifecycle/m;->ON_CREATE:Landroidx/lifecycle/m;

    .line 20
    .line 21
    if-ne p2, v1, :cond_0

    .line 22
    .line 23
    sget-object p2, Lb/g;->a:Lb/g;

    .line 24
    .line 25
    invoke-virtual {p2, v0}, Lb/g;->a(Landroid/app/Activity;)Landroid/window/OnBackInvokedDispatcher;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    const-string v0, "invoker"

    .line 30
    .line 31
    invoke-static {p2, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    iput-object p2, p1, Lb/E;->e:Landroid/window/OnBackInvokedDispatcher;

    .line 35
    .line 36
    iget-boolean p2, p1, Lb/E;->g:Z

    .line 37
    .line 38
    invoke-virtual {p1, p2}, Lb/E;->d(Z)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void

    .line 42
    :pswitch_0
    iget-object p1, p0, LF/j;->b:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p1, LF/l;

    .line 45
    .line 46
    iget-object v0, p0, LF/j;->c:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, LF/n;

    .line 49
    .line 50
    sget-object v1, Landroidx/lifecycle/m;->ON_DESTROY:Landroidx/lifecycle/m;

    .line 51
    .line 52
    if-ne p2, v1, :cond_1

    .line 53
    .line 54
    invoke-virtual {p1, v0}, LF/l;->a(LF/n;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 59
    .line 60
    .line 61
    :goto_0
    return-void

    .line 62
    nop

    .line 63
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
    .end packed-switch
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    .line 95
    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    .line 108
    .line 109
    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
.end method

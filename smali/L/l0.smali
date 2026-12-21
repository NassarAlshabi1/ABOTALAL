.class public final LL/l0;
.super Ljava/lang/Object;
.source "SourceFile"


# instance fields
.field public final a:Ln1/d;

.field public final b:LB0/a;

.field public final c:LL/u;


# direct methods
.method public constructor <init>(Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ln1/d;

    .line 5
    .line 6
    invoke-direct {p1}, Ln1/d;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, LL/l0;->a:Ln1/d;

    .line 10
    .line 11
    new-instance p1, LB0/a;

    .line 12
    .line 13
    const/4 v0, 0x4

    .line 14
    invoke-direct {p1, v0}, LB0/a;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, LL/l0;->b:LB0/a;

    .line 18
    .line 19
    new-instance p1, LL/k0;

    .line 20
    .line 21
    const/4 v0, 0x2

    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {p1, v0, v1}, LO0/i;-><init>(ILkotlin/coroutines/Continuation;)V

    .line 24
    .line 25
    .line 26
    new-instance v0, LL/u;

    .line 27
    .line 28
    invoke-direct {v0, p1}, LL/u;-><init>(LV0/p;)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, LL/l0;->c:LL/u;

    .line 32
    .line 33
    return-void
    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    .line 60
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method


# virtual methods
.method public final a()Ljava/lang/Integer;
    .locals 2

    .line 1
    iget-object v0, p0, LL/l0;->b:LB0/a;

    .line 2
    .line 3
    iget-object v0, v0, LB0/a;->b:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    new-instance v1, Ljava/lang/Integer;

    .line 12
    .line 13
    invoke-direct {v1, v0}, Ljava/lang/Integer;-><init>(I)V

    .line 14
    .line 15
    .line 16
    return-object v1
    .line 17
    .line 18
    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    .line 60
.end method

.method public final b(LV0/l;LO0/c;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p2, LL/i0;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, LL/i0;

    .line 7
    .line 8
    iget v1, v0, LL/i0;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, LL/i0;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, LL/i0;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, LL/i0;-><init>(LL/l0;LO0/c;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, LL/i0;->c:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {}, LN0/h;->getCOROUTINE_SUSPENDED()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget v2, v0, LL/i0;->e:I

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    const/4 v4, 0x1

    .line 35
    const/4 v5, 0x0

    .line 36
    if-eqz v2, :cond_3

    .line 37
    .line 38
    if-eq v2, v4, :cond_2

    .line 39
    .line 40
    if-ne v2, v3, :cond_1

    .line 41
    .line 42
    iget-object p1, v0, LL/i0;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p1, Ln1/a;

    .line 45
    .line 46
    :try_start_0
    invoke-static {p2}, Lkotlin/a;->b(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    .line 49
    goto :goto_3

    .line 50
    :catchall_0
    move-exception p2

    .line 51
    goto :goto_4

    .line 52
    :cond_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string p2, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {p1, p2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p1

    .line 60
    :cond_2
    iget-object p1, v0, LL/i0;->b:Ln1/d;

    .line 61
    .line 62
    iget-object v2, v0, LL/i0;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v2, LV0/l;

    .line 65
    .line 66
    invoke-static {p2}, Lkotlin/a;->b(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    move-object p2, p1

    .line 70
    move-object p1, v2

    .line 71
    goto :goto_1

    .line 72
    :cond_3
    invoke-static {p2}, Lkotlin/a;->b(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iput-object p1, v0, LL/i0;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iget-object p2, p0, LL/l0;->a:Ln1/d;

    .line 78
    .line 79
    iput-object p2, v0, LL/i0;->b:Ln1/d;

    .line 80
    .line 81
    iput v4, v0, LL/i0;->e:I

    .line 82
    .line 83
    invoke-virtual {p2, v0}, Ln1/d;->c(LO0/c;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    if-ne v2, v1, :cond_4

    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_4
    :goto_1
    :try_start_1
    iput-object p2, v0, LL/i0;->a:Ljava/lang/Object;

    .line 91
    .line 92
    iput-object v5, v0, LL/i0;->b:Ln1/d;

    .line 93
    .line 94
    iput v3, v0, LL/i0;->e:I

    .line 95
    .line 96
    invoke-interface {p1, v0}, LV0/l;->c(Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 100
    if-ne p1, v1, :cond_5

    .line 101
    .line 102
    :goto_2
    return-object v1

    .line 103
    :cond_5
    move-object v6, p2

    .line 104
    move-object p2, p1

    .line 105
    move-object p1, v6

    .line 106
    :goto_3
    check-cast p1, Ln1/d;

    .line 107
    .line 108
    invoke-virtual {p1, v5}, Ln1/d;->e(Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    return-object p2

    .line 112
    :catchall_1
    move-exception p1

    .line 113
    move-object v6, p2

    .line 114
    move-object p2, p1

    .line 115
    move-object p1, v6

    .line 116
    :goto_4
    check-cast p1, Ln1/d;

    .line 117
    .line 118
    invoke-virtual {p1, v5}, Ln1/d;->e(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    throw p2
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

.method public final c(LV0/p;LO0/c;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p2, LL/j0;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, LL/j0;

    .line 7
    .line 8
    iget v1, v0, LL/j0;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, LL/j0;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, LL/j0;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, LL/j0;-><init>(LL/l0;LO0/c;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, LL/j0;->c:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {}, LN0/h;->getCOROUTINE_SUSPENDED()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget v2, v0, LL/j0;->e:I

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    const/4 v4, 0x0

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    iget-boolean p1, v0, LL/j0;->b:Z

    .line 40
    .line 41
    iget-object v0, v0, LL/j0;->a:Ln1/d;

    .line 42
    .line 43
    :try_start_0
    invoke-static {p2}, Lkotlin/a;->b(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :catchall_0
    move-exception p2

    .line 48
    goto :goto_2

    .line 49
    :cond_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 50
    .line 51
    const-string p2, "call to \'resume\' before \'invoke\' with coroutine"

    .line 52
    .line 53
    invoke-direct {p1, p2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p1

    .line 57
    :cond_2
    invoke-static {p2}, Lkotlin/a;->b(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iget-object p2, p0, LL/l0;->a:Ln1/d;

    .line 61
    .line 62
    invoke-virtual {p2}, Ln1/d;->d()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    :try_start_1
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    iput-object p2, v0, LL/j0;->a:Ln1/d;

    .line 71
    .line 72
    iput-boolean v2, v0, LL/j0;->b:Z

    .line 73
    .line 74
    iput v3, v0, LL/j0;->e:I

    .line 75
    .line 76
    invoke-interface {p1, v5, v0}, LV0/p;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 80
    if-ne p1, v1, :cond_3

    .line 81
    .line 82
    return-object v1

    .line 83
    :cond_3
    move-object v0, p2

    .line 84
    move-object p2, p1

    .line 85
    move p1, v2

    .line 86
    :goto_1
    if-eqz p1, :cond_4

    .line 87
    .line 88
    invoke-virtual {v0, v4}, Ln1/d;->e(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :cond_4
    return-object p2

    .line 92
    :catchall_1
    move-exception p1

    .line 93
    move-object v0, p2

    .line 94
    move-object p2, p1

    .line 95
    move p1, v2

    .line 96
    :goto_2
    if-eqz p1, :cond_5

    .line 97
    .line 98
    invoke-virtual {v0, v4}, Ln1/d;->e(Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    :cond_5
    throw p2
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

.class public abstract LN0/g;
.super Ljava/lang/Object;
.source "SourceFile"


# direct methods
.method public static final a(Lkotlin/coroutines/Continuation;)LO0/a;
    .locals 2

    .line 1
    invoke-interface {p0}, Lkotlin/coroutines/Continuation;->getContext()LM0/h;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, LM0/i;->a:LM0/i;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, LN0/e;

    .line 10
    .line 11
    invoke-direct {v0, p0}, LO0/h;-><init>(Lkotlin/coroutines/Continuation;)V

    .line 12
    .line 13
    .line 14
    return-object v0

    .line 15
    :cond_0
    new-instance v1, LN0/f;

    .line 16
    .line 17
    invoke-direct {v1, v0, p0}, LO0/c;-><init>(LM0/h;Lkotlin/coroutines/Continuation;)V

    .line 18
    .line 19
    .line 20
    return-object v1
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

.method public static final createCoroutineUnintercepted(LV0/l;Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;
    .locals 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<T:",
            "Ljava/lang/Object;",
            ">(",
            "LV0/l;",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Lkotlin/coroutines/Continuation<",
            "Lkotlin/Unit;",
            ">;"
        }
    .end annotation

    const-string v0, "<this>"

    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "completion"

    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    instance-of v0, p0, LO0/a;

    if-eqz v0, :cond_0

    .line 2
    check-cast p0, LO0/a;

    invoke-virtual {p0, p1}, LO0/a;->create(Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;

    move-result-object p0

    return-object p0

    .line 3
    :cond_0
    invoke-interface {p1}, Lkotlin/coroutines/Continuation;->getContext()LM0/h;

    move-result-object v0

    .line 4
    sget-object v1, LM0/i;->a:LM0/i;

    if-ne v0, v1, :cond_1

    .line 5
    new-instance v0, LN0/a;

    invoke-direct {v0, p0, p1}, LN0/a;-><init>(LV0/l;Lkotlin/coroutines/Continuation;)V

    return-object v0

    .line 6
    :cond_1
    new-instance v1, LN0/b;

    invoke-direct {v1, p1, v0, p0}, LN0/b;-><init>(Lkotlin/coroutines/Continuation;LM0/h;LV0/l;)V

    return-object v1
.end method

.method public static createCoroutineUnintercepted(LV0/p;Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;
    .locals 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<R:",
            "Ljava/lang/Object;",
            "T:",
            "Ljava/lang/Object;",
            ">(",
            "LV0/p;",
            "TR;",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Lkotlin/coroutines/Continuation<",
            "Lkotlin/Unit;",
            ">;"
        }
    .end annotation

    const-string v0, "<this>"

    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "completion"

    invoke-static {p2, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    instance-of v0, p0, LO0/a;

    if-eqz v0, :cond_0

    .line 8
    check-cast p0, LO0/a;

    invoke-virtual {p0, p1, p2}, LO0/a;->create(Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;

    move-result-object p0

    return-object p0

    .line 9
    :cond_0
    invoke-interface {p2}, Lkotlin/coroutines/Continuation;->getContext()LM0/h;

    move-result-object v0

    .line 10
    sget-object v1, LM0/i;->a:LM0/i;

    if-ne v0, v1, :cond_1

    .line 11
    new-instance v0, LN0/c;

    invoke-direct {v0, p0, p1, p2}, LN0/c;-><init>(LV0/p;Ljava/lang/Object;Lkotlin/coroutines/Continuation;)V

    return-object v0

    .line 12
    :cond_1
    new-instance v1, LN0/d;

    invoke-direct {v1, p2, v0, p0, p1}, LN0/d;-><init>(Lkotlin/coroutines/Continuation;LM0/h;LV0/p;Ljava/lang/Object;)V

    return-object v1
.end method

.method public static intercepted(Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<T:",
            "Ljava/lang/Object;",
            ">(",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Lkotlin/coroutines/Continuation<",
            "TT;>;"
        }
    .end annotation

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    instance-of v0, p0, LO0/c;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, LO0/c;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :goto_0
    if-eqz v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {v0}, LO0/c;->intercepted()Lkotlin/coroutines/Continuation;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    return-object v0

    .line 25
    :cond_2
    :goto_1
    return-object p0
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

.method public static final wrapWithContinuationImpl(LV0/l;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<T:",
            "Ljava/lang/Object;",
            ">(",
            "LV0/l;",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Ljava/lang/Object;"
        }
    .end annotation

    const-string v0, "<this>"

    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "completion"

    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-static {p1}, LN0/g;->a(Lkotlin/coroutines/Continuation;)LO0/a;

    move-result-object p1

    const/4 v0, 0x1

    .line 2
    invoke-static {v0, p0}, LW0/s;->a(ILjava/lang/Object;)V

    invoke-interface {p0, p1}, LV0/l;->c(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

.method public static wrapWithContinuationImpl(LV0/p;Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<R:",
            "Ljava/lang/Object;",
            "T:",
            "Ljava/lang/Object;",
            ">(",
            "LV0/p;",
            "TR;",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Ljava/lang/Object;"
        }
    .end annotation

    const-string v0, "<this>"

    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "completion"

    invoke-static {p2, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 3
    invoke-static {p2}, LN0/g;->a(Lkotlin/coroutines/Continuation;)LO0/a;

    move-result-object p2

    const/4 v0, 0x2

    .line 4
    invoke-static {v0, p0}, LW0/s;->a(ILjava/lang/Object;)V

    invoke-interface {p0, p1, p2}, LV0/p;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

.method public static final wrapWithContinuationImpl(LV0/q;Ljava/lang/Object;Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<R:",
            "Ljava/lang/Object;",
            "P:",
            "Ljava/lang/Object;",
            "T:",
            "Ljava/lang/Object;",
            ">(",
            "LV0/q;",
            "TR;TP;",
            "Lkotlin/coroutines/Continuation<",
            "-TT;>;)",
            "Ljava/lang/Object;"
        }
    .end annotation

    const-string v0, "<this>"

    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "completion"

    invoke-static {p3, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 5
    invoke-static {p3}, LN0/g;->a(Lkotlin/coroutines/Continuation;)LO0/a;

    move-result-object p3

    const/4 v0, 0x3

    .line 6
    invoke-static {v0, p0}, LW0/s;->a(ILjava/lang/Object;)V

    invoke-interface {p0, p1, p2, p3}, LV0/q;->d(Ljava/lang/Object;Ljava/lang/Object;LO0/a;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

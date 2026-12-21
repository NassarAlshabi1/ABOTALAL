.class public final LY/h;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Ljava/util/Comparator;


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 5

    .line 1
    check-cast p1, LY/j;

    .line 2
    .line 3
    check-cast p2, LY/j;

    .line 4
    .line 5
    iget-object v0, p1, LY/j;->d:Landroidx/recyclerview/widget/RecyclerView;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x1

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    move v3, v2

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v3, v1

    .line 14
    :goto_0
    iget-object v4, p2, LY/j;->d:Landroidx/recyclerview/widget/RecyclerView;

    .line 15
    .line 16
    if-nez v4, :cond_1

    .line 17
    .line 18
    move v4, v2

    .line 19
    goto :goto_1

    .line 20
    :cond_1
    move v4, v1

    .line 21
    :goto_1
    if-eq v3, v4, :cond_2

    .line 22
    .line 23
    if-nez v0, :cond_3

    .line 24
    .line 25
    goto :goto_2

    .line 26
    :cond_2
    iget-boolean v0, p1, LY/j;->a:Z

    .line 27
    .line 28
    iget-boolean v3, p2, LY/j;->a:Z

    .line 29
    .line 30
    if-eq v0, v3, :cond_5

    .line 31
    .line 32
    if-eqz v0, :cond_4

    .line 33
    .line 34
    :cond_3
    const/4 p1, -0x1

    .line 35
    return p1

    .line 36
    :cond_4
    :goto_2
    return v2

    .line 37
    :cond_5
    iget v0, p2, LY/j;->b:I

    .line 38
    .line 39
    iget v2, p1, LY/j;->b:I

    .line 40
    .line 41
    sub-int/2addr v0, v2

    .line 42
    if-eqz v0, :cond_6

    .line 43
    .line 44
    return v0

    .line 45
    :cond_6
    iget p1, p1, LY/j;->c:I

    .line 46
    .line 47
    iget p2, p2, LY/j;->c:I

    .line 48
    .line 49
    sub-int/2addr p1, p2

    .line 50
    if-eqz p1, :cond_7

    .line 51
    .line 52
    return p1

    .line 53
    :cond_7
    return v1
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

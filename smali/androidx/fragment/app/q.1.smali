.class public final Landroidx/fragment/app/q;
.super Ljava/lang/Object;
.source "SourceFile"


# instance fields
.field public final a:Landroid/view/ViewGroup;

.field public final b:Ljava/util/ArrayList;

.field public final c:Ljava/util/ArrayList;

.field public d:Z

.field public e:Z


# direct methods
.method public constructor <init>(Landroid/view/ViewGroup;)V
    .locals 1

    .line 1
    const-string v0, "container"

    .line 2
    .line 3
    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 10
    .line 11
    new-instance p1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 17
    .line 18
    new-instance p1, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 24
    .line 25
    return-void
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

.method public static f(Lr/e;Landroid/view/View;)V
    .locals 4

    .line 1
    sget-object v0, LF/H;->a:Ljava/lang/reflect/Field;

    .line 2
    .line 3
    invoke-static {p1}, LF/A;->c(Landroid/view/View;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0, p1}, Lr/j;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 13
    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    check-cast p1, Landroid/view/ViewGroup;

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    const/4 v1, 0x0

    .line 23
    :goto_0
    if-ge v1, v0, :cond_2

    .line 24
    .line 25
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-nez v3, :cond_1

    .line 34
    .line 35
    invoke-static {p0, v2}, Landroidx/fragment/app/q;->f(Lr/e;Landroid/view/View;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    return-void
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

.method public static final j(Landroid/view/ViewGroup;Landroidx/fragment/app/b0;)Landroidx/fragment/app/q;
    .locals 2

    .line 1
    const-string v0, "container"

    .line 2
    .line 3
    invoke-static {p0, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "fragmentManager"

    .line 7
    .line 8
    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Landroidx/fragment/app/b0;->I()LE1/b;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const-string v0, "fragmentManager.specialEffectsControllerFactory"

    .line 16
    .line 17
    invoke-static {p1, v0}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const p1, 0x7f0800ae

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, p1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    instance-of v1, v0, Landroidx/fragment/app/q;

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    check-cast v0, Landroidx/fragment/app/q;

    .line 32
    .line 33
    return-object v0

    .line 34
    :cond_0
    new-instance v0, Landroidx/fragment/app/q;

    .line 35
    .line 36
    invoke-direct {v0, p0}, Landroidx/fragment/app/q;-><init>(Landroid/view/ViewGroup;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0, p1, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-object v0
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

.method public static m(Lr/e;Ljava/util/Collection;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lr/e;->entrySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroidx/datastore/preferences/protobuf/a0;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroidx/datastore/preferences/protobuf/a0;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :cond_0
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/util/Map$Entry;

    .line 22
    .line 23
    const-string v1, "entry"

    .line 24
    .line 25
    invoke-static {v0, v1}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Landroid/view/View;

    .line 33
    .line 34
    sget-object v1, LF/H;->a:Ljava/lang/reflect/Field;

    .line 35
    .line 36
    invoke-static {v0}, LF/A;->c(Landroid/view/View;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-static {p1, v0}, LL0/i;->X(Ljava/lang/Iterable;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-nez v0, :cond_0

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->remove()V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    return-void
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


# virtual methods
.method public final a(Landroidx/fragment/app/x0;)V
    .locals 3

    .line 1
    const-string v0, "operation"

    .line 2
    .line 3
    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p1, Landroidx/fragment/app/x0;->i:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget v0, p1, Landroidx/fragment/app/x0;->a:I

    .line 11
    .line 12
    iget-object v1, p1, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 13
    .line 14
    invoke-virtual {v1}, Landroidx/fragment/app/C;->requireView()Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const-string v2, "operation.fragment.requireView()"

    .line 19
    .line 20
    invoke-static {v1, v2}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v2, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 24
    .line 25
    invoke-static {v0, v1, v2}, LC1/b;->c(ILandroid/view/View;Landroid/view/ViewGroup;)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-boolean v0, p1, Landroidx/fragment/app/x0;->i:Z

    .line 30
    .line 31
    :cond_0
    return-void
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

.method public final b(Ljava/util/ArrayList;Z)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v14, p2

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v15, 0x0

    .line 12
    move v3, v15

    .line 13
    :cond_0
    :goto_0
    const-string v4, "Unknown visibility "

    .line 14
    .line 15
    const/16 v5, 0x8

    .line 16
    .line 17
    const/4 v6, 0x4

    .line 18
    const/4 v7, 0x0

    .line 19
    const-string v8, "operation.fragment.mView"

    .line 20
    .line 21
    const/4 v9, 0x2

    .line 22
    if-ge v3, v2, :cond_4

    .line 23
    .line 24
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v11

    .line 28
    add-int/lit8 v3, v3, 0x1

    .line 29
    .line 30
    move-object v12, v11

    .line 31
    check-cast v12, Landroidx/fragment/app/x0;

    .line 32
    .line 33
    iget-object v13, v12, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 34
    .line 35
    iget-object v13, v13, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 36
    .line 37
    invoke-static {v13, v8}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v13}, Landroid/view/View;->getAlpha()F

    .line 41
    .line 42
    .line 43
    move-result v16

    .line 44
    cmpg-float v16, v16, v7

    .line 45
    .line 46
    if-nez v16, :cond_1

    .line 47
    .line 48
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 49
    .line 50
    .line 51
    move-result v16

    .line 52
    if-nez v16, :cond_1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 56
    .line 57
    .line 58
    move-result v13

    .line 59
    if-eqz v13, :cond_3

    .line 60
    .line 61
    if-eq v13, v6, :cond_0

    .line 62
    .line 63
    if-ne v13, v5, :cond_2

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 67
    .line 68
    invoke-static {v13, v4}, LC1/b;->d(ILjava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v1

    .line 76
    :cond_3
    iget v12, v12, Landroidx/fragment/app/x0;->a:I

    .line 77
    .line 78
    if-eq v12, v9, :cond_0

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_4
    const/4 v11, 0x0

    .line 82
    :goto_1
    move-object v3, v11

    .line 83
    check-cast v3, Landroidx/fragment/app/x0;

    .line 84
    .line 85
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->listIterator(I)Ljava/util/ListIterator;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    :cond_5
    invoke-interface {v2}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 94
    .line 95
    .line 96
    move-result v11

    .line 97
    if-eqz v11, :cond_9

    .line 98
    .line 99
    invoke-interface {v2}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v11

    .line 103
    move-object v12, v11

    .line 104
    check-cast v12, Landroidx/fragment/app/x0;

    .line 105
    .line 106
    iget-object v13, v12, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 107
    .line 108
    iget-object v13, v13, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 109
    .line 110
    invoke-static {v13, v8}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v13}, Landroid/view/View;->getAlpha()F

    .line 114
    .line 115
    .line 116
    move-result v16

    .line 117
    cmpg-float v16, v16, v7

    .line 118
    .line 119
    if-nez v16, :cond_6

    .line 120
    .line 121
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 122
    .line 123
    .line 124
    move-result v16

    .line 125
    if-nez v16, :cond_6

    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_6
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 129
    .line 130
    .line 131
    move-result v13

    .line 132
    if-eqz v13, :cond_5

    .line 133
    .line 134
    if-eq v13, v6, :cond_8

    .line 135
    .line 136
    if-ne v13, v5, :cond_7

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_7
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 140
    .line 141
    invoke-static {v13, v4}, LC1/b;->d(ILjava/lang/String;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    throw v1

    .line 149
    :cond_8
    :goto_2
    iget v12, v12, Landroidx/fragment/app/x0;->a:I

    .line 150
    .line 151
    if-ne v12, v9, :cond_5

    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_9
    const/4 v11, 0x0

    .line 155
    :goto_3
    move-object v4, v11

    .line 156
    check-cast v4, Landroidx/fragment/app/x0;

    .line 157
    .line 158
    invoke-static {v9}, Landroidx/fragment/app/b0;->J(I)Z

    .line 159
    .line 160
    .line 161
    move-result v2

    .line 162
    if-eqz v2, :cond_a

    .line 163
    .line 164
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    :cond_a
    new-instance v2, Ljava/util/ArrayList;

    .line 171
    .line 172
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 173
    .line 174
    .line 175
    new-instance v5, Ljava/util/ArrayList;

    .line 176
    .line 177
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 178
    .line 179
    .line 180
    invoke-static {v1}, LL0/i;->d0(Ljava/util/List;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v6

    .line 184
    check-cast v6, Landroidx/fragment/app/x0;

    .line 185
    .line 186
    iget-object v6, v6, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 187
    .line 188
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 189
    .line 190
    .line 191
    move-result v7

    .line 192
    move v8, v15

    .line 193
    :goto_4
    if-ge v8, v7, :cond_b

    .line 194
    .line 195
    invoke-virtual {v1, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v11

    .line 199
    add-int/lit8 v8, v8, 0x1

    .line 200
    .line 201
    check-cast v11, Landroidx/fragment/app/x0;

    .line 202
    .line 203
    iget-object v11, v11, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 204
    .line 205
    iget-object v11, v11, Landroidx/fragment/app/C;->mAnimationInfo:Landroidx/fragment/app/z;

    .line 206
    .line 207
    iget-object v12, v6, Landroidx/fragment/app/C;->mAnimationInfo:Landroidx/fragment/app/z;

    .line 208
    .line 209
    iget v13, v12, Landroidx/fragment/app/z;->b:I

    .line 210
    .line 211
    iput v13, v11, Landroidx/fragment/app/z;->b:I

    .line 212
    .line 213
    iget v13, v12, Landroidx/fragment/app/z;->c:I

    .line 214
    .line 215
    iput v13, v11, Landroidx/fragment/app/z;->c:I

    .line 216
    .line 217
    iget v13, v12, Landroidx/fragment/app/z;->d:I

    .line 218
    .line 219
    iput v13, v11, Landroidx/fragment/app/z;->d:I

    .line 220
    .line 221
    iget v12, v12, Landroidx/fragment/app/z;->e:I

    .line 222
    .line 223
    iput v12, v11, Landroidx/fragment/app/z;->e:I

    .line 224
    .line 225
    goto :goto_4

    .line 226
    :cond_b
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    move v7, v15

    .line 231
    :goto_5
    const/4 v8, 0x1

    .line 232
    if-ge v7, v6, :cond_e

    .line 233
    .line 234
    invoke-virtual {v1, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v11

    .line 238
    add-int/lit8 v7, v7, 0x1

    .line 239
    .line 240
    check-cast v11, Landroidx/fragment/app/x0;

    .line 241
    .line 242
    new-instance v12, Landroidx/fragment/app/g;

    .line 243
    .line 244
    invoke-direct {v12, v11, v14}, Landroidx/fragment/app/g;-><init>(Landroidx/fragment/app/x0;Z)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v2, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 248
    .line 249
    .line 250
    new-instance v12, Landroidx/fragment/app/p;

    .line 251
    .line 252
    if-eqz v14, :cond_d

    .line 253
    .line 254
    if-ne v11, v3, :cond_c

    .line 255
    .line 256
    :goto_6
    move v13, v8

    .line 257
    goto :goto_7

    .line 258
    :cond_c
    move v13, v15

    .line 259
    goto :goto_7

    .line 260
    :cond_d
    if-ne v11, v4, :cond_c

    .line 261
    .line 262
    goto :goto_6

    .line 263
    :goto_7
    invoke-direct {v12, v11, v14, v13}, Landroidx/fragment/app/p;-><init>(Landroidx/fragment/app/x0;ZZ)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v5, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    new-instance v12, Landroidx/fragment/app/v0;

    .line 270
    .line 271
    invoke-direct {v12, v0, v11, v8}, Landroidx/fragment/app/v0;-><init>(Landroidx/fragment/app/q;Landroidx/fragment/app/x0;I)V

    .line 272
    .line 273
    .line 274
    iget-object v8, v11, Landroidx/fragment/app/x0;->d:Ljava/util/ArrayList;

    .line 275
    .line 276
    invoke-virtual {v8, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 277
    .line 278
    .line 279
    goto :goto_5

    .line 280
    :cond_e
    new-instance v1, Ljava/util/ArrayList;

    .line 281
    .line 282
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 286
    .line 287
    .line 288
    move-result v6

    .line 289
    move v7, v15

    .line 290
    :cond_f
    :goto_8
    if-ge v7, v6, :cond_10

    .line 291
    .line 292
    invoke-virtual {v5, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v11

    .line 296
    add-int/lit8 v7, v7, 0x1

    .line 297
    .line 298
    move-object v12, v11

    .line 299
    check-cast v12, Landroidx/fragment/app/p;

    .line 300
    .line 301
    invoke-virtual {v12}, Landroidx/fragment/app/l;->a()Z

    .line 302
    .line 303
    .line 304
    move-result v12

    .line 305
    if-nez v12, :cond_f

    .line 306
    .line 307
    invoke-virtual {v1, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 308
    .line 309
    .line 310
    goto :goto_8

    .line 311
    :cond_10
    new-instance v5, Ljava/util/ArrayList;

    .line 312
    .line 313
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 317
    .line 318
    .line 319
    move-result v6

    .line 320
    move v7, v15

    .line 321
    :cond_11
    :goto_9
    if-ge v7, v6, :cond_12

    .line 322
    .line 323
    invoke-virtual {v1, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v11

    .line 327
    add-int/lit8 v7, v7, 0x1

    .line 328
    .line 329
    move-object v12, v11

    .line 330
    check-cast v12, Landroidx/fragment/app/p;

    .line 331
    .line 332
    invoke-virtual {v12}, Landroidx/fragment/app/p;->b()Landroidx/fragment/app/s0;

    .line 333
    .line 334
    .line 335
    move-result-object v12

    .line 336
    if-eqz v12, :cond_11

    .line 337
    .line 338
    invoke-virtual {v5, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 339
    .line 340
    .line 341
    goto :goto_9

    .line 342
    :cond_12
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 343
    .line 344
    .line 345
    move-result v1

    .line 346
    move v7, v15

    .line 347
    const/4 v6, 0x0

    .line 348
    :goto_a
    if-ge v7, v1, :cond_15

    .line 349
    .line 350
    invoke-virtual {v5, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v11

    .line 354
    add-int/lit8 v7, v7, 0x1

    .line 355
    .line 356
    check-cast v11, Landroidx/fragment/app/p;

    .line 357
    .line 358
    invoke-virtual {v11}, Landroidx/fragment/app/p;->b()Landroidx/fragment/app/s0;

    .line 359
    .line 360
    .line 361
    move-result-object v12

    .line 362
    if-eqz v6, :cond_14

    .line 363
    .line 364
    if-ne v12, v6, :cond_13

    .line 365
    .line 366
    goto :goto_b

    .line 367
    :cond_13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 368
    .line 369
    const-string v2, "Mixing framework transitions and AndroidX transitions is not allowed. Fragment "

    .line 370
    .line 371
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    iget-object v2, v11, Landroidx/fragment/app/l;->a:Landroidx/fragment/app/x0;

    .line 375
    .line 376
    iget-object v2, v2, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 377
    .line 378
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    const-string v2, " returned Transition "

    .line 382
    .line 383
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 384
    .line 385
    .line 386
    iget-object v2, v11, Landroidx/fragment/app/p;->b:Ljava/lang/Object;

    .line 387
    .line 388
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 389
    .line 390
    .line 391
    const-string v2, " which uses a different Transition type than other Fragments."

    .line 392
    .line 393
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 394
    .line 395
    .line 396
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 397
    .line 398
    .line 399
    move-result-object v1

    .line 400
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 401
    .line 402
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    invoke-direct {v2, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    throw v2

    .line 410
    :cond_14
    :goto_b
    move-object v6, v12

    .line 411
    goto :goto_a

    .line 412
    :cond_15
    if-nez v6, :cond_16

    .line 413
    .line 414
    move-object/from16 v20, v2

    .line 415
    .line 416
    move v15, v8

    .line 417
    move/from16 v18, v9

    .line 418
    .line 419
    goto/16 :goto_19

    .line 420
    .line 421
    :cond_16
    new-instance v7, Ljava/util/ArrayList;

    .line 422
    .line 423
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 424
    .line 425
    .line 426
    move v1, v8

    .line 427
    new-instance v8, Ljava/util/ArrayList;

    .line 428
    .line 429
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 430
    .line 431
    .line 432
    move v11, v9

    .line 433
    new-instance v9, Lr/e;

    .line 434
    .line 435
    invoke-direct {v9, v15}, Lr/j;-><init>(I)V

    .line 436
    .line 437
    .line 438
    new-instance v12, Ljava/util/ArrayList;

    .line 439
    .line 440
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 441
    .line 442
    .line 443
    new-instance v13, Ljava/util/ArrayList;

    .line 444
    .line 445
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 446
    .line 447
    .line 448
    move-object/from16 v16, v12

    .line 449
    .line 450
    new-instance v12, Lr/e;

    .line 451
    .line 452
    invoke-direct {v12, v15}, Lr/j;-><init>(I)V

    .line 453
    .line 454
    .line 455
    move-object/from16 v17, v13

    .line 456
    .line 457
    new-instance v13, Lr/e;

    .line 458
    .line 459
    invoke-direct {v13, v15}, Lr/j;-><init>(I)V

    .line 460
    .line 461
    .line 462
    move/from16 p1, v1

    .line 463
    .line 464
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 465
    .line 466
    .line 467
    move-result v1

    .line 468
    move/from16 v18, v11

    .line 469
    .line 470
    move-object/from16 v11, v17

    .line 471
    .line 472
    :goto_c
    const/16 v17, 0x0

    .line 473
    .line 474
    :goto_d
    if-ge v15, v1, :cond_24

    .line 475
    .line 476
    invoke-virtual {v5, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object v19

    .line 480
    add-int/lit8 v15, v15, 0x1

    .line 481
    .line 482
    move-object/from16 v10, v19

    .line 483
    .line 484
    check-cast v10, Landroidx/fragment/app/p;

    .line 485
    .line 486
    iget-object v10, v10, Landroidx/fragment/app/p;->d:Ljava/lang/Object;

    .line 487
    .line 488
    if-eqz v10, :cond_23

    .line 489
    .line 490
    if-eqz v3, :cond_23

    .line 491
    .line 492
    move/from16 v19, v1

    .line 493
    .line 494
    iget-object v1, v3, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 495
    .line 496
    if-eqz v4, :cond_22

    .line 497
    .line 498
    iget-object v11, v4, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 499
    .line 500
    invoke-virtual {v6, v10}, Landroidx/fragment/app/s0;->f(Ljava/lang/Object;)Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object v10

    .line 504
    invoke-virtual {v6, v10}, Landroidx/fragment/app/s0;->s(Ljava/lang/Object;)Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v10

    .line 508
    move-object/from16 v20, v2

    .line 509
    .line 510
    invoke-virtual {v11}, Landroidx/fragment/app/C;->getSharedElementSourceNames()Ljava/util/ArrayList;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    move-object/from16 v21, v6

    .line 515
    .line 516
    const-string v6, "lastIn.fragment.sharedElementSourceNames"

    .line 517
    .line 518
    invoke-static {v2, v6}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v1}, Landroidx/fragment/app/C;->getSharedElementSourceNames()Ljava/util/ArrayList;

    .line 522
    .line 523
    .line 524
    move-result-object v6

    .line 525
    move-object/from16 v22, v7

    .line 526
    .line 527
    const-string v7, "firstOut.fragment.sharedElementSourceNames"

    .line 528
    .line 529
    invoke-static {v6, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    invoke-virtual {v1}, Landroidx/fragment/app/C;->getSharedElementTargetNames()Ljava/util/ArrayList;

    .line 533
    .line 534
    .line 535
    move-result-object v7

    .line 536
    move-object/from16 v23, v8

    .line 537
    .line 538
    const-string v8, "firstOut.fragment.sharedElementTargetNames"

    .line 539
    .line 540
    invoke-static {v7, v8}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 541
    .line 542
    .line 543
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 544
    .line 545
    .line 546
    move-result v8

    .line 547
    move/from16 v24, v15

    .line 548
    .line 549
    const/4 v14, 0x0

    .line 550
    :goto_e
    const/4 v15, -0x1

    .line 551
    if-ge v14, v8, :cond_18

    .line 552
    .line 553
    move/from16 v16, v8

    .line 554
    .line 555
    invoke-virtual {v7, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    move-result-object v8

    .line 559
    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    .line 560
    .line 561
    .line 562
    move-result v8

    .line 563
    if-eq v8, v15, :cond_17

    .line 564
    .line 565
    invoke-virtual {v6, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v15

    .line 569
    invoke-virtual {v2, v8, v15}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 570
    .line 571
    .line 572
    :cond_17
    add-int/lit8 v14, v14, 0x1

    .line 573
    .line 574
    move/from16 v8, v16

    .line 575
    .line 576
    goto :goto_e

    .line 577
    :cond_18
    invoke-virtual {v11}, Landroidx/fragment/app/C;->getSharedElementTargetNames()Ljava/util/ArrayList;

    .line 578
    .line 579
    .line 580
    move-result-object v6

    .line 581
    const-string v7, "lastIn.fragment.sharedElementTargetNames"

    .line 582
    .line 583
    invoke-static {v6, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 584
    .line 585
    .line 586
    if-nez p2, :cond_19

    .line 587
    .line 588
    invoke-virtual {v1}, Landroidx/fragment/app/C;->getExitTransitionCallback()Lv/k;

    .line 589
    .line 590
    .line 591
    invoke-virtual {v11}, Landroidx/fragment/app/C;->getEnterTransitionCallback()Lv/k;

    .line 592
    .line 593
    .line 594
    new-instance v7, LK0/d;

    .line 595
    .line 596
    const/4 v8, 0x0

    .line 597
    invoke-direct {v7, v8, v8}, LK0/d;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    goto :goto_f

    .line 601
    :cond_19
    const/4 v8, 0x0

    .line 602
    invoke-virtual {v1}, Landroidx/fragment/app/C;->getEnterTransitionCallback()Lv/k;

    .line 603
    .line 604
    .line 605
    invoke-virtual {v11}, Landroidx/fragment/app/C;->getExitTransitionCallback()Lv/k;

    .line 606
    .line 607
    .line 608
    new-instance v7, LK0/d;

    .line 609
    .line 610
    invoke-direct {v7, v8, v8}, LK0/d;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 611
    .line 612
    .line 613
    :goto_f
    iget-object v14, v7, LK0/d;->a:Ljava/lang/Object;

    .line 614
    .line 615
    if-nez v14, :cond_21

    .line 616
    .line 617
    iget-object v7, v7, LK0/d;->b:Ljava/lang/Object;

    .line 618
    .line 619
    if-nez v7, :cond_20

    .line 620
    .line 621
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 622
    .line 623
    .line 624
    move-result v7

    .line 625
    const/4 v14, 0x0

    .line 626
    :goto_10
    if-ge v14, v7, :cond_1a

    .line 627
    .line 628
    invoke-virtual {v2, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v8

    .line 632
    const-string v15, "exitingNames[i]"

    .line 633
    .line 634
    invoke-static {v8, v15}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 635
    .line 636
    .line 637
    check-cast v8, Ljava/lang/String;

    .line 638
    .line 639
    invoke-virtual {v6, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v15

    .line 643
    move/from16 v17, v7

    .line 644
    .line 645
    const-string v7, "enteringNames[i]"

    .line 646
    .line 647
    invoke-static {v15, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 648
    .line 649
    .line 650
    check-cast v15, Ljava/lang/String;

    .line 651
    .line 652
    invoke-virtual {v9, v8, v15}, Lr/j;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 653
    .line 654
    .line 655
    add-int/lit8 v14, v14, 0x1

    .line 656
    .line 657
    move/from16 v7, v17

    .line 658
    .line 659
    const/4 v8, 0x0

    .line 660
    const/4 v15, -0x1

    .line 661
    goto :goto_10

    .line 662
    :cond_1a
    invoke-static/range {v18 .. v18}, Landroidx/fragment/app/b0;->J(I)Z

    .line 663
    .line 664
    .line 665
    move-result v7

    .line 666
    if-eqz v7, :cond_1c

    .line 667
    .line 668
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 669
    .line 670
    .line 671
    move-result v7

    .line 672
    const/4 v8, 0x0

    .line 673
    :goto_11
    if-ge v8, v7, :cond_1b

    .line 674
    .line 675
    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 676
    .line 677
    .line 678
    move-result-object v14

    .line 679
    add-int/lit8 v8, v8, 0x1

    .line 680
    .line 681
    check-cast v14, Ljava/lang/String;

    .line 682
    .line 683
    goto :goto_11

    .line 684
    :cond_1b
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 685
    .line 686
    .line 687
    move-result v7

    .line 688
    const/4 v8, 0x0

    .line 689
    :goto_12
    if-ge v8, v7, :cond_1c

    .line 690
    .line 691
    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v14

    .line 695
    add-int/lit8 v8, v8, 0x1

    .line 696
    .line 697
    check-cast v14, Ljava/lang/String;

    .line 698
    .line 699
    goto :goto_12

    .line 700
    :cond_1c
    iget-object v1, v1, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 701
    .line 702
    const-string v7, "firstOut.fragment.mView"

    .line 703
    .line 704
    invoke-static {v1, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 705
    .line 706
    .line 707
    invoke-static {v12, v1}, Landroidx/fragment/app/q;->f(Lr/e;Landroid/view/View;)V

    .line 708
    .line 709
    .line 710
    invoke-virtual {v12, v2}, Lr/e;->l(Ljava/util/Collection;)Z

    .line 711
    .line 712
    .line 713
    invoke-virtual {v12}, Lr/e;->keySet()Ljava/util/Set;

    .line 714
    .line 715
    .line 716
    move-result-object v1

    .line 717
    invoke-virtual {v9, v1}, Lr/e;->l(Ljava/util/Collection;)Z

    .line 718
    .line 719
    .line 720
    iget-object v1, v11, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 721
    .line 722
    const-string v7, "lastIn.fragment.mView"

    .line 723
    .line 724
    invoke-static {v1, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 725
    .line 726
    .line 727
    invoke-static {v13, v1}, Landroidx/fragment/app/q;->f(Lr/e;Landroid/view/View;)V

    .line 728
    .line 729
    .line 730
    invoke-virtual {v13, v6}, Lr/e;->l(Ljava/util/Collection;)Z

    .line 731
    .line 732
    .line 733
    invoke-virtual {v9}, Lr/e;->values()Ljava/util/Collection;

    .line 734
    .line 735
    .line 736
    move-result-object v1

    .line 737
    invoke-virtual {v13, v1}, Lr/e;->l(Ljava/util/Collection;)Z

    .line 738
    .line 739
    .line 740
    sget-object v1, Landroidx/fragment/app/l0;->a:Landroidx/fragment/app/q0;

    .line 741
    .line 742
    iget v1, v9, Lr/j;->c:I

    .line 743
    .line 744
    add-int/lit8 v1, v1, -0x1

    .line 745
    .line 746
    const/4 v7, -0x1

    .line 747
    :goto_13
    if-ge v7, v1, :cond_1e

    .line 748
    .line 749
    invoke-virtual {v9, v1}, Lr/j;->i(I)Ljava/lang/Object;

    .line 750
    .line 751
    .line 752
    move-result-object v8

    .line 753
    check-cast v8, Ljava/lang/String;

    .line 754
    .line 755
    invoke-virtual {v13, v8}, Lr/j;->containsKey(Ljava/lang/Object;)Z

    .line 756
    .line 757
    .line 758
    move-result v8

    .line 759
    if-nez v8, :cond_1d

    .line 760
    .line 761
    invoke-virtual {v9, v1}, Lr/j;->g(I)Ljava/lang/Object;

    .line 762
    .line 763
    .line 764
    :cond_1d
    add-int/lit8 v1, v1, -0x1

    .line 765
    .line 766
    goto :goto_13

    .line 767
    :cond_1e
    invoke-virtual {v9}, Lr/e;->keySet()Ljava/util/Set;

    .line 768
    .line 769
    .line 770
    move-result-object v1

    .line 771
    invoke-static {v12, v1}, Landroidx/fragment/app/q;->m(Lr/e;Ljava/util/Collection;)V

    .line 772
    .line 773
    .line 774
    invoke-virtual {v9}, Lr/e;->values()Ljava/util/Collection;

    .line 775
    .line 776
    .line 777
    move-result-object v1

    .line 778
    invoke-static {v13, v1}, Landroidx/fragment/app/q;->m(Lr/e;Ljava/util/Collection;)V

    .line 779
    .line 780
    .line 781
    invoke-virtual {v9}, Lr/j;->isEmpty()Z

    .line 782
    .line 783
    .line 784
    move-result v1

    .line 785
    if-eqz v1, :cond_1f

    .line 786
    .line 787
    new-instance v1, Ljava/lang/StringBuilder;

    .line 788
    .line 789
    const-string v7, "Ignoring shared elements transition "

    .line 790
    .line 791
    invoke-direct {v1, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 792
    .line 793
    .line 794
    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 795
    .line 796
    .line 797
    const-string v7, " between "

    .line 798
    .line 799
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 800
    .line 801
    .line 802
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 803
    .line 804
    .line 805
    const-string v7, " and "

    .line 806
    .line 807
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 808
    .line 809
    .line 810
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 811
    .line 812
    .line 813
    const-string v7, " as there are no matching elements in both the entering and exiting fragment. In order to run a SharedElementTransition, both fragments involved must have the element."

    .line 814
    .line 815
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 816
    .line 817
    .line 818
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 819
    .line 820
    .line 821
    move-result-object v1

    .line 822
    const-string v7, "FragmentManager"

    .line 823
    .line 824
    invoke-static {v7, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 825
    .line 826
    .line 827
    invoke-virtual/range {v22 .. v22}, Ljava/util/ArrayList;->clear()V

    .line 828
    .line 829
    .line 830
    invoke-virtual/range {v23 .. v23}, Ljava/util/ArrayList;->clear()V

    .line 831
    .line 832
    .line 833
    move/from16 v14, p2

    .line 834
    .line 835
    move-object v11, v2

    .line 836
    move-object/from16 v16, v6

    .line 837
    .line 838
    move/from16 v1, v19

    .line 839
    .line 840
    move-object/from16 v2, v20

    .line 841
    .line 842
    move-object/from16 v6, v21

    .line 843
    .line 844
    move-object/from16 v7, v22

    .line 845
    .line 846
    move-object/from16 v8, v23

    .line 847
    .line 848
    move/from16 v15, v24

    .line 849
    .line 850
    goto/16 :goto_c

    .line 851
    .line 852
    :cond_1f
    move/from16 v14, p2

    .line 853
    .line 854
    move-object v11, v2

    .line 855
    move-object/from16 v16, v6

    .line 856
    .line 857
    move-object/from16 v17, v10

    .line 858
    .line 859
    :goto_14
    move/from16 v1, v19

    .line 860
    .line 861
    move-object/from16 v2, v20

    .line 862
    .line 863
    move-object/from16 v6, v21

    .line 864
    .line 865
    move-object/from16 v7, v22

    .line 866
    .line 867
    move-object/from16 v8, v23

    .line 868
    .line 869
    move/from16 v15, v24

    .line 870
    .line 871
    goto/16 :goto_d

    .line 872
    .line 873
    :cond_20
    new-instance v1, Ljava/lang/ClassCastException;

    .line 874
    .line 875
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 876
    .line 877
    .line 878
    throw v1

    .line 879
    :cond_21
    new-instance v1, Ljava/lang/ClassCastException;

    .line 880
    .line 881
    invoke-direct {v1}, Ljava/lang/ClassCastException;-><init>()V

    .line 882
    .line 883
    .line 884
    throw v1

    .line 885
    :cond_22
    :goto_15
    move-object/from16 v20, v2

    .line 886
    .line 887
    move-object/from16 v21, v6

    .line 888
    .line 889
    move-object/from16 v22, v7

    .line 890
    .line 891
    move-object/from16 v23, v8

    .line 892
    .line 893
    move/from16 v24, v15

    .line 894
    .line 895
    goto :goto_16

    .line 896
    :cond_23
    move/from16 v19, v1

    .line 897
    .line 898
    goto :goto_15

    .line 899
    :goto_16
    move/from16 v14, p2

    .line 900
    .line 901
    goto :goto_14

    .line 902
    :cond_24
    move-object/from16 v20, v2

    .line 903
    .line 904
    move-object/from16 v21, v6

    .line 905
    .line 906
    move-object/from16 v22, v7

    .line 907
    .line 908
    move-object/from16 v23, v8

    .line 909
    .line 910
    if-nez v17, :cond_27

    .line 911
    .line 912
    invoke-virtual {v5}, Ljava/util/ArrayList;->isEmpty()Z

    .line 913
    .line 914
    .line 915
    move-result v1

    .line 916
    if-eqz v1, :cond_26

    .line 917
    .line 918
    :cond_25
    move/from16 v15, p1

    .line 919
    .line 920
    goto :goto_19

    .line 921
    :cond_26
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 922
    .line 923
    .line 924
    move-result v1

    .line 925
    const/4 v2, 0x0

    .line 926
    :goto_17
    if-ge v2, v1, :cond_25

    .line 927
    .line 928
    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 929
    .line 930
    .line 931
    move-result-object v6

    .line 932
    add-int/lit8 v2, v2, 0x1

    .line 933
    .line 934
    check-cast v6, Landroidx/fragment/app/p;

    .line 935
    .line 936
    iget-object v6, v6, Landroidx/fragment/app/p;->b:Ljava/lang/Object;

    .line 937
    .line 938
    if-nez v6, :cond_27

    .line 939
    .line 940
    goto :goto_17

    .line 941
    :cond_27
    new-instance v1, Landroidx/fragment/app/o;

    .line 942
    .line 943
    move/from16 v15, p1

    .line 944
    .line 945
    move/from16 v14, p2

    .line 946
    .line 947
    move-object v2, v5

    .line 948
    move-object/from16 v10, v16

    .line 949
    .line 950
    move-object/from16 v6, v17

    .line 951
    .line 952
    move-object/from16 v5, v21

    .line 953
    .line 954
    move-object/from16 v7, v22

    .line 955
    .line 956
    move-object/from16 v8, v23

    .line 957
    .line 958
    invoke-direct/range {v1 .. v14}, Landroidx/fragment/app/o;-><init>(Ljava/util/ArrayList;Landroidx/fragment/app/x0;Landroidx/fragment/app/x0;Landroidx/fragment/app/s0;Ljava/lang/Object;Ljava/util/ArrayList;Ljava/util/ArrayList;Lr/e;Ljava/util/ArrayList;Ljava/util/ArrayList;Lr/e;Lr/e;Z)V

    .line 959
    .line 960
    .line 961
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 962
    .line 963
    .line 964
    move-result v3

    .line 965
    const/4 v4, 0x0

    .line 966
    :goto_18
    if-ge v4, v3, :cond_28

    .line 967
    .line 968
    invoke-virtual {v2, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 969
    .line 970
    .line 971
    move-result-object v5

    .line 972
    add-int/lit8 v4, v4, 0x1

    .line 973
    .line 974
    check-cast v5, Landroidx/fragment/app/p;

    .line 975
    .line 976
    iget-object v5, v5, Landroidx/fragment/app/l;->a:Landroidx/fragment/app/x0;

    .line 977
    .line 978
    iget-object v5, v5, Landroidx/fragment/app/x0;->j:Ljava/util/ArrayList;

    .line 979
    .line 980
    invoke-virtual {v5, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 981
    .line 982
    .line 983
    goto :goto_18

    .line 984
    :cond_28
    :goto_19
    new-instance v1, Ljava/util/ArrayList;

    .line 985
    .line 986
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 987
    .line 988
    .line 989
    new-instance v2, Ljava/util/ArrayList;

    .line 990
    .line 991
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 992
    .line 993
    .line 994
    invoke-virtual/range {v20 .. v20}, Ljava/util/ArrayList;->size()I

    .line 995
    .line 996
    .line 997
    move-result v3

    .line 998
    const/4 v4, 0x0

    .line 999
    :goto_1a
    if-ge v4, v3, :cond_29

    .line 1000
    .line 1001
    move-object/from16 v5, v20

    .line 1002
    .line 1003
    invoke-virtual {v5, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v6

    .line 1007
    add-int/lit8 v4, v4, 0x1

    .line 1008
    .line 1009
    check-cast v6, Landroidx/fragment/app/g;

    .line 1010
    .line 1011
    iget-object v6, v6, Landroidx/fragment/app/l;->a:Landroidx/fragment/app/x0;

    .line 1012
    .line 1013
    iget-object v6, v6, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 1014
    .line 1015
    invoke-static {v2, v6}, LL0/o;->W(Ljava/util/ArrayList;Ljava/util/List;)V

    .line 1016
    .line 1017
    .line 1018
    goto :goto_1a

    .line 1019
    :cond_29
    move-object/from16 v5, v20

    .line 1020
    .line 1021
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 1022
    .line 1023
    .line 1024
    move-result v2

    .line 1025
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 1026
    .line 1027
    .line 1028
    move-result v3

    .line 1029
    const/4 v4, 0x0

    .line 1030
    const/4 v8, 0x0

    .line 1031
    :cond_2a
    :goto_1b
    if-ge v4, v3, :cond_2f

    .line 1032
    .line 1033
    invoke-virtual {v5, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v6

    .line 1037
    add-int/lit8 v4, v4, 0x1

    .line 1038
    .line 1039
    check-cast v6, Landroidx/fragment/app/g;

    .line 1040
    .line 1041
    iget-object v7, v0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 1042
    .line 1043
    invoke-virtual {v7}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v7

    .line 1047
    iget-object v9, v6, Landroidx/fragment/app/l;->a:Landroidx/fragment/app/x0;

    .line 1048
    .line 1049
    const-string v10, "context"

    .line 1050
    .line 1051
    invoke-static {v7, v10}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1052
    .line 1053
    .line 1054
    invoke-virtual {v6, v7}, Landroidx/fragment/app/g;->b(Landroid/content/Context;)Landroidx/fragment/app/I;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v7

    .line 1058
    if-nez v7, :cond_2b

    .line 1059
    .line 1060
    goto :goto_1b

    .line 1061
    :cond_2b
    iget-object v7, v7, Landroidx/fragment/app/I;->b:Ljava/lang/Cloneable;

    .line 1062
    .line 1063
    check-cast v7, Landroid/animation/AnimatorSet;

    .line 1064
    .line 1065
    if-nez v7, :cond_2c

    .line 1066
    .line 1067
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1068
    .line 1069
    .line 1070
    goto :goto_1b

    .line 1071
    :cond_2c
    iget-object v7, v9, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 1072
    .line 1073
    iget-object v10, v9, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 1074
    .line 1075
    invoke-virtual {v10}, Ljava/util/ArrayList;->isEmpty()Z

    .line 1076
    .line 1077
    .line 1078
    move-result v10

    .line 1079
    if-nez v10, :cond_2d

    .line 1080
    .line 1081
    invoke-static/range {v18 .. v18}, Landroidx/fragment/app/b0;->J(I)Z

    .line 1082
    .line 1083
    .line 1084
    move-result v6

    .line 1085
    if-eqz v6, :cond_2a

    .line 1086
    .line 1087
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1088
    .line 1089
    .line 1090
    goto :goto_1b

    .line 1091
    :cond_2d
    iget v7, v9, Landroidx/fragment/app/x0;->a:I

    .line 1092
    .line 1093
    const/4 v8, 0x3

    .line 1094
    if-ne v7, v8, :cond_2e

    .line 1095
    .line 1096
    const/4 v7, 0x0

    .line 1097
    iput-boolean v7, v9, Landroidx/fragment/app/x0;->i:Z

    .line 1098
    .line 1099
    goto :goto_1c

    .line 1100
    :cond_2e
    const/4 v7, 0x0

    .line 1101
    :goto_1c
    new-instance v8, Landroidx/fragment/app/i;

    .line 1102
    .line 1103
    invoke-direct {v8, v6}, Landroidx/fragment/app/i;-><init>(Landroidx/fragment/app/g;)V

    .line 1104
    .line 1105
    .line 1106
    iget-object v6, v9, Landroidx/fragment/app/x0;->j:Ljava/util/ArrayList;

    .line 1107
    .line 1108
    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1109
    .line 1110
    .line 1111
    move v8, v15

    .line 1112
    goto :goto_1b

    .line 1113
    :cond_2f
    const/4 v7, 0x0

    .line 1114
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 1115
    .line 1116
    .line 1117
    move-result v3

    .line 1118
    move v15, v7

    .line 1119
    :cond_30
    :goto_1d
    if-ge v15, v3, :cond_33

    .line 1120
    .line 1121
    invoke-virtual {v1, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 1122
    .line 1123
    .line 1124
    move-result-object v4

    .line 1125
    add-int/lit8 v15, v15, 0x1

    .line 1126
    .line 1127
    check-cast v4, Landroidx/fragment/app/g;

    .line 1128
    .line 1129
    iget-object v5, v4, Landroidx/fragment/app/l;->a:Landroidx/fragment/app/x0;

    .line 1130
    .line 1131
    iget-object v6, v5, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 1132
    .line 1133
    if-nez v2, :cond_31

    .line 1134
    .line 1135
    invoke-static/range {v18 .. v18}, Landroidx/fragment/app/b0;->J(I)Z

    .line 1136
    .line 1137
    .line 1138
    move-result v4

    .line 1139
    if-eqz v4, :cond_30

    .line 1140
    .line 1141
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1142
    .line 1143
    .line 1144
    goto :goto_1d

    .line 1145
    :cond_31
    if-eqz v8, :cond_32

    .line 1146
    .line 1147
    invoke-static/range {v18 .. v18}, Landroidx/fragment/app/b0;->J(I)Z

    .line 1148
    .line 1149
    .line 1150
    move-result v4

    .line 1151
    if-eqz v4, :cond_30

    .line 1152
    .line 1153
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1154
    .line 1155
    .line 1156
    goto :goto_1d

    .line 1157
    :cond_32
    new-instance v6, Landroidx/fragment/app/f;

    .line 1158
    .line 1159
    invoke-direct {v6, v4}, Landroidx/fragment/app/f;-><init>(Landroidx/fragment/app/g;)V

    .line 1160
    .line 1161
    .line 1162
    iget-object v4, v5, Landroidx/fragment/app/x0;->j:Ljava/util/ArrayList;

    .line 1163
    .line 1164
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1165
    .line 1166
    .line 1167
    goto :goto_1d

    .line 1168
    :cond_33
    return-void
.end method

.method public final c(Ljava/util/List;)V
    .locals 6

    .line 1
    const-string v0, "operations"

    .line 2
    .line 3
    invoke-static {p1, v0}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Landroidx/fragment/app/x0;

    .line 26
    .line 27
    iget-object v2, v2, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-static {v0, v2}, LL0/o;->W(Ljava/util/ArrayList;Ljava/util/List;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-static {v0}, LL0/i;->j0(Ljava/util/Collection;)Ljava/util/Set;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, LL0/i;->h0(Ljava/lang/Iterable;)Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    const/4 v2, 0x0

    .line 46
    move v3, v2

    .line 47
    :goto_1
    if-ge v3, v1, :cond_1

    .line 48
    .line 49
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Landroidx/fragment/app/w0;

    .line 54
    .line 55
    iget-object v5, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 56
    .line 57
    invoke-virtual {v4, v5}, Landroidx/fragment/app/w0;->c(Landroid/view/ViewGroup;)V

    .line 58
    .line 59
    .line 60
    add-int/lit8 v3, v3, 0x1

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    move v1, v2

    .line 68
    :goto_2
    if-ge v1, v0, :cond_2

    .line 69
    .line 70
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Landroidx/fragment/app/x0;

    .line 75
    .line 76
    invoke-virtual {p0, v3}, Landroidx/fragment/app/q;->a(Landroidx/fragment/app/x0;)V

    .line 77
    .line 78
    .line 79
    add-int/lit8 v1, v1, 0x1

    .line 80
    .line 81
    goto :goto_2

    .line 82
    :cond_2
    invoke-static {p1}, LL0/i;->h0(Ljava/lang/Iterable;)Ljava/util/List;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    :goto_3
    if-ge v2, v0, :cond_4

    .line 91
    .line 92
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    check-cast v1, Landroidx/fragment/app/x0;

    .line 97
    .line 98
    iget-object v3, v1, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 99
    .line 100
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    if-eqz v3, :cond_3

    .line 105
    .line 106
    invoke-virtual {v1}, Landroidx/fragment/app/x0;->b()V

    .line 107
    .line 108
    .line 109
    :cond_3
    add-int/lit8 v2, v2, 0x1

    .line 110
    .line 111
    goto :goto_3

    .line 112
    :cond_4
    return-void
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
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final d(IILandroidx/fragment/app/i0;)V
    .locals 3

    .line 1
    iget-object v0, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p3, Landroidx/fragment/app/i0;->c:Landroidx/fragment/app/C;

    .line 5
    .line 6
    const-string v2, "fragmentStateManager.fragment"

    .line 7
    .line 8
    invoke-static {v1, v2}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v1}, Landroidx/fragment/app/q;->g(Landroidx/fragment/app/C;)Landroidx/fragment/app/x0;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    iget-object v1, p3, Landroidx/fragment/app/i0;->c:Landroidx/fragment/app/C;

    .line 18
    .line 19
    iget-boolean v2, v1, Landroidx/fragment/app/C;->mTransitioning:Z

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0, v1}, Landroidx/fragment/app/q;->h(Landroidx/fragment/app/C;)Landroidx/fragment/app/x0;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    goto :goto_0

    .line 28
    :catchall_0
    move-exception p1

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    const/4 v1, 0x0

    .line 31
    :cond_1
    :goto_0
    if-eqz v1, :cond_2

    .line 32
    .line 33
    invoke-virtual {v1, p1, p2}, Landroidx/fragment/app/x0;->d(II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit v0

    .line 37
    return-void

    .line 38
    :cond_2
    :try_start_1
    new-instance v1, Landroidx/fragment/app/x0;

    .line 39
    .line 40
    invoke-direct {v1, p1, p2, p3}, Landroidx/fragment/app/x0;-><init>(IILandroidx/fragment/app/i0;)V

    .line 41
    .line 42
    .line 43
    iget-object p1, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 44
    .line 45
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    new-instance p1, Landroidx/fragment/app/v0;

    .line 49
    .line 50
    const/4 p2, 0x0

    .line 51
    invoke-direct {p1, p0, v1, p2}, Landroidx/fragment/app/v0;-><init>(Landroidx/fragment/app/q;Landroidx/fragment/app/x0;I)V

    .line 52
    .line 53
    .line 54
    iget-object p2, v1, Landroidx/fragment/app/x0;->d:Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    new-instance p1, Landroidx/fragment/app/v0;

    .line 60
    .line 61
    const/4 p2, 0x2

    .line 62
    invoke-direct {p1, p0, v1, p2}, Landroidx/fragment/app/v0;-><init>(Landroidx/fragment/app/q;Landroidx/fragment/app/x0;I)V

    .line 63
    .line 64
    .line 65
    iget-object p2, v1, Landroidx/fragment/app/x0;->d:Ljava/util/ArrayList;

    .line 66
    .line 67
    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    sget-object p1, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 71
    .line 72
    monitor-exit v0

    .line 73
    return-void

    .line 74
    :goto_1
    monitor-exit v0

    .line 75
    throw p1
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
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
.end method

.method public final e()V
    .locals 13

    .line 1
    iget-boolean v0, p0, Landroidx/fragment/app/q;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    iget-object v0, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Landroidx/fragment/app/q;->i()V

    .line 16
    .line 17
    .line 18
    iput-boolean v1, p0, Landroidx/fragment/app/q;->d:Z

    .line 19
    .line 20
    return-void

    .line 21
    :cond_1
    iget-object v0, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 22
    .line 23
    monitor-enter v0

    .line 24
    :try_start_0
    iget-object v2, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x2

    .line 31
    if-eqz v2, :cond_5

    .line 32
    .line 33
    iget-object v2, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-static {v2}, LL0/i;->i0(Ljava/util/Collection;)Ljava/util/ArrayList;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iget-object v4, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 40
    .line 41
    invoke-virtual {v4}, Ljava/util/ArrayList;->clear()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    :cond_2
    :goto_0
    if-ge v1, v4, :cond_17

    .line 49
    .line 50
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    add-int/lit8 v1, v1, 0x1

    .line 55
    .line 56
    check-cast v5, Landroidx/fragment/app/x0;

    .line 57
    .line 58
    invoke-static {v3}, Landroidx/fragment/app/b0;->J(I)Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-eqz v6, :cond_3

    .line 63
    .line 64
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :catchall_0
    move-exception v1

    .line 69
    goto/16 :goto_e

    .line 70
    .line 71
    :cond_3
    :goto_1
    iget-object v6, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 72
    .line 73
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 74
    .line 75
    .line 76
    const-string v7, "container"

    .line 77
    .line 78
    invoke-static {v6, v7}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    iget-boolean v7, v5, Landroidx/fragment/app/x0;->e:Z

    .line 82
    .line 83
    if-eqz v7, :cond_4

    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_4
    invoke-virtual {v5, v6}, Landroidx/fragment/app/x0;->a(Landroid/view/ViewGroup;)V

    .line 87
    .line 88
    .line 89
    :goto_2
    iget-boolean v6, v5, Landroidx/fragment/app/x0;->f:Z

    .line 90
    .line 91
    if-nez v6, :cond_2

    .line 92
    .line 93
    iget-object v6, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 94
    .line 95
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_5
    iget-object v2, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 100
    .line 101
    invoke-static {v2}, LL0/i;->i0(Ljava/util/Collection;)Ljava/util/ArrayList;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    iget-object v4, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-virtual {v4}, Ljava/util/ArrayList;->clear()V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 111
    .line 112
    .line 113
    move-result v4

    .line 114
    move v5, v1

    .line 115
    :cond_6
    :goto_3
    const/4 v6, 0x1

    .line 116
    if-ge v5, v4, :cond_a

    .line 117
    .line 118
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v7

    .line 122
    add-int/lit8 v5, v5, 0x1

    .line 123
    .line 124
    check-cast v7, Landroidx/fragment/app/x0;

    .line 125
    .line 126
    invoke-static {v3}, Landroidx/fragment/app/b0;->J(I)Z

    .line 127
    .line 128
    .line 129
    move-result v8

    .line 130
    if-eqz v8, :cond_7

    .line 131
    .line 132
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    :cond_7
    iget-object v8, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 136
    .line 137
    iget-object v9, v7, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 138
    .line 139
    iget-boolean v9, v9, Landroidx/fragment/app/C;->mTransitioning:Z

    .line 140
    .line 141
    const-string v10, "container"

    .line 142
    .line 143
    invoke-static {v8, v10}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    iget-boolean v10, v7, Landroidx/fragment/app/x0;->e:Z

    .line 147
    .line 148
    if-eqz v10, :cond_8

    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_8
    if-eqz v9, :cond_9

    .line 152
    .line 153
    iput-boolean v6, v7, Landroidx/fragment/app/x0;->g:Z

    .line 154
    .line 155
    :cond_9
    invoke-virtual {v7, v8}, Landroidx/fragment/app/x0;->a(Landroid/view/ViewGroup;)V

    .line 156
    .line 157
    .line 158
    :goto_4
    iget-boolean v6, v7, Landroidx/fragment/app/x0;->f:Z

    .line 159
    .line 160
    if-nez v6, :cond_6

    .line 161
    .line 162
    iget-object v6, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 163
    .line 164
    invoke-virtual {v6, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_a
    invoke-virtual {p0}, Landroidx/fragment/app/q;->n()V

    .line 169
    .line 170
    .line 171
    iget-object v2, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 172
    .line 173
    invoke-static {v2}, LL0/i;->i0(Ljava/util/Collection;)Ljava/util/ArrayList;

    .line 174
    .line 175
    .line 176
    move-result-object v2

    .line 177
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 178
    .line 179
    .line 180
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 181
    if-eqz v4, :cond_b

    .line 182
    .line 183
    monitor-exit v0

    .line 184
    return-void

    .line 185
    :cond_b
    :try_start_1
    iget-object v4, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 186
    .line 187
    invoke-virtual {v4}, Ljava/util/ArrayList;->clear()V

    .line 188
    .line 189
    .line 190
    iget-object v4, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 191
    .line 192
    invoke-virtual {v4, v2}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 193
    .line 194
    .line 195
    invoke-static {v3}, Landroidx/fragment/app/b0;->J(I)Z

    .line 196
    .line 197
    .line 198
    iget-boolean v4, p0, Landroidx/fragment/app/q;->d:Z

    .line 199
    .line 200
    invoke-virtual {p0, v2, v4}, Landroidx/fragment/app/q;->b(Ljava/util/ArrayList;Z)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 204
    .line 205
    .line 206
    move-result v4

    .line 207
    move v8, v1

    .line 208
    move v5, v6

    .line 209
    move v7, v5

    .line 210
    :goto_5
    if-ge v8, v4, :cond_12

    .line 211
    .line 212
    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v7

    .line 216
    add-int/lit8 v8, v8, 0x1

    .line 217
    .line 218
    check-cast v7, Landroidx/fragment/app/x0;

    .line 219
    .line 220
    iget-object v9, v7, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 221
    .line 222
    invoke-virtual {v9}, Ljava/util/ArrayList;->isEmpty()Z

    .line 223
    .line 224
    .line 225
    move-result v9

    .line 226
    if-nez v9, :cond_10

    .line 227
    .line 228
    iget-object v9, v7, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 229
    .line 230
    if-eqz v9, :cond_c

    .line 231
    .line 232
    move v10, v6

    .line 233
    goto :goto_6

    .line 234
    :cond_c
    move v10, v1

    .line 235
    :goto_6
    if-eqz v10, :cond_d

    .line 236
    .line 237
    invoke-virtual {v9}, Ljava/util/ArrayList;->isEmpty()Z

    .line 238
    .line 239
    .line 240
    move-result v10

    .line 241
    if-eqz v10, :cond_d

    .line 242
    .line 243
    goto :goto_7

    .line 244
    :cond_d
    invoke-virtual {v9}, Ljava/util/ArrayList;->size()I

    .line 245
    .line 246
    .line 247
    move-result v10

    .line 248
    move v11, v1

    .line 249
    :cond_e
    if-ge v11, v10, :cond_f

    .line 250
    .line 251
    invoke-virtual {v9, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v12

    .line 255
    add-int/lit8 v11, v11, 0x1

    .line 256
    .line 257
    check-cast v12, Landroidx/fragment/app/w0;

    .line 258
    .line 259
    invoke-virtual {v12}, Landroidx/fragment/app/w0;->a()Z

    .line 260
    .line 261
    .line 262
    move-result v12

    .line 263
    if-nez v12, :cond_e

    .line 264
    .line 265
    goto :goto_8

    .line 266
    :cond_f
    :goto_7
    move v9, v6

    .line 267
    goto :goto_9

    .line 268
    :cond_10
    :goto_8
    move v9, v1

    .line 269
    :goto_9
    iget-object v7, v7, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 270
    .line 271
    iget-boolean v7, v7, Landroidx/fragment/app/C;->mTransitioning:Z

    .line 272
    .line 273
    if-nez v7, :cond_11

    .line 274
    .line 275
    move v5, v1

    .line 276
    :cond_11
    move v7, v9

    .line 277
    goto :goto_5

    .line 278
    :cond_12
    if-eqz v7, :cond_14

    .line 279
    .line 280
    new-instance v4, Ljava/util/ArrayList;

    .line 281
    .line 282
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    move v8, v1

    .line 290
    :goto_a
    if-ge v8, v7, :cond_13

    .line 291
    .line 292
    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v9

    .line 296
    add-int/lit8 v8, v8, 0x1

    .line 297
    .line 298
    check-cast v9, Landroidx/fragment/app/x0;

    .line 299
    .line 300
    iget-object v9, v9, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 301
    .line 302
    invoke-static {v4, v9}, LL0/o;->W(Ljava/util/ArrayList;Ljava/util/List;)V

    .line 303
    .line 304
    .line 305
    goto :goto_a

    .line 306
    :cond_13
    invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    if-nez v4, :cond_14

    .line 311
    .line 312
    goto :goto_b

    .line 313
    :cond_14
    move v6, v1

    .line 314
    :goto_b
    if-nez v5, :cond_15

    .line 315
    .line 316
    invoke-virtual {p0, v2}, Landroidx/fragment/app/q;->l(Ljava/util/List;)V

    .line 317
    .line 318
    .line 319
    invoke-virtual {p0, v2}, Landroidx/fragment/app/q;->c(Ljava/util/List;)V

    .line 320
    .line 321
    .line 322
    goto :goto_d

    .line 323
    :cond_15
    if-eqz v6, :cond_16

    .line 324
    .line 325
    invoke-virtual {p0, v2}, Landroidx/fragment/app/q;->l(Ljava/util/List;)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 329
    .line 330
    .line 331
    move-result v4

    .line 332
    move v5, v1

    .line 333
    :goto_c
    if-ge v5, v4, :cond_16

    .line 334
    .line 335
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v6

    .line 339
    check-cast v6, Landroidx/fragment/app/x0;

    .line 340
    .line 341
    invoke-virtual {p0, v6}, Landroidx/fragment/app/q;->a(Landroidx/fragment/app/x0;)V

    .line 342
    .line 343
    .line 344
    add-int/lit8 v5, v5, 0x1

    .line 345
    .line 346
    goto :goto_c

    .line 347
    :cond_16
    :goto_d
    iput-boolean v1, p0, Landroidx/fragment/app/q;->d:Z

    .line 348
    .line 349
    invoke-static {v3}, Landroidx/fragment/app/b0;->J(I)Z

    .line 350
    .line 351
    .line 352
    :cond_17
    sget-object v1, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 353
    .line 354
    monitor-exit v0

    .line 355
    return-void

    .line 356
    :goto_e
    monitor-exit v0

    .line 357
    throw v1
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

.method public final g(Landroidx/fragment/app/C;)Landroidx/fragment/app/x0;
    .locals 6

    .line 1
    iget-object v0, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :cond_0
    if-ge v2, v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    add-int/lit8 v2, v2, 0x1

    .line 15
    .line 16
    move-object v4, v3

    .line 17
    check-cast v4, Landroidx/fragment/app/x0;

    .line 18
    .line 19
    iget-object v5, v4, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 20
    .line 21
    invoke-static {v5, p1}, LW0/h;->a(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    iget-boolean v4, v4, Landroidx/fragment/app/x0;->e:Z

    .line 28
    .line 29
    if-nez v4, :cond_0

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 v3, 0x0

    .line 33
    :goto_0
    check-cast v3, Landroidx/fragment/app/x0;

    .line 34
    .line 35
    return-object v3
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

.method public final h(Landroidx/fragment/app/C;)Landroidx/fragment/app/x0;
    .locals 6

    .line 1
    iget-object v0, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :cond_0
    if-ge v2, v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    add-int/lit8 v2, v2, 0x1

    .line 15
    .line 16
    move-object v4, v3

    .line 17
    check-cast v4, Landroidx/fragment/app/x0;

    .line 18
    .line 19
    iget-object v5, v4, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 20
    .line 21
    invoke-static {v5, p1}, LW0/h;->a(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    iget-boolean v4, v4, Landroidx/fragment/app/x0;->e:Z

    .line 28
    .line 29
    if-nez v4, :cond_0

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 v3, 0x0

    .line 33
    :goto_0
    check-cast v3, Landroidx/fragment/app/x0;

    .line 34
    .line 35
    return-object v3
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

.method public final i()V
    .locals 9

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Landroidx/fragment/app/b0;->J(I)Z

    .line 3
    .line 4
    .line 5
    iget-object v1, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 6
    .line 7
    invoke-virtual {v1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    iget-object v2, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 12
    .line 13
    monitor-enter v2

    .line 14
    :try_start_0
    invoke-virtual {p0}, Landroidx/fragment/app/q;->n()V

    .line 15
    .line 16
    .line 17
    iget-object v3, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-virtual {p0, v3}, Landroidx/fragment/app/q;->l(Ljava/util/List;)V

    .line 20
    .line 21
    .line 22
    iget-object v3, p0, Landroidx/fragment/app/q;->c:Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-static {v3}, LL0/i;->i0(Ljava/util/Collection;)Ljava/util/ArrayList;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    const/4 v5, 0x0

    .line 33
    move v6, v5

    .line 34
    :goto_0
    if-ge v6, v4, :cond_2

    .line 35
    .line 36
    invoke-virtual {v3, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    add-int/lit8 v6, v6, 0x1

    .line 41
    .line 42
    check-cast v7, Landroidx/fragment/app/x0;

    .line 43
    .line 44
    invoke-static {v0}, Landroidx/fragment/app/b0;->J(I)Z

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    if-eqz v8, :cond_1

    .line 49
    .line 50
    if-eqz v1, :cond_0

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_0
    iget-object v8, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 54
    .line 55
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    :goto_1
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    goto :goto_2

    .line 62
    :catchall_0
    move-exception v0

    .line 63
    goto :goto_5

    .line 64
    :cond_1
    :goto_2
    iget-object v8, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 65
    .line 66
    invoke-virtual {v7, v8}, Landroidx/fragment/app/x0;->a(Landroid/view/ViewGroup;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_2
    iget-object v3, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 71
    .line 72
    invoke-static {v3}, LL0/i;->i0(Ljava/util/Collection;)Ljava/util/ArrayList;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    :goto_3
    if-ge v5, v4, :cond_5

    .line 81
    .line 82
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    add-int/lit8 v5, v5, 0x1

    .line 87
    .line 88
    check-cast v6, Landroidx/fragment/app/x0;

    .line 89
    .line 90
    invoke-static {v0}, Landroidx/fragment/app/b0;->J(I)Z

    .line 91
    .line 92
    .line 93
    move-result v7

    .line 94
    if-eqz v7, :cond_4

    .line 95
    .line 96
    if-eqz v1, :cond_3

    .line 97
    .line 98
    goto :goto_4

    .line 99
    :cond_3
    iget-object v7, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 100
    .line 101
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    :goto_4
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    :cond_4
    iget-object v7, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 108
    .line 109
    invoke-virtual {v6, v7}, Landroidx/fragment/app/x0;->a(Landroid/view/ViewGroup;)V

    .line 110
    .line 111
    .line 112
    goto :goto_3

    .line 113
    :cond_5
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 114
    .line 115
    monitor-exit v2

    .line 116
    return-void

    .line 117
    :goto_5
    monitor-exit v2

    .line 118
    throw v0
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
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

.method public final k()V
    .locals 9

    .line 1
    iget-object v0, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Landroidx/fragment/app/q;->n()V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->listIterator(I)Ljava/util/ListIterator;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    :cond_0
    invoke-interface {v1}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, 0x0

    .line 22
    if-eqz v2, :cond_5

    .line 23
    .line 24
    invoke-interface {v1}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    move-object v4, v2

    .line 29
    check-cast v4, Landroidx/fragment/app/x0;

    .line 30
    .line 31
    iget-object v5, v4, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 32
    .line 33
    iget-object v5, v5, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 34
    .line 35
    const-string v6, "operation.fragment.mView"

    .line 36
    .line 37
    invoke-static {v5, v6}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v5}, Landroid/view/View;->getAlpha()F

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    const/4 v7, 0x0

    .line 45
    cmpg-float v6, v6, v7

    .line 46
    .line 47
    const/4 v7, 0x2

    .line 48
    const/4 v8, 0x4

    .line 49
    if-nez v6, :cond_1

    .line 50
    .line 51
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    if-nez v6, :cond_1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    if-eqz v5, :cond_3

    .line 63
    .line 64
    if-eq v5, v8, :cond_4

    .line 65
    .line 66
    const/16 v6, 0x8

    .line 67
    .line 68
    if-ne v5, v6, :cond_2

    .line 69
    .line 70
    const/4 v8, 0x3

    .line 71
    goto :goto_0

    .line 72
    :cond_2
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 73
    .line 74
    new-instance v2, Ljava/lang/StringBuilder;

    .line 75
    .line 76
    const-string v3, "Unknown visibility "

    .line 77
    .line 78
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw v1

    .line 92
    :cond_3
    move v8, v7

    .line 93
    :cond_4
    :goto_0
    iget v4, v4, Landroidx/fragment/app/x0;->a:I

    .line 94
    .line 95
    if-ne v4, v7, :cond_0

    .line 96
    .line 97
    if-eq v8, v7, :cond_0

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :catchall_0
    move-exception v1

    .line 101
    goto :goto_3

    .line 102
    :cond_5
    move-object v2, v3

    .line 103
    :goto_1
    check-cast v2, Landroidx/fragment/app/x0;

    .line 104
    .line 105
    if-eqz v2, :cond_6

    .line 106
    .line 107
    iget-object v3, v2, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 108
    .line 109
    :cond_6
    if-eqz v3, :cond_7

    .line 110
    .line 111
    invoke-virtual {v3}, Landroidx/fragment/app/C;->isPostponed()Z

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    goto :goto_2

    .line 116
    :cond_7
    const/4 v1, 0x0

    .line 117
    :goto_2
    iput-boolean v1, p0, Landroidx/fragment/app/q;->e:Z

    .line 118
    .line 119
    sget-object v1, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 120
    .line 121
    monitor-exit v0

    .line 122
    return-void

    .line 123
    :goto_3
    monitor-exit v0

    .line 124
    throw v1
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
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

.method public final l(Ljava/util/List;)V
    .locals 8

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    const/4 v3, 0x1

    .line 8
    if-ge v2, v0, :cond_7

    .line 9
    .line 10
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    check-cast v4, Landroidx/fragment/app/x0;

    .line 15
    .line 16
    iget-object v5, v4, Landroidx/fragment/app/x0;->l:Landroidx/fragment/app/i0;

    .line 17
    .line 18
    iget-boolean v6, v4, Landroidx/fragment/app/x0;->h:Z

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    goto/16 :goto_1

    .line 23
    .line 24
    :cond_0
    iput-boolean v3, v4, Landroidx/fragment/app/x0;->h:Z

    .line 25
    .line 26
    iget v3, v4, Landroidx/fragment/app/x0;->b:I

    .line 27
    .line 28
    const/4 v6, 0x2

    .line 29
    const-string v7, "fragmentStateManager.fragment"

    .line 30
    .line 31
    if-ne v3, v6, :cond_4

    .line 32
    .line 33
    iget-object v3, v5, Landroidx/fragment/app/i0;->c:Landroidx/fragment/app/C;

    .line 34
    .line 35
    invoke-static {v3, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v7, v3, Landroidx/fragment/app/C;->mView:Landroid/view/View;

    .line 39
    .line 40
    invoke-virtual {v7}, Landroid/view/View;->findFocus()Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v7

    .line 44
    if-eqz v7, :cond_1

    .line 45
    .line 46
    invoke-virtual {v3, v7}, Landroidx/fragment/app/C;->setFocusedView(Landroid/view/View;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v6}, Landroidx/fragment/app/b0;->J(I)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-eqz v6, :cond_1

    .line 54
    .line 55
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3}, Landroidx/fragment/app/C;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    :cond_1
    iget-object v4, v4, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 62
    .line 63
    invoke-virtual {v4}, Landroidx/fragment/app/C;->requireView()Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    const-string v6, "this.fragment.requireView()"

    .line 68
    .line 69
    invoke-static {v4, v6}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    const/4 v7, 0x0

    .line 77
    if-nez v6, :cond_2

    .line 78
    .line 79
    invoke-virtual {v5}, Landroidx/fragment/app/i0;->a()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v4, v7}, Landroid/view/View;->setAlpha(F)V

    .line 83
    .line 84
    .line 85
    :cond_2
    invoke-virtual {v4}, Landroid/view/View;->getAlpha()F

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    cmpg-float v5, v5, v7

    .line 90
    .line 91
    if-nez v5, :cond_3

    .line 92
    .line 93
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 94
    .line 95
    .line 96
    move-result v5

    .line 97
    if-nez v5, :cond_3

    .line 98
    .line 99
    const/4 v5, 0x4

    .line 100
    invoke-virtual {v4, v5}, Landroid/view/View;->setVisibility(I)V

    .line 101
    .line 102
    .line 103
    :cond_3
    invoke-virtual {v3}, Landroidx/fragment/app/C;->getPostOnViewCreatedAlpha()F

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    invoke-virtual {v4, v3}, Landroid/view/View;->setAlpha(F)V

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_4
    const/4 v4, 0x3

    .line 112
    if-ne v3, v4, :cond_6

    .line 113
    .line 114
    iget-object v3, v5, Landroidx/fragment/app/i0;->c:Landroidx/fragment/app/C;

    .line 115
    .line 116
    invoke-static {v3, v7}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v3}, Landroidx/fragment/app/C;->requireView()Landroid/view/View;

    .line 120
    .line 121
    .line 122
    move-result-object v4

    .line 123
    const-string v5, "fragment.requireView()"

    .line 124
    .line 125
    invoke-static {v4, v5}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-static {v6}, Landroidx/fragment/app/b0;->J(I)Z

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    if-eqz v5, :cond_5

    .line 133
    .line 134
    invoke-virtual {v4}, Landroid/view/View;->findFocus()Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v3}, Landroidx/fragment/app/C;->toString()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    :cond_5
    invoke-virtual {v4}, Landroid/view/View;->clearFocus()V

    .line 148
    .line 149
    .line 150
    :cond_6
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 151
    .line 152
    goto/16 :goto_0

    .line 153
    .line 154
    :cond_7
    new-instance v0, Ljava/util/ArrayList;

    .line 155
    .line 156
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 157
    .line 158
    .line 159
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 164
    .line 165
    .line 166
    move-result v2

    .line 167
    if-eqz v2, :cond_8

    .line 168
    .line 169
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    check-cast v2, Landroidx/fragment/app/x0;

    .line 174
    .line 175
    iget-object v2, v2, Landroidx/fragment/app/x0;->k:Ljava/util/ArrayList;

    .line 176
    .line 177
    invoke-static {v0, v2}, LL0/o;->W(Ljava/util/ArrayList;Ljava/util/List;)V

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_8
    invoke-static {v0}, LL0/i;->j0(Ljava/util/Collection;)Ljava/util/Set;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    invoke-static {p1}, LL0/i;->h0(Ljava/lang/Iterable;)Ljava/util/List;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    :goto_3
    if-ge v1, v0, :cond_a

    .line 194
    .line 195
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    check-cast v2, Landroidx/fragment/app/w0;

    .line 200
    .line 201
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 202
    .line 203
    .line 204
    const-string v4, "container"

    .line 205
    .line 206
    iget-object v5, p0, Landroidx/fragment/app/q;->a:Landroid/view/ViewGroup;

    .line 207
    .line 208
    invoke-static {v5, v4}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    iget-boolean v4, v2, Landroidx/fragment/app/w0;->a:Z

    .line 212
    .line 213
    if-nez v4, :cond_9

    .line 214
    .line 215
    invoke-virtual {v2, v5}, Landroidx/fragment/app/w0;->e(Landroid/view/ViewGroup;)V

    .line 216
    .line 217
    .line 218
    :cond_9
    iput-boolean v3, v2, Landroidx/fragment/app/w0;->a:Z

    .line 219
    .line 220
    add-int/lit8 v1, v1, 0x1

    .line 221
    .line 222
    goto :goto_3

    .line 223
    :cond_a
    return-void
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
.end method

.method public final n()V
    .locals 7

    .line 1
    iget-object v0, p0, Landroidx/fragment/app/q;->b:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :cond_0
    :goto_0
    if-ge v2, v1, :cond_3

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    add-int/lit8 v2, v2, 0x1

    .line 15
    .line 16
    check-cast v3, Landroidx/fragment/app/x0;

    .line 17
    .line 18
    iget v4, v3, Landroidx/fragment/app/x0;->b:I

    .line 19
    .line 20
    const/4 v5, 0x2

    .line 21
    if-ne v4, v5, :cond_0

    .line 22
    .line 23
    iget-object v4, v3, Landroidx/fragment/app/x0;->c:Landroidx/fragment/app/C;

    .line 24
    .line 25
    invoke-virtual {v4}, Landroidx/fragment/app/C;->requireView()Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    const-string v6, "fragment.requireView()"

    .line 30
    .line 31
    invoke-static {v4, v6}, LW0/h;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-eqz v4, :cond_2

    .line 39
    .line 40
    const/4 v5, 0x4

    .line 41
    if-eq v4, v5, :cond_2

    .line 42
    .line 43
    const/16 v5, 0x8

    .line 44
    .line 45
    if-ne v4, v5, :cond_1

    .line 46
    .line 47
    const/4 v5, 0x3

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 50
    .line 51
    const-string v1, "Unknown visibility "

    .line 52
    .line 53
    invoke-static {v4, v1}, LC1/b;->d(ILjava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw v0

    .line 61
    :cond_2
    :goto_1
    const/4 v4, 0x1

    .line 62
    invoke-virtual {v3, v5, v4}, Landroidx/fragment/app/x0;->d(II)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_3
    return-void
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
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    .line 401
    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    .line 407
    .line 408
    .line 409
    .line 410
    .line 411
    .line 412
    .line 413
    .line 414
    .line 415
    .line 416
    .line 417
    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    .line 423
    .line 424
    .line 425
    .line 426
    .line 427
    .line 428
    .line 429
    .line 430
    .line 431
    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    .line 450
    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    .line 457
    .line 458
    .line 459
    .line 460
    .line 461
    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    .line 467
    .line 468
    .line 469
.end method

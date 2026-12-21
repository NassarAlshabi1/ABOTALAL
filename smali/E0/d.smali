.class public final LE0/d;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Lio/flutter/plugin/common/EventChannel$StreamHandler;


# instance fields
.field public final c:Landroid/hardware/SensorManager;

.field public final d:I

.field public e:LE0/c;

.field public f:Landroid/hardware/Sensor;

.field public final g:J

.field public h:I


# direct methods
.method public constructor <init>(Landroid/hardware/SensorManager;I)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, LE0/d;->c:Landroid/hardware/SensorManager;

    .line 5
    .line 6
    iput p2, p0, LE0/d;->d:I

    .line 7
    .line 8
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 9
    .line 10
    .line 11
    move-result-wide p1

    .line 12
    const/16 v0, 0x3e8

    .line 13
    .line 14
    int-to-long v0, v0

    .line 15
    mul-long/2addr p1, v0

    .line 16
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 17
    .line 18
    .line 19
    move-result-wide v2

    .line 20
    div-long/2addr v2, v0

    .line 21
    sub-long/2addr p1, v2

    .line 22
    iput-wide p1, p0, LE0/d;->g:J

    .line 23
    .line 24
    const p1, 0x30d40

    .line 25
    .line 26
    .line 27
    iput p1, p0, LE0/d;->h:I

    .line 28
    .line 29
    return-void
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
.method public final onCancel(Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object p1, p0, LE0/d;->f:Landroid/hardware/Sensor;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, LE0/d;->c:Landroid/hardware/SensorManager;

    .line 6
    .line 7
    iget-object v0, p0, LE0/d;->e:LE0/c;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Landroid/hardware/SensorManager;->unregisterListener(Landroid/hardware/SensorEventListener;)V

    .line 10
    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput-object p1, p0, LE0/d;->e:LE0/c;

    .line 14
    .line 15
    :cond_0
    return-void
    .line 16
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
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
.end method

.method public final onListen(Ljava/lang/Object;Lio/flutter/plugin/common/EventChannel$EventSink;)V
    .locals 2

    .line 1
    const-string p1, "events"

    .line 2
    .line 3
    invoke-static {p2, p1}, LW0/h;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, LE0/d;->c:Landroid/hardware/SensorManager;

    .line 7
    .line 8
    iget v0, p0, LE0/d;->d:I

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Landroid/hardware/SensorManager;->getDefaultSensor(I)Landroid/hardware/Sensor;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    iput-object v1, p0, LE0/d;->f:Landroid/hardware/Sensor;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    new-instance v0, LE0/c;

    .line 19
    .line 20
    invoke-direct {v0, p0, p2}, LE0/c;-><init>(LE0/d;Lio/flutter/plugin/common/EventChannel$EventSink;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, LE0/d;->e:LE0/c;

    .line 24
    .line 25
    iget p2, p0, LE0/d;->h:I

    .line 26
    .line 27
    invoke-virtual {p1, v0, v1, p2}, Landroid/hardware/SensorManager;->registerListener(Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;I)Z

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :cond_0
    const/4 p1, 0x1

    .line 32
    if-eq v0, p1, :cond_5

    .line 33
    .line 34
    const/4 p1, 0x2

    .line 35
    if-eq v0, p1, :cond_4

    .line 36
    .line 37
    const/4 p1, 0x4

    .line 38
    if-eq v0, p1, :cond_3

    .line 39
    .line 40
    const/4 p1, 0x6

    .line 41
    if-eq v0, p1, :cond_2

    .line 42
    .line 43
    const/16 p1, 0xa

    .line 44
    .line 45
    if-eq v0, p1, :cond_1

    .line 46
    .line 47
    const-string p1, "Undefined"

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    const-string p1, "User Accelerometer"

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    const-string p1, "Barometer"

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_3
    const-string p1, "Gyroscope"

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_4
    const-string p1, "Magnetometer"

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_5
    const-string p1, "Accelerometer"

    .line 63
    .line 64
    :goto_0
    const-string v0, "It seems that your device has no "

    .line 65
    .line 66
    const-string v1, " sensor"

    .line 67
    .line 68
    invoke-static {v0, p1, v1}, LC1/b;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    const-string v0, "NO_SENSOR"

    .line 73
    .line 74
    const-string v1, "Sensor not found"

    .line 75
    .line 76
    invoke-interface {p2, v0, v1, p1}, Lio/flutter/plugin/common/EventChannel$EventSink;->error(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    return-void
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

.class public LB0/h;
.super Ljava/lang/Object;
.source "SourceFile"

# interfaces
.implements Lio/flutter/embedding/engine/plugins/FlutterPlugin;


# instance fields
.field public c:Lio/flutter/plugin/common/MethodChannel;

.field public d:Lio/flutter/plugin/common/EventChannel;

.field public e:LB0/f;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
    .line 5
    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    .line 15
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
.end method


# virtual methods
.method public final onAttachedToEngine(Lio/flutter/embedding/engine/plugins/FlutterPlugin$FlutterPluginBinding;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Lio/flutter/embedding/engine/plugins/FlutterPlugin$FlutterPluginBinding;->getBinaryMessenger()Lio/flutter/plugin/common/BinaryMessenger;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p1}, Lio/flutter/embedding/engine/plugins/FlutterPlugin$FlutterPluginBinding;->getApplicationContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    new-instance v1, Lio/flutter/plugin/common/MethodChannel;

    .line 10
    .line 11
    const-string v2, "dev.fluttercommunity.plus/connectivity"

    .line 12
    .line 13
    invoke-direct {v1, v0, v2}, Lio/flutter/plugin/common/MethodChannel;-><init>(Lio/flutter/plugin/common/BinaryMessenger;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, LB0/h;->c:Lio/flutter/plugin/common/MethodChannel;

    .line 17
    .line 18
    new-instance v1, Lio/flutter/plugin/common/EventChannel;

    .line 19
    .line 20
    const-string v2, "dev.fluttercommunity.plus/connectivity_status"

    .line 21
    .line 22
    invoke-direct {v1, v0, v2}, Lio/flutter/plugin/common/EventChannel;-><init>(Lio/flutter/plugin/common/BinaryMessenger;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iput-object v1, p0, LB0/h;->d:Lio/flutter/plugin/common/EventChannel;

    .line 26
    .line 27
    const-string v0, "connectivity"

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 34
    .line 35
    new-instance v1, LB0/a;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    invoke-direct {v1, v0, v2}, LB0/a;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    new-instance v0, LB0/g;

    .line 42
    .line 43
    invoke-direct {v0, v1}, LB0/g;-><init>(LB0/a;)V

    .line 44
    .line 45
    .line 46
    new-instance v2, LB0/f;

    .line 47
    .line 48
    invoke-direct {v2, p1, v1}, LB0/f;-><init>(Landroid/content/Context;LB0/a;)V

    .line 49
    .line 50
    .line 51
    iput-object v2, p0, LB0/h;->e:LB0/f;

    .line 52
    .line 53
    iget-object p1, p0, LB0/h;->c:Lio/flutter/plugin/common/MethodChannel;

    .line 54
    .line 55
    invoke-virtual {p1, v0}, Lio/flutter/plugin/common/MethodChannel;->setMethodCallHandler(Lio/flutter/plugin/common/MethodChannel$MethodCallHandler;)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, LB0/h;->d:Lio/flutter/plugin/common/EventChannel;

    .line 59
    .line 60
    iget-object v0, p0, LB0/h;->e:LB0/f;

    .line 61
    .line 62
    invoke-virtual {p1, v0}, Lio/flutter/plugin/common/EventChannel;->setStreamHandler(Lio/flutter/plugin/common/EventChannel$StreamHandler;)V

    .line 63
    .line 64
    .line 65
    return-void
    .line 66
    .line 67
    .line 68
.end method

.method public final onDetachedFromEngine(Lio/flutter/embedding/engine/plugins/FlutterPlugin$FlutterPluginBinding;)V
    .locals 1

    .line 1
    iget-object p1, p0, LB0/h;->c:Lio/flutter/plugin/common/MethodChannel;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p1, v0}, Lio/flutter/plugin/common/MethodChannel;->setMethodCallHandler(Lio/flutter/plugin/common/MethodChannel$MethodCallHandler;)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, LB0/h;->d:Lio/flutter/plugin/common/EventChannel;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lio/flutter/plugin/common/EventChannel;->setStreamHandler(Lio/flutter/plugin/common/EventChannel$StreamHandler;)V

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, LB0/h;->e:LB0/f;

    .line 13
    .line 14
    invoke-virtual {p1, v0}, LB0/f;->onCancel(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, LB0/h;->c:Lio/flutter/plugin/common/MethodChannel;

    .line 18
    .line 19
    iput-object v0, p0, LB0/h;->d:Lio/flutter/plugin/common/EventChannel;

    .line 20
    .line 21
    iput-object v0, p0, LB0/h;->e:LB0/f;

    .line 22
    .line 23
    return-void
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

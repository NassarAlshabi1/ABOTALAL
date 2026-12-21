.class public interface abstract Lorg/apache/tika/config/LoadErrorHandler;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field public static final IGNORE:Lorg/apache/tika/config/LoadErrorHandler;

.field public static final THROW:Lorg/apache/tika/config/LoadErrorHandler;

.field public static final WARN:Lorg/apache/tika/config/LoadErrorHandler;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lorg/apache/tika/config/LoadErrorHandler$1;

    .line 2
    .line 3
    invoke-direct {v0}, Lorg/apache/tika/config/LoadErrorHandler$1;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lorg/apache/tika/config/LoadErrorHandler;->IGNORE:Lorg/apache/tika/config/LoadErrorHandler;

    .line 7
    .line 8
    new-instance v0, Lorg/apache/tika/config/LoadErrorHandler$2;

    .line 9
    .line 10
    invoke-direct {v0}, Lorg/apache/tika/config/LoadErrorHandler$2;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lorg/apache/tika/config/LoadErrorHandler;->WARN:Lorg/apache/tika/config/LoadErrorHandler;

    .line 14
    .line 15
    new-instance v0, Lorg/apache/tika/config/LoadErrorHandler$3;

    .line 16
    .line 17
    invoke-direct {v0}, Lorg/apache/tika/config/LoadErrorHandler$3;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Lorg/apache/tika/config/LoadErrorHandler;->THROW:Lorg/apache/tika/config/LoadErrorHandler;

    .line 21
    .line 22
    return-void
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
.method public abstract handleLoadError(Ljava/lang/String;Ljava/lang/Throwable;)V
.end method

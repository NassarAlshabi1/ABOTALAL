.class public Lorg/apache/tika/sax/CleanPhoneText;
.super Ljava/lang/Object;
.source "SourceFile"


# static fields
.field static final cleanPhoneRegex:Ljava/lang/String; = "([2-9]\\d{2}[2-9]\\d{6})"

.field public static final cleanSubstitutions:[[[Ljava/lang/String;

.field static final phoneRegex:Ljava/lang/String; = "([{(<]{0,3}[2-9][\\W_]{0,3}\\d[\\W_]{0,3}\\d[\\W_]{0,6}[2-9][\\W_]{0,3}\\d[\\W_]{0,3}\\d[\\W_]{0,6}\\d[\\W_]{0,3}\\d[\\W_]{0,3}\\d[\\W_]{0,3}\\d)"


# direct methods
.method static constructor <clinit>()V
    .locals 30

    const/4 v0, 0x1

    .line 1
    new-array v1, v0, [[Ljava/lang/String;

    const-string v2, "&#\\d{1,3};"

    const-string v3, ""

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x0

    aput-object v2, v1, v3

    const/16 v2, 0x17

    new-array v4, v2, [[Ljava/lang/String;

    const-string v5, "th0usand"

    const-string v6, "thousand"

    filled-new-array {v5, v6}, [Ljava/lang/String;

    move-result-object v5

    aput-object v5, v4, v3

    const-string v5, "th1rteen"

    const-string v6, "thirteen"

    filled-new-array {v5, v6}, [Ljava/lang/String;

    move-result-object v5

    aput-object v5, v4, v0

    const-string v5, "f0urteen"

    const-string v6, "fourteen"

    filled-new-array {v5, v6}, [Ljava/lang/String;

    move-result-object v5

    const/4 v6, 0x2

    aput-object v5, v4, v6

    const-string v5, "e1ghteen"

    const-string v7, "eighteen"

    filled-new-array {v5, v7}, [Ljava/lang/String;

    move-result-object v5

    const/4 v7, 0x3

    aput-object v5, v4, v7

    const-string v5, "n1neteen"

    const-string v8, "nineteen"

    filled-new-array {v5, v8}, [Ljava/lang/String;

    move-result-object v5

    const/4 v8, 0x4

    aput-object v5, v4, v8

    const-string v5, "f1fteen"

    const-string v9, "fifteen"

    filled-new-array {v5, v9}, [Ljava/lang/String;

    move-result-object v5

    const/4 v9, 0x5

    aput-object v5, v4, v9

    const-string v5, "s1xteen"

    const-string v10, "sixteen"

    filled-new-array {v5, v10}, [Ljava/lang/String;

    move-result-object v5

    const/4 v10, 0x6

    aput-object v5, v4, v10

    const-string v5, "th1rty"

    const-string v11, "thirty"

    filled-new-array {v5, v11}, [Ljava/lang/String;

    move-result-object v5

    const/4 v11, 0x7

    aput-object v5, v4, v11

    const-string v5, "e1ghty"

    const-string v12, "eighty"

    filled-new-array {v5, v12}, [Ljava/lang/String;

    move-result-object v5

    const/16 v12, 0x8

    aput-object v5, v4, v12

    const-string v5, "n1nety"

    const-string v13, "ninety"

    filled-new-array {v5, v13}, [Ljava/lang/String;

    move-result-object v5

    const/16 v13, 0x9

    aput-object v5, v4, v13

    const-string v5, "fourty"

    const-string v14, "forty"

    filled-new-array {v5, v14}, [Ljava/lang/String;

    move-result-object v5

    const/16 v15, 0xa

    aput-object v5, v4, v15

    const-string v5, "f0urty"

    filled-new-array {v5, v14}, [Ljava/lang/String;

    move-result-object v5

    const/16 v16, 0xb

    aput-object v5, v4, v16

    const-string v5, "e1ght"

    move/from16 v17, v0

    const-string v0, "eight"

    filled-new-array {v5, v0}, [Ljava/lang/String;

    move-result-object v0

    const/16 v5, 0xc

    aput-object v0, v4, v5

    const-string v0, "f0rty"

    filled-new-array {v0, v14}, [Ljava/lang/String;

    move-result-object v0

    const/16 v18, 0xd

    aput-object v0, v4, v18

    const-string v0, "f1fty"

    move/from16 v19, v2

    const-string v2, "fifty"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0xe

    aput-object v0, v4, v2

    const-string v0, "s1xty"

    move/from16 v20, v2

    const-string v2, "sixty"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0xf

    aput-object v0, v4, v2

    const-string v0, "zer0"

    move/from16 v21, v2

    const-string v2, "zero"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x10

    aput-object v0, v4, v2

    const-string v0, "f0ur"

    move/from16 v22, v2

    const-string v2, "four"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x11

    aput-object v0, v4, v2

    const-string v0, "f1ve"

    move/from16 v23, v2

    const-string v2, "five"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x12

    aput-object v0, v4, v2

    const-string v0, "n1ne"

    move/from16 v24, v2

    const-string v2, "nine"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x13

    aput-object v0, v4, v2

    const-string v0, "0ne"

    move/from16 v25, v2

    const-string v2, "one"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x14

    aput-object v0, v4, v2

    const-string v0, "tw0"

    const-string v2, "two"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x15

    aput-object v0, v4, v2

    const-string v0, "s1x"

    const-string v2, "six"

    filled-new-array {v0, v2}, [Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0x16

    aput-object v0, v4, v2

    const/16 v0, 0x48

    new-array v0, v0, [[Ljava/lang/String;

    const-string v2, "twenty[\\W_]{0,3}1"

    move/from16 v26, v3

    const-string v3, "twenty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v26

    const-string v2, "twenty[\\W_]{0,3}2"

    const-string v3, "twenty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v17

    const-string v2, "twenty[\\W_]{0,3}3"

    const-string v3, "twenty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v6

    const-string v2, "twenty[\\W_]{0,3}4"

    const-string v3, "twenty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v7

    const-string v2, "twenty[\\W_]{0,3}5"

    const-string v3, "twenty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v8

    const-string v2, "twenty[\\W_]{0,3}6"

    const-string v3, "twenty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v9

    const-string v2, "twenty[\\W_]{0,3}7"

    const-string v3, "twenty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v10

    const-string v2, "twenty[\\W_]{0,3}8"

    const-string v3, "twenty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v11

    const-string v2, "twenty[\\W_]{0,3}9"

    const-string v3, "twenty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v12

    const-string v2, "thirty[\\W_]{0,3}1"

    const-string v3, "thirty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v13

    const-string v2, "thirty[\\W_]{0,3}2"

    const-string v3, "thirty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v15

    const-string v2, "thirty[\\W_]{0,3}3"

    const-string v3, "thirty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v16

    const-string v2, "thirty[\\W_]{0,3}4"

    const-string v3, "thirty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v5

    const-string v2, "thirty[\\W_]{0,3}5"

    const-string v3, "thirty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v18

    const-string v2, "thirty[\\W_]{0,3}6"

    const-string v3, "thirty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v20

    const-string v2, "thirty[\\W_]{0,3}7"

    const-string v3, "thirty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v21

    const-string v2, "thirty[\\W_]{0,3}8"

    const-string v3, "thirty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v22

    const-string v2, "thirty[\\W_]{0,3}9"

    const-string v3, "thirty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v23

    const-string v2, "forty[\\W_]{0,3}1"

    const-string v3, "forty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v24

    const-string v2, "forty[\\W_]{0,3}2"

    const-string v3, "forty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v25

    const-string v2, "forty[\\W_]{0,3}3"

    const-string v3, "forty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x14

    aput-object v2, v0, v3

    const-string v2, "forty[\\W_]{0,3}4"

    const-string v3, "forty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x15

    aput-object v2, v0, v3

    const-string v2, "forty[\\W_]{0,3}5"

    const-string v3, "forty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x16

    aput-object v2, v0, v3

    const-string v2, "forty[\\W_]{0,3}6"

    const-string v3, "forty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    aput-object v2, v0, v19

    const-string v2, "forty[\\W_]{0,3}7"

    const-string v3, "forty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x18

    aput-object v2, v0, v3

    const-string v2, "forty[\\W_]{0,3}8"

    const-string v3, "forty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x19

    aput-object v2, v0, v3

    const-string v2, "forty[\\W_]{0,3}9"

    const-string v3, "forty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1a

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}1"

    const-string v3, "fifty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1b

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}2"

    const-string v3, "fifty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1c

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}3"

    const-string v3, "fifty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1d

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}4"

    const-string v3, "fifty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1e

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}5"

    const-string v3, "fifty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x1f

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}6"

    const-string v3, "fifty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x20

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}7"

    const-string v3, "fifty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x21

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}8"

    const-string v3, "fifty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x22

    aput-object v2, v0, v3

    const-string v2, "fifty[\\W_]{0,3}9"

    const-string v3, "fifty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x23

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}1"

    const-string v3, "sixty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x24

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}2"

    const-string v3, "sixty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x25

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}3"

    const-string v3, "sixty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x26

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}4"

    const-string v3, "sixty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x27

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}5"

    const-string v3, "sixty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x28

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}6"

    const-string v3, "sixty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x29

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}7"

    const-string v3, "sixty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2a

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}8"

    const-string v3, "sixty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2b

    aput-object v2, v0, v3

    const-string v2, "sixty[\\W_]{0,3}9"

    const-string v3, "sixty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2c

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}1"

    const-string v3, "seventy-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2d

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}2"

    const-string v3, "seventy-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2e

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}3"

    const-string v3, "seventy-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x2f

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}4"

    const-string v3, "seventy-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x30

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}5"

    const-string v3, "seventy-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x31

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}6"

    const-string v3, "seventy-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x32

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}7"

    const-string v3, "seventy-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x33

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}8"

    const-string v3, "seventy-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x34

    aput-object v2, v0, v3

    const-string v2, "seventy[\\W_]{0,3}9"

    const-string v3, "seventy-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x35

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}1"

    const-string v3, "eighty-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x36

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}2"

    const-string v3, "eighty-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x37

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}3"

    const-string v3, "eighty-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x38

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}4"

    const-string v3, "eighty-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x39

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}5"

    const-string v3, "eighty-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3a

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}6"

    const-string v3, "eighty-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3b

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}7"

    const-string v3, "eighty-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3c

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}8"

    const-string v3, "eighty-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3d

    aput-object v2, v0, v3

    const-string v2, "eighty[\\W_]{0,3}9"

    const-string v3, "eighty-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3e

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}1"

    const-string v3, "ninety-one"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x3f

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}2"

    const-string v3, "ninety-two"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x40

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}3"

    const-string v3, "ninety-three"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x41

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}4"

    const-string v3, "ninety-four"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x42

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}5"

    const-string v3, "ninety-five"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x43

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}6"

    const-string v3, "ninety-six"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x44

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}7"

    const-string v3, "ninety-seven"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x45

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}8"

    const-string v3, "ninety-eight"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x46

    aput-object v2, v0, v3

    const-string v2, "ninety[\\W_]{0,3}9"

    const-string v3, "ninety-nine"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x47

    aput-object v2, v0, v3

    const/16 v2, 0x48

    new-array v2, v2, [[Ljava/lang/String;

    const-string v3, "twenty-one"

    move/from16 v27, v5

    const-string v5, "21"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v26

    const-string v3, "twenty-two"

    const-string v5, "22"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v17

    const-string v3, "twenty-three"

    const-string v5, "23"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v6

    const-string v3, "twenty-four"

    const-string v5, "24"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v7

    const-string v3, "twenty-five"

    const-string v5, "25"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v8

    const-string v3, "twenty-six"

    const-string v5, "26"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v9

    const-string v3, "twenty-seven"

    const-string v5, "27"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v10

    const-string v3, "twenty-eight"

    const-string v5, "28"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v11

    const-string v3, "twenty-nine"

    const-string v5, "29"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v12

    const-string v3, "thirty-one"

    const-string v5, "31"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v13

    const-string v3, "thirty-two"

    const-string v5, "32"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v15

    const-string v3, "thirty-three"

    const-string v5, "33"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v16

    const-string v3, "thirty-four"

    const-string v5, "34"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v27

    const-string v3, "thirty-five"

    const-string v5, "35"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v18

    const-string v3, "thirty-six"

    const-string v5, "36"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v20

    const-string v3, "thirty-seven"

    const-string v5, "37"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v21

    const-string v3, "thirty-eight"

    const-string v5, "38"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v22

    const-string v3, "thirty-nine"

    const-string v5, "39"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v23

    const-string v3, "forty-one"

    const-string v5, "41"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v24

    const-string v3, "forty-two"

    const-string v5, "42"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v25

    const-string v3, "forty-three"

    const-string v5, "43"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x14

    aput-object v3, v2, v5

    const-string v3, "forty-four"

    const-string v5, "44"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x15

    aput-object v3, v2, v5

    const-string v3, "forty-five"

    const-string v5, "45"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x16

    aput-object v3, v2, v5

    const-string v3, "forty-six"

    const-string v5, "46"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    aput-object v3, v2, v19

    const-string v3, "forty-seven"

    const-string v5, "47"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x18

    aput-object v3, v2, v5

    const-string v3, "forty-eight"

    const-string v5, "48"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x19

    aput-object v3, v2, v5

    const-string v3, "forty-nine"

    const-string v5, "49"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1a

    aput-object v3, v2, v5

    const-string v3, "fifty-one"

    const-string v5, "51"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1b

    aput-object v3, v2, v5

    const-string v3, "fifty-two"

    const-string v5, "52"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1c

    aput-object v3, v2, v5

    const-string v3, "fifty-three"

    const-string v5, "53"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1d

    aput-object v3, v2, v5

    const-string v3, "fifty-four"

    const-string v5, "54"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1e

    aput-object v3, v2, v5

    const-string v3, "fifty-five"

    const-string v5, "55"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x1f

    aput-object v3, v2, v5

    const-string v3, "fifty-six"

    const-string v5, "56"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x20

    aput-object v3, v2, v5

    const-string v3, "fifty-seven"

    const-string v5, "57"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x21

    aput-object v3, v2, v5

    const-string v3, "fifty-eight"

    const-string v5, "58"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x22

    aput-object v3, v2, v5

    const-string v3, "fifty-nine"

    const-string v5, "59"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x23

    aput-object v3, v2, v5

    const-string v3, "sixty-one"

    const-string v5, "61"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x24

    aput-object v3, v2, v5

    const-string v3, "sixty-two"

    const-string v5, "62"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x25

    aput-object v3, v2, v5

    const-string v3, "sixty-three"

    const-string v5, "63"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x26

    aput-object v3, v2, v5

    const-string v3, "sixty-four"

    const-string v5, "64"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x27

    aput-object v3, v2, v5

    const-string v3, "sixty-five"

    const-string v5, "65"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x28

    aput-object v3, v2, v5

    const-string v3, "sixty-six"

    const-string v5, "66"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x29

    aput-object v3, v2, v5

    const-string v3, "sixty-seven"

    const-string v5, "67"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2a

    aput-object v3, v2, v5

    const-string v3, "sixty-eight"

    const-string v5, "68"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2b

    aput-object v3, v2, v5

    const-string v3, "sixty-nine"

    const-string v5, "69"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2c

    aput-object v3, v2, v5

    const-string v3, "seventy-one"

    const-string v5, "71"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2d

    aput-object v3, v2, v5

    const-string v3, "seventy-two"

    const-string v5, "72"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2e

    aput-object v3, v2, v5

    const-string v3, "seventy-three"

    const-string v5, "73"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x2f

    aput-object v3, v2, v5

    const-string v3, "seventy-four"

    const-string v5, "74"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x30

    aput-object v3, v2, v5

    const-string v3, "seventy-five"

    const-string v5, "75"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x31

    aput-object v3, v2, v5

    const-string v3, "seventy-six"

    const-string v5, "76"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x32

    aput-object v3, v2, v5

    const-string v3, "seventy-seven"

    const-string v5, "77"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x33

    aput-object v3, v2, v5

    const-string v3, "seventy-eight"

    const-string v5, "78"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x34

    aput-object v3, v2, v5

    const-string v3, "seventy-nine"

    const-string v5, "79"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x35

    aput-object v3, v2, v5

    const-string v3, "eighty-one"

    const-string v5, "81"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x36

    aput-object v3, v2, v5

    const-string v3, "eighty-two"

    const-string v5, "82"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x37

    aput-object v3, v2, v5

    const-string v3, "eighty-three"

    const-string v5, "83"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x38

    aput-object v3, v2, v5

    const-string v3, "eighty-four"

    const-string v5, "84"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x39

    aput-object v3, v2, v5

    const-string v3, "eighty-five"

    const-string v5, "85"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3a

    aput-object v3, v2, v5

    const-string v3, "eighty-six"

    const-string v5, "86"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3b

    aput-object v3, v2, v5

    const-string v3, "eighty-seven"

    const-string v5, "87"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3c

    aput-object v3, v2, v5

    const-string v3, "eighty-eight"

    const-string v5, "88"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3d

    aput-object v3, v2, v5

    const-string v3, "eighty-nine"

    const-string v5, "89"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3e

    aput-object v3, v2, v5

    const-string v3, "ninety-one"

    const-string v5, "91"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x3f

    aput-object v3, v2, v5

    const-string v3, "ninety-two"

    const-string v5, "92"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x40

    aput-object v3, v2, v5

    const-string v3, "ninety-three"

    const-string v5, "93"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x41

    aput-object v3, v2, v5

    const-string v3, "ninety-four"

    const-string v5, "94"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x42

    aput-object v3, v2, v5

    const-string v3, "ninety-five"

    const-string v5, "95"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x43

    aput-object v3, v2, v5

    const-string v3, "ninety-six"

    const-string v5, "96"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x44

    aput-object v3, v2, v5

    const-string v3, "ninety-seven"

    const-string v5, "97"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x45

    aput-object v3, v2, v5

    const-string v3, "ninety-eight"

    const-string v5, "98"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x46

    aput-object v3, v2, v5

    const-string v3, "ninety-nine"

    const-string v5, "99"

    filled-new-array {v3, v5}, [Ljava/lang/String;

    move-result-object v3

    const/16 v5, 0x47

    aput-object v3, v2, v5

    new-array v3, v6, [[Ljava/lang/String;

    const-string v5, "hundred"

    move/from16 v28, v6

    const-string v6, "00"

    filled-new-array {v5, v6}, [Ljava/lang/String;

    move-result-object v5

    aput-object v5, v3, v26

    const-string v5, "thousand"

    const-string v6, "000"

    filled-new-array {v5, v6}, [Ljava/lang/String;

    move-result-object v5

    aput-object v5, v3, v17

    const/16 v5, 0x1c

    new-array v5, v5, [[Ljava/lang/String;

    const-string v6, "seventeen"

    move/from16 v29, v7

    const-string v7, "17"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v26

    const-string v6, "thirteen"

    const-string v7, "13"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v17

    const-string v6, "fourteen"

    const-string v7, "14"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v28

    const-string v6, "eighteen"

    const-string v7, "18"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v29

    const-string v6, "nineteen"

    const-string v7, "19"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v8

    const-string v6, "fifteen"

    const-string v7, "15"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v9

    const-string v6, "sixteen"

    const-string v7, "16"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v10

    const-string v6, "seventy"

    const-string v7, "70"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v11

    const-string v6, "eleven"

    const-string v7, "11"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v12

    const-string v6, "twelve"

    const-string v7, "12"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v13

    const-string v6, "twenty"

    const-string v7, "20"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v15

    const-string v6, "thirty"

    const-string v7, "30"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v16

    const-string v6, "eighty"

    const-string v7, "80"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v27

    const-string v6, "ninety"

    const-string v7, "90"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v18

    const-string v6, "three"

    const-string v7, "3"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v20

    const-string v6, "seven"

    const-string v7, "7"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v21

    const-string v6, "eight"

    const-string v7, "8"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v22

    const-string v6, "40"

    filled-new-array {v14, v6}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v23

    const-string v6, "fifty"

    const-string v7, "50"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v24

    const-string v6, "sixty"

    const-string v7, "60"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v25

    const-string v6, "zero"

    const-string v7, "0"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x14

    aput-object v6, v5, v7

    const-string v6, "four"

    const-string v7, "4"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x15

    aput-object v6, v5, v7

    const-string v6, "five"

    const-string v7, "5"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x16

    aput-object v6, v5, v7

    const-string v6, "nine"

    const-string v7, "9"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    aput-object v6, v5, v19

    const-string v6, "one"

    const-string v7, "1"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x18

    aput-object v6, v5, v7

    const-string v6, "two"

    const-string v7, "2"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x19

    aput-object v6, v5, v7

    const-string v6, "six"

    const-string v7, "6"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x1a

    aput-object v6, v5, v7

    const-string v6, "ten"

    const-string v7, "10"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    const/16 v7, 0x1b

    aput-object v6, v5, v7

    new-array v6, v8, [[Ljava/lang/String;

    const-string v7, "oh"

    const-string v12, "0"

    filled-new-array {v7, v12}, [Ljava/lang/String;

    move-result-object v7

    aput-object v7, v6, v26

    const-string v7, "o"

    const-string v12, "0"

    filled-new-array {v7, v12}, [Ljava/lang/String;

    move-result-object v7

    aput-object v7, v6, v17

    const-string v7, "i"

    const-string v12, "1"

    filled-new-array {v7, v12}, [Ljava/lang/String;

    move-result-object v7

    aput-object v7, v6, v28

    const-string v7, "l"

    const-string v12, "1"

    filled-new-array {v7, v12}, [Ljava/lang/String;

    move-result-object v7

    aput-object v7, v6, v29

    new-array v7, v11, [[[Ljava/lang/String;

    aput-object v1, v7, v26

    aput-object v4, v7, v17

    aput-object v0, v7, v28

    aput-object v2, v7, v29

    aput-object v3, v7, v8

    aput-object v5, v7, v9

    aput-object v6, v7, v10

    sput-object v7, Lorg/apache/tika/sax/CleanPhoneText;->cleanSubstitutions:[[[Ljava/lang/String;

    return-void
.end method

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

.method public static clean(Ljava/lang/String;)Ljava/lang/String;
    .locals 10

    .line 1
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lorg/apache/tika/sax/CleanPhoneText;->cleanSubstitutions:[[[Ljava/lang/String;

    .line 8
    .line 9
    array-length v1, v0

    .line 10
    const/4 v2, 0x0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    if-ge v3, v1, :cond_1

    .line 13
    .line 14
    aget-object v4, v0, v3

    .line 15
    .line 16
    array-length v5, v4

    .line 17
    move v6, v2

    .line 18
    :goto_1
    if-ge v6, v5, :cond_0

    .line 19
    .line 20
    aget-object v7, v4, v6

    .line 21
    .line 22
    aget-object v8, v7, v2

    .line 23
    .line 24
    const/4 v9, 0x1

    .line 25
    aget-object v7, v7, v9

    .line 26
    .line 27
    invoke-virtual {p0, v8, v7}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    add-int/lit8 v6, v6, 0x1

    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    const-string v0, "[\\D+\\s]"

    .line 38
    .line 39
    const-string v1, ""

    .line 40
    .line 41
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0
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

.method public static extractPhoneNumbers(Ljava/lang/String;)Ljava/util/ArrayList;
    .locals 7
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            ")",
            "Ljava/util/ArrayList<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 1
    invoke-static {p0}, Lorg/apache/tika/sax/CleanPhoneText;->clean(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "([2-9]\\d{2}[2-9]\\d{6})"

    .line 6
    .line 7
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 18
    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    :goto_0
    invoke-virtual {v0, v2}, Ljava/util/regex/Matcher;->find(I)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_2

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    invoke-virtual {v0, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-virtual {v0, v3}, Ljava/util/regex/Matcher;->start(I)I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    invoke-virtual {v0, v3}, Ljava/util/regex/Matcher;->end(I)I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-lez v5, :cond_0

    .line 41
    .line 42
    add-int/lit8 v6, v5, -0x1

    .line 43
    .line 44
    invoke-virtual {p0, v6, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    const-string v5, ""

    .line 50
    .line 51
    :goto_1
    const-string v6, "82"

    .line 52
    .line 53
    invoke-virtual {v4, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 54
    .line 55
    .line 56
    move-result v6

    .line 57
    if-eqz v6, :cond_1

    .line 58
    .line 59
    const-string v6, "*"

    .line 60
    .line 61
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    if-eqz v5, :cond_1

    .line 66
    .line 67
    add-int/lit8 v2, v2, 0x2

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move v2, v3

    .line 74
    goto :goto_0

    .line 75
    :cond_2
    return-object v1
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
.end method

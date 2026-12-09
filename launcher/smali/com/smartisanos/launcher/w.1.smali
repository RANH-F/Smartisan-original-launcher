.class Lcom/smartisanos/launcher/w;
.super Lcom/smartisanos/smengine/n;
.source "ActivityProxy.java"

.implements Ljava/lang/Runnable;


# instance fields
.field private final windowCovered:Z

.field final synthetic this$0:Lcom/smartisanos/launcher/J;


# direct methods
.method constructor <init>(Lcom/smartisanos/launcher/J;IZ)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/smartisanos/launcher/w;->this$0:Lcom/smartisanos/launcher/J;

    invoke-direct {p0, p2}, Lcom/smartisanos/smengine/n;-><init>(I)V

    iput-boolean p3, p0, Lcom/smartisanos/launcher/w;->windowCovered:Z

    return-void
.end method


# virtual methods
.method public run()V
    .locals 2

    iget-boolean v1, p0, Lcom/smartisanos/launcher/w;->windowCovered:Z

    .line 1
    invoke-static {}, Lcom/smartisanos/launcher/ub;->getInstance()Lcom/smartisanos/launcher/ub;

    move-result-object p0

    const/16 v0, 0x2000

    invoke-virtual {p0, v0}, Lcom/smartisanos/launcher/ub;->S(I)Z

    move-result p0

    if-eqz p0, :cond_2

    .line 2
    if-nez v1, :force_release

    sget-boolean p0, Lcom/smartisanos/launcher/data/Constants;->ENABLE_LAUNCH_FLIP_ANIMATION:Z

    if-eqz p0, :cond_0

    .line 3
    :force_release
    invoke-static {}, Lcom/smartisanos/launcher/view/Eb;->getInstance()Lcom/smartisanos/launcher/view/Eb;

    move-result-object p0

    invoke-virtual {p0}, Lcom/smartisanos/launcher/view/Eb;->th()V

    if-eqz v1, :goto_0

    invoke-static {}, Lcom/smartisanos/smengine/Ra;->getInstance()Lcom/smartisanos/smengine/Ra;

    move-result-object p0

    invoke-virtual {p0}, Lcom/smartisanos/smengine/Ra;->wt()V

    invoke-static {}, Lcom/smartisanos/launcher/ub;->getInstance()Lcom/smartisanos/launcher/ub;

    move-result-object p0

    invoke-virtual {p0, v0}, Lcom/smartisanos/launcher/ub;->S(I)Z

    move-result p0

    if-nez p0, :goto_0

    const-string p0, "LAUNCH_SHADOW_CLEARED_WHILE_COVERED"

    invoke-static {p0}, Lcom/smartisanos/launcher/gesture/LauncherHomeCompat;->mark(Ljava/lang/String;)V

    goto :goto_0

    .line 4
    :cond_0
    sget-boolean p0, Lcom/smartisanos/launcher/va;->DBG:Z

    if-eqz p0, :cond_1

    invoke-static {}, Lcom/smartisanos/launcher/J;->access$000()Lcom/smartisanos/launcher/va;

    move-result-object p0

    const-string v0, "hideCellClickShadow onResume"

    invoke-virtual {p0, v0}, Lcom/smartisanos/launcher/va;->u(Ljava/lang/String;)V

    .line 5
    :cond_1
    invoke-static {}, Lcom/smartisanos/launcher/view/Eb;->getInstance()Lcom/smartisanos/launcher/view/Eb;

    move-result-object p0

    invoke-virtual {p0}, Lcom/smartisanos/launcher/view/Eb;->Nh()V

    :cond_2
    :goto_0
    return-void
.end method

.class public final Ldinboxfix/AutoRecover;
.super Ljava/lang/Object;
.source "AutoRecover.java"

# Dinbox fix: on an ExoPlayer stream error, reconnect to the same channel (like a channel change)
# instead of giving up. Up to 8 tries per 5 minutes, waiting 2, 4, 8, 16, 30, 30, 30, 30 s.
# After that the original error handling runs (the portal shows the error).

.implements Ljava/lang/Runnable;

.field private static url:Ljava/lang/String;
.field private static windowStart:J
.field private static count:I

.field private final w:Lw10;
.field private final u:Ljava/lang/String;

.method public constructor <init>(Lw10;Ljava/lang/String;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Ldinboxfix/AutoRecover;->w:Lw10;
    iput-object p2, p0, Ldinboxfix/AutoRecover;->u:Ljava/lang/String;
    return-void
.end method

# Called at the start of every play request (w10.i). A new channel resets the retry budget.
.method public static setUrl(Ljava/lang/String;)V
    .locals 3
    sget-object v0, Ldinboxfix/AutoRecover;->url:Ljava/lang/String;
    if-eqz p0, :store
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :store
    const/4 v1, 0x0
    sput v1, Ldinboxfix/AutoRecover;->count:I
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
    move-result-wide v1
    sput-wide v1, Ldinboxfix/AutoRecover;->windowStart:J
    :store
    sput-object p0, Ldinboxfix/AutoRecover;->url:Ljava/lang/String;
    return-void
.end method

# Called from w10.stop() / w10.release(): playback was stopped on purpose, so no reconnect.
.method public static cancel()V
    .locals 1
    const/4 v0, 0x0
    sput-object v0, Ldinboxfix/AutoRecover;->url:Ljava/lang/String;
    return-void
.end method

# Returns true if a reconnect was scheduled (the error is then not reported).
.method public static tryRecover(Lw10;Ljava/lang/Throwable;)Z
    .locals 8
    const/4 v7, 0x0
    sget-object v0, Ldinboxfix/AutoRecover;->url:Ljava/lang/String;
    if-eqz v0, :no
    if-eqz p0, :no

    # The server answered with an HTTP status (402/403/404/5xx...): usually an expired stream link.
    # Let the portal handle it - it fetches a fresh link. Retrying the same URL would not help.
    if-eqz p1, :notcode
    invoke-virtual {p1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;
    move-result-object v1
    instance-of v1, v1, Lv90$e;
    if-eqz v1, :notcode
    const-string v5, "DinboxFix"
    const-string v6, "HTTP status error - left to the portal (fresh link)"
    invoke-static {v5, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    return v7
    :notcode

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
    move-result-wide v1
    sget-wide v3, Ldinboxfix/AutoRecover;->windowStart:J
    sub-long v3, v1, v3
    const-wide/32 v5, 0x493e0
    cmp-long v3, v3, v5
    if-lez v3, :inwindow
    sput-wide v1, Ldinboxfix/AutoRecover;->windowStart:J
    sput v7, Ldinboxfix/AutoRecover;->count:I
    :inwindow

    sget v3, Ldinboxfix/AutoRecover;->count:I
    const/16 v4, 0x8
    if-ge v3, v4, :giveup
    add-int/lit8 v3, v3, 0x1
    sput v3, Ldinboxfix/AutoRecover;->count:I

    # delay = min(1000 << count, 30000) ms
    const/16 v4, 0x3e8
    shl-int v4, v4, v3
    const/16 v5, 0x5
    if-lt v3, v5, :delayok
    const/16 v4, 0x7530
    goto :delayset
    :delayok
    const/16 v5, 0x7530
    if-le v4, v5, :delayset
    move v4, v5
    :delayset

    const-string v5, "DinboxFix"
    new-instance v6, Ljava/lang/StringBuilder;
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V
    const-string v1, "stream error, reconnecting #"
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    const-string v1, " in ms "
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v6
    invoke-static {v5, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    new-instance v5, Landroid/os/Handler;
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v6
    invoke-direct {v5, v6}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
    new-instance v6, Ldinboxfix/AutoRecover;
    invoke-direct {v6, p0, v0}, Ldinboxfix/AutoRecover;-><init>(Lw10;Ljava/lang/String;)V
    int-to-long v1, v4
    invoke-virtual {v5, v6, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    const/4 v0, 0x1
    return v0

    :giveup
    const-string v5, "DinboxFix"
    const-string v6, "stream error, retry limit reached - reporting the error"
    invoke-static {v5, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :no
    return v7
.end method

# Reconnect, unless the channel was changed or playback was stopped in the meantime.
.method public run()V
    .locals 3
    :try_start
    iget-object v0, p0, Ldinboxfix/AutoRecover;->u:Ljava/lang/String;
    sget-object v1, Ldinboxfix/AutoRecover;->url:Ljava/lang/String;
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :done
    iget-object v1, p0, Ldinboxfix/AutoRecover;->w:Lw10;
    invoke-virtual {v1, v0}, Lw10;->i(Ljava/lang/String;)V
    :try_end
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :caught
    :done
    return-void
    :caught
    move-exception v0
    const-string v1, "DinboxFix"
    const-string v2, "reconnect failed"
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    return-void
.end method

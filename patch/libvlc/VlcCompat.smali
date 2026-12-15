.class public final Ldinboxfix/VlcCompat;
.super Ljava/lang/Object;
.source "VlcCompat.smali"

# Dinbox Reborn: Dinbox's own libVLC 3.0.15 build had MediaPlayer(ILibVLC, String deinterlaceMode); the official
# libVLC package only has MediaPlayer(ILibVLC). zu1 now calls newPlayer(); the mode ("mean" when Dinbox's
# deinterlace setting is on, else null) is given to every channel as the media options
# ":deinterlace=1 :deinterlace-mode=<mode>" (media(), called right before MediaPlayer.setMedia), plus
# ":adaptive-logic=highest" for every channel and film (highest quality, 15 Dec).

.field public static mode:Ljava/lang/String;

.method private constructor <init>()V
    .registers 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public static newPlayer(Lorg/videolan/libvlc/interfaces/ILibVLC;Ljava/lang/String;)Lorg/videolan/libvlc/MediaPlayer;
    .registers 4
    sput-object p1, Ldinboxfix/VlcCompat;->mode:Ljava/lang/String;
    new-instance v0, Lorg/videolan/libvlc/MediaPlayer;
    invoke-direct {v0, p0}, Lorg/videolan/libvlc/MediaPlayer;-><init>(Lorg/videolan/libvlc/interfaces/ILibVLC;)V
    const-string v1, "DinboxFix"
    const-string v2, "player: VLC (libVLC 3.7.8, VLC 3.0.25)"
    invoke-static {v1, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    return-object v0
.end method

.method public static media(Lorg/videolan/libvlc/Media;)V
    .registers 4
    if-eqz p0, :done
    # always the highest-quality variant of an HLS/DASH stream (user, 15 Dec), like Media3's forceHighestSupportedBitrate
    const-string v1, ":adaptive-logic=highest"
    invoke-virtual {p0, v1}, Lorg/videolan/libvlc/Media;->addOption(Ljava/lang/String;)V
    sget-object v0, Ldinboxfix/VlcCompat;->mode:Ljava/lang/String;
    if-eqz v0, :done
    const-string v1, ":deinterlace=1"
    invoke-virtual {p0, v1}, Lorg/videolan/libvlc/Media;->addOption(Ljava/lang/String;)V
    new-instance v1, Ljava/lang/StringBuilder;
    const-string v2, ":deinterlace-mode="
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {p0, v1}, Lorg/videolan/libvlc/Media;->addOption(Ljava/lang/String;)V
    :done
    return-void
.end method

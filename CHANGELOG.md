# Changelog

## 2.6.1-fix2 (versionCode 2060102) - 30 Nov 2026
* **Auto-reconnect.** When a live stream fails (network, IO, behind live window, decoder), the
  app reconnects to the same channel by itself: up to 8 tries in 5 min, waiting 2/4/8/16/30 s
  between them. Before, the screen stayed black until a channel change.
* HTTP status errors (402/403/404/5xx) are still handed to the portal, which fetches a fresh link.
* Fixed a timer thread leak during buffering (`StbPlayer.a1` / `e1`).
* New version number, so it updates in place over fix1 builds signed with the same key.

## 2.6.1-fix1 (versionCode 2060100) - 30 Nov 2026
* ExoPlayer is the default player (`defaultActivePlayer=exoplayer`, `overrideActivePlayer=true`).
  This fixes Fire OS `mediaserver` growing by about 9 MB/min with the native player.

## 2.6.1 - original vendor release

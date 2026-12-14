package org.videolan.libvlc.interfaces;

/** Compile-time stub of libVLC 4.0's IMedia (only what dinboxfix.Vlc4 uses). */
public interface IMedia {
    Track[] getTracks();
    Stats getStats();

    abstract class Track {
        public final int type; public final String id; public final String codec; public final String language;
        public final String description; public final String name; public final boolean selected;
        protected Track() { type = 0; id = null; codec = null; language = null; description = null; name = null; selected = false; throw new RuntimeException(); }
        public static class Type { private Type() {} }
    }
    class AudioTrack extends Track { public final int channels; public final int rate; private AudioTrack() { channels = 0; rate = 0; } }
    class VideoTrack extends Track { public final int frameRateNum; public final int frameRateDen; private VideoTrack() { frameRateNum = 0; frameRateDen = 0; } }
    class Stats { public final long decodedVideo; public final long displayedPictures; private Stats() { decodedVideo = 0; displayedPictures = 0; } }
}

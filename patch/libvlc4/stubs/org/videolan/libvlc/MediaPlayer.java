package org.videolan.libvlc;

import org.videolan.libvlc.interfaces.IMedia;

/** Compile-time stub of libVLC 4.0's MediaPlayer (only what dinboxfix.Vlc4 uses) + the 3.x TrackDescription
 *  that Dinbox's player code expects; TrackDescription is shipped in the APK, the rest is not. */
public class MediaPlayer {
    public IMedia getMedia() { throw new RuntimeException(); }
    public IMedia.Track[] getTracks(int type) { throw new RuntimeException(); }
    public IMedia.Track getSelectedTrack(int type) { throw new RuntimeException(); }
    public boolean selectTrack(String id) { throw new RuntimeException(); }
    public void unselectTrackType(int type) { throw new RuntimeException(); }

    public static class TrackDescription {
        public final int id;
        public final String name;
        public TrackDescription(int id, String name) { this.id = id; this.name = name; }
    }
}

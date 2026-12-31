package dinboxfix;

/**
 * fix14: the audio track of each channel is remembered. One line per channel: language | place | number of tracks |
 * u (picked by the user) or a (what the portal chose by itself). Pure logic, so it can be tested without a TV.
 */
final class AudioMemory {
    final String lang; final int at, of; final boolean user;
    AudioMemory(String lang, int at, int of, boolean user) { this.lang = lang == null || "und".equals(lang) ? "" : lang.replace("|", ""); this.at = at; this.of = of; this.user = user; }
    String save() { return lang + "|" + at + "|" + of + "|" + (user ? "u" : "a"); }
    static AudioMemory load(String s) {
        if (s == null) return null;
        String[] p = s.split("\\|", -1);
        if (p.length != 4) return null;
        try { return new AudioMemory(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), "u".equals(p[3])); } catch (NumberFormatException e) { return null; }
    }
    /** Which of the channel's tracks (their languages, "" = none) this means now; -1 = none of them. */
    int find(String[] langs) {
        if (at >= 0 && at < langs.length && of == langs.length && lang.equals(langs[at])) return at;     // nothing changed
        if (lang.length() == 0) return -1;
        for (int i = 0; i < langs.length; i++) if (lang.equals(langs[i])) return i;                       // the tracks changed places
        return -1;
    }
    /** The language most channels use (for a channel never seen before); at equal numbers Romanian, then the first one. "" = nothing kept yet. */
    static String main(java.util.Collection<String> all) {
        java.util.TreeMap<String, Integer> n = new java.util.TreeMap<String, Integer>();
        for (String s : all) { AudioMemory m = load(s); if (m != null && m.lang.length() > 0) n.put(m.lang, (n.containsKey(m.lang) ? n.get(m.lang) : 0) + 1); }
        String best = "";
        for (String l : n.keySet()) if (best.length() == 0 || n.get(l) > n.get(best) || (n.get(l).equals(n.get(best)) && "ro".equals(l))) best = l;
        return best;
    }
    /** The first track in this language; -1 = none. */
    static int first(String lang, String[] langs) { if (lang.length() > 0) for (int i = 0; i < langs.length; i++) if (lang.equals(langs[i])) return i; return -1; }
    /** What to keep: the portal's own choice never replaces the user's. */
    static boolean replaces(AudioMemory was, AudioMemory now) { return was == null || now.user || !was.user; }
}

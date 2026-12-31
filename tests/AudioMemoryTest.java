package dinboxfix;
public class AudioMemoryTest {
  static int ok, bad; static void t(String n, boolean c) { if (c) ok++; else bad++; System.out.println((c ? "PASS " : "FAIL ") + n); }
  static String[] l(String... a) { return a; }
  static AudioMemory r(AudioMemory m) { return AudioMemory.load(m.save()); }
  public static void main(String[] a) {
    AudioMemory en = r(new AudioMemory("en", 1, 2, true)), ro = r(new AudioMemory("ro", 0, 2, false)), no = r(new AudioMemory(null, 1, 2, true));
    t("saved and read back", en.lang.equals("en") && en.at == 1 && en.of == 2 && en.user && !ro.user && no.lang.equals(""));
    t("same tracks", en.find(l("ro", "en")) == 1 && ro.find(l("ro", "en")) == 0); t("changed places: by language", en.find(l("en", "ro")) == 0 && en.find(l("ro", "fr", "en")) == 2);
    t("language gone: none", en.find(l("ro", "fr")) == -1 && en.find(l()) == -1); t("no language: by place", no.find(l("", "")) == 1); t("no language, other number of tracks: none", no.find(l("", "", "")) == -1); t("place now has a language: none", no.find(l("ro", "en")) == -1);
    t("two of one language keep the place", r(new AudioMemory("ro", 1, 2, true)).find(l("ro", "ro")) == 1);
    t("user replaces all, portal only itself", AudioMemory.replaces(null, ro) && AudioMemory.replaces(ro, en) && !AudioMemory.replaces(en, ro) && AudioMemory.replaces(ro, ro) && AudioMemory.replaces(en, no));
    t("damaged entries", AudioMemory.load(null) == null && AudioMemory.load("ro") == null && AudioMemory.load("ro|x|2|u") == null && r(new AudioMemory("und", 0, 1, true)).lang.equals(""));
    java.util.List<String> A = java.util.Arrays.asList("ro|0|2|a", "en|1|2|u", "ro|0|1|a", "|0|2|a", "x");
    t("main language: most channels", AudioMemory.main(A).equals("ro")); t("equal: Romanian", AudioMemory.main(java.util.Arrays.asList("en|1|2|u", "ro|0|2|a")).equals("ro") && AudioMemory.main(java.util.Arrays.asList("ro|0|2|a", "en|1|2|u")).equals("ro"));
    t("mostly English: English", AudioMemory.main(java.util.Arrays.asList("en|1|2|u", "en|1|2|u", "ro|0|2|a")).equals("en")); t("nothing kept: none", AudioMemory.main(new java.util.ArrayList<String>()).equals("") && AudioMemory.first("", l("", "")) == -1);
    t("first track of a language", AudioMemory.first("ro", l("en", "ro", "ro")) == 1 && AudioMemory.first("fr", l("en")) == -1);
    System.out.println(ok + " ok, " + bad + " failed"); } }

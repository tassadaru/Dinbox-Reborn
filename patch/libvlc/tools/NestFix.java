import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/**
 * Java 11 "nest-based access": a class and its inner classes may use each other's private fields, methods and
 * constructors directly. Android (ART) only allows that inside one class, so it throws IllegalAccessError
 * (seen with libVLC 3.7.8: AWindow -> private AWindow$SurfaceTextureThread.<init>()). Java 8 compilers instead
 * made such members reachable; this does the same:
 *  - every private member that another class of the jar uses loses `private` (becomes package-private; nest
 *    members are always in the same package);
 *  - calls to such a method that were `invokespecial` (private call in its own class) become `invokevirtual`
 *    (`invokeinterface` in an interface), because a non-private instance method must be called virtually;
 *  - NestHost/NestMembers attributes are dropped.
 * Usage: java NestFix in.jar out.jar
 */
public class NestFix {
    public static void main(String[] a) throws Exception {
        Map<String, ClassNode> classes = new LinkedHashMap<>();
        Map<String, byte[]> other = new LinkedHashMap<>();
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(a[0]))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                byte[] b = in.readAllBytes();
                if (e.getName().endsWith(".class")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, 0);
                    classes.put(cn.name, cn);
                } else if (!e.isDirectory()) other.put(e.getName(), b);
            }
        }
        // 1. private members used from another class
        Set<String> opened = new HashSet<>();               // owner.name+desc (desc "" for fields: owner.name:)
        for (ClassNode cn : classes.values())
            for (MethodNode m : cn.methods)
                for (AbstractInsnNode i : m.instructions) {
                    String owner = null, key = null;
                    if (i instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) i; owner = mi.owner; key = mi.owner + "." + mi.name + mi.desc; }
                    else if (i instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) i; owner = fi.owner; key = fi.owner + "." + fi.name + ":"; }
                    if (owner == null || owner.equals(cn.name)) continue;
                    ClassNode o = classes.get(owner);
                    if (o == null) continue;
                    if (i instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) i;
                        for (MethodNode om : o.methods) if (om.name.equals(mi.name) && om.desc.equals(mi.desc) && (om.access & Opcodes.ACC_PRIVATE) != 0) opened.add(key);
                    } else {
                        FieldInsnNode fi = (FieldInsnNode) i;
                        for (FieldNode of : o.fields) if (of.name.equals(fi.name) && (of.access & Opcodes.ACC_PRIVATE) != 0) opened.add(key);
                    }
                }
        int fields = 0, methods = 0, calls = 0;
        for (ClassNode cn : classes.values()) {
            for (FieldNode f : cn.fields) if (opened.contains(cn.name + "." + f.name + ":")) { f.access &= ~Opcodes.ACC_PRIVATE; fields++; }
            for (MethodNode m : cn.methods) if (opened.contains(cn.name + "." + m.name + m.desc)) { m.access &= ~Opcodes.ACC_PRIVATE; methods++; }
            cn.nestHostClass = null;
            cn.nestMembers = null;
        }
        // 2. calls to opened (now non-private) instance methods: invokespecial -> invokevirtual/invokeinterface
        for (ClassNode cn : classes.values())
            for (MethodNode m : cn.methods)
                for (AbstractInsnNode i : m.instructions) {
                    if (!(i instanceof MethodInsnNode)) continue;
                    MethodInsnNode mi = (MethodInsnNode) i;
                    if (mi.name.equals("<init>") || !opened.contains(mi.owner + "." + mi.name + mi.desc)) continue;
                    if (mi.getOpcode() == Opcodes.INVOKESPECIAL) {
                        ClassNode o = classes.get(mi.owner);
                        boolean itf = o != null && (o.access & Opcodes.ACC_INTERFACE) != 0;
                        mi.setOpcode(itf ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL);
                        mi.itf = itf;
                        calls++;
                    }
                }
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (ClassNode cn : classes.values()) {
                ClassWriter cw = new ClassWriter(0);
                cn.accept(cw);
                out.putNextEntry(new ZipEntry(cn.name + ".class"));
                out.write(cw.toByteArray());
                out.closeEntry();
            }
            for (Map.Entry<String, byte[]> e : other.entrySet()) {
                out.putNextEntry(new ZipEntry(e.getKey()));
                out.write(e.getValue());
                out.closeEntry();
            }
        }
        System.out.println("NestFix: opened " + fields + " fields, " + methods + " methods; " + calls + " calls made virtual");
    }
}

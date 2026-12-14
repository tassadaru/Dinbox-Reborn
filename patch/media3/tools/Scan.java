import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public class Scan {
    public static void main(String[] a) throws Exception {
        final Map<String, Integer> found = new TreeMap<>();
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(a[0]))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                if (!e.getName().endsWith(".class")) continue;
                byte[] b = in.readAllBytes();
                new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
                    public MethodVisitor visitMethod(int ac, String n, String d, String s, String[] ex) {
                        return new MethodVisitor(Opcodes.ASM9) {
                            public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                                if (itf && (op == Opcodes.INVOKESTATIC || op == Opcodes.INVOKESPECIAL) && (owner.startsWith("java/") || owner.startsWith("android/")))
                                    found.merge(owner + "." + name + desc + (op == Opcodes.INVOKESPECIAL ? " [super]" : ""), 1, Integer::sum);
                            }
                        };
                    }
                }, 0);
            }
        }
        for (Map.Entry<String, Integer> e : found.entrySet()) System.out.println(e.getValue() + " " + e.getKey());
    }
}

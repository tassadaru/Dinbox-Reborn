import org.objectweb.asm.*;
import java.io.*;
import java.util.zip.*;
/** Copies a jar, dropping class-retention (invisible) annotations, which old dx can't always parse. */
public class Strip {
    public static void main(String[] a) throws Exception {
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(a[0])); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                byte[] b = in.readAllBytes();
                if (e.getName().endsWith(".class")) {
                    ClassReader r = new ClassReader(b);
                    ClassWriter w = new ClassWriter(0);
                    r.accept(new ClassVisitor(Opcodes.ASM9, w) {
                        public AnnotationVisitor visitAnnotation(String d, boolean v) { return v ? super.visitAnnotation(d, v) : null; }
                        public AnnotationVisitor visitTypeAnnotation(int t, TypePath p, String d, boolean v) { return null; }
                        public FieldVisitor visitField(int ac, String n, String d, String s, Object val) {
                            return new FieldVisitor(Opcodes.ASM9, super.visitField(ac, n, d, s, val)) {
                                public AnnotationVisitor visitAnnotation(String d2, boolean v) { return v ? super.visitAnnotation(d2, v) : null; }
                                public AnnotationVisitor visitTypeAnnotation(int t, TypePath p, String d2, boolean v) { return null; } };
                        }
                        public MethodVisitor visitMethod(int ac, String n, String d, String s, String[] ex) {
                            return new MethodVisitor(Opcodes.ASM9, super.visitMethod(ac, n, d, s, ex)) {
                                public AnnotationVisitor visitAnnotation(String d2, boolean v) { return v ? super.visitAnnotation(d2, v) : null; }
                                public void visitAnnotableParameterCount(int c, boolean v) { if (v) super.visitAnnotableParameterCount(c, v); }
                                public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                                    // static Java 8 interface methods -> dinboxfix/J8 stand-ins (loadable on Android 5-7)
                                    if (op == Opcodes.INVOKESTATIC && itf && ((owner.equals("java/util/Comparator") && name.equals("comparing"))
                                            || (owner.equals("java/util/function/Function") && name.equals("identity"))
                                            || (owner.equals("java/util/stream/Collector") && name.equals("of")))) {
                                        super.visitMethodInsn(op, "dinboxfix/J8", name, desc, false);
                                        return;
                                    }
                                    super.visitMethodInsn(op, owner, name, desc, itf);
                                }
                                public AnnotationVisitor visitParameterAnnotation(int p, String d2, boolean v) { return v ? super.visitParameterAnnotation(p, d2, v) : null; }
                                public AnnotationVisitor visitTypeAnnotation(int t, TypePath p, String d2, boolean v) { return null; }
                                public AnnotationVisitor visitInsnAnnotation(int t, TypePath p, String d2, boolean v) { return null; }
                                public AnnotationVisitor visitLocalVariableAnnotation(int t, TypePath p, Label[] s2, Label[] e2, int[] i, String d2, boolean v) { return null; }
                                public AnnotationVisitor visitTryCatchAnnotation(int t, TypePath p, String d2, boolean v) { return null; } };
                        }
                    }, 0);
                    b = w.toByteArray();
                }
                out.putNextEntry(new ZipEntry(e.getName())); out.write(b); out.closeEntry();
            }
        }
    }
}

package sun.misc;
public final class Unsafe {
  public static Unsafe getUnsafe() { return null; }
  public native boolean compareAndSwapInt(Object o, long off, int e, int x);
  public native boolean compareAndSwapLong(Object o, long off, long e, long x);
  public native boolean compareAndSwapObject(Object o, long off, Object e, Object x);
  public native long objectFieldOffset(java.lang.reflect.Field f);
  public native void putObject(Object o, long off, Object x);
  public native int arrayBaseOffset(Class<?> c);
  public native int arrayIndexScale(Class<?> c);
  public native long getLong(Object o, long off);
  public native void putLong(Object o, long off, long x);
}

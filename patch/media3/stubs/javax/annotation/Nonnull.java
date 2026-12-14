package javax.annotation; import javax.annotation.meta.When; import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface Nonnull { When when() default When.ALWAYS; }

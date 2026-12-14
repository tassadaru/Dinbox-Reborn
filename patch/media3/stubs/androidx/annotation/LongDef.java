package androidx.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.SOURCE) public @interface LongDef { long[] value() default {}; boolean flag() default false; boolean open() default false; }

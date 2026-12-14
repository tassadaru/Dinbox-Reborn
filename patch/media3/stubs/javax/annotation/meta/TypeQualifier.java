package javax.annotation.meta; public @interface TypeQualifier { Class<?> applicableTo() default Object.class; }

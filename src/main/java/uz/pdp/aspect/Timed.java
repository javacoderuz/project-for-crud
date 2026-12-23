package uz.pdp.aspect;

import java.lang.annotation.*;

/** Metod ustiga qo'yilsa, LoggingAspect uning ishlash vaqtini chiqaradi. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Timed {
}

package com.library.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom marker annotation for operations that should be logged for audit trails.
 * Applied to sensitive methods such as borrow and return in {@link com.library.service.LibraryService}.
 *
 * Retention: RUNTIME — available via reflection if you extend auditing later.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {

    /** Short description of the business action (e.g. "BORROW", "RETURN"). */
    String action();
}

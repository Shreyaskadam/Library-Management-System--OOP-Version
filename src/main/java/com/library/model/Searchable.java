package com.library.model;

import java.util.List;

/**
 * Contract for entities that support library search operations.
 * Implemented by {@link Book} so search logic can treat books polymorphically.
 */
public interface Searchable {

    /**
     * @return true if this entity matches the given keyword (case-insensitive)
     */
    boolean matches(String keyword);

    // Human-readable label used when displaying search results
    String getDisplayLabel();
}

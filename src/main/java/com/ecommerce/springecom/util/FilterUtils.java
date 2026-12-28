package com.ecommerce.springecom.util;

import java.util.List;
import java.util.Locale;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

public final class FilterUtils {

    private FilterUtils() {
    }

    public static void addLikeFilter(List<Predicate> predicates, CriteriaBuilder cb, Path<String> field, String value) {
        if (value != null && !value.isBlank()) {
            predicates.add(cb.like(cb.lower(field), "%" + value.toLowerCase(Locale.ROOT) + "%"));
        }
    }
}

package com.ecommerce.springecom.util;

import java.util.Arrays;

import org.springframework.data.domain.Sort;

import com.ecommerce.springecom.exceptions.APIException;

public final class SortUtils {

    private SortUtils() {
    }

    public static Sort getSortByAndOrder(Class<?> modelClass, String sortBy, String sortOrder) {
        boolean validSortField = Arrays.stream(modelClass.getDeclaredFields())
                .anyMatch(field -> field.getName().equals(sortBy));
        if (!validSortField) {
            throw new APIException("Invalid sort field: " + sortBy);
        }

        return sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
    }
}

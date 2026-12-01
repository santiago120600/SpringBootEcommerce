package com.ecommerce.springecom.util;

import com.ecommerce.springecom.exceptions.APIException;

public class PaginationValidator {

    public static void validatePageNumberAndSize(Integer pageNumber, Integer pageSize) {
        if (pageNumber < 0) {
            throw new APIException("Page number cannot be negative");
        }
        if (pageSize < 0) {
            throw new APIException("Page size cannot be negative");
        }
    }

}

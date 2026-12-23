package com.ecommerce.springecom.payload;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    @Schema(description = "Categories on the current page")
    private List<CategoryDTO> content;

    @Schema(description = "Zero-based index of the current page", example = "0")
    private Integer pageNumber;

    @Schema(description = "Maximum number of categories per page", example = "10")
    private Integer pageSize;

    @Schema(description = "Total number of categories", example = "25")
    private Long totalElements;

    @Schema(description = "Total number of pages", example = "3")
    private Integer totalPages;

    @Schema(description = "Whether this is the last page", example = "false")
    private boolean lastPage;
}

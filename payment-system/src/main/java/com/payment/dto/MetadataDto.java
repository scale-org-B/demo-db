package com.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Pagination metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataDto {

    @Schema(description = "Current page number (starts at 1)", example = "1")
    private int page;

    @Schema(description = "Number of items per page", example = "10")
    private int size;

    @Schema(description = "Total number of elements", example = "100")
    private int totalElements;

    @Schema(description = "Total number of pages", example = "10")
    private int totalPages;

    public MetadataDto(int page, int size, int totalElements) {
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
    }
}

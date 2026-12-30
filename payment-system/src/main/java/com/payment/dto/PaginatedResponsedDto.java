package com.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Paginated response wrapper")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaginatedResponsedDto<T> {

    @Schema(description = "Metadata about the pagination")
    private MetadataDto metadata;

    @Schema(description = "List of items on the current page")
    private List<T> content;

    public PaginatedResponsedDto(int page, int size, int totalElements, List<T> content) {
        this.metadata = new MetadataDto(page, size, totalElements);
        this.content = content;
    }
}

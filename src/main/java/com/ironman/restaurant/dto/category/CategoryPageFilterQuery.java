package com.ironman.restaurant.dto.category;

import com.ironman.restaurant.dto.common.SortDirection;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.List;

public record CategoryPageFilterQuery(
    @QueryParam("name") @Pattern(regexp = "^[A-Za-zñÑ0-9'´ .,-]+$") @Size(max = 100) String name,
    @QueryParam("description") @Pattern(regexp = "^[A-Za-zñÑ0-9'´ .,-]+$") @Size(max = 255) String description,
    @QueryParam("pageNumber") @DefaultValue("1") @Min(1) Integer pageNumber,
    @QueryParam("pageSize") @DefaultValue("10") @Min(1) Integer pageSize,
    @QueryParam("sortFields") List<CategorySortField> sortFields,
    @QueryParam("sortDirection") @DefaultValue("Descending") SortDirection sortDirection) {}

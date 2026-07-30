package com.guardians.dto.wargame.res;

import com.guardians.domain.wargame.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResCategoryDto {
    private Long id;
    private String name;
    private String description;

    public static ResCategoryDto fromEntity(Category category) {
        return new ResCategoryDto(category.getId(), category.getName(), category.getDescription());
    }
}

package com.civictn.platform.post.dto;

import com.civictn.platform.post.entity.PostImage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostImageDto {

    private Long id;
    private String url;
    private Integer displayOrder;

    public static PostImageDto from(PostImage img) {
        return PostImageDto.builder()
                .id(img.getId())
                .url(img.getCloudinaryUrl())
                .displayOrder(img.getDisplayOrder())
                .build();
    }
}

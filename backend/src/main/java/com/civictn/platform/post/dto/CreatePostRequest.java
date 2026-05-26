package com.civictn.platform.post.dto;

import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreatePostRequest {

    @NotNull
    private PostType type;

    @NotNull
    private PostCategory category;

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 10000)
    private String body;

    private Boolean anonymous;

    private List<String> imageUrls;
}

package com.example.linkbase.dto;

import lombok.Data;
import org.springframework.beans.factory.config.BeanPostProcessor;

import java.time.LocalDateTime;

@Data
public class BookmarkResponse {

    private Long id;
    private Long categoryId;
    private String url;
    private String title;
    private String description;
    private String memo;
    private Boolean isFavorite;
    private Boolean isRean;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;
}

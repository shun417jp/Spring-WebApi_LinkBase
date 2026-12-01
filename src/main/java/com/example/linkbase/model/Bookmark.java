package com.example.linkbase.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Bookmark {

    private Long id;
    private Long userId;
    private Long categoryId;
    private String url;
    private String title;
    private String description;
    private String memo;
    private Boolean isFavorite;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
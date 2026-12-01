package com.example.linkbase.dto;

import lombok.Data;

@Data
public class BookmarkRequest {

    private Long categoryId;
    private String url;
    private String title;
    private String description;
    private String memo;
    private Boolean isFavorite;
    private Boolean isRead;
}

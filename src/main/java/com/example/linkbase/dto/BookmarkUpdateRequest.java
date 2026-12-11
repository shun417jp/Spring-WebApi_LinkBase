package com.example.linkbase.dto;

import lombok.Data;

@Data
public class BookmarkUpdateRequest {

    private String url;
    private String title;
    private String description;
    private String memo;
}
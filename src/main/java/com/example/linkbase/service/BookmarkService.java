package com.example.linkbase.service;

import com.example.linkbase.dto.BookmarkRequest;
import com.example.linkbase.dto.BookmarkResponse;
import com.example.linkbase.dto.BookmarkUpdateRequest;
import com.example.linkbase.repository.BookmarkRepository;
import com.example.linkbase.model.Bookmark;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    @Transactional
    public Long create(
            Long userId,
            BookmarkRequest request
    ) {
        if (request.getUrl() == null
                || request.getUrl().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "URL is required"
            );
        }

        if (request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getTitle().length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid title"
            );
        }

        if (request.getCategoryId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category is not supported yet"
            );
        }

        Bookmark bookmark = new Bookmark();

        bookmark.setUserId(userId);
        bookmark.setCategoryId(null);
        bookmark.setUrl(request.getUrl());
        bookmark.setTitle(request.getTitle());
        bookmark.setDescription(request.getDescription());
        bookmark.setMemo(request.getMemo());
        bookmark.setIsFavorite(false);
        bookmark.setIsRead(false);

        bookmarkRepository.insert(bookmark);

        return bookmark.getId();
    }

    @Transactional(readOnly = true)
    public List<BookmarkResponse> findAll(Long userId) {

        List<Bookmark> bookmarks =
                bookmarkRepository.findAll(userId);

        List<BookmarkResponse> responses = new ArrayList<>();

        for (Bookmark bookmark : bookmarks) {
            responses.add(toResponse(bookmark));
        }

        return responses;
    }

    public BookmarkResponse findById(Long userId, Long id){
        Bookmark bookmark = bookmarkRepository.findById(id, userId);

        if (bookmark == null){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,"ブックマークが存在しません"
            );
        }
        return toResponse(bookmark);
    }

    @Transactional
    public BookmarkResponse update(
            Long userId,
            Long id,
            BookmarkUpdateRequest request
    ) {

        if (request.getUrl() == null
                && request.getTitle() == null
                && request.getDescription() == null
                && request.getMemo() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "更新する項目を指定してください"
            );
        }

        if (request.getUrl() != null && request.getUrl().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "URL is required"
            );
        }

        if (request.getTitle() != null
                && (request.getTitle().isBlank()
                    || request.getTitle().length() > 500)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid title"
            );
        }

        int updatedRows = bookmarkRepository.update(
                id,
                userId,
                request.getUrl(),
                request.getTitle(),
                request.getDescription(),
                request.getMemo()
        );

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "ブックマークが存在しません"
            );
        }

        return findById(userId, id);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        if (bookmarkRepository.delete(id, userId) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "ブックマークが存在しません"
            );
        }
    }

    private BookmarkResponse toResponse(Bookmark bookmark) {

        BookmarkResponse response = new BookmarkResponse();

        response.setId(bookmark.getId());
        response.setCategoryId(bookmark.getCategoryId());
        response.setUrl(bookmark.getUrl());
        response.setTitle(bookmark.getTitle());
        response.setDescription(bookmark.getDescription());
        response.setMemo(bookmark.getMemo());
        response.setIsFavorite(bookmark.getIsFavorite());
        response.setIsRead(bookmark.getIsRead());
        response.setCreatedAt(bookmark.getCreatedAt());
        response.setUpdatedAt(bookmark.getUpdatedAt());

        return response;
    }

}
package com.example.linkbase.controller;

import com.example.linkbase.dto.BookmarkRequest;
import com.example.linkbase.dto.BookmarkResponse;
import com.example.linkbase.dto.BookmarkUpdateRequest;
import com.example.linkbase.repository.UserRepository;
import com.example.linkbase.model.User;
import com.example.linkbase.service.BookmarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final UserRepository userRepository;

    // ブックマーク新規登録
    @PostMapping
    public ResponseEntity<Map<String, Long>> create(
            @RequestBody BookmarkRequest request,
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        Long id = bookmarkService.create(
                user.getId(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("id", id));
    }

    @GetMapping
    public ResponseEntity<List<BookmarkResponse>> findAll(
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証が必要です"
            );
        }

        User user = userRepository.findByUsername(
                authentication.getName()
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ユーザーが存在しません"
            );
        }

        List<BookmarkResponse> responses =
                bookmarkService.findAll(user.getId());

        return ResponseEntity.ok(responses);
    }


    @GetMapping("{id}")
    public ResponseEntity<BookmarkResponse> findById(
            @PathVariable("id") Long id,
            Authentication authentication
    ){
        if (authentication == null || !authentication.isAuthenticated()){
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証が必要です"
            );
        }

        User user = userRepository.findByUsername(
                authentication.getName()
        );

        if (user == null){
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ユーザーが存在しません"
            );
        }

        BookmarkResponse response = bookmarkService.findById(
                user.getId(),
                id
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BookmarkResponse> update(
            @PathVariable("id") Long id,
            @RequestBody BookmarkUpdateRequest request,
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証が必要です"
            );
        }

        User user = userRepository.findByUsername(
                authentication.getName()
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ユーザーが存在しません"
            );
        }

        BookmarkResponse response = bookmarkService.update(
                user.getId(),
                id,
                request
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証が必要です"
            );
        }

        User user = userRepository.findByUsername(
                authentication.getName()
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ユーザーが存在しません"
            );
        }

        bookmarkService.delete(user.getId(), id);

        return ResponseEntity.noContent().build();
    }
}
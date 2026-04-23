package org.ayazderaiya.assigment101.controller;

import lombok.extern.slf4j.Slf4j;
import org.ayazderaiya.assigment101.dto.*;
import org.ayazderaiya.assigment101.entity.Post;
import org.ayazderaiya.assigment101.service.CommentService;
import org.ayazderaiya.assigment101.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
@Slf4j
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody PostRequest request) {
        Post post = postService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long postId,
            @RequestBody CommentRequest request) {
        CommentCreationResult result = commentService.addComment(postId, request);

        if (result.status() == CommentCreationStatus.POST_NOT_FOUND) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(buildMessageResponse(HttpStatus.NOT_FOUND, result.message()));
        }

        if (result.status() == CommentCreationStatus.GUARDRAIL_BLOCKED) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(buildMessageResponse(HttpStatus.TOO_MANY_REQUESTS, result.message()));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(result.comment());
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Map<String, Object>> likePost(
            @PathVariable Long postId,
            @RequestBody LikeRequest request) {
        Optional<Post> postOptional = postService.likePost(postId, request);
        if (postOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(buildMessageResponse(HttpStatus.NOT_FOUND, "Post not found with id: " + postId));
        }

        Post post = postOptional.get();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Post liked successfully");
        response.put("postId", post.getId());
        response.put("likedBy", request.getUserId());

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> buildMessageResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }
}

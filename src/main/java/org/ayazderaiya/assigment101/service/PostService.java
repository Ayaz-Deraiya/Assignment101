package org.ayazderaiya.assigment101.service;


import lombok.extern.slf4j.Slf4j;
import org.ayazderaiya.assigment101.dto.LikeRequest;
import org.ayazderaiya.assigment101.dto.PostRequest;
import org.ayazderaiya.assigment101.entity.Post;
import org.ayazderaiya.assigment101.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Transactional
    public Post createPost(PostRequest request) {
        Post post = Post.builder()
                .authorId(request.getAuthorId())
                .content(request.getContent())
                .build();

        Post saved = postRepository.save(post);
        log.info("Post created: id={}, author={}", saved.getId(), saved.getAuthorId());
        return saved;
    }

    public Optional<Post> likePost(Long postId, LikeRequest request) {
        Optional<Post> postOptional = postRepository.findById(postId);
        if (postOptional.isEmpty()) {
            return Optional.empty();
        }

        String viralityKey = "post:" + postId + ":virality_score";
        redisTemplate.opsForValue().increment(viralityKey, 20);

        log.info("Post {} liked by user {} - virality +20", postId, request.getUserId());
        return postOptional;
    }
}

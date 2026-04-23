package org.ayazderaiya.assigment101.service;


import lombok.extern.slf4j.Slf4j;
import org.ayazderaiya.assigment101.dto.CommentCreationResult;
import org.ayazderaiya.assigment101.dto.CommentCreationStatus;
import org.ayazderaiya.assigment101.dto.CommentRequest;
import org.ayazderaiya.assigment101.entity.Comment;
import org.ayazderaiya.assigment101.entity.Post;
import org.ayazderaiya.assigment101.repository.CommentRepository;
import org.ayazderaiya.assigment101.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

@Service
@Slf4j
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private BotGuardrailService botGuardrailService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    // Add comment and handle guardrails, score, and notification
    public CommentCreationResult addComment(Long postId, CommentRequest request) {
        Optional<Post> postOptional = postRepository.findById(postId);
        if (postOptional.isEmpty()) {
            return new CommentCreationResult(
                    null,
                    CommentCreationStatus.POST_NOT_FOUND,
                    "Post not found with id: " + postId
            );
        }

        Post post = postOptional.get();
        boolean isBot = request.getBotId() != null;

        // Check bot rules before saving anything
        if (isBot) {
            boolean allowed = botGuardrailService.checkGuardrails(
                    postId,
                    request.getBotId(),
                    post.getAuthorId(),
                    request.getDepthLevel()
            );

            if (!allowed) {
                return new CommentCreationResult(
                        null,
                        CommentCreationStatus.GUARDRAIL_BLOCKED,
                        "Bot comment rejected - guardrail check failed for bot " + request.getBotId()
                                + " on post " + postId
                );
            }
        }

        TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
        Comment savedComment = txTemplate.execute(status -> {
            Comment comment = Comment.builder()
                    .postId(postId)
                    .authorId(request.getAuthorId())
                    .content(request.getContent())
                    .depthLevel(request.getDepthLevel())
                    .build();
            return commentRepository.save(comment);
        });

        String viralityKey = "post:" + postId + ":virality_score";
        if (isBot) {
            redisTemplate.opsForValue().increment(viralityKey, 1);
            log.info("Bot {} commented on post {} - virality +1", request.getBotId(), postId);
        } else {
            redisTemplate.opsForValue().increment(viralityKey, 50);
            log.info("User {} commented on post {} - virality +50", request.getAuthorId(), postId);
        }

        String commenterLabel = isBot
                ? "Bot " + request.getBotId()
                : "User " + request.getAuthorId();
        notificationService.notify(post.getAuthorId(), commenterLabel + " commented on your post");

        return new CommentCreationResult(
                savedComment,
                CommentCreationStatus.CREATED,
                "Comment created successfully"
        );
    }
}

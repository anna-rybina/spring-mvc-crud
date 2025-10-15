package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class PostRepository {
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong currentId = new AtomicLong(1);

    public List<Post> all() {
        return posts.values().stream()
                .filter(post -> !post.isRemoved())
                .collect(Collectors.toList());
    }

    public Optional<Post> getById(long id) {
        Post post = posts.get(id);
        return (post != null && !post.isRemoved()) ? Optional.of(post) : Optional.empty();
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long newId = currentId.getAndIncrement();
            Post newPost = new Post(newId, post.getContent());
            posts.put(newId, newPost);
            return newPost;
        } else {
            return posts.compute(post.getId(), (id, existingPost) -> {
                if (existingPost != null && !existingPost.isRemoved()) {
                    existingPost.setContent(post.getContent());
                    return existingPost;
                } else if (existingPost != null && existingPost.isRemoved()) {
                    return existingPost;
                } else {
                    currentId.updateAndGet(current -> Math.max(current, post.getId() + 1));
                    return new Post(post.getId(), post.getContent());
                }
            });
        }
    }

    public void removeById(long id) {
        posts.computeIfPresent(id, (key, post) -> {
            post.setRemoved(true);
            return post;
        });
    }
}
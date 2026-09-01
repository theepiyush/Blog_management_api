package com.blogapi.service;

import com.blogapi.model.entity.Category;
import com.blogapi.model.entity.Post;
import com.blogapi.repository.CategoryRepository;
import com.blogapi.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;

    public PostService(PostRepository postRepository,
                       CategoryRepository categoryRepository) {
        this.postRepository = postRepository;
        this.categoryRepository = categoryRepository;
    }

    public Post createPost(Post post) {

        // Fetch category from database using category ID
        if (post.getCategory() != null && post.getCategory().getId() != null) {

            Category category = categoryRepository
                    .findById(post.getCategory().getId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Category not found with id: "
                                            + post.getCategory().getId()));

            post.setCategory(category);
        }

        // Set timestamps
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Post not found with id: " + id));
    }

    public Post updatePost(Long id, Post post) {

        Post existingPost = getPostById(id);

        existingPost.setTitle(post.getTitle());
        existingPost.setContent(post.getContent());
        existingPost.setAuthor(post.getAuthor());

        // Update category if provided
        if (post.getCategory() != null
                && post.getCategory().getId() != null) {

            Category category = categoryRepository
                    .findById(post.getCategory().getId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Category not found with id: "
                                            + post.getCategory().getId()));

            existingPost.setCategory(category);
        }

        existingPost.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(existingPost);
    }

    public void deletePost(Long id) {
        Post existingPost = getPostById(id);
        postRepository.delete(existingPost);
    }
}
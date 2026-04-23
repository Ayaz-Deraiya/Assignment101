package org.ayazderaiya.assigment101.repository;

import org.ayazderaiya.assigment101.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
}

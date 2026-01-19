package com.griddynamics.reactive.course.userordersservice.repository;

import com.griddynamics.reactive.course.userordersservice.entity.UserEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends ReactiveMongoRepository<UserEntity, String> {
}

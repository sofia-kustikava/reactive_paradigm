package com.griddynamics.reactive.course.userordersservice.repository;

import com.griddynamics.reactive.course.userordersservice.entity.UserInfoEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserInfoRepository extends ReactiveMongoRepository<UserInfoEntity, String> {
}

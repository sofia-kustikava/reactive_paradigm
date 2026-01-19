package com.griddynamics.reactive.course.userordersservice.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "users")
public class UserEntity {
    @Id
    @Field("_id")
    private String id;

    private String name;

    private String phone;
}

package com.griddynamics.reactive.course.userordersservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@Document(collection = "users")
public class UserInfoEntity {
    @Id
    private String id;

    private String name;

    private String phone;
}

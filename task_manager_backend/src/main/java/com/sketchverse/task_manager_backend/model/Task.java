package com.sketchverse.task_manager_backend.model;

import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.PENDING;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    //@JsonFormat(shape = Shape.STRING, pattern = "dd-MM-YYYY hh:mm:ss") -> this is for formatting time. (usually preferred to do in the frontend)
    private OffsetDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    //we usually prefer LAZY type of fetch as we want to load the data only when the
    //appropriate method is called
    //@ManyToOne has EAGER type of fetch by default
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userId", nullable = false)
    private User user;
}

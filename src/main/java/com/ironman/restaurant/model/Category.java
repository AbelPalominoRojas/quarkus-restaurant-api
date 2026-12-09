package com.ironman.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categories")
public class Category {

  public static final String ACTIVE = "A";
  public static final String INACTIVE = "I";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Integer id;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "url_key")
  private String urlKey;

  @Column(name = "status", nullable = false, columnDefinition = "char(1) default 'A'")
  private String status;

  @Column(name = "created_at", nullable = false, columnDefinition = "datetime default getdate()")
  private LocalDateTime createdAt;

  @Column(name = "updated_at", columnDefinition = "datetime")
  private LocalDateTime updatedAt;

  @PrePersist
  void onCreate() {
    createdAt = LocalDateTime.now();
    if (status == null) {
      status = ACTIVE;
    }
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = LocalDateTime.now();
  }
}

package com.ironman.restaurant.category;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categories")
public class Category {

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
  @Convert(converter = CategoryStatusConverter.class)
  private CategoryStatus status;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, columnDefinition = "datetime default getdate()")
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", columnDefinition = "datetime")
  private LocalDateTime updatedAt;
}

package com.servicehub.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="services")
public class Service {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=150) private String title;
 @Column(columnDefinition="TEXT",length=2000) private String description;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal price;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=50) private ServiceCategory category;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="provider_id",nullable=false) private User provider;
 @Column(name="is_active",nullable=false) private Boolean isActive=true;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();updatedAt=createdAt;} @PreUpdate void update(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;} public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
 public ServiceCategory getCategory(){return category;} public void setCategory(ServiceCategory v){category=v;} public User getProvider(){return provider;} public void setProvider(User v){provider=v;}
 public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}

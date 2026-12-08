package com.servicehub.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="reviews")
public class Review {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",nullable=false,unique=true) private ServiceRequest request;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reviewer_id",nullable=false) private User reviewer;
 @Column(nullable=false) private Short rating;
 @Column(columnDefinition="TEXT") private String comment;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public ServiceRequest getRequest(){return request;} public void setRequest(ServiceRequest v){request=v;}
 public User getReviewer(){return reviewer;} public void setReviewer(User v){reviewer=v;} public Short getRating(){return rating;} public void setRating(Short v){rating=v;}
 public String getComment(){return comment;} public void setComment(String v){comment=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}

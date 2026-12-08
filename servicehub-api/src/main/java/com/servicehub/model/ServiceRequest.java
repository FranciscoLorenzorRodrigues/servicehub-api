package com.servicehub.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="service_requests")
public class ServiceRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="service_id",nullable=false) private Service service;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="client_id",nullable=false) private User client;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private RequestStatus status=RequestStatus.PENDING;
 @Column(name="scheduled_at") private LocalDateTime scheduledAt;
 @Column(columnDefinition="TEXT") private String notes;
 @Column(name="total_price",nullable=false,precision=10,scale=2) private BigDecimal totalPrice;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();updatedAt=createdAt;} @PreUpdate void update(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;} public Service getService(){return service;} public void setService(Service v){service=v;}
 public User getClient(){return client;} public void setClient(User v){client=v;} public RequestStatus getStatus(){return status;} public void setStatus(RequestStatus v){status=v;}
 public LocalDateTime getScheduledAt(){return scheduledAt;} public void setScheduledAt(LocalDateTime v){scheduledAt=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public BigDecimal getTotalPrice(){return totalPrice;} public void setTotalPrice(BigDecimal v){totalPrice=v;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}

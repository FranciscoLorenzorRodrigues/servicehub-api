package com.servicehub.repository;
import com.servicehub.model.Review; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface ReviewRepository extends JpaRepository<Review,Long> { @org.springframework.data.jpa.repository.Query("select v from Review v where v.request.service.id=:serviceId") Page<Review> findByServiceId(@org.springframework.data.repository.query.Param("serviceId") Long serviceId,Pageable pageable); boolean existsByRequestId(Long requestId); }

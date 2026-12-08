package com.servicehub.repository;
import com.servicehub.model.*; import java.util.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest,Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<ServiceRequest> {
 boolean existsByClientIdAndStatusIn(Long id,Collection<RequestStatus> statuses);
 @org.springframework.data.jpa.repository.Query("select (count(r)>0) from ServiceRequest r where r.service.provider.id=:id and r.status in :statuses") boolean existsActiveByProvider(@org.springframework.data.repository.query.Param("id") Long id,@org.springframework.data.repository.query.Param("statuses") Collection<RequestStatus> statuses);
 boolean existsByServiceIdAndStatusIn(Long id,Collection<RequestStatus> statuses);
}

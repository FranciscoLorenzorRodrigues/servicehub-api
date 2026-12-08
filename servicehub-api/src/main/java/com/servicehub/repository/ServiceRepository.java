package com.servicehub.repository;
import com.servicehub.model.Service; import com.servicehub.model.ServiceCategory; import java.math.BigDecimal; import org.springframework.data.domain.Page; import org.springframework.data.domain.Pageable; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface ServiceRepository extends JpaRepository<Service,Long> {
 @Query("select s from Service s where (s.isActive=true or (:includeInactive=true and (s.provider.id=:viewerId or :admin=true))) and (:category is null or s.category=:category) and (:providerId is null or s.provider.id=:providerId) and (:minPrice is null or s.price>=:minPrice) and (:maxPrice is null or s.price<=:maxPrice) and (:q is null or lower(s.title) like lower(concat('%',:q,'%')))")
 Page<Service> search(@Param("includeInactive") boolean includeInactive,@Param("viewerId") Long viewerId,@Param("admin") boolean admin,@Param("category") ServiceCategory category,@Param("providerId") Long providerId,@Param("minPrice") BigDecimal minPrice,@Param("maxPrice") BigDecimal maxPrice,@Param("q") String q,Pageable pageable);
 boolean existsByProviderIdAndIsActiveTrue(Long providerId);
}

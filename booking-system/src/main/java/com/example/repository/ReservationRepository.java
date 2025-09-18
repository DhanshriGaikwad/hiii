package com.example.repository;
import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.entity.Reservation;
import com.example.enumerated.ReserveredStatus;

import jakarta.transaction.Transactional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation,Long>{
	
	  Page<Reservation> findByUserId(Long userId, Pageable pageable);

	    Page<Reservation> findByUserUserName(String userName, Pageable pageable);

	    boolean existsByResourceIdAndStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
	            Long resourceId, ReserveredStatus status, Instant endTime, Instant startTime);

	    Page<Reservation> findByUserUserNameAndStatusAndPriceBetween(
	            String userName,
	            ReserveredStatus status,
	            BigDecimal minPrice,
	            BigDecimal maxPrice,
	            Pageable pageable
	    );
	    
	    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
	    	       "FROM Reservation r " +
	    	       "WHERE r.resource.id = :resourceId " +
	    	       "AND r.status = :status " +
	    	       "AND (r.startTime < :endTime AND r.endTime > :startTime)")
	    	boolean existsByResourceIdAndStatusAndTimeRange(
	    	        @Param("resourceId") Long resourceId,
	    	        @Param("status") ReserveredStatus status,
	    	        @Param("startTime") Instant startTime,
	    	        @Param("endTime") Instant endTime
	    	);
	    
	    @Modifying
	    @Transactional
	    @Query("DELETE FROM Reservation r WHERE r.resource.id = :resourceId")
	    void deleteByResourceId(Long resourceId);



	    
	    Page<Reservation> findByStatus(ReserveredStatus status, Pageable pageable);

	    Page<Reservation> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

	}

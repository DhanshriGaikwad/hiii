package com.example.service;

import com.example.entity.Reservation;
import com.example.entity.Resource;
import com.example.entity.User;
import com.example.enumerated.ReserveredStatus;
import com.example.exceptionHandler.NotFoundException;
import com.example.repository.ReservationRepository;
import com.example.repository.ResourceRepository;
import com.example.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepo;

    
    public Page<Reservation> getReservations(String usernameOrNull,
            ReserveredStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {
		
		   if (usernameOrNull != null && status != null && minPrice != null && maxPrice != null) {
		        return reservationRepository.findByUserUserNameAndStatusAndPriceBetween(usernameOrNull, status, minPrice, maxPrice, pageable);
		    } 
		    else if (usernameOrNull != null) {
		        return reservationRepository.findByUserUserName(usernameOrNull, pageable);
		    } 
		    else if (status != null) {
		        return reservationRepository.findByStatus(status, pageable);
		    } 
		    else if (minPrice != null && maxPrice != null) {
		        return reservationRepository.findByPriceBetween(minPrice, maxPrice, pageable);
		    } 
		    else {
		        return reservationRepository.findAll(pageable); 
		    }
		}
	

   
	public Reservation getReservation(Long id) {
        Reservation r = reservationRepository.findById(id).orElseThrow(() -> new NotFoundException("Reservation not found"));
//        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
//        if (!isAdmin && !r.getUser().getUserName().equals(auth.getName())) throw new SecurityException("Access denied");
        return r;
    }

   
    public Reservation getReservationById(Long id, Long userId, boolean checkOwnership) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found"));

        if (checkOwnership && !res.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not allowed to view this reservation");
        }

        return res;
    }

   
    @Transactional
    public Reservation createReservation(Reservation reservation,Authentication auth) {
      
    	 User user = userRepo.findByUserName(auth.getName()).orElseThrow(() -> new NotFoundException("User not found with name:"+auth.getName()));
         reservation.setUser(user);
    	
        Resource resource = resourceRepository.findById(reservation.getResource().getId())
                .orElseThrow(() -> new EntityNotFoundException("Resource not found with id: " + reservation.getResource().getId()));
      
        Reservation r = Reservation.builder()
                .resource(resource)
                .user(user)
                .status(reservation.getStatus() == null ? ReserveredStatus.PENDING : reservation.getStatus())
                .price(reservation.getPrice())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .build();

       

        if (reservation.getStatus() == ReserveredStatus.CONFIRMED) {
            boolean overlap = reservationRepository.existsByResourceIdAndStatusAndTimeRange(
                    resource.getId(),
                    ReserveredStatus.CONFIRMED,
                    reservation.getStartTime(),
                    reservation.getEndTime()
            );
            if (overlap) {
                throw new IllegalStateException("Overlapping reservation already exists for this resource");
            }
        }

        reservation.setCreatedAt(Instant.now());
        return reservationRepository.save(reservation);
    }

    
    @Transactional
    public Reservation updateReservation(Long id, Reservation updated, Long userId, boolean checkOwnership) {
        Reservation existing = getReservationById(id, userId, checkOwnership);

        existing.setStatus(updated.getStatus());
        existing.setPrice(updated.getPrice());
        existing.setStartTime(updated.getStartTime());
        existing.setEndTime(updated.getEndTime());
        existing.setUpdatedAt(Instant.now());

        return reservationRepository.save(existing);
    }

    
    @Transactional
    public void deleteReservation(Long id, Long userId, boolean checkOwnership) {
        Reservation existing = reservationRepository.findById(id).orElseThrow(() -> new NotFoundException("Reservation not found"));
        Reservation res = getReservationById(id, userId, checkOwnership);
        reservationRepository.delete(res);
    }
}

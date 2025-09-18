package com.example.controller;

import com.example.entity.Reservation;
import com.example.enumerated.ReserveredStatus;
import com.example.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

   
    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Page<Reservation> getReservations(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) ReserveredStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,Authentication auth
    ) {

    	String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1
                ? Sort.Direction.fromString(sortParts[1])
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));

        boolean isAdmin = 
                SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            username = auth.getName();
        }
        
        return reservationService.getReservations(username, status, minPrice, maxPrice, pageable);
    }

   
    @GetMapping("/{id}")
    public Reservation getReservation(@PathVariable Long id) {
        return reservationService.getReservation(id);
    }

    
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Reservation createReservation(@RequestBody Reservation reservation,Authentication auth) {
        return reservationService.createReservation(reservation,auth);
    }

    
    @PutMapping("/{id}")
    public Reservation updateReservation(
            @PathVariable Long id,
            @RequestBody Reservation updated,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "false") boolean checkOwnership
    ) {
        return reservationService.updateReservation(id, updated, userId, checkOwnership);
    }

    
    @DeleteMapping("/{id}")
    public void deleteReservation(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "false") boolean checkOwnership
    ) {
        reservationService.deleteReservation(id, userId, checkOwnership);
    }
}

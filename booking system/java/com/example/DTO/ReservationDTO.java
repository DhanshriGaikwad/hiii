package com.example.DTO;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.entity.Reservation;
import com.example.enumerated.ReserveredStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {
    private Long id;
    private Long resourceId;
    private String userName;
    private ReserveredStatus status;
    private BigDecimal price;
    private Instant startTime;
    private Instant endTime;
    private Instant createdAt;
    private Instant updatedAt;
    
    public static ReservationDTO fromEntity(Reservation r){
        return new ReservationDTO(r.getId(), r.getResource().getId(), r.getUser().getUserName(),
                r.getStatus(), r.getPrice(), r.getStartTime(), r.getEndTime(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
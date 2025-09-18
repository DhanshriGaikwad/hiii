package com.example.DTO;

import com.example.entity.Resource;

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
public class ResourceDTO {
    private Long id;
    private String name;
    private String type;
    private String description;
    private Integer capacity;
    private boolean active;
    
    public Resource toEntity(){
        return Resource.builder()
                .id(id).name(name).type(type).description(description).capacity(capacity).active(active==false?true:active)
                .build();
    }
    public static ResourceDTO fromEntity(Resource e){
        return new ResourceDTO(e.getId(), e.getName(), e.getType(), e.getDescription(), e.getCapacity(), e.isActive());
    }
}
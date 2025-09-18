package com.example.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.entity.Resource;
import com.example.exceptionHandler.NotFoundException;
import com.example.repository.ReservationRepository;
import com.example.repository.ResourceRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ResourceService {
	
	private final ResourceRepository repo;
	private final ReservationRepository reservationRepo;
	
	 public Page<Resource> list(Pageable pageable) { 
		 return repo.findAll(pageable);
	  }
	 
	 public Resource get(Long id) { 
	    	return repo.findById(id)
	    			.orElseThrow(() -> new NotFoundException("Resource not found")); 
	    }
	 
	 public Resource create(Resource e) {
	    	return repo.save(e); 
	    }
	 
	  public Resource update(Long id, Resource e) {
	        Resource existing = get(id);
	        existing.setName(e.getName());
	        existing.setType(e.getType());
	        existing.setDescription(e.getDescription());
	        existing.setCapacity(e.getCapacity());
	        existing.setActive(e.isActive());
	        return repo.save(existing);
	    }
	    
	    public void delete(Long id) { 
	        Resource existing = repo.findById(id).orElseThrow(() -> new NotFoundException("Resource not found"));
	        reservationRepo.deleteByResourceId(id);
	        repo.delete(get(id));
	    	
	    }
	    
	    

}

package com.example.controller;

import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.entity.Resource;
import com.example.service.ResourceService;

@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {
    private final ResourceService service;

    @GetMapping
    public Page<Resource> list(Pageable pageable) { 
    	return service.list(pageable); 
    	}

    @GetMapping("/{id}")
    public Resource get(@PathVariable Long id) {
    	return service.get(id); 
    	}

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Resource create(@RequestBody Resource dto) {
    	return service.create(dto); 
    	}

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Resource update(@PathVariable Long id, @RequestBody Resource dto) { 
    	return service.update(id, dto);
    	}

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
    	service.delete(id);
    	}
}

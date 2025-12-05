package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.Video;

public interface VideoService {

	void deleteById(String id);

	Optional<Video> findById(String id);

	<S extends Video> Page<S> findAll(Example<S> example, Pageable pageable);

	List<Video> findAll();

	<S extends Video> S save(S entity);

	List<Video> findByTitleContaining(String title);
	
	Page<Video> findByTitleContaining(String title, Pageable pageable);
    Page<Video> findAll(Pageable pageable);
	
}

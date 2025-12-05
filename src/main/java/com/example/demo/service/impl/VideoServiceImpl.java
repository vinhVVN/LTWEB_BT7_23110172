package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Video;
import com.example.demo.repository.VideoRepository;
import com.example.demo.service.VideoService;

@Service
public class VideoServiceImpl implements VideoService{
	
	@Autowired
	VideoRepository videoRepository;

	public List<Video> findByTitleContaining(String title) {
		return videoRepository.findByTitleContaining(title);
	}

	public <S extends Video> S save(S entity) {
		return videoRepository.save(entity);
	}

	public List<Video> findAll() {
		return videoRepository.findAll();
	}

	public <S extends Video> Page<S> findAll(Example<S> example, Pageable pageable) {
		return videoRepository.findAll(example, pageable);
	}

	public Optional<Video> findById(String id) {
		return videoRepository.findById(id);
	}

	public void deleteById(String id) {
		videoRepository.deleteById(id);
	}

	@Override
	public Page<Video> findByTitleContaining(String title, Pageable pageable) {
		return videoRepository.findByTitleContaining(title, pageable);
	}

	@Override
	public Page<Video> findAll(Pageable pageable) {
		return videoRepository.findAll(pageable);
	}
	
	
	
}

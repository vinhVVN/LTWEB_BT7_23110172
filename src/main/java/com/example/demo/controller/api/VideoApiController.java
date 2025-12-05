package com.example.demo.controller.api;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Category;
import com.example.demo.entity.Video;
import com.example.demo.model.Response;
import com.example.demo.model.VideoModel;
import com.example.demo.service.CategoryService;
import com.example.demo.service.VideoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/videos")
public class VideoApiController {

    @Autowired
    VideoService videoService;

    @Autowired
    CategoryService categoryService;

    // API Lấy danh sách (Có phân trang & Tìm kiếm)
    @GetMapping
    public ResponseEntity<Response> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "") String keyword) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<Video> videoPage;

        if (keyword.isEmpty()) {
            videoPage = videoService.findAll(pageable);
        } else {
            videoPage = videoService.findByTitleContaining(keyword, pageable);
        }

        return ResponseEntity.ok(new Response(true, "Thành công", videoPage));
    }

    // API Lấy chi tiết 1 Video để hiển thị lên Form sửa
    @GetMapping("/{id}")
    public ResponseEntity<Response> getOne(@PathVariable("id") String id) {
        Optional<Video> video = videoService.findById(id);
        if (video.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Tìm thấy video", video.get()));
        } else {
            return ResponseEntity.status(404).body(new Response(false, "Không tìm thấy video", null));
        }
    }

    // API Thêm mới hoặc Cập nhật
    @PostMapping("/save")
    public ResponseEntity<Response> saveOrUpdate(@ModelAttribute @Valid VideoModel videoModel, BindingResult result) {
        if (result.hasErrors()) {
             return ResponseEntity.badRequest().body(new Response(false, "Dữ liệu không hợp lệ", result.getAllErrors()));
        }

        try {
            Video entity = new Video();
            BeanUtils.copyProperties(videoModel, entity);

            // Xử lý Category
            Category category = new Category();
            category.setCategoryId(videoModel.getCategoryId());
            entity.setCategory(category);

            // Xử lý Upload file (Tương tự logic cũ của bạn)
            if (videoModel.getPosterFile() != null && !videoModel.getPosterFile().isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + videoModel.getPosterFile().getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + "/upload/video/";
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
                
                try (var inputStream = videoModel.getPosterFile().getInputStream()) {
                    Files.copy(inputStream, uploadPath.resolve(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                entity.setPoster(fileName);
            } else {
                // Nếu là Edit và không chọn ảnh mới -> Giữ ảnh cũ
                if (videoModel.getIsEdit()) {
                    Video oldVideo = videoService.findById(videoModel.getVideoId()).orElse(null);
                    if (oldVideo != null) entity.setPoster(oldVideo.getPoster());
                }
            }

            Video savedVideo = videoService.save(entity);
            return ResponseEntity.ok(new Response(true, "Lưu thành công", savedVideo));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new Response(false, "Lỗi server: " + e.getMessage(), null));
        }
    }

    // API Xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> delete(@PathVariable("id") String id) {
        if (videoService.findById(id).isPresent()) {
            videoService.deleteById(id);
            return ResponseEntity.ok(new Response(true, "Xóa thành công", null));
        }
        return ResponseEntity.status(404).body(new Response(false, "Không tìm thấy video để xóa", null));
    }
}
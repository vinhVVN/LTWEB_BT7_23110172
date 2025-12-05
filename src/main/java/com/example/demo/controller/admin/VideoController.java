package com.example.demo.controller.admin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.example.demo.entity.Category;
import com.example.demo.entity.Video;
import com.example.demo.model.VideoModel;
import com.example.demo.service.CategoryService;
import com.example.demo.service.VideoService;

import jakarta.servlet.ServletContext;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/videos")
public class VideoController {

    @Autowired
    VideoService videoService;

    @Autowired
    CategoryService categoryService; // Cần service này để đổ dữ liệu vào combobox

    @Autowired
    ServletContext application;

    // Danh sách
    @GetMapping("")
    public String list(ModelMap model, @RequestParam(name = "keyword", required = false) String keyword) {
        List<Video> list;
        if (StringUtils.hasText(keyword)) {
            list = videoService.findByTitleContaining(keyword);
        } else {
            list = videoService.findAll();
        }
        model.addAttribute("videos", list);
        model.addAttribute("keyword", keyword);
        return "views/admin/videos/list";
    }

    // Form Thêm mới
    @GetMapping("/add")
    public String add(ModelMap model) {
        VideoModel videoModel = new VideoModel();
        videoModel.setIsEdit(false);
        model.addAttribute("video", videoModel);
        return "views/admin/videos/addOrEdit";
    }

    // Form Sửa
    @GetMapping("/edit/{id}")
    public ModelAndView edit(ModelMap model, @PathVariable("id") String id) {
    	Optional<Video> optVideo = videoService.findById(id);
        
        if (optVideo.isPresent()) { // Kiểm tra xem có dữ liệu không
            Video video = optVideo.get(); // Lấy đối tượng thật ra
            
            VideoModel videoModel = new VideoModel();
            BeanUtils.copyProperties(video, videoModel);
            videoModel.setIsEdit(true);

            if(video.getCategory() != null) {
                videoModel.setCategoryId(video.getCategory().getCategoryId());
            }

            model.addAttribute("video", videoModel);
            return new ModelAndView("views/admin/videos/addOrEdit", model);
        }
        
        model.addAttribute("message", "Video not found!");
        return new ModelAndView("redirect:/admin/videos", model);
    }

    // ModelAttribute dùng chung cho cả trang Add và Edit để đổ dữ liệu Category vào dropdown
    @ModelAttribute("categories")
    public List<Category> getCategories() {
        return categoryService.findAll();
    }

    @PostMapping("/saveOrUpdate")
    public ModelAndView saveOrUpdate(ModelMap model, 
                                     @Valid @ModelAttribute("video") VideoModel videoModel, 
                                     BindingResult result) {
        if (result.hasErrors()) {
            return new ModelAndView("views/admin/videos/addOrEdit");
        }

        Video entity = new Video();
        BeanUtils.copyProperties(videoModel, entity);

        Category category = new Category();
        category.setCategoryId(videoModel.getCategoryId());
        entity.setCategory(category);

        if (!videoModel.getPosterFile().isEmpty()) {
            try {
                String fileName = videoModel.getPosterFile().getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + "/upload/video/";
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
                
                try (var inputStream = videoModel.getPosterFile().getInputStream()) {
                    Files.copy(inputStream, uploadPath.resolve(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                entity.setPoster(fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
             if (videoModel.getIsEdit()) {
                 // Dùng .orElse(null) cho gọn, nếu không tìm thấy thì trả về null
                 Video oldVideo = videoService.findById(videoModel.getVideoId()).orElse(null);
                 
                 if (oldVideo != null) {
                     entity.setPoster(oldVideo.getPoster());
                 }
            }
        }

        videoService.save(entity);
        return new ModelAndView("redirect:/admin/videos", model);
    }

    @GetMapping("/delete/{id}")
    public ModelAndView delete(ModelMap model, @PathVariable("id") String id) {
        try {
            videoService.deleteById(id); 
            model.addAttribute("message", "Deleted successfully!");
        } catch (Exception e) {
            model.addAttribute("message", "Error: " + e.getMessage());
        }
        return new ModelAndView("redirect:/admin/videos", model);
    }
    
    @GetMapping("/ajax")
    public String listAjax(ModelMap model) {
        model.addAttribute("categories", categoryService.findAll());
        return "views/admin/videos/list_ajax";
    }
    
}

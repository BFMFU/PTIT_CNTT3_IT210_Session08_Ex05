package app.product.session08.controller;

import app.product.session08.model.dto.TourDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;

/**
 * Controller cho Tour Creation API - VietTravel
 * 
 * Endpoints:
 *   GET  /tour/create  → Hiển thị form tạo tour (create-tour.html)
 *   POST /tour/create  → Xử lý form submission với validation
 * 
 * Validation Flow:
 * 1. Nhận @Valid @ModelAttribute TourDto từ form
 * 2. Spring tự động kích hoạt tất cả validators (@NotBlank, @Positive, @ValidTourCode, @FutureOrToday, v.v.)
 * 3. Lỗi validation được capture vào BindingResult
 * 4. Nếu có lỗi: return form kèm BindingResult (hiển thị thông báo lỗi)
 * 5. Nếu không lỗi: xử lý tạo tour (hiển thị trang thành công)
 */
@Controller
@RequestMapping("/tour")
public class TourController {

    /**
     * GET /tour/create
     * Hiển thị form tạo tour mới
     * 
     * @param model Model chứa dữ liệu để gửi đến view
     * @return Tên template (create-tour.html)
     */
    @GetMapping("/create")
    public String showCreateTourForm(Model model) {
        System.out.println("=== GET /tour/create ===");
        
        // Tạo TourDto mới (form sẽ bind vào object này)
        model.addAttribute("tour", new TourDto());
        
        return "create-tour";
    }

    /**
     * POST /tour/create
     * Xử lý form submission với validation
     * 
     * @param tour           TourDto binding từ form (Spring tự động validate)
     * @param bindingResult  Chứa danh sách lỗi validation (nếu có)
     * @param model          Model chứa dữ liệu để gửi đến view
     * @return Tên template (create-tour hoặc success)
     */
    @PostMapping("/create")
    public String createTour(
            @Valid TourDto tour,
            BindingResult bindingResult,
            Model model) {
        
        System.out.println("=== POST /tour/create ===");
        System.out.println("Received Tour Data: " + tour);

        // STEP 1: Kiểm tra có lỗi validation không
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors found: " + bindingResult.getErrorCount());
            
            // In chi tiết các lỗi
            bindingResult.getAllErrors().forEach(error -> {
                System.out.println("  - " + error.getDefaultMessage());
            });

            // Trả về form kèm BindingResult (Thymeleaf sẽ hiển thị lỗi)
            // Lưu ý: Thymeleaf tự động sử dụng BindingResult để hiển thị error messages
            model.addAttribute("tour", tour);
            return "create-tour";
        }

        // STEP 2: Validation thành công - xử lý tạo tour
        System.out.println("Validation passed! Creating tour: " + tour.getTourCode());
        
        // TODO: Gọi service để lưu tour vào database
        // tourService.saveTour(tour);
        
        model.addAttribute("message", "Tour '" + tour.getTourName() + "' được tạo thành công!");
        model.addAttribute("tour", tour);
        
        return "create-tour-success";
    }
}

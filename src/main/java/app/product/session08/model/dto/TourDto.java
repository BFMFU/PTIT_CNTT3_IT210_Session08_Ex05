package app.product.session08.model.dto;

import app.product.session08.validation.ChildPriceNotGreater;
import app.product.session08.validation.EndDateAfterStart;
import app.product.session08.validation.FutureOrToday;
import app.product.session08.validation.ValidTourCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO cho Tour Creation API - VietTravel
 * 
 * Các Constraint được áp dụng:
 * 1. Field-level (@NotBlank): tourName, tourCode (bắt buộc)
 * 2. Field-level (@ValidTourCode): tourCode (format VN_##### hoặc INT_#####)
 * 3. Field-level (@Positive): adultPrice, childPrice (> 0)
 * 4. Field-level (@FutureOrToday): startDate (>= hôm nay)
 * 5. Class-level (@ChildPriceNotGreater): childPrice <= adultPrice
 * 6. Class-level (@EndDateAfterStart): endDate > startDate
 * 
 * Validation Flow:
 * ValidationException → BindingResult capture → error.hasErrors() → return form
 */
@ChildPriceNotGreater(
        adultPriceField = "adultPrice",
        childPriceField = "childPrice",
        message = "Lỗi: Giá vé trẻ em không được lớn hơn giá vé người lớn"
)
@EndDateAfterStart(
        startDateField = "startDate",
        endDateField = "endDate",
        message = "Lỗi: Ngày kết thúc phải sau ngày khởi hành"
)
public class TourDto {

    @NotBlank(message = "Tên tour không được để trống")
    private String tourName;

    @NotBlank(message = "Mã tour không được để trống")
    @ValidTourCode(message = "Mã tour phải bắt đầu với VN_ hoặc INT_ và theo sau là 5 chữ số (ví dụ: VN_00123, INT_45678)")
    private String tourCode;

    @Positive(message = "Giá vé người lớn phải lớn hơn 0")
    private BigDecimal adultPrice;

    @Positive(message = "Giá vé trẻ em phải lớn hơn 0")
    private BigDecimal childPrice;

    @FutureOrToday(message = "Ngày khởi hành không được trước hôm nay")
    private LocalDate startDate;

    private LocalDate endDate;

    // ============ Constructor ============
    public TourDto() {
    }

    public TourDto(String tourName, String tourCode, BigDecimal adultPrice, 
                   BigDecimal childPrice, LocalDate startDate, LocalDate endDate) {
        this.tourName = tourName;
        this.tourCode = tourCode;
        this.adultPrice = adultPrice;
        this.childPrice = childPrice;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // ============ Getters & Setters ============
    public String getTourName() {
        return tourName;
    }

    public void setTourName(String tourName) {
        this.tourName = tourName;
    }

    public String getTourCode() {
        return tourCode;
    }

    public void setTourCode(String tourCode) {
        this.tourCode = tourCode;
    }

    public BigDecimal getAdultPrice() {
        return adultPrice;
    }

    public void setAdultPrice(BigDecimal adultPrice) {
        this.adultPrice = adultPrice;
    }

    public BigDecimal getChildPrice() {
        return childPrice;
    }

    public void setChildPrice(BigDecimal childPrice) {
        this.childPrice = childPrice;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    // ============ toString ============
    @Override
    public String toString() {
        return "TourDto{" +
                "tourName='" + tourName + '\'' +
                ", tourCode='" + tourCode + '\'' +
                ", adultPrice=" + adultPrice +
                ", childPrice=" + childPrice +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}

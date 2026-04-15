# VietTravel Tour Creation System - Architecture & Design

## Phần 1: Thiết Kế Kiến Trúc & Logic

### 1.1 Danh Sách Công Cụ/Annotation cho Từng Quy Tắc

| Quy Tắc Nghiệp Vụ | Loại Validation | Công Cụ/Annotation | Ghi Chú |
|------------------|-----------------|------------------|--------|
| **tourCode format** | Field-Level Custom | `@ValidTourCode` (Custom) | Pattern: VN_\d{5} hoặc INT_\d{5} |
| **adultPrice > 0** | Field-Level Standard | `@Positive` (Jakarta) | Giá > 0 |
| **childPrice > 0** | Field-Level Standard | `@Positive` (Jakarta) | Giá > 0 |
| **childPrice <= adultPrice** | Class-Level Custom | `@ChildPriceNotGreater` (Custom) | So sánh 2 field |
| **startDate >= today** | Field-Level Custom | `@FutureOrToday` (Custom) | >= Current Date |
| **endDate > startDate** | Class-Level Custom | `@EndDateAfterStart` (Custom) | Class-level comparison |
| **Duration validation** | Field-Level Standard | `@NotNull`, `@NotBlank` | Tên tour, mô tả |

### 1.2 Phân Loại Annotation

```
Field-Level (áp dụng từng field):
├─ @NotBlank on tourName, description
├─ @Positive on adultPrice, childPrice
├─ @ValidTourCode on tourCode (CUSTOM)
└─ @FutureOrToday on startDate (CUSTOM)

Class-Level (áp dụng toàn object):
├─ @ChildPriceNotGreater (CUSTOM - so sánh adult & child price)
└─ @EndDateAfterStart (CUSTOM - so sánh startDate & endDate)
```

### 1.3 Các Custom Annotation Cần Tạo

```java
// Custom Field-Level Annotation
@ValidTourCode  → Validate tourCode format (VN_\d{5} hoặc INT_\d{5})
@FutureOrToday  → Validate ngày >= hôm nay

// Custom Class-Level Annotation
@ChildPriceNotGreater  → Validate childPrice <= adultPrice
@EndDateAfterStart     → Validate endDate > startDate
```

---

## Phần 2: Luồng Dữ Liệu (Data Flow)

### 2.1 Flowchart: Từ Frontend đến Backend & Response

```
┌─────────────────────────────────────────────────────────────────┐
│ STEP 1: User nhập dữ liệu & bấm "Tạo Tour"                    │
│ Form HTML (create-tour.html)                                   │
│ - tourCode: "VN_123456"  (INVALID: 6 số thay vì 5)            │
│ - tourName: "Sapa 3 Days"                                      │
│ - startDate: "2026-04-20"                                      │
│ - endDate: "2026-04-15"   (INVALID: trước startDate)          │
│ - adultPrice: 2000000                                          │
│ - childPrice: 2500000    (INVALID: > adultPrice)              │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 2: Browser gửi POST /tour/create                         │
│ Content-Type: application/x-www-form-urlencoded                │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 3: Spring Framework nhận @RequestBody/@ModelAttribute     │
│ TourController.create(@Valid @ModelAttribute TourDto tour, ...) │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 4: Spring ValidationFramework trigger (@Valid)            │
│                                                                 │
│ 4a. Field-Level Validators (tuần tự):                         │
│   1) @NotBlank(tourName) → PASS ✓                             │
│   2) @ValidTourCode → FAIL ❌ (VN_123456 - 6 số)             │
│   3) @Positive(adultPrice) → PASS ✓                           │
│   4) @Positive(childPrice) → FAIL ❌ (không phải positive)    │
│   5) @FutureOrToday(startDate) → PASS ✓                       │
│                                                                 │
│ 4b. Class-Level Validators (sau field-level):                 │
│   1) @ChildPriceNotGreater → FAIL ❌ (childPrice > adult)     │
│   2) @EndDateAfterStart → FAIL ❌ (endDate < startDate)       │
│                                                                 │
│ BindingResult capture all errors:                             │
│ - tourCode: "Mã Tour phải là VN_##### hoặc INT_#####"        │
│ - childPrice: "Giá trẻ em không được vượt quá giá người lớn" │
│ - endDate: "Ngày kết thúc phải sau ngày khởi hành"           │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 5: Controller check bindingResult.hasErrors()             │
│ if (bindingResult.hasErrors()) {                               │
│   return "create-tour";  // Return Thymeleaf template          │
│ }                                                                │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 6: Thymeleaf render template                              │
│ - model.addAttribute("tourDto", tour)  → Dữ liệu cũ           │
│ - model.addAttribute("errors", bindingResult.getFieldErrors()) │
│ - Template show lại form + error messages (red text)          │
└─────────────────────────────────────────────┬───────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 7: Browser nhận HTML response                              │
│ - Form field vẫn giữ dữ liệu cũ: tourCode="VN_123456"        │
│ - Dòng chữ đỏ dưới mỗi field bị lỗi:                          │
│   tourCode: "Mã Tour phải là VN_##### hoặc INT_#####"        │
│   childPrice: "Giá trẻ em không được vượt quá..."           │
│   endDate: "Ngày kết thúc phải sau ngày khởi hành"          │
│ - User dễ dàng nhìn thấy lỗi cụ thể & sửa                    │
└─────────────────────────────────────────────────────────────────┘

SUCCESS FLOW:
  Nếu validation PASS → Controller xử lý business logic
  → Save to database
  → Redirect to success page
```

### 2.2 Error Capture & Propagation

```
Validation Errors:

tourCode field:
  ├─ Validator: @ValidTourCode
  ├─ Error: "VN_123456" (6 digits, not 5)
  ├─ BindingResult attach: field="tourCode", message="Mã Tour phải là..."
  └─ Thymeleaf render: <span th:if="${#fields.hasErrors('tourCode')}"...>

childPrice field:
  ├─ Validator 1: @Positive → PASS (3000000 > 0)
  ├─ Validator 2 (Class-level): @ChildPriceNotGreater → FAIL
  ├─ BindingResult attach: field="childPrice", message="Giá trẻ em..."
  └─ Thymeleaf render: error message

endDate field (Class-level):
  ├─ Validator: @EndDateAfterStart
  ├─ Reason: endDate (2026-04-15) < startDate (2026-04-20)
  ├─ BindingResult attach: field="endDate", message="Ngày kết thúc..."
  └─ Thymeleaf render: error message
```

---

## Phần 3: Architecture Component Diagram

```
┌─────────────────────────────────────┐
│      create-tour.html (Thymeleaf)  │
│  - Form with th:object="${tour}"   │
│  - Input fields with th:field      │
│  - Error messages th:errors        │
└────────────────┬────────────────────┘
                 │ POST /tour/create
                 │
                 ▼
┌─────────────────────────────────────┐
│      TourController                 │
│  @PostMapping("/create")            │
│  - @Valid @ModelAttribute TourDto   │
│  - BindingResult                    │
│  - Model for rendering              │
└────────────────┬────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────┐
│   Spring Validation Framework       │
│         @Valid trigger              │
├─────────────────────────────────────┤
│   Field-Level Validators:           │
│  @NotBlank                           │
│  @Positive                           │
│  @ValidTourCode (CUSTOM)            │
│  @FutureOrToday (CUSTOM)            │
└─────┬──────────┬──────────────┬─────┘
      │          │              │
      ▼          ▼              ▼
Validators trigger in sequence
      │
      └─────────┬──────────┐
                │          │
                ▼          ▼
      ┌─────────────────┐  ┌────────────────────┐
      │ Field-Level     │  │ Class-Level        │
      │ Validators      │  │ Validators         │
      └────────┬────────┘  └──────────┬─────────┘
               │                       │
               └───────────┬───────────┘
                          │
                          ▼
              ┌──────────────────────────┐
              │  BindingResult capture   │
              │  all errors              │
              › errors list stored       │
              └──────────┬───────────────┘
                         │
                         ▼
              Check: hasErrors()?
               │                    │
            YES                     NO
             │                      │
             ▼                      ▼
        Return form      Save to DB & 
        + errors         Redirect to success
        (400 context)    (200 OK)
```

---

## Phần 4: TourDto Validation Flow

```
TourDto {
  @NotBlank tourName;
  @ValidTourCode tourCode;           ← CUSTOM F Field-level
  String description;
  
  @Positive adultPrice;
  @Positive childPrice;
  
  @FutureOrToday startDate;          ← CUSTOM Field-level
  LocalDate endDate;
}

@ChildPriceNotGreater               ← CUSTOM Class-level
@EndDateAfterStart                  ← CUSTOM Class-level
public class TourDto { ... }
```

---

## Phần 5: Validation Annotation Mapping

### Standard jakarta.validation Annotations

```java
@NotBlank(message = "Tên tour không được để trống")
String tourName;

@Positive(message = "Giá người lớn phải lớn hơn 0")
BigDecimal adultPrice;

@Positive(message = "Giá trẻ em phải lớn hơn 0")
BigDecimal childPrice;
```

### Custom Annotations (Tạo mới)

```java
// Field-Level
@ValidTourCode(message = "Mã Tour phải là VN_##### hoặc INT_#####")
String tourCode;

@FutureOrToday(message = "Ngày khởi hành phải từ hôm nay trở đi")
LocalDate startDate;

// Class-Level
@ChildPriceNotGreater(message = "Giá trẻ em không được vượt quá giá người lớn")
@EndDateAfterStart(message = "Ngày kết thúc phải sau ngày khởi hành")
public class TourDto { ... }
```

---

## Phần 6: Error Handling & Resilience

### How System Handles Malicious Data (No 500 Crash):

```
Malicious Test Case 1: Invalid Tour Code Format
INPUT: tourCode = "WRONG123"
├─ @ValidTourCode validator check
├─ Pattern match: WRONG123 vs (VN_\d{5}|INT_\d{5})
├─ Result: NO match
├─ Return: false (not throw exception)
├─ BindingResult capture: field="tourCode", message="..."
└─ Response: 400 Bad Request with error message (NOT 500)

Malicious Test Case 2: Child Price > Adult Price  
INPUT: adultPrice=1000000, childPrice=2000000
├─ Field-level: @Positive both PASS (both > 0)
├─ Class-level: @ChildPriceNotGreater check
├─ Compare: childPrice > adultPrice → TRUE (invalid)
├─ Validator return: false
├─ BindingResult capture: field="childPrice", message="..."
└─ Response: 400 Bad Request (NOT 500 arithmetic exception)

Malicious Test Case 3: End Date Before Start Date
INPUT: startDate="2026-04-20", endDate="2026-04-15"
├─ Field-level: @FutureOrToday on startDate → PASS
├─ Class-level: @EndDateAfterStart check
├─ Compare: endDate.isBefore(startDate) → TRUE (invalid)
├─ Validator return: false
├─ BindingResult capture: field="endDate", message="..."
└─ Response: 400 Bad Request (NOT 500 date comparison crash)

KEY RESILIENCE STRATEGIES:
✓ Validators return boolean (true/false) - no exception throwage
✓ Input nulls handled gracefully (@NotNull for required fields)
✓ Type mismatches caught by Spring converter (before validator)
✓ BindingResult accumulate all errors (not fail on first error)
✓ Try-catch in Controller for unexpected runtime errors
✓ HTTP 400 Bad Request for validation errors (not 500)
```

---

## Files to Create

1. **ValidTourCode.java** - Custom Field-Level Annotation
2. **ValidTourCodeValidator.java** - Validator implementation
3. **FutureOrToday.java** - Custom Field-Level Annotation (date >= today)
4. **FutureOrTodayValidator.java** - Validator implementation
5. **ChildPriceNotGreater.java** - Custom Class-Level Annotation
6. **ChildPriceNotGreaterValidator.java** - Validator implementation
7. **EndDateAfterStart.java** - Custom Class-Level Annotation
8. **EndDateAfterStartValidator.java** - Validator implementation
9. **TourDto.java** - DTO with all constraints
10. **TourController.java** - GET (show form) + POST (create tour)
11. **create-tour.html** - Thymeleaf form with error display

---

## Kiểm Thử Rủi Ro (Risk Test Cases)

Xem phần tiếp theo...

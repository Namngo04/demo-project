package com.nam.banking_app.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Các annotation này sẽ tự động tạo ra tất cả các hàm bạn thấy ở trên
@Data                   // Tạo getter, setter, toString, equals, hashCode
@Builder                // Tạo ra hàm builder() mà đang bị báo lỗi
@NoArgsConstructor      // Tạo constructor rỗng
@AllArgsConstructor     // Tạo constructor với tất cả các tham số
public class PageDto<T> {

    // CHỈ CẦN GIỮ LẠI CÁC TRƯỜNG DỮ LIỆU
    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;

    // KHÔNG cần viết thêm bất kỳ hàm nào khác!
}
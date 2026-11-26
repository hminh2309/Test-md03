package org.example.test.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class BuildingRequest {

    @NotBlank(message = "Tên tòa nhà không được để trống")
    private String buildingName;

    @NotNull(message = "Diện tích xây dựng không được để trống")
    private Double buildingArea;

    @NotBlank(message = "Đơn vị diện tích không được để trống")
    private String areaUnit;

    @NotNull(message = "Ngày khởi công không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "Thời gian xây dựng không được để trống")
    private Integer time;

    @NotBlank(message = "Đơn vị thời gian không được để trống")
    private String timeUnit;

    private String design;
    private MultipartFile designFile;
    @NotBlank(message = "Nội dung xây dựng không được để trống")
    private String content;
    private Short status;
}

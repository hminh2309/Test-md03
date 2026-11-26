package org.example.test.controller;

import jakarta.validation.Valid;
import org.example.test.dto.ApiResponse;
import org.example.test.dto.BuildingRequest;
import org.example.test.entity.Building;
import org.example.test.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/buildings")
public class BuildingController {

    @Autowired
    private BuildingService buildingService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Building>>> getAll(@RequestParam(defaultValue = "0") int page) {
        Page<Building> data = buildingService.getAllBuildings(page);
        ApiResponse<Page<Building>> response = new ApiResponse<>(
                true, "Lấy danh sách tòa nhà thành công", data, null, HttpStatus.OK
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Building>> create(@Valid @ModelAttribute BuildingRequest request) {
        Building data = buildingService.createBuilding(request);
        ApiResponse<Building> response = new ApiResponse<>(
                true, "Thêm mới tòa nhà thành công", data, null, HttpStatus.CREATED
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Building>> update(@PathVariable Long id,
                                                        @Valid @ModelAttribute BuildingRequest request) {
        Building data = buildingService.updateBuilding(id, request);
        ApiResponse<Building> response = new ApiResponse<>(
                true, "Cập nhật thông tin tòa nhà thành công", data, null, HttpStatus.OK
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Building>> changeStatus(@PathVariable Long id,
                                                              @RequestParam Short status) {
        Building data = buildingService.changeStatus(id, status);
        ApiResponse<Building> response = new ApiResponse<>(
                true, "Thay đổi trạng thái thành công", data, null, HttpStatus.OK
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Building>>> search(@RequestParam(required = false) String name,
                                                              @RequestParam(required = false) Short status) {
        List<Building> data;
        if (name != null && !name.isBlank()) {
            data = buildingService.searchByName(name);
        } else if (status != null) {
            data = buildingService.searchByStatus(status);
        } else {
            data = buildingService.getAllBuildings(0).getContent();
        }
        ApiResponse<List<Building>> response = new ApiResponse<>(
                true, "Tìm kiếm thành công", data, null, HttpStatus.OK
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}

package org.example.test.service;

import org.example.test.dto.BuildingRequest;
import org.example.test.entity.Building;
import org.example.test.repository.BuildingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;

    private final String UPLOAD_DIR = "uploads/";

    public Page<Building> getAllBuildings(int page) {
        Pageable pageable = PageRequest.of(page, 5);
        return buildingRepository.findAll(pageable);
    }

    public Building createBuilding(BuildingRequest request) {
        if (buildingRepository.existsByBuildingName(request.getBuildingName())) {
            throw new RuntimeException("Tên tòa nhà đã tồn tại");
        }

        String designPath = request.getDesign();
        if (request.getDesignFile() != null && !request.getDesignFile().isEmpty()) {
            designPath = saveImage(request.getDesignFile());
        }
        if (designPath == null || designPath.isBlank()) {
            throw new RuntimeException("Đường dẫn ảnh thiết kế không được để trống");
        }

        Building building = new Building();
        building.setBuildingName(request.getBuildingName());
        building.setBuildingArea(request.getBuildingArea());
        building.setAreaUnit(request.getAreaUnit());
        building.setStartDate(request.getStartDate());
        building.setTime(request.getTime());
        building.setTimeUnit(request.getTimeUnit());
        building.setDesign(designPath);
        building.setContent(request.getContent());
        building.setStatus(request.getStatus() != null ? request.getStatus() : (short) 1);

        return buildingRepository.save(building);
    }

    public Building updateBuilding(Long id, BuildingRequest request) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà có id: " + id));

        if (buildingRepository.existsByBuildingNameAndIdNot(request.getBuildingName(), id)) {
            throw new RuntimeException("Tên tòa nhà đã bị trùng với tòa nhà khác");
        }

        building.setBuildingName(request.getBuildingName());
        building.setBuildingArea(request.getBuildingArea());
        building.setAreaUnit(request.getAreaUnit());
        building.setStartDate(request.getStartDate());
        building.setTime(request.getTime());
        building.setTimeUnit(request.getTimeUnit());
        building.setContent(request.getContent());

        if (request.getDesignFile() != null && !request.getDesignFile().isEmpty()) {
            String newImagePath = saveImage(request.getDesignFile());
            building.setDesign(newImagePath);
        } else if (request.getDesign() != null && !request.getDesign().isBlank()) {
            building.setDesign(request.getDesign());
        }

        return buildingRepository.save(building);
    }

    public Building changeStatus(Long id, Short newStatus) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà có id: " + id));

        if (building.getStatus() != null && building.getStatus() == 2) {
            throw new RuntimeException("Tòa nhà đã hoàn thành, không được phép thay đổi trạng thái nữa");
        }

        if (newStatus != 0 && newStatus != 1 && newStatus != 2) {
            throw new RuntimeException("Trạng thái không hợp lệ (chỉ nhận 0, 1, 2)");
        }

        building.setStatus(newStatus);
        return buildingRepository.save(building);
    }

    public List<Building> searchByName(String name) {
        return buildingRepository.findByBuildingNameContainingIgnoreCase(name);
    }

    public List<Building> searchByStatus(Short status) {
        return buildingRepository.findByStatus(status);
    }

    private String saveImage(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);
            return "/" + UPLOAD_DIR + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi upload ảnh: " + e.getMessage());
        }
    }
}
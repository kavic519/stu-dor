package com.kavic.studor.dorm_service.controller;

import com.kavic.studor.dorm_service.dto.BuildingDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.dto.Result;
import com.kavic.studor.dorm_service.service.BuildingService;
import com.kavic.studor.dorm_service.vo.BuildingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 楼宇控制器
 */
@RestController
@RequestMapping("/api/dorm/buildings")
@Validated
public class BuildingController {
    
    @Autowired
    private BuildingService buildingService;
    
    /**
     * 创建楼宇
     */
    @PostMapping
    public Result<Long> createBuilding(@Valid @RequestBody BuildingDTO buildingDTO) {
        Long buildingId = buildingService.createBuilding(buildingDTO);
        return Result.success(buildingId);
    }
    
    /**
     * 更新楼宇
     */
    @PutMapping("/{id}")
    public Result<Void> updateBuilding(@PathVariable Long id, @Valid @RequestBody BuildingDTO buildingDTO) {
        buildingDTO.setId(id);
        buildingService.updateBuilding(buildingDTO);
        return Result.success();
    }
    
    /**
     * 删除楼宇
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBuilding(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return Result.success();
    }
    
    /**
     * 根据ID获取楼宇
     */
    @GetMapping("/{id}")
    public Result<BuildingVO> getBuildingById(@PathVariable Long id) {
        BuildingVO buildingVO = buildingService.getBuildingById(id);
        if (buildingVO == null) {
            return Result.error("楼宇不存在");
        }
        return Result.success(buildingVO);
    }
    
    /**
     * 分页查询楼宇列表
     */
    @GetMapping
    public Result<PageResponseDTO<BuildingVO>> getBuildingPage(
            @RequestParam(required = false) String buildingCode,
            @RequestParam(required = false) String buildingName,
            @RequestParam(required = false) Integer buildingType,
            @RequestParam(required = false) Integer status,
            PageRequestDTO pageRequest) {
        
        PageResponseDTO<BuildingVO> pageResponse = buildingService.getBuildingPage(
                buildingCode, buildingName, buildingType, status, pageRequest);
        return Result.success(pageResponse);
    }
    
    /**
     * 获取所有启用的楼宇
     */
    @GetMapping("/enabled")
    public Result<List<BuildingVO>> getAllEnabledBuildings() {
        List<BuildingVO> buildings = buildingService.getAllEnabledBuildings();
        return Result.success(buildings);
    }
}

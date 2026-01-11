package com.kavic.studor.dorm_service.controller;

import com.kavic.studor.dorm_service.dto.DormitoryDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.dto.Result;
import com.kavic.studor.dorm_service.service.DormitoryService;
import com.kavic.studor.dorm_service.vo.DormitoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 宿舍控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/dorm/dormitories")
@Validated
public class DormitoryController {
    
    @Autowired
    private DormitoryService dormitoryService;
    
    @Value("${server.port}")
    private String serverPort;
    
    /**
     * 创建宿舍
     */
    @PostMapping
    public Result<Long> createDormitory(@Valid @RequestBody DormitoryDTO dormitoryDTO) {
        Long dormitoryId = dormitoryService.createDormitory(dormitoryDTO);
        return Result.success(dormitoryId);
    }
    
    /**
     * 更新宿舍
     */
    @PutMapping("/{id}")
    public Result<Void> updateDormitory(@PathVariable Long id, @Valid @RequestBody DormitoryDTO dormitoryDTO) {
        dormitoryDTO.setId(id);
        dormitoryService.updateDormitory(dormitoryDTO);
        return Result.success();
    }
    
    /**
     * 删除宿舍
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDormitory(@PathVariable Long id) {
        dormitoryService.deleteDormitory(id);
        return Result.success();
    }
    
    /**
     * 根据ID获取宿舍
     */
    @GetMapping("/{id}")
    public Result<DormitoryVO> getDormitoryById(@PathVariable Long id) {
        log.info("宿舍服务请求处理 - 实例端口: {}, 宿舍ID: {}", serverPort, id);
        DormitoryVO dormitoryVO = dormitoryService.getDormitoryById(id);
        if (dormitoryVO == null) {
            log.warn("宿舍不存在 - 实例端口: {}, 宿舍ID: {}", serverPort, id);
            return Result.error("宿舍不存在");
        }
        log.info("宿舍查询成功 - 实例端口: {}, 宿舍ID: {}", serverPort, id);
        return Result.success(dormitoryVO);
    }
    
    /**
     * 分页查询宿舍列表
     */
    @GetMapping
    public Result<PageResponseDTO<DormitoryVO>> getDormitoryPage(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Integer roomType,
            @RequestParam(required = false) Integer roomStatus,
            PageRequestDTO pageRequest) {
        
        PageResponseDTO<DormitoryVO> pageResponse = dormitoryService.getDormitoryPage(
                buildingId, roomNumber, floor, roomType, roomStatus, pageRequest);
        return Result.success(pageResponse);
    }
    
    /**
     * 根据楼宇ID查询宿舍列表
     */
    @GetMapping("/building/{buildingId}")
    public Result<List<DormitoryVO>> getDormitoriesByBuildingId(@PathVariable Long buildingId) {
        List<DormitoryVO> dormitories = dormitoryService.getDormitoriesByBuildingId(buildingId);
        return Result.success(dormitories);
    }
}

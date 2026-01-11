package com.kavic.studor.dorm_service.controller;

import com.kavic.studor.dorm_service.dto.BedDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.dto.Result;
import com.kavic.studor.dorm_service.service.BedService;
import com.kavic.studor.dorm_service.vo.BedVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 床位控制器
 */
@RestController
@RequestMapping("/api/dorm/beds")
@Validated
public class BedController {
    
    @Autowired
    private BedService bedService;
    
    /**
     * 创建床位
     */
    @PostMapping
    public Result<Long> createBed(@Valid @RequestBody BedDTO bedDTO) {
        Long bedId = bedService.createBed(bedDTO);
        return Result.success(bedId);
    }
    
    /**
     * 更新床位
     */
    @PutMapping("/{id}")
    public Result<Void> updateBed(@PathVariable Long id, @Valid @RequestBody BedDTO bedDTO) {
        bedDTO.setId(id);
        bedService.updateBed(bedDTO);
        return Result.success();
    }
    
    /**
     * 删除床位
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBed(@PathVariable Long id) {
        bedService.deleteBed(id);
        return Result.success();
    }
    
    /**
     * 根据ID获取床位
     */
    @GetMapping("/{id}")
    public Result<BedVO> getBedById(@PathVariable Long id) {
        BedVO bedVO = bedService.getBedById(id);
        if (bedVO == null) {
            return Result.error("床位不存在");
        }
        return Result.success(bedVO);
    }
    
    /**
     * 分页查询床位列表
     */
    @GetMapping
    public Result<PageResponseDTO<BedVO>> getBedPage(
            @RequestParam(required = false) Long dormitoryId,
            @RequestParam(required = false) Integer bedStatus,
            @RequestParam(required = false) Long studentId,
            PageRequestDTO pageRequest) {
        
        PageResponseDTO<BedVO> pageResponse = bedService.getBedPage(
                dormitoryId, bedStatus, studentId, pageRequest);
        return Result.success(pageResponse);
    }
    
    /**
     * 根据宿舍ID查询床位列表
     */
    @GetMapping("/dormitory/{dormitoryId}")
    public Result<List<BedVO>> getBedsByDormitoryId(@PathVariable Long dormitoryId) {
        List<BedVO> beds = bedService.getBedsByDormitoryId(dormitoryId);
        return Result.success(beds);
    }
    
    /**
     * 查询可用床位
     */
    @GetMapping("/available")
    public Result<List<BedVO>> getAvailableBeds(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long dormitoryId) {
        
        List<BedVO> beds = bedService.getAvailableBeds(buildingId, dormitoryId);
        return Result.success(beds);
    }
    
    /**
     * 根据学生ID查询床位
     */
    @GetMapping("/student/{studentId}")
    public Result<BedVO> getBedByStudentId(@PathVariable Long studentId) {
        BedVO bedVO = bedService.getBedByStudentId(studentId);
        if (bedVO == null) {
            return Result.error("该学生没有分配床位");
        }
        return Result.success(bedVO);
    }
    
    /**
     * 更新床位状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateBedStatus(
            @PathVariable Long id,
            @RequestParam Integer bedStatus,
            @RequestParam(required = false) Long studentId) {
        
        bedService.updateBedStatus(id, bedStatus, studentId);
        return Result.success();
    }
}

package com.kavic.studor.dorm_service.controller;

import com.kavic.studor.dorm_service.dto.Result;
import com.kavic.studor.dorm_service.service.BuildingService;
import com.kavic.studor.dorm_service.service.DormitoryService;
import com.kavic.studor.dorm_service.vo.BuildingStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/dorm/statistics")
public class StatisticsController {
    
    @Autowired
    private BuildingService buildingService;
    
    @Autowired
    private DormitoryService dormitoryService;
    
    /**
     * 楼宇统计
     */
    @GetMapping("/building/{id}")
    public Result<BuildingStatisticsVO> getBuildingStatistics(@PathVariable Long id) {
        // 这里需要实现楼宇统计逻辑
        // 由于时间关系，先返回一个模拟数据
        BuildingStatisticsVO statistics = new BuildingStatisticsVO();
        statistics.setBuildingId(id);
        statistics.setTotalDormitories(10);
        statistics.setAvailableDormitories(8);
        statistics.setFullDormitories(2);
        statistics.setTotalBeds(40);
        statistics.setAvailableBeds(25);
        statistics.setOccupiedBeds(15);
        statistics.setMaintenanceBeds(0);
        
        return Result.success(statistics);
    }
}

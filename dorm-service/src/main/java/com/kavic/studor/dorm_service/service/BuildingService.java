package com.kavic.studor.dorm_service.service;

import com.kavic.studor.dorm_service.dto.BuildingDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.entity.Building;
import com.kavic.studor.dorm_service.mapper.BuildingMapper;
import com.kavic.studor.dorm_service.vo.BuildingVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 楼宇服务
 */
@Service
public class BuildingService {
    
    @Autowired
    private BuildingMapper buildingMapper;
    
    /**
     * 创建楼宇
     */
    @Transactional
    public Long createBuilding(BuildingDTO buildingDTO) {
        // 检查楼宇编号是否已存在
        Building existingBuilding = buildingMapper.selectByBuildingCode(buildingDTO.getBuilding_code());
        if (existingBuilding != null) {
            throw new RuntimeException("楼宇编号已存在");
        }
        
        Building building = new Building();
        BeanUtils.copyProperties(buildingDTO, building);
        buildingMapper.insert(building);
        
        return building.getId();
    }
    
    /**
     * 更新楼宇
     */
    @Transactional
    public void updateBuilding(BuildingDTO buildingDTO) {
        Building building = buildingMapper.selectById(buildingDTO.getId());
        if (building == null) {
            throw new RuntimeException("楼宇不存在");
        }
        
        // 检查楼宇编号是否与其他楼宇冲突
        Building existingBuilding = buildingMapper.selectByBuildingCode(buildingDTO.getBuilding_code());
        if (existingBuilding != null && !existingBuilding.getId().equals(buildingDTO.getId())) {
            throw new RuntimeException("楼宇编号已存在");
        }
        
        BeanUtils.copyProperties(buildingDTO, building);
        buildingMapper.updateById(building);
    }
    
    /**
     * 删除楼宇
     */
    @Transactional
    public void deleteBuilding(Long id) {
        Building building = buildingMapper.selectById(id);
        if (building == null) {
            throw new RuntimeException("楼宇不存在");
        }
        
        buildingMapper.deleteById(id);
    }
    
    /**
     * 根据ID获取楼宇
     */
    public BuildingVO getBuildingById(Long id) {
        Building building = buildingMapper.selectById(id);
        if (building == null) {
            return null;
        }
        
        return convertToVO(building);
    }
    
    /**
     * 分页查询楼宇列表
     */
    public PageResponseDTO<BuildingVO> getBuildingPage(String buildingCode, String buildingName, 
                                                      Integer buildingType, Integer status, 
                                                      PageRequestDTO pageRequest) {
        // 查询数据
        List<Building> buildings = buildingMapper.selectPage(buildingCode, buildingName, buildingType, status);
        
        // 转换为VO
        List<BuildingVO> buildingVOs = buildings.stream()
                .skip(pageRequest.getOffset())
                .limit(pageRequest.getPageSize())
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 获取总数
        int total = buildingMapper.countAll();
        
        return PageResponseDTO.of(pageRequest.getPageNum(), pageRequest.getPageSize(), (long) total, buildingVOs);
    }
    
    /**
     * 获取所有启用的楼宇
     */
    public List<BuildingVO> getAllEnabledBuildings() {
        List<Building> buildings = buildingMapper.selectAllEnabled();
        return buildings.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 转换实体为VO
     */
    private BuildingVO convertToVO(Building building) {
        BuildingVO vo = new BuildingVO();
        BeanUtils.copyProperties(building, vo);
        
        // 设置类型描述
        Building.BuildingType type = Building.BuildingType.fromCode(building.getBuilding_type());
        if (type != null) {
            vo.setBuilding_type_desc(type.getDesc());
        }
        
        // 设置状态描述
        Building.Status status = Building.Status.fromCode(building.getStatus());
        if (status != null) {
            vo.setStatus_desc(status.getDesc());
        }
        
        return vo;
    }
}

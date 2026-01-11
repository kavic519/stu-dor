package com.kavic.studor.dorm_service.service;

import com.kavic.studor.dorm_service.dto.DormitoryDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.entity.Building;
import com.kavic.studor.dorm_service.entity.Dormitory;
import com.kavic.studor.dorm_service.mapper.BuildingMapper;
import com.kavic.studor.dorm_service.mapper.DormitoryMapper;
import com.kavic.studor.dorm_service.vo.DormitoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍服务
 */
@Service
public class DormitoryService {
    
    @Autowired
    private DormitoryMapper dormitoryMapper;
    
    @Autowired
    private BuildingMapper buildingMapper;
    
    /**
     * 创建宿舍
     */
    @Transactional
    public Long createDormitory(DormitoryDTO dormitoryDTO) {
        // 检查楼宇是否存在
        Building building = buildingMapper.selectById(dormitoryDTO.getBuildingId());
        if (building == null) {
            throw new RuntimeException("楼宇不存在");
        }
        
        // 检查宿舍是否已存在
        Dormitory existingDormitory = dormitoryMapper.selectByBuildingIdAndRoomNumber(
                dormitoryDTO.getBuildingId(), dormitoryDTO.getRoomNumber());
        if (existingDormitory != null) {
            throw new RuntimeException("该楼宇中已存在相同房间号的宿舍");
        }
        
        Dormitory dormitory = new Dormitory();
        BeanUtils.copyProperties(dormitoryDTO, dormitory);
        dormitoryMapper.insert(dormitory);
        
        return dormitory.getId();
    }
    
    /**
     * 更新宿舍
     */
    @Transactional
    public void updateDormitory(DormitoryDTO dormitoryDTO) {
        Dormitory dormitory = dormitoryMapper.selectById(dormitoryDTO.getId());
        if (dormitory == null) {
            throw new RuntimeException("宿舍不存在");
        }
        
        // 检查楼宇是否存在
        Building building = buildingMapper.selectById(dormitoryDTO.getBuildingId());
        if (building == null) {
            throw new RuntimeException("楼宇不存在");
        }
        
        // 检查宿舍是否与其他宿舍冲突
        Dormitory existingDormitory = dormitoryMapper.selectByBuildingIdAndRoomNumber(
                dormitoryDTO.getBuildingId(), dormitoryDTO.getRoomNumber());
        if (existingDormitory != null && !existingDormitory.getId().equals(dormitoryDTO.getId())) {
            throw new RuntimeException("该楼宇中已存在相同房间号的宿舍");
        }
        
        BeanUtils.copyProperties(dormitoryDTO, dormitory);
        dormitoryMapper.updateById(dormitory);
    }
    
    /**
     * 删除宿舍
     */
    @Transactional
    public void deleteDormitory(Long id) {
        Dormitory dormitory = dormitoryMapper.selectById(id);
        if (dormitory == null) {
            throw new RuntimeException("宿舍不存在");
        }
        
        dormitoryMapper.deleteById(id);
    }
    
    /**
     * 根据ID获取宿舍
     */
    public DormitoryVO getDormitoryById(Long id) {
        Dormitory dormitory = dormitoryMapper.selectById(id);
        if (dormitory == null) {
            return null;
        }
        
        return convertToVO(dormitory);
    }
    
    /**
     * 分页查询宿舍列表
     */
    public PageResponseDTO<DormitoryVO> getDormitoryPage(Long buildingId, String roomNumber, 
                                                        Integer floor, Integer roomType, 
                                                        Integer roomStatus, PageRequestDTO pageRequest) {
        // 查询数据
        List<Dormitory> dormitories = dormitoryMapper.selectPage(buildingId, roomNumber, floor, roomType, roomStatus);
        
        // 转换为VO
        List<DormitoryVO> dormitoryVOs = dormitories.stream()
                .skip(pageRequest.getOffset())
                .limit(pageRequest.getPageSize())
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 获取总数
        int total = dormitoryMapper.countAll();
        
        return PageResponseDTO.of(pageRequest.getPageNum(), pageRequest.getPageSize(), (long) total, dormitoryVOs);
    }
    
    /**
     * 根据楼宇ID查询宿舍列表
     */
    public List<DormitoryVO> getDormitoriesByBuildingId(Long buildingId) {
        List<Dormitory> dormitories = dormitoryMapper.selectByBuildingId(buildingId);
        return dormitories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新宿舍占用床位数
     */
    @Transactional
    public void updateOccupiedBeds(Long dormitoryId, Integer occupiedBeds) {
        Dormitory dormitory = dormitoryMapper.selectById(dormitoryId);
        if (dormitory == null) {
            throw new RuntimeException("宿舍不存在");
        }
        
        if (occupiedBeds < 0 || occupiedBeds > dormitory.getTotalBeds()) {
            throw new RuntimeException("占用床位数无效");
        }
        
        dormitoryMapper.updateOccupiedBeds(dormitoryId, occupiedBeds);
        
        // 更新宿舍状态
        updateDormitoryStatus(dormitoryId);
    }
    
    /**
     * 更新宿舍状态
     */
    private void updateDormitoryStatus(Long dormitoryId) {
        Dormitory dormitory = dormitoryMapper.selectById(dormitoryId);
        if (dormitory == null) {
            return;
        }
        
        Integer newStatus = dormitory.getRoomStatus();
        if (dormitory.getOccupiedBeds() >= dormitory.getTotalBeds()) {
            newStatus = Dormitory.RoomStatus.FULL.getCode();
        } else if (dormitory.getRoomStatus().equals(Dormitory.RoomStatus.UNDER_MAINTENANCE.getCode())) {
            // 保持维修状态
            newStatus = Dormitory.RoomStatus.UNDER_MAINTENANCE.getCode();
        } else {
            newStatus = Dormitory.RoomStatus.AVAILABLE.getCode();
        }
        
        if (!dormitory.getRoomStatus().equals(newStatus)) {
            dormitory.setRoomStatus(newStatus);
            dormitoryMapper.updateById(dormitory);
        }
    }
    
    /**
     * 转换实体为VO
     */
    private DormitoryVO convertToVO(Dormitory dormitory) {
        DormitoryVO vo = new DormitoryVO();
        BeanUtils.copyProperties(dormitory, vo);
        
        // 设置楼宇信息
        Building building = buildingMapper.selectById(dormitory.getBuildingId());
        if (building != null) {
            vo.setBuildingName(building.getBuilding_name());
            vo.setBuildingCode(building.getBuilding_code());
        }
        
        // 设置房间类型描述
        Dormitory.RoomType roomType = Dormitory.RoomType.fromCode(dormitory.getRoomType());
        if (roomType != null) {
            vo.setRoomTypeDesc(roomType.getDesc());
        }
        
        // 设置房间状态描述
        Dormitory.RoomStatus roomStatus = Dormitory.RoomStatus.fromCode(dormitory.getRoomStatus());
        if (roomStatus != null) {
            vo.setRoomStatusDesc(roomStatus.getDesc());
        }
        
        return vo;
    }
}

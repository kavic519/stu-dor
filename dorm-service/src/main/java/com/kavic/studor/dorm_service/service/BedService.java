package com.kavic.studor.dorm_service.service;

import com.kavic.studor.dorm_service.dto.BedDTO;
import com.kavic.studor.dorm_service.dto.PageRequestDTO;
import com.kavic.studor.dorm_service.dto.PageResponseDTO;
import com.kavic.studor.dorm_service.entity.Bed;
import com.kavic.studor.dorm_service.entity.Dormitory;
import com.kavic.studor.dorm_service.mapper.BedMapper;
import com.kavic.studor.dorm_service.mapper.DormitoryMapper;
import com.kavic.studor.dorm_service.vo.BedVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 床位服务
 */
@Service
public class BedService {
    
    @Autowired
    private BedMapper bedMapper;
    
    @Autowired
    private DormitoryMapper dormitoryMapper;
    
    @Autowired
    private DormitoryService dormitoryService;
    
    /**
     * 创建床位
     */
    @Transactional
    public Long createBed(BedDTO bedDTO) {
        // 检查宿舍是否存在
        Dormitory dormitory = dormitoryMapper.selectById(bedDTO.getDormitoryId());
        if (dormitory == null) {
            throw new RuntimeException("宿舍不存在");
        }
        
        // 检查床位是否已存在
        Bed existingBed = bedMapper.selectByDormitoryIdAndBedNumber(
                bedDTO.getDormitoryId(), bedDTO.getBedNumber());
        if (existingBed != null) {
            throw new RuntimeException("该宿舍中已存在相同床位号的床位");
        }
        
        // 检查床位数量是否超过宿舍总床位数
        int bedCount = bedMapper.countByDormitoryId(bedDTO.getDormitoryId());
        if (bedCount >= dormitory.getTotalBeds()) {
            throw new RuntimeException("床位数量已超过宿舍总床位数");
        }
        
        Bed bed = new Bed();
        BeanUtils.copyProperties(bedDTO, bed);
        bedMapper.insert(bed);
        
        return bed.getId();
    }
    
    /**
     * 更新床位
     */
    @Transactional
    public void updateBed(BedDTO bedDTO) {
        Bed bed = bedMapper.selectById(bedDTO.getId());
        if (bed == null) {
            throw new RuntimeException("床位不存在");
        }
        
        // 检查宿舍是否存在
        Dormitory dormitory = dormitoryMapper.selectById(bedDTO.getDormitoryId());
        if (dormitory == null) {
            throw new RuntimeException("宿舍不存在");
        }
        
        // 检查床位是否与其他床位冲突
        Bed existingBed = bedMapper.selectByDormitoryIdAndBedNumber(
                bedDTO.getDormitoryId(), bedDTO.getBedNumber());
        if (existingBed != null && !existingBed.getId().equals(bedDTO.getId())) {
            throw new RuntimeException("该宿舍中已存在相同床位号的床位");
        }
        
        BeanUtils.copyProperties(bedDTO, bed);
        bedMapper.updateById(bed);
    }
    
    /**
     * 删除床位
     */
    @Transactional
    public void deleteBed(Long id) {
        Bed bed = bedMapper.selectById(id);
        if (bed == null) {
            throw new RuntimeException("床位不存在");
        }
        
        bedMapper.deleteById(id);
    }
    
    /**
     * 根据ID获取床位
     */
    public BedVO getBedById(Long id) {
        Bed bed = bedMapper.selectById(id);
        if (bed == null) {
            return null;
        }
        
        return convertToVO(bed);
    }
    
    /**
     * 分页查询床位列表
     */
    public PageResponseDTO<BedVO> getBedPage(Long dormitoryId, Integer bedStatus, 
                                            Long studentId, PageRequestDTO pageRequest) {
        // 查询数据
        List<Bed> beds = bedMapper.selectPage(dormitoryId, bedStatus, studentId);
        
        // 转换为VO
        List<BedVO> bedVOs = beds.stream()
                .skip(pageRequest.getOffset())
                .limit(pageRequest.getPageSize())
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 获取总数
        int total = bedMapper.countByDormitoryId(dormitoryId != null ? dormitoryId : 0L);
        
        return PageResponseDTO.of(pageRequest.getPageNum(), pageRequest.getPageSize(), (long) total, bedVOs);
    }
    
    /**
     * 根据宿舍ID查询床位列表
     */
    public List<BedVO> getBedsByDormitoryId(Long dormitoryId) {
        List<Bed> beds = bedMapper.selectByDormitoryId(dormitoryId);
        return beds.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 查询可用床位
     */
    public List<BedVO> getAvailableBeds(Long buildingId, Long dormitoryId) {
        List<Bed> beds = bedMapper.selectAvailableBeds(buildingId, dormitoryId);
        return beds.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据学生ID查询床位
     */
    public BedVO getBedByStudentId(Long studentId) {
        Bed bed = bedMapper.selectByStudentId(studentId);
        if (bed == null) {
            return null;
        }
        
        return convertToVO(bed);
    }
    
    /**
     * 更新床位状态
     */
    @Transactional
    public void updateBedStatus(Long bedId, Integer bedStatus, Long studentId) {
        Bed bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw new RuntimeException("床位不存在");
        }
        
        // 更新床位状态
        bedMapper.updateBedStatus(bedId, bedStatus, studentId);
        
        // 更新宿舍占用床位数
        updateDormitoryOccupiedBeds(bed.getDormitoryId());
    }
    
    /**
     * 更新宿舍占用床位数
     */
    private void updateDormitoryOccupiedBeds(Long dormitoryId) {
        int occupiedBeds = bedMapper.countByDormitoryIdAndStatus(dormitoryId, Bed.BedStatus.OCCUPIED.getCode());
        dormitoryService.updateOccupiedBeds(dormitoryId, occupiedBeds);
    }
    
    /**
     * 转换实体为VO
     */
    private BedVO convertToVO(Bed bed) {
        BedVO vo = new BedVO();
        BeanUtils.copyProperties(bed, vo);
        
        // 设置宿舍和楼宇信息
        Dormitory dormitory = dormitoryMapper.selectById(bed.getDormitoryId());
        if (dormitory != null) {
            vo.setRoomNumber(dormitory.getRoomNumber());
            
            // 这里可以添加楼宇信息的查询，但需要BuildingMapper
            // 暂时先设置楼宇名称为空
            vo.setBuildingName("");
        }
        
        // 设置床位状态描述
        Bed.BedStatus bedStatus = Bed.BedStatus.fromCode(bed.getBedStatus());
        if (bedStatus != null) {
            vo.setBedStatusDesc(bedStatus.getDesc());
        }
        
        // 这里可以添加学生信息的查询，但需要调用用户服务
        // 暂时先设置学生名称为空
        vo.setStudentName("");
        
        return vo;
    }
}

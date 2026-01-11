# 入住服务 (checkin-service) API 使用文档

## 服务基本信息
- **服务端口**: 8083
- **API前缀**: `/api/checkin`
- **服务注册**: Nacos (localhost:8848)
- **数据库**: checkin_db

## API接口详细说明

### 1. 入住申请相关接口

#### 1.1 提交入住申请
- **URL**: `POST /api/checkin/applications`
- **描述**: 学生提交入住申请（默认申请类型为CHECKIN）
- **请求体**:
```json
{
  "studentId": 1001,
  "preferredBuildingType": "MALE",
  "preferredRoomType": "FOUR_PERSON",
  "reason": "新生入学需要住宿"
}
```
- **注意**: `applicationType`字段默认为`CHECKIN`，无需手动指定
- **响应**:
```json
{
  "code": 200,
  "message": "申请提交成功",
  "data": {
    "applicationId": 1
  }
}
```

#### 1.2 查询学生申请列表
- **URL**: `GET /api/checkin/applications/student/{studentId}`
- **描述**: 查询指定学生的所有入住申请记录
- **示例**: `GET /api/checkin/applications/student/1001`
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "applicationType": "CHECKIN",
      "preferredBuildingType": "MALE",
      "preferredRoomType": "FOUR_PERSON",
      "reason": "新生入学需要住宿",
      "applicationStatus": "PENDING",
      "auditUserId": null,
      "auditTime": null,
      "auditRemark": null,
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 1.3 查询待审核申请
- **URL**: `GET /api/checkin/applications/pending`
- **描述**: 管理员查询所有待审核的入住申请
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "applicationType": "CHECKIN",
      "preferredBuildingType": "MALE",
      "preferredRoomType": "FOUR_PERSON",
      "reason": "新生入学需要住宿",
      "applicationStatus": "PENDING",
      "auditUserId": null,
      "auditTime": null,
      "auditRemark": null,
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 1.4 审核入住申请
- **URL**: `PUT /api/checkin/applications/{id}/audit`
- **描述**: 管理员审核入住申请（通过或拒绝）
- **请求体**:
```json
{
  "status": "APPROVED",
  "auditUserId": 2001,
  "auditRemark": "符合入住条件，审核通过"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "审核成功"
}
```

#### 1.5 取消入住申请
- **URL**: `PUT /api/checkin/applications/{id}/cancel?studentId={studentId}`
- **描述**: 学生取消自己的待审核入住申请
- **示例**: `PUT /api/checkin/applications/1/cancel?studentId=1001`
- **响应**:
```json
{
  "code": 200,
  "message": "取消成功"
}
```

#### 1.6 根据ID查询入住申请
- **URL**: `GET /api/checkin/applications/{id}`
- **描述**: 根据ID查询入住申请详情
- **示例**: `GET /api/checkin/applications/1`
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "studentId": 1001,
    "applicationType": "CHECKIN",
    "preferredBuildingType": "MALE",
    "preferredRoomType": "FOUR_PERSON",
    "reason": "新生入学需要住宿",
    "applicationStatus": "APPROVED",
    "auditUserId": 2001,
    "auditTime": "2025-12-28T11:00:00",
    "auditRemark": "符合入住条件，审核通过",
    "createTime": "2025-12-28T10:00:00",
    "updateTime": "2025-12-28T11:00:00"
  }
}
```

### 2. 调换申请相关接口

#### 2.1 提交调换申请
- **URL**: `POST /api/checkin/swap-applications`
- **描述**: 学生提交床位调换申请（学生必须有在住记录）
- **请求体**:
```json
{
  "studentId": 1001,
  "currentBedId": 5001,
  "targetBedId": 5002,
  "swapReason": "想换到更好的床位"
}
```
- **注意**: `targetBedId`为可选字段，如果不指定目标床位，表示申请调换但未指定具体床位
- **响应**:
```json
{
  "code": 200,
  "message": "调换申请提交成功",
  "data": {
    "applicationId": 1
  }
}
```

#### 2.2 查询学生调换申请列表
- **URL**: `GET /api/checkin/swap-applications/student/{studentId}`
- **描述**: 查询指定学生的所有调换申请记录
- **示例**: `GET /api/checkin/swap-applications/student/1001`
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "currentBedId": 5001,
      "targetBedId": 5002,
      "swapReason": "想换到更好的床位",
      "applicationStatus": "PENDING",
      "auditUserId": null,
      "auditTime": null,
      "auditRemark": null,
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 2.3 查询待审核调换申请
- **URL**: `GET /api/checkin/swap-applications/pending`
- **描述**: 管理员查询所有待审核的调换申请
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "currentBedId": 5001,
      "targetBedId": 5002,
      "swapReason": "想换到更好的床位",
      "applicationStatus": "PENDING",
      "auditUserId": null,
      "auditTime": null,
      "auditRemark": null,
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 2.4 审核调换申请
- **URL**: `PUT /api/checkin/swap-applications/{id}/audit`
- **描述**: 管理员审核调换申请（通过或拒绝）
- **请求体**:
```json
{
  "status": "APPROVED",
  "auditUserId": 2001,
  "auditRemark": "同意调换申请"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "调换申请审核成功"
}
```

#### 2.5 取消调换申请
- **URL**: `PUT /api/checkin/swap-applications/{id}/cancel?studentId={studentId}`
- **描述**: 学生取消自己的待审核调换申请
- **示例**: `PUT /api/checkin/swap-applications/1/cancel?studentId=1001`
- **响应**:
```json
{
  "code": 200,
  "message": "调换申请取消成功"
}
```

#### 2.6 根据ID查询调换申请
- **URL**: `GET /api/checkin/swap-applications/{id}`
- **描述**: 根据ID查询调换申请详情
- **示例**: `GET /api/checkin/swap-applications/1`
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "studentId": 1001,
    "currentBedId": 5001,
    "targetBedId": 5002,
    "swapReason": "想换到更好的床位",
    "applicationStatus": "APPROVED",
    "auditUserId": 2001,
    "auditTime": "2025-12-28T11:00:00",
    "auditRemark": "同意调换申请",
    "createTime": "2025-12-28T10:00:00",
    "updateTime": "2025-12-28T11:00:00"
  }
}
```

### 3. 床位分配相关接口

#### 3.1 分配床位
- **URL**: `POST /api/checkin/allocations`
- **描述**: 管理员为学生分配床位
- **请求体**:
```json
{
  "studentId": 1001,
  "bedId": 5001,
  "checkinDate": "2025-12-28",
  "expectedCheckoutDate": "2026-06-30",
  "remark": "新生入学分配"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "床位分配成功",
  "data": {
    "recordId": 1
  }
}
```

#### 3.2 查询学生住宿记录
- **URL**: `GET /api/checkin/allocations/student/{studentId}`
- **描述**: 查询学生的所有住宿记录
- **示例**: `GET /api/checkin/allocations/student/1001`
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "bedId": 5001,
      "checkinDate": "2025-12-28",
      "expectedCheckoutDate": "2026-06-30",
      "actualCheckoutDate": null,
      "recordStatus": "CHECKED_IN",
      "remark": "新生入学分配",
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 3.3 办理退宿
- **URL**: `PUT /api/checkin/allocations/{id}/checkout`
- **描述**: 为学生办理退宿手续
- **示例**: `PUT /api/checkin/allocations/1/checkout`
- **响应**:
```json
{
  "code": 200,
  "message": "退宿办理成功"
}
```

#### 3.4 查询在住记录
- **URL**: `GET /api/checkin/allocations/checked-in`
- **描述**: 查询所有在住学生记录
- **响应**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "studentId": 1001,
      "bedId": 5001,
      "checkinDate": "2025-12-28",
      "expectedCheckoutDate": "2026-06-30",
      "actualCheckoutDate": null,
      "recordStatus": "CHECKED_IN",
      "remark": "新生入学分配",
      "createTime": "2025-12-28T10:00:00",
      "updateTime": "2025-12-28T10:00:00"
    }
  ]
}
```

#### 3.5 查询已退宿记录
- **URL**: `GET /api/checkin/allocations/checked-out`
- **描述**: 查询所有已退宿记录
- **响应**: 类似在住记录查询

### 4. 枚举值说明

#### 4.1 申请类型 (ApplicationType)
```json
{
  "CHECKIN": 1,  // 入住申请
  "SWAP": 2      // 调换申请（已废弃，现在使用单独的调换申请接口）
}
```

#### 4.2 楼宇类型 (BuildingType)
```json
{
  "MALE": 1,     // 男生楼
  "FEMALE": 2    // 女生楼
}
```

#### 4.3 房间类型 (RoomType)
```json
{
  "FOUR_PERSON": 1,   // 四人间
  "SIX_PERSON": 2,    // 六人间
  "EIGHT_PERSON": 3   // 八人间
}
```

#### 4.4 申请状态 (ApplicationStatus)
```json
{
  "PENDING": 0,    // 待审核
  "APPROVED": 1,   // 已通过
  "REJECTED": 2,   // 已拒绝
  "CANCELLED": 3   // 已取消
}
```

#### 4.5 记录状态 (RecordStatus)
```json
{
  "CHECKED_IN": 1,   // 在住
  "CHECKED_OUT": 2   // 已退宿
}
```

## 使用流程示例

### 学生入住流程
1. **提交入住申请**: 学生通过 `POST /api/checkin/applications` 提交申请
2. **等待审核**: 申请状态为 `PENDING`
3. **管理员审核**: 管理员通过 `PUT /api/checkin/applications/{id}/audit` 审核
4. **分配床位**: 审核通过后，管理员通过 `POST /api/checkin/allocations` 分配床位
5. **办理退宿**: 学生毕业时，通过 `PUT /api/checkin/allocations/{id}/checkout` 办理退宿

### 床位调换流程
1. **提交调换申请**: 学生通过 `POST /api/checkin/swap-applications` 提交调换申请
2. **等待审核**: 申请状态为 `PENDING`
3. **管理员审核**: 管理员通过 `PUT /api/checkin/swap-applications/{id}/audit` 审核
4. **执行调换**: 审核通过后，系统更新学生的床位信息

## 业务逻辑规则

### 1. 申请限制规则
- 每个学生在申请待审核期间不能再次提交任何类型的申请
- 学生有已通过的入住申请时，不能再次申请入住，但可以申请调换宿舍
- 学生申请调换宿舍时，必须有在住的住宿记录
- 学生取消申请或被拒绝后可以再次申请

### 2. 数据存储规则
- 入住申请存储在 `checkin_application` 表
- 调换申请存储在 `swap_application` 表
- 住宿记录存储在 `accommodation_record` 表

### 3. 审核规则
- 只有状态为 `PENDING` 的申请才能被审核
- 审核后状态不能再次修改
- 审核信息（审核人、时间、备注）完整记录

## 注意事项
1. 所有API都需要通过API网关访问（端口8080）
2. 需要先启动Nacos服务（localhost:8848）
3. 需要创建checkin_db数据库并执行提供的SQL脚本
4. 建议使用Postman或类似的API测试工具进行测试
5. 所有时间字段使用ISO 8601格式

## 错误响应示例

### 1. 字段验证错误
当请求参数不符合验证规则时，返回400错误：
```json
{
  "code": 400,
  "message": "参数验证失败",
  "errors": [
    {
      "field": "studentId",
      "message": "学生ID不能为空"
    }
  ]
}
```

### 2. 空查询结果
当查询结果为空时，返回200成功但data为空数组或null：
```json
{
  "code": 200,
  "message": "查询成功，暂无数据",
  "data": []
}
```

### 3. 资源不存在
当查询不存在的资源时，返回404错误：
```json
{
  "code": 404,
  "message": "申请记录不存在"
}
```

### 4. 业务逻辑错误
当业务逻辑不允许操作时，返回400错误：
```json
{
  "code": 400,
  "message": "该学生已有在住记录，无法再次分配床位"
}
```

```json
{
  "code": 400,
  "message": "该床位已被占用"
}
```

```json
{
  "code": 400,
  "message": "申请状态不正确，无法审核"
}
```

```json
{
  "code": 400,
  "message": "学生没有在住记录，无法申请调换"
}
```

```json
{
  "code": 400,
  "message": "申请不存在或状态不正确"
}
```

```json
{
  "code": 400,
  "message": "学生无权限取消该申请"
}
```

### 5. 服务器内部错误
当服务器发生未预期的错误时，返回500错误：
```json
{
  "code": 500,
  "message": "服务器内部错误，请稍后重试"
}
```

## 测试示例

### 使用curl测试入住申请
```bash
# 提交入住申请
curl -X POST http://localhost:8083/api/checkin/applications \
  -H "Content-Type: application/json" \
  -d '{"studentId": 1001, "preferredBuildingType": "MALE", "preferredRoomType": "FOUR_PERSON", "reason": "新生入学需要住宿"}'

# 查询待审核申请
curl http://localhost:8083/api/checkin/applications/pending

# 审核申请
curl -X PUT http://localhost:8083/api/checkin/applications/1/audit \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED", "auditUserId": 2001, "auditRemark": "符合入住条件"}'

# 分配床位
curl -X POST http://localhost:8083/api/checkin/allocations \
  -H "Content-Type: application/json" \
  -d '{"studentId": 1001, "bedId": 5001, "checkinDate": "2025-12-28", "expectedCheckoutDate": "2026-06-30", "remark": "新生入学分配"}'
```

### 使用curl测试调换申请
```bash
# 提交调换申请
curl -X POST http://localhost:8083/api/checkin/swap-applications \
  -H "Content-Type: application/json" \
  -d '{"studentId": 1001, "currentBedId": 5001, "swapReason": "想换到更好的床位"}'

# 查询待审核调换申请
curl http://localhost:8083/api/checkin/swap-applications/pending

# 审核调换申请
curl -X PUT http://localhost:8083/api/checkin/swap-applications/1/audit \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED", "auditUserId": 2001, "auditRemark": "同意调换申请"}'
```

## 版本历史
- **v1.0.0** (2025-12-28): 初始版本，包含入住申请、调换申请、床位分配完整功能
- **v1.1.0** (2025-12-28): 分离调换申请到独立接口，统一审核接口使用请求体

## 联系与支持
如有问题或建议，请联系系统管理员或开发团队。

#!/bin/bash

# 保存当前目录
MAIN_DIR=$(pwd)

# 定义服务目录数组
SERVICES=("user-service" "dorm-service" "checkin-service" "api-gateway")

echo "=== 开始构建所有服务 ==="

# 循环进入每个服务目录并构建
for SERVICE in "${SERVICES[@]}"
do
    echo "正在构建 $SERVICE..."
    
    # 检查目录是否存在
    if [ ! -d "$SERVICE" ]; then
        echo "错误: 目录 $SERVICE 不存在"
        continue
    fi
    
    # 进入服务目录
    cd "$SERVICE" || { echo "无法进入 $SERVICE 目录"; exit 1; }
    
    # 运行Maven构建
    echo "在 $SERVICE 中运行: mvn clean package -DskipTests"
    mvn clean package -DskipTests
    
    # 检查构建是否成功
    if [ $? -ne 0 ]; then
        echo "错误: $SERVICE 构建失败"
        cd "$MAIN_DIR" || exit 1
        exit 1
    fi
    
    # 返回主目录
    cd "$MAIN_DIR" || exit 1
    echo "$SERVICE 构建完成"
    echo "----------------------------------------"
done

echo "=== 所有服务构建完成 ==="
echo ""
echo "=== 启动Docker Compose ==="

# 检查docker-compose.yml文件是否存在
if [ ! -f "docker-compose.yml" ]; then
    echo "错误: 未找到docker-compose.yml"
    exit 1
fi

# 运行docker-compose
echo "运行: docker-compose up -d --build"
docker-compose up -d --build

if [ $? -eq 0 ]; then
    echo "=== Docker Compose 启动成功 ==="
    echo ""
    echo "运行以下命令查看容器状态:"
    echo "docker-compose ps"
    echo ""
    echo "运行以下命令查看日志:"
    echo "docker-compose logs -f"
else
    echo "错误: Docker Compose 启动失败"
    exit 1
fi
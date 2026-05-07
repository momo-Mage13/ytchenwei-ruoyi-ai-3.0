#!/bin/bash

echo "========================================"
echo "  智慧教学模块 - 自动化测试脚本"
echo "========================================"
echo ""

cd "$(dirname "$0")/.." || exit 1

echo "[1/4] 清理编译缓存..."
mvn clean
if [ $? -ne 0 ]; then
    echo "❌ 清理失败"
    exit 1
fi
echo "✅ 清理完成"
echo ""

echo "[2/4] 编译项目..."
mvn compile -DskipTests
if [ $? -ne 0 ]; then
    echo "❌ 编译失败"
    exit 1
fi
echo "✅ 编译完成"
echo ""

echo "[3/4] 运行课程管理测试..."
mvn test -Dtest=EduCourseControllerTest -pl ruoyi-modules-api/ruoyi-system-api
if [ $? -ne 0 ]; then
    echo "⚠️  课程管理测试存在失败用例"
else
    echo "✅ 课程管理测试全部通过"
fi
echo ""

echo "[4/4] 运行学生管理测试..."
mvn test -Dtest=EduStudentControllerTest -pl ruoyi-modules-api/ruoyi-system-api
if [ $? -ne 0 ]; then
    echo "⚠️  学生管理测试存在失败用例"
else
    echo "✅ 学生管理测试全部通过"
fi
echo ""

echo "========================================"
echo "  测试完成！"
echo "========================================"
echo ""
echo "测试报告位置:"
echo "  ruoyi-modules-api/ruoyi-system-api/target/surefire-reports/"
echo ""

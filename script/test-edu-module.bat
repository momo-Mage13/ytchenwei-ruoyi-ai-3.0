@echo off
chcp 65001 >nul
echo ========================================
echo   智慧教学模块 - 自动化测试脚本
echo ========================================
echo.

cd /d "%~dp0.."

echo [1/4] 清理编译缓存...
call mvn clean
if errorlevel 1 (
    echo ❌ 清理失败
    pause
    exit /b 1
)
echo ✅ 清理完成
echo.

echo [2/4] 编译项目...
call mvn compile -DskipTests
if errorlevel 1 (
    echo ❌ 编译失败
    pause
    exit /b 1
)
echo ✅ 编译完成
echo.

echo [3/4] 运行课程管理测试...
call mvn test -Dtest=EduCourseControllerTest -pl ruoyi-modules-api/ruoyi-system-api
if errorlevel 1 (
    echo ⚠️  课程管理测试存在失败用例
) else (
    echo ✅ 课程管理测试全部通过
)
echo.

echo [4/4] 运行学生管理测试...
call mvn test -Dtest=EduStudentControllerTest -pl ruoyi-modules-api/ruoyi-system-api
if errorlevel 1 (
    echo ⚠️  学生管理测试存在失败用例
) else (
    echo ✅ 学生管理测试全部通过
)
echo.

echo ========================================
echo   测试完成！
echo ========================================
echo.
echo 测试报告位置:
echo   ruoyi-modules-api\ruoyi-system-api\target\surefire-reports\
echo.
echo 按任意键退出...
pause >nul

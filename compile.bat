@echo off
chcp 65001 >nul
echo =========================================
echo   物流网络统筹游戏 - 编译脚本
echo =========================================
echo.

if not exist "out" mkdir out
if not exist "out\production" mkdir "out\production"

echo [1/3] 正在编译源码...
echo.

set SOURCE_DIR=src\main\java
set OUT_DIR=out\production

set JAVA_FILES=
for /r "%SOURCE_DIR%" %%f in (*.java) do (
    call set JAVA_FILES=%%JAVA_FILES%% "%%f"
)

javac -encoding UTF-8 -d "%OUT_DIR%" %JAVA_FILES%

if %errorlevel% neq 0 (
    echo.
    echo [错误] 编译失败！请检查源代码。
    pause
    exit /b 1
)

echo.
echo [2/3] 编译成功！
echo.
echo [3/3] 正在启动游戏...
echo.

java -cp "%OUT_DIR%" com.logistics.Main

if %errorlevel% neq 0 (
    echo.
    echo [提示] 运行命令: java -cp "%OUT_DIR%" com.logistics.Main
)

pause

@echo off
chcp 65001 >nul

echo Building with NDK Clang directly...

REM 设置NDK路径
set "NDK_ROOT=C:\NDK\android-ndk-r25c-windows\android-ndk-r25c"

REM 检查NDK是否存在
if not exist "%NDK_ROOT%" (
    echo Error: NDK not found at: %NDK_ROOT%
    echo Please update NDK_ROOT in this script
    pause
    exit /b 1
)

REM 设置编译工具路径
set "TOOLCHAIN=%NDK_ROOT%\toolchains\llvm\prebuilt\windows-x86_64"
set "SYSROOT=%TOOLCHAIN%\sysroot"

REM API 等级（和 minSdk 接近即可）
set "API_LEVEL=24"

REM 公共源码与输出基准目录
set "SRC_DIR=%~dp0app\src\main\cpp"
set "BUILD_BASE=%~dp0build_native"
set "OUTPUT_BASE=%~dp0app\src\main\jniLibs"

REM 编译与链接选项
set "CFLAGS=-fPIC -shared -std=c++17 -O2 -Wall -Wextra"
set "INCLUDES=-I%SRC_DIR%\inc -I%SRC_DIR%\inc\utils"
set "LDFLAGS=-llog"

REM 源文件列表
set "SOURCES=%SRC_DIR%\src\EnvCheck.cpp %SRC_DIR%\src\EnvDetector.cpp %SRC_DIR%\src\NativeDetector.cpp %SRC_DIR%\src\utils\DetectorUtils.cpp %SRC_DIR%\src\utils\Base64Utils.cpp %SRC_DIR%\src\utils\StringUtils.cpp %SRC_DIR%\src\utils\FileUtils.cpp %SRC_DIR%\src\utils\CommandUtils.cpp %SRC_DIR%\src\utils\SyscallUtils.cpp %SRC_DIR%\src\utils\MiscUtil.cpp"

echo NDK: %NDK_ROOT%
echo Toolchain: %TOOLCHAIN%
echo Sources: %SRC_DIR%
echo.

REM -------- arm64-v8a --------
set "ABI=arm64-v8a"
set "LAST_ABI=%ABI%"
set "CC_TRIPLE=aarch64-linux-android"
set "LIB_TRIPLE=aarch64-linux-android"
set "BUILD_DIR=%BUILD_BASE%\%ABI%"
set "OUTPUT_DIR=%OUTPUT_BASE%\%ABI%"
set "CC=%TOOLCHAIN%\bin\%CC_TRIPLE%%API_LEVEL%-clang++.cmd"
set "LIBCXX_SRC=%SYSROOT%\usr\lib\%LIB_TRIPLE%\%API_LEVEL%\libc++_shared.so"

echo.
echo [ABI=%ABI%] Compiler: %CC%
echo [ABI=%ABI%] BuildDir: %BUILD_DIR%
echo [ABI=%ABI%] OutputDir: %OUTPUT_DIR%
IF exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
IF not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"
cd /d "%BUILD_DIR%"
echo [ABI=%ABI%] Compiling...
CALL "%CC%" %CFLAGS% %INCLUDES% %SOURCES% -o libenvcheck.so %LDFLAGS%
IF errorlevel 1 (
    set "FAIL_STAGE=compile"
    GOTO :end_fail
)
copy /y "libenvcheck.so" "%OUTPUT_DIR%\libenvcheck.so" >nul
IF not exist "%OUTPUT_DIR%\libenvcheck.so" (
    set "FAIL_STAGE=copy"
    GOTO :end_fail
)
IF exist "%LIBCXX_SRC%" copy /y "%LIBCXX_SRC%" "%OUTPUT_DIR%\libc++_shared.so" >nul
cd /d "%~dp0"
echo [ABI=%ABI%] Done.

REM -------- armeabi-v7a --------
set "ABI=armeabi-v7a"
set "LAST_ABI=%ABI%"
set "CC_TRIPLE=armv7a-linux-androideabi"
set "LIB_TRIPLE=arm-linux-androideabi"
set "BUILD_DIR=%BUILD_BASE%\%ABI%"
set "OUTPUT_DIR=%OUTPUT_BASE%\%ABI%"
set "CC=%TOOLCHAIN%\bin\%CC_TRIPLE%%API_LEVEL%-clang++.cmd"
set "LIBCXX_SRC=%SYSROOT%\usr\lib\%LIB_TRIPLE%\%API_LEVEL%\libc++_shared.so"

echo.
echo [ABI=%ABI%] Compiler: %CC%
echo [ABI=%ABI%] BuildDir: %BUILD_DIR%
echo [ABI=%ABI%] OutputDir: %OUTPUT_DIR%
IF exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
IF not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"
cd /d "%BUILD_DIR%"
echo [ABI=%ABI%] Compiling...
CALL "%CC%" %CFLAGS% %INCLUDES% %SOURCES% -o libenvcheck.so %LDFLAGS%
IF errorlevel 1 (
    set "FAIL_STAGE=compile"
    GOTO :end_fail
)
copy /y "libenvcheck.so" "%OUTPUT_DIR%\libenvcheck.so" >nul
IF not exist "%OUTPUT_DIR%\libenvcheck.so" (
    set "FAIL_STAGE=copy"
    GOTO :end_fail
)
IF exist "%LIBCXX_SRC%" copy /y "%LIBCXX_SRC%" "%OUTPUT_DIR%\libc++_shared.so" >nul
cd /d "%~dp0"
echo [ABI=%ABI%] Done.

REM -------- x86 --------
set "ABI=x86"
set "LAST_ABI=%ABI%"
set "CC_TRIPLE=i686-linux-android"
set "LIB_TRIPLE=i686-linux-android"
set "BUILD_DIR=%BUILD_BASE%\%ABI%"
set "OUTPUT_DIR=%OUTPUT_BASE%\%ABI%"
set "CC=%TOOLCHAIN%\bin\%CC_TRIPLE%%API_LEVEL%-clang++.cmd"
set "LIBCXX_SRC=%SYSROOT%\usr\lib\%LIB_TRIPLE%\%API_LEVEL%\libc++_shared.so"

echo.
echo [ABI=%ABI%] Compiler: %CC%
echo [ABI=%ABI%] BuildDir: %BUILD_DIR%
echo [ABI=%ABI%] OutputDir: %OUTPUT_DIR%
IF exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
IF not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"
cd /d "%BUILD_DIR%"
echo [ABI=%ABI%] Compiling...
CALL "%CC%" %CFLAGS% %INCLUDES% %SOURCES% -o libenvcheck.so %LDFLAGS%
IF errorlevel 1 (
    set "FAIL_STAGE=compile"
    GOTO :end_fail
)
copy /y "libenvcheck.so" "%OUTPUT_DIR%\libenvcheck.so" >nul
IF not exist "%OUTPUT_DIR%\libenvcheck.so" (
    set "FAIL_STAGE=copy"
    GOTO :end_fail
)
IF exist "%LIBCXX_SRC%" copy /y "%LIBCXX_SRC%" "%OUTPUT_DIR%\libc++_shared.so" >nul
cd /d "%~dp0"
echo [ABI=%ABI%] Done.

REM -------- x86_64 --------
set "ABI=x86_64"
set "LAST_ABI=%ABI%"
set "CC_TRIPLE=x86_64-linux-android"
set "LIB_TRIPLE=x86_64-linux-android"
set "BUILD_DIR=%BUILD_BASE%\%ABI%"
set "OUTPUT_DIR=%OUTPUT_BASE%\%ABI%"
set "CC=%TOOLCHAIN%\bin\%CC_TRIPLE%%API_LEVEL%-clang++.cmd"
set "LIBCXX_SRC=%SYSROOT%\usr\lib\%LIB_TRIPLE%\%API_LEVEL%\libc++_shared.so"

echo.
echo [ABI=%ABI%] Compiler: %CC%
echo [ABI=%ABI%] BuildDir: %BUILD_DIR%
echo [ABI=%ABI%] OutputDir: %OUTPUT_DIR%
IF exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
IF not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"
cd /d "%BUILD_DIR%"
echo [ABI=%ABI%] Compiling...
CALL "%CC%" %CFLAGS% %INCLUDES% %SOURCES% -o libenvcheck.so %LDFLAGS%
IF errorlevel 1 (
    set "FAIL_STAGE=compile"
    GOTO :end_fail
)
copy /y "libenvcheck.so" "%OUTPUT_DIR%\libenvcheck.so" >nul
IF not exist "%OUTPUT_DIR%\libenvcheck.so" (
    set "FAIL_STAGE=copy"
    GOTO :end_fail
)
IF exist "%LIBCXX_SRC%" copy /y "%LIBCXX_SRC%" "%OUTPUT_DIR%\libc++_shared.so" >nul
cd /d "%~dp0"
echo [ABI=%ABI%] Done.

echo.
echo All ABIs built successfully!
GOTO :end_ok

:end_fail
echo.
echo Build completed with errors.
echo Failed at ABI=%LAST_ABI% stage=%FAIL_STAGE% errorlevel=%errorlevel%
pause
exit /b 1

:end_ok
echo.
echo Build completed!
pause
exit /b 0
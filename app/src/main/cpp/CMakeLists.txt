cmake_minimum_required(VERSION 3.22.1)

# 项目名称
project("envcheck")

# 头文件目录
include_directories(
    inc/
    inc/utils/
)


set(SOURCE_FILES
    src/EnvCheck.cpp
    src/EnvDetector.cpp
    src/NativeDetector.cpp
    src/utils/DetectorUtils.cpp
    src/utils/Base64Utils.cpp
    src/utils/StringUtils.cpp
    src/utils/FileUtils.cpp
    src/utils/CommandUtils.cpp
    src/utils/SyscallUtils.cpp
    src/utils/MiscUtil.cpp
    
)

# 创建动态库
add_library(envcheck SHARED ${SOURCE_FILES})

# 查找系统库
find_library(log-lib log)

# 链接库
target_link_libraries(envcheck ${log-lib})

# 编译选项
target_compile_options(envcheck PRIVATE 
    -Wall 
    -Wextra 
    -O2
)

# C++标准
set_property(TARGET envcheck PROPERTY CXX_STANDARD 17)
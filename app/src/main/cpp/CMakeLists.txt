cmake_minimum_required(VERSION 3.22.1)
project("ffmod" CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(ffmod SHARED native.cpp)

# process_vm_readv / process_vm_writev precisam de _GNU_SOURCE na bionic
target_compile_definitions(ffmod PRIVATE _GNU_SOURCE)

target_compile_options(ffmod PRIVATE
    -O2
    -fvisibility=hidden
    -Wall
    -Wextra
)

find_library(log-lib log)
target_link_libraries(ffmod PRIVATE ${log-lib})

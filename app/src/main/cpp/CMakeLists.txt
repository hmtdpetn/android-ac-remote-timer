cmake_minimum_required(VERSION 3.22.1)
project(smart_remote_ir)

set(UPSTREAM "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/IRremoteESP8266")
file(GLOB IR_PROTOCOL_SOURCES "${UPSTREAM}/src/ir_*.cpp")

add_library(smart_remote_ir SHARED
    native_protocol_bridge.cpp
    "${UPSTREAM}/src/IRac.cpp"
    "${UPSTREAM}/src/IRrecv.cpp"
    "${UPSTREAM}/src/IRsend.cpp"
    "${UPSTREAM}/src/IRtext.cpp"
    "${UPSTREAM}/src/IRtimer.cpp"
    "${UPSTREAM}/src/IRutils.cpp"
    ${IR_PROTOCOL_SOURCES})

target_include_directories(smart_remote_ir PRIVATE
    "${UPSTREAM}/src"
    "${UPSTREAM}/test")

target_compile_definitions(smart_remote_ir PRIVATE
    UNIT_TEST
    SWIGLIB
    _IR_LOCALE_=en-AU)

target_compile_features(smart_remote_ir PRIVATE cxx_std_11)
target_compile_options(smart_remote_ir PRIVATE -fexceptions -frtti -Wno-unused-parameter)
target_link_libraries(smart_remote_ir log)

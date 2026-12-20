# SPDX-License-Identifier: GPL-3.0-only
cmake_minimum_required(VERSION 3.25)
project(HarvestMoonAWL LANGUAGES C CXX)
include(CTest)
find_package(Python3 REQUIRED COMPONENTS Interpreter)

# Keep the public build/kami-gc entry point and the optional disc cross-check.
# The platform libraries, executable sources and contract tests belong to Kami.
if(NOT KAMI_HOST_DIR)
  set(HM_WORK "$ENV{HM_WORK}")
  if(NOT HM_WORK)
    set(HM_WORK "${CMAKE_CURRENT_SOURCE_DIR}/../work")
  endif()
  set_property(DIRECTORY APPEND PROPERTY CMAKE_CONFIGURE_DEPENDS scripts/kami.py)
  execute_process(COMMAND "${Python3_EXECUTABLE}" -IB "${CMAKE_CURRENT_SOURCE_DIR}/scripts/kami.py" --work "${HM_WORK}"
                  OUTPUT_VARIABLE KAMI_HOST_DIR OUTPUT_STRIP_TRAILING_WHITESPACE COMMAND_ERROR_IS_FATAL ANY)
endif()
add_subdirectory("${KAMI_HOST_DIR}" kami)
set_target_properties(kami-gc PROPERTIES RUNTIME_OUTPUT_DIRECTORY "${CMAKE_CURRENT_BINARY_DIR}")

add_executable(disc_listing EXCLUDE_FROM_ALL tests/disc_listing.cpp)
target_link_libraries(disc_listing PRIVATE kami_disc)
target_compile_features(disc_listing PRIVATE cxx_std_17)

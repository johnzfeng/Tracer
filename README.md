# RK3572S RKNN3 1.1.0 APK test

Android APK wrapper for Rockchip's official RKNN3 model test demo, pinned to RKNN3 SDK commit `af2989a` (release **RKNN3 SDK V1.1.0**).

- Target: RK3572 / RK3572S
- ABI: arm64-v8a
- Android minimum: API 24 (tested target device is Android 8.1 / API 27)
- Runs the official `rknn3_model_test` binary with 100 inference loops and random input.
- Packages RK3572-specific `librknn3_api.so` and `librknn3_api_native.so`.

## Build

Push to GitHub. GitHub Actions builds the APK and publishes it as the `rk3572-rknn3-apk` artifact.

## Important: model files

The APK asks you to select a matching RKNN3 model pair: `.rknn` and `.weight`. Use a model converted for **RK3572** with the **RKNN3 SDK V1.1.0**. The app runs 100 iterations with random input (no camera input or preprocessing).

The official CLI prints average input-sync, model-run, output-sync, and total time. A successful exit means the runtime accepted the model and completed inference; it is not by itself a proof that the NPU hardware was used rather than a fallback. The app preserves the complete native log for inspection.

Official source: https://github.com/airockchip/rknn3-toolkit
Official test demo: https://github.com/airockchip/rknn3-toolkit/tree/af2989a/rknn3-runtime/examples/rknn3_model_test_demo

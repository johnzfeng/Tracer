from rknn.api import RKNN

ONNX_MODEL = "resnet50v2.onnx"
RKNN_MODEL = "resnet50v2.rknn"

rknn = RKNN(verbose=True)
rknn.config(
    mean_values=[123.675, 116.28, 103.53],
    std_values=[58.82, 58.82, 58.82],
    target_platform="rk3572",
    input_attrs={"data": {"dtype": "uint8", "layout": "NHWC"}},
    quantized_dtype="w8a8",
    quantized_algorithm="normal",
    quantized_method="channel",
)
ret = rknn.load_onnx(model=ONNX_MODEL)
if ret != 0:
    raise RuntimeError(f"load_onnx failed: {ret}")
ret = rknn.build(do_quantization=True, dataset="./dataset.txt")
if ret != 0:
    raise RuntimeError(f"build failed: {ret}")
ret = rknn.export_rknn(RKNN_MODEL)
if ret != 0:
    raise RuntimeError(f"export_rknn failed: {ret}")
rknn.release()
print("SUCCESS: resnet50v2.rknn and resnet50v2.weight exported for rk3572")

import os
import sys
import torch
import numpy as np
import onnx
import onnxruntime as ort
from huggingface_hub import snapshot_download

print("Downloading KemeTone source files...")
repo = snapshot_download("Rabe3/kemetone")
sys.path.insert(0, repo)

from kokoro import KModel
from kokoro.model import KModelForONNX
from kemetone import EgyptianG2P

print("Loading Egyptian phonemizer...")
text = "النَّهَارْدَه الْجَوّ حِلْو أَوِي"
phonemes = EgyptianG2P()(text)

print("Loading model weights...")
model = KModel(
    repo_id="Rabe3/kemetone",
    config=os.path.join(repo, "config.json"),
    model=os.path.join(repo, "kemetone.pth"),
    disable_complex=True
).eval()

voice = torch.load(
    os.path.join(repo, "voices/kemetone.pt"),
    map_location="cpu",
    weights_only=True
)
ref_s = voice[len(phonemes) - 1]
if ref_s.ndim == 1:
    ref_s = ref_s.unsqueeze(0)

ids = [model.vocab[p] for p in phonemes if p in model.vocab]
if not ids:
    raise RuntimeError("No valid phoneme tokens were produced")

input_ids = torch.LongTensor([[0, *ids, 0]])
speed = torch.tensor([1.0], dtype=torch.float32)

print("Testing PyTorch inference...")
with torch.inference_mode():
    expected, _ = model.forward_with_tokens(input_ids, ref_s, speed)

print("Exporting ONNX...")
onnx_model = KModelForONNX(model).eval()
os.makedirs("artifacts", exist_ok=True)
output = "artifacts/kemetone.onnx"

torch.onnx.export(
    onnx_model,
    (input_ids, ref_s, speed),
    output,
    export_params=True,
    input_names=["input_ids", "ref_s", "speed"],
    output_names=["waveform", "duration"],
    opset_version=17,
    dynamic_axes={
        "input_ids": {1: "input_length"},
        "waveform": {0: "audio_samples"}
    },
    do_constant_folding=True,
    dynamo=False
)

print("Checking ONNX structure...")
onnx.checker.check_model(onnx.load(output))

print("Testing ONNX Runtime...")
session = ort.InferenceSession(
    output,
    providers=["CPUExecutionProvider"]
)
actual, duration = session.run(
    None,
    {
        "input_ids": input_ids.numpy(),
        "ref_s": ref_s.numpy(),
        "speed": speed.numpy()
    }
)

if not np.isfinite(actual).all() or actual.size == 0:
    raise RuntimeError("ONNX produced invalid audio")

print("SUCCESS: KemeTone ONNX export and inference passed")
print("Audio samples:", actual.size)
print("ONNX size:", os.path.getsize(output))

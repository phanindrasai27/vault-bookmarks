#!/usr/bin/env python3
"""Export csarron/mobilebert-uncased-squad-v1 to ONNX and quantise to int8.

This is the procedure that produced the reader used for the MobileBERT SQuAD 1 row:
int8 file sha256 d6e5e68e3a42e8d43d93319a7de4f2c729dbb0e94b4dd0b5e710f87ec91311b3, 26,533,878 bytes.
Re-running it reproduces the same reader; byte-identical output is not guaranteed across torch and
onnxruntime versions, so the recorded sha is of the file the numbers came from, not a promise about a
future export.

    python3 export_mobilebert_squad1.py <out dir>

Needs transformers, torch (CPU is enough) and onnxruntime.
"""
import os
import sys

import torch
from onnxruntime.quantization import QuantType, quantize_dynamic
from transformers import AutoModelForQuestionAnswering, AutoTokenizer

SRC = "csarron/mobilebert-uncased-squad-v1"
REV = "a55778db96b874cd5b2629199000cc8c52b5738a"
MAXLEN = 384


class QA(torch.nn.Module):
    """Wraps the QA model so the export has plain tensor inputs and three outputs."""

    def __init__(self, model):
        super().__init__()
        self.model = model

    def forward(self, input_ids, attention_mask, token_type_ids):
        out = self.model(input_ids=input_ids, attention_mask=attention_mask,
                         token_type_ids=token_type_ids)
        return out.start_logits, out.end_logits


def main():
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    tok = AutoTokenizer.from_pretrained(SRC, revision=REV)
    model = AutoModelForQuestionAnswering.from_pretrained(SRC, revision=REV).eval()
    tok.save_pretrained(out)

    ids = torch.ones((1, MAXLEN), dtype=torch.long)
    mask = torch.ones((1, MAXLEN), dtype=torch.long)
    types = torch.zeros((1, MAXLEN), dtype=torch.long)
    fp32 = os.path.join(out, "model.onnx")
    torch.onnx.export(QA(model), (ids, mask, types), fp32,
                      input_names=["input_ids", "attention_mask", "token_type_ids"],
                      output_names=["start_logits", "end_logits"],
                      dynamic_axes={"input_ids": {0: "batch", 1: "seq"},
                                    "attention_mask": {0: "batch", 1: "seq"},
                                    "token_type_ids": {0: "batch", 1: "seq"},
                                    "start_logits": {0: "batch", 1: "seq"},
                                    "end_logits": {0: "batch", 1: "seq"}},
                      opset_version=14, do_constant_folding=True)
    quantize_dynamic(fp32, os.path.join(out, "model_int8.onnx"), weight_type=QuantType.QInt8)
    print("wrote", fp32, "and model_int8.onnx in", out)


if __name__ == "__main__":
    main()

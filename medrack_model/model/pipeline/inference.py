import torch
from transformers import AutoTokenizer, AutoModelForSequenceClassification

MODEL_PATH = r"D:\Final Year Project\model\models\biobert-finetuned-alzheimers"

LABELS = ["CN", "MCI", "AD"]  

print(" Loading BioBERT model...")

tokenizer = AutoTokenizer.from_pretrained(MODEL_PATH)
model = AutoModelForSequenceClassification.from_pretrained(MODEL_PATH)

device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
model.to(device)
model.eval()

print(f" Model loaded on: {device}")



def run_inference(text: str) -> dict:
    """Runs BioBERT inference on a text input and returns prediction + confidence."""

    if not isinstance(text, str) or len(text.strip()) == 0:
        raise ValueError("Error: Input text must be a non-empty string.")

    inputs = tokenizer(text, return_tensors="pt", truncation=True, padding=True)
    inputs = {k: v.to(device) for k, v in inputs.items()}

    with torch.no_grad():
        outputs = model(**inputs)
        probs = torch.softmax(outputs.logits, dim=1)[0]

    confidence, idx = torch.max(probs, dim=0)

    result = {
        "prediction": LABELS[idx.item()],
        "confidence": round(float(confidence.item()), 4)
    }

    return result


if __name__ == "__main__":
    sample = "MRI shows severe hippocampal atrophy and functional decline."
    out = run_inference(sample)
    print("\n TEST OUTPUT:")
    print(out)

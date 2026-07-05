import torch
from transformers import AutoTokenizer, AutoModelForSequenceClassification


MODEL_PATH = r"D:\Final Year Project\model\models\biobert-finetuned-alzheimers"


print(" Loading BioBERT explainability model (with attentions)...")

tokenizer = AutoTokenizer.from_pretrained(MODEL_PATH)
model = AutoModelForSequenceClassification.from_pretrained(MODEL_PATH, output_attentions=True)

device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
model.to(device)
model.eval()

print(f" Explainability enabled on: {device}")



def clean_token(token: str) -> str:
    """Remove formatting artifacts from WordPiece tokens."""
    return token.replace("##", "").strip().lower()



def get_top_contributing_tokens(text: str, top_n: int = 5):
    """
    Returns the top N most influential tokens from the last attention layer.
    """
    if not isinstance(text, str) or not text.strip():
        raise ValueError(" Input text must be a non-empty string.")

    inputs = tokenizer(text, return_tensors="pt", truncation=True, padding=True)
    inputs = {k: v.to(device) for k, v in inputs.items()}

    with torch.no_grad():
        outputs = model(**inputs)

        
        attn_matrix = outputs.attentions[-1].mean(dim=1)[0]  # shape: [seq_len, seq_len]

       
        cls_attention = attn_matrix[0].tolist()

    tokens = tokenizer.convert_ids_to_tokens(inputs["input_ids"][0])

    
    scored = list(zip(tokens, cls_attention))

    ranked = sorted(scored, key=lambda x: x[1], reverse=True)

    filtered = [
        clean_token(tok) for tok, score in ranked
        if tok not in ["[CLS]", "[SEP]"] and clean_token(tok) != ""
    ]

  
    seen = set()
    unique_cleaned = []
    for t in filtered:
        if t not in seen:
            seen.add(t)
            unique_cleaned.append(t)

    return unique_cleaned[:top_n]


if __name__ == "__main__":
    sample = "ADAS13 extremely high. Severe decline in function and memory loss observed. MRI shows hippocampal atrophy."
    print("\n Testing explainability...")
    print(get_top_contributing_tokens(sample, top_n=8))

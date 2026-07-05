import os
import json
import datetime

BASE_PATH = r"D:\Final Year Project\model"   


def get_report_path(rid: str) -> str:
    """Returns path to the original clinical summary file."""
    return os.path.join(BASE_PATH, "model_inputs", "reports", rid, "summary.txt")


def get_output_dir(rid: str) -> str:
    """Returns or creates the folder where processed AI outputs will be stored."""
    out_dir = os.path.join(BASE_PATH, "outputs", "final", rid)
    os.makedirs(out_dir, exist_ok=True)
    return out_dir



def load_report_text(rid: str) -> str:
    """Loads original clinical summary for the given RID."""
    path = get_report_path(rid)
    if not os.path.exists(path):
        raise FileNotFoundError(f"❌ Report not found for RID {rid} at: {path}")

    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def save_json(rid: str, filename: str, data: dict):
    """Saves structured JSON output (prediction, explainability, metadata)."""
    out_dir = get_output_dir(rid)
    filepath = os.path.join(out_dir, filename)

    with open(filepath, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=4)

    return filepath


def save_text(rid: str, filename: str, content: str):
    """Saves generated human-readable report (patient summary / clinician view)."""
    out_dir = get_output_dir(rid)
    filepath = os.path.join(out_dir, filename)

    with open(filepath, "w", encoding="utf-8") as f:
        f.write(content)

    return filepath



def generate_metadata(rid: str, prediction: dict, contributing_tokens: list):
    """
    Generates metadata entry for DB or blockchain traceability.
    This is stored in output and later synced to DB/IPFS.
    """
    return {
        "rid": rid,
        "prediction": prediction["prediction"],
        "confidence": prediction["confidence"],
        "explanation_tokens": contributing_tokens,
        "timestamp": datetime.datetime.now().isoformat(),
        "status": "processed"
    }



if __name__ == "__main__":
    test_id = "1001"

    try:
        print("\n🧪 Loading report text...")
        text = load_report_text(test_id)
        print("✔ Loaded text snippet:", text[:100], "...")

        print("\n🧪 Saving sample output...")
        sample_json = {"test": True}
        save_json(test_id, "sample.json", sample_json)
        save_text(test_id, "sample.txt", "Hello world.")

        print("✔ File operations completed.")

    except Exception as e:
        print("❌ Error:", e)

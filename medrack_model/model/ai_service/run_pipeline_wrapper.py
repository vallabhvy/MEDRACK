import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.append(str(ROOT))

from pipeline.run_pipeline import run_pipeline


def run_pipeline_wrapper(rid: str):
    try:
        result = run_pipeline(rid)
        return {
            "status": "success",
            "rid": rid,
            "prediction": result["prediction"],
            "explainability_terms": result["explainability_terms"]
        }
    except Exception as e:
        return {
            "status": "error",
            "error": str(e)
        }


if __name__ == "__main__":
    rid = input("Enter RID for standalone pipeline run: ").strip()
    print(run_pipeline_wrapper(rid))

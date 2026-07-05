from pipeline.utils import load_report_text, save_json, save_text, generate_metadata
from pipeline.inference import run_inference
from pipeline.explainability import get_top_contributing_tokens
from pipeline.report_builder import generate_report
from pipeline.db import SessionLocal, PatientResult


def save_to_db(rid, raw_report, prediction, confidence, explanation_tokens, patient_report):
    """Save pipeline inference results into PostgreSQL."""
    session = SessionLocal()
    try:
        entry = PatientResult(
            rid=rid,
            raw_report=raw_report,
            prediction=prediction,
            confidence=confidence,
            explanation_tokens=explanation_tokens,
            patient_report=patient_report,
            status="SUCCESS"
        )
        session.add(entry)
        session.commit()
        print(f"✔ Saved to DB (RID: {rid})")

    except Exception as error:
        print(f" Database Save Error: {error}")
        session.rollback()

    finally:
        session.close()


def run_pipeline(rid: str):
    print("\n =====================================")
    print(f"  Running Processing Pipeline for RID: {rid}")
    print(" =====================================\n")

    
    text = load_report_text(rid)
    print(" Report loaded.")

    
    prediction = run_inference(text)
    print(f" Prediction: {prediction['prediction']} ({prediction['confidence']*100:.2f}% confidence)")

    
    factors = get_top_contributing_tokens(text, top_n=6)
    print(f" Explainability Factors: {factors}")

    
    final_report = generate_report(rid, prediction, factors)
    print(" Patient-friendly report generated.")

    
    from pathlib import Path
    OUTPUT_DIR = Path(fr"D:\Final Year Project\model\outputs\xai\{rid}")
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    save_json(rid, "prediction.json", prediction)
    save_json(rid, "factors.json", {"top_terms": factors})
    save_text(rid, "patient_report.txt", final_report)

    metadata = generate_metadata(rid, prediction, factors)
    save_json(rid, "metadata.json", metadata)

    print("\n Files saved locally.")

    
    save_to_db(
        rid=rid,
        raw_report=text,
        prediction=prediction["prediction"],
        confidence=prediction["confidence"],
        explanation_tokens=factors,
        patient_report=final_report
    )

    print("\nPipeline Completed Successfully!")
    print(f" Output stored: {OUTPUT_DIR}")

    return {
        "rid": rid,
        "prediction": prediction,
        "explainability_terms": factors,
        "patient_report": final_report,
        "status": "SUCCESS"
    }


if __name__ == "__main__":
    print("\n Pipeline Interactive Mode")
    rid = input(" Enter RID to process: ").strip()
    result = run_pipeline(rid)
    print("\n Result Summary:", result)

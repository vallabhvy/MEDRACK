from fastapi import FastAPI, UploadFile, File
from fastapi.middleware.cors import CORSMiddleware  
from pydantic import BaseModel
from pathlib import Path
import os
import sys
import uvicorn


sys.path.append(os.path.dirname(os.path.abspath(__file__)) + "/..")

CURRENT_DIR = Path(__file__).resolve().parent   # → /model/ai_service
ROOT_DIR = CURRENT_DIR.parent                   # → /model
PIPELINE_DIR = ROOT_DIR / "pipeline"            # → /model/pipeline

sys.path.append(str(ROOT_DIR))
sys.path.append(str(PIPELINE_DIR))


from pipeline.run_pipeline import run_pipeline
from pipeline.inference import run_inference
from pipeline.explainability import get_top_contributing_tokens


app = FastAPI(title="MedRack AI Service", version="1.0")


app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  
    allow_credentials=True,
    allow_methods=["*"],  
    allow_headers=["*"],  
)



@app.get("/health")
def health_check():
    return {"status": "OK", "message": "AI service is running"}


class PipelineRequest(BaseModel):
    rid: str


@app.post("/run")
def process_by_rid(payload: PipelineRequest):
    """
    Run the complete pipeline using an RID.
    Works only if report exists in model_inputs/reports/<rid>.txt
    """
    result = run_pipeline(payload.rid)
    return {"status": "success", "result": result}


class DirectTextRequest(BaseModel):
    text: str


@app.post("/run-direct-text")
def process_text(data: DirectTextRequest):
    """
    Send raw text directly → get prediction + explainability.
    """
    pred = run_inference(data.text)
    expl = get_top_contributing_tokens(data.text)
    return {"prediction": pred, "explainability": expl}


@app.post("/upload-pdf")
async def upload_pdf(file: UploadFile = File(...)):
    """
    Step 1 of PDF→JSON→Pipeline.
    This endpoint will be expanded to:
        - save PDF
        - extract JSON
        - save JSON to PostgreSQL
        - call run_pipeline()
    """
    return {"status": "received", "filename": file.filename}


if __name__ == "__main__":
    # Ensure this string matches your folder structure when running
    uvicorn.run("ai_service.api:app", host="0.0.0.0", port=8000, reload=True)
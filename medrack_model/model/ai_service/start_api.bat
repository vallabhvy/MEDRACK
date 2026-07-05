@echo off
echo Activating AI virtual environment...
call ..\biobert_env\Scripts\activate

echo Starting AI service on port 8000...
uvicorn api:app --reload --host 0.0.0.0 --port 8000

pause

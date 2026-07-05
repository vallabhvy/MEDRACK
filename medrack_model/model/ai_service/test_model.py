import requests

# 1. The URL for the FULL pipeline (Disk -> Model -> DB)
url = "http://localhost:8000/run"


TEST_RID = "19"   

payload = {
    "rid": TEST_RID
}

print(f"📡 Triggering Full Pipeline for RID: {TEST_RID}...")

try:
    response = requests.post(url, json=payload)
    
    if response.status_code == 200:
        print("\n SUCCESS! Pipeline Finished.")
        data = response.json()
        
        # Display the results
        result = data.get("result", {})
        print(f" Prediction: {result.get('prediction')}")
        print(f" Explanation: {result.get('explainability_terms')}")
        print(" Database: The pipeline should have saved this to Postgres.")
    else:
        print(f" Error {response.status_code}: {response.text}")

except Exception as e:
    print(f" Connection Failed: {e}")
    print("Ensure 'api.py' is running and the RID exists in your folder.")
import requests

def test_health():
    res = requests.get("http://localhost:8000/health")
    print(res.json())

def test_pipeline(rid):
    res = requests.post("http://localhost:8000/run", json={"rid": rid})
    print(res.json())

if __name__ == "__main__":
    test_health()
    test_pipeline("1001")

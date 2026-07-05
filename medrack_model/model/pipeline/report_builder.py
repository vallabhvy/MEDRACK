import json
from pathlib import Path


BASE_PATH = Path(r"D:\Final Year Project\model\outputs\xai")


MAPPING = {
    "atrophy": "possible changes in brain structure",
    "hippocampal": "subtle changes in areas responsible for memory",
    "adas13": "patterns in memory and thinking assessments",
    "cdrsb": "signals related to cognitive scoring or function tracking",
    "decline": "patterns that may relate to memory or daily thinking",
    "cognitive": "features associated with thinking or concentration",
    "severe": "features seen in more advanced symptoms",
    "moderate": "signs that may relate to noticeable cognitive change",
    "mild": "signals associated with early changes in cognition",
    "progression": "patterns that may increase over time",
    "ventricular": "slight increases in space around brain tissue",
    "stable": "patterns that appear steady or slow-changing so far"
}


def generate_report(rid: str, prediction: dict, tokens: list) -> str:
    """
    Converts prediction + explainability factors into a patient-friendly narrative.
    """

    rid_path = BASE_PATH / str(rid)

    
    label = prediction.get("prediction", "Unknown")
    confidence = prediction.get("confidence", 0)

    
    factors_file = rid_path / "factors.json"
    if factors_file.exists():
        with open(factors_file, "r", encoding="utf-8") as f:
            factors_data = json.load(f)
            keywords = factors_data.get("top_terms", [])
    else:
        
        keywords = prediction.get("top_contributing_factors", [])

   
    bullet_points = []
    for k in keywords:
        cleaned = k.lower().strip().replace("##", "")
        if cleaned in MAPPING:
            bullet_points.append(f"• {MAPPING[cleaned]}")
        else:
            bullet_points.append(f"• A relevant clinical pattern related to '{cleaned}' was detected.")

   

    report = f"""
Your Personalized Brain Health Summary

Thank you for taking this step to learn more about your brain health. Many people feel uncertain, curious, or even worried when reviewing information like this, and it is completely okay to feel that way.

Based on the available data, the system detected patterns that may suggest **{label}**. The confidence level for this assessment is approximately **{confidence:.1%}**, meaning the system leaned toward this interpretation based on the information analyzed. This result does not diagnose Alzheimer's disease or any medical condition.

Key Observations Identified

Here are some of the patterns noted in your report:

{chr(10).join(bullet_points)}

Understanding These Findings

These patterns can appear for many reasons — including natural aging, temporary stress, changes in sleep, medication effects, lifestyle factors, or early cognitive changes. This information serves as a helpful indicator, not a conclusion.

Nothing here means something definite or irreversible. Instead, it serves as a reference point that may be valuable for monitoring, reflection, or conversation.

Possible Next Steps

If you feel it may be helpful, you could consider:

✔ Speaking with a neurologist or cognitive health specialist  
✔ Reviewing these results alongside any existing clinical history or imaging  
✔ Noting any changes in memory, focus, or day-to-day functioning over time  

Some individuals also explore sleep quality, exercise, mental stimulation, and lifestyle balances, as these may benefit cognitive well-being.

A Final Reassurance

You are not alone in this process. Many people explore brain health to better understand themselves, make informed choices, or plan ahead. Taking the initiative to check and understand these patterns shows awareness and care.

Whatever your next step may be, there is support available if or when you choose to seek it.
"""

    return report.strip()

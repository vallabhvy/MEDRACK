import { useEffect, useState } from "react";
import { getToken } from "../utils/auth";
import FileSelector from "./FileSelector";
import UploadButton from "./UploadButton";
import ErrorMessage from "./ErrorMessage";
import SuccessResult from "./SuccessResult";
import UploadHistory from "./UploadHistory";
import pinataLogo from "./pictures/0be08dc9-e923-4691-8454-8b495ba52937.png";

const PinataUploader = () => {
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadResult, setUploadResult] = useState(null);
  const [error, setError] = useState(null);
  const [uploadHistory, setUploadHistory] = useState([]);

  // NEW STATES FOR ANALYSIS
  const [analyzing, setAnalyzing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState(null);

  // Copy to clipboard
  const copyToClipboard = (text) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
  };

  // Format file size
  const formatFileSize = (bytes) => {
    if (!bytes) return "0 B";
    if (bytes < 1024) return bytes + " B";
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + " KB";
    return (bytes / (1024 * 1024)).toFixed(2) + " MB";
  };

  // Fetch upload history
  useEffect(() => {
    const fetchHistory = async () => {
      try {
        const token = getToken();
        if (!token) {
          setUploadHistory([]);
          return;
        }

        const res = await fetch("http://localhost:8080/api/history/my", {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        });

        if (!res.ok) {
          console.warn("History fetch failed:", res.status);
          setUploadHistory([]);
          return;
        }

        const wrapper = await res.json();
        const data = wrapper?.data ?? wrapper;

        setUploadHistory(Array.isArray(data) ? data : []);
      } catch (err) {
        console.error("History fetch error:", err);
        setError("Failed to load history. Please login again.");
        setUploadHistory([]);
      }
    };

    fetchHistory();
  }, []);

  const handleFileSelect = (e) => {
    setSelectedFile(e.target.files[0]);
    setError(null);
    setUploadResult(null);
    setAnalysisResult(null);
  };

  // EXISTING UPLOAD FLOW (UNCHANGED)
  const handleUpload = async () => {
    if (!selectedFile) {
      setError("Please select a file to upload");
      return;
    }

    setUploading(true);
    setError(null);

    try {
      const formData = new FormData();
      formData.append("file", selectedFile);

      const token = getToken();
      if (!token) throw new Error("No auth token found");

      const res = await fetch("http://localhost:8080/api/pinata/upload", {
        method: "POST",
        headers: { Authorization: `Bearer ${token}` },
        body: formData,
      });

      const wrapper = await res.json().catch(() => null);

      if (!res.ok || wrapper?.success === false) {
        const msg = wrapper?.message || "Upload failed";
        throw new Error(msg);
      }

      const data = wrapper?.data ?? wrapper;

      setUploadResult(data);

      // Update upload history
      setUploadHistory((prev) => [
        {
          id: Date.now(),
          fileName: selectedFile.name,
          cid: data.ipfsHash,
          timestamp: new Date().toLocaleString(),
          size: selectedFile.size,
        },
        ...prev,
      ]);

      setSelectedFile(null);
    } catch (err) {
      console.error("Upload error:", err);
      setError(err.message || "Upload failed");
    } finally {
      setUploading(false);
    }
  };

  // ⭐ NEW: ANALYZE FILE WITH AI BACKEND
  const handleAnalyze = async () => {
    if (!selectedFile) {
      setError("Please select a text (.txt) file before analyzing.");
      return;
    }

    if (!selectedFile.name.endsWith(".txt")) {
      setError("Please upload a valid .txt file.");
      return;
    }

    setAnalyzing(true);
    setError(null);
    setAnalysisResult(null);

    try {
      // Prepare file upload for FastAPI
      const formData = new FormData();
      formData.append("file", selectedFile);

      // Send request to Python backend
      const res = await fetch("http://localhost:8000/analyze-text-file", {
        method: "POST",
        body: formData,
      });

      const data = await res.json();

      if (!res.ok) {
        throw new Error(data?.message || "Analysis failed");
      }

      console.log("ai analysis is", data);

      // Show result from AI service
      setAnalysisResult({
        fileName: data.file_name,
        rid: data.rid,
        ...data.analysis,
      });
    } catch (err) {
      console.error("Analysis error:", err);
      setError(err.message || "Analysis failed");
    } finally {
      setAnalyzing(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center relative overflow-hidden px-2 sm:px-4">
      <div className="absolute inset-0 z-0">
        <div className="w-full h-full bg-gradient-to-br from-blue-100 via-blue-300 to-blue-500 animate-gradient-x" />
      </div>

      <div className="max-w-2xl mx-auto w-full z-10">
        {/* Header */}
        <div className="mb-8 sm:mb-10 text-center">
          <div className="inline-flex items-center justify-center mb-4">
            <img
              src={pinataLogo}
              alt="Pinata"
              className="w-16 h-16 sm:w-20 sm:h-20 rounded-full object-cover shadow-lg"
              style={{ background: "#fff" }}
            />
          </div>
          <h2 className="text-2xl sm:text-4xl font-extrabold text-gray-900 mb-2 tracking-tight">
            MedRack
          </h2>
          <p className="text-gray-500 text-base sm:text-lg">
            Keep your health records healthy
          </p>
        </div>

        {/* Upload Section */}
        <div className="bg-white rounded-2xl shadow-xl p-4 sm:p-8 mb-6 sm:mb-10 border border-gray-100">
          <FileSelector
            selectedFile={selectedFile}
            onFileSelect={handleFileSelect}
            formatFileSize={formatFileSize}
          />

          {/* EXISTING UPLOAD BUTTON */}
          <UploadButton
            uploading={uploading}
            disabled={!selectedFile || uploading}
            onClick={handleUpload}
          />

          {/* ⭐ NEW ANALYZE BUTTON */}
          <button
            onClick={handleAnalyze}
            disabled={!selectedFile || analyzing}
            className="mt-4 w-full py-3 bg-green-600 text-white font-semibold rounded-xl hover:bg-green-700 disabled:bg-gray-300 transition"
          >
            {analyzing ? "Analyzing..." : "Analyze File"}
          </button>

          {/* RESULT / ERROR UI */}
          <ErrorMessage message={error} />

          <SuccessResult
            uploadResult={uploadResult}
            copyToClipboard={copyToClipboard}
            formatFileSize={formatFileSize}
          />

          {/* ⭐ AI ANALYSIS RESULT */}
          {analysisResult && (
            <div className="mt-6 p-4 bg-blue-50 rounded-xl border border-blue-200">
              <h3 className="text-xl font-bold text-blue-700 mb-3">
                AI Analysis Result
              </h3>

              <p>
                <strong>Prediction:</strong>{" "}
                {analysisResult.prediction?.prediction}
              </p>

              <p>
                <strong>Confidence:</strong>{" "}
                {(analysisResult.prediction?.confidence * 100).toFixed(2)}%
              </p>

              <p className="mt-3">
                <strong>Explanation Tokens:</strong>{" "}
                {analysisResult.explainability_terms?.join(", ")}
              </p>

              <p className="mt-3 whitespace-pre-line">
                <strong>Patient Report:</strong>
                <br />
                {analysisResult.patient_report}
              </p>
            </div>
          )}
        </div>

        {/* Upload History */}
        <div className="bg-white rounded-xl shadow p-3 sm:p-6 border border-gray-100">
          <UploadHistory
            history={uploadHistory}
            formatFileSize={formatFileSize}
          />
        </div>
      </div>
    </div>
  );
};

export default PinataUploader;

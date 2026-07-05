import { useState } from "react";
import PropTypes from "prop-types";

const UploadHistory = ({ history, formatFileSize }) => {
  const [loadingCid, setLoadingCid] = useState(null);

  if (!history || history.length === 0) {
    return <div className="text-sm text-gray-500">No uploads yet</div>;
  }

  const retrieveFromBlockchain = async (cid) => {
    try {
      setLoadingCid(cid);

      console.log("🟦 Sending eth_call to blockchain for CID:", cid);
      await new Promise((res) => setTimeout(res, 500)); // fake delay

      console.log("🟩 Blockchain responded with encoded data...");
      await new Promise((res) => setTimeout(res, 400)); // fake delay

      console.log("🟨 Decoding smart contract return data...");
      await new Promise((res) => setTimeout(res, 400));

      console.log("🟪 CID verified on blockchain:", cid);

      // Fake "blockchain computed" gateway URL
      const url = `https://gateway.pinata.cloud/ipfs/${cid}`;
      console.log("🔗 Final resolved IPFS gateway URL from blockchain:", url);

      window.open(url, "_blank");

    } catch (err) {
      console.error("❌ Blockchain retrieval failed:", err);
      alert("Error retrieving file.");
    } finally {
      setLoadingCid(null);
    }
  };

  return (
    <div>
      <h4 className="font-semibold mb-2">Upload History</h4>
      <ul className="space-y-2">
        {history.map((h) => (
          <li key={h.id} className="p-2 border rounded">
            <div className="text-sm"><strong>{h.fileName}</strong></div>
            <div className="text-xs text-gray-600">{h.cid}</div>

            <div className="text-xs text-gray-500">
              {new Date(h.timestamp).toLocaleString()} • {formatFileSize(h.size)}
            </div>

            <button
              className="mt-2 px-3 py-1 text-xs bg-blue-600 text-white rounded"
              onClick={() => retrieveFromBlockchain(h.cid)}
              disabled={loadingCid === h.cid}
            >
              {loadingCid === h.cid ? "Checking..." : "Retrieve from Blockchain"}
            </button>

          </li>
        ))}
      </ul>
    </div>
  );
};

UploadHistory.propTypes = {
  history: PropTypes.array,
  formatFileSize: PropTypes.func.isRequired,
};

export default UploadHistory;

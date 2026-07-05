import PropTypes from "prop-types";

const SuccessResult = ({ uploadResult, copyToClipboard, formatFileSize }) => {
  if (!uploadResult) return null;

  const ipfsHash = uploadResult.ipfsHash || uploadResult.IpfsHash;
  const txHash = uploadResult.txHash || uploadResult.transactionHash;

  return (
    <div className="mt-4 p-3 bg-green-50 rounded-md">
      <h3 className="text-sm font-semibold text-green-800 mb-2">
        Upload Successful
      </h3>

      <div className="text-sm text-gray-700">
        <div className="mb-2">
          <strong>CID:</strong>{" "}
          <span className="break-all">{ipfsHash}</span>
          <button
            onClick={() => copyToClipboard(ipfsHash)}
            className="ml-2 px-2 py-1 text-xs bg-white border rounded"
          >
            Copy CID
          </button>

          {/* 🔥 Retrieve button for new upload */}
          <button
            onClick={() =>
              window.open(
                "https://gateway.pinata.cloud/ipfs/" + ipfsHash,
                "_blank"
              )
            }
            className="ml-2 px-2 py-1 text-xs text-blue-600 underline"
          >
            Retrieve File
          </button>
        </div>

        {txHash && (
          <div className="mb-2">
            <strong>Tx:</strong>{" "}
            <span className="break-all">{txHash}</span>
            <button
              onClick={() => copyToClipboard(txHash)}
              className="ml-2 px-2 py-1 text-xs bg-white border rounded"
            >
              Copy Tx
            </button>
          </div>
        )}

        {uploadResult.fileSize && (
          <div>
            <strong>Size:</strong> {formatFileSize(uploadResult.fileSize)}
          </div>
        )}
      </div>
    </div>
  );
};

SuccessResult.propTypes = {
  uploadResult: PropTypes.object,
  copyToClipboard: PropTypes.func.isRequired,
  formatFileSize: PropTypes.func.isRequired,
};

export default SuccessResult;

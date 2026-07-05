
import PropTypes from "prop-types";

const UploadButton = ({ uploading, disabled, onClick }) => {
  return (
    <div className="mt-4">
      <button
        disabled={disabled}
        onClick={onClick}
        className={`px-4 py-2 rounded-md text-white ${disabled ? "bg-gray-400" : "bg-blue-600 hover:bg-blue-700"}`}
      >
        {uploading ? "Uploading..." : "Upload to Pinata"}
      </button>
    </div>
  );
};

UploadButton.propTypes = {
  uploading: PropTypes.bool,
  disabled: PropTypes.bool,
  onClick: PropTypes.func.isRequired,
};

export default UploadButton;

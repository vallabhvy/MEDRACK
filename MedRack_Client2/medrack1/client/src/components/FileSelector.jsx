
import PropTypes from "prop-types";

const FileSelector = ({ selectedFile, onFileSelect, formatFileSize }) => {
  return (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-2">Select file</label>
      <input
        type="file"
        onChange={onFileSelect}
        className="mb-3"
      />
      {selectedFile && (
        <div className="text-sm text-gray-600">
          {selectedFile.name} • {formatFileSize(selectedFile.size)}
        </div>
      )}
    </div>
  );
};

FileSelector.propTypes = {
  selectedFile: PropTypes.any,
  onFileSelect: PropTypes.func.isRequired,
  formatFileSize: PropTypes.func.isRequired,
};

export default FileSelector;

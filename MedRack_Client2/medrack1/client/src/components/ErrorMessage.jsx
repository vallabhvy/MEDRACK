
import PropTypes from "prop-types";

const ErrorMessage = ({ message }) => {
  if (!message) return null;
  return (
    <div className="mt-3 p-3 bg-red-50 text-red-700 rounded">
      <strong>Error:</strong> {message}
    </div>
  );
};

ErrorMessage.propTypes = {
  message: PropTypes.string,
};

export default ErrorMessage;

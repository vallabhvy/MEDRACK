import { Link, useNavigate } from "react-router-dom";
import { getToken, removeToken } from "../utils/auth";
import { useEffect, useState } from "react";

const Navbar = () => {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");

  useEffect(() => {
    // Example: If your token is a JWT and contains the username in its payload
    const token = getToken();
    if (token) {
      try {
        // Decode JWT (assuming it's a base64-encoded JSON payload)
        const payload = JSON.parse(atob(token.split(".")[1]));
        console.log("Decoded token payload:", payload);
        setUsername(payload.username || payload.sub || "");
      } catch {
        setUsername("");
      }
    } else {
      setUsername("");
    }
  }, []);

  const handleLogout = () => {
    removeToken();
    navigate("/login");
  };

  return (
    <nav className="bg-gray-800 text-white p-4 flex items-center justify-between">
      <div className="space-x-4 flex-1">
        <Link to="/">Home</Link>
        {getToken() && <Link to="/upload">Upload</Link>}
      </div>
      <div className="flex-1 flex justify-center">
        <span className="text-2xl font-extrabold tracking-wide text-blue-200 drop-shadow-md select-none">
          MedRack
        </span>
      </div>
      <div className="flex-1 flex justify-end items-center gap-4">
        {getToken() && username && (
          <span className="text-blue-300 font-semibold hidden sm:inline">
            {username}
          </span>
        )}
        {getToken() ? (
          <button onClick={handleLogout} className="bg-red-500 px-3 py-1 rounded">
            Logout
          </button>
        ) : (
          <>
            <Link to="/login" className="mr-4">
              Login
            </Link>
            <Link to="/register">Register</Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;

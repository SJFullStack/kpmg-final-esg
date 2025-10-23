import React from "react";
import '../css/Login.css'

function Alert({ children }) {
  return (
    <div className="info-text-muted">
      {children}
    </div>
  );
}

export default Alert;

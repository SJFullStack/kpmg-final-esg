import React from 'react';
import { Link } from 'react-router-dom';
import '../css/Header.css';

const Header = ({ dashboardTitle, logoSrc, companyName, onLogout }) => {
  return (
    <header className="header">
      <div className="header-left">
        <Link to="/"><h1 className="dashboard-title">{dashboardTitle}</h1></Link>
      </div>
      <div className="header-right">
        {/* <img src={logoSrc} alt="LG Logo" className="lg-logo" /> */}
        <span className="lg-group-text">{companyName}</span>
        <button className="logout-button" onClick={onLogout}>→ 로그아웃</button>
      </div>
    </header>
  );
};

export default Header;

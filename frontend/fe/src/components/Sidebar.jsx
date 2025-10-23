import React from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import '../css/Sidebar.css';

const Sidebar = ({ isHeadCompany }) => {

  const navigate = useNavigate();
  const location = useLocation();

  return (
    <nav className="sidebar">
      <div className="menu-section">
        <h2 className="menu-title">MENU</h2>
        <ul>
          <li className={location.pathname === '/' ? 'active' : ''}>
            <Link to="/">홈(요약)</Link>
          </li>
          {isHeadCompany &&  
            <li className={location.pathname === '/companyManagement' ? 'active' : ''}>
              <Link to="/companyManagement">협력사 관리</Link>
            </li>
          }
          
          <li className={location.pathname === '/upload' ? 'active' : ''}><Link to="/upload">데이터 업로드</Link></li>
          <li className={location.pathname === '/dataManagement' ? 'active' : ''}>
            <Link to="/dataManagement">데이터 관리</Link>
          </li>
          <li className={location.pathname === '/dataVisualization' ? 'active' : ''}>
            <Link to="/dataVisualization">데이터 시각화</Link>
          </li>
          <li className={location.pathname === '/predictions' ? 'active' : ''}>
            <Link to="/predictions">미래 예측</Link>
          </li>
        </ul>
      </div>
      <div className="other-section">
        <h2 className="menu-title">OTHER</h2>
        <ul>
          <li className={location.pathname === '/accountManagement' ? 'active' : ''}><Link to="/accountManagement">계정 관리</Link></li>
        </ul>
      </div>
    </nav>
  );
};

export default Sidebar;

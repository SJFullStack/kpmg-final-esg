import React, { useState, useEffect } from 'react';
import { useNavigate, Outlet } from 'react-router-dom';
import { PARTNER_CODE, fakeApi, readUsers } from "../middleware/AuthConstants";
import DataCard from '../components/DataCard';
import PendingCompanyTable from '../components/PendingTable';
import Header from '../components/Header';
import Sidebar from '../components/Sidebar';
import UploadFile from './UploadFile';
import DashboardContent from '../components/DashboardContent';
import '../css/Main.css';

import { userApi } from '../services/userApi'

const Main = ({ handleLoginStatus }) => {

  const [isHeadCompany, setIsHeadCompany] = useState(false); // Set to true to show dashboard initially
  const navigate = useNavigate();
  const [companyName, setCompanyName] = useState("");

  useEffect(() => {
    userApi.getMyInfo()
      .then(response => {
        setCompanyName(response.data.name);
        if(response.data.parentId && response.data.tierCdId !== 1) setIsHeadCompany(false);
        else setIsHeadCompany(true);
      })
      .catch(error1 => {
          console.error("회사 정보를 불러오는 데 실패했습니다.", error1);
      });
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('userJwtToken');
    console.log('Logout clicked');
    handleLoginStatus(false);
    navigate('/login'); 
  };


  return (
    <div className="container">
      <Header
        dashboardTitle="ESG Dashboard"
        // logoSrc="/logo/LG_logo_(2014).png"
        companyName={companyName}
        onLogout={handleLogout}
      />
      <div className="content-area">
        <Sidebar isHeadCompany={isHeadCompany} />
        <main className="main-content">
          <Outlet/>
        </main>
      </div>
    </div>
  );
};

export default Main;

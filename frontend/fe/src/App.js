import React, { useEffect, useState } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from "react-router-dom";
import Login from "./pages/account/Login";
import Register from "./pages/account/Register";
import Main from "./pages/Main.jsx";
import UploadFile from "./pages/UploadFile";
import DashboardContent from "./components/DashboardContent";
import CompanyManagement from "./pages/CompanyManagement";
import DataVisualization from "./pages/DataVisualization";
import Predictions from "./pages/Predictions";
import DataManagement from "./pages/DataManagement";
import AccountManagement from "./pages/account/AccountManagement";

function App() {
    const [isLogin, setIsLogin] = useState(false);
    
    useEffect(() => {
        const token = localStorage.getItem('userJwtToken');
        if(token) {
            setIsLogin(true);
        } else {
            setIsLogin(false);
        }
    }, []);

    const handleLoginStatus = (status) => {
        setIsLogin(status);
    };

    return (
        <BrowserRouter>
            <Routes>
                {isLogin ? (
                    // 로그인된 경우
                    <>
                        <Route path="/" element={<Main handleLoginStatus={handleLoginStatus} />}>
                            <Route index element={<DashboardContent />} />
                            <Route path="upload" element={<UploadFile />} />
                            <Route path="companyManagement" element={<CompanyManagement />} />
                            <Route path="dataManagement" element={<DataManagement />} />
                            <Route path="dataVisualization" element={<DataVisualization />} />
                            <Route path="predictions" element={<Predictions />} />
                            <Route path="accountManagement" element={<AccountManagement />} />
                        </Route>
                        {/* 로그인된 상태에서 /login, /register 접근 시 메인으로 리다이렉트 */}
                        <Route path="/login" element={<Navigate to="/" replace />} />
                        <Route path="/register" element={<Navigate to="/" replace />} />
                        {/* 정의되지 않은 모든 경로를 메인으로 리다이렉트 */}
                        <Route path="*" element={<Navigate to="/" replace />} />
                    </>
                ) : (
                    // 로그인되지 않은 경우
                    <>
                        <Route path="/login" element={<Login handleLoginStatus={handleLoginStatus} />} />
                        <Route path="/register" element={<Register />} />
                        {/* 로그인하지 않은 상태에서 모든 경로를 로그인 페이지로 리다이렉트 */}
                        <Route path="*" element={<Navigate to="/login" replace />} />
                    </>
                )}
            </Routes>
        </BrowserRouter>
    );
}

export default App;

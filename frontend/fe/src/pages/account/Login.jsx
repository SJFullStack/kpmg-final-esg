import React, { useState, useEffect } from "react";
import { useNavigate } from 'react-router-dom';
import Alert from "../../components/Alert";
import ApprovalConsole from "../../components/ApprovalConsole";
import PendingScreen from "../../components/PendingScreen";
import "../../css/Login.css"

import { userApi } from '../../services/userApi'

/*********************
 * 메인 데모 컴포넌트 *
 *********************/
const Login = ({ handleLoginStatus }) => {

  const [form, setForm] = useState({ email: "", companyPw: "" });
  const [me, setMe] = useState(null);
  const [toast, setToast] = useState("");

  const [err, setErr] = useState("");

  const navigate = useNavigate();

  const handleMoveToRegister = () => {
    navigate('/register');
  };

  function onChange(e) { setForm({ ...form, [e.target.name]: e.target.value }); }

  async function onSubmit(e) {
    e.preventDefault(); 
    setErr("");
    
    try {
      const response = await userApi.login({ ...form });
      localStorage.setItem('userJwtToken', response.data.accessToken);
      handleLoginStatus(true);
      pingToast("로그인 성공 👍");
    } catch (error) { 
      // post 함수에서 던진 error 객체의 message 속성 사용
      pingToast(`로그인 실패  😥`);
      console.error("로그인에 실패했습니다.", error);
      setErr(String(error?.message || error)); 
    }

  }
  function pingToast(msg) {
    setToast(msg);
    setTimeout(()=>setToast(""), 1600);
  }

  return (
    <div className="login-page">
      <div className="login-container">
      
        <form onSubmit={onSubmit} className="card card--sm">
          <h2 className="login-title">로그인</h2>
          <input type="email" name="email" placeholder="이메일" value={form.email} onChange={onChange} className="login-input login-field" />
          <input type="password" name="companyPw" placeholder="비밀번호" value={form.companyPw} onChange={onChange} className="login-input login-field" />
          {err && <Alert>{err}</Alert>}
          <button type="submit" className="login-btn login-btn-primary login-btn-full" style={{ marginTop: 12 }}>로그인</button>
          
          <p className="text-muted">
            아직 계정이 없으신가요? {" "}
            <button className="login-link" onClick={() => navigate("/register")}>
              여기에서 계정 생성하기
            </button>
          </p>
        </form>
            
        {/* <div className="card card--md" style={{ textAlign: "center" }}>
          <p style={{ fontSize: 16, fontWeight: 700 }}>
            {me ? (
              <>
                <span className="badge">{me.type === "hq" ? "본사" : "협력사"}</span>{" "}
                {me.companyName} / {me.department} 님, 로그인 성공!
              </>
            ) : (
              "로그인 정보를 찾을 수 없습니다."
            )}
          </p> */}
          {toast && <div className="toast">{toast}</div>}
          {me?.type === "hq" && <ApprovalConsole />}
      </div>
    </div>
  );
}

export default Login;

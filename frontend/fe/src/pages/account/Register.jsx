import React, { useState, useEffect } from "react";
import { useNavigate } from 'react-router-dom';
import { PARTNER_CODE, fakeApi } from "../../middleware/AuthConstants";
import Alert from "../../components/Alert";
import ApprovalConsole from "../../components/ApprovalConsole";
import PendingScreen from "../../components/PendingScreen";
import "../../css/Login.css"

import { userApi } from '../../services/userApi'
import { codeApi } from '../../services/codeApi'

/*********************
 * 메인 데모 컴포넌트 *
 *********************/
const Register = () => {

  const [me, setMe] = useState(null);
  
  const [toast, setToast] = useState("");
  
  const [type, setType] = useState("hq");
  const [categoryList, setCategoryList] = useState([]);
  const [confirmPw, setConfirmPw] = useState("");
  const [hqCode, setHqCode] = useState("");
  const [form, setForm] = useState({
    companyName: "",
    companyCategory: 0,
    department: "",
    phone: "",
    email: "",
    companyPw: "",
    companyCode: "",
  });
  
  const [pending, setPending] = useState(false);
  const [err, setErr] = useState("");
  const [ok, setOk] = useState("");
  
  const navigate = useNavigate();

  function onChange(e) {setForm({ ...form, [e.target.name]: e.target.value }); }
  function onChangeConfirmPw(e) {setConfirmPw(e.target.value);}
  function onChangeHqCode(e) {setHqCode(e.target.value);}
  

  const handleMoveToLogin = () => {
    navigate('/login');
  };

  useEffect(() => {
    codeApi.getCodesByGroup("INDUSTRY")
      .then(response => {
          setCategoryList(response.data);
      })
      .catch(error => {
          console.error("카테고리 데이터를 불러오는 데 실패했습니다.", error);
      });

  }, []);

  function pingToast(msg) {
    setToast(msg);
    setTimeout(()=>setToast(""), 1600);
  }

  async function onSubmit(e) {
    e.preventDefault();
    setErr(""); setOk("");
    try {
      if (!form.companyName.trim()) throw new Error("회사명을 입력해 주세요.");
      if (!form.department.trim()) throw new Error("부서를 입력해 주세요.");
      if (!form.email.trim()) throw new Error("이메일을 입력해 주세요.");
      if (!form.companyCode.trim()) throw new Error("회사 고유 코드를 입력해 주세요.");
      if (!form.companyPw) throw new Error("비밀번호를 입력해 주세요.");
      if (form.companyPw !== confirmPw) throw new Error("비밀번호 확인이 일치하지 않습니다.");
      if (type === "partner" && !hqCode.trim()) throw new Error("본사 인증 코드를 입력해 주세요.");

      if (type === 'partner') await userApi.registerChild({ ...form }, hqCode); // 협력사(2, 3차사)
      else await userApi.registerHq({ ...form});    // 원청사(1차사)
      setOk("회원가입이 완료되었습니다. 로그인해 주세요.");
      setTimeout(() => handleMoveToLogin?.(), 600);
    } catch (e) { setErr(String(e?.message || e)); }
  }

  return (
    <div className="login-page">
      <div className="register-container">
        <form onSubmit={onSubmit} className="card card--md">
          <h2 className="login-title">회원가입</h2>

          <div className="login-tabs">
            <button type="button" className={`login-tab ${type === "hq" ? "login-tab--active" : ""}`} onClick={() => setType("hq")}>
              원청사
            </button>
            <button type="button" className={`login-tab ${type === "partner" ? "login-tab--active" : ""}`} onClick={() => setType("partner")}>
              협력사
            </button>
          </div>

          <p className="info-text-muted">
            {type === "hq" ? "본사 계정은 인증 코드 없이 가입됩니다." : "협력사 계정은 본사 인증 코드 입력 및 본사 승인 후 로그인 가능합니다."}
          </p>
          
          <input name="companyName" placeholder="회사명" value={form.companyName} onChange={onChange} className="login-input login-field" />
          <select name="companyCategory" value={form.companyCategory} onChange={onChange} className="login-select login-field">
            {categoryList.map((catObj) => (<option key={catObj.cdId} value={catObj.cdId}>{`${catObj.cdCode}: ${catObj.cdName}`}</option>))}
          </select>
          <input name="department" placeholder="부서" value={form.department} onChange={onChange} className="login-input login-field" />
          <input name="phone" placeholder="전화번호" value={form.phone} onChange={onChange} className="login-input login-field" />
          <input name="companyCode" placeholder="회사 고유 코드" value={form.companyCode} onChange={onChange} className="login-input login-field" />
          <input type="email" name="email" placeholder="이메일" value={form.email} onChange={onChange} className="login-input login-field" />
          <input type="password" name="companyPw" placeholder="비밀번호" value={form.companyPw} onChange={onChange} className="login-input login-field" />
          <input type="password" name="confirmPw" placeholder="비밀번호 확인" value={confirmPw} onChange={onChangeConfirmPw} className="login-input login-field" />
          {type === "partner" && (
            <input name="hqCode" placeholder={`본사 인증 코드 (예: ${PARTNER_CODE})`} value={hqCode} onChange={onChangeHqCode} className="login-input login-field" />
          )}

          {err && <Alert>{err}</Alert>}
          {ok && <div className="alert alert-success">{ok}</div>}

          <button type="submit" className="login-btn login-btn-primary login-btn-full" style={{ marginTop: 12 }}>회원가입</button>

          <p className="text-muted">
            이미 계정이 있으신가요? {" "}
            <button className="login-link" onClick={handleMoveToLogin}>여기에서 로그인</button>
          </p>
        </form>

        {toast && <div className="toast">{toast}</div>}
        {pending && me && (
          <PendingScreen me={me} onApproved={(u) => { setMe(u); }} />
        )}
      </div>
    </div>
  );
}

export default Register;

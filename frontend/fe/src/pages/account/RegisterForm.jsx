import React, { useState } from "react";
import { PARTNER_CODE, fakeApi } from "../../middleware/AuthConstants";
import Alert from "../../components/Alert";
import "../../css/Login.css"

function RegisterForm({ onDone }) {
  const [type, setType] = useState("hq");
  const industries = ["제조", "IT", "건설", "금융", "서비스", "기타"];
  const [form, setForm] = useState({
    companyName: "",
    industry: industries[0],
    department: "",
    phone: "",
    email: "",
    password: "",
    confirm: "",
    hqCode: "",
  });
  const [err, setErr] = useState("");
  const [ok, setOk] = useState("");

  function onChange(e) { setForm({ ...form, [e.target.name]: e.target.value }); }

  async function onSubmit(e) {
    e.preventDefault();
    setErr(""); setOk("");
    try {
      if (!form.companyName.trim()) throw new Error("회사명을 입력해 주세요.");
      if (!form.department.trim()) throw new Error("부서를 입력해 주세요.");
      if (!form.email.trim()) throw new Error("이메일을 입력해 주세요.");
      if (!form.password) throw new Error("비밀번호를 입력해 주세요.");
      if (form.password !== form.confirm) throw new Error("비밀번호 확인이 일치하지 않습니다.");
      if (type === "partner" && !form.hqCode.trim()) throw new Error("본사 인증 코드를 입력해 주세요.");

      await fakeApi.register({ ...form, type });
      setOk("회원가입이 완료되었습니다. 로그인해 주세요.");
      setTimeout(() => onDone?.(), 600);
    } catch (e) { setErr(String(e?.message || e)); }
  }

  return (
    <form onSubmit={onSubmit} className="card card--md">
      <h2 style={{ marginBottom: 24, fontSize: 18, fontWeight: 800 }}>회원가입</h2>

      <div className="tabs">
        <button type="button" className={`tab ${type === "hq" ? "tab--active" : ""}`} onClick={() => setType("hq")}>
          본사
        </button>
        <button type="button" className={`tab ${type === "partner" ? "tab--active" : ""}`} onClick={() => setType("partner")}>
          협력사
        </button>
      </div>

      <input name="companyName" placeholder="회사명" value={form.companyName} onChange={onChange} className="input field" />
      <select name="industry" value={form.industry} onChange={onChange} className="select field">
        {industries.map((ind) => (<option key={ind}>{ind}</option>))}
      </select>
      <input name="department" placeholder="부서" value={form.department} onChange={onChange} className="input field" />
      <input name="phone" placeholder="전화번호" value={form.phone} onChange={onChange} className="input field" />
      <input type="email" name="email" placeholder="이메일" value={form.email} onChange={onChange} className="input field" />
      <input type="password" name="password" placeholder="비밀번호" value={form.password} onChange={onChange} className="input field" />
      <input type="password" name="confirm" placeholder="비밀번호 확인" value={form.confirm} onChange={onChange} className="input field" />
      {type === "partner" && (
        <input name="hqCode" placeholder={`본사 인증 코드 (예: ${PARTNER_CODE})`} value={form.hqCode} onChange={onChange} className="input field" />
      )}

      {err && <Alert>{err}</Alert>}
      {ok && <div className="alert alert-success">{ok}</div>}

      <button type="submit" className="btn btn-primary btn-full" style={{ marginTop: 12 }}>회원가입</button>
      <p className="text-muted">
        {type === "hq" ? "본사 계정은 인증 코드 없이 가입됩니다." : "협력사 계정은 본사 인증 코드 입력 및 본사 승인 후 로그인 가능합니다."}
      </p>
    </form>
  );
}

export default RegisterForm;

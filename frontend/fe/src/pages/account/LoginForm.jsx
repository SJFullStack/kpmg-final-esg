import React, { useState } from "react";
import { useNavigate } from 'react-router-dom';
import { fakeApi } from "../../middleware/AuthConstants";
import Alert from "../../components/Alert";
import "../../css/Login.css"

function LoginForm({ onAuthed }) {
  const [form, setForm] = useState({ email: "", password: "" });
  const [err, setErr] = useState("");
  const navigate = useNavigate();

  function onChange(e) { setForm({ ...form, [e.target.name]: e.target.value }); }

  async function onSubmit(e) {
    e.preventDefault(); setErr("");
    try {
      const u = await fakeApi.login(form);
      onAuthed({ user: u, password: form.password });
    } catch (e) { setErr(String(e?.message || e)); }
  }

  return (
    <>
      
    
    </>
  );
}

export default LoginForm;

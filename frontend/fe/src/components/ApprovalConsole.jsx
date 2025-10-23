import React, { useState, useEffect } from "react";
import { fakeApi } from "../middleware/AuthConstants";
import Alert from "./Alert";

function ApprovalConsole() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState("");

  async function load() {
    setLoading(true); setErr("");
    try { setItems(await fakeApi.listApprovals()); }
    catch (e) { setErr(String(e?.message || e)); }
    finally { setLoading(false); }
  }

  async function onApprove(email) { await fakeApi.approve(email); await load(); }
  useEffect(() => { load(); }, []);

  return (
    <div className="card card--md" style={{ marginTop: 24 }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 12 }}>
        <h3 style={{ margin: 0, fontSize: 16, fontWeight: 700 }}>협력사 승인 요청</h3>
        <button className="btn btn-outline btn-mini" onClick={load}>새로고침</button>
      </div>
      {err && <div className="alert alert-danger">{err}</div>}
      {loading ? (
        <p className="text-muted" style={{ textAlign: "left" }}>불러오는 중…</p>
      ) : (
        <ul className="list">
          {items.length === 0 && <p className="text-muted" style={{ textAlign: "left" }}>대기 중인 요청이 없습니다.</p>}
          {items.map((it) => (
            <li key={it.email} className="list-item">
              <div>
                <div className="item-title">{it.companyName} · {it.department}</div>
                <div className="item-sub">{it.email}</div>
              </div>
              <button onClick={() => onApprove(it.email)} className="btn btn-primary btn-mini">승인</button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default ApprovalConsole;

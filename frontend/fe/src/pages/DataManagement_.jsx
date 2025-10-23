import React, { useEffect, useMemo, useState } from "react";
import "../css/CompanyManagement.css";

/* --------------------------- Mock 데이터/스토리지 --------------------------- */
const STORAGE_KEY = "esg_supplier_companies_v1";

const INITIAL_COMPANIES = [
  { id: "a-elec", name: "A-전자", stage: "2차", industry: "전자", status: "approved",
    contact: { phone: "010-1234-5678", dept: "경영지원본부", email: "someone01@companyA.com" } },
  { id: "b-mat", name: "B-소재", stage: "2차", industry: "소재", status: "pending",
    contact: { phone: "", dept: "", email: "" } },
  { id: "c-logi", name: "C-물류", stage: "2차", industry: "물류", status: "approved",
    contact: { phone: "010-0000-0000", dept: "물류1팀", email: "logi@c.com" } },
  { id: "e-energy", name: "E-에너지", stage: "3차", industry: "에너지", status: "approved",
    contact: { phone: "", dept: "기획팀", email: "plan@e.com" } },
  { id: "d-dist", name: "D-유통", stage: "3차", industry: "유통", status: "approved",
    contact: { phone: "", dept: "", email: "" } },
  { id: "h-chem", name: "H-화학", stage: "기타", industry: "화학", status: "rejected",
    contact: { phone: "", dept: "", email: "" } },
  { id: "j-elec", name: "J-전자", stage: "2차", industry: "전자", status: "approved",
    contact: { phone: "", dept: "", email: "" } },
  { id: "g-const", name: "G-건설", stage: "2차", industry: "건설", status: "approved",
    contact: { phone: "", dept: "", email: "" } },
  { id: "l-mat", name: "L-소재", stage: "2차", industry: "소재", status: "approved",
    contact: { phone: "", dept: "", email: "" } },
];

function loadCompanies() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : INITIAL_COMPANIES;
  } catch { return INITIAL_COMPANIES; }
}
function saveCompanies(list) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(list));
}

/* --------------------------------- App --------------------------------- */
const DataManagement = () => {
  const [companies, setCompanies] = useState(loadCompanies);
  const [selectedId, setSelectedId] = useState(companies[0]?.id ?? null);
  const [stageFilter, setStageFilter] = useState("전체"); // 전체|2차|3차|기타
  const [sortKey, setSortKey] = useState("회사명");       // 회사명|산업군
  const [q, setQ] = useState("");
  const [toast, setToast] = useState("");

  const [isEdit, setIsEdit] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [companyForModal, setCompanyForModal] = useState(null);

  // 현재 선택
  const selected = useMemo(
    () => companies.find(c => c.id === selectedId) || null,
    [companies, selectedId]
  );

  // 리스트 필터/정렬
  const visibleList = useMemo(() => {
    let list = [...companies];
    if (stageFilter !== "전체") list = list.filter(c => c.stage === stageFilter);
    if (q.trim()) {
      const s = q.trim().toLowerCase();
      list = list.filter(c =>
        c.name.toLowerCase().includes(s) ||
        c.industry.toLowerCase().includes(s)
      );
    }
    if (sortKey === "회사명") list.sort((a,b)=>a.name.localeCompare(b.name,'ko'));
    else list.sort((a,b)=>a.industry.localeCompare(b.industry,'ko'));
    return list;
  }, [companies, stageFilter, q]);

  // 저장/삭제/토글
  function updateSelected(patch) {
    setCompanies(prev => {
      const next = prev.map(c => c.id === selectedId ? { ...c, ...patch } : c);
      saveCompanies(next);
      return next;
    });
  }
  function saveContact(contact) {
    updateSelected({ contact });
    pingToast("저장했습니다. 👍");
  }
  function setStatus(status) {
    updateSelected({ status });
    pingToast(status === "approved" ? "승인 완료!" : status === "pending" ? "승인 대기 상태로 변경" : "승인 거절 처리");
  }
  function removeSelected() {
    if (!selected) return;
    if (!window.confirm(`"${selected.name}" 회사를 삭제할까요?`)) return;
    setCompanies(prev => {
      const next = prev.filter(c => c.id !== selected.id);
      saveCompanies(next);
      return next;
    });
    // 다음 항목으로 선택 이동
    const nextId = visibleList.find(c => c.id !== selected.id)?.id ?? null;
    setSelectedId(nextId);
    pingToast("삭제했어요 🧹");
  }
  function pingToast(msg) {
    setToast(msg);
    setTimeout(()=>setToast(""), 1600);
  }

  // 폼 로컬 상태
  const [form, setForm] = useState(null);
  useEffect(() => {
    if (selected) setForm({
      name: selected.name,
      stage: selected.stage,
      industry: selected.industry,
      phone: selected.contact.phone || "",
      dept: selected.contact.dept || "",
      email: selected.contact.email || ""
    });
  }, [selectedId]); // eslint-disable-line

  if (!selected) {
    return (
      <div className="app">
        <div className="content">
          <div className="page-title">데이터 관리</div>
          <div className="panel" style={{padding:24}}>데이터가 없어요. 상단 필터/검색을 조정해보세요.</div>
        </div>
      </div>
    );
  }



  return (
    <div className="app">

      <div className="content">
        <div className="page-title">데이터 관리</div>

        <div className="toolbar">
          <div className="pills">
            {["전체","2차","3차","기타"].map(p => (
              <button key={p} className={`pill ${stageFilter===p?"active":""}`} onClick={()=>setStageFilter(p)}>{p}</button>
            ))}
          </div>
          <div className="spacer" />
          <div className="searchbar">
            <select className="select" value={sortKey} onChange={e=>setSortKey(e.target.value)}>
              <option>회사명</option>
              <option>산업군</option>
            </select>
            <input className="input" placeholder="검색" value={q} onChange={e=>setQ(e.target.value)} />
          </div>
        </div>

        <div className="grid">
          {/* Left: list */}
          {/* !!승인 완료된 리스트만 뽑아오기!! */}
          <div className="list"> 
            {visibleList.map(c => (
              <div key={c.id} className={`item ${selectedId===c.id?"active":""}`} onClick={() => {
                setSelectedId(c.id);
                if (c.status === "pending") {
                  setCompanyForModal(c);
                  setIsModalOpen(true);
                }
              }}>
                <div style={{display:"flex",alignItems:"center",gap:8}}>
                  <div className="title">{c.name}</div>
                  {/* <span className={`badge ${c.status}`} style={{marginLeft:"auto"}}>
                    {c.status==="approved"?"승인":c.status==="pending"?"미승인":"거절"}
                  </span> */}
                </div>
                <div className="meta">
                  <span>단계: {c.stage}</span>
                  <span>산업군: {c.industry}</span>
                </div>
              </div>
            ))}
          </div>

          {/* Right: detail */}
          <div className="panel">
            <div className="panel-head">
              <div className="avatar" />
              <div className="heading">{selected.name}</div>

              <div className="actions">
                {/* 상태 토글 */}
                {/* <StatusMenu status={selected.status} onChange={setStatus} /> */}
                { isEdit ? 
                  <button className="btn primary" onClick={()=>{
                    // 저장
                    saveContact({ phone: form.phone, dept: form.dept, email: form.email });
                    updateSelected({ stage: form.stage, industry: form.industry, name: form.name });
                    setIsEdit(false);
                  }}>저장</button>
                  :
                  <button className="btn" onClick={()=>{
                    setIsEdit(true);
                  }}>수정</button>
                }
                
                <button className="btn danger" onClick={removeSelected}>삭제</button>
              </div>
            </div>

            <div className="panel-body">
              <div className="form-group">
                <div className="section-title">회사 정보</div>
                <div className="row">
                  <label className="label">회사명</label>
                  <input className="field" value={form?.name || ""} onChange={e=>setForm(f=>({...f,name:e.target.value}))} disabled={isEdit?"":"disabled"}/>
                </div>
                <div className="row">
                  <label className="label">단계</label>
                  <select className="field" value={form?.stage || ""} onChange={e=>setForm(f=>({...f,stage:e.target.value}))} disabled={isEdit?"":"disabled"}>
                    <option value="2차">2차: 자회사</option>
                    <option value="3차">3차: 협력사</option>
                    <option value="기타">기타</option>
                  </select>
                </div>
                <div className="row">
                  <label className="label">산업군</label>
                  <select className="field" value={form?.industry || ""} onChange={e=>setForm(f=>({...f,industry:e.target.value}))} disabled={isEdit?"":"disabled"}>
                    {["전자","소재","물류","건설","에너지","유통","화학","기타"].map(v=><option key={v} value={v}>{v}</option>)}
                  </select>
                </div>
              </div>

              <div className="form-group">
                <div className="section-title">담당자 정보</div>

                <div className="row">
                  <label className="label">연락처</label>
                  <input className="field" placeholder="010-1234-5678" value={form?.phone || ""} onChange={e=>setForm(f=>({...f,phone:e.target.value}))} disabled={isEdit?"":"disabled"}/>
                </div>
                <div className="row">
                  <label className="label">담당 부서</label>
                  <input className="field" placeholder="경영지원본부" value={form?.dept || ""} onChange={e=>setForm(f=>({...f,dept:e.target.value}))} disabled={isEdit?"":"disabled"}/>
                </div>
                <div className="row">
                  <label className="label">이메일</label>
                  <input className="field" placeholder="name@company.com" value={form?.email || ""} onChange={e=>setForm(f=>({...f,email:e.target.value}))} disabled={isEdit?"":"disabled"}/>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {toast && <div className="toast">{toast}</div>}

      {isModalOpen && companyForModal && (
        <ApprovalModal
          company={companyForModal}
          onClose={() => setIsModalOpen(false)}
          onApprove={(id, stage) => {
            setCompanies(prev => {
              const next = prev.map(c => c.id === id ? { ...c, status: "approved", stage: stage } : c);
              saveCompanies(next);
              setForm({...form, status: "approved", stage: stage});
              return next;
            });
            pingToast("승인 완료!");
          }}
          onReject={(id) => {
            setCompanies(prev => {
              const next = prev.map(c => c.id === id ? { ...c, status: "rejected" } : c);
              saveCompanies(next);
              return next;
            });
            pingToast("승인 거절 처리");
          }}
        />
      )}
    </div>
  );
}

export default DataManagement;

/* ------------------------------- Subparts ------------------------------- */

function StatusMenu({ status, onChange }){
  const [open, setOpen] = useState(false);
  useEffect(() => {
    const onDoc = () => setOpen(false);
    if (open) document.addEventListener("click", onDoc, { once:true });
    return () => document.removeEventListener("click", onDoc);
  }, [open]);
  const label = status==="approved"?"승인됨":status==="pending"?"대기":"거절됨";
  return (
    <div style={{position:"relative"}}>
      <button className="btn ghost" onClick={(e)=>{e.stopPropagation(); setOpen(v=>!v);}}>
        승인 상태: {label}
      </button>
      {open && (
        <div style={{
          position:"absolute", right:0, top:"110%",
          background:"#fff", border:"1px solid var(--line)", borderRadius:12,
          boxShadow:"var(--shadow)", padding:6, minWidth:160, zIndex:5
        }}>
          {[
            {k:"approved", t:"승인"},
            {k:"pending", t:"대기(미승인)"},
            {k:"rejected", t:"거절"}
          ].map(o=>(
            <div key={o.k}
              style={{padding:"10px 12px",borderRadius:10,cursor:"pointer",background: status===o.k?"#f2f4ff":"#fff"}}
              onClick={()=>{ onChange(o.k); setOpen(false); }}>
              {o.t}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

function ApprovalModal({ company, onClose, onApprove, onReject }){
  const [stage, setStage] = useState("2차");

  const handleApprove = () => {
    onApprove(company.id, stage);
    onClose();
  };

  const handleReject = () => {
    onReject(company.id);
    onClose();
  };

  if (!company) return null;

  return (
    <div className="approval-modal-overlay" onClick={onClose}>
      <div className="approval-modal">
        <div className="approval-modal-head">
          <h3>{company.name} 가입 승인</h3>
        </div>
        <div className="approval-modal-content" onClick={e => e.stopPropagation()}>
          <div className="row" style={{marginBottom:16}}>
            <label className="label">단계 설정</label>
            <select className="field approval-modal-select" value={stage} onChange={e => setStage(e.target.value)}>
              <option value="2차">2차: 자회사</option>
              <option value="3차">3차: 협력사</option>
              <option value="기타">기타</option>
            </select>
          </div>
          <div className="approval-modal-actions">
            <button className="btn primary" onClick={handleApprove}>승인</button>
            <button className="btn danger" onClick={handleReject}>반려</button>
            <button className="btn ghost" onClick={onClose}>취소</button>
          </div>
        </div>
      </div>
    </div>
  );
}

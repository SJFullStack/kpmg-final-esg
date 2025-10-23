import React, { useEffect, useMemo, useState } from "react";
import "../css/CompanyManagement.css";

import { userApi } from '../services/userApi'
import { codeApi } from '../services/codeApi'


/* --------------------------------- App --------------------------------- */
const CompanyManagement = () => {
  const [companies, setCompanies] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [stageFilter, setStageFilter] = useState("all"); // all:전체 | 102:2차 | 103:3차
  const [sortKey, setSortKey] = useState("회사명");       // 회사명|산업군
  const [q, setQ] = useState("");
  const [toast, setToast] = useState("");
  const tierPillList = [
    {code: "all", name: "전체"},
    {code: "102", name: "2차"},
    {code: "103", name: "3차"},
  ];
  
  const [tierList, setTierList] = useState([]);
  const [industryList, setIndustryList] = useState([]);
  const [statusList, setStatusList] = useState([]);
  
  const [isEdit, setIsEdit] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [companyForModal, setCompanyForModal] = useState(null);
  
  const [initialForm, setInitialForm] = useState(null);
  const [form, setForm] = useState(null);
  
  useEffect(() => {
    Promise.all([
      userApi.getUsers(),
      codeApi.getCodesByGroup("COMPANY_TIER"),
      codeApi.getCodesByGroup("INDUSTRY"),
      codeApi.getCodesByGroup("STATUS"),
    ])
    .then(([usersResponse, tierResponse, industryResponse, statusResponse]) => {
      const fetchedCompanies = usersResponse.data;
      const fetchedTiers = tierResponse.data;
      const fetchedIndustries = industryResponse.data;
      const fetchedStatuses = statusResponse.data;
      // console.log(fetchedCompanies)
      // console.log(fetchedTiers)
      // console.log(fetchedIndustries)
      // console.log(fetchedStatuses)

      setTierList(fetchedTiers);
      setIndustryList(fetchedIndustries);
      setStatusList(fetchedStatuses);

      const mappedCompanies = fetchedCompanies.map(c => {
        const tier = fetchedTiers.find(t => t.cdId === c.tierCdId);
        const industry = fetchedIndustries.find(i => i.cdId === c.categoryCdId);
        const status = fetchedStatuses.find(s => s.cdId === c.stateCdId);
        // console.log(tier)
        // console.log(industry)
        // console.log(status)
        return {
          ...c,
          stage: tier?.cdName,
          industry: industry?.cdName,
          status: status?.cdName,
        };
      });

      setCompanies(mappedCompanies);
      if (mappedCompanies.length > 0) {
        setSelectedId(mappedCompanies[0].id);
      }
    })
    .catch(error => {
      console.error("데이터를 불러오는 데 실패했습니다.", error);
    });
  }, []);


  // 현재 선택
  const selected = useMemo(
    () => companies.find(c => c.id === selectedId) || null,
    [companies, selectedId]
  );

  const visibleList = useMemo(() => {
    let list = [...companies];

    // 필터링: stageFilter는 `all`, '102', '103'을 사용
    if (stageFilter !== "all") {
      const tier = tierList.find(t => 
        t.cdCode === Number(stageFilter)
    );
      
      list = list.filter(c => c.tierCdId === tier.cdId);
    }
    console.log(list);
    
    // 검색
    if (q.trim()) {
      const s = q.trim().toLowerCase();
      list = list.filter(c =>
        c.name.toLowerCase().includes(s) ||
        c.industry.toLowerCase().includes(s) || 
        (c.department && c.department.toLowerCase().includes(s))
      );
    }
    
    // 정렬
    list.sort((a, b) => {
        const tierComparison = a.tierCdId - b.tierCdId;
        if (tierComparison !== 0) {
            return tierComparison;
        }
        if (sortKey === "회사명") {
            return a.name.localeCompare(b.name, 'ko');
        } else if (sortKey === "산업군") {
            return a.industry.localeCompare(b.industry, 'ko');
        }
        return 0;
    });
    return list;
  }, [companies, stageFilter, q, sortKey]);


  // 저장/삭제/토글
  function updateSelected(patch) {
    const updatedCompany = { ...selected, ...patch };
    userApi.updateUser(updatedCompany)
      .then(() => {
        setCompanies(prev => prev.map(c => c.id === selectedId ? updatedCompany : c));
        pingToast("저장했습니다. 👍");
      })
      .catch(error => {
        console.error("회사 정보 업데이트 실패", error);
        pingToast("저장 실패 😥");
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
    
    userApi.deleteUser(selected.id)
      .then(() => {
        setCompanies(prev => prev.filter(c => c.id !== selected.id));
        const nextId = visibleList.find(c => c.id !== selected.id)?.id ?? null;
        setSelectedId(nextId);
        pingToast("삭제했어요 🧹");
      })
      .catch(error => {
        console.error("회사 삭제 실패", error);
        pingToast("삭제 실패 😥");
      });
  }

  function pingToast(msg) {
    setToast(msg);
    setTimeout(()=>setToast(""), 1600);
  }

  const handleCancelEdit = () => {
    setForm(initialForm); // initialForm으로 상태 복원
    setIsEdit(false);
  }

  useEffect(() => {
    if (selected) {
      const initialData = {
        name: selected.name,
        stage: selected.stage,
        industry: selected.industry,
        phone: selected?.phone || "",
        department: selected?.department || "",
        email: selected?.email || ""
      }
      setInitialForm(initialData);
      setForm(initialData);
  }
  }, [selectedId]); // eslint-disable-line

  if (!selected) {
    return (
      <div className="app">
        <div className="content">
          <div className="page-title">협력사 관리</div>
          <div className="panel" style={{padding:24}}>데이터가 없어요. 상단 필터/검색을 조정해보세요.</div>
        </div>
      </div>
    );
  }

  return (
    <div className="app">

      <div className="content">
        <div className="page-title">협력사 관리</div>

        <div className="toolbar">
          <div className="pills">
            {tierPillList.map(p => (
              <button key={p.code} className={`pill ${stageFilter===p.code?"active":""}`} onClick={()=>setStageFilter(p.code)}>{p.name}</button>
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
          <div className="list">
            {visibleList.map(c => (
              <div key={c.id} className={`item ${selectedId===c.id?"active":""}`} onClick={() => {
                setSelectedId(c.id);
                console.log(c);
                if (c.status === "미승인") {
                  setCompanyForModal(c);
                  setIsModalOpen(true);
                }
              }}>
                <div style={{display:"flex",alignItems:"center",gap:8}}>
                  <div className="title">{c.name}</div>
                  <span className={`badge ${c.status === "승인"? "approved" : c.status === "미승인"? "pending" : "rejected"}`} style={{marginLeft:"auto"}}>
                    {c.status}
                  </span>
                </div>
                <div className="meta">
                {c.status==="미승인" ? <></> : 
                  <>
                    <span>단계: {c.stage}</span>
                    <span>산업군: {c.industry}</span>
                  </>
                }
                </div>
              </div>
            ))}
          </div>

          {/* Right: detail */}
          <div className="panel">
            <div className="panel-head">
              <div className="heading">{selected.name}</div>
              <div className="badges">
                <span className={`badge ${selected.status === "승인"? "approved" : selected.status === "미승인"? "pending" : "rejected"}`}>{selected.status}</span>
              </div>

            {selected.status === "미승인" || selected.status === "반려" ? <></> : 
              <div className="actions">
                {/* 상태 토글 */}
                {/* <StatusMenu status={selected.status} onChange={setStatus} /> */}
                { isEdit ? 
                  <>
                    <button className="company-btn primary" onClick={() => {
                      const newTier = tierList.find(t => t.cdName === form.stage);
                      const newIndustry = industryList.find(i => i.cdName === form.industry);

                      const tierCdId = newTier?.cdId;
                      console.log(selectedId, tierCdId)
                      userApi.approveTier(selectedId, {tierCdId:tierCdId})
                        .then(() => {
                          setCompanies(prev => prev.map(c => c.id === selectedId ? {
                            ...c,
                            tierCdId: tierCdId,
                            stage: form.stage,
                          } : c));
                          setIsEdit(false);
                          pingToast("저장했습니다. 👍");
                        })
                        .catch(error => {
                          console.error("회사 정보 업데이트 실패", error);
                          pingToast("저장 실패 😥");
                        });
                    }}>저장</button>
                    <button className="company-btn" onClick={handleCancelEdit}>취소</button>
                  </>
                  :
                  <button className="company-btn" onClick={()=>{
                    setIsEdit(true);
                  }}>수정</button>
                }
                
                <button className="company-btn danger" onClick={removeSelected}>삭제</button>
              </div>
              }
            </div>
          
            <div className="panel-body">
              <div className="form-group">
                <div className="section-title">회사 정보</div>
                <div className="row">
                  <label className="label">회사명</label>
                  <input className="field" name="name" value={form?.name || ""} onChange={e=>setForm(f=>({...f,name:e.target.value}))} disabled/>
                </div>
                <div className="row">
                  <label className="label">단계</label>
                  <select className="field" value={form?.stage || ""} onChange={e=>setForm(f=>({...f,stage:e.target.value}))} disabled={!isEdit}>
                  {tierList.map(t => (
                      <option key={t.cdId} value={t.cdName}>{`${t.cdCode}: ${t.cdName}`}</option>
                    ))}
                  </select>
                </div>
                <div className="row">
                  <label className="label">산업군</label>
                  <select className="field" value={form?.industry || ""} onChange={e=>setForm(f=>({...f,industry:e.target.value}))} disabled>
                    {industryList.map(i=><option key={i.cdId} value={i.cdName}>{`${i.cdCode}: ${i.cdName}`}</option>)}
                  </select>
                </div>
              </div>

              <div className="form-group">
                <div className="section-title">담당자 정보</div>

                <div className="row">
                  <label className="label">연락처</label>
                  <input className="field" name="phone" value={form?.phone || ""} onChange={e=>setForm(f=>({...f,phone:e.target.value}))} disabled/>
                </div>
                <div className="row">
                  <label className="label">담당 부서</label>
                  <input className="field" name="department" value={form?.department || ""} onChange={e=>setForm(f=>({...f,department:e.target.value}))} disabled/>
                </div>
                <div className="row">
                  <label className="label">이메일</label>
                  <input className="field" name="email" value={form?.email || ""} onChange={e=>setForm(f=>({...f,email:e.target.value}))} disabled/>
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
          tierList={tierList}
          onClose={() => setIsModalOpen(false)}
          onApprove={(companyId, stageName) => {
            // stageName에 해당하는 cdId를 tierList에서 찾습니다.
            const tier = tierList.find(t => t.cdName === stageName);
            if (!tier) {
                console.error("선택된 단계의 코드를 찾을 수 없습니다.");
                return;
            }
            
            const tierCdId = Number(tier.cdId);
            console.log(tierCdId);
            userApi.approveTier(companyId, {tierCdId : tierCdId})
              .then(() => {
                const next = companies.map(c => 
                    c.id === companyId ? { ...c, status: "승인", stage: stageName } : c );
                setCompanies(next);
                setForm(prevForm => ({ ...prevForm, status: "승인", stage: stageName }));
                pingToast("승인 완료! 👍");
              })
              .catch(error => {
                console.error("승인 실패", error);
                pingToast("승인 실패 😥");
              });
            }}
          onReject={(companyId) => {
            
            userApi.rejectTier(companyId)
              .then(() => {
                const next = companies.map(c => 
                    c.id === companyId ? { ...c, status: "반려" } : c );
                setCompanies(next);
                setForm(prevForm => ({ ...prevForm, status: "반려" }));
                pingToast("승인 반려 처리 👎");
              })
              .catch(error => {
                console.error("반려 실패", error);
                pingToast("반려 실패 😥");
              });
          }}
        />
      )}
    </div>
  );
}

export default CompanyManagement;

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

function ApprovalModal({ company, tierList, onClose, onApprove, onReject }){
  const [stage, setStage] = useState("");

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
              {tierList.map(t => (
                <option key={t.cdId} value={t.cdName}>{`${t.cdCode}: ${t.cdName}`}</option>
              ))}
            </select>
          </div>
          <div className="approval-modal-actions">
            <button className="company-btn primary" onClick={handleApprove}>승인</button>
            <button className="company-btn danger" onClick={handleReject}>반려</button>
            <button className="company-btn ghost" onClick={onClose}>취소</button>
          </div>
        </div>
      </div>
    </div>
  );
}

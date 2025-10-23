import React, { useMemo, useState, useEffect } from "react";
import "../css/DataManagement.css";

import { userApi } from '../services/userApi'
import { codeApi } from '../services/codeApi'
import { dataApi } from "../services/dataApi";


const Pencil = () => (
  <svg width={18} height={18} viewBox="0 0 24 24" aria-hidden>
    <path fill="#64748b" d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zm2.92 2.33H5v-.92l8.71-8.71.92.92-8.71 8.71zM20.71 7.04a1.003 1.003 0 0 0 0-1.42l-2.34-2.34a1.003 1.003 0 0 0-1.42 0l-1.83 1.83 3.75 3.75 1.84-1.82z"/>
  </svg>
);

function MetricCard({ item, isEditing, onDraftChange }){
  const chipStyleClass = item.delta < 0
    ? "negative"
    : "positive";
  return (
    <div className="data-card">
      <div className="data-card-title">{item.title}</div>
      <div className="data-card-value-row">
        <div className="data-card-value">{item.value}</div>
        {item.unit && <div className="data-card-unit">{item.unit}</div>}
      </div>
      <div className="data-card-subtitle">{item.subtitle}</div>
      <div className={`delta ${chipStyleClass}`}>{item.delta > 0 ? `+${item.delta}%` : `${item.delta}%`}</div>

      {isEditing && (
        <div className="edit-form">
          <div className="row">
            <label className="label" htmlFor={`v-${item.id}`}>수치</label>
            <input id={`v-${item.id}`} className="input" value={item.value}
                   onChange={(e)=> onDraftChange(item.id, { value:e.target.value })}/>
          </div>
        </div>
      )}
    </div>
  );
}

function YearSection({ year, items, open, onToggle, onSave, onCancel, isEditing, onStartEdit, onDraftChange }){
  return (
    <div className={`year-card ${open ? 'open' : ''}`}>
      <div className="yc-head" onClick={onToggle}>
        <div className="yc-title"># {year}년</div>
        <div className="yc-tools">

          {isEditing ? (
            <>
              <button className="yc-btn" title="저장" onClick={(e)=>{ e.stopPropagation(); onSave(); }}>💾</button>
              <button className="yc-btn" title="취소" onClick={(e)=>{ e.stopPropagation(); onCancel(); }}>✖️</button>
            </> )
          : 
          ( <button className="yc-btn" title={isEditing? '편집 중':'편집'}
                onClick={(e)=>{ e.stopPropagation(); onStartEdit(); }}>
                <Pencil/>
            </button> 
            )}
          <svg className="chev" width="20" height="20" viewBox="0 0 24 24"><path fill="#6b7280" d="M7 10l5 5 5-5z"/></svg>
        </div>
      </div>
     
      {open && (
        <div className="yc-body">
          <div className="data-grid">
            {items.map((it)=> (
              <MetricCard key={it.id} item={it} isEditing={isEditing} onDraftChange={onDraftChange}/>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

// 숫자에 3자리마다 콤마를 추가하는 함수
const formatNumberWithCommas = (num) => {
  if (num === null || num === undefined) return '';
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
};

// 지표별 설명 매핑
const getMetricDescription = (cdCode) => {
  const descriptions = {
    301: '직접 배출량 (Scope 1)',
    302: '간접 배출량 (Scope 2)',
    303: '기타 간접 배출량 (Scope 3)',
    304: '온실가스 감축량',
    305: '상쇄량',
    306: '순 배출량 (총 배출량 - 감축량 - 상쇄량)',
    307: '기준 배출량',
    308: '매출액 (만원)',
    309: '부채 (만원)'
  };
  return descriptions[cdCode] || '기타 지표';
};

// 지표별 단위 매핑
const getMetricUnit = (cdCode) => {
  const units = {
    301: 'tCO₂e',
    302: 'tCO₂e',
    303: 'tCO₂e',
    304: 'tCO₂e',
    305: 'tCO₂e',
    306: 'tCO₂e',
    307: 'tCO₂e',
    308: '만원',
    309: '만원'
  };
  return units[cdCode] || 'tCO₂e';
};

const DataManagement = () => {
    const [isLoading, setIsLoading] = useState(true);

    const [ww, setWw] = useState(typeof window !== 'undefined' ? window.innerWidth : 1280);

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
    const [matrixList, setMatrixList] = useState([]);

    const [initialForm, setInitialForm] = useState(null);
    const [form, setForm] = useState(null);

    const [dataListByYear, setDataListByYear]= useState({});

    const [years, setYears] = useState([]);
    const [openYear, setOpenYear] = useState(null);
    const [editYear, setEditYear] = useState(null);
    const [draft, setDraft] = useState({});

    // 현재 사용자 정보 상태
    const [currentUser, setCurrentUser] = useState(null);
    const [isTier1, setIsTier1] = useState(false);

    useEffect(()=>{
        const onResize = () => setWw(window.innerWidth);
        window.addEventListener('resize', onResize);
        return () => window.removeEventListener('resize', onResize);
    },[]);

    // 현재 사용자 정보 가져오기
    useEffect(() => {
      console.log("사용자 정보 불러오는 중...");
      userApi.getMyInfo()
        .then(response => {
          const user = response.data;
          setCurrentUser(user);
          setIsTier1(user.tierCdId === 1);
          
          // tier 1이 아닌 경우 자기 회사만 선택
          if (user.tierCdId !== 1) {
            setSelectedId(user.id);
          }
        })
        .catch(error => {
          console.error("사용자 정보를 불러오는 데 실패했습니다.", error);
        }).finally(() => setIsLoading(false));
    }, []);

    useEffect(() => {
      console.log("데이터 불러오는 중...");
      Promise.all([
        userApi.getUsers(),
        codeApi.getCodesByGroup("COMPANY_TIER"),
        codeApi.getCodesByGroup("INDUSTRY"),
        codeApi.getCodesByGroup("METRIC"),
      ])
      .then(([usersResponse, tierResponse, industryResponse, mtrixResponse]) => {
        const fetchedCompanies = usersResponse.data;
        const fetchedTiers = tierResponse.data;
        const fetchedIndustries = industryResponse.data;
        const fetchedMetrix = mtrixResponse.data;
        console.log(fetchedMetrix)
        // console.log(fetchedTiers)
        // console.log(fetchedIndustries)
  
        setTierList(fetchedTiers);
        setIndustryList(fetchedIndustries);
        setMatrixList(fetchedMetrix);
  
        const mappedCompanies = fetchedCompanies.map(c => {
          const tier = fetchedTiers.find(t => t.cdId === c.tierCdId);
          const industry = fetchedIndustries.find(i => i.cdId === c.categoryCdId);
          // console.log(tier)
          // console.log(industry)
          return {
            ...c,
            stage: tier?.cdName,
            industry: industry?.cdName,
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
      
      list = list.filter(c => c.tierCdId === tier.cdId && c.stateCdId === 20);
    }
    // console.log(list);
    
    // 검색
    if (q.trim()) {
      const s = q.trim().toLowerCase();
      list = list.filter(c =>
        c.name.toLowerCase().includes(s) ||
        c.industry.toLowerCase().includes(s)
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


  useEffect(() => {
    
    if (selectedId) {
      Promise.all([
        dataApi.getDataById(selectedId),
      ])
      .then(([dataResponse]) => {
        const fetchedData = dataResponse.map(data => data.items[0]);
        const filteredData = fetchedData.filter(data => data.year);

        // year별로 그룹화하고 정렬
        const groupedByYear = filteredData.reduce((acc, item) => {
          const year = item.year;
          if (!acc[year]) {
            acc[year] = [];
          }
          acc[year].push(item);
          return acc;
        }, {});
        
        // year별로 정렬 (내림차순)
        const sortedYears = Object.keys(groupedByYear).sort((a, b) => b - a);
        // console.log('sortedYears:', sortedYears);
        setYears(sortedYears);
        setOpenYear(sortedYears[0]);
        
        // 정렬된 year 순서대로 데이터 재구성 (각 year의 모든 아이템 포함)
        const sortedData = sortedYears.map(year => groupedByYear[year][0]);
        console.log('groupedByYear:', groupedByYear);
        // years 상태도 업데이트 (각 year별로 모든 아이템을 저장)
        const yearsData = {};
        sortedYears.forEach(year => {
          yearsData[year] = groupedByYear[year].map((item, index) => {
            // 전년도 데이터 찾기
            const prevYear = parseInt(year) - 1;
            const prevYearData = groupedByYear[prevYear];
            
            // 같은 codeInfo.cdCode를 가진 전년도 데이터 찾기
            const prevYearItem = prevYearData ? 
              prevYearData.find(prevItem => prevItem.codeInfo.cdCode === item.codeInfo.cdCode) : 
              null;
            
            // 증감률 계산
            let delta = 0;
            if (prevYearItem && prevYearItem.value !== 0) {
              delta = ((item.value - prevYearItem.value) / prevYearItem.value) * 100;
              delta = Math.round(delta * 10) / 10; // 소수점 첫째자리까지 반올림
            }
            
            return {
              ...item,
              id: `${year}-${index}`, // 고유 ID 생성
              title: item.codeInfo.cdName,
              subtitle: getMetricDescription(item.codeInfo.cdCode),
              unit: getMetricUnit(item.codeInfo.cdCode),
              delta: delta, // 전년도 대비 증감률
              value: formatNumberWithCommas(item.value),
            };
          });
        });
        
        setDataListByYear(yearsData);
      })
      .catch(error => {
        console.error("데이터를 불러오는 데 실패했습니다.", error);
      });
    
    }
  }, [selectedId]); 


  const startEdit = (year)=>{
    setOpenYear(year);
    setEditYear(year);
    setDraft((d)=> ({ ...d, [year]: dataListByYear[year].map((x)=> ({...x})) }));
  };

  const cancelEdit = ()=>{ setEditYear(null); setDraft((d)=> ({ ...d, [editYear]: undefined })); };

  const saveEdit = ()=>{
    if(editYear==null) return;

    // 수정된 데이터를 백엔드 요청 형태로 변환
    const modifiedItems = draft[editYear] || [];
    const metrics = modifiedItems.map(item => ({
      typeCode: item.codeInfo.cdId, // METRIC의 cd_id
      value: parseFloat(item.value.replace(/,/g, '')) // 콤마 제거 후 숫자로 변환
    }));

    const requestData = {
      year: parseInt(editYear),
      metrics: metrics
    };


    dataApi.updateData(selectedId, requestData)
    .then(response => {
      setDataListByYear((prev)=> ({ ...prev, [editYear]: (draft[editYear]||prev[editYear]) }));
      setEditYear(null);

    }).catch(error => {
      console.error("데이터를 수정하는 데 실패했습니다.", error);
    });
  };

  const changeDraft = (year, id, patch)=>{
    setDraft((d)=>{
      const arr = (d[year] ?? dataListByYear[year]).map((it)=> it.id===id? { ...it, ...patch }: it);
      return { ...d, [year]: arr };
    });
  };

  if (isLoading) {
    return (
      <div className="app">
        <div className="content">
          <div className="page-title">데이터 관리</div>
          <div className="data-panel" style={{padding:24}}>데이터를 불러오는 중입니다...</div>
        </div>
      </div>
    );
  }

  // if (isNoData) {
  //   return (
  //     <div className="app">
  //       <div className="content">
  //         <div className="page-title">데이터 관리</div>
  //         <div className="data-panel" style={{padding:24}}>데이터가 없습니다...</div>
  //       </div>
  //     </div>
  //   );
  // }


  return (
      <div className="content">

        {/* Center: Search + Company list */}
        <div className="page-title">데이터 관리</div>

        {/* toolbar - tier 1인 경우에만 표시 */}
        {isTier1 && (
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
        )}

        <div className="grid">
          {/* Left: list - tier 1인 경우에만 표시 */}
          {isTier1 && (
            <div className="list"> 
              {visibleList.map(c => (
                <div key={c.id} className={`item ${selectedId===c.id?"active":""}`} onClick={() => {
                  setSelectedId(c.id);
                }}>
                  <div style={{display:"flex",alignItems:"center",gap:8}}>
                    <div className="title">{c.name}</div>
                  </div>
                  <div className="meta">
                    <span>단계: {c.stage}</span>
                    <span>산업군: {c.industry}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        

        {/* Right content: note + year accordions */}
            <div className={`data-panel ${!isTier1 ? 'full-width' : ''}`}>
                {/* <div className="note">* <b>2025</b> 년 귀사의 온실가스배출 허용량은 <b className="note-strong">125,000 tCO₂e</b> 입니다.</div> */}
                <div className="data-yc-section">

                  {years.map((y)=> {
                      const open = openYear === y;
                      const isEditing = editYear === y;
                      const items = (isEditing ? (draft[y] ?? dataListByYear[y]) : dataListByYear[y]) || [];
                      return (
                        <YearSection
                            key={y}
                            year={y}
                            items={items}
                            open={open}
                            isEditing={isEditing}
                            onToggle={()=> setOpenYear((cur)=> cur===y ? null : y)}
                            onStartEdit={()=> startEdit(y)}
                            onSave={saveEdit}
                            onCancel={cancelEdit}
                            onDraftChange={(id, patch)=> changeDraft(y, id, patch)}
                        />
                      );
                  })}
                </div>
            </div>
        </div>
    </div>
  );
}

export default DataManagement;

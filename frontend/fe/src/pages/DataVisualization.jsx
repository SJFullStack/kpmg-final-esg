import React, { useEffect, useMemo, useState } from "react";
import Chart from '../components/Chart';
import "../css/DataVisualization.css";

import { userApi } from '../services/userApi';
import { codeApi } from '../services/codeApi';
import { dataApi } from '../services/dataApi';

// 숫자에 3자리마다 콤마를 추가하는 함수
const formatNumberWithCommas = (num) => {
    if (num === null || num === undefined) return '';
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
};

const DataVisualization = () => {
    const [isLoading, setIsLoading] = useState(true);

    const [companies, setCompanies] = useState([]);
    const [selectedId, setSelectedId] = useState(null);
    const [stageFilter, setStageFilter] = useState("all"); 
    const [sortKey, setSortKey] = useState("회사명"); 
    const [q, setQ] = useState("");
    const [error, setError] = useState(null);

    const [tierList, setTierList] = useState([]);
    const [industryList, setIndustryList] = useState([]);
    const [metricsData, setMetricsData] = useState({});

    // 현재 사용자 정보 상태 추가
    const [currentUser, setCurrentUser] = useState(null);
    const [isTier1, setIsTier1] = useState(false);

    const tierPillList = [
        {code: "all", name: "전체"},
        {code: "102", name: "2차"},
        {code: "103", name: "3차"},
    ];

    useEffect(() => {
        const fetchInitialData = async () => {
            setIsLoading(true);
            try {
                // 현재 사용자 정보 먼저 가져오기
                const userResponse = await userApi.getMyInfo();
                const user = userResponse.data;
                setCurrentUser(user);
                const isTier1User = user.tierCdId === 1;
                setIsTier1(isTier1User);

                // tierCdId가 1인 경우 모든 회사 목록을 가져옵니다.
                if (isTier1User) {
                    const [usersResponse, tierResponse, industryResponse] = await Promise.all([
                        userApi.getUsers(),
                        codeApi.getCodesByGroup("COMPANY_TIER"),
                        codeApi.getCodesByGroup("INDUSTRY"),
                    ]);

                    setTierList(tierResponse.data);
                    setIndustryList(industryResponse.data);

                    const mappedCompanies = usersResponse.data.map(c => {
                        const tier = tierResponse.data.find(t => t.cdId === c.tierCdId);
                        const industry = industryResponse.data.find(i => i.cdId === c.categoryCdId);
                        return { ...c, stage: tier?.cdName, industry: industry?.cdName };
                    });
                    setCompanies(mappedCompanies);
                    setSelectedId(mappedCompanies[0]?.id || null);
                } else {
                    // Tier 1이 아닌 경우 현재 사용자 정보만 설정
                    const tierResponse = await codeApi.getCodesByGroup("COMPANY_TIER");
                    const industryResponse = await codeApi.getCodesByGroup("INDUSTRY");
                    
                    setTierList(tierResponse.data);
                    setIndustryList(industryResponse.data);

                    const tier = tierResponse.data.find(t => t.cdId === user.tierCdId);
                    const industry = industryResponse.data.find(i => i.cdId === user.categoryCdId);

                    // 본인 회사만 목록에 추가
                    setCompanies([{ ...user, stage: tier?.cdName, industry: industry?.cdName }]);
                    setSelectedId(user.id);
                }
            } catch (err) {
                console.error("초기 데이터를 불러오는 데 실패했습니다.", err);
                setError("데이터를 불러오는 데 실패했습니다. 잠시 후 다시 시도해주세요.");
            } finally {
                setIsLoading(false);
            }
        };

        fetchInitialData();
    }, []);

    useEffect(() => {
        if (selectedId) {
            setIsLoading(true);
            dataApi.getDataById(selectedId)
                .then(response => {
                    const processedData = processDataForCharts(response);
                    setMetricsData(processedData);
                })
                .catch(err => {
                    console.error("선택된 회사의 데이터를 불러오는 데 실패했습니다.", err);
                    setError("데이터를 불러오는 데 실패했습니다.");
                })
                .finally(() => {
                    setIsLoading(false);
                });
        }
    }, [selectedId]);

    const processDataForCharts = (apiData) => {
        // apiData가 배열이 아닐 경우 []로 처리
        const validData = Array.isArray(apiData) ? apiData : [];
        const years = [...new Set(validData.map(item => item.items[0]?.year))].filter(Boolean).sort();
        const chartData = {};

        validData.forEach(entry => {
            const item = entry.items[0];
            if (!item) return;

            const metricCode = item.codeInfo.cdCode;
            
            if (!chartData[metricCode]) {
                chartData[metricCode] = {
                    label: item.codeInfo.cdName,
                    values: {}
                };
            }
            chartData[metricCode].values[item.year] = item.value;
        });

        return { years, chartData };
    };

    const getLineChartData = (metricCodes, title) => {
        const { years, chartData } = metricsData;
        if (!years || years.length === 0) return null;

        const datasets = metricCodes.map((code, index) => {
            const metric = chartData[code];
            if (!metric) return null;

            const data = years.map(year => metric.values[year] || 0);
            const colors = ['rgb(0, 0, 230)', 'rgb(207, 93, 0)', 'rgb(22, 140, 200)'];
            return {
                label: metric.label,
                data: data,
                fill: false,
                backgroundColor: colors[index % colors.length],
                borderColor: colors[index % colors.length],
                tension: 0.1,
            };
        }).filter(Boolean);

        return {
            labels: years,
            datasets,
            title,
        };
    };

    const getPieChartData = (metricCodes, title) => {
        const { years, chartData } = metricsData;
        if (!years || years.length === 0) return null;

        const latestYear = years[years.length - 1];
        const data = metricCodes.map(code => chartData[code]?.values[latestYear] || 0);
        const labels = metricCodes.map(code => chartData[code]?.label || `Metric ${code}`);

        return {
            labels,
            datasets: [{
                data,
                backgroundColor: ['#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0'],
                borderColor: ['#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0'],
                borderWidth: 1,
                hoverOffset: 4,
            }],
            title: `${latestYear}년 ${title}`
        };
    };

    const getBarChartData = (metricCode, title) => {
        const { years, chartData } = metricsData;
        if (!years || years.length === 0) return null;

        const metric = chartData[metricCode];
        if (!metric) return null;

        const data = years.map(year => metric.values[year] || 0);

        return {
            labels: years,
            datasets: [
                {
                    label: metric.label,
                    data: data,
                    backgroundColor: 'rgba(54, 162, 235, 0.5)',
                },
            ],
            title,
        };
    };

    const selected = useMemo(
        () => companies.find(c => c.id === selectedId) || null,
        [companies, selectedId]
    );

    const visibleList = useMemo(() => {
        let list = [...companies];
        if (stageFilter !== "all") {
            const tier = tierList.find(t => t.cdCode.toString() === stageFilter);
            list = list.filter(c => c.tierCdId === tier?.cdId);
        }
        if (q.trim()) {
            const s = q.trim().toLowerCase();
            list = list.filter(c =>
                c.name.toLowerCase().includes(s) ||
                c.industry.toLowerCase().includes(s)
            );
        }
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

    const lineChart1 = getLineChartData([301, 302, 303], "온실가스 배출량");
    const barChart1 = getBarChartData(308, "매출액");
    const pieChart1 = getPieChartData([301, 302, 303], "온실가스 배출량 비중");

    if (isLoading) {
        return (
            <div className="app">
                <div className="content">
                <div className="page-title">데이터 시각화</div>
                <div className="chart-panel" style={{padding:24}}>데이터를 불러오는 중입니다...</div>
                </div>
            </div>
        );
    }
    if (error) {
        return (
            <div className="app">
                <div className="content">
                <div className="page-title">데이터 시각화</div>
                <div className="chart-panel" style={{padding:24}}>{error}</div>
                </div>
            </div>
        );
    }
    // if (isNoData) {
    //     return (
    //         <div className="app">
    //             <div className="content">
    //             <div className="page-title">데이터 시각화</div>
    //             <div className="chart-panel" style={{padding:24}}>데이터가 없습니다...</div>
    //             </div>
    //         </div>
    //     );
    // }

    return (
        <div className="content">
            <div className="page-title">데이터 시각화</div>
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
            <div className="chart-grid">
                {isTier1 && (
                    <div className="list">
                        {visibleList.map(c => (
                            <div key={c.id} className={`item ${selectedId===c.id?"active":""}`} onClick={() => setSelectedId(c.id)}>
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
                <div className={`chart-panel ${!isTier1 ? 'full-width' : ''}`}>
                    <div className="panel-head">
                        <div className="heading">{selected.name}</div>
                    </div>
                    <div className="chart-panel-body">
                            <div className="chart-row">
                                {lineChart1 && lineChart1.datasets.length > 0 && (
                                    <div className="chart-children chart-line">
                                        <Chart chartType="line" data={{...lineChart1, title: '온실가스 배출량 (tCO2e)'}}/>
                                    </div>
                                )}
                                {barChart1 && barChart1.datasets.length > 0 && (
                                    <div className="chart-children chart-bar">
                                        <Chart chartType="bar" data={{...barChart1, title: '매출액 (만원)'}}/>
                                    </div>
                                )}
                            </div>
                            <div className="chart-row">
                                {pieChart1 && pieChart1.datasets.length > 0 && (
                                    <div className="chart-children chart-pie">
                                        <Chart chartType="pie" data={{...pieChart1, title: '최신년도 온실가스 배출 비중'}}/>
                                        <Chart chartType="pie" data={{...pieChart1, title: '최신년도 온실가스 배출 비중'}}/>
                                        <Chart chartType="pie" data={{...pieChart1, title: '최신년도 온실가스 배출 비중'}}/>
                                    </div>
                                )}
                                {lineChart1 && lineChart1.datasets.length > 0 && (
                                    <div className="chart-children chart-line">
                                        <Chart chartType="line" data={{...lineChart1, title: '온실가스 배출량 (tCO2e)'}} />
                                    </div>
                                )}
                            </div>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default DataVisualization;
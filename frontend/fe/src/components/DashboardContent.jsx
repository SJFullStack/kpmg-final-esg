import React from 'react';
import DataCard from './DataCard';
import PendingCompanyTable from './PendingTable';
import '../css/DashboardContent.css';

const DashboardContent = () => {
  return (
    <div className="dashboard-content">
      <div className="page-title">홈</div>
      <div className="dashboard-row">
        <div className="left-section chart-section">
          <div className="section-header">
            <h3>스코프별 탄소배출 추세 (월별)</h3>
            <span className="date-range">From Jan to Jun, 2025</span>
            <span className="more-link">more...</span>
          </div>
          <p className="unit">단위 : tCO₂e</p>
          <div className="chart-placeholder" style={{ height: '250px', border: '1px solid #eee', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
            {/* Chart will go here (e.g., using a charting library like Chart.js or Recharts) */}
            Line Chart Placeholder
          </div>
          <div className="legend">
            <span className="legend-item"><span className="dot scope1"></span> Scope 1</span>
            <span className="legend-item"><span className="dot scope2"></span> Scope 2</span>
            <span className="legend-item"><span className="dot scope3"></span> Scope 3</span>
          </div>
        </div>
        <div className="right-section summary-cards">
          <div className="section-header">
            <h3></h3> {/* Empty title as per image */}
            <span className="more-link">more...</span>
          </div>
          <div className="card-grid">
            <DataCard
              title="Scope 1 (직접)"
              value="12,450 tCO₂e"
              description="연료 연소·공정 등"
              percentage="-2.1%"
            />
            <DataCard
              title="Scope 2 (간접)"
              value="18,290 tCO₂e"
              description="전력·스팀·열/냉 등"
              percentage="+1.4%"
            />
            <DataCard
              title="Scope 3 (기타 간접)"
              value="95,430 tCO₂e"
              description="구매재품·물류 등"
              percentage="+0.8%"
            />
            <DataCard
              title="총 배출량"
              value="126,170tCO₂e"
              description="Scope 1, 2, 3"
              percentage="+0.9%"
              type="total"
            />
          </div>
        </div>
      </div>

      <div className="dashboard-row">
        <div className="left-section data-input-status">
          <div className="section-header">
            <h3>데이터 입력 현황</h3>
            <span className="date-range">From Jan, 2025</span>
            <span className="more-link">more...</span>
          </div>
          <div className="status-content">
            <div className="donut-chart-placeholder" style={{ width: '150px', height: '150px', borderRadius: '50%', background: 'conic-gradient(#6a5acd 0% 40%, #ff6347 40% 72%, #ffa500 72% 100%)', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
              <div className="donut-center-text">
                <p>협력사A</p>
                <p>5개 데이터 입력 완료</p>
                <p className="progress-rate">진행률 40%</p>
              </div>
            </div>
            <div className="status-legend">
              <span className="legend-item"><span className="dot status-A"></span> 협력사A</span>
              <span className="percentage-text">40%</span>
              <span className="legend-item"><span className="dot status-B"></span> 협력사B</span>
              <span className="percentage-text">32%</span>
              <span className="legend-item"><span className="dot status-C"></span> 협력사C</span>
              <span className="percentage-text">28%</span>
            </div>
          </div>
        </div>
        <div className="right-section pending-table">
          <div className="section-header">
              <h3>가입 승인 대기 중인 회사</h3>
            <span className="more-link">more...</span>
          </div>
          <PendingCompanyTable
            headers={[{name:'', width: '5%'}, {name:'회사명', width: '30%'}, {name:'이메일', width: '40%'}, {name:'상태', width: '25%'}]}
            data={[
              ['9', '자회사 B', 'companyB@esg.co.kr', '요청'],
              ['8', '협력사 D', 'companyD@esg.co.kr', '승인'],
              ['7', '협력사 E', 'companyE@esg.co.kr', '승인'],
              ['6', '자회사 C', 'companyC@esg.co.kr', '승인'],
            ]}
            />
        </div>
      </div>
    </div>
  );
};

export default DashboardContent;

import React, { useState, useEffect } from 'react';
// import DataCard from '../components/DataCard';
// import PendingCompanyTable from '../components/PendingTable';
import Chart from '../components/Chart';
import '../css/Predictions.css';

import { userApi } from '../services/userApi'
import { codeApi } from '../services/codeApi'
import { dataApi } from "../services/dataApi";

const Predictions = () => {

  const [currentUser, setCurrentUser] = useState(null);
  const [chartData, setChartData] = useState({
                                                labels: ['2023', '2024', '2025', '2026', '2027', '2028'], // X축 라벨
                                                datasets: [
                                                  {
                                                    label: 'Scope 1', 
                                                    data: [65, 59, 80, 81, 56, 55], // 데이터 값
                                                    fill: false,
                                                    backgroundColor: 'rgb(0, 0, 230)',
                                                    borderColor: 'rgba(0, 0, 230, 0.2)',
                                                    tension: 0.1, // 선의 굴곡(부드러움) 정도
                                                  },
                                                  {
                                                    label: 'Scope 2', 
                                                    data: [33, 42, 55, 48, 60, 45],
                                                    fill: false,
                                                    backgroundColor: 'rgb(207, 93, 0)',
                                                    borderColor: 'rgba(207, 93, 0, 0.2)',
                                                    tension: 0.1,
                                                  },
                                                  {
                                                    label: 'Scope 3',
                                                    data: [40, 21, 25, 30, 34, 29],
                                                    fill: false,
                                                    backgroundColor: 'rgb(22, 140, 200)',
                                                    borderColor: 'rgba(22, 140, 200, 0.2)',
                                                    tension: 0.1,
                                                  },
                                                ],
                                              });


  const processChartData = async () => {
    // 2. 예측 데이터 가져오기
    const dataResponse = await dataApi.getPredictionData(currentUser.id);

    // 3. 데이터를 그래프 형식으로 변환
    const changedData = dataResponse.data;
    
  
    // 예측 데이터는 predDate 기준으로 정렬
    changedData.sort((a, b) => new Date(a.predDate) - new Date(b.predDate));
  
    let labels = [];
    let scope1Data = [];
    let scope2Data = [];
    let scope3Data = [];
  
    changedData.forEach(item => {
      // 연도 데이터를 labels 배열에 추가
      labels.push(item.year.toString());
  
      // 각 scope의 실제 배출량 및 예측 배출량 데이터를 추가
      // 실제 데이터는 해당 연도에만 존재하고, 예측 데이터는 예측 연도에만 존재한다고 가정
      scope1Data.push(item.scope1 || item.predScope1);
      scope2Data.push(item.scope2 || item.predScope2);
      scope3Data.push(item.scope3 || item.predScope3);
    });
    console.log(labels)
    
    const finalData = {
      labels: labels,
      datasets: [
        {
          label: 'Scope 1',
          data: scope1Data,
          fill: false,
          backgroundColor: 'rgb(0, 0, 230)',
          borderColor: 'rgba(0, 0, 230, 0.2)',
          tension: 0.1,
        },
        {
          label: 'Scope 2',
          data: scope2Data,
          fill: false,
          backgroundColor: 'rgb(207, 93, 0)',
          borderColor: 'rgba(207, 93, 0, 0.2)',
          tension: 0.1,
        },
        {
          label: 'Scope 3',
          data: scope3Data,
          fill: false,
          backgroundColor: 'rgb(22, 140, 200)',
          borderColor: 'rgba(22, 140, 200, 0.2)',
          tension: 0.1,
        },
      ],
    };

    // 4. 변환된 데이터를 상태에 저장
    if (!finalData || finalData.length === 0) {
      setChartData(null); // 데이터가 없으면 null 반환
    }else{
      setChartData(finalData);
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      try {
        // 1. 사용자 정보 가져오기
        const userResponse = await userApi.getMyInfo();
        const user = userResponse.data;
        setCurrentUser(user);
        
      } catch (error) {
        console.error("데이터 불러오기에 실패했습니다.", error);
      }
    };

    fetchData();
  }, []);



  const chartOptions = {
    responsive: true, // 반응형 설정
    plugins: {
      legend: {
        position: 'bottom', // 범례 위치
      },
      title: {
        display: true,
        text: '과거 3년 데이터 기반 미래 3년 이산화탄소 배출량 예측', // 그래프 제목
        align: 'start',
        position: 'top',
        padding: {
          bottom: 30,
        },
      },
      subtitle: {
        display: true,
        text: 'Custom Chart Subtitle'
      },
      tooltip: {
        callbacks: {
          label: function(context) {
            // 데이터셋 레이블(예: '이산화탄소 배출량')과 데이터 값, 단위를 결합
            let label = context.dataset.label || '';
            if (label) {
              label += ': ';
            }
            if (context.parsed.y !== null) {
              label += context.parsed.y + ' tCO2e';
            }
            return label;
          }
        }
      },
    },
    scales: {
      y: {
        beginAtZero: true, // Y축을 0부터 시작
        ticks: {
          // Y축 레이블에 't' 단위 추가
          callback: function(value) {
            return value + ' tCO2e';
          }
        }
      },
    },
  };

  return (
    
    <div className="content">
      <div className="page-title">미래 예측</div>
      <div className="">
        <button className='pred-btn' onClick={processChartData}>예측 실행</button>
      </div>
      <div className="pred-chart-section">
        <div className="section-header">
        </div>
        <Chart chartType="line" data={chartData} options={chartOptions} />

      </div>
    </div>
  );
};

export default Predictions;

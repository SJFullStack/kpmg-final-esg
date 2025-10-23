import apiService from './api';

export const dataApi = {
  // 데이터 목록 조회
  getData: (params = {}) => {
    const queryString = new URLSearchParams(params).toString();
    return apiService.get(`/data?${queryString}`);
  },
  
  // 데이터 상세 조회
  getDataById: (id) => apiService.get(`/api/data/${id}`),
  
  // 데이터 생성
  createData: (data) => apiService.post('/data', data),
  
  // 데이터 수정
  updateData: (id, data) => apiService.put(`/api/data/${id}`, data),
  
  // 데이터 삭제
  deleteData: (id) => apiService.delete(`/data/${id}`),
  
  // 데이터 업로드
  uploadData: (formData) => {
    // 파일 업로드용 별도 처리
    return fetch(`${process.env.REACT_APP_API_BASE_URL || 'http://localhost:8000/api'}/data/upload`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    });
  },
  
  // 데이터 내보내기
  exportData: (format = 'csv') => apiService.get(`/data/export?format=${format}`),
  
  // 데이터 통계
  getDataStats: () => apiService.get('/data/stats'),
  
  // 데이터 검색
  searchData: (query) => apiService.get(`/data/search?q=${encodeURIComponent(query)}`),

  // 예측 실행
  getPredictionData: (id) => apiService.get(`/api/prediction/${id}`),
};

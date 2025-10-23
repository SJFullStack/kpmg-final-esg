import apiService from './api';

export const companyApi = {
  // 회사 목록 조회
  getCompanies: (params = {}) => {
    const queryString = new URLSearchParams(params).toString();
    return apiService.get(`/companies?${queryString}`);
  },
  
  // 회사 상세 조회
  getCompany: (id) => apiService.get(`/companies/${id}`),
  
  // 회사 생성
  createCompany: (companyData) => apiService.post('/companies', companyData),
  
  // 회사 수정
  updateCompany: (id, companyData) => apiService.put(`/companies/${id}`, companyData),
  
  // 회사 삭제
  deleteCompany: (id) => apiService.delete(`/companies/${id}`),
  
  // 회사 승인/거부
  updateCompanyStatus: (id, status) => apiService.put(`/companies/${id}/status`, { status }),
  
  // 대기 중인 회사 목록
  getPendingCompanies: () => apiService.get('/companies/pending'),
  
  // 승인된 회사 목록
  getApprovedCompanies: () => apiService.get('/companies/approved'),
  
  // 회사 통계
  getCompanyStats: () => apiService.get('/companies/stats')
};

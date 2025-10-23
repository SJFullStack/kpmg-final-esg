import apiService from './api';

const company_endpoint = "/api/company"

export const userApi = {
  // 로그인
  login: (credentials) => apiService.post(`${company_endpoint}/signin`, credentials),
  
  // 회원가입 - 1차사
  registerHq: (userData) => apiService.post(`${company_endpoint}/signup/hq`, userData),
  // 회원가입 - 협력사(2,3차사)
  registerChild: (userData, hqCode) => apiService.post(`${company_endpoint}/signup/child`, userData, {"X-Company-Key" : hqCode}),
  
  // 사용자 정보 조회
  getMyInfo: () => apiService.get(`${company_endpoint}/me`),
  
  // 사용자 정보 수정
  // updateUserInfo: (userData) => apiService.put(`${company_endpoint}`, userData),
  updateUserInfo: (id, userData) => {
    return apiService.put(`${company_endpoint}/${id}`, userData);
  },

  approveTier: (id, tierCdIdJson) => {
    return apiService.patch(`${company_endpoint}/admin/approve/${id}`, tierCdIdJson);
  },

  rejectTier: (id) => {
    return apiService.patch(`${company_endpoint}/admin/reject/${id}`);
  },
  
  
  // 사용자 목록 조회 (관리자용)
  getUsers: (params = {}) => {
    return apiService.get(`${company_endpoint}`);
  },
  
  // 사용자 삭제 (관리자용)
  deleteUser: (id) => apiService.delete(`${company_endpoint}/${id}`)
};

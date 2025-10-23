import apiService from './api';

const code_endpoint = "/api/code"

export const codeApi = {
  
  // 특정 그룹 코드 전체 조회
  getCodesByGroup: (group) => {
    return apiService.get(`/api/code/group/${group}`, false);
  },

  // cd_id 기준 단일 코드 조회
  getCodeById: (params = {}) => {
    const id = params.id;
    return apiService.get(`/api/code/id/${id}`, false);
  },

  // cd_id 기준 단일 코드 조회
  getCodeByGroupAndCode: (params = {}) => {
    const group = params.group;
    const id = params.id;
    return apiService.get(`/api/code/${group}/${id}`, false);
  },

};

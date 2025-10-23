// const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api';
const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || '';

class ApiService {
  // GET 요청
  async get(endpoint, authRequired = true) {
    try {
      const headers = { 'Content-Type': 'application/json' };
      if (authRequired) {
        const token = localStorage.getItem('userJwtToken');
        if (token) {
          headers['Authorization'] = `Bearer ${token}`;
        }
      }
      console.log(endpoint);
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'GET',
        headers: headers,
      });
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      return await response.json();
    } catch (error) {
      console.error('API GET 요청 실패:', error);
      throw error;
    }
  }

  // POST 요청
  async post(endpoint, data, extraHeaders = {}) {
    try {
      const headers = { 'Content-Type': 'application/json', ...extraHeaders };
      const token = localStorage.getItem('userJwtToken');
      if (token) {
        headers['Authorization'] = `Bearer ${token}`;
      }
      console.log(headers);
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'POST',
        headers: headers,
        body: JSON.stringify(data)
      });
      
      const responseData = await response.json(); 

      if (!response.ok) {
        const errorMessage = responseData.error?.message || responseData.meta?.message || `HTTP error! status: ${response.status}`;
        throw new Error(errorMessage);
      }
      
      return responseData;
    } catch (error) {
      console.error('API POST 요청 실패:', error);
      throw error;
    }
  }

  // PUT 요청
  async put(endpoint, data, extraHeaders = {}) {
    try {
      const headers = { 
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('userJwtToken')}`,
          ...extraHeaders };
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'PUT',
        headers: headers,
        body: JSON.stringify(data)
      });
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      return await response.json();
    } catch (error) {
      console.error('API PUT 요청 실패:', error);
      throw error;
    }
  }

  // PATCH 요청
  async patch(endpoint, data, extraHeaders = {}) {
    try {
      const headers = { 
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('userJwtToken')}`,
          ...extraHeaders };
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'PATCH',
        headers: headers,
        body: JSON.stringify(data)
      });
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      return await response.json();
    } catch (error) {
      console.error('API PATCH 요청 실패:', error);
      throw error;
    }
  }

  // DELETE 요청
  async delete(endpoint) {
    try {
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('userJwtToken')}`
        }
      });
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      return await response.json();
    } catch (error) {
      console.error('API DELETE 요청 실패:', error);
      throw error;
    }
  }
}

export default new ApiService();

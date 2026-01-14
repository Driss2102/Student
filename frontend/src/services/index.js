import api from './api';

export const authService = {
  login: async (credentials) => {
    const response = await api.post('/auth/login', credentials);
    return response.data;
  },

  register: async (userData) => {
    const response = await api.post('/auth/register', userData);
    return response.data;
  },
};

export const userService = {
  getAll: async () => {
    const response = await api.get('/users');
    return response.data;
  },

  getById: async (id) => {
    const response = await api.get(`/users/${id}`);
    return response.data;
  },

  getByRole: async (role) => {
    const response = await api.get(`/users/role/${role}`);
    return response.data;
  },

  getStudents: async () => {
    const response = await api.get('/users/students');
    return response.data;
  },

  getTeachers: async () => {
    const response = await api.get('/users/teachers');
    return response.data;
  },

  getTeachersByDepartment: async (departmentId) => {
    const response = await api.get(`/users/teachers/department/${departmentId}`);
    return response.data;
  },

  create: async (userData) => {
    const response = await api.post('/users', userData);
    return response.data;
  },

  update: async (id, userData) => {
    const response = await api.put(`/users/${id}`, userData);
    return response.data;
  },

  delete: async (id) => {
    await api.delete(`/users/${id}`);
  },
};

export const filiereService = {
  getAll: async () => {
    const response = await api.get('/filieres');
    return response.data;
  },

  getById: async (id) => {
    const response = await api.get(`/filieres/${id}`);
    return response.data;
  },

  create: async (filiereData) => {
    const response = await api.post('/filieres', filiereData);
    return response.data;
  },

  update: async (id, filiereData) => {
    const response = await api.put(`/filieres/${id}`, filiereData);
    return response.data;
  },

  delete: async (id) => {
    await api.delete(`/filieres/${id}`);
  },
};

export const internshipService = {
  getAll: async () => {
    const response = await api.get('/internships');
    return response.data;
  },

  getById: async (id) => {
    const response = await api.get(`/internships/${id}`);
    return response.data;
  },

  getMy: async () => {
    const response = await api.get('/internships/my');
    return response.data;
  },

  getSupervised: async () => {
    const response = await api.get('/internships/supervised');
    return response.data;
  },

  getDepartment: async () => {
    const response = await api.get('/internships/department');
    return response.data;
  },

  getPending: async () => {
    const response = await api.get('/internships/pending');
    return response.data;
  },

  getByStatus: async (status) => {
    const response = await api.get(`/internships/status/${status}`);
    return response.data;
  },

  search: async (params) => {
    const response = await api.get('/internships/search', { params });
    return response.data;
  },

  create: async (internshipData) => {
    const response = await api.post('/internships', internshipData);
    return response.data;
  },

  update: async (id, internshipData) => {
    const response = await api.put(`/internships/${id}`, internshipData);
    return response.data;
  },

  submit: async (id) => {
    const response = await api.post(`/internships/${id}/submit`);
    return response.data;
  },

  validate: async (id, validationData) => {
    const response = await api.post(`/internships/${id}/validate`, validationData);
    return response.data;
  },

  refuse: async (id, refusalData) => {
    const response = await api.post(`/internships/${id}/refuse`, refusalData);
    return response.data;
  },

  reassignSupervisor: async (id, supervisorId) => {
    const response = await api.patch(`/internships/${id}/supervisor?supervisorId=${supervisorId}`);
    return response.data;
  },

  forceStatusChange: async (id, status) => {
    const response = await api.patch(`/internships/${id}/status?status=${status}`);
    return response.data;
  },

  delete: async (id) => {
    await api.delete(`/internships/${id}`);
  },

  uploadReport: async (id, file) => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await api.post(`/internships/${id}/report`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  downloadReport: async (id) => {
    const response = await api.get(`/internships/${id}/report`, {
      responseType: 'blob',
    });
    return response.data;
  },

  deleteReport: async (id) => {
    await api.delete(`/internships/${id}/report`);
  },
};

export const statsService = {
  getStats: async () => {
    const response = await api.get('/stats');
    return response.data;
  },
};

export const attestationService = {
  getTemplateUrl: () => {
    return `${api.defaults.baseURL}/attestation/template`;
  },
  
  getDownloadUrl: () => {
    return `${api.defaults.baseURL}/attestation/download`;
  },
  
  openTemplate: () => {
    window.open(`${api.defaults.baseURL}/attestation/template`, '_blank');
  },
  
  downloadTemplate: () => {
    const link = document.createElement('a');
    link.href = `${api.defaults.baseURL}/attestation/download`;
    link.download = 'attestation-stage-template.html';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  },
};

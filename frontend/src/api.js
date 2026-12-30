import axios from 'axios';
export const api=axios.create({baseURL:import.meta.env.VITE_API_URL||'http://localhost:8080/api'});
let token=null;
export function setToken(value){token=value;api.defaults.headers.common.Authorization=value?`Bearer ${value}`:undefined;}
api.interceptors.response.use(r=>r,e=>{const message=e.response?.data?.error||e.message||'Request failed';return Promise.reject(new Error(message));});

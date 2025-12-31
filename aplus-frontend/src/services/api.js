import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api', // 指向 Spring Boot 后端
    timeout: 300000
});

export default api;
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
});

export const setToken = (token) => {
  api.defaults.headers.common["Authorization"] = `Bearer ${token}`;
};

export default api;
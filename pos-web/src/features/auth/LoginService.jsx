import apiClient from "../../lib/apiClient";

export async function login(payload) {
  const response = await apiClient.post(
    `/auth/login`,
    payload
  );
  

  localStorage.setItem(
    "token",
    response.data.token
  );

  return response.data;
}
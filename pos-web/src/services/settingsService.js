
import apiClient from "../lib/apiClient";

export async function getStoreSettings() {
  const response = await apiClient.get("/settings/store");
  return response.data;
}

export async function updateStoreSettings(data) {
  const response = await apiClient.put("/settings/store", data);
  return response.data;
}

export async function getMyProfile() {
  const response = await apiClient.get("/users/me");
  return response.data;
}

export async function updateMyProfile(data) {
  const response = await apiClient.patch("/users/me", data);
  return response.data;
}

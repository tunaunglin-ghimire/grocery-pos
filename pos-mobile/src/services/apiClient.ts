import axios from "axios";

const baseURL = process.env.EXPO_PUBLIC_API_URL;

if (!baseURL) {
  console.warn("EXPO_PUBLIC_API_URL is missing. Configure your .env file.");
}

export const apiClient = axios.create({
  baseURL: baseURL || "http://192.168.0.198:8080/api",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
  },
});

export function getApiError(error: unknown): string {
  if (axios.isAxiosError(error)) {
    if (error.code === "ECONNABORTED") {
      return "The server took too long to respond.";
    }

    if (!error.response) {
      return (
        "Cannot connect to the server. Check Wi-Fi and the API address." +
        error.response
      );
    }

    if (error.response.status === 404) {
      return "Product not found, or the API endpoint does not exist.";
    }

    if (error.response.status === 409) {
      return "A product with this barcode already exists.";
    }

    const message = error.response.data?.message;

    return typeof message === "string"
      ? message
      : `Server error: ${error.response.status}`;
  }

  return error instanceof Error
    ? error.message
    : "An unexpected error occurred.";
}

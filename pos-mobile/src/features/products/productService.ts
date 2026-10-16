import { apiClient } from "../../services/apiClient";
import { ProductRequest, ProductResponse } from "../../types/product";

export const productService = {
  async getByBarcode(barcode: string): Promise<ProductResponse> {
    const response = await apiClient.get(
      `/products/barcode/${encodeURIComponent(barcode)}`,
    );
    return response.data;
  },
  async getById(id: string): Promise<ProductResponse> {
    const response = await apiClient.get<ProductResponse>(
      `/products/${encodeURIComponent(id)}`,
    );
    return response.data;
  },
  async getAll(): Promise<ProductResponse[]> {
    const response = await apiClient.get<ProductResponse[]>("/products");
    return response.data;
  },
  async create(data: ProductRequest): Promise<ProductResponse> {
    const response = await apiClient.post("/products", data);
    return response.data;
  },
  async update(id: number, data: ProductRequest): Promise<ProductResponse> {
    const response = await apiClient.put(
      `/products/${encodeURIComponent(id)}`,
      data,
    );
    return response.data;
  },
};

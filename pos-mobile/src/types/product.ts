export interface ProductRequest {
  name: string;
  barcode: string;
  category: string;
  costPrice: number;
  sellingPrice: number;
  stockQuantity: number;
  imageUrl?: string;
}

export interface ProductResponse {
  id: number;
  name: string;
  barcode: string;
  category: string;
  costPrice: number;
  sellingPrice: number;
  stockQuantity: number;
  imageUrl?: string;
  createdAt: string;
}

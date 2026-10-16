import { Stack, useLocalSearchParams, useRouter } from "expo-router";
import { useEffect, useState } from "react";
import { ActivityIndicator, Alert, Text, View } from "react-native";

import ProductForm from "../../src/components/ProductForm";
import { productService } from "../../src/features/products/productService";
import { getApiError } from "../../src/services/apiClient";
import type { ProductRequest, ProductResponse } from "../../src/types/product";

export default function ProductScreen() {
  const { id, barcode } = useLocalSearchParams<{
    id: string;
    barcode?: string;
  }>();

  const router = useRouter();
  const isNew = id === "new";
  const [product, setProduct] = useState<ProductResponse | undefined>();
  const [loading, setLoading] = useState(!isNew);
  const [loadError, setLoadError] = useState("");

  useEffect(() => {
    if (isNew) return;

    let active = true;

    async function loadProduct() {
      try {
        const result = await productService.getById(id);

        if (active) {
          setProduct(result);
        }
      } catch (error) {
        if (active) {
          setLoadError(getApiError(error));
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    loadProduct();

    return () => {
      active = false;
    };
  }, [id, isNew]);

  async function handleSave(payload: ProductRequest) {
    try {
      if (isNew) {
        await productService.create(payload);

        Alert.alert("Success", "Product created successfully.");
      } else {
        const parsedId = parseInt(id);
        await productService.update(parsedId, payload);

        Alert.alert("Success", "Product updated successfully.");
      }

      router.replace("/(tabs)/products");
    } catch (error) {
      Alert.alert("Save failed", getApiError(error));
      throw error;
    }
  }

  if (loading) {
    return (
      <View style={{ flex: 1, justifyContent: "center" }}>
        <ActivityIndicator size="large" />
      </View>
    );
  }

  if (!isNew && (!product || loadError)) {
    return (
      <View style={{ flex: 1, justifyContent: "center", padding: 24 }}>
        <Stack.Screen options={{ title: "Product Error" }} />
        <Text style={{ fontSize: 17, marginBottom: 12 }}>
          {loadError || "Product not found."}
        </Text>
        <Text onPress={() => router.back()} style={{ color: "#2563eb" }}>
          Go back
        </Text>
      </View>
    );
  }

  return (
    <>
      <Stack.Screen
        options={{
          title: isNew ? "Add Product" : "Update Product",
        }}
      />

      <ProductForm
        key={isNew ? `new-${barcode ?? ""}` : String(product!.id)}
        initialProduct={product}
        barcode={typeof barcode === "string" ? barcode : ""}
        onSave={handleSave}
        onCancel={() => router.back()}
      />
    </>
  );
}

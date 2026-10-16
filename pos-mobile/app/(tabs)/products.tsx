import { useFocusEffect, useRouter } from "expo-router";
import { useCallback, useState } from "react";
import {
  ActivityIndicator,
  FlatList,
  RefreshControl,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from "react-native";

import { productService } from "../../src/features/products/productService";
import { getApiError } from "../../src/services/apiClient";
import type { ProductResponse } from "../../src/types/product";

export default function ProductsScreen() {
  const router = useRouter();

  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const loadProducts = useCallback(async (refresh = false) => {
    if (refresh) {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const result = await productService.getAll();
      setProducts(result);
      setError("");
    } catch (e) {
      setError(getApiError(e));
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      loadProducts();
    }, [loadProducts]),
  );

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" />
        <Text>Loading products...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      {error ? (
        <TouchableOpacity style={styles.error} onPress={() => loadProducts()}>
          <Text style={styles.errorText}>{error}</Text>
          <Text style={styles.retry}>Tap to retry</Text>
        </TouchableOpacity>
      ) : null}

      <Text style={styles.count}>Products: {products.length}</Text>

      <FlatList
        data={products}
        keyExtractor={(item) => String(item.id)}
        refreshControl={
          <RefreshControl
            refreshing={refreshing}
            onRefresh={() => loadProducts(true)}
          />
        }
        contentContainerStyle={{ paddingBottom: 24 }}
        ListEmptyComponent={
          <Text style={styles.empty}>No products found.</Text>
        }
        renderItem={({ item }) => (
          <TouchableOpacity
            style={styles.card}
            onPress={() => router.push(`/product/${item.id}` as never)}
          >
            <View style={{ flex: 1 }}>
              <Text style={styles.name}>{item.name}</Text>
              <Text style={styles.barcode}>Barcode: {item.barcode}</Text>
              <Text style={styles.stock}>Stock: {item.stockQuantity}</Text>
            </View>

            <View style={styles.priceContainer}>
              <Text style={styles.price}>
                {item.costPrice.toLocaleString()}
              </Text>
              <Text style={styles.edit}>Edit ›</Text>
            </View>

            <View style={styles.priceContainer}>
              <Text style={styles.price}>
                {item.sellingPrice.toLocaleString()}
              </Text>
              <Text style={styles.edit}>Edit ›</Text>
            </View>
          </TouchableOpacity>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 16,
    backgroundColor: "#f8fafc",
  },
  center: {
    flex: 1,
    justifyContent: "center",
    alignItems: "center",
    gap: 12,
  },
  count: {
    fontSize: 16,
    fontWeight: "700",
    marginBottom: 12,
  },
  card: {
    backgroundColor: "#fff",
    borderRadius: 12,
    borderWidth: 1,
    borderColor: "#e2e8f0",
    padding: 15,
    marginBottom: 10,
    flexDirection: "row",
    alignItems: "center",
    gap: 12,
  },
  name: {
    fontSize: 16,
    fontWeight: "700",
    color: "#0f172a",
  },
  barcode: {
    marginTop: 5,
    color: "#64748b",
    fontSize: 12,
  },
  stock: {
    marginTop: 4,
    color: "#475569",
  },
  priceContainer: {
    alignItems: "flex-end",
  },
  price: {
    fontSize: 16,
    fontWeight: "700",
  },
  edit: {
    marginTop: 8,
    color: "#2563eb",
  },
  empty: {
    textAlign: "center",
    padding: 32,
    color: "#64748b",
  },
  error: {
    padding: 12,
    backgroundColor: "#fee2e2",
    borderRadius: 8,
    marginBottom: 12,
  },
  errorText: {
    color: "#991b1b",
  },
  retry: {
    marginTop: 4,
    color: "#1d4ed8",
  },
});

import { useFocusEffect, useRouter } from "expo-router";
import { Package, RefreshCw } from "lucide-react-native";
import { useCallback, useState } from "react";
import {
  ActivityIndicator,
  FlatList,
  RefreshControl,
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

  // Loading screen
  if (loading) {
    return (
      <View className="flex-1 items-center justify-center bg-slate-50">
        <ActivityIndicator size="large" color="#2563eb" />
        <Text className="mt-4 text-sm font-medium text-slate-500">
          Loading your inventory...
        </Text>
      </View>
    );
  }

  return (
    <View className="flex-1 bg-slate-50">
      {/* Page header */}
      <View className="px-5 pb-5 pt-6 mt-6">
        <Text className="text-sm font-bold uppercase tracking-widest text-blue-600">
          INVENTORY MANAGEMENT
        </Text>

        <Text className="mt-2 text-3xl font-extrabold text-slate-900">
          Products
        </Text>

        <Text className="mt-2 text-sm leading-5 text-slate-500">
          View product details, prices, and available stock.
        </Text>

        {/* Inventory summary */}
        <View className="mt-5 flex-row items-center rounded-2xl border border-slate-200 bg-white p-4">
          <View className="h-12 w-12 items-center justify-center rounded-xl bg-blue-50">
            <Package size={18} color="#2563eb" strokeWidth={2} />
          </View>

          <View className="ml-4 flex-1">
            <Text className="text-sm font-medium text-slate-500">
              Total products
            </Text>
            <Text className="mt-1 text-2xl font-extrabold text-slate-900">
              {products.length.toLocaleString()}
            </Text>
          </View>

          <TouchableOpacity
            accessibilityRole="button"
            onPress={() => loadProducts(true)}
            disabled={refreshing}
            className="rounded-xl bg-slate-100 px-3 py-2"
          >
            <RefreshCw size={18} color="#2563eb" strokeWidth={2} />
            <Text className="text-sm font-bold text-slate-700">Refresh</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* Error message */}
      {error ? (
        <TouchableOpacity
          accessibilityRole="button"
          onPress={() => loadProducts()}
          className="mx-5 mb-4 rounded-xl border border-red-200 bg-red-50 p-4"
        >
          <Text className="font-bold text-red-800">
            Unable to load products
          </Text>
          <Text className="mt-1 text-sm leading-5 text-red-700">{error}</Text>
          <Text className="mt-3 text-sm font-bold text-blue-700">
            Tap here to retry
          </Text>
        </TouchableOpacity>
      ) : null}

      {/* List heading */}
      <View className="flex-row items-center justify-between px-5 pb-3">
        <Text className="text-lg font-bold text-slate-900">All products</Text>

        <Text className="text-xs font-medium text-slate-500">
          Pull down to refresh
        </Text>
      </View>

      {/* Product list */}
      <FlatList
        className="flex-1"
        data={products}
        keyExtractor={(item) => String(item.id)}
        refreshControl={
          <RefreshControl
            refreshing={refreshing}
            onRefresh={() => loadProducts(true)}
            colors={["#2563eb"]}
            tintColor="#2563eb"
          />
        }
        contentContainerClassName="px-5 pb-8"
        ItemSeparatorComponent={() => <View className="h-3" />}
        ListEmptyComponent={
          <View className="items-center rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-10">
            <View className="h-14 w-14 items-center justify-center rounded-2xl bg-slate-100">
              <Text className="text-2xl text-slate-500">□</Text>
            </View>

            <Text className="mt-4 text-base font-bold text-slate-800">
              No products found
            </Text>

            <Text className="mt-2 text-center text-sm leading-5 text-slate-500">
              Your inventory is empty, or no products could be loaded.
            </Text>
          </View>
        }
        renderItem={({ item }) => (
          <TouchableOpacity
            accessibilityRole="button"
            accessibilityLabel={`Edit ${item.name}`}
            activeOpacity={0.75}
            onPress={() => router.push(`/product/${item.id}` as never)}
            className="rounded-2xl border border-slate-200 bg-white p-4"
          >
            {/* Product information */}
            <View className="flex-row items-start">
              <View className="mr-3 h-12 w-12 items-center justify-center rounded-xl bg-blue-50">
                <Text className="text-xl font-extrabold text-blue-600">
                  {item.name?.charAt(0)?.toUpperCase() || "P"}
                </Text>
              </View>

              <View className="flex-1">
                <Text
                  numberOfLines={2}
                  className="text-base font-bold text-slate-900"
                >
                  {item.name}
                </Text>

                <Text numberOfLines={1} className="mt-1 text-xs text-slate-500">
                  Barcode: {item.barcode || "Not assigned"}
                </Text>
              </View>

              <View className="ml-2 rounded-full bg-slate-100 px-3 py-1">
                <Text className="text-xs font-bold text-slate-700">
                  ID {item.id}
                </Text>
              </View>
            </View>

            {/* Stock information */}
            <View className="mt-4 flex-row items-center justify-between rounded-xl bg-slate-50 px-3 py-3">
              <Text className="text-sm font-medium text-slate-600">
                Available stock
              </Text>

              <Text className="text-sm font-extrabold text-slate-900">
                {item.stockQuantity}
              </Text>
            </View>

            {/* Prices */}
            <View className="mt-4 flex-row gap-3">
              <View className="flex-1 rounded-xl border border-slate-100 p-3">
                <Text className="text-xs font-medium text-slate-500">
                  Cost price
                </Text>
                <Text
                  numberOfLines={1}
                  adjustsFontSizeToFit
                  className="mt-2 text-base font-bold text-slate-700"
                >
                  {Number(item.costPrice).toLocaleString()}
                </Text>
              </View>

              <View className="flex-1 rounded-xl border border-emerald-100 bg-emerald-50 p-3">
                <Text className="text-xs font-medium text-emerald-700">
                  Selling price
                </Text>
                <Text
                  numberOfLines={1}
                  adjustsFontSizeToFit
                  className="mt-2 text-base font-extrabold text-emerald-800"
                >
                  {Number(item.sellingPrice).toLocaleString()}
                </Text>
              </View>
            </View>

            {/* Action hint */}
            <View className="mt-4 flex-row items-center justify-end">
              <Text className="text-sm font-bold text-blue-600">
                View / Edit
              </Text>
              <Text className="ml-2 text-lg text-blue-600">›</Text>
            </View>
          </TouchableOpacity>
        )}
      />
    </View>
  );
}

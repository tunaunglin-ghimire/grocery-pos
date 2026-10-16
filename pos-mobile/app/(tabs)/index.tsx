import { useRouter } from "expo-router";
import { useCallback, useState } from "react";
import {
    ActivityIndicator,
    Alert,
    StyleSheet,
    Text,
    TouchableOpacity,
    View,
} from "react-native";

import BarcodeScanner from "../../src/components/BarcodeScanner";
import { productService } from "../../src/features/products/productService";
import { getApiError } from "../../src/services/apiClient";

type Mode = "lookup" | "add" | "update";

export default function ScanScreen() {
  const router = useRouter();
  const [mode, setMode] = useState<Mode>("lookup");
  const [scanning, setScanning] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleScan = useCallback(
    async (barcode: string) => {
      setScanning(false);
      setLoading(true);

      try {
        if (mode === "add") {
          try {
            const existing = await productService.getByBarcode(barcode);

            Alert.alert(
              "Product already exists",
              `${existing.name} already uses this barcode.`,
              [
                { text: "Cancel" },
                {
                  text: "View",
                  onPress: () =>
                    router.push(`/product/${existing.id}` as never),
                },
              ],
            );
          } catch (error) {
            if (
              typeof error === "object" &&
              error !== null &&
              "response" in error &&
              (error as { response?: { status?: number } }).response?.status ===
                404
            ) {
              router.push({
                pathname: "/product/[id]",
                params: { id: "new", barcode },
              });
            } else {
              throw error;
            }
          }

          return;
        }

        const product = await productService.getByBarcode(barcode);

        if (mode === "lookup") {
          Alert.alert(
            product.name,
            `Barcode: ${product.barcode}\n` +
              `Cost Price: ${product.costPrice}\n` +
              `Selling Price: ${product.sellingPrice}\n` +
              `Stock: ${product.stockQuantity}`,
            [
              { text: "Close" },
              {
                text: "Details",
                onPress: () => router.push(`/product/${product.id}` as never),
              },
            ],
          );
        } else {
          router.push(`/product/${product.id}` as never);
        }
      } catch (error) {
        Alert.alert("Scan failed", getApiError(error), [
          { text: "Close" },
          {
            text: "Try Again",
            onPress: () => setScanning(true),
          },
        ]);
      } finally {
        setLoading(false);
      }
    },
    [mode, router],
  );

  if (scanning) {
    return (
      <BarcodeScanner onScan={handleScan} onCancel={() => setScanning(false)} />
    );
  }

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Grocery POS</Text>
      <Text style={styles.subtitle}>Scan and manage your store products.</Text>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>What would you like to do?</Text>

        <TouchableOpacity
          style={[styles.option, mode === "lookup" && styles.selected]}
          onPress={() => setMode("lookup")}
        >
          <Text style={styles.optionTitle}>Find Product</Text>
          <Text style={styles.optionDescription}>
            Scan to view price and stock.
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.option, mode === "add" && styles.selected]}
          onPress={() => setMode("add")}
        >
          <Text style={styles.optionTitle}>Add Product</Text>
          <Text style={styles.optionDescription}>
            Scan a new barcode and register a product.
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.option, mode === "update" && styles.selected]}
          onPress={() => setMode("update")}
        >
          <Text style={styles.optionTitle}>Update Product</Text>
          <Text style={styles.optionDescription}>
            Scan and edit an existing product.
          </Text>
        </TouchableOpacity>
      </View>

      <TouchableOpacity
        style={styles.scanButton}
        disabled={loading}
        onPress={() => setScanning(true)}
      >
        <Text style={styles.scanButtonText}>
          {loading ? "Please wait..." : "Scan Barcode"}
        </Text>
      </TouchableOpacity>

      {loading && <ActivityIndicator style={{ marginTop: 16 }} />}

      <Text style={styles.footer}>
        Make sure the backend server is running.
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#f8fafc",
    padding: 20,
    justifyContent: "center",
  },
  heading: {
    fontSize: 30,
    fontWeight: "800",
    color: "#0f172a",
  },
  subtitle: {
    fontSize: 15,
    color: "#64748b",
    marginTop: 6,
    marginBottom: 24,
  },
  card: {
    backgroundColor: "#fff",
    borderRadius: 16,
    padding: 16,
    gap: 12,
    borderWidth: 1,
    borderColor: "#e2e8f0",
  },
  sectionTitle: {
    fontSize: 17,
    fontWeight: "700",
    marginBottom: 4,
  },
  option: {
    borderWidth: 1,
    borderColor: "#e2e8f0",
    borderRadius: 12,
    padding: 14,
  },
  selected: {
    borderColor: "#2563eb",
    backgroundColor: "#eff6ff",
  },
  optionTitle: {
    fontSize: 16,
    fontWeight: "700",
    color: "#0f172a",
  },
  optionDescription: {
    marginTop: 4,
    color: "#64748b",
  },
  scanButton: {
    marginTop: 20,
    padding: 17,
    borderRadius: 12,
    alignItems: "center",
    backgroundColor: "#2563eb",
  },
  scanButtonText: {
    color: "#fff",
    fontSize: 17,
    fontWeight: "700",
  },
  footer: {
    textAlign: "center",
    marginTop: 18,
    color: "#64748b",
    fontSize: 12,
  },
});

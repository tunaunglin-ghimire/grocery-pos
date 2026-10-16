import { useState } from "react";
import {
    Alert,
    ScrollView,
    StyleSheet,
    Text,
    TextInput,
    TouchableOpacity,
    View,
} from "react-native";

import type { ProductRequest, ProductResponse } from "../types/product";

type Props = {
  initialProduct?: ProductResponse;
  barcode?: string;
  onSave: (payload: ProductRequest) => Promise<void>;
  onCancel: () => void;
};

export default function ProductForm({
  initialProduct,
  barcode = "",
  onSave,
  onCancel,
}: Props) {
  const [productBarcode, setProductBarcode] = useState(
    initialProduct?.barcode ?? barcode,
  );
  const [name, setName] = useState(initialProduct?.name ?? "");
  const [costPrice, setCostPrice] = useState(
    initialProduct ? String(initialProduct.costPrice) : "",
  );
  const [sellingPrice, setSellingPrice] = useState(
    initialProduct ? String(initialProduct.sellingPrice) : "",
  );
  const [stockQuantity, setStockQuantity] = useState(
    initialProduct ? String(initialProduct.stockQuantity) : "",
  );
  const [category, setCategory] = useState(initialProduct?.category ?? "");
  const [saving, setSaving] = useState(false);

  async function handleSave() {
    const parsedCostPrice = Number(costPrice);
    const parsedSellingPrice = Number(sellingPrice);

    const parsedStock = Number(stockQuantity);

    if (!productBarcode.trim()) {
      Alert.alert("Validation", "Barcode is required.");
      return;
    }

    if (!name.trim()) {
      Alert.alert("Validation", "Product name is required.");
      return;
    }

    if (
      !costPrice.trim() ||
      !Number.isFinite(parsedCostPrice) ||
      parsedCostPrice < 0
    ) {
      Alert.alert("Validation", "Enter a valid cost price.");
      return;
    }
    if (
      !sellingPrice.trim() ||
      !Number.isFinite(parsedSellingPrice) ||
      parsedSellingPrice < 0 ||
      parsedSellingPrice < parsedCostPrice
    ) {
      Alert.alert("Validation", "Enter a valid selling price.");
      return;
    }

    if (
      !stockQuantity.trim() ||
      !Number.isInteger(parsedStock) ||
      parsedStock < 0
    ) {
      Alert.alert(
        "Validation",
        "Stock quantity must be a non-negative whole number.",
      );
      return;
    }

    setSaving(true);

    try {
      await onSave({
        barcode: productBarcode.trim(),
        name: name.trim(),
        costPrice: parsedCostPrice,
        sellingPrice: parsedSellingPrice,
        stockQuantity: parsedStock,
        category: category.trim(),
      });
    } catch {
    } finally {
      setSaving(false);
    }
  }

  return (
    <ScrollView
      style={styles.container}
      contentContainerStyle={styles.content}
      keyboardShouldPersistTaps="handled"
    >
      <Text style={styles.heading}>
        {initialProduct ? "Update Product" : "Add Product"}
      </Text>

      <Text style={styles.label}>Barcode</Text>
      <TextInput
        style={styles.input}
        value={productBarcode}
        onChangeText={setProductBarcode}
        placeholder="Scan or enter barcode"
        keyboardType="number-pad"
      />

      <Text style={styles.label}>Product Name *</Text>
      <TextInput
        style={styles.input}
        value={name}
        onChangeText={setName}
        placeholder="e.g. Instant Coffee"
      />

      <Text style={styles.label}>Cost Price *</Text>
      <TextInput
        style={styles.input}
        value={costPrice}
        onChangeText={setCostPrice}
        placeholder="e.g. 2500"
        keyboardType="decimal-pad"
      />

      <Text style={styles.label}>Selling Price *</Text>
      <TextInput
        style={styles.input}
        value={sellingPrice}
        onChangeText={setSellingPrice}
        placeholder="e.g. 2500"
        keyboardType="decimal-pad"
      />

      <Text style={styles.label}>Stock Quantity *</Text>
      <TextInput
        style={styles.input}
        value={stockQuantity}
        onChangeText={setStockQuantity}
        placeholder="e.g. 20"
        keyboardType="number-pad"
      />

      <Text style={styles.label}>Category</Text>
      <TextInput
        style={styles.input}
        value={category}
        onChangeText={setCategory}
        placeholder="e.g. Beverages"
      />

      <TouchableOpacity
        style={[styles.saveButton, saving && styles.disabled]}
        disabled={saving}
        onPress={handleSave}
      >
        <Text style={styles.saveText}>
          {saving
            ? "Saving..."
            : initialProduct
              ? "Save Changes"
              : "Create Product"}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity
        style={styles.cancelButton}
        disabled={saving}
        onPress={onCancel}
      >
        <Text style={styles.cancelText}>Cancel</Text>
      </TouchableOpacity>

      <View style={{ height: 24 }} />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#f8fafc",
  },
  content: {
    padding: 20,
    gap: 8,
  },
  heading: {
    fontSize: 25,
    fontWeight: "700",
    marginBottom: 16,
    color: "#0f172a",
  },
  label: {
    fontWeight: "600",
    color: "#334155",
    marginTop: 8,
  },
  input: {
    backgroundColor: "#fff",
    borderWidth: 1,
    borderColor: "#cbd5e1",
    borderRadius: 10,
    padding: 13,
    fontSize: 16,
  },
  saveButton: {
    backgroundColor: "#2563eb",
    padding: 16,
    alignItems: "center",
    borderRadius: 10,
    marginTop: 20,
  },
  disabled: {
    opacity: 0.6,
  },
  saveText: {
    color: "#fff",
    fontSize: 16,
    fontWeight: "700",
  },
  cancelButton: {
    padding: 14,
    alignItems: "center",
  },
  cancelText: {
    color: "#475569",
    fontWeight: "600",
  },
});

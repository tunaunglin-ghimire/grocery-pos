
import { useEffect, useState } from "react";
import { X } from "lucide-react";

const emptyProduct = {
  name: "",
  barcode: "",
  category: "",
  costPrice: "",
  sellingPrice: "",
  stockQuantity: "",
  imageUrl: "",
};

const inputClass =
  "w-full rounded-xl border border-gray-200 bg-white px-3.5 py-2.5 text-sm text-gray-900 outline-none transition focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white";

export default function ProductForm({
  product,
  onClose,
  onSubmit,
  submitting,
}) {
  const [form, setForm] = useState(emptyProduct);
  const [error, setError] = useState("");

  useEffect(() => {
    setForm(
      product
        ? {
            name: product.name ?? "",
            barcode: product.barcode ?? "",
            category: product.category ?? "",
            costPrice: String(product.costPrice ?? ""),
            sellingPrice: String(product.sellingPrice ?? ""),
            stockQuantity: String(product.stockQuantity ?? ""),
            imageUrl: product.imageUrl ?? "",
          }
        : emptyProduct
    );
    setError("");
  }, [product]);

  function updateField(event) {
    setForm((current) => ({
      ...current,
      [event.target.name]: event.target.value,
    }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");

    if (!form.name.trim()) {
      setError("Enter a product name.");
      return;
    }

    if (!form.barcode.trim()) {
      setError("Enter a barcode or product code.");
      return;
    }

    const costPrice = Number(form.costPrice);
    const sellingPrice = Number(form.sellingPrice);
    const stockQuantity = Number(form.stockQuantity);

    if (
      form.costPrice === "" ||
      form.sellingPrice === "" ||
      form.stockQuantity === "" ||
      !Number.isFinite(costPrice) ||
      !Number.isFinite(sellingPrice) ||
      !Number.isFinite(stockQuantity) ||
      costPrice < 0 ||
      sellingPrice < 0 ||
      stockQuantity < 0
    ) {
      setError("Enter valid, non-negative prices and stock quantities.");
      return;
    }

    const payload = {
      name: form.name.trim(),
      barcode: form.barcode.trim(),
      category: form.category.trim(),
      costPrice,
      sellingPrice,
      stockQuantity,
      imageUrl: form.imageUrl.trim() || null,
    };

    try {
      await onSubmit(payload);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Could not save the product. Check the data and try again."
      );
    }
  }

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center bg-gray-950/50 p-3 sm:p-6"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget && !submitting) onClose();
      }}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="product-form-title"
        className="max-h-[92vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white shadow-2xl dark:bg-gray-950"
      >
        <div className="sticky top-0 z-10 flex items-center justify-between border-b border-gray-100 bg-white px-5 py-4 dark:border-gray-800 dark:bg-gray-950 sm:px-7">
          <div>
            <h2
              id="product-form-title"
              className="text-lg font-bold text-gray-900 dark:text-white"
            >
              {product ? "Edit product" : "Add product"}
            </h2>
            <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
              Enter product details in English or Burmese.
            </p>
          </div>

          <button
            type="button"
            onClick={onClose}
            disabled={submitting}
            aria-label="Close form"
            className="rounded-lg p-2 text-gray-500 hover:bg-gray-100 disabled:opacity-50 dark:hover:bg-gray-800"
          >
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5 p-5 sm:p-7">
          <div className="grid gap-5 sm:grid-cols-2">
            <label className="block sm:col-span-2">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Product name *
              </span>
              <input
                autoFocus
                required
                maxLength={200}
                name="name"
                value={form.name}
                onChange={updateField}
                placeholder="e.g. မြန်မာလက်ဖက်ရည်"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Barcode *
              </span>
              <input
                required
                maxLength={100}
                name="barcode"
                value={form.barcode}
                onChange={updateField}
                placeholder="Scan or enter barcode"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Category
              </span>
              <input
                maxLength={100}
                name="category"
                value={form.category}
                onChange={updateField}
                placeholder="e.g. အစားအသောက်"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Cost price (MMK) *
              </span>
              <input
                required
                type="number"
                min="0"
                step="0.01"
                name="costPrice"
                value={form.costPrice}
                onChange={updateField}
                placeholder="4000"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Selling price (MMK) *
              </span>
              <input
                required
                type="number"
                min="0"
                step="0.01"
                name="sellingPrice"
                value={form.sellingPrice}
                onChange={updateField}
                placeholder="4500"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Stock quantity *
              </span>
              <input
                required
                type="number"
                min="0"
                step="0.001"
                name="stockQuantity"
                value={form.stockQuantity}
                onChange={updateField}
                placeholder="20"
                className={`${inputClass} mt-2`}
              />
            </label>

            <label className="block">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
                Image URL
              </span>
              <input
                type="url"
                name="imageUrl"
                value={form.imageUrl}
                onChange={updateField}
                placeholder="https://..."
                className={`${inputClass} mt-2`}
              />
            </label>
          </div>

          {error && (
            <p
              role="alert"
              className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700 dark:bg-red-950 dark:text-red-300"
            >
              {error}
            </p>
          )}

          <div className="flex flex-col-reverse gap-3 border-t border-gray-100 pt-5 dark:border-gray-800 sm:flex-row sm:justify-end">
            <button
              type="button"
              onClick={onClose}
              disabled={submitting}
              className="rounded-xl border border-gray-200 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50 disabled:opacity-50 dark:border-gray-700 dark:text-gray-200 dark:hover:bg-gray-900"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={submitting}
              className="rounded-xl bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {submitting
                ? "Saving..."
                : product
                  ? "Save changes"
                  : "Create product"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}


import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Plus,
  Search,
  RefreshCw,
  Package,
  X,
  Download,
  FileSpreadsheet,
  FileUp
} from "lucide-react";
import {
  createProduct,
  deleteProduct,
  getProducts,
  updateProduct,
} from "./productService";
import {
    exportProducts,downloadProductTemplate,
} from "./productImportExport"
import ProductForm from "./components/ProductForm";
import ProductTable from "./components/ProductTable";
import ProductStats from "./components/ProductStats";
import BulkImportDialog from "./components/BulkImportDialog";

export default function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("all");
  const [formProduct, setFormProduct] = useState(undefined);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [importOpen,setImportOpen] = useState(false);

  const loadProducts = useCallback(async () => {
    setLoading(true);
    setError("");

    try {
      const data = await getProducts();
      setProducts(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load products. Check that Spring Boot is running."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  const categories = useMemo(
    () =>
      [...new Set(
        products.map((product) => product.category?.trim()).filter(Boolean)
      )].sort((a, b) => a.localeCompare(b)),
    [products]
  );

  const filteredProducts = useMemo(() => {
    const query = search.trim().toLocaleLowerCase();

    return products.filter((product) => {
      const matchesSearch = [
        product.name,
        product.barcode,
        product.category,
      ].some((value) =>
        String(value ?? "").toLocaleLowerCase().includes(query)
      );

      const matchesCategory =
        category === "all" || product.category === category;

      return matchesSearch && matchesCategory;
    });
  }, [products, search, category]);

  async function handleSave(payload) {
    setSubmitting(true);
    setError("");
    setNotice("");

    try {
      if (formProduct) {
        await updateProduct(formProduct.id, payload);
        setNotice("Product updated successfully.");
      } else {
        await createProduct(payload);
        setNotice("Product created successfully.");
      }

      setFormProduct(undefined);
      await loadProducts();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Could not save the product. Check for duplicate barcodes and invalid fields."
      );
      throw err;
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(id) {
    setError("");
    setNotice("");

    try {
      await deleteProduct(id);
      setProducts((current) => current.filter((p) => p.id !== id));
      setNotice("Product deleted.");
    } catch (err) {
      setError(
        err.response?.data?.message || "Could not delete this product."
      );
      throw err;
    }
  }

  return (
    <div className="mx-auto max-w-[1600px] space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <div className="flex items-center gap-2 text-sm font-medium text-emerald-700 dark:text-emerald-400">
            <Package size={17} />
            Inventory management
          </div>
          <h1 className="mt-1 text-2xl font-bold tracking-tight text-gray-900 dark:text-white sm:text-3xl">
            Products
          </h1>
          <p className="mt-2 text-sm text-gray-500 dark:text-gray-400">
            Manage your grocery catalog, prices, barcodes, and stock.
          </p>
        </div>


        
<div className="flex flex-wrap items-center gap-2">

  <button
    type="button"
    onClick={() => exportProducts(filteredProducts, "xlsx")}
    className="inline-flex items-center gap-2 rounded-xl border
      border-slate-200 px-4 py-2.5 text-sm font-medium
      hover:bg-slate-50 dark:border-slate-700 dark:text-amber-50
      dark:hover:bg-slate-800"
  >
    <Download size={16} />
    Export Excel
  </button>

  <button
    type="button"
    onClick={() => exportProducts(filteredProducts, "csv")}
    className="inline-flex items-center gap-2 rounded-xl border
      border-slate-200 px-4 py-2.5 text-sm font-medium
      hover:bg-slate-50 dark:border-slate-700 dark:text-amber-50
      dark:hover:bg-slate-800"
  >
    <FileSpreadsheet size={16} />
    Export CSV
  </button>

  <button
    type="button"
    onClick={downloadProductTemplate}
    className="inline-flex items-center gap-2 rounded-xl border
      border-slate-200 px-4 py-2.5 text-sm font-medium
      hover:bg-slate-50 dark:border-slate-700 dark:text-amber-50
      dark:hover:bg-slate-800"
  >
    <Download size={16} />
    Template
  </button>

  <button
    type="button"
    onClick={() => setImportOpen(true)}
    className="inline-flex items-center gap-2 rounded-xl
      bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white
      hover:bg-blue-700"
  >
    <FileUp size={16} />
    Bulk Import
  </button>
            <button
          type="button"
          onClick={() => setFormProduct(null)}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-emerald-600 px-4 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-emerald-700 focus:outline-none focus:ring-4 focus:ring-emerald-500/20"
        >
          <Plus size={16} />
          Add product
        </button>
</div>

      </div>

      <ProductStats products={products} />

      {(error || notice) && (
        <div
          role={error ? "alert" : "status"}
          className={`flex items-start justify-between gap-3 rounded-xl border px-4 py-3 text-sm ${
            error
              ? "border-red-200 bg-red-50 text-red-700 dark:border-red-900 dark:bg-red-950 dark:text-red-300"
              : "border-emerald-200 bg-emerald-50 text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950 dark:text-emerald-300"
          }`}
        >
          <span>{error || notice}</span>
          <button
            type="button"
            onClick={() => {
              setError("");
              setNotice("");
            }}
            aria-label="Dismiss message"
          >
            <X size={17} />
          </button>
        </div>
      )}

      <section className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm dark:border-gray-800 dark:bg-gray-950">
        <div className="flex flex-col gap-4 border-b border-gray-100 p-4 dark:border-gray-800 sm:p-5 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <h2 className="font-semibold text-gray-900 dark:text-white">
              Product catalog
            </h2>
            <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
              {filteredProducts.length} of {products.length} products
            </p>
          </div>

          <div className="flex flex-col gap-3 sm:flex-row">
            <label className="flex h-10 min-w-0 items-center gap-2 rounded-xl border border-gray-200 bg-white px-3 focus-within:border-emerald-500 dark:border-gray-700 dark:bg-gray-900 sm:w-72">
              <Search size={17} className="shrink-0 text-gray-400" />
              <input
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search name, barcode..."
                aria-label="Search products by name, barcode, or category"
                className="min-w-0 flex-1 bg-transparent text-sm text-gray-900 outline-none placeholder:text-gray-400 dark:text-white"
              />
            </label>

            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              aria-label="Filter by category"
              className="h-10 rounded-xl border border-gray-200 bg-white px-3 text-sm text-gray-700 outline-none focus:border-emerald-500 dark:border-gray-700 dark:bg-gray-900 dark:text-gray-200"
            >
              <option value="all">All categories</option>
              {categories.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>

            <button
              type="button"
              onClick={loadProducts}
              disabled={loading}
              aria-label="Refresh products"
              className="inline-flex h-10 items-center justify-center gap-2 rounded-xl border border-gray-200 px-3 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50 dark:border-gray-700 dark:text-gray-200 dark:hover:bg-gray-900"
            >
              <RefreshCw size={16} className={loading ? "animate-spin" : ""} />
              <span className="sm:hidden">Refresh</span>
            </button>
          </div>
        </div>

        {loading ? (
          <div className="space-y-4 p-6">
            <div className="h-5 w-1/3 animate-pulse rounded bg-gray-100 dark:bg-gray-800" />
            <div className="h-12 animate-pulse rounded-xl bg-gray-50 dark:bg-gray-900" />
            <div className="h-12 animate-pulse rounded-xl bg-gray-50 dark:bg-gray-900" />
            <p className="text-sm text-gray-500 dark:text-gray-400">
              Loading products...
            </p>
          </div>
        ) : error && products.length === 0 ? (
          <div className="p-8 text-center">
            <p className="text-sm text-gray-600 dark:text-gray-300">
              Products could not be loaded.
            </p>
            <button
              type="button"
              onClick={loadProducts}
              className="mt-4 rounded-xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700"
            >
              Try again
            </button>
          </div>
        ) : (
          <ProductTable
            products={filteredProducts}
            onEdit={(product) => setFormProduct(product)}
            onDelete={handleDelete}
          />
        )}
      </section>

      {formProduct !== undefined && (
        <ProductForm
          product={formProduct}
          submitting={submitting}
          onClose={() => {
            if (!submitting) setFormProduct(undefined);
          }}
          onSubmit={handleSave}
        />
      )}
      {importOpen && (
        <BulkImportDialog
            existingProducts={products}
            onClose={() => setImportOpen(false)}
            onImported={async (count) => {
            setNotice(`Successfully imported ${count} products.`);
            setError("");
            await loadProducts();
            }}
        />
        )}
    </div>
  );
}

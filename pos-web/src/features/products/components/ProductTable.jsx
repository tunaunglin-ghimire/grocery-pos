
import { useState } from "react";
import { Edit2, Trash2, PackageSearch } from "lucide-react";

function formatMMK(value) {
  return `Ks ${Number(value || 0).toLocaleString("en-US", {
    maximumFractionDigits: 2,
  })}`;
}

export default function ProductTable({ products, onEdit, onDelete }) {
  const [deletingId, setDeletingId] = useState(null);

  async function handleDelete(product) {
    const confirmed = window.confirm(
      `Delete "${product.name}"? This action may affect product records.`
    );

    if (!confirmed) return;

    setDeletingId(product.id);

    try {
      await onDelete(product.id);
    } catch {
      // The parent page displays the API error.
    } finally {
      setDeletingId(null);
    }
  }

  if (products.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center px-5 py-16 text-center">
        <div className="rounded-2xl bg-gray-100 p-4 text-gray-500 dark:bg-gray-900 dark:text-gray-400">
          <PackageSearch size={30} />
        </div>
        <h3 className="mt-4 font-semibold text-gray-900 dark:text-white">
          No products found
        </h3>
        <p className="mt-1 max-w-sm text-sm text-gray-500 dark:text-gray-400">
          Try another search, or add a new product to your catalog.
        </p>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[900px] text-left text-sm">
        <thead className="bg-gray-50 text-xs uppercase tracking-wide text-gray-500 dark:bg-gray-900 dark:text-gray-400">
          <tr>
            <th className="px-5 py-4 font-semibold">Product</th>
            <th className="px-5 py-4 font-semibold">Barcode</th>
            <th className="px-5 py-4 font-semibold">Cost price</th>
            <th className="px-5 py-4 font-semibold">Selling price</th>
            <th className="px-5 py-4 font-semibold">Profit</th>
            <th className="px-5 py-4 font-semibold">Stock</th>
            <th className="px-5 py-4 font-semibold">Status</th>
            <th className="px-5 py-4 text-right font-semibold">Actions</th>
          </tr>
        </thead>

        <tbody className="divide-y divide-gray-100 dark:divide-gray-800">
          {products.map((product) => {
            const stock = Number(product.stockQuantity || 0);
            const status =
              stock <= 0
                ? "Out of stock"
                : stock <= 5
                  ? "Low stock"
                  : "In stock";

            const statusClass =
              stock <= 0
                ? "bg-red-50 text-red-700 dark:bg-red-950 dark:text-red-300"
                : stock <= 5
                  ? "bg-amber-50 text-amber-700 dark:bg-amber-950 dark:text-amber-300"
                  : "bg-emerald-50 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-300";

            return (
              <tr
                key={product.id}
                className="transition hover:bg-gray-50/80 dark:hover:bg-gray-900/60"
              >
                <td className="px-5 py-4">
                  <div className="flex items-center gap-3">
                    {product.imageUrl ? (
                      <img
                        src={product.imageUrl}
                        alt=""
                        loading="lazy"
                        className="h-11 w-11 shrink-0 rounded-xl border border-gray-100 object-cover dark:border-gray-800"
                      />
                    ) : (
                      <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-emerald-50 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-300">
                        <PackageSearch size={20} />
                      </div>
                    )}

                    <div className="min-w-0 max-w-[230px]">
                      <p
                        lang="my"
                        className="break-words font-semibold text-gray-900 dark:text-white"
                      >
                        {product.name}
                      </p>
                      <p
                        lang="my"
                        className="mt-1 break-words text-xs text-gray-500 dark:text-gray-400"
                      >
                        {product.category || "Uncategorized"}
                      </p>
                    </div>
                  </div>
                </td>

                <td className="px-5 py-4 font-mono text-xs text-gray-600 dark:text-gray-300">
                  {product.barcode}
                </td>

                <td className="whitespace-nowrap px-5 py-4 text-gray-600 dark:text-gray-300">
                  {formatMMK(product.costPrice)}
                </td>

                <td className="whitespace-nowrap px-5 py-4 font-semibold text-gray-900 dark:text-white">
                  {formatMMK(product.sellingPrice)}
                </td>

                <td className="whitespace-nowrap px-5 py-4 font-semibold text-gray-900 dark:text-white">
                  {formatMMK(-product.costPrice- product.sellingPrice)}
                </td>

                <td className="whitespace-nowrap px-5 py-4 text-gray-600 dark:text-gray-300">
                  {stock.toLocaleString()}
                </td>



                <td className="px-5 py-4">
                  <span className={`inline-flex whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium ${statusClass}`}>
                    {status}
                  </span>
                </td>

                <td className="px-5 py-4">
                  <div className="flex justify-end gap-1">
                    <button
                      type="button"
                      onClick={() => onEdit(product)}
                      aria-label={`Edit ${product.name}`}
                      className="rounded-lg p-2 text-gray-500 hover:bg-emerald-50 hover:text-emerald-700 dark:hover:bg-emerald-950 dark:hover:text-emerald-300"
                    >
                      <Edit2 size={17} />
                    </button>

                    <button
                      type="button"
                      onClick={() => handleDelete(product)}
                      disabled={deletingId === product.id}
                      aria-label={`Delete ${product.name}`}
                      className="rounded-lg p-2 text-gray-500 hover:bg-red-50 hover:text-red-700 disabled:opacity-50 dark:hover:bg-red-950 dark:hover:text-red-300"
                    >
                      <Trash2 size={17} />
                    </button>
                  </div>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

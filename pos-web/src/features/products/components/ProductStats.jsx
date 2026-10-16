
import { Package, Boxes, AlertTriangle } from "lucide-react";

export default function ProductStats({ products }) {
  const totalProducts = products.length;

  const totalStock = products.reduce(
    (sum, product) => sum + Number(product.stockQuantity || 0),
    0
  );

  const lowStock = products.filter(
    (product) => Number(product.stockQuantity || 0) <= 5
  ).length;

  const stats = [
    {
      title: "Total products",
      value: totalProducts.toLocaleString(),
      icon: Package,
    },
    {
      title: "Total stock units",
      value: totalStock.toLocaleString(undefined, {
        maximumFractionDigits: 3,
      }),
      icon: Boxes,
    },
    {
      title: "Low stock items",
      value: lowStock.toLocaleString(),
      icon: AlertTriangle,
    },
  ];

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      {stats.map(({ title, value, icon: Icon }) => (
        <div
          key={title}
          className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm dark:border-gray-800 dark:bg-gray-950"
        >
          <div className="flex items-center justify-between">
            <p className="text-sm font-medium text-gray-500 dark:text-gray-400">
              {title}
            </p>
            <div className="rounded-xl bg-emerald-50 p-2.5 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-300">
              <Icon size={20} />
            </div>
          </div>
          <p className="mt-4 text-2xl font-bold text-gray-900 dark:text-white">
            {value}
          </p>
        </div>
      ))}
    </div>
  );
}

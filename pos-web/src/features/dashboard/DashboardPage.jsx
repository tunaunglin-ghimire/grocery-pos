
import {
  Banknote,
  ShoppingBasket,
  Package,
  TriangleAlert,
  ArrowUpRight,
  ArrowDownRight,
  MoreHorizontal,
} from "lucide-react";

const stats = [
  {
    title: "Today's Sales",
    value: "Ks 245,000",
    change: "+12.8%",
    note: "vs. previous day",
    trend: "up",
    icon: Banknote,
  },
  {
    title: "Transactions",
    value: "48",
    change: "+8.2%",
    note: "vs. previous day",
    trend: "up",
    icon: ShoppingBasket,
  },
  {
    title: "Total Products",
    value: "326",
    change: "Product catalog",
    note: "All registered items",
    trend: "neutral",
    icon: Package,
  },
  {
    title: "Low Stock Items",
    value: "12",
    change: "Needs attention",
    note: "Review stock levels",
    trend: "down",
    icon: TriangleAlert,
  },
];

const recentSales = [
  { id: "S-1048", time: "10:42 AM", items: 4, payment: "Cash", total: "Ks 18,500", status: "Completed" },
  { id: "S-1047", time: "10:35 AM", items: 2, payment: "Cash", total: "Ks 7,000", status: "Completed" },
  { id: "S-1046", time: "10:21 AM", items: 6, payment: "Mobile Pay", total: "Ks 32,500", status: "Completed" },
  { id: "S-1045", time: "10:08 AM", items: 3, payment: "Cash", total: "Ks 12,000", status: "Completed" },
];

function StatCard({ stat }) {
  const Icon = stat.icon;

  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm shadow-gray-100/60">
      <div className="flex items-start justify-between gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-emerald-50 text-emerald-700">
          <Icon size={21} strokeWidth={1.8} />
        </div>

        <button
          type="button"
          aria-label={`More options for ${stat.title}`}
          className="rounded-lg p-1.5 text-gray-400 hover:bg-gray-100"
        >
          <MoreHorizontal size={19} />
        </button>
      </div>

      <p className="mt-4 text-sm font-medium text-gray-500">{stat.title}</p>
      <p className="mt-1 text-2xl font-bold tracking-tight text-gray-900">
        {stat.value}
      </p>

      <div className="mt-3 flex flex-wrap items-center gap-x-2 gap-y-1 text-xs">
        {stat.trend === "up" && (
          <span className="inline-flex items-center gap-0.5 font-semibold text-emerald-700">
            <ArrowUpRight size={14} />
            {stat.change}
          </span>
        )}

        {stat.trend === "down" && (
          <span className="inline-flex items-center gap-0.5 font-semibold text-amber-700">
            <ArrowDownRight size={14} />
            {stat.change}
          </span>
        )}

        {stat.trend === "neutral" && (
          <span className="font-medium text-gray-600">{stat.change}</span>
        )}

        <span className="text-gray-400">{stat.note}</span>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  return (
    <div className="space-y-7">
      <section className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <p className="text-sm font-medium text-emerald-700">
            Store overview
          </p>
          <h1 className="mt-1 text-2xl font-bold tracking-tight text-gray-900 sm:text-3xl">
            Welcome back!
          </h1>
          <p className="mt-2 text-sm text-gray-500">
            Here's what's happening with your store today.
          </p>
        </div>

        <div className="flex items-center gap-2 self-start rounded-xl border border-amber-200 bg-amber-50 px-3 py-2 text-xs font-medium text-amber-800 sm:self-auto">
          Demo data — not live sales
        </div>
      </section>

      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map((stat) => (
          <StatCard key={stat.title} stat={stat} />
        ))}
      </section>

      <section className="grid grid-cols-1 gap-6 xl:grid-cols-3">
        <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm shadow-gray-100/60 xl:col-span-2">
          <div className="flex flex-col justify-between gap-3 border-b border-gray-100 p-5 sm:flex-row sm:items-center">
            <div>
              <h2 className="font-semibold text-gray-900">Recent sales</h2>
              <p className="mt-1 text-sm text-gray-500">
                Latest transactions from your store
              </p>
            </div>

            <button
              type="button"
              onClick={() => window.location.assign("/sales")}
              className="text-left text-sm font-semibold text-emerald-700 hover:text-emerald-800 sm:text-right"
            >
              View sales →
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full min-w-[600px] text-left text-sm">
              <thead className="bg-gray-50 text-xs uppercase tracking-wide text-gray-500">
                <tr>
                  <th className="px-5 py-3 font-medium">Sale ID</th>
                  <th className="px-5 py-3 font-medium">Time</th>
                  <th className="px-5 py-3 font-medium">Items</th>
                  <th className="px-5 py-3 font-medium">Payment</th>
                  <th className="px-5 py-3 text-right font-medium">Total</th>
                  <th className="px-5 py-3 font-medium">Status</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-gray-100">
                {recentSales.map((sale) => (
                  <tr key={sale.id} className="hover:bg-gray-50/70">
                    <td className="whitespace-nowrap px-5 py-4 font-semibold text-gray-800">
                      {sale.id}
                    </td>
                    <td className="whitespace-nowrap px-5 py-4 text-gray-500">
                      {sale.time}
                    </td>
                    <td className="px-5 py-4 text-gray-600">{sale.items}</td>
                    <td className="whitespace-nowrap px-5 py-4 text-gray-600">
                      {sale.payment}
                    </td>
                    <td className="whitespace-nowrap px-5 py-4 text-right font-semibold text-gray-900">
                      {sale.total}
                    </td>
                    <td className="px-5 py-4">
                      <span className="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700">
                        {sale.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm shadow-gray-100/60">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="font-semibold text-gray-900">Stock alerts</h2>
              <p className="mt-1 text-sm text-gray-500">
                Items that may need restocking
              </p>
            </div>
            <TriangleAlert size={20} className="text-amber-600" />
          </div>

          <div className="mt-5 rounded-xl bg-amber-50 p-4">
            <p className="text-2xl font-bold text-amber-800">12 items</p>
            <p className="mt-1 text-sm text-amber-700">
              Have low or limited stock
            </p>
          </div>

          <div className="mt-5 space-y-4">
            {[
              { name: "Instant noodles", stock: "3 packs left" },
              { name: "Cooking oil", stock: "4 bottles left" },
              { name: "Drinking water", stock: "5 bottles left" },
            ].map((item) => (
              <div key={item.name} className="flex items-center gap-3">
                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-gray-100 text-gray-500">
                  <Package size={19} />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium text-gray-800">
                    {item.name}
                  </p>
                  <p className="mt-0.5 text-xs text-amber-700">{item.stock}</p>
                </div>
              </div>
            ))}
          </div>

          <button
            type="button"
            onClick={() => window.location.assign("/inventory")}
            className="mt-6 w-full rounded-xl border border-gray-200 px-4 py-2.5 text-sm font-semibold text-gray-700 transition hover:bg-gray-50"
          >
            Review inventory
          </button>
        </div>
      </section>
    </div>
  );
}

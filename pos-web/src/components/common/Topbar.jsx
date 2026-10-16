
import { useLocation } from "react-router-dom";
import { Menu, Search, Bell } from "lucide-react";

const pageTitles = {
  "/": "Dashboard",
  "/sales": "Sales & POS",
  "/products": "Products",
  "/inventory": "Inventory",
  "/categories": "Categories",
  "/customers": "Customers",
  "/reports": "Reports",
  "/settings": "Settings",
};

export default function Topbar({ onMenuClick }) {
  const { pathname } = useLocation();
  const title = pageTitles[pathname] ?? "Grocery POS";

  return (
    <header className="sticky top-0 z-30 flex h-20 items-center justify-between gap-4 border-b border-gray-200 bg-white/95 dark:border-gray-800 dark:bg-gray-950/95 px-4 backdrop-blur sm:px-6 lg:px-8">
      <div className="flex min-w-0 items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          aria-label="Open navigation"
          className="rounded-lg p-2 text-gray-600 hover:bg-gray-100 lg:hidden"
        >
          <Menu size={22} />
        </button>

        <div className="min-w-0">
          <h2 className="truncate text-lg font-bold text-gray-900 dark:text-white sm:text-xl">
            {title}
          </h2>
          <p className="hidden text-xs text-gray-500 sm:block">
            Manage your store with confidence
          </p>
        </div>
      </div>

      <div className="flex items-center gap-2 sm:gap-4">
        <label className="hidden h-10 w-64 items-center gap-2 rounded-xl border border-gray-200 bg-gray-50 px-3 md:flex">
          <Search size={17} className="shrink-0 text-gray-400" />
          <input
            type="search"
            placeholder="Search..."
            aria-label="Search"
            className="w-full bg-transparent text-sm outline-none placeholder:text-gray-400"
          />
          <span className="rounded border border-gray-200 bg-white px-1.5 py-0.5 text-xs text-gray-400">
            /
          </span>
        </label>

        <button
          type="button"
          aria-label="Notifications"
          className="relative rounded-xl p-2.5 text-gray-500 hover:bg-gray-100"
        >
          <Bell size={20} />
          <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-emerald-500 ring-2 ring-white" />
        </button>

        <div className="flex items-center gap-2 border-l border-gray-200 pl-3 sm:gap-3 sm:pl-4">
          <div className="flex h-9 w-9 items-center justify-center rounded-full bg-emerald-100 text-sm font-bold text-emerald-800">
            A
          </div>
          <div className="hidden sm:block">
            <p className="text-sm font-semibold text-gray-800 dark:text-white">Store Admin</p>
            <p className="text-xs text-gray-500">Administrator</p>
          </div>
        </div>
      </div>
    </header>
  );
}

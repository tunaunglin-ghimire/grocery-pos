import {
    X,
    Store,
    LayoutDashboard,
    ShoppingCart,
    Settings,
    Package,
    Boxes,
    Tags,
    Users,
    ChartNoAxesCombined

} from "lucide-react"
import { NavLink } from "react-router-dom"
const navigation = [
    {label : "Dashboard", path: "/", icon:LayoutDashboard, end:true},
    {label: "Sales / POS", path: "/sales", icon:ShoppingCart},
    { label: "Products", path: "/products", icon: Package },
    { label: "Inventory", path: "/inventory", icon: Boxes },
    { label: "Categories", path: "/categories", icon: Tags },
    { label: "Customers", path: "/customers", icon: Users },
    { label: "Reports", path: "/reports", icon: ChartNoAxesCombined },
]
export default function Sidebar(
    {mobileOpen, onClose}
){
    return(
        <>
        {mobileOpen && (
            <button 
            type="button" 
            aria-label="Close navigation overlay"
            onClick={onClose}
            className="fixed inset-0 z-40 bg-gray-950/40 lg:hidden"
             />
        )}
        <aside
            className={`fixed inset-y-0 left-0 z-50 flex w-64 flex-col border-r border-gray-200 bg-white dark:border-gray-800 dark:bg-gray-950 transition-transform duration-200 lg:static lg:z-auto lg:translate-x-0 ${mobileOpen ? "translate-x-0" : "-translate-x-full" }`}
        >
            <div className="flex h-20 items-center justify-between border-b border-gray-100 px-6">
                <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-600 text-white">
                        <Store size={22} />
                    </div>
                    <div>
                        <h1 className="text-base font-bold tracking-tight text-gray-900 dark:text-white">
                            Grocery POS
                        </h1>
                        <p className="text-xs text-gray-500">Store management</p>
                    </div>
                </div>

                <button 
                    type="button"
                    onClick={onClose}
                    aria-label="Close sidebar"
                    className="rounded-lg p-2 text-gray-500 hover:bg-gray-100 lg:hidden">
                        <X size={20} />
                </button>
            </div>

            <div className="px-4 pt-6">
                <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-gray-400">
                    Workspace
                </p>
                <nav className="space-y-1">
                    {
                        navigation.map(({label, path, icon:Icon, end})=>(
                            <NavLink
                                key={path}
                                to={path}
                                end={end}
                                onClick={onClose}
                                className={({ isActive }) =>
                                    `flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-medium transition ${
                                        isActive
                                        ? "bg-emerald-50 text-emerald-700"
                                        : "text-gray-600 hover:bg-gray-50 hover:text-gray-900"
                                    }`
                                }
                            >
                               <Icon size={19} strokeWidth={1.8}/>
                               <span>{label}</span> 
                            </NavLink>
                        ))
                    }
                </nav>
            </div>
        <div className="mt-auto p-4">
          <NavLink
            to="/settings"
            onClick={onClose}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-medium ${
                isActive
                  ? "bg-emerald-50 text-emerald-700"
                  : "text-gray-600 hover:bg-gray-50 hover:text-gray-900"
              }`
            }
          >
            <Settings size={19} strokeWidth={1.8} />
            Settings
          </NavLink>

          <div className="mt-4 rounded-xl bg-gray-50 dark:bg-gray-900 p-3">
            <p className="text-xs font-semibold text-gray-800 dark:text-white">
              Grocery POS
            </p>
            <p className="mt-1 text-xs leading-5 text-gray-500">
              Local store management system
            </p>
          </div>
        </div>
        </aside>
        </>
    )
}
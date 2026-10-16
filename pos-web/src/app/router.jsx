
import { createBrowserRouter, Navigate } from "react-router-dom";
import DashboardLayout from "../layouts/DashboardLayout";
import DashboardPage from "../features/dashboard/DashboardPage";
import SettingsPage from "../features/settings/SettingsPage";
import ProductsPage from "../features/products/ProductPage";
export const router = createBrowserRouter([
  {
    path: "/",
    element: <DashboardLayout />,
    children: [
      {
        index: true,
        element: <DashboardPage />,
      },
      {
        path: "products",
        element: <ProductsPage />,
      },
      {
        path: "sales",
        element: (
          <PlaceholderPage
            title="Sales & POS"
            description="Search products, scan barcodes, and process customer purchases."
          />
        ),
      },
      {
        path: "inventory",
        element: (
          <PlaceholderPage
            title="Inventory"
            description="Monitor stock levels and inventory movements."
          />
        ),
      },
      {
        path: "categories",
        element: (
          <PlaceholderPage
            title="Categories"
            description="Organize your grocery products into categories."
          />
        ),
      },
      {
        path: "customers",
        element: (
          <PlaceholderPage
            title="Customers"
            description="Manage customer information and purchase history."
          />
        ),
      },
      {
        path: "reports",
        element: (
          <PlaceholderPage
            title="Reports"
            description="Review sales, profit, and inventory performance."
          />
        ),
      },
      {
        path: "settings",
        element: (
            <SettingsPage />
        ),
      },
    ],
  },
  {
    path: "*",
    element: <Navigate to="/" replace />,
  },
]);

function PlaceholderPage({ title, description }) {
  return (
    <div className="rounded-2xl border border-dashed border-gray-300 bg-white p-8">
      <h2 className="text-xl font-semibold text-gray-900">{title}</h2>
      <p className="mt-2 text-sm text-gray-500">{description}</p>
      <p className="mt-5 text-sm font-medium text-emerald-700">
        This page will be implemented in a later step.
      </p>
    </div>
  );
}

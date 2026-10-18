
import {
  createBrowserRouter,
  Navigate,
} from "react-router-dom";

import DashboardLayout from "../layouts/DashboardLayout";

import LoginPage from "../features/auth/LoginPage";
import DashboardPage from "../features/dashboard/DashboardPage";
import ProductsPage from "../features/products/ProductPage";
import SettingsPage from "../features/settings/SettingsPage";

import PrivateRoute from "./PrivateRoute";
import PublicRoute from "./PublicRoute";
import PlaceholderPage from "./PlaceholderPage";

export const router = createBrowserRouter([
  // Public routes
  {
    element: <PublicRoute />,
    children: [
      {
        path: "/login",
        element: <LoginPage />,
      },
    ],
  },

  // Protected routes
  {
    element: <PrivateRoute />,
    children: [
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
            element: <SettingsPage />,
          },
        ],
      },
    ],
  },
  {
    path: "*",
    element: <Navigate to="/" replace />,
  },
]);


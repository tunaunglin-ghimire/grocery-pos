
import { useEffect, useState } from "react";
import {
  Palette,
  Store,
  UserRound,
  ReceiptText,
  Bell,
  ShieldCheck,
  Database,
  Save,
  Check,
  Sun,
  Moon,
  Monitor,
  ChevronRight,
  LoaderCircle,
} from "lucide-react";

import { useTheme } from "../../app/ThemeContext";
import {
  getStoreSettings,
  updateStoreSettings,
  getMyProfile,
  updateMyProfile,
} from "../../services/settingsService";

const defaultStore = {
  storeName: "My Grocery Store",
  storePhone: "",
  storeAddress: "",
  currency: "MMK",
  receiptFooter: "Thank you for shopping with us!",
  taxEnabled: false,
  taxRate: "0",
  defaultPayment: "CASH",
  lowStockThreshold: "5",
};

const defaultProfile = {
  name: "",
  email: "",
  phoneNumber: "",
};

const defaultPreferences = {
  stockAlerts: true,
  soundAlerts: false,
  compactTables: false,
};

const sections = [
  { id: "appearance", label: "Appearance", icon: Palette },
  { id: "store", label: "Store profile", icon: Store },
  { id: "account", label: "My account", icon: UserRound },
  { id: "sales", label: "Sales & receipts", icon: ReceiptText },
  { id: "inventory", label: "Inventory & alerts", icon: Bell },
  { id: "security", label: "Security", icon: ShieldCheck },
  { id: "data", label: "Data & backup", icon: Database },
];

function loadPreferences() {
  try {
    const saved = localStorage.getItem("pos-settings");

    if (!saved) return defaultPreferences;

    const parsed = JSON.parse(saved);

    // Only restore browser-specific preferences.
    // Store and account information must come from the backend.
    return {
      ...defaultPreferences,
      stockAlerts: parsed.stockAlerts ?? defaultPreferences.stockAlerts,
      soundAlerts: parsed.soundAlerts ?? defaultPreferences.soundAlerts,
      compactTables: parsed.compactTables ?? defaultPreferences.compactTables,
    };
  } catch {
    return defaultPreferences;
  }
}

function Field({ label, hint, children }) {
  return (
    <label className="block min-w-0">
      <span className="text-sm font-medium text-gray-700 dark:text-gray-200">
        {label}
      </span>

      {hint && (
        <span className="mt-1 block text-xs text-gray-500 dark:text-gray-400">
          {hint}
        </span>
      )}

      <div className="mt-2">{children}</div>
    </label>
  );
}

const inputClass =
  "w-full rounded-xl border border-gray-200 bg-white px-3.5 py-2.5 text-sm text-gray-900 outline-none transition placeholder:text-gray-400 focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-gray-100";

function Toggle({ checked, onChange, title, description }) {
  return (
    <div className="flex items-center justify-between gap-4 py-3">
      <div>
        <p className="text-sm font-medium text-gray-800 dark:text-gray-100">
          {title}
        </p>
        <p className="mt-1 text-xs leading-5 text-gray-500 dark:text-gray-400">
          {description}
        </p>
      </div>

      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={title}
        onClick={() => onChange(!checked)}
        className={`relative h-6 w-11 shrink-0 rounded-full transition ${
          checked ? "bg-emerald-600" : "bg-gray-300 dark:bg-gray-600"
        }`}
      >
        <span
          className={`absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-all ${
            checked ? "left-[22px]" : "left-0.5"
          }`}
        />
      </button>
    </div>
  );
}

function SectionHeading({ title, description }) {
  return (
    <div className="border-b border-gray-100 pb-5 dark:border-gray-800">
      <h2 className="text-lg font-semibold text-gray-900 dark:text-white">
        {title}
      </h2>
      <p className="mt-1 text-sm leading-6 text-gray-500 dark:text-gray-400">
        {description}
      </p>
    </div>
  );
}

function getErrorMessage(error) {
  const data = error?.response?.data;

  if (typeof data === "string" && data.trim()) {
    return data;
  }

  if (data?.message) {
    return data.message;
  }

  if (data?.detail) {
    return data.detail;
  }

  if (error?.response?.status === 401) {
    return "Your session has expired. Please sign in again.";
  }

  if (error?.response?.status === 403) {
    return "You do not have permission to perform this action.";
  }

  if (!error?.response) {
    return "Cannot connect to the backend. Check that the server is running.";
  }

  return "The request failed. Check the backend logs and try again.";
}

export default function SettingsPage() {
  const { theme, setTheme } = useTheme();

  const [store, setStore] = useState({ ...defaultStore });
  const [profile, setProfile] = useState({ ...defaultProfile });
  const [preferences, setPreferences] = useState(loadPreferences);

  const [activeSection, setActiveSection] = useState("appearance");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [loadError, setLoadError] = useState("");

  useEffect(() => {
    let active = true;

    async function loadData() {
      setLoading(true);
      setLoadError("");

      const [storeResult, profileResult] = await Promise.allSettled([
        getStoreSettings(),
        getMyProfile(),
      ]);

      if (!active) return;

      const errors = [];

      if (storeResult.status === "fulfilled") {
        const data = storeResult.value ?? {};

        setStore({
          ...defaultStore,
          ...data,
          taxRate: String(data.taxRate ?? defaultStore.taxRate),
          lowStockThreshold: String(
            data.lowStockThreshold ?? defaultStore.lowStockThreshold
          ),
        });
      } else {
        errors.push(`Store settings: ${getErrorMessage(storeResult.reason)}`);
      }

      if (profileResult.status === "fulfilled") {
        const data = profileResult.value ?? {};

        setProfile({
          name: data.name ?? "",
          email: data.email ?? "",
          phoneNumber: data.phoneNumber ?? "",
        });
      } else {
        errors.push(`Account profile: ${getErrorMessage(profileResult.reason)}`);
      }

      if (errors.length > 0) {
        setLoadError(errors.join(" "));
      }

      setLoading(false);
    }

    loadData();

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!saved) return;

    const timer = window.setTimeout(() => setSaved(false), 2500);
    return () => window.clearTimeout(timer);
  }, [saved]);

  function updateStore(key, value) {
    setStore((current) => ({ ...current, [key]: value }));
    setSaved(false);
    setErrorMessage("");
  }

  function updateProfile(key, value) {
    setProfile((current) => ({ ...current, [key]: value }));
    setSaved(false);
    setErrorMessage("");
  }

  function updatePreference(key, value) {
    setPreferences((current) => ({ ...current, [key]: value }));
    setSaved(false);
    setErrorMessage("");
  }

  function saveBrowserPreferences() {
    localStorage.setItem("pos-settings", JSON.stringify(preferences));
  }

  async function saveSettings(event) {
    event.preventDefault();

    setSaving(true);
    setSaved(false);
    setErrorMessage("");

    try {
      if (
        ["store", "sales", "inventory"].includes(activeSection)
      ) {
        const payload = {
          storeName: store.storeName.trim(),
          storePhone: store.storePhone.trim(),
          storeAddress: store.storeAddress.trim(),
          currency: store.currency,
          receiptFooter: store.receiptFooter,
          taxEnabled: store.taxEnabled,
          taxRate: Number(store.taxRate || 0),
          defaultPayment: store.defaultPayment,
          lowStockThreshold: Number(store.lowStockThreshold || 0),
        };

        const updated = await updateStoreSettings(payload);

        setStore((current) => ({
          ...current,
          ...updated,
          taxRate: String(updated.taxRate ?? payload.taxRate),
          lowStockThreshold: String(
            updated.lowStockThreshold ?? payload.lowStockThreshold
          ),
        }));
      } else if (activeSection === "account") {
        const payload = {
          name: profile.name.trim(),
          email: profile.email.trim(),
          phoneNumber: profile.phoneNumber.trim(),
        };

        const updated = await updateMyProfile(payload);

        setProfile({
          name: updated.name ?? payload.name,
          email: updated.email ?? payload.email,
          phoneNumber: updated.phoneNumber ?? payload.phoneNumber,
        });
      } else {
        saveBrowserPreferences();
      }

      setSaved(true);
    } catch (error) {
      console.error("Failed to save settings:", error);
      setErrorMessage(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  function resetSettings() {
    if (
      !window.confirm(
        "Reset browser preferences only? Store and account details in the database will not be changed."
      )
    ) {
      return;
    }

    try {
      setPreferences({ ...defaultPreferences });
      setTheme("light");
      localStorage.removeItem("pos-settings");
      setErrorMessage("");
      setSaved(true);
    } catch {
      setErrorMessage("Unable to reset browser preferences.");
    }
  }

  const section = sections.find((item) => item.id === activeSection);

  return (
    <div className="mx-auto max-w-7xl space-y-6 pb-10">
      <div>
        <p className="text-sm font-medium text-emerald-700 dark:text-emerald-400">
          Preferences
        </p>

        <h1 className="mt-1 text-2xl font-bold tracking-tight text-gray-900 dark:text-white sm:text-3xl">
          Settings
        </h1>

        <p className="mt-2 text-sm text-gray-500 dark:text-gray-400">
          Customize your store, checkout experience, and application.
        </p>
      </div>

      {loading && (
        <div className="flex items-center gap-2 rounded-xl border border-gray-200 bg-white p-4 text-sm text-gray-600 dark:border-gray-800 dark:bg-gray-950 dark:text-gray-300">
          <LoaderCircle size={18} className="animate-spin" />
          Loading store and account settings...
        </div>
      )}

      {!loading && loadError && (
        <div
          role="alert"
          className="rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm leading-6 text-amber-800 dark:border-amber-900 dark:bg-amber-950 dark:text-amber-200"
        >
          <p className="font-semibold">Some settings could not be loaded.</p>
          <p className="mt-1">{loadError}</p>
          <p className="mt-2">
            Check your API endpoints and login session before saving these
            fields. The displayed defaults may not represent your database.
          </p>
        </div>
      )}

      <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-[240px_minmax(0,1fr)]">
        <aside className="rounded-2xl border border-gray-200 bg-white p-3 shadow-sm dark:border-gray-800 dark:bg-gray-950">
          <p className="px-3 pb-3 pt-2 text-xs font-semibold uppercase tracking-wider text-gray-400">
            Preferences
          </p>

          <nav className="flex gap-1 overflow-x-auto lg:flex-col">
            {sections.map(({ id, label, icon: Icon }) => (
              <button
                key={id}
                type="button"
                onClick={() => setActiveSection(id)}
                className={`flex shrink-0 items-center gap-3 rounded-xl px-3 py-3 text-left text-sm font-medium transition lg:w-full ${
                  activeSection === id
                    ? "bg-emerald-50 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300"
                    : "text-gray-600 hover:bg-gray-50 dark:text-gray-300 dark:hover:bg-gray-900"
                }`}
              >
                <Icon size={18} />
                <span>{label}</span>
                {activeSection === id && (
                  <ChevronRight
                    size={16}
                    className="ml-auto hidden lg:block"
                  />
                )}
              </button>
            ))}
          </nav>

          <div className="mt-4 hidden rounded-xl bg-gray-50 p-3 dark:bg-gray-900 lg:block">
            <p className="text-xs font-medium text-gray-700 dark:text-gray-200">
              Storage information
            </p>
            <p className="mt-1 text-xs leading-5 text-gray-500 dark:text-gray-400">
              Store and account information is saved on the server. Appearance
              and device preferences are stored in this browser.
            </p>
          </div>
        </aside>

        <form
          onSubmit={saveSettings}
          className="min-w-0 rounded-2xl border border-gray-200 bg-white shadow-sm dark:border-gray-800 dark:bg-gray-950"
        >
          <div className="space-y-6 p-5 sm:p-7">
            {activeSection === "appearance" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Appearance"
                  description="Choose how Grocery POS looks on this device."
                />

                <div>
                  <p className="text-sm font-medium text-gray-800 dark:text-gray-100">
                    Color theme
                  </p>
                  <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                    Select a theme for the application.
                  </p>

                  <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-3">
                    {[
                      { id: "light", label: "Light", icon: Sun },
                      { id: "dark", label: "Dark", icon: Moon },
                      { id: "system", label: "System", icon: Monitor },
                    ].map(({ id, label, icon: Icon }) => (
                      <button
                        key={id}
                        type="button"
                        onClick={() => {
                          setTheme(id);
                          setSaved(false);
                        }}
                        aria-pressed={theme === id}
                        className={`rounded-xl border p-4 text-left transition ${
                          theme === id
                            ? "border-emerald-600 bg-emerald-50 ring-2 ring-emerald-600/10 dark:border-emerald-500 dark:bg-emerald-950"
                            : "border-gray-200 hover:border-gray-300 dark:border-gray-700 dark:hover:border-gray-600"
                        }`}
                      >
                        <div className="flex items-center justify-between">
                          <Icon
                            size={21}
                            className={
                              theme === id
                                ? "text-emerald-700 dark:text-emerald-300"
                                : "text-gray-500"
                            }
                          />
                          {theme === id && (
                            <Check
                              size={17}
                              className="text-emerald-700 dark:text-emerald-300"
                            />
                          )}
                        </div>
                        <p className="mt-4 text-sm font-semibold text-gray-900 dark:text-white">
                          {label}
                        </p>
                        <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                          {id === "light"
                            ? "Bright and clean"
                            : id === "dark"
                              ? "Low-light friendly"
                              : "Follow device theme"}
                        </p>
                      </button>
                    ))}
                  </div>
                </div>

                <div className="border-t border-gray-100 pt-5 dark:border-gray-800">
                  <Toggle
                    title="Compact tables"
                    description="Use tighter spacing in product and sales tables."
                    checked={preferences.compactTables}
                    onChange={(value) =>
                      updatePreference("compactTables", value)
                    }
                  />
                </div>
              </div>
            )}

            {activeSection === "store" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Store profile"
                  description="Manage the information shared by your store devices."
                />

                <Field label="Store name" hint="Shown in your dashboard and store documents.">
                  <input
                    required
                    maxLength={100}
                    className={inputClass}
                    value={store.storeName}
                    onChange={(e) => updateStore("storeName", e.target.value)}
                    placeholder="My Grocery Store"
                  />
                </Field>

                <div className="grid gap-5 sm:grid-cols-2">
                  <Field label="Phone number">
                    <input
                      maxLength={30}
                      className={inputClass}
                      value={store.storePhone}
                      onChange={(e) => updateStore("storePhone", e.target.value)}
                      placeholder="09..."
                    />
                  </Field>

                  <Field label="Currency">
                    <select
                      className={inputClass}
                      value={store.currency}
                      onChange={(e) => updateStore("currency", e.target.value)}
                    >
                      <option value="MMK">MMK — Myanmar Kyat</option>
                      <option value="USD">USD — US Dollar</option>
                      <option value="THB">THB — Thai Baht</option>
                    </select>
                  </Field>
                </div>

                <Field label="Store address">
                  <textarea
                    rows={3}
                    maxLength={500}
                    className={inputClass}
                    value={store.storeAddress}
                    onChange={(e) =>
                      updateStore("storeAddress", e.target.value)
                    }
                    placeholder="Street, township, city"
                  />
                </Field>

                <p className="text-xs leading-5 text-gray-500 dark:text-gray-400">
                  These details are loaded from and saved to your backend
                  database.
                </p>
              </div>
            )}

            {activeSection === "account" && (
              <div className="space-y-6">
                <SectionHeading
                  title="My account"
                  description="Update the profile of the currently authenticated user."
                />

                <Field label="Display name">
                  <input
                    required
                    maxLength={50}
                    className={inputClass}
                    value={profile.name}
                    onChange={(e) => updateProfile("name", e.target.value)}
                    placeholder="Your name"
                  />
                </Field>

                <Field label="Username" hint="Your login username is not changed here.">
                  <input
                    disabled
                    className={`${inputClass} cursor-not-allowed opacity-70`}
                    value={profile.userName ?? ""}
                    placeholder="Loaded from your account"
                  />
                </Field>

                <Field label="Email address">
                  <input
                    required
                    type="email"
                    maxLength={50}
                    className={inputClass}
                    value={profile.email}
                    onChange={(e) => updateProfile("email", e.target.value)}
                    placeholder="you@example.com"
                  />
                </Field>

                <Field label="Phone number">
                  <input
                    required
                    type="tel"
                    maxLength={11}
                    className={inputClass}
                    value={profile.phoneNumber}
                    onChange={(e) =>
                      updateProfile("phoneNumber", e.target.value)
                    }
                    placeholder="09..."
                  />
                </Field>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <div className="flex items-start gap-3">
                    <ShieldCheck
                      size={20}
                      className="mt-0.5 text-emerald-700 dark:text-emerald-400"
                    />
                    <div>
                      <p className="text-sm font-medium text-gray-800 dark:text-gray-100">
                        Password and login security
                      </p>
                      <p className="mt-1 text-xs leading-5 text-gray-500 dark:text-gray-400">
                        Password changes should use a dedicated authenticated
                        backend endpoint. Never store passwords in browser
                        settings.
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            )}

            {activeSection === "sales" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Sales & receipts"
                  description="Configure checkout defaults and receipt information."
                />

                <Field label="Default payment method">
                  <select
                    className={inputClass}
                    value={store.defaultPayment}
                    onChange={(e) =>
                      updateStore("defaultPayment", e.target.value)
                    }
                  >
                    <option value="CASH">Cash</option>
                    <option value="MOBILE_PAY">Mobile payment</option>
                    <option value="CARD">Card</option>
                  </select>
                </Field>

                <Field label="Receipt footer" hint="A short message printed at the bottom of a receipt.">
                  <textarea
                    rows={3}
                    maxLength={250}
                    className={inputClass}
                    value={store.receiptFooter}
                    onChange={(e) =>
                      updateStore("receiptFooter", e.target.value)
                    }
                    placeholder="Thank you for shopping with us!"
                  />
                </Field>

                <div className="border-t border-gray-100 pt-4 dark:border-gray-800">
                  <Toggle
                    title="Enable tax"
                    description="Enable tax configuration for checkout calculations."
                    checked={store.taxEnabled}
                    onChange={(value) => updateStore("taxEnabled", value)}
                  />

                  {store.taxEnabled && (
                    <div className="mt-3 max-w-xs">
                      <Field label="Tax rate (%)">
                        <input
                          type="number"
                          min="0"
                          max="100"
                          step="0.01"
                          required
                          className={inputClass}
                          value={store.taxRate}
                          onChange={(e) =>
                            updateStore("taxRate", e.target.value)
                          }
                        />
                      </Field>
                    </div>
                  )}
                </div>

                <p className="text-xs leading-5 text-gray-500 dark:text-gray-400">
                  These settings are stored on the server. Tax and receipt
                  settings affect actual checkout only after the sales and
                  receipt code uses them.
                </p>
              </div>
            )}

            {activeSection === "inventory" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Inventory & alerts"
                  description="Configure stock monitoring for your store."
                />

                <Field
                  label="Low-stock threshold"
                  hint="Products at or below this quantity should be flagged."
                >
                  <input
                    type="number"
                    min="0"
                    max="100000"
                    step="1"
                    required
                    className={inputClass}
                    value={store.lowStockThreshold}
                    onChange={(e) =>
                      updateStore("lowStockThreshold", e.target.value)
                    }
                  />
                </Field>

                <div className="divide-y divide-gray-100 dark:divide-gray-800">
                  <Toggle
                    title="Low-stock alerts"
                    description="Preference for showing warnings about products that need restocking."
                    checked={preferences.stockAlerts}
                    onChange={(value) =>
                      updatePreference("stockAlerts", value)
                    }
                  />

                  <Toggle
                    title="Sound alerts"
                    description="Preference for future checkout and inventory sounds."
                    checked={preferences.soundAlerts}
                    onChange={(value) =>
                      updatePreference("soundAlerts", value)
                    }
                  />
                </div>

                <p className="text-xs leading-5 text-gray-500 dark:text-gray-400">
                  The threshold is shared through the backend. Alert display
                  and sound preferences are specific to this browser.
                </p>
              </div>
            )}

            {activeSection === "security" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Security"
                  description="Security features for protecting your store and its data."
                />

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <ShieldCheck
                    className="text-emerald-700 dark:text-emerald-400"
                    size={24}
                  />
                  <h3 className="mt-3 text-sm font-semibold text-gray-900 dark:text-white">
                    Account authentication
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    The current profile uses your authenticated backend
                    session. Ensure Spring Security protects account updates
                    and administrative endpoints.
                  </p>
                </div>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <h3 className="text-sm font-semibold text-gray-900 dark:text-white">
                    Session management
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Automatic logout, session expiry, and password management
                    should be implemented through the authentication system.
                  </p>
                </div>
              </div>
            )}

            {activeSection === "data" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Data & backup"
                  description="Understand where your application settings and business data are stored."
                />

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <Database
                    size={24}
                    className="text-emerald-700 dark:text-emerald-400"
                  />
                  <h3 className="mt-3 text-sm font-semibold text-gray-900 dark:text-white">
                    Database backup
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Product, inventory, sales, user, and store configuration
                    data belong in MySQL. A backup feature should create a
                    database backup on the server and provide a controlled
                    restore process.
                  </p>
                  <p className="mt-3 text-xs text-amber-700 dark:text-amber-300">
                    Database backup and restore are not implemented yet.
                  </p>
                </div>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <h3 className="text-sm font-semibold text-gray-900 dark:text-white">
                    Reset browser preferences
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Restore this device's appearance and alert preferences.
                    Store information and account details in MySQL will not
                    be changed.
                  </p>
                  <button
                    type="button"
                    onClick={resetSettings}
                    className="mt-4 rounded-xl border border-red-200 px-4 py-2 text-sm font-medium text-red-700 transition hover:bg-red-50 dark:border-red-900 dark:text-red-300 dark:hover:bg-red-950"
                  >
                    Reset browser preferences
                  </button>
                </div>
              </div>
            )}
          </div>

          <div className="flex flex-col gap-3 border-t border-gray-100 bg-gray-50/70 p-5 dark:border-gray-800 dark:bg-gray-900/50 sm:flex-row sm:items-center sm:justify-between sm:px-7">
            <div className="text-sm" aria-live="polite">
              {errorMessage ? (
                <span role="alert" className="text-red-600 dark:text-red-400">
                  {errorMessage}
                </span>
              ) : saved ? (
                <span className="inline-flex items-center gap-2 font-medium text-emerald-700 dark:text-emerald-400">
                  <Check size={16} />
                  Settings saved successfully
                </span>
              ) : (
                <span className="text-gray-500 dark:text-gray-400">
                  {loading
                    ? "Loading settings..."
                    : `Save changes to ${section?.label.toLowerCase() ?? "settings"}.`}
                </span>
              )}
            </div>

            <button
              type="submit"
              disabled={loading || saving}
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-emerald-700 focus:outline-none focus:ring-4 focus:ring-emerald-500/20 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {saving ? (
                <LoaderCircle size={17} className="animate-spin" />
              ) : (
                <Save size={17} />
              )}
              {saving ? "Saving..." : "Save changes"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

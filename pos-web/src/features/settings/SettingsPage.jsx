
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
} from "lucide-react";
import { useTheme } from "../../app/ThemeContext";

const defaultSettings = {
  storeName: "My Grocery Store",
  storePhone: "",
  storeAddress: "",
  currency: "MMK",
  adminName: "Store Admin",
  adminEmail: "",
  receiptFooter: "Thank you for shopping with us!",
  taxEnabled: false,
  taxRate: "0",
  defaultPayment: "CASH",
  lowStockThreshold: "5",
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

function loadSettings() {
  try {
    const saved = localStorage.getItem("pos-settings");

    return saved
      ? { ...defaultSettings, ...JSON.parse(saved) }
      : defaultSettings;
  } catch {
    return defaultSettings;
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

export default function SettingsPage() {
  const { theme, setTheme } = useTheme();
  const [settings, setSettings] = useState(loadSettings);
  const [activeSection, setActiveSection] = useState("appearance");
  const [saved, setSaved] = useState(false);
  const [storageError, setStorageError] = useState("");

  useEffect(() => {
    if (!saved) return;

    const timer = window.setTimeout(() => setSaved(false), 2500);
    return () => window.clearTimeout(timer);
  }, [saved]);

  function updateSetting(key, value) {
    setSettings((current) => ({ ...current, [key]: value }));
    setSaved(false);
  }

  function saveSettings(event) {
    event.preventDefault();

    try {
      localStorage.setItem("pos-settings", JSON.stringify(settings));
      setStorageError("");
      setSaved(true);
    } catch {
      setStorageError(
        "Settings could not be saved in this browser. Check your browser storage settings."
      );
    }
  }

  function resetSettings() {
    if (!window.confirm("Reset store and preference settings to defaults?")) {
      return;
    }

    setSettings({ ...defaultSettings });
    setTheme("light");

    try {
      localStorage.removeItem("pos-settings");
      setStorageError("");
      setSaved(false);
    } catch {
      setStorageError("Unable to reset saved browser settings.");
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
                  <ChevronRight size={16} className="ml-auto hidden lg:block" />
                )}
              </button>
            ))}
          </nav>

          <div className="mt-4 hidden rounded-xl bg-gray-50 p-3 dark:bg-gray-900 lg:block">
            <p className="text-xs font-medium text-gray-700 dark:text-gray-200">
              Local preferences
            </p>
            <p className="mt-1 text-xs leading-5 text-gray-500 dark:text-gray-400">
              Most settings on this page are stored in this browser, not synced to other devices.
            </p>
          </div>
        </aside>

        <form
          onSubmit={saveSettings}
          className="min-w-0 rounded-2xl border border-gray-200 bg-white shadow-sm dark:border-gray-800 dark:bg-gray-950"
        >
          <div className="p-5 sm:p-7">
            {activeSection === "appearance" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Appearance"
                  description="Choose how Grocery POS looks on your device."
                />

                <div>
                  <p className="text-sm font-medium text-gray-800 dark:text-gray-100">
                    Color theme
                  </p>
                  <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                    Select a theme for the entire application.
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
                        onClick={() => setTheme(id)}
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
                            <Check size={17} className="text-emerald-700 dark:text-emerald-300" />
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
                    checked={settings.compactTables}
                    onChange={(value) => updateSetting("compactTables", value)}
                  />
                </div>
              </div>
            )}

            {activeSection === "store" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Store profile"
                  description="Manage the information associated with your grocery store."
                />

                <Field label="Store name" hint="Shown in your dashboard and store documents.">
                  <input
                    required
                    maxLength={100}
                    className={inputClass}
                    value={settings.storeName}
                    onChange={(e) => updateSetting("storeName", e.target.value)}
                    placeholder="My Grocery Store"
                  />
                </Field>

                <div className="grid gap-5 sm:grid-cols-2">
                  <Field label="Phone number">
                    <input
                      className={inputClass}
                      value={settings.storePhone}
                      onChange={(e) => updateSetting("storePhone", e.target.value)}
                      placeholder="09..."
                    />
                  </Field>

                  <Field label="Currency">
                    <select
                      className={inputClass}
                      value={settings.currency}
                      onChange={(e) => updateSetting("currency", e.target.value)}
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
                    className={inputClass}
                    value={settings.storeAddress}
                    onChange={(e) => updateSetting("storeAddress", e.target.value)}
                    placeholder="Street, township, city"
                  />
                </Field>

                <div className="rounded-xl bg-amber-50 p-3 text-xs leading-5 text-amber-800 dark:bg-amber-950 dark:text-amber-200">
                  These details are saved locally for now. We will connect them to the backend so all store devices share the same profile.
                </div>
              </div>
            )}

            {activeSection === "account" && (
              <div className="space-y-6">
                <SectionHeading
                  title="My account"
                  description="Customize the display information for the current user."
                />

                <Field label="Display name">
                  <input
                    required
                    maxLength={100}
                    className={inputClass}
                    value={settings.adminName}
                    onChange={(e) => updateSetting("adminName", e.target.value)}
                    placeholder="Store Admin"
                  />
                </Field>

                <Field label="Email address" hint="For account and notification settings.">
                  <input
                    type="email"
                    className={inputClass}
                    value={settings.adminEmail}
                    onChange={(e) => updateSetting("adminEmail", e.target.value)}
                    placeholder="admin@example.com"
                  />
                </Field>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <div className="flex items-start gap-3">
                    <ShieldCheck size={20} className="mt-0.5 text-emerald-700 dark:text-emerald-400" />
                    <div>
                      <p className="text-sm font-medium text-gray-800 dark:text-gray-100">
                        Password and login security
                      </p>
                      <p className="mt-1 text-xs leading-5 text-gray-500 dark:text-gray-400">
                        Password changes are not enabled yet. We’ll implement them through an authenticated backend endpoint rather than storing passwords in the browser.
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
                    value={settings.defaultPayment}
                    onChange={(e) => updateSetting("defaultPayment", e.target.value)}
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
                    value={settings.receiptFooter}
                    onChange={(e) => updateSetting("receiptFooter", e.target.value)}
                    placeholder="Thank you for shopping with us!"
                  />
                </Field>

                <div className="border-t border-gray-100 pt-4 dark:border-gray-800">
                  <Toggle
                    title="Enable tax"
                    description="Turn on tax configuration for future checkout calculations."
                    checked={settings.taxEnabled}
                    onChange={(value) => updateSetting("taxEnabled", value)}
                  />

                  {settings.taxEnabled && (
                    <div className="mt-3 max-w-xs">
                      <Field label="Tax rate (%)" hint="Confirm the applicable rate for your business before using it.">
                        <input
                          type="number"
                          min="0"
                          max="100"
                          step="0.01"
                          className={inputClass}
                          value={settings.taxRate}
                          onChange={(e) => updateSetting("taxRate", e.target.value)}
                        />
                      </Field>
                    </div>
                  )}
                </div>

                <p className="text-xs leading-5 text-gray-500 dark:text-gray-400">
                  These are saved preferences only. Tax and receipt settings will not affect actual sales until checkout and receipt generation use them.
                </p>
              </div>
            )}

            {activeSection === "inventory" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Inventory & alerts"
                  description="Choose how the POS should help you monitor stock."
                />

                <Field label="Low-stock threshold" hint="Products at or below this quantity should be flagged for review.">
                  <input
                    type="number"
                    min="0"
                    step="1"
                    required
                    className={inputClass}
                    value={settings.lowStockThreshold}
                    onChange={(e) => updateSetting("lowStockThreshold", e.target.value)}
                  />
                </Field>

                <div className="divide-y divide-gray-100 dark:divide-gray-800">
                  <Toggle
                    title="Low-stock alerts"
                    description="Show warnings for products that need restocking."
                    checked={settings.stockAlerts}
                    onChange={(value) => updateSetting("stockAlerts", value)}
                  />

                  <Toggle
                    title="Sound alerts"
                    description="Preference for future checkout and inventory sounds."
                    checked={settings.soundAlerts}
                    onChange={(value) => updateSetting("soundAlerts", value)}
                  />
                </div>
              </div>
            )}

            {activeSection === "security" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Security"
                  description="Security features for protecting your store and its data."
                />

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <ShieldCheck className="text-emerald-700 dark:text-emerald-400" size={24} />
                  <h3 className="mt-3 text-sm font-semibold text-gray-900 dark:text-white">
                    Account authentication
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Connect login, role-based permissions, and password management to Spring Boot before deploying the POS for real employees.
                  </p>
                </div>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <h3 className="text-sm font-semibold text-gray-900 dark:text-white">
                    Session management
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Automatic logout, session expiry, and access controls will be configured with the authentication system.
                  </p>
                </div>
              </div>
            )}

            {activeSection === "data" && (
              <div className="space-y-6">
                <SectionHeading
                  title="Data & backup"
                  description="Understand where settings are stored and how backups will work."
                />

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <Database size={24} className="text-emerald-700 dark:text-emerald-400" />
                  <h3 className="mt-3 text-sm font-semibold text-gray-900 dark:text-white">
                    Database backup
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Product and sales data belong in MySQL. A proper backup feature should create a database backup on the server and provide a controlled restore process.
                  </p>
                  <p className="mt-3 text-xs text-amber-700 dark:text-amber-300">
                    Database backup and restore are not implemented yet.
                  </p>
                </div>

                <div className="rounded-xl border border-gray-200 p-4 dark:border-gray-700">
                  <h3 className="text-sm font-semibold text-gray-900 dark:text-white">
                    Reset browser settings
                  </h3>
                  <p className="mt-2 text-sm leading-6 text-gray-500 dark:text-gray-400">
                    Restore this page's store and preference fields to their default values.
                  </p>
                  <button
                    type="button"
                    onClick={resetSettings}
                    className="mt-4 rounded-xl border border-red-200 px-4 py-2 text-sm font-medium text-red-700 transition hover:bg-red-50 dark:border-red-900 dark:text-red-300 dark:hover:bg-red-950"
                  >
                    Reset settings
                  </button>
                </div>
              </div>
            )}
          </div>

          <div className="flex flex-col gap-3 border-t border-gray-100 bg-gray-50/70 p-5 dark:border-gray-800 dark:bg-gray-900/50 sm:flex-row sm:items-center sm:justify-between sm:px-7">
            <div className="text-sm" aria-live="polite">
              {storageError ? (
                <span className="text-red-600 dark:text-red-400">{storageError}</span>
              ) : saved ? (
                <span className="inline-flex items-center gap-2 font-medium text-emerald-700 dark:text-emerald-400">
                  <Check size={16} />
                  Settings saved in this browser
                </span>
              ) : (
                <span className="text-gray-500 dark:text-gray-400">
                  Remember to save your changes.
                </span>
              )}
            </div>

            <button
              type="submit"
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-emerald-700 focus:outline-none focus:ring-4 focus:ring-emerald-500/20"
            >
              <Save size={17} />
              Save changes
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

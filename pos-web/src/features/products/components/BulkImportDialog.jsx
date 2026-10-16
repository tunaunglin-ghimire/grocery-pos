
import { useRef, useState } from "react";
import { FileUp, X, AlertCircle, CheckCircle2 } from "lucide-react";
import {
  parseProductFile,
  validateImportedProducts,
} from "../productImportExport";
import { importProducts } from "../productService";

export default function BulkImportDialog({
  existingProducts,
  onClose,
  onImported,
}) {
  const inputRef = useRef(null);
  const [rows, setRows] = useState([]);
  const [fileName, setFileName] = useState("");
  const [reading, setReading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState("");

  const validRows = rows.filter((row) => row._errors.length === 0);
  const invalidRows = rows.length - validRows.length;
  const canImport =
    rows.length > 0 &&
    invalidRows === 0 &&
    !reading &&
    !submitting;

  async function handleFileChange(event) {
    const file = event.target.files?.[0];
    if (!file) return;

    setError("");
    setResult("");
    setRows([]);
    setFileName(file.name);
    setReading(true);

    try {
      const parsed = await parseProductFile(file);

      if (parsed.length === 0) {
        throw new Error("No product rows were found in this file.");
      }

      setRows(validateImportedProducts(parsed, existingProducts));
    } catch (err) {
      setError(err.message || "Could not read this file.");
    } finally {
      setReading(false);
    }
  }

  async function handleImport() {
    if (!canImport) return;

    setSubmitting(true);
    setError("");
    setResult("");

    try {
      const payload = validRows.map(
        ({
          _row,
          _errors,
          costPrice,
          sellingPrice,
          stockQuantity,
          ...product
        }) => ({
          ...product,
          costPrice,
          sellingPrice,
          stockQuantity,
        })
      );

      const imported = await importProducts(payload);
      const count = Array.isArray(imported)
        ? imported.length
        : payload.length;

      setResult(`Successfully imported ${count} products.`);
      await onImported(count);
    } catch (err) {
      setError(
        err.response?.data?.detail ||
          err.response?.data?.message ||
          (typeof err.response?.data === "string"
            ? err.response.data
            : null) ||
          "Import failed. Check the data and try again."
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center
        bg-slate-950/60 p-3 backdrop-blur-sm sm:p-6"
      role="presentation"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget && !submitting) {
          onClose();
        }
      }}
    >
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="bulk-import-title"
        className="flex max-h-[92vh] w-full max-w-6xl flex-col
          overflow-hidden rounded-2xl border border-slate-200
          bg-white shadow-2xl dark:border-slate-800
          dark:bg-slate-950"
      >
        <header className="flex items-center justify-between gap-4
          border-b border-slate-200 p-5 dark:border-slate-800">
          <div>
            <h2 id="bulk-import-title"
              className="text-lg font-bold text-slate-900 dark:text-white">
              Bulk import products
            </h2>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
              Upload Excel or CSV, review every row, then import.
            </p>
          </div>

          <button
            type="button"
            onClick={onClose}
            disabled={submitting}
            aria-label="Close import dialog"
            className="rounded-lg p-2 text-slate-500 hover:bg-slate-100
              disabled:opacity-50 dark:hover:bg-slate-800"
          >
            <X size={20} />
          </button>
        </header>

        <div className="flex-1 space-y-4 overflow-y-auto p-5">
          <div className="rounded-xl border border-dashed
            border-slate-300 bg-slate-50 p-5 dark:border-slate-700
            dark:bg-slate-900/60">
            <div className="flex flex-col items-start justify-between gap-4 sm:flex-row sm:items-center">
              <div className="flex items-start gap-3">
                <div className="rounded-xl bg-emerald-100 p-3
                  text-emerald-700 dark:bg-emerald-950 dark:text-emerald-400">
                  <FileUp size={22} />
                </div>
                <div>
                  <p className="font-semibold text-slate-900 dark:text-white">
                    {fileName || "Choose a product spreadsheet"}
                  </p>
                  <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
                    Supports .xlsx, .xls and .csv files
                  </p>
                </div>
              </div>

              <button
                type="button"
                onClick={() => inputRef.current?.click()}
                disabled={reading || submitting}
                className="rounded-xl border border-slate-200 bg-white
                  px-4 py-2 text-sm font-semibold text-slate-700
                  hover:bg-slate-100 disabled:opacity-50
                  dark:border-slate-700 dark:bg-slate-800
                  dark:text-slate-200 dark:hover:bg-slate-700"
              >
                Choose file
              </button>

              <input
                ref={inputRef}
                type="file"
                accept=".xlsx,.xls,.csv"
                className="hidden"
                onChange={handleFileChange}
              />
            </div>
          </div>

          {reading && (
            <p className="text-sm text-slate-500">
              Reading and validating spreadsheet…
            </p>
          )}

          {error && (
            <div role="alert" className="flex gap-2 rounded-xl
              border border-red-200 bg-red-50 p-3 text-sm text-red-700
              dark:border-red-900 dark:bg-red-950 dark:text-red-300">
              <AlertCircle size={18} className="shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {result && (
            <div role="status" className="flex gap-2 rounded-xl
              border border-emerald-200 bg-emerald-50 p-3 text-sm
              text-emerald-800 dark:border-emerald-900
              dark:bg-emerald-950 dark:text-emerald-300">
              <CheckCircle2 size={18} className="shrink-0" />
              <span>{result}</span>
            </div>
          )}

          {rows.length > 0 && (
            <>
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                <Summary label="Total rows" value={rows.length} />
                <Summary label="Ready to import" value={validRows.length}
                  good />
                <Summary label="Rows with errors" value={invalidRows}
                  bad={invalidRows > 0} />
              </div>

              {invalidRows > 0 && (
                <p className="text-sm text-amber-700 dark:text-amber-400">
                  Fix all invalid rows in the spreadsheet and upload it again.
                  No products will be imported while errors remain.
                </p>
              )}

              <div className="overflow-x-auto rounded-xl border
                border-slate-200 dark:border-slate-800">
                <table className="w-full min-w-[900px] text-left text-sm">
                  <thead className="bg-slate-50 text-xs uppercase
                    tracking-wide text-slate-500 dark:bg-slate-900
                    dark:text-slate-400">
                    <tr>
                      {["Row", "Product", "Barcode", "Category",
                        "Cost", "Selling price", "Stock", "Validation"]
                        .map((heading) => (
                          <th key={heading} className="px-3 py-3 font-semibold">
                            {heading}
                          </th>
                        ))}
                    </tr>
                  </thead>

                  <tbody className="divide-y divide-slate-100
                    dark:divide-slate-800">
                    {rows.map((row) => (
                      <tr key={row._row}
                        className={row._errors.length
                          ? "bg-red-50/70 dark:bg-red-950/20"
                          : "bg-white dark:bg-slate-950"}>
                        <td className="px-3 py-3">{row._row}</td>
                        <td className="max-w-48 truncate px-3 py-3
                          text-slate-900 dark:text-white">
                          {row.name || "—"}
                        </td>
                        <td className="px-3 py-3 font-mono text-xs">
                          {row.barcode || "—"}
                        </td>
                        <td className="px-3 py-3">{row.category || "—"}</td>
                        <td className="px-3 py-3">{row.costPrice}</td>
                        <td className="px-3 py-3">{row.sellingPrice}</td>
                        <td className="px-3 py-3">{row.stockQuantity}</td>
                        <td className="max-w-64 px-3 py-3">
                          {row._errors.length === 0 ? (
                            <span className="text-xs font-medium text-emerald-700
                              dark:text-emerald-400">
                              Ready
                            </span>
                          ) : (
                            <ul className="space-y-1 text-xs text-red-700
                              dark:text-red-300">
                              {row._errors.map((message) => (
                                <li key={message}>{message}</li>
                              ))}
                            </ul>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}
        </div>

        <footer className="flex flex-col-reverse justify-between gap-3
          border-t border-slate-200 p-5 sm:flex-row sm:items-center
          dark:border-slate-800">
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Existing barcodes are not updated; they are rejected.
          </p>

          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={onClose}
              disabled={submitting}
              className="rounded-xl border border-slate-200 px-4 py-2.5
                text-sm font-semibold text-slate-700 hover:bg-slate-50
                disabled:opacity-50 dark:border-slate-700
                dark:text-slate-200 dark:hover:bg-slate-900"
            >
              {result ? "Done" : "Cancel"}
            </button>

            {!result && (
              <button
                type="button"
                onClick={handleImport}
                disabled={!canImport}
                className="rounded-xl bg-emerald-600 px-4 py-2.5
                  text-sm font-semibold text-white hover:bg-emerald-700
                  disabled:cursor-not-allowed disabled:opacity-50"
              >
                {submitting ? "Importing…" : `Import ${validRows.length} products`}
              </button>
            )}
          </div>
        </footer>
      </section>
    </div>
  );
}

function Summary({ label, value, good, bad }) {
  return (
    <div className="rounded-xl border border-slate-200 p-4
      dark:border-slate-800">
      <p className="text-sm text-slate-500 dark:text-slate-400">{label}</p>
      <p className={`mt-1 text-2xl font-bold ${
        good
          ? "text-emerald-600 dark:text-emerald-400"
          : bad
            ? "text-red-600 dark:text-red-400"
            : "text-slate-900 dark:text-white"
      }`}>
        {value}
      </p>
    </div>
  );
}

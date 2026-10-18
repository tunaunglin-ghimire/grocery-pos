import { useState } from "react";
import { Eye, EyeOff, Lock, User, ShoppingCart } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { login } from "./LoginService";



export default function LoginPage() {
    const navigate = useNavigate();

    const [apiError, setApiError] = useState("");
    const [form, setForm] = useState({
    userName: "",
    password: "",
  });

  const [errors, setErrors] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  function validate() {
    const newErrors = {};

    if (!form.userName.trim()) {
      newErrors.userName = "userName is required.";
    }

    if (!form.password.trim()) {
      newErrors.password = "Password is required.";
    } else if (form.password.length < 6) {
      newErrors.password =
        "Password must be at least 6 characters.";
    }

    setErrors(newErrors);

    return Object.keys(newErrors).length === 0;
  }

async function handleSubmit(e) {
  e.preventDefault();

  if (!validate()) return;

  setSubmitting(true);
  setApiError("");

  try {
    const response = await login({
      userName: form.userName,
      password: form.password,
    });

    localStorage.setItem(
      "userName",
      response.userName || form.userName
    );

    navigate("/dashboard");
  } catch (err) {
    setApiError(
      err.response?.data?.message ||
      "Invalid userName or password."
    );
  } finally {
    setSubmitting(false);
  }
}

  return (
    <div className="min-h-screen bg-gradient-to-br from-emerald-50 via-white to-slate-100 dark:from-slate-950 dark:via-slate-950 dark:to-slate-900">
      <div className="flex min-h-screen items-center justify-center px-4 py-10">
        <div className="w-full max-w-md">
          <div className="rounded-3xl border border-slate-200 bg-white p-8 shadow-xl dark:border-slate-800 dark:bg-slate-900">
            <div className="mb-8 text-center">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-emerald-100 text-emerald-600">
                <ShoppingCart size={30} />
              </div>

              <h1 className="mt-4 text-3xl font-bold text-slate-900 dark:text-white">
                Grocery POS
              </h1>

              <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
                Sign in to continue to your dashboard
              </p>
            </div>

            <form
              onSubmit={handleSubmit}
              className="space-y-5"
            >
              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  userName
                </label>

                <div
                  className={`flex items-center rounded-xl border px-3 transition ${
                    errors.userName
                      ? "border-red-300"
                      : "border-slate-200 focus-within:border-emerald-500"
                  }`}
                >
                  <User
                    size={18}
                    className="text-slate-400"
                  />

                  <input
                    type="text"
                    value={form.userName}
                    onChange={(e) =>
                      setForm((prev) => ({
                        ...prev,
                        userName: e.target.value,
                      }))
                    }
                    placeholder="Enter userName"
                    className="h-12 flex-1 bg-transparent px-3 text-sm outline-none dark:text-white"
                  />
                </div>

                {errors.userName && (
                  <p className="mt-1 text-sm text-red-500">
                    {errors.userName}
                  </p>
                )}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  Password
                </label>

                <div
                  className={`flex items-center rounded-xl border px-3 transition ${
                    errors.password
                      ? "border-red-300"
                      : "border-slate-200 focus-within:border-emerald-500"
                  }`}
                >
                  <Lock
                    size={18}
                    className="text-slate-400"
                  />

                  <input
                    type={
                      showPassword ? "text" : "password"
                    }
                    value={form.password}
                    onChange={(e) =>
                      setForm((prev) => ({
                        ...prev,
                        password: e.target.value,
                      }))
                    }
                    placeholder="Enter password"
                    className="h-12 flex-1 bg-transparent px-3 text-sm outline-none dark:text-white"
                  />
                  {apiError && (
                    <div className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
                        {apiError}
                    </div>
                    )}

                  <button
                    type="button"
                    onClick={() =>
                      setShowPassword((prev) => !prev)
                    }
                    className="text-slate-400 hover:text-slate-600"
                  >
                    {showPassword ? (
                      <EyeOff size={18} />
                    ) : (
                      <Eye size={18} />
                    )}
                  </button>
                </div>

                {errors.password && (
                  <p className="mt-1 text-sm text-red-500">
                    {errors.password}
                  </p>
                )}
              </div>

              <div className="flex items-center justify-between text-sm">
                <label className="flex items-center gap-2 text-slate-600 dark:text-slate-400">
                  <input
                    type="checkbox"
                    className="rounded"
                  />
                  Remember me
                </label>

                <button
                  type="button"
                  className="font-medium text-emerald-600 hover:text-emerald-700"
                >
                  Forgot password?
                </button>
              </div>

              <button
                type="submit"
                disabled={submitting}
                className="flex h-12 w-full items-center justify-center rounded-xl bg-emerald-600 font-semibold text-white transition hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-60"
              >
                {submitting ? (
                  <div className="flex items-center gap-2">
                    <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
                    Signing in...
                  </div>
                ) : (
                  "Sign In"
                )}
              </button>
            </form>

            <div className="mt-8 border-t border-slate-200 pt-6 text-center dark:border-slate-700">
              <p className="text-xs text-slate-500">
                Grocery POS System
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
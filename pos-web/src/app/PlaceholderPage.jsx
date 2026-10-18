
export default function PlaceholderPage({ title, description }) {
  return (
    <div className="rounded-2xl border border-dashed border-gray-300 bg-white p-8">
      <h2 className="text-xl font-semibold text-gray-900">
        {title}
      </h2>
      <p className="mt-2 text-sm text-gray-500">
        {description}
      </p>
      <p className="mt-5 text-sm font-medium text-emerald-700">
        This page will be implemented in a later step.
      </p>
    </div>
  );
}



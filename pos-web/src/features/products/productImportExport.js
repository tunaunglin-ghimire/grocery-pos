
import * as XLSX from "xlsx";

const COLUMNS = [
  "name",
  "barcode",
  "category",
  "costPrice",
  "sellingPrice",
  "stockQuantity",
  "imageUrl",
];

const HEADERS = {
  name: ["name", "productname"],
  barcode: ["barcode", "barcodenumber"],
  category: ["category"],
  costPrice: ["costprice", "purchaseprice"],
  sellingPrice: ["sellingprice", "saleprice"],
  stockQuantity: ["stockquantity", "stock", "quantity"],
  imageUrl: ["imageurl", "image"],
};

function normalizeHeader(value) {
  return String(value ?? "")
    .trim()
    .toLowerCase()
    .replace(/[\s_-]/g, "");
}

export function parseProductFile(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();

    reader.onerror = () => reject(
      new Error("Could not read the selected file.")
    );

    reader.onload = (event) => {
      try {
        const workbook = XLSX.read(event.target.result, {
          type: "array",
        });

        const firstSheet = workbook.Sheets[workbook.SheetNames[0]];

        if (!firstSheet) {
          throw new Error("The file contains no worksheet.");
        }

        const rows = XLSX.utils.sheet_to_json(firstSheet, {
          defval: "",
          raw: false,
        });

        const products = rows.map((row, index) => {
          const normalizedRow = {};

          for (const [key, value] of Object.entries(row)) {
            normalizedRow[normalizeHeader(key)] = value;
          }

          const product = {};

          for (const column of COLUMNS) {
            const aliases = HEADERS[column];
            const matchingHeader = aliases.find(
              (alias) => alias in normalizedRow
            );

            product[column] = matchingHeader
              ? String(normalizedRow[matchingHeader] ?? "").trim()
              : "";
          }

          return {
            ...product,
            _row: index + 2,
          };
        });

        resolve(products);
      } catch (error) {
        reject(error);
      }
    };

    reader.readAsArrayBuffer(file);
  });
}

export function validateImportedProducts(rows, existingProducts = []) {
  const existingBarcodes = new Set(
    existingProducts.map((product) =>
      String(product.barcode ?? "").trim()
    )
  );

  const seenBarcodes = new Set();

  return rows.map((row) => {
    const errors = [];
    const barcode = String(row.barcode ?? "").trim();

    const costPrice = Number(row.costPrice);
    const sellingPrice = Number(row.sellingPrice);
    const stockQuantity = Number(row.stockQuantity);

    if (!row.name.trim()) errors.push("Product name is required");
    if (!barcode) errors.push("Barcode is required");
    if (!row.category.trim()) errors.push("Category is required");

    if (row.costPrice === "" || !Number.isFinite(costPrice) || costPrice < 0) {
      errors.push("Invalid cost price");
    }

    if (
      row.sellingPrice === "" ||
      !Number.isFinite(sellingPrice) ||
      sellingPrice < 0
    ) {
      errors.push("Invalid selling price");
    }

    if (
      row.stockQuantity === "" ||
      !Number.isFinite(stockQuantity) ||
      stockQuantity < 0
    ) {
      errors.push("Invalid stock quantity");
    }

    if (barcode && seenBarcodes.has(barcode)) {
      errors.push("Duplicate barcode in this file");
    }

    if (barcode && existingBarcodes.has(barcode)) {
      errors.push("Barcode already exists in your products");
    }

    if (barcode) seenBarcodes.add(barcode);

    return {
      ...row,
      barcode,
      costPrice,
      sellingPrice,
      stockQuantity,
      imageUrl: row.imageUrl || null,
      _errors: errors,
    };
  });
}

export function exportProducts(products, format = "xlsx") {
  const rows = products.map((product) => ({
    Name: product.name,
    Barcode: product.barcode,
    Category: product.category,
    CostPrice: product.costPrice,
    SellingPrice: product.sellingPrice,
    StockQuantity: product.stockQuantity,
    ImageUrl: product.imageUrl ?? "",
  }));

  const worksheet = XLSX.utils.json_to_sheet(rows);
  worksheet["!cols"] = [
    { wch: 28 },
    { wch: 20 },
    { wch: 20 },
    { wch: 14 },
    { wch: 14 },
    { wch: 16 },
    { wch: 35 },
  ];

  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, worksheet, "Products");

  if (format === "csv") {
    // UTF-8 BOM helps spreadsheet apps recognize Burmese text.
    const csv = "\uFEFF" + XLSX.utils.sheet_to_csv(worksheet);
    const blob = new Blob([csv], {
      type: "text/csv;charset=utf-8;",
    });

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "products.csv";
    link.click();
    URL.revokeObjectURL(url);
    return;
  }

  XLSX.writeFile(workbook, "products.xlsx");
}

export function downloadProductTemplate() {
  const template = [
    {
      Name: "မြန်မာလက်ဖက်ရည်",
      Barcode: "TEST-MM-001",
      Category: "အဖျော်ယမကာ",
      CostPrice: 1000,
      SellingPrice: 1200,
      StockQuantity: 20,
      ImageUrl: "",
    },
    {
      Name: "D.dent Toothpaste",
      Barcode: "TEST-EN-001",
      Category: "Toothpaste",
      CostPrice: 4000,
      SellingPrice: 4500,
      StockQuantity: 20,
      ImageUrl: "",
    },
  ];

  const worksheet = XLSX.utils.json_to_sheet(template);

  // Keep barcodes as text in Excel.
  for (let row = 2; row <= template.length + 1; row++) {
    const cell = worksheet[`B${row}`];
    if (cell) cell.z = "@";
  }

  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, worksheet, "Import Template");
  XLSX.writeFile(workbook, "product-import-template.xlsx");
}

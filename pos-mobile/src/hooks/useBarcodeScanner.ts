import { useCallback, useRef } from "react";

export function useBarcodeScanner(onScan: (barcode: string) => void) {
  const locked = useRef(false);

  const handleBarcodeScanned = useCallback(
    ({ data }: { data: string }) => {
      if (locked.current || !data?.trim()) return;

      locked.current = true;
      onScan(data.trim());
    },
    [onScan],
  );

  const resetScanner = useCallback(() => {
    locked.current = false;
  }, []);

  return { handleBarcodeScanned, resetScanner };
}

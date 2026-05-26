import { useCallback, useState } from 'react';
import { PAGE_SIZE_DEFAULT } from '../lib/constants.js';

export default function usePagination(initialPage = 0, initialSize = PAGE_SIZE_DEFAULT) {
  const [page, setPage] = useState(initialPage);
  const [size, setSize] = useState(initialSize);
  const [totalPages, setTotalPages] = useState(0);

  const nextPage = useCallback(() => setPage((p) => p + 1), []);
  const prevPage = useCallback(() => setPage((p) => Math.max(0, p - 1)), []);
  const goToPage = useCallback((p) => setPage(Math.max(0, p)), []);
  const reset = useCallback(() => setPage(0), []);

  return {
    page,
    size,
    totalPages,
    setSize,
    setTotalPages,
    nextPage,
    prevPage,
    goToPage,
    reset,
  };
}

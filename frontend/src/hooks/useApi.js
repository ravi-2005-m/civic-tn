import { useCallback, useEffect, useRef, useState } from 'react';
import api, { extractErrorMessage } from '../lib/axios.js';

/**
 * Generic data-fetching hook.
 * @param {string|null} url - request URL (relative to axios baseURL). Pass null to skip.
 * @param {object} options - { method, params, body, deps, skip, unwrap }
 */
export default function useApi(url, options = {}) {
  const {
    method = 'GET',
    params,
    body,
    deps = [],
    skip = false,
    unwrap = true,
  } = options;

  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(!skip && !!url);
  const mountedRef = useRef(true);

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
    };
  }, []);

  const execute = useCallback(async () => {
    if (!url || skip) return;
    setLoading(true);
    setError(null);
    try {
      const res = await api.request({
        url,
        method,
        params,
        data: body,
      });
      const payload = unwrap ? (res.data?.data ?? res.data) : res.data;
      if (mountedRef.current) {
        setData(payload);
      }
    } catch (err) {
      if (mountedRef.current) {
        setError(extractErrorMessage(err));
      }
    } finally {
      if (mountedRef.current) setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [url, method, JSON.stringify(params), JSON.stringify(body), skip, ...deps]);

  useEffect(() => {
    execute();
  }, [execute]);

  return { data, error, loading, refetch: execute, setData };
}

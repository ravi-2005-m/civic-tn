import { useRef, useState, useEffect } from 'react';

export default function OtpInput({ length = 6, value = '', onChange, error }) {
  const [digits, setDigits] = useState(() => Array.from({ length }, (_, i) => value[i] || ''));
  const inputsRef = useRef([]);

  useEffect(() => {
    onChange?.(digits.join(''));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [digits]);

  const setDigit = (idx, val) => {
    setDigits((prev) => {
      const next = [...prev];
      next[idx] = val;
      return next;
    });
  };

  const handleChange = (idx, e) => {
    const raw = e.target.value.replace(/\D/g, '');
    if (!raw) {
      setDigit(idx, '');
      return;
    }
    // Handle paste of multiple digits
    if (raw.length > 1) {
      const chars = raw.slice(0, length - idx).split('');
      setDigits((prev) => {
        const next = [...prev];
        chars.forEach((c, i) => {
          next[idx + i] = c;
        });
        return next;
      });
      const focusIdx = Math.min(idx + chars.length, length - 1);
      inputsRef.current[focusIdx]?.focus();
      return;
    }
    setDigit(idx, raw);
    if (idx < length - 1) inputsRef.current[idx + 1]?.focus();
  };

  const handleKeyDown = (idx, e) => {
    if (e.key === 'Backspace' && !digits[idx] && idx > 0) {
      inputsRef.current[idx - 1]?.focus();
    } else if (e.key === 'ArrowLeft' && idx > 0) {
      inputsRef.current[idx - 1]?.focus();
    } else if (e.key === 'ArrowRight' && idx < length - 1) {
      inputsRef.current[idx + 1]?.focus();
    }
  };

  return (
    <div className="w-full">
      <div className="flex justify-center gap-2">
        {digits.map((d, idx) => (
          <input
            // eslint-disable-next-line react/no-array-index-key
            key={idx}
            ref={(el) => {
              inputsRef.current[idx] = el;
            }}
            type="text"
            inputMode="numeric"
            maxLength={length}
            value={d}
            onChange={(e) => handleChange(idx, e)}
            onKeyDown={(e) => handleKeyDown(idx, e)}
            className={`h-12 w-10 rounded-md border text-center text-lg font-semibold shadow-sm focus:outline-none focus:ring-1 ${error ? 'border-red-400 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary-500 focus:ring-primary-500'}`}
            aria-label={`Digit ${idx + 1}`}
          />
        ))}
      </div>
      {error && <p className="mt-2 text-center text-xs text-red-600">{error}</p>}
    </div>
  );
}

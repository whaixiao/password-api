import { useCallback, useEffect, useRef, useState } from 'react';
import { fetchPassword } from './api';

const MIN_LENGTH = 8;
const MAX_LENGTH = 128;

const CHARSETS = [
  { name: 'lower', label: 'Minúsculas', example: 'a-z' },
  { name: 'upper', label: 'Mayúsculas', example: 'A-Z' },
  { name: 'digits', label: 'Números', example: '0-9' },
  { name: 'symbols', label: 'Símbolos', example: '!@#$' },
];

const STRENGTH_STYLES = {
  'débil': { bar: 'bg-red-500', text: 'text-red-400', width: 'w-1/4' },
  media: { bar: 'bg-amber-500', text: 'text-amber-400', width: 'w-2/4' },
  fuerte: { bar: 'bg-emerald-500', text: 'text-emerald-400', width: 'w-3/4' },
  'muy fuerte': { bar: 'bg-emerald-400', text: 'text-emerald-300', width: 'w-full' },
};

export default function App() {
  const [result, setResult] = useState(null);
  const [length, setLength] = useState(16);
  const [options, setOptions] = useState({ lower: true, upper: true, digits: true, symbols: true });
  const [excludeAmbiguous, setExcludeAmbiguous] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [copied, setCopied] = useState(false);
  const copyTimeout = useRef(null);

  const generate = useCallback(() => {
    setLoading(true);
    setError('');
    return fetchPassword({ length, ...options, excludeAmbiguous })
      .then(setResult, (err) => {
        setError(err.message);
        setResult(null);
      })
      .finally(() => setLoading(false));
  }, [length, options, excludeAmbiguous]);

  // Genera una primera contraseña al abrir la página
  const generateOnMount = useRef(generate);
  useEffect(() => {
    generateOnMount.current();
  }, []);

  const copyToClipboard = async () => {
    if (!result) return;
    try {
      await navigator.clipboard.writeText(result.password);
      setCopied(true);
      clearTimeout(copyTimeout.current);
      copyTimeout.current = setTimeout(() => setCopied(false), 2000);
    } catch {
      setError('No se pudo copiar automáticamente. Selecciona la contraseña y cópiala a mano.');
    }
  };

  const selectedCount = Object.values(options).filter(Boolean).length;
  const strength = result && STRENGTH_STYLES[result.strength];

  return (
    <div className="min-h-screen bg-gray-950 text-gray-100 flex flex-col items-center justify-center p-4">
      <main className="bg-gray-900 rounded-2xl shadow-2xl p-6 sm:p-8 w-full max-w-lg border border-gray-800">
        <h1 className="text-2xl font-bold text-white text-center">Generador de contraseñas</h1>
        <p className="text-gray-400 text-sm text-center mt-1 mb-6">
          Generadas en el servidor con <code className="text-emerald-400">SecureRandom</code>
        </p>

        {/* Contraseña generada */}
        <div className="bg-gray-950 rounded-lg p-4 border border-gray-700 flex items-center gap-3 min-h-[72px]">
          <output
            aria-live="polite"
            aria-label="Contraseña generada"
            className={`flex-1 font-mono text-lg sm:text-xl tracking-wide break-all select-all ${
              result && !loading ? 'text-emerald-400' : 'text-gray-500'
            }`}
          >
            {loading ? 'Generando...' : result?.password ?? 'Pulsa generar'}
          </output>
          <button
            onClick={copyToClipboard}
            disabled={!result || loading}
            className="shrink-0 bg-gray-800 hover:bg-gray-700 disabled:opacity-40 text-white px-3 py-2 text-sm rounded-md transition-colors"
          >
            {copied ? '¡Copiado!' : 'Copiar'}
          </button>
        </div>

        {/* Fortaleza */}
        <div className="mt-3 h-10">
          {strength && !loading && (
            <>
              <div className="h-1.5 w-full rounded-full bg-gray-800" role="presentation">
                <div className={`h-1.5 rounded-full transition-all ${strength.bar} ${strength.width}`} />
              </div>
              <p className="mt-1.5 text-xs text-gray-400 flex justify-between">
                <span>
                  Fortaleza: <strong className={strength.text}>{result.strength}</strong>
                </span>
                <span title="Bits de entropía: cuánto costaría adivinarla por fuerza bruta">
                  {result.entropyBits} bits de entropía
                </span>
              </p>
            </>
          )}
        </div>

        <div role="alert" className="min-h-6 mb-2">
          {error && <p className="text-red-400 text-sm font-medium">{error}</p>}
        </div>

        {/* Longitud */}
        <div className="mb-6">
          <div className="flex justify-between items-center mb-2">
            <label htmlFor="length-range" className="text-gray-300">Longitud</label>
            <input
              type="number"
              aria-label="Longitud exacta"
              min={MIN_LENGTH}
              max={MAX_LENGTH}
              value={length}
              onChange={(e) => setLength(Number(e.target.value))}
              onBlur={() => setLength((l) => Math.min(MAX_LENGTH, Math.max(MIN_LENGTH, l || MIN_LENGTH)))}
              className="w-20 bg-gray-950 border border-gray-700 rounded-md px-2 py-1 text-right font-bold text-emerald-400 focus:outline-none focus:ring-2 focus:ring-emerald-500"
            />
          </div>
          <input
            id="length-range"
            type="range"
            min={MIN_LENGTH}
            max={MAX_LENGTH}
            value={length}
            onChange={(e) => setLength(Number(e.target.value))}
            className="w-full accent-emerald-500 cursor-pointer"
          />
        </div>

        {/* Tipos de carácter */}
        <fieldset className="grid grid-cols-2 gap-3 mb-4">
          <legend className="sr-only">Tipos de carácter</legend>
          {CHARSETS.map((opt) => {
            // No se permite desmarcar el último tipo: el servidor lo rechazaría
            const isLastSelected = options[opt.name] && selectedCount === 1;
            return (
              <label
                key={opt.name}
                className={`flex items-center gap-3 p-3 rounded-lg border transition-colors select-none ${
                  options[opt.name] ? 'border-emerald-600/50 bg-emerald-500/5' : 'border-gray-700'
                } ${isLastSelected ? 'cursor-not-allowed' : 'cursor-pointer hover:border-gray-500'}`}
                title={isLastSelected ? 'Debe haber al menos un tipo seleccionado' : undefined}
              >
                <input
                  type="checkbox"
                  checked={options[opt.name]}
                  disabled={isLastSelected}
                  onChange={(e) => setOptions({ ...options, [opt.name]: e.target.checked })}
                  className="w-4 h-4 accent-emerald-500"
                />
                <span className="text-sm">
                  {opt.label} <span className="text-gray-500 font-mono">{opt.example}</span>
                </span>
              </label>
            );
          })}
        </fieldset>

        <label className="flex items-center gap-3 mb-8 text-sm text-gray-300 cursor-pointer select-none">
          <input
            type="checkbox"
            checked={excludeAmbiguous}
            onChange={(e) => setExcludeAmbiguous(e.target.checked)}
            className="w-4 h-4 accent-emerald-500"
          />
          Excluir caracteres ambiguos <span className="font-mono text-gray-500">I l 1 O 0 o |</span>
        </label>

        <button
          onClick={generate}
          disabled={loading}
          className="w-full bg-emerald-500 hover:bg-emerald-400 disabled:opacity-60 text-gray-950 font-bold py-3 px-4 rounded-lg transition-colors uppercase tracking-wider text-sm"
        >
          {loading ? 'Generando...' : 'Generar contraseña'}
        </button>
      </main>

      <footer className="mt-6 text-xs text-gray-500 text-center">
        Spring Boot + React ·{' '}
        <a href="https://github.com/whaixiao/password-api" className="underline hover:text-gray-300">Código fuente</a>
      </footer>
    </div>
  );
}

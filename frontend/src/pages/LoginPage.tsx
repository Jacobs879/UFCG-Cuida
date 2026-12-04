import { useState } from 'react';
import { KeyRound, LogIn, MapPinned, ShieldAlert, UserPlus } from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';

type AuthMode = 'login' | 'register' | 'forgot' | 'reset';

export function LoginPage() {
  const { loginWithResponse } = useAuth();
  const [mode, setMode] = useState<AuthMode>('login');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [info, setInfo] = useState<string | null>(null);

  const [fullName, setFullName] = useState('');
  const [registrationNumber, setRegistrationNumber] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const [demoResetToken, setDemoResetToken] = useState<string | null>(null);
  const [resetTokenInput, setResetTokenInput] = useState('');
  const [newPassword, setNewPassword] = useState('');

  const clearAlerts = () => {
    setError(null);
    setInfo(null);
  };

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    clearAlerts();
    setLoading(true);
    try {
      const res = await api.login({ email, password });
      loginWithResponse(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao entrar.');
    } finally {
      setLoading(false);
    }
  };

  const handleDemoLogin = async (demoEmail: string, demoPassword: string) => {
    clearAlerts();
    setLoading(true);
    try {
      const res = await api.login({ email: demoEmail, password: demoPassword });
      loginWithResponse(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao acessar conta de demonstração.');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    clearAlerts();
    setLoading(true);
    try {
      const res = await api.register({
        fullName,
        email,
        password,
        registrationNumber: registrationNumber || undefined,
      });
      loginWithResponse(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao realizar cadastro.');
    } finally {
      setLoading(false);
    }
  };

  const handleForgotPassword = async (e: React.FormEvent) => {
    e.preventDefault();
    clearAlerts();
    setDemoResetToken(null);
    setLoading(true);
    try {
      const res = await api.forgotPassword(email);
      setInfo(res.message);
      if (res.demoMode && res.resetToken) {
        setDemoResetToken(res.resetToken);
        setResetTokenInput(res.resetToken);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao solicitar redefinição.');
    } finally {
      setLoading(false);
    }
  };

  const handleResetPassword = async (e: React.FormEvent) => {
    e.preventDefault();
    clearAlerts();
    setLoading(true);
    try {
      const res = await api.resetPassword(resetTokenInput, newPassword);
      setInfo(res.message);
      setDemoResetToken(null);
      setMode('login');
      setPassword('');
      setNewPassword('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao redefinir senha.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col justify-center bg-gradient-to-br from-ufcg-50 via-white to-slate-100 px-4 py-10">
      <div className="mx-auto grid w-full max-w-5xl items-center gap-8 lg:grid-cols-2">
        <div className="space-y-5">
          <div className="inline-flex items-center gap-2 rounded-full border border-ufcg-100 bg-white px-3.5 py-1.5 text-xs font-semibold text-ufcg-700 shadow-xs">
            <MapPinned className="h-4 w-4" />
            <span>Reclame Aqui Universitário • UFCG</span>
          </div>
          <h1 className="text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl">
            Tornando os problemas do campus visíveis para cuidar melhor da UFCG.
          </h1>
          <p className="text-sm leading-relaxed text-slate-600 sm:text-base">
            Aponte problemas de infraestrutura diretamente no mapa interativo, acompanhe o
            encaminhamento da equipe de triagem e apoie ocorrências já abertas pela comunidade
            acadêmica.
          </p>

          <div className="rounded-2xl border border-slate-200 bg-white/90 p-4 shadow-xs">
            <p className="mb-2.5 text-xs font-bold uppercase tracking-wide text-slate-500">
              Acesso rápido com contas de demonstração
            </p>
            <div className="grid gap-2.5 sm:grid-cols-2">
              <button
                type="button"
                disabled={loading}
                onClick={() => handleDemoLogin('usuario@estudante.ufcg.edu.br', 'Ufcg@2026')}
                className="flex flex-col rounded-xl border border-ufcg-100 bg-ufcg-50/70 p-3 text-left transition hover:border-ufcg-600 hover:bg-ufcg-50"
              >
                <span className="text-xs font-bold text-ufcg-800">Entrar como Usuário</span>
                <span className="mt-0.5 text-[11px] text-slate-600">
                  usuario@estudante.ufcg.edu.br
                </span>
              </button>
              <button
                type="button"
                disabled={loading}
                onClick={() => handleDemoLogin('triagem@prefeitura.ufcg.edu.br', 'Triagem@2026')}
                className="flex flex-col rounded-xl border border-purple-200 bg-purple-50/70 p-3 text-left transition hover:border-purple-600 hover:bg-purple-50"
              >
                <span className="text-xs font-bold text-purple-900">
                  Entrar como Equipe de Triagem
                </span>
                <span className="mt-0.5 text-[11px] text-slate-600">
                  triagem@prefeitura.ufcg.edu.br
                </span>
              </button>
            </div>
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-lg sm:p-8">
          <div className="mb-6 flex gap-2 border-b border-slate-100 pb-3">
            <button
              type="button"
              onClick={() => {
                clearAlerts();
                setMode('login');
              }}
              className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold ${
                mode === 'login'
                  ? 'bg-ufcg-700 text-white'
                  : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              <LogIn className="h-3.5 w-3.5" /> Entrar
            </button>
            <button
              type="button"
              onClick={() => {
                clearAlerts();
                setMode('register');
              }}
              className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold ${
                mode === 'register'
                  ? 'bg-ufcg-700 text-white'
                  : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              <UserPlus className="h-3.5 w-3.5" /> Cadastrar
            </button>
            <button
              type="button"
              onClick={() => {
                clearAlerts();
                setMode('forgot');
              }}
              className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold ${
                mode === 'forgot' || mode === 'reset'
                  ? 'bg-ufcg-700 text-white'
                  : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              <KeyRound className="h-3.5 w-3.5" /> Recuperar senha
            </button>
          </div>

          {error && (
            <div className="mb-4 flex items-start gap-2 rounded-xl border border-red-200 bg-red-50 p-3 text-xs text-red-700">
              <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {info && (
            <div className="mb-4 rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-800">
              <p>{info}</p>
              {demoResetToken && (
                <button
                  type="button"
                  onClick={() => setMode('reset')}
                  className="mt-2 inline-flex items-center rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-emerald-800"
                >
                  Abrir tela de redefinição agora
                </button>
              )}
            </div>
          )}

          {mode === 'login' && (
            <form onSubmit={handleLogin} className="space-y-4">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  E-mail institucional
                </label>
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="nome@estudante.ufcg.edu.br"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Senha</label>
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <div className="flex justify-end">
                <button
                  type="button"
                  onClick={() => {
                    clearAlerts();
                    setMode('forgot');
                  }}
                  className="text-xs font-semibold text-ufcg-700 hover:underline"
                >
                  Esqueci minha senha
                </button>
              </div>
              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-ufcg-700 py-2.5 text-sm font-semibold text-white transition hover:bg-ufcg-800 disabled:opacity-50"
              >
                {loading ? 'Validando...' : 'Entrar no UFCG Cuida'}
              </button>
            </form>
          )}

          {mode === 'register' && (
            <form onSubmit={handleRegister} className="space-y-4">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Nome completo
                </label>
                <input
                  type="text"
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder="Ex.: Ana Beatriz Souza"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  E-mail institucional (@*.ufcg.edu.br)
                </label>
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="seu.nome@estudante.ufcg.edu.br"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <div className="grid gap-3 sm:grid-cols-2">
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-700">
                    Matrícula / SIAPE (opcional)
                  </label>
                  <input
                    type="text"
                    value={registrationNumber}
                    onChange={(e) => setRegistrationNumber(e.target.value)}
                    placeholder="Nunca exibida publicamente"
                    className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-700">
                    Senha (mín. 6 caracteres)
                  </label>
                  <input
                    type="password"
                    required
                    minLength={6}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="••••••••"
                    className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                  />
                </div>
              </div>
              <p className="text-[11px] text-slate-500">
                Em conformidade com a LGPD, e-mail e matrícula jamais aparecem nos relatos
                públicos.
              </p>
              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-ufcg-700 py-2.5 text-sm font-semibold text-white transition hover:bg-ufcg-800 disabled:opacity-50"
              >
                {loading ? 'Criando conta...' : 'Criar conta institucional'}
              </button>
            </form>
          )}

          {mode === 'forgot' && (
            <form onSubmit={handleForgotPassword} className="space-y-4">
              <p className="text-xs text-slate-600">
                Informe o e-mail institucional cadastrado para gerar o link de redefinição de
                senha.
              </p>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  E-mail institucional cadastrado
                </label>
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="nome@estudante.ufcg.edu.br"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-ufcg-700 py-2.5 text-sm font-semibold text-white transition hover:bg-ufcg-800 disabled:opacity-50"
              >
                {loading ? 'Verificando...' : 'Solicitar redefinição'}
              </button>
            </form>
          )}

          {mode === 'reset' && (
            <form onSubmit={handleResetPassword} className="space-y-4">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Token de redefinição
                </label>
                <input
                  type="text"
                  required
                  value={resetTokenInput}
                  onChange={(e) => setResetTokenInput(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-xs font-mono focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Nova senha (mín. 6 caracteres)
                </label>
                <input
                  type="password"
                  required
                  minLength={6}
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  placeholder="••••••••"
                  className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
                />
              </div>
              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-ufcg-700 py-2.5 text-sm font-semibold text-white transition hover:bg-ufcg-800 disabled:opacity-50"
              >
                {loading ? 'Salvando...' : 'Confirmar nova senha'}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}

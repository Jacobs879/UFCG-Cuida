import { useState } from 'react';
import {
  Eye,
  EyeOff,
  FlaskConical,
  GraduationCap,
  HeartHandshake,
  MapPin,
  MapPinned,
  Route,
  ShieldAlert,
  ShieldCheck,
} from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';

type AuthMode = 'login' | 'register' | 'forgot' | 'reset';

const institutionalEmailRegex = /^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\.)+ufcg\.edu\.br$/i;
const authInputClassName =
  'w-full rounded-lg border border-neutral-800 bg-transparent px-3 py-2.5 text-sm text-neutral-100 placeholder:text-neutral-500 outline-none transition focus:border-neutral-500 focus:ring-1 focus:ring-neutral-500';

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
  const [showPassword, setShowPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);

  const isInstitutionalEmailValid = institutionalEmailRegex.test(email);
  const hasEnteredAtSign = email.includes('@');
  const passwordMeetsMinimum = password.length >= 6;
  const pageTitle =
    mode === 'login'
      ? 'Entrar'
      : mode === 'register'
        ? 'Criar cadastro'
        : mode === 'forgot'
          ? 'Recuperar senha'
          : 'Redefinir senha';
  const pageDescription =
    mode === 'login'
      ? 'Use seu e-mail institucional e sua senha. O acesso é o mesmo para todos os perfis.'
      : mode === 'register'
        ? 'Leva menos de um minuto. Seus dados pessoais nunca aparecem nos relatos públicos.'
        : mode === 'forgot'
          ? 'Informe o e-mail institucional cadastrado para gerar o link de redefinição de senha.'
          : 'Informe o token de redefinição e escolha uma nova senha para sua conta.';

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
    <div className="min-h-screen bg-[#090909] lg:grid lg:grid-cols-[45.5%_54.5%]">
      <aside className="flex min-h-[390px] flex-col bg-[#e5e5e5] px-6 py-8 text-neutral-950 sm:px-10 sm:py-9 lg:min-h-screen lg:px-10 lg:py-10">
        <div className="inline-flex items-center gap-2">
          <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-neutral-900 text-white">
            <MapPinned className="h-4 w-4" aria-hidden="true" />
          </span>
          <span className="text-base font-semibold tracking-tight">UFCG Cuida</span>
        </div>

        <div className="my-auto py-12 lg:py-0">
          <h1 className="max-w-[430px] text-2xl font-semibold leading-tight tracking-tight sm:text-[30px]">
            Cuidar do campus é um trabalho de toda a comunidade.
          </h1>
          <ul className="mt-6 max-w-[410px] space-y-3.5 text-sm leading-relaxed text-neutral-800 sm:text-[15px]">
            <li className="flex items-start gap-3">
              <MapPin className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
              <span>Marque no mapa onde está o problema</span>
            </li>
            <li className="flex items-start gap-3">
              <Route className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
              <span>Acompanhe cada relato até ser resolvido</span>
            </li>
            <li className="flex items-start gap-3">
              <HeartHandshake className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
              <span>Seu nome e seus dados não aparecem nos relatos públicos</span>
            </li>
          </ul>
        </div>

        <p className="text-xs text-neutral-600">
          Protótipo acadêmico. Não é um sistema oficial da UFCG.
        </p>
      </aside>

      <main className="flex min-h-screen items-center justify-center bg-[#090909] px-5 py-10 text-neutral-100 sm:px-8 lg:px-12">
        <div className="w-full max-w-md">
          <header className="mb-6">
            <h2 className="text-xl font-semibold tracking-tight text-white">{pageTitle}</h2>
            <p className="mt-2 text-sm leading-relaxed text-neutral-400">{pageDescription}</p>
          </header>

          {error && (
            <div className="mb-4 flex items-start gap-2 rounded-lg border border-red-900/80 bg-red-950/50 p-3 text-xs text-red-200">
              <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
              <span>{error}</span>
            </div>
          )}

          {info && (
            <div className="mb-4 rounded-lg border border-emerald-900/80 bg-emerald-950/40 p-3 text-xs text-emerald-200">
              <p>{info}</p>
              {demoResetToken && (
                <button
                  type="button"
                  onClick={() => setMode('reset')}
                  className="mt-2 inline-flex items-center rounded-md bg-neutral-200 px-3 py-1.5 text-xs font-medium text-neutral-950 transition hover:bg-white"
                >
                  Abrir tela de redefinição agora
                </button>
              )}
            </div>
          )}

          {mode === 'login' && (
            <>
              <form onSubmit={handleLogin} className="space-y-4">
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    E-mail institucional
                  </label>
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="voce@instituicao.edu.br"
                    className={authInputClassName}
                  />
                </div>
                <div>
                  <div className="mb-1.5 flex items-center justify-between gap-3">
                    <label className="block text-[13px] font-medium text-neutral-100">Senha</label>
                    <button
                      type="button"
                      onClick={() => {
                        clearAlerts();
                        setMode('forgot');
                      }}
                      className="text-xs font-medium text-neutral-200 transition hover:text-white hover:underline"
                    >
                      Esqueci minha senha
                    </button>
                  </div>
                  <div className="relative">
                    <input
                      type={showPassword ? 'text' : 'password'}
                      required
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      placeholder="••••••••"
                      className={`${authInputClassName} pr-11`}
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword((visible) => !visible)}
                      aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
                      aria-pressed={showPassword}
                      className="absolute inset-y-0 right-0 flex items-center justify-center rounded-r-lg px-3 text-neutral-400 transition hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-neutral-500"
                    >
                      {showPassword ? (
                        <EyeOff className="h-4 w-4" aria-hidden="true" />
                      ) : (
                        <Eye className="h-4 w-4" aria-hidden="true" />
                      )}
                    </button>
                  </div>
                </div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full rounded-lg bg-neutral-200 py-2.5 text-sm font-medium text-neutral-950 transition hover:bg-white disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {loading ? 'Validando...' : 'Entrar'}
                </button>
              </form>

              <p className="mt-6 text-center text-xs text-neutral-400">
                Ainda não tem conta?{' '}
                <button
                  type="button"
                  onClick={() => {
                    clearAlerts();
                    setMode('register');
                  }}
                  className="font-medium text-white hover:underline"
                >
                  Criar cadastro
                </button>
              </p>

              <section className="mt-6 rounded-xl border border-neutral-800 bg-neutral-900/80 p-4">
                <h3 className="text-sm font-medium text-white">Contas de demonstração</h3>
                <div className="mt-2 space-y-2">
                  <button
                    type="button"
                    disabled={loading}
                    onClick={() => handleDemoLogin('usuario@estudante.ufcg.edu.br', 'Ufcg@2026')}
                    className="w-full rounded-lg bg-neutral-800 px-3 py-2.5 text-left transition hover:bg-neutral-700 disabled:cursor-not-allowed disabled:opacity-60"
                  >
                    <span className="flex items-start gap-2.5">
                      <GraduationCap
                        className="mt-0.5 h-4 w-4 shrink-0 text-neutral-300"
                        aria-hidden="true"
                      />
                      <span className="min-w-0">
                        <span className="block text-xs font-medium text-white">
                          Entrar como Usuário
                        </span>
                        <span className="mt-0.5 block text-[11px] leading-relaxed text-neutral-400">
                          Relatar problemas, apoiar e acompanhar
                        </span>
                        <span className="mt-0.5 block truncate text-[10px] text-neutral-500">
                          usuario@estudante.ufcg.edu.br
                        </span>
                      </span>
                    </span>
                  </button>
                  <button
                    type="button"
                    disabled={loading}
                    onClick={() => handleDemoLogin('triagem@prefeitura.ufcg.edu.br', 'Triagem@2026')}
                    className="w-full rounded-lg bg-neutral-800 px-3 py-2.5 text-left transition hover:bg-neutral-700 disabled:cursor-not-allowed disabled:opacity-60"
                  >
                    <span className="flex items-start gap-2.5">
                      <ShieldCheck
                        className="mt-0.5 h-4 w-4 shrink-0 text-neutral-300"
                        aria-hidden="true"
                      />
                      <span className="min-w-0">
                        <span className="block text-xs font-medium text-white">
                          Entrar como Equipe de Triagem
                        </span>
                        <span className="mt-0.5 block text-[11px] leading-relaxed text-neutral-400">
                          Analisar ocorrências e atualizar situações
                        </span>
                        <span className="mt-0.5 block truncate text-[10px] text-neutral-500">
                          triagem@prefeitura.ufcg.edu.br
                        </span>
                      </span>
                    </span>
                  </button>
                </div>
              </section>
            </>
          )}

          {mode === 'register' && (
            <>
              <form onSubmit={handleRegister} className="space-y-4">
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    Nome completo
                  </label>
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="Ex.: Ana Beatriz Souza"
                    className={authInputClassName}
                  />
                </div>
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    E-mail institucional (@*.ufcg.edu.br)
                  </label>
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="seu.nome@estudante.ufcg.edu.br"
                    className={authInputClassName}
                  />
                  <p
                    aria-live="polite"
                    className={`mt-1.5 text-[11px] ${
                      hasEnteredAtSign
                        ? isInstitutionalEmailValid
                          ? 'text-emerald-400'
                          : 'text-amber-300'
                        : 'text-neutral-400'
                    }`}
                  >
                    {hasEnteredAtSign
                      ? isInstitutionalEmailValid
                        ? 'Formato institucional válido.'
                        : 'Formato esperado: nome@unidade.ufcg.edu.br.'
                      : 'Usado apenas para entrar. Nunca aparece nos relatos.'}
                  </p>
                </div>
                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                      Matrícula / SIAPE (opcional)
                    </label>
                    <input
                      type="text"
                      value={registrationNumber}
                      onChange={(e) => setRegistrationNumber(e.target.value)}
                      placeholder="Nunca exibida publicamente"
                      className={authInputClassName}
                    />
                  </div>
                  <div>
                    <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                      Senha (mín. 6 caracteres)
                    </label>
                    <div className="relative">
                      <input
                        type={showPassword ? 'text' : 'password'}
                        required
                        minLength={6}
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        placeholder="••••••••"
                        className={`${authInputClassName} pr-11`}
                      />
                      <button
                        type="button"
                        onClick={() => setShowPassword((visible) => !visible)}
                        aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
                        aria-pressed={showPassword}
                        className="absolute inset-y-0 right-0 flex items-center justify-center rounded-r-lg px-3 text-neutral-400 transition hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-neutral-500"
                      >
                        {showPassword ? (
                          <EyeOff className="h-4 w-4" aria-hidden="true" />
                        ) : (
                          <Eye className="h-4 w-4" aria-hidden="true" />
                        )}
                      </button>
                    </div>
                    <p
                      aria-live="polite"
                      className={`mt-1.5 flex items-center gap-1.5 text-[11px] ${
                        passwordMeetsMinimum ? 'text-emerald-400' : 'text-neutral-400'
                      }`}
                    >
                      <span
                        aria-hidden="true"
                        className={`h-1.5 w-1.5 shrink-0 rounded-full ${
                          passwordMeetsMinimum ? 'bg-emerald-400' : 'bg-neutral-600'
                        }`}
                      />
                      {passwordMeetsMinimum
                        ? 'Mínimo de 6 caracteres atingido.'
                        : 'Digite pelo menos 6 caracteres.'}
                    </p>
                  </div>
                </div>
                <p className="text-[11px] leading-relaxed text-neutral-400">
                  Em conformidade com a LGPD, e-mail e matrícula jamais aparecem nos relatos
                  públicos.
                </p>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full rounded-lg bg-neutral-200 py-2.5 text-sm font-medium text-neutral-950 transition hover:bg-white disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {loading ? 'Criando conta...' : 'Criar cadastro'}
                </button>
              </form>

              <p className="mt-6 text-center text-xs text-neutral-400">
                Já tem conta?{' '}
                <button
                  type="button"
                  onClick={() => {
                    clearAlerts();
                    setMode('login');
                  }}
                  className="font-medium text-white hover:underline"
                >
                  Entrar
                </button>
              </p>
            </>
          )}

          {mode === 'forgot' && (
            <>
              <form onSubmit={handleForgotPassword} className="space-y-4">
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    E-mail institucional cadastrado
                  </label>
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="voce@instituicao.edu.br"
                    className={authInputClassName}
                  />
                </div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full rounded-lg bg-neutral-200 py-2.5 text-sm font-medium text-neutral-950 transition hover:bg-white disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {loading ? 'Verificando...' : 'Solicitar redefinição'}
                </button>
              </form>
              <p className="mt-6 text-center text-xs text-neutral-400">
                Lembrou sua senha?{' '}
                <button
                  type="button"
                  onClick={() => {
                    clearAlerts();
                    setMode('login');
                  }}
                  className="font-medium text-white hover:underline"
                >
                  Voltar para Entrar
                </button>
              </p>
            </>
          )}

          {mode === 'reset' && (
            <>
              <form onSubmit={handleResetPassword} className="space-y-4">
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    Token de redefinição
                  </label>
                  <input
                    type="text"
                    required
                    value={resetTokenInput}
                    onChange={(e) => setResetTokenInput(e.target.value)}
                    className={`${authInputClassName} font-mono`}
                  />
                </div>
                <div>
                  <label className="mb-1.5 block text-[13px] font-medium text-neutral-100">
                    Nova senha (mín. 6 caracteres)
                  </label>
                  <div className="relative">
                    <input
                      type={showNewPassword ? 'text' : 'password'}
                      required
                      minLength={6}
                      value={newPassword}
                      onChange={(e) => setNewPassword(e.target.value)}
                      placeholder="••••••••"
                      className={`${authInputClassName} pr-11`}
                    />
                    <button
                      type="button"
                      onClick={() => setShowNewPassword((visible) => !visible)}
                      aria-label={showNewPassword ? 'Ocultar senha' : 'Mostrar senha'}
                      aria-pressed={showNewPassword}
                      className="absolute inset-y-0 right-0 flex items-center justify-center rounded-r-lg px-3 text-neutral-400 transition hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-neutral-500"
                    >
                      {showNewPassword ? (
                        <EyeOff className="h-4 w-4" aria-hidden="true" />
                      ) : (
                        <Eye className="h-4 w-4" aria-hidden="true" />
                      )}
                    </button>
                  </div>
                </div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full rounded-lg bg-neutral-200 py-2.5 text-sm font-medium text-neutral-950 transition hover:bg-white disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {loading ? 'Salvando...' : 'Confirmar nova senha'}
                </button>
              </form>
              <p className="mt-6 text-center text-xs text-neutral-400">
                <button
                  type="button"
                  onClick={() => {
                    clearAlerts();
                    setMode('login');
                  }}
                  className="font-medium text-white hover:underline"
                >
                  Voltar para Entrar
                </button>
              </p>
            </>
          )}

          <div className="mt-6 rounded-xl border border-dashed border-neutral-800 bg-neutral-900/70 p-3.5">
            <div className="flex items-start gap-2.5">
              <FlaskConical
                className="mt-0.5 h-4 w-4 shrink-0 text-neutral-400"
                aria-hidden="true"
              />
              <p className="text-[11px] leading-relaxed text-neutral-400">
                Demonstração acadêmica, sem integração com os sistemas oficiais da UFCG.
              </p>
            </div>
            <div className="mt-3 flex items-start gap-2.5 border-t border-neutral-800 pt-3">
              <span className="inline-flex shrink-0 items-center gap-1 rounded-full border border-emerald-900/80 bg-emerald-950/40 px-2 py-1 text-[10px] font-semibold text-emerald-300">
                <ShieldCheck className="h-3 w-3" aria-hidden="true" />
                LGPD
              </span>
              <p className="text-[11px] leading-relaxed text-neutral-400">
                Relatos são anônimos por padrão e credenciais nunca são expostas.
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}

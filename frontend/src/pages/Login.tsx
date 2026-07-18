import { Eye, EyeOff, Lock, User } from "lucide-react";
import type { FormEvent } from "react";
import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { authStore } from "@/store/authStore";

export default function Login() {
  const [showPassword, setShowPassword] = useState(false);
  const [account, setAccount] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: { pathname?: string } } | null)?.from?.pathname ?? "/";

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      await authStore.login({ account, password });
      navigate(from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "登录失败");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="w-full max-w-md mx-auto py-12">
      <div className="text-center mb-8">
        <h1 className="font-display-lg text-[28px] text-on-surface mb-2">登录</h1>
        <p className="font-body-md text-[16px] text-on-surface-variant">欢迎回来，登录你的校园交易账号</p>
      </div>

      <form onSubmit={handleSubmit} className="bg-surface-container-lowest rounded-2xl p-8 border border-hairline shadow-soft flex flex-col gap-5">
        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-2">账号</label>
          <div className="relative">
            <User className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
            <input
              type="text"
              value={account}
              onChange={(event) => setAccount(event.target.value)}
              placeholder="邮箱或手机号"
              required
              className="w-full bg-surface rounded-lg border border-hairline p-3 pl-10 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors"
            />
          </div>
        </div>

        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-2">密码</label>
          <div className="relative">
            <Lock className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
            <input
              type={showPassword ? "text" : "password"}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="请输入密码"
              required
              className="w-full bg-surface rounded-lg border border-hairline p-3 pl-10 pr-10 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors"
            />
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-primary transition-colors"
            >
              {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
            </button>
          </div>
        </div>

        {error && <p className="text-error text-[14px] font-body-sm">{error}</p>}

        <button
          type="submit"
          disabled={submitting}
          className="w-full bg-primary text-on-primary font-label-md text-[15px] py-3 rounded-lg hover:opacity-90 transition-opacity shadow-sm mt-2"
        >
          {submitting ? "登录中..." : "登录"}
        </button>

        <p className="text-center font-body-sm text-[14px] text-on-surface-variant">
          还没有账号？
          <Link to="/register" className="text-primary hover:underline ml-1 font-medium">立即注册</Link>
        </p>
      </form>
    </div>
  );
}

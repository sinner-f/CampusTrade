import { Eye, EyeOff, Lock, Mail, ShieldCheck, User } from "lucide-react";
import type { FormEvent } from "react";
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { sendVerificationCode } from "@/api/authApi";
import { authStore } from "@/store/authStore";

export default function Register() {
  const [showPassword, setShowPassword] = useState(false);
  const [nickname, setNickname] = useState("");
  const [email, setEmail] = useState("");
  const [verificationCode, setVerificationCode] = useState("");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();

  async function handleSendCode() {
    setError("");
    setMessage("");
    try {
      await sendVerificationCode(email);
      setMessage("验证码已发送，开发环境默认验证码为 123456");
    } catch (err) {
      setError(err instanceof Error ? err.message : "验证码发送失败");
    }
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      await authStore.register({ email, nickname, password, verificationCode });
      navigate("/login", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "注册失败");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="w-full max-w-md mx-auto py-12">
      <div className="text-center mb-8">
        <h1 className="font-display-lg text-[28px] text-on-surface mb-2">注册</h1>
        <p className="font-body-md text-[16px] text-on-surface-variant">创建账号，开始校园二手交易之旅</p>
      </div>

      <form onSubmit={handleSubmit} className="bg-surface-container-lowest rounded-2xl p-8 border border-hairline shadow-soft flex flex-col gap-5">
        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-2">昵称</label>
          <div className="relative">
            <User className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
            <input
              type="text"
              value={nickname}
              onChange={(event) => setNickname(event.target.value)}
              placeholder="设置昵称"
              required
              className="w-full bg-surface rounded-lg border border-hairline p-3 pl-10 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors"
            />
          </div>
        </div>

        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-2">邮箱</label>
          <div className="relative">
            <Mail className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
            <input
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="用于接收验证码"
              required
              className="w-full bg-surface rounded-lg border border-hairline p-3 pl-10 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors"
            />
          </div>
        </div>

        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-2">验证码</label>
          <div className="flex gap-3">
            <div className="relative flex-1">
              <ShieldCheck className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
              <input
                type="text"
                value={verificationCode}
                onChange={(event) => setVerificationCode(event.target.value)}
                placeholder="输入验证码"
                required
                className="w-full bg-surface rounded-lg border border-hairline p-3 pl-10 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors"
              />
            </div>
            <button
              type="button"
              onClick={handleSendCode}
              disabled={!email}
              className="px-4 py-2 bg-primary text-on-primary rounded-lg font-label-md text-[14px] hover:opacity-90 transition-opacity whitespace-nowrap shrink-0"
            >
              发送验证码
            </button>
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
              placeholder="设置密码（至少6位）"
              minLength={6}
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

        {message && <p className="text-primary text-[14px] font-body-sm">{message}</p>}
        {error && <p className="text-error text-[14px] font-body-sm">{error}</p>}

        <button
          type="submit"
          disabled={submitting}
          className="w-full bg-primary text-on-primary font-label-md text-[15px] py-3 rounded-lg hover:opacity-90 transition-opacity shadow-sm mt-2"
        >
          {submitting ? "注册中..." : "注册"}
        </button>

        <p className="text-center font-body-sm text-[14px] text-on-surface-variant">
          已有账号？
          <Link to="/login" className="text-primary hover:underline ml-1 font-medium">立即登录</Link>
        </p>
      </form>
    </div>
  );
}

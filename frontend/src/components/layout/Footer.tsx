export function Footer() {
  return (
    <footer className="bg-surface-container-low border-t border-hairline w-full py-12 px-margin-page flex flex-col items-center gap-4 mt-auto">
      <div className="font-display-lg text-[24px] text-primary font-semibold">
        CampusTrade
      </div>
      <ul className="flex flex-wrap items-center justify-center gap-6">
        <li>
          <a href="#" className="font-body-sm text-[14px] text-on-surface-variant hover:text-primary hover:underline transition-all">帮助中心</a>
        </li>
        <li>
          <a href="#" className="font-body-sm text-[14px] text-on-surface-variant hover:text-primary hover:underline transition-all">关于我们</a>
        </li>
        <li>
          <a href="#" className="font-body-sm text-[14px] text-on-surface-variant hover:text-primary hover:underline transition-all">安全指南</a>
        </li>
      </ul>
      <div className="font-body-sm text-[14px] text-secondary mt-4">
        © 2026 校园二手交易平台
      </div>
    </footer>
  );
}

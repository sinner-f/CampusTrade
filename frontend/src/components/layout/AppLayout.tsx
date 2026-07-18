import { Outlet } from "react-router-dom";
import { TopNav } from "./TopNav";
import { Footer } from "./Footer";

export function AppLayout() {
  return (
    <div className="bg-surface-soft text-on-surface font-body-md min-h-screen flex flex-col">
      <TopNav />
      <main className="flex-grow pt-24 pb-12 w-full max-w-[1200px] mx-auto px-4 md:px-margin-page">
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}

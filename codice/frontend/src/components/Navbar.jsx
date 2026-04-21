import React from 'react';
import { Plane, LogOut, ChevronLeft } from 'lucide-react';
import { motion } from 'framer-motion';

const Navbar = ({ onAuthOpen, user, setCurrentView, setSearchParams, onLogout, onBack, currentView, searchParams }) => {
  // Mostra la navbar estesa solo quando l'utente è loggato
  const isLoggedIn = !!user;
  const showDashboardLink = isLoggedIn && currentView === 'home' && !searchParams;
  // Mostra "Indietro" solo se ci sono risultati di ricerca (per tornare al form)
  const canGoBack = isLoggedIn && currentView === 'home' && !!searchParams;

  return (
    <motion.nav 
      initial={{ y: -20, opacity: 0 }}
      animate={{ y: 0, opacity: 1 }}
      className="fixed top-0 left-0 right-0 z-50 py-5 border-b border-white/5 backdrop-blur-2xl bg-black/20"
    >
      <div className="container-custom flex justify-between items-center">
        {/* Logo */}
        <div
          className="flex items-center gap-3 text-2xl font-bold tracking-tighter text-white font-heading cursor-pointer hover:opacity-80 transition-opacity"
          onClick={() => {
            setCurrentView('home');
            setSearchParams(null);
          }}
        >
          <Plane className="text-primary w-8 h-8 rotate-45" />
          <span className="tracking-[0.1em]">JETLY<span className="text-primary italic">.</span></span>
        </div>

        {/* Azioni destra — solo per utenti loggati */}
        {isLoggedIn && (
          <div className="flex items-center gap-4">
            {/* Nome utente */}
            <span className="text-[10px] uppercase tracking-[0.3em] font-bold text-slate-400 hidden sm:block">
              {user}
            </span>

            {/* Separatore */}
            <div className="h-4 w-px bg-white/10 hidden sm:block" />

            {/* Torna alla Dashboard */}
            {showDashboardLink && (
              <motion.button
                whileHover={{ scale: 1.05 }}
                onClick={() => {
                  setCurrentView('dashboard');
                  setSearchParams(null);
                }}
                className="px-4 py-2 rounded-xl bg-primary/10 text-primary border border-primary/20 hover:bg-primary/20 transition-all text-[10px] uppercase tracking-[0.25em] font-black"
              >
                Dashboard
              </motion.button>
            )}

            {/* Torna Indietro (alla dashboard) solo se siamo loggati e su home con params */}
            {canGoBack && (
              <motion.button
                whileHover={{ x: -2 }}
                onClick={onBack}
                className="flex items-center gap-2 text-[10px] uppercase tracking-[0.25em] font-black text-slate-300 hover:text-white transition-colors"
              >
                <ChevronLeft className="w-4 h-4" />
                <span className="hidden sm:inline">Indietro</span>
              </motion.button>
            )}

            {/* Logout */}
            <motion.button
              whileHover={{ scale: 1.05 }}
              whileTap={{ scale: 0.95 }}
              onClick={onLogout}
              className="flex items-center gap-2 px-4 py-2 rounded-xl border border-red-500/20 bg-red-500/5 text-red-400 hover:bg-red-500/15 hover:border-red-500/40 transition-all text-[10px] uppercase tracking-[0.25em] font-black"
            >
              <LogOut className="w-4 h-4" />
              <span className="hidden sm:inline">Logout</span>
            </motion.button>
          </div>
        )}
      </div>
    </motion.nav>
  );
};

export default Navbar;

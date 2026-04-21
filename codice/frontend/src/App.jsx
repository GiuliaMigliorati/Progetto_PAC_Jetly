import React, { useState } from 'react';
import Navbar from './components/Navbar';
import Hero from './components/Hero';
import BookingSearch from './components/BookingSearch';
import Features from './components/Features';
import FeaturedJets from './components/FeaturedJets';
import AuthModule from './components/AuthModule';
import SearchResults from './components/SearchResults';
import AuthOverlay from './components/AuthOverlay';
import BookingDashboard from './components/BookingDashboard';
import OwnerDashboard from './components/OwnerDashboard';
import PaymentOverlay from './components/PaymentOverlay';

function App() {
  const [searchParams, setSearchParams] = useState(() => {
    const saved = localStorage.getItem('searchParams');
    return saved ? JSON.parse(saved) : null;
  });
  const [isAuthOpen, setIsAuthOpen] = useState(false);
  const [isPaymentOpen, setIsPaymentOpen] = useState(false);
  const [user, setUser] = useState(() => localStorage.getItem('user') || null);
  const [userRole, setUserRole] = useState(() => localStorage.getItem('userRole') || null);
  const [currentView, setCurrentView] = useState(() => localStorage.getItem('currentView') || 'home');
  const [pendingFlight, setPendingFlight] = useState(null);

  // Sync state to localStorage
  React.useEffect(() => {
    if (user) localStorage.setItem('user', user);
    else localStorage.removeItem('user');
  }, [user]);

  React.useEffect(() => {
    if (userRole) localStorage.setItem('userRole', userRole);
    else localStorage.removeItem('userRole');
  }, [userRole]);

  React.useEffect(() => {
    localStorage.setItem('currentView', currentView);
  }, [currentView]);

  React.useEffect(() => {
    if (searchParams) localStorage.setItem('searchParams', JSON.stringify(searchParams));
    else localStorage.removeItem('searchParams');
  }, [searchParams]);

  const handleSearch = (params) => {
    setSearchParams(params);
    setTimeout(() => {
      document.getElementById('search-results')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 100);
  };

  const handleBookInitiated = (flight) => {
    setPendingFlight(flight);
    if (!user) {
      setIsAuthOpen(true);
    } else {
      setIsPaymentOpen(true);
    }
  };

  const handleLoginSuccess = (username, isOwner) => {
    setUser(username);
    const role = isOwner ? 'owner' : 'customer';
    setUserRole(role);
    if (pendingFlight) {
      setIsPaymentOpen(true);
    } else if (!searchParams) {
      setCurrentView('dashboard');
    }
  };

  const handleLogout = () => {
    setUser(null);
    setUserRole(null);
    setCurrentView('home');
    setSearchParams(null);
    setPendingFlight(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('userRole');
    localStorage.removeItem('currentView');
    localStorage.removeItem('searchParams');
  };

  const handleBack = () => {
    if (searchParams) {
      // Dai risultati → torna al form vuoto
      setSearchParams(null);
    } else {
      // Dal form vuoto → torna alla dashboard
      setCurrentView('dashboard');
    }
  };

  return (
    <div className="min-h-screen bg-[var(--bg-dark)] text-white selection:bg-primary/30">
      {console.log("JETLY APP VERSION 3.7 - PERSISTED")}
      <Navbar 
        onAuthOpen={() => setIsAuthOpen(true)} 
        user={user} 
        setCurrentView={setCurrentView}
        setSearchParams={setSearchParams}
        onLogout={handleLogout}
        onBack={handleBack}
        currentView={currentView}
        searchParams={searchParams}
      />
      <main>
        {currentView === 'home' ? (
          <>
            {!user ? (
              <Hero>
                <AuthModule onLoginSuccess={handleLoginSuccess} />
              </Hero>
            ) : (
              <div className="max-w-[1200px] mx-auto px-8 pt-[160px] pb-20">
                <div className="flex flex-col items-center mb-16 text-center">
                  <h2 className="text-4xl md:text-6xl font-heading mb-6 uppercase text-white tracking-tighter">
                    {userRole === 'owner' ? (
                      <>
                        <span className="normal-case text-luxury">Gestisci la tua</span> <br/>
                        <span className="text-gradient-gold text-luxury lowercase px-2">Eccellenza</span>
                      </>
                    ) : (
                      <>
                        <span className="normal-case text-luxury">Il tuo</span> <br/>
                        <span className="text-gradient-gold text-luxury lowercase px-2">Prossimo Volo</span>
                      </>
                    )}
                  </h2>
                  <p className="text-slate-300 text-[10px] uppercase tracking-[0.4em] font-black">
                    {userRole === 'owner' ? "Monitora la tua flotta e ottimizza i tuoi ricavi in tempo reale." : "L'eccellenza ti attende. Inserisci i dettagli del tuo viaggio."}
                  </p>
                </div>
                
                {userRole === 'owner' ? (
                  <div className="flex flex-col items-center gap-10">
                    <button 
                      onClick={() => setCurrentView('dashboard')}
                      className="btn-primary !px-16 !py-8 text-sm uppercase tracking-[0.5em] font-black shadow-2xl shadow-primary/20"
                    >
                      Accedi alla Dashboard Flotta
                    </button>
                    <div className="glass p-8 rounded-3xl border-white/10 max-w-2xl text-center opacity-60">
                       <p className="text-xs font-light text-slate-400">Come proprietario registrato, hai accesso alla gestione completa dei tuoi aeromobili e alla visualizzazione delle statistiche di volo.</p>
                    </div>
                  </div>
                ) : (
                  <>
                    <div className="relative z-10">
                      <BookingSearch onSearch={handleSearch} />
                    </div>
                    {searchParams && (
                      <div id="search-results" className="py-20 scroll-mt-24">
                        <SearchResults 
                          searchParams={searchParams} 
                          onBack={() => setSearchParams(null)} 
                          user={user}
                          onAuthOpen={() => setIsAuthOpen(true)}
                          onBook={handleBookInitiated}
                        />
                      </div>
                    )}
                  </>
                )}
              </div>
            )}
          </>
        ) : (
          <div className="container-custom pt-48 pb-32 min-h-[70vh]">
            {userRole === 'owner' ? (
              <OwnerDashboard user={user} />
            ) : (
              <BookingDashboard 
                user={user} 
                pendingFlight={pendingFlight}
                onConfirmPayment={() => setIsPaymentOpen(true)}
                onNewSearch={() => {
                  setCurrentView('home');
                  setSearchParams(null);
                }} 
              />
            )}
          </div>
        )}
      </main>
      
      <AuthOverlay 
        isOpen={isAuthOpen} 
        onClose={() => setIsAuthOpen(false)} 
        onLoginSuccess={handleLoginSuccess}
      />

      <PaymentOverlay
        isOpen={isPaymentOpen}
        onClose={() => setIsPaymentOpen(false)}
        flightData={pendingFlight}
        onPaymentComplete={() => {
          setCurrentView('dashboard');
          setSearchParams(null);
          setPendingFlight(null);
        }}
        username={user}
      />

      {/* Global Footer rendered only when not on landing page */}
      {(user || currentView !== 'home') && (
        <footer className="py-12 border-t border-white/5 bg-[var(--bg-dark)]">
          <div className="container-custom text-center text-gray-500 text-sm">
            <p>© 2024 Jetly Excellence. All rights reserved.</p>
          </div>
        </footer>
      )}
    </div>
  );
}

export default App;

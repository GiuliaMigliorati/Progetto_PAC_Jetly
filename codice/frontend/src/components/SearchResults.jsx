import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Clock, Banknote, PlaneTakeoff, ShieldCheck, ChevronRight } from 'lucide-react';
import { utilityService, flightService } from '../services/api';

const SearchResults = ({ searchParams, onBack, user, onAuthOpen, onBook }) => {
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [airports, setAirports] = useState({ from: [], to: [] });

  const handleBook = (flight) => {
    if (!user) {
      onAuthOpen();
    } else {
      onBook({
        price: searchParams.type === 'round-trip' ? (flight.price * 2) : flight.price,
        date: searchParams.date,
        passengers: searchParams.passengers,
        jetId: flight.jetId,
        from: airports.from[0]?.codiceIATA,
        to: airports.to[0]?.codiceIATA
      });
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try {
        const fromAirports = await flightService.getAirports(searchParams.from);
        const toAirports = await flightService.getAirports(searchParams.to);
        
        setAirports({ from: fromAirports, to: toAirports });

        if (fromAirports.length > 0 && toAirports.length > 0) {
          const payload = {
            from: fromAirports[0].codiceIATA,
            to: toAirports[0].codiceIATA,
            date: searchParams.date + (searchParams.date.includes('T') ? '' : "T23:59:59"),
            passengers: parseInt(searchParams.passengers) || 1,
            username: user || "guest"
          };
          console.log("Searching flights with payload:", payload);
          const searchResults = await utilityService.search(payload);
          setResults(searchResults);
        } else {
          setError("Nessun aeroporto trovato per le città selezionate.");
        }
      } catch (err) {
        setError("Errore durante la ricerca dei voli. Riprova.");
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [searchParams]);

  if (loading) return (
    <div className="flex flex-col items-center justify-center py-40 space-y-8">
      <div className="relative w-24 h-24">
        <div className="absolute inset-0 border-4 border-primary/20 rounded-full"></div>
        <div className="absolute inset-0 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
      </div>
      <p className="text-primary uppercase tracking-[0.4em] font-black text-[10px] animate-pulse">Ottimizzando la tua rotta...</p>
    </div>
  );

  if (error) return (
    <div className="text-center py-20 glass bg-red-500/5 border border-red-500/20 rounded-3xl">
      <p className="text-red-400 mb-8 font-medium">{error}</p>
      <button onClick={onBack} className="btn-primary !px-10">Torna alla Ricerca</button>
    </div>
  );

  return (
    <div className="space-y-16">
      <div className="flex flex-col md:flex-row justify-between items-end gap-6 border-b border-white/5 pb-10">
        <div>
          <h2 className="text-4xl md:text-6xl font-heading uppercase text-white mb-4">Elenco <span className="text-gradient-gold text-luxury lowercase px-2">risultati</span></h2>
          <p className="text-slate-300 font-light text-sm uppercase tracking-widest leading-relaxed">Le migliori soluzioni per il tuo volo privato, basate su efficienza e comfort.</p>
        </div>
        <button onClick={onBack} className="text-slate-200 hover:text-white transition-all text-[10px] uppercase tracking-[0.3em] font-black flex items-center gap-3 group">
          Modifica Ricerca <ChevronRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
        </button>
      </div>

      <AnimatePresence mode="wait">
        {results.length > 0 ? (
          <div className="space-y-10">
            {results.map((flight, index) => (
              <motion.div 
                key={index}
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: index * 0.1 }}
                className={`glass p-12 border-white/10 relative overflow-hidden group shadow-2xl rounded-[3rem] ${index === 0 ? 'border-primary/30 ring-1 ring-primary/20 bg-primary/5' : ''}`}
              >
                {index === 0 && (
                  <div className="absolute top-0 right-0 p-6">
                    <span className="bg-primary text-white text-[9px] font-black px-6 py-2 rounded-full uppercase tracking-[0.4em] shadow-lg shadow-primary/20">Migliore Scelta</span>
                    {console.log("Dati volo ricevuti dal backend:", flight)}
                  </div>
                )}
                
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-16 items-center">
                  <div className="space-y-10">
                    <div className="flex items-center gap-5">
                      <div className="w-16 h-16 rounded-2xl bg-primary/10 flex items-center justify-center text-primary shadow-inner">
                        <PlaneTakeoff className="w-8 h-8" />
                      </div>
                      <div>
                        <h3 className="text-3xl font-heading text-white uppercase tracking-tighter">{flight.modelName || flight.jetId}</h3>
                        <p className="text-slate-300 text-[10px] uppercase tracking-[0.3em] font-bold">{searchParams.passengers} Passeggeri</p>
                      </div>
                    </div>
                    
                    <div className="flex flex-col gap-4 p-8 glass rounded-[2rem] border border-white/10 shadow-xl mb-4">
                        <div className="flex justify-between text-[10px] uppercase tracking-[0.3em] font-black text-slate-400">
                            <span>{airports.from[0]?.nome || 'Partenza'}</span>
                            <span>{airports.to[0]?.nome || 'Arrivo'}</span>
                        </div>
                        <div className="flex justify-between items-center font-heading">
                            <span className="text-4xl text-white">{airports.from[0]?.codiceIATA}</span>
                            <div className="flex-1 mx-6 relative h-10 flex items-center">
                                <div className="h-[2px] w-full bg-gradient-to-r from-transparent via-primary/30 to-transparent"></div>
                                <motion.div 
                                  animate={{ x: [-10, 10, -10] }}
                                  transition={{ repeat: Infinity, duration: 3 }}
                                  className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2"
                                >
                                  <ChevronRight className="w-4 h-4 text-primary" />
                                </motion.div>
                            </div>
                            <span className="text-4xl text-white">{airports.to[0]?.codiceIATA}</span>
                        </div>
                    </div>
                  </div>

                  <div className="grid grid-cols-2 gap-10 py-10 border-y lg:border-y-0 lg:border-x border-white/10 px-10">
                    <div className="space-y-4">
                      <div className="flex items-center gap-3 text-slate-300 text-[10px] uppercase font-black tracking-[0.3em]">
                        <Clock className="w-4 h-4 text-primary opacity-50" /> Durata
                      </div>
                      <div className="text-4xl font-heading text-white">
                        {(() => {
                          const rawDur = (searchParams.type === 'round-trip' 
                            ? (flight.duration || flight.durata || 0) * 2 
                            : (flight.duration || flight.durata || 0)) || 0;
                          const hrs = Math.floor(rawDur);
                          const mins = Math.round((rawDur - hrs) * 60);
                          return `${hrs}h ${mins}m`;
                        })()}
                        <span className="text-xs text-slate-400 lowercase tracking-normal ml-2">est.</span>
                      </div>
                    </div>
                    <div className="space-y-4">
                      <div className="flex items-center gap-3 text-slate-300 text-[10px] uppercase font-black tracking-[0.3em]">
                        <ShieldCheck className="w-4 h-4 text-primary opacity-50" /> Efficienza
                      </div>
                      <div className="text-4xl font-heading text-white">
                        {flight.score >= 95 ? 'Eccellente' : 
                         flight.score >= 80 ? 'Ottima' : 
                         flight.score >= 60 ? 'Alta' : 'Standard'} 
                        <span className="text-xs text-slate-400 lowercase tracking-normal ml-2">rank</span>
                      </div>
                    </div>
                  </div>

                  <div className="flex flex-col items-center lg:items-end space-y-10">
                    <div className="text-center lg:text-right">
                      <div className="flex items-center gap-2 text-slate-400 text-[10px] uppercase font-black tracking-[0.3em] justify-center lg:justify-end mb-3">
                        <Banknote className="w-4 h-4 text-primary opacity-50" /> Prezzo
                      </div>
                      <div className="text-6xl font-heading text-gradient-gold">
                        €{(searchParams.type === 'round-trip' 
                          ? (flight?.price || flight?.prezzo || flight?.cost || flight?.costo || 0) * 2 
                          : (flight?.price || flight?.prezzo || flight?.cost || flight?.costo || 0)
                        ).toLocaleString()}
                      </div>
                    </div>
                    <button 
                      onClick={() => handleBook(flight)}
                      className={`btn-primary w-full lg:w-auto !px-16 !py-6 text-[11px] uppercase tracking-[0.4em] font-black group overflow-hidden relative ${index === 0 ? '' : 'bg-slate-800 border-white/10 hover:border-primary/50'}`}
                    >
                      <span className="relative z-10">Prenota questo Volo</span>
                      <div className="absolute inset-0 bg-white/20 translate-y-full group-hover:translate-y-0 transition-transform duration-500"></div>
                    </button>
                  </div>
                </div>
              </motion.div>
            ))}
          </div>
        ) : (
          <div className="text-center py-32 glass bg-white/2 rounded-[3rem]">
             <p className="text-gray-500 uppercase tracking-[0.3em] text-xs font-bold">Nessun jet disponibile per questa tratta con i vincoli selezionati.</p>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};

export default SearchResults;

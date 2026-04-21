import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Calendar, MapPin, Plane, ChevronRight, History, Sparkles, Clock, ArrowRight } from 'lucide-react';
import { flightService } from '../services/api';

const BookingDashboard = ({ user, onNewSearch, pendingFlight, onConfirmPayment, onRemoveFlight }) => {
  const [flights, setFlights] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingFlight, setEditingFlight] = useState(null);
  const [editFormData, setEditFormData] = useState({ data: '', posti: 1 });

  useEffect(() => {
    const loadFlights = async () => {
      try {
        const data = await flightService.getUserBookings(user);
        setFlights(Array.isArray(data) ? data : []);
      } catch (error) {
        console.error("Error loading flights:", error);
      } finally {
        setLoading(false);
      }
    };
    if (user) loadFlights();
  }, [user]);

  const handleDeleteFlight = async (flightId) => {
    try {
      await flightService.delete(flightId);
      setFlights(prev => prev.filter(f => f.id !== flightId));
    } catch (error) {
      console.error("Error deleting flight:", error);
      alert(error.message || "Impossibile eliminare il volo. Riprova.");
    }
  };

  const handleEditClick = (flight) => {
    setEditingFlight(flight);
    setEditFormData({
      data: flight.data.substring(0, 16), // Format for datetime-local
      posti: flight.posti
    });
  };

  const handleUpdateFlight = async (e) => {
    e.preventDefault();
    try {
      const updatedData = {
        ...editingFlight,
        data: editFormData.data,
        posti: parseInt(editFormData.posti)
      };
      await flightService.update(editingFlight.id, updatedData);
      setFlights(prev => prev.map(f => f.id === editingFlight.id ? updatedData : f));
      setEditingFlight(null);
    } catch (error) {
      console.error("Error updating flight:", error);
      alert(error.message || "Errore durante l'aggiornamento. Riprova.");
    }
  };

  const now = new Date();
  const safeFlights = Array.isArray(flights) ? flights : [];
  const upcoming = safeFlights.filter(f => f.data && new Date(f.data) >= now);
  const past = safeFlights.filter(f => f.data && new Date(f.data) < now);

  return (
    <div className="space-y-20 animate-fade-in" style={{ paddingTop: '160px' }}>
      {/* Welcome Header */}
      <div className="relative overflow-hidden rounded-[3rem] glass p-16 border-white/10 shadow-2xl">
        <div className="relative z-10 flex flex-col md:flex-row justify-between items-center gap-12">
          <div className="text-center md:text-left">
            <h1 className="text-5xl md:text-7xl font-heading mb-6 uppercase text-white leading-tight">
              Bentornato, <br/>
              <span className="text-gradient-gold text-luxury lowercase px-2">{user}</span>
            </h1>
            <p className="text-slate-300 text-[10px] uppercase tracking-[0.5em] font-black max-w-md">Il tuo cielo privato ti attende. Dove desideri volare oggi?</p>
          </div>
          <button 
            onClick={onNewSearch}
            className="btn-primary !px-12 !py-6 flex items-center gap-4 group text-[10px] uppercase tracking-[0.4em] font-black"
          >
            <Plane className="w-5 h-5 text-black" />
            Pianifica un Viaggio
            <ChevronRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
          </button>
        </div>
        <div className="absolute top-0 right-0 p-12 opacity-[0.03]">
           <Plane className="w-80 h-80 -rotate-12" />
        </div>
      </div>

      {/* Pending Booking Section */}
      {pendingFlight && (
        <motion.div 
          initial={{ y: 30, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          className="p-12 border border-primary/20 rounded-[3rem] glass bg-primary/2 relative overflow-hidden shadow-2xl shadow-primary/5"
        >
          <div className="absolute top-0 left-12 bg-primary text-black px-6 py-2 rounded-b-2xl text-[9px] font-black uppercase tracking-[0.3em]">
            Azione Richiesta
          </div>
          <div className="flex flex-col lg:flex-row justify-between items-center gap-12">
            <div className="flex-1 w-full text-center lg:text-left">
              <h3 className="text-3xl font-heading mb-4 text-white uppercase tracking-tighter">Completa la tua <span className="text-gradient-gold text-luxury lowercase px-2">Prenotazione</span></h3>
              <p className="text-gray-500 text-xs mb-10 max-w-xl font-light leading-relaxed">Hai una selezione di aeromobile in sospeso per il tuo volo da {pendingFlight.from} a {pendingFlight.to}.</p>
              
              <div className="flex flex-wrap items-center justify-center lg:justify-start gap-12 text-sm font-heading">
                  <div className="flex flex-col gap-2">
                    <span className="text-[9px] text-slate-400 uppercase tracking-[0.3em] font-black">Partenza</span>
                    <span className="text-3xl text-white uppercase tracking-tighter">{pendingFlight.from}</span>
                  </div>
                  <div className="h-10 w-[1px] bg-white/10 hidden md:block"></div>
                  <div className="flex flex-col gap-2">
                    <span className="text-[9px] text-slate-400 uppercase tracking-[0.3em] font-black">Destinazione</span>
                    <span className="text-3xl text-white uppercase tracking-tighter">{pendingFlight.to}</span>
                  </div>
                  <div className="h-10 w-[1px] bg-white/10 hidden md:block"></div>
                  <div className="flex flex-col gap-2">
                     <span className="text-[9px] text-primary/60 uppercase tracking-[0.3em] font-black">Importo</span>
                     <div className="text-3xl text-gradient-gold font-black tracking-tighter">€{pendingFlight.price?.toLocaleString()}</div>
                  </div>
              </div>
            </div>
            <button 
                onClick={onConfirmPayment}
                className="btn-primary !px-16 !py-6 text-[10px] uppercase tracking-[0.4em] font-black flex items-center gap-4 whitespace-nowrap group"
            >
                Procedi al Pagamento
                <ArrowRight className="w-5 h-5 group-hover:translate-x-1 transition-transform" />
            </button>
          </div>
        </motion.div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-16">
        {/* Upcoming Section */}
        <section className="space-y-10">
          <div className="flex items-center gap-5">
            <div className="w-12 h-12 rounded-2xl bg-primary/5 border border-primary/10 flex items-center justify-center text-primary shadow-lg shadow-primary/5">
              <Clock className="w-6 h-6" />
            </div>
            <h2 className="text-3xl font-heading uppercase tracking-tighter text-white">Viaggi <span className="text-gradient-gold text-luxury lowercase px-2">Imminenti</span></h2>
          </div>

          <div className="space-y-8">
            {upcoming.length > 0 ? (
              upcoming.map((flight) => (
                <FlightCard key={flight.id} flight={flight} isUpcoming
                  onRemove={() => handleDeleteFlight(flight.id)}
                  onEdit={() => handleEditClick(flight)}
                />
              ))
            ) : (
              <EmptyState message="Nessun volo programmato al momento." />
            )}
          </div>
        </section>

        {/* Past Section */}
        <section className="space-y-10">
          <div className="flex items-center gap-5 opacity-50">
            <div className="w-12 h-12 rounded-2xl bg-white/5 border border-white/10 flex items-center justify-center text-gray-400">
              <History className="w-6 h-6" />
            </div>
            <h2 className="text-3xl font-heading uppercase tracking-tighter text-gray-400 font-light">Viaggi <span className="text-luxury lowercase px-2 font-normal">Passati</span></h2>
          </div>

          <div className="space-y-8 opacity-60 hover:opacity-100 transition-all duration-500">
            {loading ? (
              [1, 2].map(i => <div key={i} className="h-44 glass animate-pulse rounded-[2.5rem]" />)
            ) : past.length > 0 ? (
              past.map((flight) => (
                <FlightCard key={flight.id} flight={flight} />
              ))
            ) : (
              <EmptyState message="Cronologia viaggi vuota." />
            )}
          </div>
        </section>
      </div>

      {/* Edit Modal */}
      {editingFlight && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-6 bg-black/60 backdrop-blur-sm">
          <motion.div 
            initial={{ scale: 0.9, opacity: 0 }}
            animate={{ scale: 1, opacity: 1 }}
            className="w-full max-w-lg glass p-10 border-white/10 rounded-[3rem] shadow-2xl"
          >
            <h3 className="text-3xl font-heading mb-8 text-white uppercase tracking-tighter">Modifica <span className="text-gradient-gold text-luxury lowercase px-2">Prenotazione</span></h3>
            <form onSubmit={handleUpdateFlight} className="space-y-6">
              <div className="space-y-2">
                <label className="text-[10px] uppercase tracking-[0.3em] font-black text-slate-400">Nuova Data e Ora</label>
                <input 
                  type="datetime-local" 
                  className="input-custom"
                  value={editFormData.data}
                  onChange={(e) => setEditFormData({...editFormData, data: e.target.value})}
                  required
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase tracking-[0.3em] font-black text-slate-400">Numero Passeggeri</label>
                <input 
                  type="number" 
                  min="1"
                  max="20"
                  className="input-custom"
                  value={editFormData.posti}
                  onChange={(e) => setEditFormData({...editFormData, posti: e.target.value})}
                  required
                />
              </div>
              <div className="flex gap-4 pt-4">
                <button 
                  type="button" 
                  onClick={() => setEditingFlight(null)}
                  className="flex-1 py-4 border border-white/10 rounded-2xl text-[10px] uppercase tracking-[0.3em] font-black text-slate-400 hover:bg-white/5 transition-colors"
                >
                  Annulla
                </button>
                <button 
                  type="submit" 
                  className="flex-1 btn-primary py-4 text-[10px] uppercase tracking-[0.3em] font-black"
                >
                  Salva Modifiche
                </button>
              </div>
            </form>
          </motion.div>
        </div>
      )}
    </div>
  );
};

const FlightCard = ({ flight, isUpcoming, onRemove, onEdit }) => (
  <motion.div 
    whileHover={{ x: 10, scale: 1.01 }}
    className={`glass p-10 border-white/10 hover:border-primary/30 transition-all duration-500 rounded-[2.5rem] shadow-xl group ${isUpcoming ? 'border-primary/20 bg-white/5' : ''}`}
  >
    <div className="flex flex-col sm:flex-row justify-between items-center sm:items-start gap-8 mb-10">
      <div className="flex items-center gap-10">
        <div className="text-center">
          <div className="text-4xl font-heading uppercase text-white tracking-tighter">{flight.partenzaIATA || 'TBD'}</div>
          <div className="text-[9px] text-slate-400 uppercase tracking-[0.3em] font-black mt-1">Partenza</div>
        </div>
        <div className="flex flex-col items-center">
          <Plane className="w-5 h-5 text-primary opacity-40 mb-2 group-hover:rotate-12 transition-transform duration-500" />
          <div className="w-24 h-[1px] bg-gradient-to-r from-transparent via-primary/20 to-transparent"></div>
        </div>
        <div className="text-center">
          <div className="text-4xl font-heading uppercase text-white tracking-tighter">{flight.arrivoIATA || 'TBD'}</div>
          <div className="text-[9px] text-slate-400 uppercase tracking-[0.3em] font-black mt-1">Arrivo</div>
        </div>
      </div>
      <div className="text-center sm:text-right">
        <div className="text-sm font-black text-primary mb-2 uppercase tracking-[0.2em] font-heading">
          {flight.data ? new Date(flight.data).toLocaleDateString('it-IT', { day: '2-digit', month: 'long', year: 'numeric' }) : 'Data non disponibile'}
        </div>
        <div className="text-[10px] text-gray-500 uppercase tracking-[0.3em] font-bold">{flight.data ? new Date(flight.data).toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' }) : ''}</div>
      </div>
    </div>
    
    <div className="flex justify-between items-center pt-8 border-t border-white/5 text-[9px] uppercase tracking-[0.3em] font-black">
      <div className="flex items-center gap-3 text-gray-500">
        <MapPin className="w-4 h-4 text-primary opacity-50" /> {flight.partenzaIATA || 'Ubicazione'}
      </div>
      <div className="flex items-center gap-4">
        <span className={`px-4 py-1.5 rounded-full border ${isUpcoming ? 'text-green-400 border-green-500/30 bg-green-500/10' : 'text-slate-300 border-white/10 bg-white/5'}`}>
          {isUpcoming ? 'Confermato' : 'Completato'}
        </span>
        {onRemove && (
          <button
            onClick={onRemove}
            className="px-3 py-1.5 rounded-full border border-red-500/30 bg-red-500/10 text-red-400 text-[9px] uppercase tracking-[0.2em] font-black hover:bg-red-500/20 transition-colors"
          >
            🗑 Annulla
          </button>
        )}
        {onEdit && (
          <button
            onClick={onEdit}
            className="px-3 py-1.5 rounded-full border border-primary/30 bg-primary/10 text-primary text-[9px] uppercase tracking-[0.2em] font-black hover:bg-primary/20 transition-colors"
          >
            ✎ Modifica
          </button>
        )}
      </div>
    </div>
  </motion.div>
);

const EmptyState = ({ message }) => (
  <div className="py-20 text-center glass border-dashed bg-transparent border-white/10 opacity-20 rounded-[2.5rem]">
    <p className="text-[10px] uppercase tracking-[0.4em] font-black">{message}</p>
  </div>
);

export default BookingDashboard;

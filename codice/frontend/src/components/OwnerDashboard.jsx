import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Plane, Plus, Calendar, Users, TrendingUp, Settings, MapPin, Clock } from 'lucide-react';
import AddJetOverlay from './AddJetOverlay';
import { ownerService } from '../services/api';

const OwnerDashboard = ({ user }) => {
  const [jets, setJets] = useState([]);
  const [statsData, setStatsData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isAddJetOpen, setIsAddJetOpen] = useState(false);
  const [activeMenu, setActiveMenu] = useState(null);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const data = await ownerService.getStats(user);
        setJets(data.jets || []);
        setStatsData(data);
      } catch (error) {
        console.error("Error fetching owner stats:", error);
      } finally {
        setLoading(false);
      }
    };
    if (user) fetchStats();
  }, [user]);

  const toggleMenu = (id) => {
    setActiveMenu(activeMenu === id ? null : id);
  };

  const handleDeleteJet = async (id) => {
    try {
      await ownerService.deleteJet(id);
      setJets(jets.filter(j => j.id !== id));
      setActiveMenu(null);
    } catch (error) {
      console.error("Error deleting jet:", error);
      alert(error.message || "Errore nell'eliminazione del jet.");
    }
  };

  const handleAddJet = async (newJet) => {
    try {
      // Aggiungiamo lo username del proprietario
      await ownerService.addJet({ ...newJet, username: user });
      // Ricarichiamo i dati per avere la versione aggiornata
      const data = await ownerService.getStats(user);
      setJets(data.jets || []);
      setStatsData(data);
    } catch (error) {
      console.error("Error adding jet:", error);
      alert(error.message || "Errore nell'aggiunta del jet. Verifica che il modello esista.");
    }
  };

  const handleStandByJet = async (id) => {
    try {
      await ownerService.toggleStandBy(id);
      setJets(jets.map(j => j.id === id ? { 
        ...j, 
        status: j.status === 'STANDBY' ? 'AVAILABLE' : 'STANDBY' 
      } : j));
      setActiveMenu(null);
    } catch (error) {
      console.error("Error toggling standby:", error);
      alert(error.message || "Errore nel cambio stato del jet.");
    }
  };

  const stats = [
    { label: 'Rendimento Mensile', value: `€${statsData?.monthlyEarnings?.toLocaleString() || '0'}`, icon: TrendingUp },
    { label: 'Voli Completati', value: statsData?.completedFlights?.toString() || '0', icon: Plane },
    { label: 'Ore di Volo', value: `${Math.round(statsData?.flightHours || 0)}h`, icon: Clock },
    { label: 'Nuovi Clienti', value: statsData?.newCustomers?.toString() || '0', icon: Users },
  ];

  return (
    <div className="space-y-16 animate-fade-in" style={{ paddingTop: '160px' }}>
      {/* Welcome Header */}
      <div className="relative overflow-hidden rounded-[3rem] glass p-16 border-white/12 shadow-2xl">
        <div className="relative z-10 flex flex-col md:flex-row justify-between items-center gap-12">
          <div className="text-center md:text-left">
            <h1 className="text-5xl md:text-7xl font-heading mb-6 uppercase text-white leading-tight">
              <span className="normal-case text-luxury">La tua</span> <br/>
              <span className="text-gradient-gold text-luxury lowercase px-2">Flotta</span>
            </h1>
            <p className="text-slate-300 text-[10px] uppercase tracking-[0.5em] font-black max-w-md">Gestisci i tuoi asset e ottimizza i tuoi ricavi con Jetly.</p>
          </div>
          <button 
            onClick={() => setIsAddJetOpen(true)}
            className="btn-primary !px-12 !py-6 flex items-center gap-4 group text-[10px] uppercase tracking-[0.4em] font-black"
          >
            <Plus className="w-5 h-5 text-black" />
            Aggiungi Aeromobile
          </button>
        </div>
        <div className="absolute top-0 right-0 p-12 opacity-[0.03]">
           <Settings className="w-80 h-80 rotate-12" />
        </div>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
        {stats.map((stat, i) => {
          const Icon = stat.icon;
          return (
            <motion.div 
              key={i}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.1 }}
              className="glass p-8 rounded-[2rem] border-white/15 shadow-xl hover:border-primary/40 transition-all group"
            >
              <div className="flex items-center gap-4 mb-6">
                <div className="w-10 h-10 rounded-xl bg-primary/5 flex items-center justify-center text-primary border border-primary/10">
                  <Icon className="w-5 h-5" />
                </div>
                <span className="text-[9px] uppercase tracking-[0.3em] font-black text-slate-300">{stat.label}</span>
              </div>
              <div className="text-3xl font-heading text-white">{stat.value}</div>
            </motion.div>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-16">
        {/* Your Jets */}
        <div className="lg:col-span-2 space-y-10">
          <div className="flex items-center gap-5">
            <div className="w-12 h-12 rounded-2xl bg-primary/5 border border-primary/10 flex items-center justify-center text-primary shadow-lg shadow-primary/5">
              <Plane className="w-6 h-6" />
            </div>
            <h2 className="text-3xl font-heading uppercase tracking-tighter text-white"><span className="normal-case text-luxury">I tuoi</span> <span className="text-gradient-gold text-luxury lowercase px-2">Jet</span></h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            {jets && Array.isArray(jets) && jets.length > 0 ? (
              jets.map((jet, i) => (
                <motion.div 
                  key={jet.id || i}
                  whileHover={{ y: -5 }}
                  className={`glass p-10 rounded-[2.5rem] border-white/15 relative group shadow-2xl ${activeMenu === jet.id ? 'z-50' : 'z-0'}`}
                >
                  <div className="absolute top-10 right-10">
                     <div className={`px-4 py-1.5 rounded-full text-[8px] font-black uppercase tracking-[0.3em] border ${jet.status === 'In Volo' ? 'text-blue-400 border-blue-400/20 bg-blue-400/5' : jet.status === 'STANDBY' ? 'text-amber-500 border-amber-500/20 bg-amber-500/5' : 'text-green-500 border-green-500/20 bg-green-500/5'}`}>
                      {jet.status === 'STANDBY' ? 'In Stand-by' : jet.status || 'Disponibile'}
                     </div>
                  </div>
                  <div className="space-y-8">
                    <div>
                      <div className="text-[9px] text-slate-400 uppercase tracking-[0.3em] font-black mb-1">{jet.id}</div>
                      <div className="text-2xl font-heading text-white uppercase tracking-tighter">{jet.nomeModello}</div>
                    </div>
                    <div className="pt-8 border-t border-white/5 flex justify-between items-end">
                      <div>
                        <div className="text-[9px] text-slate-400 uppercase tracking-[0.2em] font-black mb-1">Base Operativa</div>
                        <div className="text-xl text-gradient-gold font-black">{jet.aeroportoBaseIATA || 'TBD'}</div>
                      </div>
                    <div className="relative">
                      <button 
                        onClick={() => toggleMenu(jet.id)}
                        className="p-3 glass rounded-xl hover:bg-white/5 transition-colors border-white/10 group-hover:border-primary/50 relative z-10"
                      >
                        <Settings className="w-4 h-4 text-gray-500 group-hover:text-primary" />
                      </button>
                      
                      {activeMenu === jet.id && (
                         <div className="absolute top-full right-0 mt-3 w-52 bg-[#0B101E] rounded-2xl border border-white/10 overflow-hidden shadow-[0_20px_40px_rgba(0,0,0,0.8)] z-50">
                          <button 
                            onClick={() => handleStandByJet(jet.id)}
                            className="w-full text-left px-5 py-4 text-[9px] uppercase font-black tracking-widest text-slate-300 hover:bg-white/5 transition-colors border-b border-white/5"
                          >
                            {jet.status === 'STANDBY' ? 'Rendi Disponibile' : 'Metti in Stand-by'}
                          </button>
                          <button 
                            onClick={() => handleDeleteJet(jet.id)}
                            className="w-full text-left px-5 py-4 text-[9px] uppercase font-black tracking-widest text-red-400 hover:bg-red-500/10 transition-colors"
                          >
                            Elimina Definitivamente
                          </button>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </motion.div>
            ))
            ) : (
                <div className="col-span-1 md:col-span-2 py-20 text-center glass border-dashed bg-transparent border-white/10 opacity-20 rounded-[2.5rem]">
                    <p className="text-[10px] uppercase tracking-[0.4em] font-black">Nessun aeromobile registrato.</p>
                </div>
            )}
          </div>
        </div>

        {/* Recent Activity */}
        <div className="space-y-10">
          <div className="flex items-center gap-5">
            <div className="w-12 h-12 rounded-2xl bg-white/2 border border-white/5 flex items-center justify-center text-gray-400">
              <Calendar className="w-6 h-6" />
            </div>
            <h2 className="text-3xl font-heading uppercase tracking-tighter text-gray-400 font-light px-2"><span className="normal-case text-luxury">Attività</span></h2>
          </div>

          <div className="glass p-8 rounded-[2.5rem] border-white/12 divide-y divide-white/10 shadow-2xl">
            {statsData?.recentActivities?.length > 0 ? (
              statsData.recentActivities.map((activity, i) => (
                <div key={i} className="py-6 first:pt-0 last:pb-0 group">
                  <div className="flex items-center justify-between mb-3 text-[9px] uppercase tracking-[0.2em] font-black">
                    <span className="text-primary">{activity.type}</span>
                    <span className="text-slate-400">
                      {activity.timestamp ? new Date(activity.timestamp).toLocaleDateString('it-IT', { day: '2-digit', month: '2-digit' }) : 'N/A'}
                    </span>
                  </div>
                  <div className="text-white font-medium mb-1">
                    {activity.customerName} <span className="text-slate-300 text-xs font-light">ha scelto {activity.jetId}</span>
                  </div>
                  <div className="text-[10px] text-slate-400 flex items-center gap-2">
                    <MapPin className="w-3 h-3" /> {activity.fromIATA} → {activity.toIATA}
                  </div>
                </div>
              ))
            ) : (
                <div className="py-10 text-center opacity-30 text-[10px] uppercase font-black tracking-widest">
                    Nessuna attività recente.
                </div>
            )}
          </div>
        </div>
      </div>

      <AddJetOverlay 
        isOpen={isAddJetOpen} 
        onClose={() => setIsAddJetOpen(false)} 
        onAddJet={handleAddJet} 
      />
    </div>
  );
};

export default OwnerDashboard;

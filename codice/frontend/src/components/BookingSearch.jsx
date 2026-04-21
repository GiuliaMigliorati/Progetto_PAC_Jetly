import React, { useState, useEffect } from 'react';
import { MapPin, Calendar, Users, Search, ArrowRightLeft } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import { flightService } from '../services/api';

const BookingSearch = ({ onSearch }) => {
  const [formData, setFormData] = useState({
    from: '',
    to: '',
    date: '',
    returnDate: '',
    passengers: 1,
    type: 'one-way'
  });
  
  const [cities, setCities] = useState([]);
  const [showFromSuggestions, setShowFromSuggestions] = useState(false);
  const [showToSuggestions, setShowToSuggestions] = useState(false);

  useEffect(() => {
    const loadCities = async () => {
      try {
        const data = await flightService.getCities();
        setCities(data);
      } catch (error) {
        console.error("Error loading cities:", error);
      }
    };
    loadCities();
  }, []);

  const filteredFrom = cities.filter(c => 
    c.toLowerCase().includes(formData.from.toLowerCase()) && formData.from !== c
  );

  const filteredTo = cities.filter(c => 
    c.toLowerCase().includes(formData.to.toLowerCase()) && formData.to !== c
  );

  const handleSearch = () => {
    if (!formData.from || !formData.to || !formData.date || (formData.type === 'round-trip' && !formData.returnDate)) {
      alert("Compila tutti i campi richiesti.");
      return;
    }
    if (formData.from.toLowerCase().trim() === formData.to.toLowerCase().trim()) {
      alert("Città di partenza e arrivo non possono coincidere.");
      return;
    }
    onSearch(formData);
  };

  return (
    <motion.div 
      initial={{ y: 40, opacity: 0 }}
      animate={{ y: 0, opacity: 1 }}
      transition={{ delay: 0.5, duration: 0.8 }}
      className="glass p-1 shadow-[0_40px_120px_rgba(0,0,0,0.6)] border-white/5"
    >
      <div className="bg-bg-dark/60 backdrop-blur-3xl rounded-[inherit] p-10">
        <div className="flex gap-10 mb-10 border-b border-white/5 pb-5">
          <button 
            onClick={() => setFormData({...formData, type: 'round-trip'})}
            className={`text-[10px] uppercase tracking-[0.3em] font-bold pb-2 transition-all duration-300 ${formData.type === 'round-trip' ? 'text-primary border-b-2 border-primary' : 'text-slate-400 hover:text-white'}`}
          >
            Andata e Ritorno
          </button>
          <button 
            onClick={() => setFormData({...formData, type: 'one-way'})}
            className={`text-[10px] uppercase tracking-[0.3em] font-bold pb-2 transition-all duration-300 ${formData.type === 'one-way' ? 'text-primary border-b-2 border-primary' : 'text-slate-400 hover:text-white'}`}
          >
            Solo Andata
          </button>
        </div>
        
        <div className={`grid grid-cols-1 ${formData.type === 'round-trip' ? 'lg:grid-cols-5' : 'lg:grid-cols-4'} gap-10`}>
          
          {/* Partenza */}
          <div className="relative group">
            <label className="flex items-center gap-2 text-[11px] uppercase font-bold text-white tracking-[0.2em] mb-4 group-focus-within:text-primary transition-colors">
              <MapPin className="w-4 h-4 text-primary" /> Partenza
            </label>
            <div className="relative">
              <input 
                type="text" 
                placeholder="Città di origine" 
                className="input-custom placeholder:text-white/60 text-sm py-4 border-white/30 text-white font-bold"
                value={formData.from}
                onChange={(e) => {
                  setFormData({...formData, from: e.target.value});
                  setShowFromSuggestions(true);
                }}
                onFocus={() => setShowFromSuggestions(true)}
              />
              
              <AnimatePresence>
                {showFromSuggestions && filteredFrom.length > 0 && (
                  <motion.div 
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: 10 }}
                    className="absolute z-50 left-0 right-0 mt-3 glass border border-white/10 rounded-2xl shadow-2xl overflow-hidden"
                  >
                    {filteredFrom.map(city => (
                      <button 
                        key={city}
                        className="w-full text-left px-5 py-4 text-xs font-bold uppercase tracking-widest hover:bg-white/5 transition-colors border-b border-white/5 last:border-none"
                        onClick={() => {
                          setFormData({...formData, from: city});
                          setShowFromSuggestions(false);
                        }}
                      >
                        {city}
                      </button>
                    ))}
                  </motion.div>
                )}
              </AnimatePresence>
            </div>
          </div>

          {/* Destinazione */}
          <div className="relative group">
            <label className="flex items-center gap-2 text-[11px] uppercase font-bold text-white tracking-[0.2em] mb-4 group-focus-within:text-primary transition-colors">
              <MapPin className="w-4 h-4 text-primary" /> Destinazione
            </label>
            <input 
              type="text" 
              placeholder="Città di arrivo" 
              className="input-custom placeholder:text-white/60 text-sm py-4 border-white/30 text-white font-bold"
              value={formData.to}
              onChange={(e) => {
                setFormData({...formData, to: e.target.value});
                setShowToSuggestions(true);
              }}
              onFocus={() => setShowToSuggestions(true)}
            />
            
            <AnimatePresence>
              {showToSuggestions && filteredTo.length > 0 && (
                <motion.div 
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: 10 }}
                  className="absolute z-50 left-0 right-0 mt-3 glass border border-white/10 rounded-2xl shadow-2xl overflow-hidden"
                >
                  {filteredTo.map(city => (
                    <button 
                      key={city}
                      className="w-full text-left px-5 py-4 text-xs font-bold uppercase tracking-widest hover:bg-white/5 transition-colors border-b border-white/5 last:border-none"
                      onClick={() => {
                        setFormData({...formData, to: city});
                        setShowToSuggestions(false);
                      }}
                    >
                      {city}
                    </button>
                  ))}
                </motion.div>
              )}
            </AnimatePresence>
          </div>

          {/* Data & Pax */}
          <div className={`grid ${formData.type === 'round-trip' ? 'grid-cols-3' : 'grid-cols-2'} gap-6 ${formData.type === 'round-trip' ? 'col-span-1 lg:col-span-2' : ''}`}>
            <div className="group">
              <label className="flex items-center gap-2 text-[11px] uppercase font-bold text-white tracking-[0.2em] mb-4 group-focus-within:text-primary transition-colors">
                <Calendar className="w-4 h-4 text-primary" /> {formData.type === 'round-trip' ? 'Andata' : 'Data'}
              </label>
              <div className="relative">
                <input 
                  type="date" 
                  className={`input-custom ${formData.date && formData.date < new Date().toISOString().split('T')[0] ? 'border-red-500/50 text-red-200' : ''}`}
                  min={new Date().toISOString().split('T')[0]}
                  value={formData.date}
                  onChange={(e) => setFormData({...formData, date: e.target.value})}
                />
                {formData.date && formData.date < new Date().toISOString().split('T')[0] && (
                  <div className="absolute top-full left-0 mt-2 text-red-400 text-[8px] font-black uppercase tracking-widest leading-tight bg-red-500/10 px-2 py-1 rounded backdrop-blur-md border border-red-500/20">
                    Impossibile selezionare una data nel passato
                  </div>
                )}
              </div>
            </div>
            {formData.type === 'round-trip' && (
              <div className="group">
                <label className="flex items-center gap-2 text-[11px] uppercase font-bold text-white tracking-[0.2em] mb-4 group-focus-within:text-primary transition-colors">
                  <Calendar className="w-4 h-4 text-primary" /> Ritorno
                </label>
                <div className="relative">
                  <input 
                    type="date" 
                    className={`input-custom ${formData.returnDate && formData.returnDate < (formData.date || new Date().toISOString().split('T')[0]) ? 'border-red-500/50 text-red-200' : ''}`}
                    min={formData.date || new Date().toISOString().split('T')[0]}
                    value={formData.returnDate}
                    onChange={(e) => setFormData({...formData, returnDate: e.target.value})}
                  />
                  {formData.returnDate && formData.returnDate < (formData.date || new Date().toISOString().split('T')[0]) && (
                    <div className="absolute top-full left-0 mt-2 text-red-400 text-[8px] font-black uppercase tracking-widest leading-tight bg-red-500/10 px-2 py-1 rounded backdrop-blur-md border border-red-500/20 z-10">
                      Impossibile selezionare una data nel passato
                    </div>
                  )}
                </div>
              </div>
            )}
            <div className="group">
              <label className="flex items-center gap-2 text-[11px] uppercase font-bold text-white tracking-[0.2em] mb-4 group-focus-within:text-primary transition-colors">
                <Users className="w-4 h-4 text-primary" /> Pax
              </label>
              <select 
                className="input-custom text-xs font-bold uppercase tracking-wider"
                value={formData.passengers}
                onChange={(e) => setFormData({...formData, passengers: parseInt(e.target.value)})}
              >
                {[1,2,3,4,5,6,7,8,12].map(n => <option key={n} value={n} className="bg-bg-dark text-white">{n} Ospiti</option>)}
              </select>
            </div>
          </div>

          {/* Search Button */}
          <div className="flex items-end">
            <motion.button 
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              onClick={handleSearch}
              className="btn-primary w-full h-[3.5rem] flex items-center justify-center gap-4 text-xs uppercase tracking-[0.3em] font-black"
            >
              <Search className="w-4 h-4" />
              Verifica Disponibilità
            </motion.button>
          </div>
        </div>
      </div>
    </motion.div>
  );
};

export default BookingSearch;

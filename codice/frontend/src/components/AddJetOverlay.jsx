import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Plane, Hash, ArrowRight, MapPin } from 'lucide-react';
import { flightService, ownerService, API_BASE_URL } from '../services/api';

const AddJetOverlay = ({ isOpen, onClose, onAddJet }) => {
  const [formData, setFormData] = useState({
    model: '',
    plate: '',
    baseIATA: '',
  });
  const [airports, setAirports] = useState([]);
  const [jetModels, setJetModels] = useState([]);

  useEffect(() => {
    if (isOpen) {
      // Carichiamo tutti gli aeroporti per semplicità
      fetch(`${API_BASE_URL}/flights/airports/all`) // Assumiamo esista o usiamo getCities se vogliamo una lista piatta di codici
        .then(res => res.json())
        .then(data => setAirports(Array.isArray(data) ? data : []))
        .catch(err => {
          console.error(err);
          setAirports([]);
        });
      ownerService.getModels()
        .then(data => setJetModels(Array.isArray(data) ? data : []))
        .catch(err => {
          console.error(err);
          setJetModels([]);
        });
    }
  }, [isOpen]);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!formData.model || !formData.plate || !formData.baseIATA) return;

    onAddJet({
      id: formData.plate.toUpperCase(),
      nomeModello: formData.model,
      aeroportoBaseIATA: formData.baseIATA,
      numPasseggeri: 8, // Default o dedotto
    });
    setFormData({ model: '', plate: '', baseIATA: '' });
    onClose();
  };

  if (!isOpen) return null;

  return (
    <AnimatePresence>
      <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
        <motion.div 
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          onClick={onClose}
          className="absolute inset-0 bg-black/80 backdrop-blur-sm"
        />
        
        <motion.div 
          initial={{ scale: 0.95, opacity: 0, y: 20 }}
          animate={{ scale: 1, opacity: 1, y: 0 }}
          exit={{ scale: 0.95, opacity: 0, y: 20 }}
          className="relative w-full max-w-lg glass p-12 shadow-2xl border-white/10 overflow-hidden rounded-[3rem]"
        >
          {/* Background Decorative Element */}
          <div className="absolute -top-32 -right-32 w-64 h-64 bg-primary/10 rounded-full blur-3xl -z-10"></div>
          <div className="absolute -bottom-32 -left-32 w-64 h-64 bg-primary/5 rounded-full blur-3xl -z-10"></div>
          
          <button onClick={onClose} className="absolute top-8 right-8 text-slate-400 hover:text-white transition-colors p-2 glass rounded-full">
            <X className="w-5 h-5" />
          </button>

          <div className="text-center mb-12">
            <h2 className="text-4xl font-heading mb-3 tracking-tighter text-white uppercase">
              Aggiungi <span className="text-gradient-gold text-luxury normal-case px-1">Jet</span>
            </h2>
            <p className="text-slate-300 text-[10px] uppercase tracking-[0.4em] font-black">
              Espandi la tua flotta privata
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            
            <div className="relative group">
              <Plane className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors" />
              <select 
                className="input-custom input-with-icon appearance-none"
                value={formData.model}
                onChange={(e) => setFormData({...formData, model: e.target.value})}
                required
              >
                <option value="">Seleziona Modello Aeromobile</option>
                {jetModels.map(model => (
                    <option key={model} value={model}>{model}</option>
                ))}
              </select>
            </div>

            <div className="relative group">
              <Hash className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors" />
              <input 
                type="text" 
                placeholder="Targa / Registrazione (es. LX-JET)" 
                className="input-custom input-with-icon uppercase"
                value={formData.plate}
                onChange={(e) => setFormData({...formData, plate: e.target.value})}
                required
              />
            </div>

            <div className="relative group">
              <MapPin className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors" />
              <select 
                className="input-custom input-with-icon appearance-none"
                value={formData.baseIATA}
                onChange={(e) => setFormData({...formData, baseIATA: e.target.value})}
                required
              >
                <option value="">Seleziona Base Operativa</option>
                {Array.isArray(airports) && airports.map(airport => (
                    <option key={airport.codiceIATA || airport} value={airport.codiceIATA || airport}>
                      {airport.codiceIATA || airport} {airport.nome ? `- ${airport.nome}` : ''}
                    </option>
                ))}
              </select>
            </div>

            <button 
              type="submit" 
              className="btn-primary w-full py-6 flex items-center justify-center gap-4 mt-6 text-[10px] uppercase tracking-[0.4em] font-black group"
            >
              Conferma Inserimento
              <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </button>
          </form>
        </motion.div>
      </div>
    </AnimatePresence>
  );
};

export default AddJetOverlay;

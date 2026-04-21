import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Mail, Lock, User, Shield, ArrowRight } from 'lucide-react';
import { authService } from '../services/api';

const AuthOverlay = ({ isOpen, onClose, onLoginSuccess }) => {
  const [isLogin, setIsLogin] = useState(true);
  const [formData, setFormData] = useState({
    nome: '',
    cognome: '',
    email: '',
    username: '',
    password: '',
    role: false // false = Customer, true = Owner
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (isLogin) {
        const response = await authService.login({
          username: formData.username,
          password: formData.password
        });
        if (response && response.token) {
          localStorage.setItem('token', response.token);
          onLoginSuccess(formData.username, response.role);
          onClose();
        } else {
          setError("Credenziali non valide");
        }
      } else {
        await authService.register(formData);
        setIsLogin(true);
        alert("Registrazione completata con successo! Ora puoi accedere.");
      }
    } catch (err) {
      console.error("Auth error:", err);
      let displayError = err.message;
      
      try {
        // Tenta di parsare se è un JSON (per gli errori di validazione)
        const parsed = JSON.parse(err.message);
        if (typeof parsed === 'object') {
          displayError = Object.entries(parsed)
            .map(([field, msg]) => `${msg}`)
            .join(' | ');
        }
      } catch (e) {
        // Non è un JSON, usa il messaggio originale
      }

      if (err.message.includes("Failed to fetch") || err.name === "TypeError") {
        setError("Impossibile connettersi al server. Verifica che il backend sia attivo.");
      } else {
        setError(displayError);
      }
    } finally {
      setLoading(false);
    }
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
            <h2 className="text-4xl font-heading uppercase mb-3 tracking-tighter text-white">
              {isLogin ? 'Welcome ' : 'Join '} 
              <span className="text-gradient-gold text-luxury lowercase px-1">Jetly</span>
            </h2>
            <p className="text-slate-300 text-[10px] uppercase tracking-[0.4em] font-black">
              {isLogin ? 'Accedi alla tua flotta privata' : 'Inizia il tuo viaggio esclusivo'}
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            {!isLogin && (
              <div className="grid grid-cols-2 gap-4">
                <div className="relative group">
                  <User className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
                  <input 
                    type="text" 
                    placeholder="Nome" 
                    className="input-custom input-with-icon"
                    value={formData.nome}
                    onChange={(e) => setFormData({...formData, nome: e.target.value})}
                    required
                  />
                </div>
                <div className="relative group">
                  <User className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
                  <input 
                    type="text" 
                    placeholder="Cognome" 
                    className="input-custom input-with-icon"
                    value={formData.cognome}
                    onChange={(e) => setFormData({...formData, cognome: e.target.value})}
                    required
                  />
                </div>
              </div>
            )}

            {!isLogin && (
              <div className="relative group">
                <Mail className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
                <input 
                  type="email" 
                  placeholder="Indirizzo Email" 
                  className="input-custom input-with-icon"
                  value={formData.email}
                  onChange={(e) => setFormData({...formData, email: e.target.value})}
                  required
                />
              </div>
            )}
            
            <div className="relative group">
              <User className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors" />
              <input 
                type="text" 
                placeholder="Nome Utente" 
                className="input-custom input-with-icon"
                value={formData.username}
                onChange={(e) => setFormData({...formData, username: e.target.value})}
                required
              />
            </div>

            <div className="relative group">
              <Lock className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors" />
              <input 
                type="password" 
                placeholder="Password" 
                className="input-custom input-with-icon"
                value={formData.password}
                onChange={(e) => setFormData({...formData, password: e.target.value})}
                required
              />
            </div>

            {!isLogin && (
              <div className="p-6 glass rounded-[2rem] border border-white/10 space-y-4">
                <div className="flex items-center gap-3">
                  <Shield className="w-5 h-5 text-primary" />
                  <span className="text-[10px] uppercase tracking-[0.3em] text-slate-300 font-black">Tipologia di Account</span>
                </div>
                <div className="flex gap-8">
                  <button 
                    type="button"
                    onClick={() => setFormData({...formData, role: false})}
                    className={`text-[10px] uppercase tracking-[0.2em] font-black transition-colors ${!formData.role ? 'text-primary' : 'text-slate-400 hover:text-slate-200'}`}
                  >
                    Cliente
                  </button>
                  <button 
                    type="button"
                    onClick={() => setFormData({...formData, role: true})}
                    className={`text-[10px] uppercase tracking-[0.2em] font-black transition-colors ${formData.role ? 'text-primary' : 'text-slate-400 hover:text-slate-200'}`}
                  >
                    Proprietario
                  </button>
                </div>
              </div>
            )}

            {error && <p className="text-red-500 text-[10px] uppercase text-center font-black tracking-widest bg-red-500/10 py-3 rounded-xl">{error}</p>}

            <button 
              type="submit" 
              disabled={loading}
              className="btn-primary w-full py-6 flex items-center justify-center gap-4 mt-6 text-[10px] uppercase tracking-[0.4em] font-black group"
            >
              {loading ? 'In corso...' : (isLogin ? 'Entra nel Club' : 'Crea il tuo Account')}
              <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </button>
          </form>

          <div className="mt-12 text-center">
            <button 
              onClick={() => setIsLogin(!isLogin)}
              className="text-[10px] text-slate-400 hover:text-primary transition-all uppercase tracking-[0.3em] font-black border-b border-white/5 hover:border-primary pb-1"
            >
              {isLogin ? "Non hai un account? Registrati" : "Hai già un account? Accedi"}
            </button>
          </div>
        </motion.div>
      </div>
    </AnimatePresence>
  );
};

export default AuthOverlay;

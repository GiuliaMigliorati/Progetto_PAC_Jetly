import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { Mail, Lock, User, Shield, ArrowRight } from 'lucide-react';
import { authService } from '../services/api';

const AuthModule = ({ onLoginSuccess }) => {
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
          // Usiamo il ruolo restituito dal backend
          onLoginSuccess(formData.username, response.role);
        } else {
          setError("Credenziali non valide");
        }
      } else {
        await authService.register(formData);
        setIsLogin(true);
        alert("Registrazione completata! Ora puoi accedere.");
      }
    } catch (err) {
      console.error("Auth error:", err);
      let displayError = err.message;
      
      try {
        const parsed = JSON.parse(err.message);
        if (typeof parsed === 'object') {
          displayError = Object.entries(parsed)
            .map(([field, msg]) => `${msg}`)
            .join(' | ');
        }
      } catch (e) {
        // Non è un JSON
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

  return (
    <div className="w-full max-w-md mx-auto glass p-10 border-white/10 relative overflow-hidden rounded-3xl shadow-2xl">
      {/* Decorative background blur */}
      <div className="absolute -top-20 -right-20 w-40 h-40 bg-primary/10 rounded-full blur-3xl -z-10"></div>
      <div className="absolute -bottom-20 -left-20 w-40 h-40 bg-primary/5 rounded-full blur-3xl -z-10"></div>
      
      <div className="text-center mb-10">
        <h2 className="text-3xl font-heading uppercase mb-3 tracking-tighter text-white">
          {isLogin ? 'Welcome ' : 'Join '} 
          <span className="text-gradient-gold text-luxury lowercase px-1">Jetly</span>
        </h2>
        <div className="flex justify-center gap-6 mt-6">
          <button 
            type="button"
            onClick={() => setIsLogin(true)}
            className={`text-[10px] uppercase tracking-[0.3em] font-bold pb-2 border-b-2 transition-all duration-300 ${isLogin ? 'border-primary text-white' : 'border-transparent text-slate-400 hover:text-slate-200'}`}
          >
            Sign In
          </button>
          <button 
            type="button"
            onClick={() => setIsLogin(false)}
            className={`text-[10px] uppercase tracking-[0.3em] font-bold pb-2 border-b-2 transition-all duration-300 ${!isLogin ? 'border-primary text-white' : 'border-transparent text-slate-400 hover:text-slate-200'}`}
          >
            Register
          </button>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="space-y-5">
        {!isLogin && (
          <div className="grid grid-cols-2 gap-4">
            <div className="relative group">
              <User className="absolute left-5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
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
              <User className="absolute left-5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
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
            <Mail className="absolute left-5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
            <input 
              type="email" 
              placeholder="Email Address" 
              className="input-custom input-with-icon"
              value={formData.email}
              onChange={(e) => setFormData({...formData, email: e.target.value})}
              required
            />
          </div>
        )}
        
        <div className="relative group">
          <User className="absolute left-5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
          <input 
            type="text" 
            placeholder="Username" 
            className="input-custom input-with-icon"
            value={formData.username}
            onChange={(e) => setFormData({...formData, username: e.target.value})}
            required
          />
        </div>

        <div className="relative group">
          <Lock className="absolute left-5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400 group-focus-within:text-primary transition-colors z-10" />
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
          <div className="p-4 glass rounded-2xl border-white/5 space-y-3">
            <div className="flex items-center gap-3">
              <Shield className="w-4 h-4 text-primary" />
              <span className="text-[9px] uppercase tracking-[0.2em] text-slate-300 font-bold">Tipo di Account</span>
            </div>
            <div className="flex gap-10">
              <button 
                type="button"
                onClick={() => setFormData({...formData, role: false})}
                className={`text-[10px] uppercase tracking-[0.2em] font-black transition-all ${!formData.role ? 'text-primary scale-110' : 'text-slate-400 hover:text-slate-200'}`}
              >
                Cliente
              </button>
              <button 
                type="button"
                onClick={() => setFormData({...formData, role: true})}
                className={`text-[10px] uppercase tracking-[0.2em] font-black transition-all ${formData.role ? 'text-primary scale-110' : 'text-slate-400 hover:text-slate-200'}`}
              >
                Proprietario
              </button>
            </div>
          </div>
        )}

        {error && <p className="text-red-500 text-[10px] uppercase text-center font-bold tracking-widest bg-red-500/10 py-2 rounded-lg">{error}</p>}

        <button 
          type="submit" 
          disabled={loading}
          className="btn-primary w-full py-5 flex items-center justify-center gap-3 mt-4 text-[10px] uppercase tracking-[0.3em] font-black group"
        >
          {loading ? 'Processing...' : (isLogin ? 'Entra in Jetly' : 'Crea Account')}
          <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
        </button>
      </form>
    </div>
  );
};

export default AuthModule;

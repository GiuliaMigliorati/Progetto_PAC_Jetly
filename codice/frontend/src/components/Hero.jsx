import React from 'react';
import { motion } from 'framer-motion';
import { ChevronDown } from 'lucide-react';

const Hero = ({ children }) => {
  return (
    <section className="relative min-h-screen flex flex-col bg-[var(--bg-dark)] pt-[120px]">
      <div className="absolute inset-0 z-0 overflow-hidden">
        <img 
          src="src/assets/premium-hero.png" 
          alt="Luxury Private Jet" 
          className="w-full h-full object-cover brightness-[0.35] scale-105"
        />
        <div className="absolute inset-0 bg-gradient-to-b from-dark-900/60 via-transparent to-[var(--bg-dark)]"></div>
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_center,_transparent_0%,_rgba(3,7,18,0.8)_100%)]"></div>
      </div>
      
      <div className="flex-1 flex flex-col w-full">
        <div className="container-custom relative z-10 w-full my-auto pb-20 pt-8">
        <div className="grid lg:grid-cols-2 gap-20 items-center">
          <motion.div 
            initial={{ opacity: 0, x: -50 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 1, ease: "easeOut" }}
          >

            <h1 className="text-5xl md:text-7xl mb-8 leading-[0.85] tracking-tighter font-heading uppercase font-black text-white">
              Elevate Your <br />
              <span className="text-gradient-gold text-luxury lowercase px-2">Journey</span>
            </h1>
            
            <p className="text-lg text-slate-300 mb-12 max-w-xl font-light leading-relaxed">
              Jetly ridefinisce lo standard del viaggio privato. Una piattaforma esclusiva dove il lusso incontra l'efficienza operativa.
            </p>

            <div className="grid md:grid-cols-2 gap-10 mb-12">
              <div className="group space-y-5 p-10 glass rounded-[2.5rem] border border-white/10 hover:border-primary/20 transition-all duration-500 shadow-2xl">
                <h3 className="text-primary font-heading uppercase tracking-[0.3em] text-xs font-black">Per i Clienti</h3>
                <p className="text-slate-200 text-sm leading-relaxed font-light">
                  Accedi alla selezione più esclusiva di jet privati. Prenota con flessibilità totale e un servizio concierge dedicato 24/7.
                </p>
              </div>
              <div className="group space-y-5 p-10 glass rounded-[2.5rem] border border-white/10 hover:border-primary/20 transition-all duration-500 shadow-2xl">
                <h3 className="text-primary font-heading uppercase tracking-[0.3em] text-xs font-black">Per i Proprietari</h3>
                <p className="text-slate-200 text-sm leading-relaxed font-light">
                  Ottimizza la gestione del tuo asset. Genera rendita dal tuo jet quando non lo utilizzi con la nostra rete globale d'eccellenza.
                </p>
              </div>
            </div>
            
            {/* CTAs removed for minimal gatekeeper landing */}
          </motion.div>

          <motion.div
             initial={{ opacity: 0, scale: 0.95 }}
             animate={{ opacity: 1, scale: 1 }}
             transition={{ duration: 0.8, delay: 0.2 }}
             className="w-full flex justify-center lg:justify-end pb-32"
          >
            {children}
          </motion.div>
        </div>
      </div>
      </div>

      {/* Footer Navigazione Hero (Trasparente su immagine, in line flow) */}
      <div className="w-full relative z-10 py-6 border-t border-white/10 bg-transparent flex-none">
        <div className="container-custom text-center text-gray-500 text-xs">
          <p>© 2024 Jetly Excellence. All rights reserved.</p>
        </div>
      </div>
    </section>
  );
};

export default Hero;

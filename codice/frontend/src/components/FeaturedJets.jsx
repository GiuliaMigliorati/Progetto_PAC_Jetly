import React from 'react';
import { motion } from 'framer-motion';
import { Wind, Gauge, Armchair } from 'lucide-react';

const FeaturedJets = () => {
  const jets = [
    {
      name: "Global 7500",
      type: "Ultra Long Range",
      image: "https://images.unsplash.com/photo-1540962351504-03099e0a754b?auto=format&fit=crop&q=80&w=800",
      specs: { pax: 19, range: "7,700nm", speed: "Mach 0.925" }
    },
    {
      name: "Gulfstream G650ER",
      type: "Business Jet",
      image: "https://images.unsplash.com/photo-1635345151240-60b69106dfdb?auto=format&fit=crop&q=80&w=800",
      specs: { pax: 16, range: "7,500nm", speed: "Mach 0.90" }
    },
    {
      name: "Cessna Citation Longitude",
      type: "Super Midsize",
      image: "https://images.unsplash.com/photo-1570710891163-6d3b5c47248b?auto=format&fit=crop&q=80&w=800",
      specs: { pax: 12, range: "3,500nm", speed: "Mach 0.84" }
    }
  ];

  return (
    <section className="py-32 bg-bg-dark border-t border-white/5 overflow-hidden">
      <div className="container-custom">
        <div className="flex flex-col md:flex-row justify-between items-end mb-20 gap-10">
          <div className="max-w-2xl">
            <h2 className="text-5xl md:text-7xl font-heading mb-8 leading-tight uppercase text-white">
              La Nostra <span className="text-gradient-gold text-luxury lowercase px-2">Flotta</span>
            </h2>
            <p className="text-lg text-slate-300 font-light leading-relaxed">Esplora la nostra selezione curata di aeromobili, dai jet executive agili agli ultra-long-range maestri del cielo.</p>
          </div>
          <button className="text-[10px] uppercase tracking-[0.4em] font-black text-primary border-b-2 border-primary/20 pb-3 hover:border-primary transition-all duration-300">Esplora l'intera Flotta</button>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-12">
          {jets.map((jet, i) => (
            <motion.div 
              key={i}
              initial={{ opacity: 0, y: 40 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.2, duration: 0.8 }}
              whileHover={{ y: -20 }}
              className="group relative h-[550px] rounded-[2.5rem] overflow-hidden glass border-white/5 shadow-2xl"
            >
              <img src={jet.image} alt={jet.name} className="absolute inset-0 w-full h-full object-cover grayscale group-hover:grayscale-0 group-hover:scale-110 transition-all duration-1000" />
              <div className="absolute inset-0 bg-gradient-to-t from-bg-dark via-bg-dark/40 to-transparent"></div>
              
              <div className="absolute bottom-0 left-0 right-0 p-10 transform translate-y-8 group-hover:translate-y-0 transition-all duration-700 ease-out">
                <div className="text-[10px] text-primary uppercase tracking-[0.3em] font-black mb-3">{jet.type}</div>
                <h3 className="text-4xl font-heading mb-8 text-white">{jet.name}</h3>
                
                <div className="grid grid-cols-3 gap-6 border-t border-white/10 pt-8">
                  <div className="text-center">
                    <Armchair className="w-5 h-5 mx-auto mb-3 text-primary opacity-60 group-hover:opacity-100 transition-opacity" />
                    <div className="text-[9px] text-slate-400 uppercase tracking-widest font-bold">{jet.specs.pax} Pax</div>
                  </div>
                  <div className="text-center border-x border-white/10 px-2">
                    <Wind className="w-5 h-5 mx-auto mb-3 text-primary opacity-60 group-hover:opacity-100 transition-opacity" />
                    <div className="text-[9px] text-slate-400 uppercase tracking-widest font-bold">{jet.specs.range}</div>
                  </div>
                  <div className="text-center">
                    <Gauge className="w-5 h-5 mx-auto mb-3 text-primary opacity-60 group-hover:opacity-100 transition-opacity" />
                    <div className="text-[9px] text-slate-400 uppercase tracking-widest font-bold">{jet.specs.speed}</div>
                  </div>
                </div>
              </div>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  );
};

export default FeaturedJets;

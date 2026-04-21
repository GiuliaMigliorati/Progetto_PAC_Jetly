import React from 'react';
import { motion } from 'framer-motion';
import { Target, Zap, ShieldCheck } from 'lucide-react';

const Features = () => {
  const features = [
    {
      icon: <Target className="w-6 h-6 text-primary" />,
      title: "Precision Management",
      desc: "Every detail of your itinerary is managed with surgical precision by our dedicated flight coordinators."
    },
    {
      icon: <Zap className="w-6 h-6 text-primary" />,
      title: "Swift Response",
      desc: "Ready for takeoff in as little as 2 hours. Our global network ensures immediate availability."
    },
    {
      icon: <ShieldCheck className="w-6 h-6 text-primary" />,
      title: "Safety First",
      desc: "Operating with safety standards that exceed FAA/EASA requirements. Only the finest pilots and crews."
    }
  ];

  return (
    <section className="py-32 bg-bg-dark border-t border-white/5">
      <div className="container-custom">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-16">
          {[
            {
              icon: <Target className="w-6 h-6 text-primary" />,
              title: "Gestione di Precisione",
              desc: "Ogni dettaglio del tuo itinerario è gestito con precisione chirurgica dai nostri coordinatori di volo dedicati."
            },
            {
              icon: <Zap className="w-6 h-6 text-primary" />,
              title: "Risposta Rapida",
              desc: "Pronti al decollo in sole 2 ore. La nostra rete globale garantisce disponibilità immediata ovunque tu sia."
            },
            {
              icon: <ShieldCheck className="w-6 h-6 text-primary" />,
              title: "Sicurezza Assoluta",
              desc: "Standard di sicurezza che superano i requisiti FAA/EASA. Solo i migliori piloti ed equipaggi al mondo."
            }
          ].map((f, i) => (
            <motion.div 
              key={i}
              initial={{ opacity: 0, y: 30 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.2, duration: 0.8 }}
              className="group space-y-6 p-8 glass rounded-3xl border border-white/10 hover:border-primary/20 transition-all duration-500"
            >
              <div className="w-16 h-16 flex items-center justify-center rounded-2xl bg-primary/5 border border-primary/10 group-hover:bg-primary/10 group-hover:border-primary/30 transition-all duration-500 shadow-xl shadow-primary/5">
                {f.icon}
              </div>
              <h3 className="text-2xl font-heading tracking-tight text-white group-hover:text-primary transition-colors">{f.title}</h3>
              <p className="text-slate-300 leading-relaxed font-light text-sm">{f.desc}</p>
              <div className="h-[2px] w-0 bg-gradient-to-right from-primary to-transparent group-hover:w-full transition-all duration-700"></div>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  );
};

export default Features;

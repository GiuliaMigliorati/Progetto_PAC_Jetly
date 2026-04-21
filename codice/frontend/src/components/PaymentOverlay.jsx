import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, CreditCard, ShieldCheck, CheckCircle, ArrowRight, AlertCircle } from 'lucide-react';
import { flightService } from '../services/api';

const PaymentOverlay = ({ isOpen, onClose, flightData, username, onPaymentComplete }) => {
  const [loading, setLoading] = useState(false);
  const [step, setStep] = useState('pay'); // 'pay', 'success'
  const [error, setError] = useState(null);

  // Reset step ogni volta che l'overlay si apre
  useEffect(() => {
    if (isOpen) {
      setStep('pay');
      setLoading(false);
      setError(null);
    }
  }, [isOpen]);

  const handlePay = async () => {
    setLoading(true);
    setError(null);
    try {
      // Simuliamo un piccolo delay per l'elaborazione del pagamento
      await new Promise(resolve => setTimeout(resolve, 1500));

      // Salviamo la prenotazione nel backend
      await flightService.book({
        jetId: flightData.jetId,
        fromIATA: flightData.from,
        toIATA: flightData.to,
        date: flightData.date + (flightData.date.includes('T') ? '' : 'T12:00:00'),
        passengers: parseInt(flightData.passengers) || 1,
        cost: flightData.price,
        username: username
      });

      setStep('success');
    } catch (err) {
      console.error("Booking error:", err);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDone = () => {
    onPaymentComplete();
    onClose();
  };

  return (
    <AnimatePresence>
      {isOpen && (
        <div className="fixed inset-0 z-[110] flex items-center justify-center p-4 overflow-y-auto">
          {/* Backdrop */}
          <motion.div
            key="backdrop"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={onClose}
            className="fixed inset-0 bg-black/90 backdrop-blur-md"
          />

          {/* Modal */}
          <motion.div
            key="modal"
            initial={{ scale: 0.95, opacity: 0, y: 30 }}
            animate={{ scale: 1, opacity: 1, y: 0 }}
            exit={{ scale: 0.95, opacity: 0, y: 30 }}
            transition={{ type: 'spring', stiffness: 300, damping: 30 }}
            className="relative z-10 w-full max-w-2xl glass border border-white/10 overflow-hidden rounded-[3rem] shadow-2xl my-auto"
          >
            {/* Background Decorative Element */}
            <div className="absolute -top-40 -right-40 w-80 h-80 bg-primary/10 rounded-full blur-3xl pointer-events-none" />

            {/* Close Button */}
            <button
              onClick={onClose}
              className="absolute top-6 right-6 z-20 text-slate-300 hover:text-white transition-colors p-2 glass rounded-full border border-white/10"
            >
              <X className="w-5 h-5" />
            </button>

            <div className="p-10 md:p-14">
              <AnimatePresence mode="wait">
                {step === 'pay' ? (
                  <motion.div
                    key="pay-step"
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    exit={{ opacity: 0, x: 20 }}
                    className="space-y-8"
                  >
                    {/* Header */}
                    <div className="text-center">
                      <h2 className="text-4xl md:text-5xl font-heading mb-3 uppercase text-white">
                        Finalizza <span className="text-gradient-gold text-luxury lowercase px-2">Viaggio</span>
                      </h2>
                      <p className="text-slate-300 text-[10px] uppercase tracking-[0.4em] font-black">
                        Completa la transazione per assicurare il tuo jet
                      </p>
                    </div>

                    {/* Error Message */}
                    {error && (
                      <motion.div 
                        initial={{ opacity: 0, height: 0 }}
                        animate={{ opacity: 1, height: 'auto' }}
                        className="p-4 bg-red-500/10 border border-red-500/20 rounded-2xl flex items-center gap-3 text-red-400 text-xs"
                      >
                        <AlertCircle className="w-4 h-4 shrink-0" />
                        {error}
                      </motion.div>
                    )}

                    {/* Riepilogo Volo */}
                    <div className="p-8 glass rounded-[2rem] border border-white/15 space-y-5 shadow-xl">
                      <div className="flex justify-between items-center text-[10px] uppercase tracking-[0.3em] font-black border-b border-white/10 pb-4">
                        <span className="text-slate-400">Servizio</span>
                        <span className="text-white">Volo Privato Executive</span>
                      </div>
                      <div className="flex justify-between items-center text-[10px] uppercase tracking-[0.3em] font-black border-b border-white/10 pb-4">
                        <span className="text-slate-400">Rotta</span>
                        <span className="text-gradient-gold uppercase flex items-center gap-2">
                          {flightData?.from}
                          <ArrowRight className="w-3 h-3 opacity-50" />
                          {flightData?.to}
                        </span>
                      </div>
                      <div className="flex justify-between items-end pt-2">
                        <div>
                          <div className="text-[9px] text-slate-300 uppercase tracking-[0.3em] font-black mb-1">Importo Totale</div>
                          <div className="text-4xl md:text-5xl font-heading text-white tracking-tighter">
                            €{flightData?.price?.toLocaleString() ?? '—'}
                          </div>
                        </div>
                        <div className="text-right text-[9px] text-slate-300 flex items-center gap-2 uppercase tracking-[0.2em] font-black">
                          <ShieldCheck className="w-4 h-4 text-primary" /> SSL Sicuro
                        </div>
                      </div>
                    </div>

                    {/* Campi Carta */}
                    <div className="space-y-4">
                      <div className="relative group">
                        <CreditCard className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400 group-focus-within:text-primary transition-colors" />
                        <input
                          type="text"
                          placeholder="Numero Carta"
                          className="input-custom input-with-icon placeholder:text-white/50"
                          defaultValue="•••• •••• •••• 4242"
                        />
                      </div>
                      <div className="grid grid-cols-2 gap-4">
                        <input
                          type="text"
                          placeholder="MM/YY"
                          className="input-custom text-center placeholder:text-white/50"
                          defaultValue="12/28"
                        />
                        <input
                          type="text"
                          placeholder="CVC"
                          className="input-custom text-center placeholder:text-white/50"
                          defaultValue="***"
                        />
                      </div>
                    </div>

                    {/* CTA */}
                    <button
                      onClick={handlePay}
                      disabled={loading}
                      className="btn-primary w-full !py-6 flex items-center justify-center gap-4 text-[11px] uppercase tracking-[0.4em] font-black group relative overflow-hidden disabled:opacity-70"
                    >
                      <span className="relative z-10">
                        {loading ? 'Elaborazione in corso...' : 'Conferma e Paga'}
                      </span>
                      {loading ? (
                        <div className="w-5 h-5 border-2 border-black border-t-transparent rounded-full animate-spin relative z-10" />
                      ) : (
                        <ArrowRight className="w-5 h-5 group-hover:translate-x-1 transition-transform relative z-10" />
                      )}
                    </button>
                  </motion.div>
                ) : (
                  <motion.div
                    key="success-step"
                    initial={{ opacity: 0, scale: 0.95 }}
                    animate={{ opacity: 1, scale: 1 }}
                    className="py-16 text-center space-y-10"
                  >
                    <motion.div
                      initial={{ scale: 0.5, opacity: 0 }}
                      animate={{ scale: 1, opacity: 1 }}
                      transition={{ type: 'spring', stiffness: 200 }}
                      className="w-28 h-28 bg-primary/10 rounded-full flex items-center justify-center mx-auto border border-primary/20 shadow-2xl shadow-primary/10"
                    >
                      <CheckCircle className="w-14 h-14 text-primary" />
                    </motion.div>
                    <div>
                      <h2 className="text-4xl md:text-5xl font-heading mb-4 text-white uppercase tracking-tighter">
                        Viaggio <span className="text-gradient-gold text-luxury lowercase px-2">Confermato</span>
                      </h2>
                      <p className="text-slate-300 max-w-sm mx-auto text-sm leading-relaxed font-light">
                        Il tuo volo è stato prenotato con successo. Puoi visualizzare tutti i dettagli nella tua dashboard personale.
                      </p>
                    </div>
                    <button
                      onClick={handleDone}
                      className="btn-primary !px-14 !py-5 text-[10px] uppercase tracking-[0.4em] font-black"
                    >
                      Vai alla Dashboard
                    </button>
                  </motion.div>
                )}
              </AnimatePresence>
            </div>
          </motion.div>
        </div>
      )}
    </AnimatePresence>
  );
};

export default PaymentOverlay;

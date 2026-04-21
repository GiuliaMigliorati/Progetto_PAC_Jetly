export const API_BASE_URL = 'http://localhost:8080/api';

export const flightService = {
  getCities: async () => {
    const response = await fetch(`${API_BASE_URL}/flights/cities`);
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to fetch cities');
    }
    return response.json();
  },
  
  getAirports: async (city) => {
    const response = await fetch(`${API_BASE_URL}/flights/airports/${city}`);
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to fetch airports');
    }
    return response.json();
  },
  book: async (bookingData) => {
    const response = await fetch(`${API_BASE_URL}/flights/book`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(bookingData)
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to book flight');
    }
    return response.json();
  },
  getUserBookings: async (username) => {
    const response = await fetch(`${API_BASE_URL}/flights/user/${username}`);
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to fetch user bookings');
    }
    return response.json();
  },
  delete: async (flightId) => {
    const response = await fetch(`${API_BASE_URL}/flights/${flightId}`, {
      method: 'DELETE'
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to delete flight');
    }
    return true;
  },
  update: async (flightId, flightData) => {
    const response = await fetch(`${API_BASE_URL}/flights/${flightId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(flightData)
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to update flight');
    }
    return true;
  }
};

export const utilityService = {
  optimize: async (data) => {
    const response = await fetch(`${API_BASE_URL}/utility/optimize`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to optimize flight');
    }
    return response.json();
  },
  search: async (data) => {
    const response = await fetch(`${API_BASE_URL}/utility/search`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to search flights');
    }
    return response.json();
  }
};

export const ownerService = {
  getStats: async (username) => {
    const response = await fetch(`${API_BASE_URL}/owner/stats?username=${username}`);
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to fetch owner stats');
    }
    return response.json();
  },
  addJet: async (jetData) => {
    const response = await fetch(`${API_BASE_URL}/owner/jet`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(jetData)
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to add jet');
    }
    return true;
  },
  deleteJet: async (id) => {
    const response = await fetch(`${API_BASE_URL}/owner/jet/${id}`, {
      method: 'DELETE'
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to delete jet');
    }
    return true;
  },
  getModels: async () => {
    const response = await fetch(`${API_BASE_URL}/owner/models`);
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to fetch jet models');
    }
    return response.json();
  },
  toggleStandBy: async (id) => {
    const response = await fetch(`${API_BASE_URL}/owner/jet/${id}/toggle-standby`, {
      method: 'POST'
    });
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || 'Failed to toggle standby status');
    }
    return true;
  }
};

export const customerService = {
  // Metodi rimpiazzati da flightService
};

export const authService = {
  register: async (userData) => {
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    });
    
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || "Registrazione fallita");
    }
    
    return true;
  },
  
  login: async (credentials) => {
    const response = await fetch(`${API_BASE_URL}/auth/signin`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials)
    });
    
    if (!response.ok) {
      const errorData = await response.text();
      throw new Error(errorData || "Credenziali non valide");
    }
    
    const text = await response.text();
    if (!text) {
      throw new Error("Credenziali non valide");
    }
    
    return JSON.parse(text);
  }
};

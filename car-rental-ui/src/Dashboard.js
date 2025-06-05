import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './Dashboard.css';

export default function Dashboard({ isLoggedIn, user, customerId, onLoginClick, onLogoutClick }) {

  const [location, setLocation] = useState('New York');
  const [cars, setCars] = useState([]);
  const [popupCar, setPopupCar] = useState(null);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [availabilityMessage, setAvailabilityMessage] = useState('');
  const [isAvailable, setIsAvailable] = useState(false);

  const [cities, setCities] = useState([]);

useEffect(() => {
  fetchCities();
}, []);

const fetchCities = async () => {
  try {
    const res = await axios.get("http://localhost:8080/admin/locations/cities");
    console.log("📍 Cities fetched:", res.data);
    setCities(res.data);
  } catch (err) {
    console.error("❌ Failed to fetch cities:", err);
  }
};

  const navigate = useNavigate();

  useEffect(() => {
    fetchCars();
  }, [location]);

  const fetchCars = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/cars/location/${location}`);
      console.log('Fetched cars:', res.data);
      setCars(res.data);
    } catch (err) {
      console.error('Error fetching cars:', err);
    }
  };

  const formatDate = (dateStr) => {
    const d = new Date(dateStr);
    return d.toISOString().split('T')[0];
  };

  const checkAvailability = async () => {
    if (!startDate || !endDate) {
      setAvailabilityMessage('Please select both start and end dates!');
      return;
    }

    if (new Date(startDate) > new Date(endDate)) {
      setAvailabilityMessage('Start date must be before End date!');
      return;
    }

    try {
      const res = await axios.get(`http://localhost:8080/cars/${popupCar._id || popupCar.id}/check-availability`, {
        params: {
          startDate: formatDate(startDate),
          endDate: formatDate(endDate)
        }
      });

      if (res.data === true) {
        setAvailabilityMessage("Available for Booking!");
        setIsAvailable(true);
      } else {
        setAvailabilityMessage(" Not Available - Already Booked");
        setIsAvailable(false);
      }
    } catch (err) {
      console.error('Error checking availability:', err);
      setAvailabilityMessage("Error checking availability.");
    }
  };

  const handleBookNow = () => {
    if (!isLoggedIn) {
      alert('Please Sign In to Book');
      return;
    }
  
    if (!customerId) {
      alert('Error: Customer ID not available.');
      return;
    }
  
    navigate('/payment', {
      state: {
        car: popupCar,
        startDate,
        endDate,
        customerId: customerId    // ✨ pass the real customerId too
      }
    });
  };
  

  return (
    <div className="dashboard-page">
      {/* Header */}
      <div className="dashboard-header">
        <div className="left-section">
          <div className="brand">🚗 CarRental</div>
          <select
  className="location-dropdown"
  value={location}
  onChange={(e) => setLocation(e.target.value)}
>
  {cities.length === 0 ? (
    <option disabled>Loading cities...</option>
  ) : (
    cities.map((city, idx) => (
      <option key={idx} value={city}>
        {city}
      </option>
    ))
  )}
</select>
        </div>

        <div className="auth-section">
          {isLoggedIn ? (
            <>
              <span style={{ marginRight: '1rem' }}>{user}</span>
              <button className="auth-button" onClick={() =>
  navigate('/rental-history', { state: { customerId } })
}>
  Rental History
</button>
              <button className="auth-button" onClick={onLogoutClick}>Logout</button>
            </>
          ) : (
            <button className="auth-button" onClick={onLoginClick}>Sign In</button>
          )}
        </div>
      </div>

      {/* Car Cards */}
      <div className="dashboard-body">
        {cars.length === 0 ? (
          <div style={{ textAlign: 'center', marginTop: '2rem' }}>No cars available.</div>
        ) : (
          <div className="car-grid">
            {cars.map(car => (
              <div className="car-card" key={car._id || car.id}>
                <img src={`/images/${car.imageName || 'default.jpg'}`} alt={car.model} />
                <h3>{car.model}</h3>
                <p>${car.pricePerDay} / day</p>
                <button className="book-button" onClick={() => {
                  setPopupCar(car);
                  setStartDate('');
                  setEndDate('');
                  setAvailabilityMessage('');
                  setIsAvailable(false);
                }}>
                  Check Availability
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Popup Modal */}
      {popupCar && (
        <div className="popup-overlay">
          <div className="popup">
            <h2>Check Availability - {popupCar.model}</h2>
            <div style={{ marginBottom: '1rem' }}>
              <label>Start Date:&nbsp;</label>
              <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
              &nbsp;&nbsp;
              <label>End Date:&nbsp;</label>
              <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
            </div>

            <div style={{ marginBottom: '1rem' }}>
              <button onClick={checkAvailability} className="check-button">Check</button>&nbsp;
              <button onClick={() => setPopupCar(null)} className="close-button">Close</button>
            </div>

            {availabilityMessage && (
              <div className="availability-message">
                {availabilityMessage}
              </div>
            )}

            {isAvailable && (
              <button className="book-button" onClick={handleBookNow}>Book Now</button>
            )}

          </div>
        </div>
      )}
    </div>
  );
}

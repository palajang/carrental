import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useLocation, useNavigate } from 'react-router-dom';
import './RentalHistory.css';

export default function RentalHistory() {
  const location = useLocation();
  const navigate = useNavigate();
  const customerId = location.state?.customerId;

  const [rentals, setRentals] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    console.log("🔍 Received customerId prop:", customerId);
    if (customerId) {
      fetchRentalHistory();
    }
  }, [customerId]);

  const fetchRentalHistory = async () => {
    setLoading(true);
    setError("");
    console.log("➡️ Fetching rental history for:", customerId);

    try {
      const response = await axios.get(`http://localhost:8080/customer/rentals/${customerId}`);
      console.log("✅ Response from backend:", response.data);
      setRentals(response.data);
    } catch (err) {
      console.error("❌ Error fetching rental history:", err);
      setError("Failed to fetch rental history.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="history-page">
      <h2>Your Rental History</h2>

      {loading ? (
        <p>Loading rental history...</p>
      ) : error ? (
        <p className="message">{error}</p>
      ) : rentals.length === 0 ? (
        <p>No past rentals found.</p>
      ) : (
        <table className="history-table">
          <thead>
            <tr>
              <th>Car Model</th>
              <th>Start Date</th>
              <th>End Date</th>
              <th>Rental Period (days)</th>
              <th>Amount Paid ($)</th>
            </tr>
          </thead>
          <tbody>
            {rentals.map((rental, idx) => (
              <tr key={idx}>
                <td>{rental.car_model}</td>
                <td>{rental.startDate}</td>
                <td>{rental.endDate}</td>
                <td>{rental.rental_period}</td>
                <td>{rental.amount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {/* 🔙 Close / Back Button */}
      <button
        className="back-button"
        onClick={() => navigate('/', { state: { customerId } })}
        style={{
          marginTop: '30px',
          padding: '10px 20px',
          fontSize: '16px',
          cursor: 'pointer',
          backgroundColor: '#007bff',
          color: 'white',
          border: 'none',
          borderRadius: '6px'
        }}
      >
        ⬅ Back to Dashboard
      </button>
    </div>
  );
}
import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './AdminDashboard.css';
import './InsertForm.css'; // for specific styling

const defaultFields = {
  cars: ['model', 'pricePerDay', 'location'],
  customers: ['firstName', 'lastName', 'username', 'email','password', 'driversLicense',  'phoneNumber'],
  locations: ['city', 'state', 'zip'],
  maintenanceRecords: ['car_model', 'maintenance_date', 'maintenance_type', 'cost'],
  payments: ['rentalId', 'amount', 'paymentMethod', 'paymentDate'],
  rentals: ['car_model', 'customer_name', 'startDate', 'endDate', 'rental_period']
};

export default function InsertForm() {
  const { collection } = useParams();
  const navigate = useNavigate();
  const [formData, setFormData] = useState({});

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async () => {
    try {
      await axios.post(`http://localhost:8080/admin/${collection}`, formData);
      alert('Inserted successfully!');
      navigate('/admin-dashboard');
    } catch (err) {
      alert('Insert failed.');
      console.error(err);
    }
  };

  return (
    <div className="insert-page">
      <h2 className="insert-heading">Insert into {collection}</h2>

      <div className="insert-card">
      {(defaultFields[collection] || []).map((key) => (
  <div key={key} className="form-row">
    <input
      type="text"
      name={key}
      placeholder={key}
      value={formData[key] || ''}
      onChange={handleChange}
    />
  </div>
))}
        ))}
        <div className="form-buttons">
          <button className="submit-btn" onClick={handleSubmit}>Submit</button>
          <button className="cancel-btn" onClick={() => navigate('/admin-dashboard')}>Cancel</button>
        </div>
      </div>
    </div>
  );
}
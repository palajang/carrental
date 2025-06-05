// src/UpdateForm.js
import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './InsertForm.css';

const defaultFields = {
  cars: ['model', 'pricePerDay', 'location'],
  customers: ['firstName', 'lastName', 'username', 'email','driversLicense', 'phoneNumber'],
  locations: ['city', 'state', 'zip'],
  maintenanceRecords: ['car_model', 'maintenance_date', 'maintenance_type', 'cost'],
  payments: ['rentalId', 'amount', 'paymentMethod', 'paymentDate'],
  rentals: ['car_model', 'customer_name', 'startDate', 'endDate', 'rental_period']
};

export default function UpdateForm() {
  const { collection, id } = useParams();
  const navigate = useNavigate();
  const [formData, setFormData] = useState({});
  const [fields, setFields] = useState([]);

  useEffect(() => {
    setFields(defaultFields[collection] || []);

    axios.get(`http://localhost:8080/admin/${collection}`)
      .then(res => {
        const record = res.data.find(item => {
          const recordId = item._id?.$oid || item._id || item.id;
          return recordId?.toString() === id;
        });

        if (record) {
          setFormData(record);
        } else {
          alert('Record not found');
          navigate(`/admin-update/${collection}`);
        }
      })
      .catch(err => {
        console.error('❌ Error loading record:', err);
        alert('Failed to load record');
      });
  }, [collection, id, navigate]);

  const handleChange = (e) => {
    setFormData(prev => ({
      ...prev,
      [e.target.name]: e.target.value
    }));
  };

  const handleSubmit = async () => {
    try {
      const cleanedId = id.toString();
      await axios.put(`http://localhost:8080/admin/${collection}/${cleanedId}`, formData);
      alert('✅ Record updated!');
      navigate(`/admin-update/${collection}`);
    } catch (err) {
      console.error('❌ Update error:', err);
      alert('Update failed');
    }
  };

  return (
    <div className="insert-page">
      <h2 className="insert-heading">Edit {collection.slice(0, -1)}</h2>
      <div className="insert-card">
        {fields.map(field => (
          <div className="form-group" key={field}>
            <label>{field}</label>
            <input
              type="text"
              name={field}
              value={formData[field] || ''}
              onChange={handleChange}
            />
          </div>
        ))}
        <div className="form-buttons">
          <button className="submit-btn" onClick={handleSubmit}>Update</button>
          <button className="cancel-btn" onClick={() => navigate(`/admin-update/${collection}`)}>Cancel</button>
        </div>
      </div>
    </div>
  );
}
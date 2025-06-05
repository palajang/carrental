// src/DeleteRecords.js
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

export default function DeleteRecords() {
  const { collection } = useParams();
  const navigate = useNavigate();
  const [records, setRecords] = useState([]);

  useEffect(() => {
    fetchRecords();
  }, [collection]);

  const fetchRecords = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/admin/${collection}`);
      const cleaned = res.data.map(rec => ({
        ...rec,
        _id: rec._id?.$oid || rec._id || rec.id
      }));
      setRecords(cleaned);
    } catch (err) {
      console.error('❌ Failed to fetch:', err);
    }
  };

  const handleDelete = async (id) => {
    const confirm = window.confirm('Are you sure you want to delete this record?');
    if (!confirm) return;

    try {
      await axios.delete(`http://localhost:8080/admin/${collection}/${id}`);
      alert('🗑️ Record deleted!');
      fetchRecords();
    } catch (err) {
      alert('❌ Deletion failed');
      console.error(err);
    }
  };

  return (
    <div className="insert-page">
      <h2 className="insert-heading">Delete {collection}</h2>
      <div className="insert-card">
        {records.length > 0 ? (
          <table>
            <thead>
              <tr>
                {defaultFields[collection].map(field => <th key={field}>{field}</th>)}
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {records.map(record => (
                <tr key={record._id}>
                  {defaultFields[collection].map(field => (
                    <td key={`${record._id}-${field}`}>{record[field]}</td>
                  ))}
                  <td>
                    <button className="delete-btn" onClick={() => handleDelete(record._id)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        ) : <p>No records found.</p>}
        <div className="form-buttons">
          <button className="cancel-btn" onClick={() => navigate('/admin-dashboard')}>Close</button>
        </div>
      </div>
    </div>
  );
}